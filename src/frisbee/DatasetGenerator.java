package frisbee;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Reproducible simulated data; not real Frisbee inventory or ratings. */
public final class DatasetGenerator {
    public static final String[] CATEGORIES = {
            "Strollers", "Car Seats", "Highchairs", "Walkers", "Cribs",
            "Swings", "Bath Accessories", "Feeding Sets", "Ride-on Toys", "Baby Textiles"
    };
    private static final String[] NAMES = {
            "Compact Stroller", "Child Car Seat", "Baby Highchair", "Baby Walker",
            "Baby Crib", "Electric Swing", "Baby Bath Set", "Feeding Set",
            "Ride-on Car", "Baby Blanket"
    };
    private static final String[] COLORS = {"Beige", "Grey", "Pink", "Blue", "Green", "White"};
    private static final int[] BASE_PRICES = {4800, 3500, 2490, 1900, 6900, 3990, 1090, 690, 2900, 450};

    private DatasetGenerator() {}

    public static List<Product> generate(int size, long seed) {
        if (size < 0) throw new IllegalArgumentException("Size cannot be negative.");
        Random random = new Random(seed);
        List<Product> result = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            int c = i % CATEGORIES.length;
            String name = NAMES[c] + " " + COLORS[random.nextInt(COLORS.length)]
                    + " Model " + (i / CATEGORIES.length + 1);
            int price = BASE_PRICES[c] + random.nextInt(40) * 100;
            double rating = (20 + random.nextInt(31)) / 10.0;
            int popularity = random.nextInt(1001);
            result.add(new Product(String.format("F-%05d", i + 1), name, CATEGORIES[c],
                    price, rating, popularity));
        }
        return result;
    }

    public static void write(Path path, List<Product> products) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add("id,name,category,price,rating,popularity");
        for (Product p : products) lines.add(p.toCsv());
        if (path.getParent() != null) Files.createDirectories(path.getParent());
        Files.write(path, lines);
    }

    public static void main(String[] args) throws IOException {
        int size = args.length > 0 ? Integer.parseInt(args[0]) : 600;
        Path path = args.length > 1 ? Path.of(args[1]) : Path.of("data", "products.csv");
        write(path, generate(size, 2026L));
        System.out.println("Generated " + size + " simulated products in " + path);
    }
}
