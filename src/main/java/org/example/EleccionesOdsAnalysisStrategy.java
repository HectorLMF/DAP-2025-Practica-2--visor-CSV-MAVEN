package org.example.analysis;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;

public class EleccionesOdsAnalysisStrategy implements DataAnalysisStrategy {
    @Override
    public Object analyze(String url) throws Exception {
        String localPath = "data/resultados-elecciones-generales_2023.csv";
        File file = new File(localPath);
        if (!file.exists()) {
            throw new Exception("El archivo local '" + localPath + "' no existe. Descárgalo manualmente desde la URL: " + url);
        }
        List<String[]> rows = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(localPath))) {
            String line;
            while ((line = br.readLine()) != null) {
                rows.add(parseCsvLine(line));
            }
        }
        return rows;
    }

    private String[] parseCsvLine(String line) {
        List<String> result = new ArrayList<>();
        boolean inQuotes = false;
        StringBuilder sb = new StringBuilder();
        for (char c : line.toCharArray()) {
            if (c == '"') {
                inQuotes = !inQuotes;
            } else if (c == ',' && !inQuotes) {
                result.add(sb.toString());
                sb.setLength(0);
            } else {
                sb.append(c);
            }
        }
        result.add(sb.toString());
        return result.toArray(new String[0]);
    }
}
