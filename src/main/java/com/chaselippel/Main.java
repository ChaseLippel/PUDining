package com.chaselippel;
import com.google.gson.Gson;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;


public class Main {
    public static void main(String[] args) throws IOException, InterruptedException {
        HttpClient client = HttpClient.newHttpClient();

        List<String> favorites = loadFavorites("Favorites.txt");
        String bestCourt = null;
        int mostMatches = 0;

        List<String> Courts = new ArrayList<String>();
        Courts.add("Ford");
        Courts.add("Wiley");
        Courts.add("Hillenbrand");
        Courts.add("Windsor");
        Courts.add("Earhart");

        for (String court : Courts) {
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
                    System.out.println("Found Favorite at " + court + ": " + favoriteMatched);
                }

                if(favFound.size() > mostMatches) {
                    mostMatches = favFound.size();
                    bestCourt = court;
                }
            }
        }
        if(mostMatches != 0 ) {
            System.out.println("Go to " + bestCourt + " today it has " + mostMatches + " of your favorites.");
        } else {
            System.out.println("No dining court has your favorites today.");
        }


    }

    static Menu fetchMenu(HttpClient client, String court, LocalDate date) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://api.hfs.purdue.edu/menus/v2/locations/" + court + "/" + date))
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            return null;
        }
        return new Gson().fromJson(response.body(), Menu.class);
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
