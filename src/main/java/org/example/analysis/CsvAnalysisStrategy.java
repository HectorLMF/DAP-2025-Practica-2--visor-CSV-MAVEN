package org.example.analysis;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;

public class CsvAnalysisStrategy implements FileAnalysisStrategy {
    private String[] parseCsvLine(String line) {
        List<String> result = new ArrayList<>();
        boolean inQuotes = false;
        boolean inParens = false;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                inQuotes = !inQuotes;
                sb.append(c);
            } else if (c == '(' && !inQuotes) {
                inParens = true;
                sb.append(c);
            } else if (c == ')' && !inQuotes) {
                inParens = false;
                sb.append(c);
            } else if ((c == ',' || c == ';') && !inQuotes && !inParens) {
                result.add(sb.toString().replaceAll("^\"|\"$", ""));
                sb.setLength(0);
            } else {
                sb.append(c);
            }
        }
        result.add(sb.toString().replaceAll("^\"|\"$", ""));
        return result.toArray(new String[0]);
    }

    @Override
    public List<String[]> analyze(String filePath) throws Exception {
        List<String[]> rows = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                rows.add(parseCsvLine(line));
            }
        }
        return rows;
    }
}
