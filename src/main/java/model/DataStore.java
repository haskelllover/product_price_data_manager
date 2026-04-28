package model;

import java.util.*;

public class DataStore {
    private Map<Integer, YearData> years = new HashMap<>();
    private Map<String, Product> productsByAlias = new HashMap<>();
    private Map<String, List<Product>> productsByCategory = new HashMap<>();
    private Map<String, String> nameToAlias = new HashMap<>();
    
    private List<String> aliasesInOrder = new ArrayList<>();
    
    private List<String> categoriesInOrder = new ArrayList<>();
    
    public void addYearData(YearData yearData) {
        years.put(yearData.getYear(), yearData);
    }
    
    public void addProduct(Product product) {
        productsByAlias.put(product.getAlias(), product);
        nameToAlias.put(product.getName(), product.getAlias());
        
        // add alias in list to keep order
        aliasesInOrder.add(product.getAlias());
        
        String category = product.getCategory();
        // add category to list
        if (!categoriesInOrder.contains(category)) {
            categoriesInOrder.add(category);
        }
        
        if (!productsByCategory.containsKey(category)) {
            productsByCategory.put(category, new ArrayList<>());
        }
        productsByCategory.get(category).add(product);
    }
    
    public YearData getYearData(int year) {
        return years.get(year);
    }
    
    public Product getProductByAlias(String alias) {
        return productsByAlias.get(alias);
    }
    
    public Product getProductByName(String name) {
        String alias = nameToAlias.get(name);
        if (alias != null) {
            return productsByAlias.get(alias);
        }
        return null;
    }
    
    // getters
    public List<String> getAllAliases() {
        return new ArrayList<>(aliasesInOrder);
    }
    
    public List<Integer> getAllYears() {
        List<Integer> yearList = new ArrayList<>(years.keySet());
        Collections.sort(yearList);
        return yearList;
    }
    
    public List<String> getAllCategories() {
        return new ArrayList<>(categoriesInOrder);  
    }
    
    public List<Product> getProductsInCategory(String category) {
        List<Product> products = productsByCategory.get(category);
        if (products == null) {
            return new ArrayList<>();
        }
        return products;
    }
}