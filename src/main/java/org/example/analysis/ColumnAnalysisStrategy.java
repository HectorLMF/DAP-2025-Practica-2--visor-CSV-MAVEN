package org.example.analysis;

import java.util.List;

public interface ColumnAnalysisStrategy {
    void analyzeColumn(String columnName, List<String> values);
}

