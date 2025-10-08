package org.example;

import org.example.analysis.CsvAnalysisStrategy;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class CsvAnalysisStrategyTest {
    @Test
    public void testAnalyzeCsv() throws Exception {
        CsvAnalysisStrategy strategy = new CsvAnalysisStrategy();
        List<String[]> result = strategy.analyze("src/test/resources/test.csv");
        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals("Name", result.get(0)[0]); // Suponiendo que la cabecera es "Name"
    }
}

