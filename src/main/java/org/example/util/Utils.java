package org.example.util;

import java.io.File;
import java.io.InputStream;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

public final class Utils {
    private Utils() {}

    public static boolean isNumeric(String str) {
        if (str == null) return false;
        str = str.trim().replace("%", "").replace(" ", "");
        if (str.isEmpty()) return false;
        try {
            Double.parseDouble(str.replace(",", "."));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public static boolean isBoolean(String str) {
        if (str == null) return false;
        return str.equalsIgnoreCase("true") || str.equalsIgnoreCase("false");
    }

    public static List<String> detectDatasets(String dataDir) {
        List<String> datasets = new ArrayList<>();
        File dir = new File(dataDir);
        File[] files = dir.listFiles((d, name) -> name.toLowerCase().endsWith(".csv"));
        if (files != null) {
            for (File f : files) datasets.add(f.getName());
        }
        return datasets;
    }

    public static void downloadUrlToFile(URL url, Path dest) throws IOException {
        try (InputStream in = url.openStream()) {
            Files.copy(in, dest, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}

