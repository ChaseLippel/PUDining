package com.chaselippel;
import com.google.gson.Gson;

import java.io.*;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;


public class Main {
    public static void main(String[] args) throws IOException, InterruptedException {
        HttpClient client = HttpClient.newHttpClient();
        Scanner scanner = new Scanner(System.in);
        List<String> favorites;
        try {
            favorites = loadFavorites("Favorites.txt");
        // This line checks if the file is missing and if it is then it creates an empty one
        } catch(FileNotFoundException e) {
            System.out.println("Favorites.txt not found. Creating it.");
            favorites = new ArrayList<>();
            saveFavorites("Favorites.txt", favorites);
        }

        System.out.println("Welcome to the Purdue Dining Favorite Finder!");
        while(true) {
            System.out.println("1. Scan dining halls for favorites");
            System.out.println("2. Add a favorite");
            System.out.println("3. Remove a favorite");
            System.out.println("4. Show favorites");
            System.out.println("5. Quit");
            try {
                int choice = Integer.parseInt(scanner.nextLine().trim());
                if(choice == 1) {
                    if (favorites.isEmpty()) {
                        System.out.println("Favorites is empty fill it with favorite foods!");
                    } else {
                        checkCourts(client, favorites);
                    }
                } else if(choice == 2) {
                    System.out.println("What food do you want to add?: ");
                    String item = scanner.nextLine().trim();
                    if(item.isEmpty()) {
                        System.out.println("You didn't type anything.");
                    } else {
                        boolean same = false;
                        // ignores capitalization so there isn't the same thing just different capitalization
                        for(String favorite : favorites) {
                            if(favorite.equalsIgnoreCase(item)) {
                                same = true;
                            }
                        }
                        if(same) {
                            System.out.println("Item already in list!");
                        } else {
                            favorites.add(item);
                            System.out.println("Added: " + item);
                            saveFavorites("Favorites.txt", favorites);
                        }
                    }
                } else if(choice == 3) {
                    System.out.println("What food do you want to remove?: ");
                    String item = scanner.nextLine().trim();
                    if(item.isEmpty()) {
                        System.out.println("You didn't type anything.");
                    } else {
                        boolean same = false;
                        for(String favorite : favorites) {
                            if(favorite.equalsIgnoreCase(item)) {
                                same = true;
                                System.out.println("Removed: " + favorite);
                                favorites.remove(favorite);
                                // It stops it from going further after removing the item already
                                break;
                            }
                        }
                        if(!same) {
                            System.out.println("Item not in list!");
                        }
                        saveFavorites("Favorites.txt", favorites);
                    }
                } else if(choice == 4) {
                    if (favorites.isEmpty()) {
                        System.out.println("Favorites is empty.");
                    } else {
                        int index = 1;
                        for (String favorite : favorites) {
                            System.out.println(index + ": " + favorite);
                            index++;
                        }
                    }
                } else if(choice == 5) {
                    System.out.println("Goodbye!");
                    return;
                } else {
                    System.out.println("Not a valid option!");
                }
            } catch (NumberFormatException e) {
                System.out.println("Type a number 1-5.");
            }
        }
    }

    static Menu fetchMenu(HttpClient client, String court, LocalDate date) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://api.hfs.purdue.edu/menus/v2/locations/" + court + "/" + date))
                .build();
        HttpResponse<String> response;
        try {
            response = client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            // returns null in case of no internet connection so it doesn't feed an empty menu
            return null;
        }

        if (response.statusCode() != 200) {
            return null;
        }
        return new Gson().fromJson(response.body(), Menu.class);
    }

    static void saveFavorites(String fileName, List<String> favorites) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            for (String favorite : favorites) {
                writer.write(favorite);
                writer.newLine();
            }
        }
    }

    static void checkCourts(HttpClient client, List<String> favorites) throws InterruptedException, IOException {
        String bestCourt = null;
        int mostMatches = 0;

        // creates a list of all courts to scan through them in a For Loop
        List<String> courts = new ArrayList<String>();
        courts.add("Ford");
        courts.add("Wiley");
        courts.add("Hillenbrand");
        courts.add("Windsor");
        courts.add("Earhart");

        for (String court : courts) {
            Menu menu = fetchMenu(client, court, LocalDate.now());
            if (menu == null) {
                System.out.println("Couldn't get the menu for " + court + ".");
                continue;
            }

            List<String> favFound = compareMatches(menu, favorites);
            if(favFound.isEmpty()) {
                System.out.println("No favorites at " + court + " today.");
            } else {
                for (String favoriteMatched : favFound) {
                    System.out.println("Found favorite at " + court + ": " + favoriteMatched);
                }

                if(favFound.size() > mostMatches) {
                    mostMatches = favFound.size();
                    bestCourt = court;
                }
            }
        }
        if(mostMatches != 0 ) {
            if(mostMatches == 1) {
                System.out.println("Go to " + bestCourt + " today it has " + mostMatches + " favorite.");
            } else {
                System.out.println("Go to " + bestCourt + " today it has " + mostMatches + " favorites.");
            }
        } else {
            System.out.println("No dining court has your favorites today.");
        }
    }

    static List<String> loadFavorites(String fileName) throws IOException {
        List<String> favorites = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) {
                    // checks if the line is empty so an empty file doesn't count as having a favorite
                    favorites.add(line);
                }
            }
        }
        return favorites;
    }

    static List<String> compareMatches(Menu menu, List<String> favorites) {
        List<String> matches = new ArrayList<>();
        // checks if it can even get send back meals like when a court is closed it will just return null
        if (menu.getMeals() == null) {
            return matches;
        }
        for (String favorite : favorites) {
            for (Meal meal : menu.getMeals()) {
                for (Station station : meal.getStations()) {
                    for (Item item : station.getItems()) {
                        if (item.getName().equalsIgnoreCase(favorite) && !matches.contains(item.getName())) {
                            // same food can show up at more than one meal so only count it once.
                            matches.add(item.getName());
                        }
                    }
                }
            }
        }
        return matches;
    }
}
