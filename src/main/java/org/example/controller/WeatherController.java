package org.example.controller;

import com.google.gson.JsonObject;
import javafx.animation.PauseTransition;
import javafx.animation.RotateTransition;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.shape.Polygon;
import javafx.scene.text.Text;
import javafx.util.Duration;
import org.example.model.WeatherData;
import org.example.service.WeatherService;

public class WeatherController {

    private final WeatherData model = new WeatherData();
    private final WeatherService weatherService = new WeatherService();
    private final PauseTransition debounceTimer = new PauseTransition(Duration.millis(500));

    @FXML private Label cityHeading;
    @FXML private Label tempDisplay;
    @FXML private Label conditionText;
    @FXML private Label flightConditionLabel;
    @FXML private Polygon aircraftShape;
    @FXML private Text windText;
    @FXML private Text visibilityText;
    @FXML private Text pressureText;
    @FXML private TextField cityInput;

    @FXML
    public void initialize() {
        // Bind UI components to the model properties
        cityHeading.textProperty().bind(model.cityProperty());
        tempDisplay.textProperty().bind(model.temperatureProperty());
        conditionText.textProperty().bind(model.conditionProperty());
        flightConditionLabel.textProperty().bind(model.flightConditionProperty());
        windText.textProperty().bind(model.windProperty());
        visibilityText.textProperty().bind(model.visibilityProperty());
        pressureText.textProperty().bind(model.pressureProperty());

        // --- Event Handling ---
        cityInput.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                debounceTimer.stop(); // Stop any pending automatic search
                handleRefresh();
            }
        });

        cityInput.textProperty().addListener((obs, oldVal, newVal) -> {
            debounceTimer.playFromStart();
        });
        
        debounceTimer.setOnFinished(event -> handleRefresh());

        // --- Listeners & Animations ---
        model.flightConditionProperty().addListener((obs, oldVal, newVal) -> updateFlightConditionStyle(newVal));
        startAircraftAnimation();
        
        // Load default data on startup
        handleRefresh();
    }

    private void handleRefresh() {
        String city = cityInput.getText().isEmpty() ? "San Francisco" : cityInput.getText();
        
        new Thread(() -> {
            try {
                JsonObject weatherJson = weatherService.getWeatherData(city);
                Platform.runLater(() -> updateModelFromJson(city, weatherJson));
            } catch (Exception e) {
                e.printStackTrace();
                Platform.runLater(() -> {
                    model.cityProperty().set("Error");
                    model.conditionProperty().set("Could not fetch data for: " + city);
                });
            }
        }).start();
    }
    
    private void updateModelFromJson(String city, JsonObject weatherJson) {
        if (weatherJson != null && weatherJson.has("current_weather")) {
            JsonObject currentWeather = weatherJson.getAsJsonObject("current_weather");
            
            double temp = currentWeather.get("temperature").getAsDouble();
            double windSpeed = currentWeather.get("windspeed").getAsDouble();
            double windDirection = currentWeather.get("winddirection").getAsDouble();
            int weatherCode = currentWeather.get("weathercode").getAsInt();

            model.cityProperty().set("FLIGHT OPS - " + city.toUpperCase());
            model.temperatureProperty().set(String.format("%.0f°C", temp));
            model.windProperty().set(String.format("%.0f KTS @ %.0f°", windSpeed, windDirection));
            model.conditionProperty().set(getWeatherDescription(weatherCode));
            
            String flightCondition = "GOOD";
            if (windSpeed > 20 || weatherCode > 3) {
                flightCondition = "MARGINAL";
            }
            if (weatherCode > 50) {
                 flightCondition = "POOR";
            }
            model.setFlightCondition(flightCondition);
            model.visibilityProperty().set("10+ SM");
            model.pressureProperty().set("1013 hPa");
        }
    }

    private String getWeatherDescription(int code) {
        return switch (code) {
            case 0 -> "Clear Sky";
            case 1, 2, 3 -> "Mainly Clear, Partly Cloudy, or Overcast";
            case 45, 48 -> "Fog and Depositing Rime Fog";
            case 51, 53, 55 -> "Drizzle: Light, Moderate, and Dense Intensity";
            case 61, 63, 65 -> "Rain: Slight, Moderate, and Heavy Intensity";
            case 80, 81, 82 -> "Rain Showers: Slight, Moderate, and Violent";
            default -> "Unknown";
        };
    }

    private void updateFlightConditionStyle(String newCondition) {
        flightConditionLabel.getStyleClass().removeAll("flight-condition-good", "flight-condition-marginal", "flight-condition-poor");
        if (newCondition != null) {
            switch (newCondition.toUpperCase()) {
                case "GOOD" -> flightConditionLabel.getStyleClass().add("flight-condition-good");
                case "MARGINAL" -> flightConditionLabel.getStyleClass().add("flight-condition-marginal");
                case "POOR" -> flightConditionLabel.getStyleClass().add("flight-condition-poor");
            }
        }
    }

    private void startAircraftAnimation() {
        RotateTransition rotate = new RotateTransition(Duration.seconds(10), aircraftShape);
        rotate.setByAngle(360);
        rotate.setCycleCount(RotateTransition.INDEFINITE);
        rotate.play();
    }
}