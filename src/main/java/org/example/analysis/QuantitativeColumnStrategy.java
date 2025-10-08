package org.example.analysis;

import java.util.List;

public class QuantitativeColumnStrategy implements ColumnAnalysisStrategy {
    @Override
    public void analyzeColumn(String columnName, List<String> values) {
        double sum = 0;
        int count = 0;
        for (String v : values) {
            try {
                sum += Double.parseDouble(v);
                count++;
            } catch (NumberFormatException ignored) {}
        }
        double mean = count > 0 ? sum / count : 0;
        System.out.println("Columna cuantitativa: " + columnName + ", media: " + mean);
    }
}

