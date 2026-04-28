package controller;

import model.*;
import io.*;
import dto.*;

import java.io.IOException;
import java.util.*;

public class MainController implements IController {
    
    private DataStore dataStore;    // where we keep loaded data
    private DataLoader dataLoader;  // loads data
    
    // constructor
    public MainController() {
        this.dataStore = new DataStore();      
        this.dataLoader = new DataLoader(dataStore);  
    }
    
    
    @Override
    public int initializeFromIni(String iniPath, String delimiter) throws IOException {
        // read the config file to find the paths of the data files
        String metadataPath = ConfigReader.readMetadataFilePath(iniPath);  // path to metadata file
        String dataPath = ConfigReader.readDataFilePath(iniPath);          // path to data file
        
        // load metadata first 
        dataLoader.loadMetadata(metadataPath, delimiter);
        
        // load the actual data 
        int yearsLoaded = dataLoader.loadData(dataPath, delimiter);
        
        return yearsLoaded;
    }
    
    
    @Override
    public void loadFile(String path, String delimiter) throws IOException {
        dataLoader.loadData(path, delimiter);
    }
    

    @Override
    public List<YearDTO> listYears() {
        List<YearDTO> result = new ArrayList<>();
        List<Integer> allYears = dataStore.getAllYears();
        
        // go through each year
        for (int i = 0; i < allYears.size(); i++) {
            Integer year = allYears.get(i);
            YearDTO yearDTO = getYearMeasurements(year);  
            result.add(yearDTO);
        }
      
        return result;
    }
    

    @Override
    public List<ProductDTO> listProducts() {
        List<ProductDTO> result = new ArrayList<>();
        List<String> allAliases = dataStore.getAllAliases();
        
        // go through each product
        for (int i = 0; i < allAliases.size(); i++) {
            String alias = allAliases.get(i);
            ProductDTO productDTO = getProductMeasurements(alias);  
            result.add(productDTO);
        }
        
        return result;
    }
    
    
    @Override
    public YearDTO getYearMeasurements(int year) {
        // get it from datastore
        YearData yearData = dataStore.getYearData(year);
        
        if (yearData == null) {
            return new YearDTO(year, new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
        }
        
        List<MeasurementDTO> measurements = new ArrayList<>();
        List<ProductValue> productValues = yearData.getProductValues();
        
        for (int i = 0; i < productValues.size(); i++) {
            ProductValue pv = productValues.get(i);
            // create a MeasurementDTO for this product in this year
            MeasurementDTO dto = new MeasurementDTO(year, pv.getAlias(), pv.getValue());
            measurements.add(dto);
        }
        
        return new YearDTO(year, measurements, yearData.getTop10Aliases(), yearData.getHeadlines());
    }
    
    
    @Override
    public ProductDTO getProductMeasurements(String productAlias) {
        Product product = dataStore.getProductByAlias(productAlias);
        
        if (product == null) {
            return new ProductDTO(productAlias, new ArrayList<>());
        }
        
        List<MeasurementDTO> measurements = new ArrayList<>();
        List<Measurement> productMeasurements = product.getMeasurements();
        
        for (int i = 0; i < productMeasurements.size(); i++) {
            Measurement m = productMeasurements.get(i);
            // create a MeasurementDTO for this measurement
            MeasurementDTO dto = new MeasurementDTO(m.getYear(), productAlias, m.getValue());
            measurements.add(dto);
        }
        
        // sort by year with comparator - java built in method 
        Comparator<MeasurementDTO> yearComparator = new Comparator<MeasurementDTO>() {
            @Override
            public int compare(MeasurementDTO m1, MeasurementDTO m2) {
                return Integer.compare(m1.getYear(), m2.getYear());
            }
        };
        
        // sort
        Collections.sort(measurements, yearComparator);
        
        return new ProductDTO(productAlias, measurements);
    }
    
    
    @Override
    public ProductDTO filterProductMeasurements(String productAlias, int minYear, int maxYear) {
        Product product = dataStore.getProductByAlias(productAlias);
        
        if (product == null) {
            return new ProductDTO(productAlias, new ArrayList<>());
        }
        
        List<MeasurementDTO> filteredMeasurements = new ArrayList<>();
        List<Measurement> allMeasurements = product.getMeasurements();
        
        for (int i = 0; i < allMeasurements.size(); i++) {
            Measurement m = allMeasurements.get(i);
            int currentYear = m.getYear();
            
            // only add measurements between min and max years
            if (currentYear >= minYear && currentYear <= maxYear) {
                MeasurementDTO dto = new MeasurementDTO(currentYear, productAlias, m.getValue());
                filteredMeasurements.add(dto);
            }
        }
        
        // sort by year with comparator
        Comparator<MeasurementDTO> yearComparator = new Comparator<MeasurementDTO>() {
            @Override
            public int compare(MeasurementDTO m1, MeasurementDTO m2) {
                return Integer.compare(m1.getYear(), m2.getYear());
            }
        };
        
        // sort
        Collections.sort(filteredMeasurements, yearComparator);
        
        return new ProductDTO(productAlias, filteredMeasurements);
    }
    
    
    @Override
    public List<ProductHighlightDTO> reportProductHighlights(String productAlias) {
        List<ProductHighlightDTO> highlights = new ArrayList<>();
        List<Integer> allYears = dataStore.getAllYears();
        
        // check every year we have data for
        for (int i = 0; i < allYears.size(); i++) {
            Integer year = allYears.get(i);
            YearData yearData = dataStore.getYearData(year);
            
            if (yearData != null) {
                // check if this product was in the top-10 for this year
                if (yearData.getTop10Aliases().contains(productAlias)) {
                    // find the headline for this product
                    String headline = findHeadlineForProduct(yearData, productAlias);
                    
                    // add this highlight to the list
                    highlights.add(new ProductHighlightDTO(year, headline));
                }
            }
        }
        
        //sort highlights by year with comparator
        Comparator<ProductHighlightDTO> yearComparator = new Comparator<ProductHighlightDTO>() {
            @Override
            public int compare(ProductHighlightDTO h1, ProductHighlightDTO h2) {
                return Integer.compare(h1.getYear(), h2.getYear());
            }
        };
        
        // sort
        Collections.sort(highlights, yearComparator);
        
        return highlights;
    }
    
    
    // same logic as reportProductHighlights()
    @Override
    public List<CategoryHighlightDTO> reportCategoryHighlights(String category) {
        List<CategoryHighlightDTO> highlights = new ArrayList<>();
        
        List<Product> categoryProducts = dataStore.getProductsInCategory(category);
        List<Integer> allYears = dataStore.getAllYears();
        
        for (int i = 0; i < allYears.size(); i++) {
            Integer year = allYears.get(i);
            YearData yearData = dataStore.getYearData(year);
            
            if (yearData != null) {
                for (int j = 0; j < categoryProducts.size(); j++) {
                    Product product = categoryProducts.get(j);
                    String alias = product.getAlias();
                    
                    if (yearData.getTop10Aliases().contains(alias)) {
                        String headline = findHeadlineForProduct(yearData, alias);
                        
                        highlights.add(new CategoryHighlightDTO(year, alias, headline));
                    }
                }
            }
        }
        
        // sort by year with comparator
        Comparator<CategoryHighlightDTO> yearComparator = new Comparator<CategoryHighlightDTO>() {
            @Override
            public int compare(CategoryHighlightDTO h1, CategoryHighlightDTO h2) {
                return Integer.compare(h1.getYear(), h2.getYear());
            }
        };
        
        // sort
        Collections.sort(highlights, yearComparator);
        
        return highlights;
    }
    
    
    // HELPER METHOD
    // find the headline for a specific product in a specific year
    private String findHeadlineForProduct(YearData yearData, String productAlias) {
        List<String> top10Aliases = yearData.getTop10Aliases();
        List<String> headlines = yearData.getHeadlines();
        
        if (top10Aliases.isEmpty() || headlines.isEmpty()) {
            return "No headline ";
        }
        
        for (int i = 0; i < top10Aliases.size(); i++) {
            // if found
            if (top10Aliases.get(i).equals(productAlias)) {
                // check if i has a headline
                if (i < headlines.size()) {
                    // return headline in the same position as the product
                    return headlines.get(i);
                }
            }
        }
        
        // else return the first headline
        return headlines.get(0);
    }
    
    @Override
    public List<ProductStatsDTO> computeProductStats() {
        List<ProductStatsDTO> stats = new ArrayList<>();
        List<String> allAliases = dataStore.getAllAliases();
        
        for (int i = 0; i < allAliases.size(); i++) {
            String alias = allAliases.get(i);
            Product product = dataStore.getProductByAlias(alias);
            
            // calculate stats only if the product exists and has measurements
            if (product != null && !product.getMeasurements().isEmpty()) {
                List<Measurement> measurements = product.getMeasurements();
                
                double minValue = Double.MAX_VALUE;   // min = very large number
                double maxValue = Double.MIN_VALUE;   // max = with a very small number
                double sum = 0;                       // for average calculation
                double lastValue = 0;                 // most recent value
                int lastYear = -1;                    // most recent year
                
                for (int j = 0; j < measurements.size(); j++) {
                    Measurement m = measurements.get(j);
                    double currentValue = m.getValue();
                    int currentYear = m.getYear();
                    
                    // check if this is the minimum value so far
                    if (currentValue < minValue) {
                        minValue = currentValue;
                    }
                    
                    // check if this is the maximum value so far
                    if (currentValue > maxValue) {
                        maxValue = currentValue;
                    }
                    
                    // add to sum
                    sum += currentValue;
                    
                    // check if this is the most recent year - most recent measurement
                    if (currentYear > lastYear) {
                        lastYear = currentYear;
                        lastValue = currentValue;
                    }
                }
                
                // calculate average
                double average = sum / measurements.size();
                
                // create a ProductStatsDTO with all the stats
                ProductStatsDTO productStats = new ProductStatsDTO(alias, minValue, average, maxValue, lastValue);
                stats.add(productStats);
            }
        }
        
        return stats;
    }
    
    @Override
    public List<Top10AppearanceDTO> computeTop10ProductAppearances() {
        // we use a map to count appearances
        // product alias -> number of appearances
        Map<String, Integer> appearanceCounts = new HashMap<>();
        List<Integer> allYears = dataStore.getAllYears();
        
        for (int i = 0; i < allYears.size(); i++) {
            Integer year = allYears.get(i);
            YearData yearData = dataStore.getYearData(year);
            
            if (yearData != null) {
                List<String> top10Aliases = yearData.getTop10Aliases();
                // go through each product in this year's top-10
                for (int j = 0; j < top10Aliases.size(); j++) {
                    String alias = top10Aliases.get(j);
                    
                    // check if we've seen this product before
                    if (appearanceCounts.containsKey(alias)) {
                        // if true -> increase count
                        int currentCount = appearanceCounts.get(alias);
                        appearanceCounts.put(alias, currentCount + 1);
                    } 
                    else {
                        // if false -> this is the first time we've seen this product in top-10
                        appearanceCounts.put(alias, 1);
                    }
                }
            }
        }
        
        // convert the map to a list of Top10AppearanceDTO objects
        List<Top10AppearanceDTO> result = new ArrayList<>();
        
        // get all aliases from the map
        Set<String> keys = appearanceCounts.keySet();
        // convert the set to an array 
        String[] keyArray = keys.toArray(new String[0]);
        
        for (int i = 0; i < keyArray.length; i++) {
            String alias = keyArray[i];
            int count = appearanceCounts.get(alias);
            
            // create a DTO for this product and count
            result.add(new Top10AppearanceDTO(alias, count));
        }
        
        // sort by count with comparator 
        Comparator<Top10AppearanceDTO> countComparator = new Comparator<Top10AppearanceDTO>() {
            @Override
            public int compare(Top10AppearanceDTO a1, Top10AppearanceDTO a2) {
                // largest first
                return Integer.compare(a2.getCount(), a1.getCount());
            }
        };
        
        //sort
        Collections.sort(result, countComparator);
        
        return result;
    }
    
    
    // same logic as computeTop10ProductAppearances()
    @Override
    public List<Top10AppearanceDTO> computeTop10CategoryAppearances() {
        Map<String, Integer> categoryCounts = new HashMap<>();
        List<Integer> allYears = dataStore.getAllYears();
        
        for (int i = 0; i < allYears.size(); i++) {
            Integer year = allYears.get(i);
            YearData yearData = dataStore.getYearData(year);
            
            if (yearData != null) {
                List<String> top10Aliases = yearData.getTop10Aliases();
                for (int j = 0; j < top10Aliases.size(); j++) {
                    String alias = top10Aliases.get(j);
                    // get the product to find its category
                    Product product = dataStore.getProductByAlias(alias);
                    
                    if (product != null) {
                        String category = product.getCategory();
                        
                        // count this appearance for the category
                        if (categoryCounts.containsKey(category)) {
                            int currentCount = categoryCounts.get(category);
                            categoryCounts.put(category, currentCount + 1);
                        } 
                        else {
                            categoryCounts.put(category, 1);
                        }
                    }
                }
            }
        }
        
        List<Top10AppearanceDTO> result = new ArrayList<>();
        
        Set<String> keys = categoryCounts.keySet();
        String[] keyArray = keys.toArray(new String[0]);
        
        for (int i = 0; i < keyArray.length; i++) {
            String category = keyArray[i];
            int count = categoryCounts.get(category);
            result.add(new Top10AppearanceDTO(category, count));
        }
        
        //  sort by count with comparator
        Comparator<Top10AppearanceDTO> countComparator = new Comparator<Top10AppearanceDTO>() {
            @Override
            public int compare(Top10AppearanceDTO a1, Top10AppearanceDTO a2) {
                // largest first
                return Integer.compare(a2.getCount(), a1.getCount());
            }
        };
        
        // sort
        Collections.sort(result, countComparator);
        
        return result;
    }
    
    
    @Override
    public List<YearDTO> reportAllYearsAllProductPrices() {
        return listYears();
    }
}