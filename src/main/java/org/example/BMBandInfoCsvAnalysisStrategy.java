package org.example.analysis;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;

public class BMBandInfoCsvAnalysisStrategy implements DataAnalysisStrategy {
    private String csvPath = "data/bm-bandInfo.csv";

    public BMBandInfoCsvAnalysisStrategy() {}
    public BMBandInfoCsvAnalysisStrategy(String csvPath) {
        if (csvPath != null && !csvPath.isEmpty()) {
            this.csvPath = csvPath;
        }
    }

    @Override
    public Object analyze(String url) throws Exception {
        String localPath = (csvPath != null) ? csvPath : "data/bm-bandInfo.csv";
        File file = new File(localPath);
        if (!file.exists()) {
            throw new Exception("El archivo local '" + localPath + "' no existe. Colócalo manualmente en la carpeta /data.");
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
        char separator = line.contains(";") ? ';' : ',';
        for (char c : line.toCharArray()) {
            if (c == '"') {
                inQuotes = !inQuotes;
            } else if (c == separator && !inQuotes) {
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
