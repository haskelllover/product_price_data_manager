package model;

public class ProductValue {
    private String alias;  
    private double value;  
    
    public ProductValue(String alias, double value) {
        this.alias = alias;
        this.value = value;
    }
    
    // getters
    public String getAlias() { 
        return alias; 
    }
    
    public double getValue() { 
        return value; 
    }
}