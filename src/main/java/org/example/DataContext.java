package org.example.context;

import org.example.analysis.DataAnalysisStrategy;
import org.example.visualization.DataVisualizationStrategy;

public class DataContext {
    private DataAnalysisStrategy analysisStrategy;
    private DataVisualizationStrategy visualizationStrategy;

    public void setAnalysisStrategy(DataAnalysisStrategy strategy) {
        this.analysisStrategy = strategy;
    }
    public void setVisualizationStrategy(DataVisualizationStrategy strategy) {
        this.visualizationStrategy = strategy;
    }
    public void execute(String url) throws Exception {
        Object data = analysisStrategy.analyze(url);
        visualizationStrategy.visualize(data);
    }
}
