package org.example.analysis;

import java.util.List;

public interface FileAnalysisStrategy {
    List<String[]> analyze(String filePath) throws Exception;
}
