package org.example;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) throws IOException {
        primaryStage.setTitle("Aero Dynamics Weather");

        // Load the FXML file
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/view/WeatherView.fxml"));
        Parent root = loader.load();

        // Create the scene and set the stylesheet
        Scene scene = new Scene(root, 600, 400);
        URL stylesheetUrl = getClass().getResource("/style.css");
        if (stylesheetUrl != null) {
            scene.getStylesheets().add(stylesheetUrl.toExternalForm());
        } else {
            System.out.println("Warning: Stylesheet not found.");
        }
        
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}