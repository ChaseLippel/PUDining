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


public class Main {
    public static void main(String[] args) throws IOException, InterruptedException {
        HttpClient client = HttpClient.newHttpClient();
        List<String> favorites;
        try {
            favorites = loadFavorites("Favorites.txt");
        } catch(FileNotFoundException e) {
            System.out.println("Favorites.txt not found. Favorites.txt must be in project folder create it.");
            return;
        }
        if (favorites.isEmpty()) {
            System.out.println("Favorites is empty fill it with favorite foods!");
            return;
        }
        saveFavorites("Favorites.txt", favorites);
        checkCourts(client, favorites);

    }

    static Menu fetchMenu(HttpClient client, String court, LocalDate date) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://api.hfs.purdue.edu/menus/v2/locations/" + court + "/" + date))
                .build();
        HttpResponse<String> response;
        try {
            response = client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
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
                favorites.add(line);
            }
        }
        return favorites;
    }

    static List<String> compareMatches(Menu menu, List<String> favorites) {
        List<String> matches = new ArrayList<>();
        for (String favorite : favorites) {
            for (Meal meal : menu.getMeals()) {
                for (Station station : meal.getStations()) {
                    for (Item item : station.getItems()) {
                        if (item.getName().equalsIgnoreCase(favorite.trim()) && !matches.contains(item.getName())) {
                            matches.add(item.getName());
                        }
                    }
                }
            }
        }
        return matches;
    }
}
