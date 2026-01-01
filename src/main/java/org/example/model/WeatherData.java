package org.example.model;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class WeatherData {
    private final StringProperty city = new SimpleStringProperty("San Francisco");
    private final StringProperty temperature = new SimpleStringProperty("15°C");
    private final StringProperty condition = new SimpleStringProperty("Clear Skies");
    private final StringProperty flightCondition = new SimpleStringProperty("GOOD");
    private final StringProperty wind = new SimpleStringProperty("12 KTS @ 270°");
    private final StringProperty visibility = new SimpleStringProperty("10 SM");
    private final StringProperty pressure = new SimpleStringProperty("1013 hPa");

    // Add getters for properties to allow binding
    public StringProperty cityProperty() { return city; }
    public StringProperty temperatureProperty() { return temperature; }
    public StringProperty conditionProperty() { return condition; }
    public StringProperty flightConditionProperty() { return flightCondition; }
    public StringProperty windProperty() { return wind; }
    public StringProperty visibilityProperty() { return visibility; }
    public StringProperty pressureProperty() { return pressure; }

    // Add standard getters/setters if needed for non-JavaFX logic
    public String getFlightCondition() { return flightCondition.get(); }
    public void setFlightCondition(String value) { flightCondition.set(value); }
}