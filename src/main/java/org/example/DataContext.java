package org.example;

import org.example.analysis.FileAnalysisStrategy;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class DataContext {
    private FileAnalysisStrategy analysisStrategy;
    private List<String[]> data = Collections.emptyList();

    public void setAnalysisStrategy(FileAnalysisStrategy strategy) {
        this.analysisStrategy = Objects.requireNonNull(strategy, "strategy cannot be null");
    }

    public void analyze(String filePath) throws Exception {
        if (analysisStrategy == null) {
            throw new IllegalStateException("No analysis strategy set");
        }
        List<String[]> result = analysisStrategy.analyze(filePath);
        this.data = result != null ? result : Collections.emptyList();
    }

    public List<String[]> getData() {
        return data;
    }
}
