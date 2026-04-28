package model;

import java.util.ArrayList;
import java.util.List;

public class Product {
    
    private String name;    
    private String alias;       
    private String category;       
    private List<Measurement> measurements;
    
    public Product(String name, String alias, String category) {
        this.name = name;
        this.alias = alias;
        this.category = category;
        this.measurements = new ArrayList<>();  // Άδεια λίστα αρχικά
    }
    
    // adders
    public void addMeasurement(int year, double value) {
        measurements.add(new Measurement(year, value));
    }
    
    // getters
    public String getName() { 
        return name; 
    }
    
    public String getAlias() { 
        return alias; 
    }
    
    public String getCategory() { 
        return category; 
    }
    
    public List<Measurement> getMeasurements() { 
        return measurements; 
    }
    
    // method to find value for specific year
    public double getValueForYear(int year) {
        for (Measurement m : measurements) {
            if (m.getYear() == year) {
                return m.getValue();
            }
        }
        return 0.0;  // if not found -> 0
    }
}