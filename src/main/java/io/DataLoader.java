package io;

import model.*;
import java.io.*;
import java.util.*;

public class DataLoader {
    private final DataStore dataStore;
    private final List<Product> sortedProducts; 
    
    public DataLoader(DataStore dataStore) {
        this.dataStore = dataStore;
        this.sortedProducts = new ArrayList<>();  
    }
    
    public void loadMetadata(String filePath, String delimiter) throws IOException {
        BufferedReader reader = new BufferedReader(new FileReader(filePath));
        
        String line;
        while ((line = reader.readLine()) != null) {
            if (line.trim().isEmpty()) continue;
            
            String[] parts = line.split(delimiter);
            if (parts.length >= 3) {
                String name = parts[0].trim();
                String alias = parts[1].trim();
                String category = parts[2].trim();
                
                Product product = new Product(name, alias, category);
                
                // store product in list to sort later
                sortedProducts.add(product);
                
                // add it to DataStore
                dataStore.addProduct(product);
            }
        }
        reader.close();
    }
    
    public int loadData(String filePath, String delimiter) throws IOException {
        BufferedReader reader = new BufferedReader(new FileReader(filePath));
        
        String headerLine = reader.readLine();
        if (headerLine == null) {
            reader.close();
            return 0;
        }
        
        String[] headers = headerLine.split(delimiter);
        Map<Integer, String> columnToAlias = new HashMap<>();
        
        // map to find alias from name
        Map<String, String> nameToAliasMap = new HashMap<>();
        for (int i = 0; i < sortedProducts.size(); i++) {
            Product p = sortedProducts.get(i);
            nameToAliasMap.put(p.getName(), p.getAlias());
        }
        
        for (int i = 1; i < headers.length - 2; i++) {
            String name = headers[i].trim();
            String alias = nameToAliasMap.get(name);
            
            if (alias != null) {
                columnToAlias.put(i, alias);
            } 
            else {
                // if no alias -> use name as alias
                columnToAlias.put(i, name.replaceAll("\\s+", ""));
            }
        }
        
        int yearCount = 0;
        String line;
        while ((line = reader.readLine()) != null) {
            if (line.trim().isEmpty()) continue;
            
            String[] parts = line.split(delimiter);
            int year = Integer.parseInt(parts[0].trim());
            
            YearData yearData = new YearData(year);
            
            // read product values
            for (int i = 1; i < parts.length - 2; i++) {
                if (i < parts.length) {
                    String valueStr = parts[i].trim();
                    if (!valueStr.isEmpty()) {
                        try {
                            double value = Double.parseDouble(valueStr);
                            String alias = columnToAlias.get(i);
                            
                            if (alias != null) {
                                yearData.addProductValue(alias, value);
                                
                                // find product and add it to measurement
                                for (int j = 0; j < sortedProducts.size(); j++) {
                                    Product product = sortedProducts.get(j);
                                    if (product.getAlias().equals(alias)) {
                                        product.addMeasurement(year, value);
                                        break;
                                    }
                                }
                            }
                        } 
                        catch (NumberFormatException e) {
                        }
                    }
                }
            }
            
            // read top-10s
            if (parts.length > 1) {
                String top10Str = parts[parts.length - 2].trim();
                parseTop10List(yearData, top10Str);
            }
            
            // read headlines
            if (parts.length > 0) {
                String headlinesStr = parts[parts.length - 1].trim();
                parseHeadlines(yearData, headlinesStr);
            }
            
            dataStore.addYearData(yearData);
            yearCount++;
        }
        
        reader.close();
        return yearCount;
    }
    
    private void parseTop10List(YearData yearData, String top10Str) {
        top10Str = top10Str.replace("\"", "");
        
        String[] items;
        if (top10Str.contains(",")) {
            items = top10Str.split(",");
        } 
        else {
            items = new String[]{top10Str};
        }
        
        for (int i = 0; i < items.length; i++) {
            String item = items[i];
            yearData.addTop10Alias(item.trim());
        }
    }
    
    private void parseHeadlines(YearData yearData, String headlinesStr) {
        headlinesStr = headlinesStr.replace("\"", "");
        
        String[] headlines;
        if (headlinesStr.contains("|")) {
            headlines = headlinesStr.split("\\|");
        } 
        else {
            headlines = new String[]{headlinesStr};
        }
        
        for (int i = 0; i < headlines.length; i++) {
            String headline = headlines[i];
            yearData.addHeadline(headline.trim());
        }
    }
}