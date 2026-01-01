package org.example.service;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonArray;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

public class WeatherService {

    private static final String GEOCODING_API_URL = "https://geocoding-api.open-meteo.com/v1/search?name=";
    private static final String WEATHER_API_URL_TEMPLATE = "https://api.open-meteo.com/v1/forecast?latitude=%f&longitude=%f&current_weather=true&windspeed_unit=kn";

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final Gson gson = new Gson();

    public JsonObject getWeatherData(String city) throws IOException, InterruptedException {
        // 1. Geocode the city to get latitude and longitude
        double[] coords = getCoordinates(city);
        if (coords == null) {
            throw new IOException("City not found.");
        }

        // 2. Fetch weather data using the coordinates
        String weatherUrl = String.format(WEATHER_API_URL_TEMPLATE, coords[0], coords[1]);
        HttpRequest weatherRequest = HttpRequest.newBuilder()
                .uri(URI.create(weatherUrl))
                .build();

        HttpResponse<String> weatherResponse = httpClient.send(weatherRequest, HttpResponse.BodyHandlers.ofString());
        
        if (weatherResponse.statusCode() != 200) {
            throw new IOException("Failed to fetch weather data. Status code: " + weatherResponse.statusCode());
        }

        return gson.fromJson(weatherResponse.body(), JsonObject.class);
    }

    private double[] getCoordinates(String city) throws IOException, InterruptedException {
        String encodedCity = URLEncoder.encode(city, StandardCharsets.UTF_8);
        String geocodingUrl = GEOCODING_API_URL + encodedCity + "&count=1";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(geocodingUrl))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new IOException("Failed to fetch geocoding data. Status code: " + response.statusCode());
        }

        JsonObject jsonResponse = gson.fromJson(response.body(), JsonObject.class);
        JsonArray results = jsonResponse.getAsJsonArray("results");

        if (results != null && results.size() > 0) {
            JsonObject firstResult = results.get(0).getAsJsonObject();
            double latitude = firstResult.get("latitude").getAsDouble();
            double longitude = firstResult.get("longitude").getAsDouble();
            return new double[]{latitude, longitude};
        }

        return null; // City not found
    }
}