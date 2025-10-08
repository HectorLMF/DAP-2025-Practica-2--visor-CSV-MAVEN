package org.example.analysis;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class QualitativeColumnStrategy implements ColumnAnalysisStrategy {
    @Override
    public void analyzeColumn(String columnName, List<String> values) {
        Map<String, Integer> counts = new HashMap<>();
        for (String v : values) {
            counts.put(v, counts.getOrDefault(v, 0) + 1);
        }
        System.out.println("Columna cualitativa: " + columnName + ", categorías: " + counts);
    }
}

