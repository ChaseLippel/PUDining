package com.chaselippel;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;


public class Main {
    public static void main(String[] args) throws IOException, InterruptedException {
        // creates HTTP Client
        HttpClient client = HttpClient.newHttpClient();

        // Creates HTTP Request
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://api.hfs.purdue.edu/menus/v2/locations/Wiley/" + LocalDate.now()))
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        // Status Code 200 means everything is OK anything else is an error
        if(response.statusCode() != 200) {
            IO.println("Could not retrieve a response.");
        } else {
            System.out.println(response.body());
        }
    }

}
