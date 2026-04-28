package model;

public class Measurement {
    private int year;       
    private double value;   
    
    public Measurement(int year, double value) {
        this.year = year;
        this.value = value;
    }
    
    // getters 
    public int getYear() { 
        return year; 
    }
    
    public double getValue() { 
        return value; 
    }
}