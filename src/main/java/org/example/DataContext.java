package org.example.context;

import org.example.analysis.FileAnalysisStrategy;
import java.util.List;

public class DataContext {
    private FileAnalysisStrategy analysisStrategy;
    private List<String[]> data;

    public void setAnalysisStrategy(FileAnalysisStrategy strategy) {
        this.analysisStrategy = strategy;
    }
    public void analyze(String filePath) throws Exception {
        Object result = analysisStrategy.analyze(filePath);
        this.data = (List<String[]>) result;
    }
    public List<String[]> getData() {
        return data;
    }
}
