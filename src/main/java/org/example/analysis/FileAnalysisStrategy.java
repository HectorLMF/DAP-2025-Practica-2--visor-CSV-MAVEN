package org.example.analysis;

public interface FileAnalysisStrategy {
    Object analyze(String filePath) throws Exception;
}

