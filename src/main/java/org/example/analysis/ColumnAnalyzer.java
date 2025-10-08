package org.example.analysis;

import java.util.ArrayList;
import java.util.List;

public class ColumnAnalyzer {
    public void analyzeColumns(List<String[]> data) {
        if (data == null || data.isEmpty()) return;
        String[] headers = data.get(0);
        int cols = headers.length;
        List<List<String>> columns = new ArrayList<>();
        for (int i = 0; i < cols; i++) columns.add(new ArrayList<>());
        for (int r = 1; r < data.size(); r++) {
            String[] row = data.get(r);
            for (int c = 0; c < cols; c++) {
                if (c < row.length) columns.get(c).add(row[c]);
            }
        }
        for (int c = 0; c < cols; c++) {
            String columnName = headers[c];
            List<String> values = columns.get(c);
            ColumnAnalysisStrategy strategy = detectStrategy(values);
            strategy.analyzeColumn(columnName, values);
        }
    }
    private ColumnAnalysisStrategy detectStrategy(List<String> values) {
        int numeric = 0, total = 0;
        for (String v : values) {
            total++;
            try {
                Double.parseDouble(v);
                numeric++;
            } catch (NumberFormatException ignored) {}
        }
        if (total > 0 && numeric > total * 0.8) {
            return new QuantitativeColumnStrategy();
        } else {
            return new QualitativeColumnStrategy();
        }
    }
}
