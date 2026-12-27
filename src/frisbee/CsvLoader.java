package frisbee;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Reads the project's simple six-column CSV format. */
public final class CsvLoader {
    private CsvLoader() {}

    public static ProductCatalog load(Path path) throws IOException {
        List<String> lines = Files.readAllLines(path);
        if (lines.isEmpty() || !lines.get(0).equals("id,name,category,price,rating,popularity")) {
            throw new IOException("Missing or invalid CSV header.");
        }
        ProductCatalog catalog = new ProductCatalog();
        for (int i = 1; i < lines.size(); i++) {
            if (lines.get(i).isBlank()) continue;
            try {
                String[] fields = lines.get(i).split(",", -1);
                if (fields.length != 6) throw new IllegalArgumentException("Expected six fields.");
                catalog.add(new Product(fields[0], fields[1], fields[2],
                        Double.parseDouble(fields[3]), Double.parseDouble(fields[4]),
                        Integer.parseInt(fields[5])));
            } catch (IllegalArgumentException e) {
                throw new IOException("Invalid CSV line " + (i + 1) + ": " + e.getMessage(), e);
            }
        }
        return catalog;
    }
}
