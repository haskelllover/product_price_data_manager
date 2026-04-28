package controller;

import dto.*;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.util.List;

import static org.junit.Assert.*;

public class MainControllerTest {
    
    private MainController controller;
    
    @Before
    public void setUp() throws IOException {
        controller = new MainController();
        controller.initializeFromIni("src/main/resources/config/config.ini", "\t");
    }
    
    @Test
    public void testDataLoaded() throws IOException {
        int years = controller.initializeFromIni("src/main/resources/config/config.ini", "\t");
        assertTrue(years > 0);
    }
    
    @Test
    public void testListYears() {
        List<YearDTO> years = controller.listYears();
        assertNotNull(years);
        assertFalse(years.isEmpty());
    }
    
    @Test
    public void testListProducts() {
        List<ProductDTO> products = controller.listProducts();
        assertNotNull(products);
        assertFalse(products.isEmpty());
    }
    
    @Test
    public void testGet1960Measurements() {
        YearDTO year1960 = controller.getYearMeasurements(1960);
        assertNotNull(year1960);
        assertEquals(1960, year1960.getYear());
    }
    
    @Test
    public void testGetOilMeasurements() {
        ProductDTO oil = controller.getProductMeasurements("Oil");
        assertNotNull(oil);
        assertEquals("Oil", oil.getName());
    }
    
    
    @Test
    public void testFilterYears() {
        ProductDTO filtered = controller.filterProductMeasurements("Oil", 1960, 2000);
        assertNotNull(filtered);
        
        for (MeasurementDTO m : filtered.getMeasurements()) {
            assertTrue(m.getYear() >= 1960);
            assertTrue(m.getYear() <= 2000);
        }
    }
    
    @Test
    public void testOilHighlights() {
        List<ProductHighlightDTO> highlights = controller.reportProductHighlights("Oil");
        assertNotNull(highlights);
        
        if (!highlights.isEmpty()) {
            ProductHighlightDTO first = highlights.get(0);
            assertTrue(first.getYear() >= 1960);
            assertNotNull(first.getHeadline());
        }
    }
    
    @Test
    public void testComputeOilStats() {
        List<ProductStatsDTO> stats = controller.computeProductStats();
        assertNotNull(stats);
        
        // oil stats
        for (ProductStatsDTO s : stats) {
            if (s.getProduct().equals("Oil")) {
                assertTrue(s.getMin() > 0);
                assertTrue(s.getAverage() > 0);
                assertTrue(s.getMax() > 0);
                assertTrue(s.getLastValue() > 0);
                return;
            }
        }
        fail("Should find Oil");
    }
    
    @Test
    public void testComputeTop10ProductAppearances() {
        List<Top10AppearanceDTO> top10 = controller.computeTop10ProductAppearances();
        assertNotNull(top10);
        assertFalse(top10.isEmpty());
    }
    
    @Test
    public void testComputeTop10CategoryAppearances() {
        List<Top10AppearanceDTO> categories = controller.computeTop10CategoryAppearances();
        assertNotNull(categories);
        assertFalse(categories.isEmpty());
    }
    
    @Test
    public void testReportEnergyHighlights() {
        List<CategoryHighlightDTO> energy = controller.reportCategoryHighlights("Energy");
        assertNotNull(energy);
    }
    
    @Test
    public void testFalseProduct() {
        ProductDTO egg = controller.getProductMeasurements("Egg");
        assertNotNull(egg);
        assertEquals("Egg", egg.getName());
        assertTrue(egg.getMeasurements().isEmpty());
    }
    
    @Test
    public void testFalseYear() {
        YearDTO falseYear = controller.getYearMeasurements(2100);
        assertNotNull(falseYear);
        assertEquals(2100, falseYear.getYear());
        assertTrue(falseYear.getMeasurements().isEmpty());
    }
}