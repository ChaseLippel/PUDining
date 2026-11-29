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
        System.out.println("Favorites: " + favorites);

        Menu menu = fetchMenu(client, "Ford", LocalDate.now());
        if (menu == null) {
            System.out.println("Could not retrieve a response.");
            return;
        }

        for (Meal meal : menu.getMeals()) {
            System.out.println("Meal: " + meal.getName());
            for (Station station : meal.getStations()) {
                for (Item item : station.getItems()) {
                    System.out.println("Item: " + item.getName());
                }
            }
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
        List<String> tasks = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = reader.readLine()) != null) {
                tasks.add(line);
            }
        }
        return tasks;
    }
}
