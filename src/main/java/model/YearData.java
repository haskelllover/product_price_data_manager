package model;

import java.util.ArrayList;
import java.util.List;

// keeps all data for a specific year
public class YearData {
    private int year;  
    private List<ProductValue> productValues;
    private List<String> top10Aliases;
    private List<String> headlines;
    
    public YearData(int year) {
        this.year = year;
        this.productValues = new ArrayList<>();
        this.top10Aliases = new ArrayList<>();
        this.headlines = new ArrayList<>();
    }
    
    // adders
    public void addProductValue(String alias, double value) {
        productValues.add(new ProductValue(alias, value));
    }
    
    public void addTop10Alias(String alias) {
        top10Aliases.add(alias);
    }
    
    public void addHeadline(String headline) {
        headlines.add(headline);
    }
    
    // getters
    public int getYear() { 
        return year; 
    }
    
    public List<ProductValue> getProductValues() { 
        return productValues; 
    }
    
    public List<String> getTop10Aliases() { 
        return top10Aliases; 
    }
    
    public List<String> getHeadlines() { 
        return headlines; 
    }
}