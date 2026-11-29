package com.chaselippel;
import com.google.gson.Gson;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;


public class Main {
    public static void main(String[] args) throws IOException, InterruptedException {
        HttpClient client = HttpClient.newHttpClient();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://api.hfs.purdue.edu/menus/v2/locations/Wiley/" + LocalDate.now()))
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if(response.statusCode() != 200) {
            IO.println("Could not retrieve a response.");
        } else {
            Gson gson = new Gson();
            Menu menu = gson.fromJson(response.body(), Menu.class);
            for(Meal meal : menu.getMeals()) {
                System.out.println("Meal: " + meal.getName());
                for(Station station : meal.getStations()) {
                    for(Item item : station.getItems()) {
                        System.out.println("Item: " + item.getName());
                    }
                }
            }
        }
    }
}
