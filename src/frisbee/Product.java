package frisbee;

import java.util.Comparator;
import java.util.Locale;

/** Immutable representation of one catalog product. */
public final class Product {
    private final String id;
    private final String name;
    private final String category;
    private final double price;
    private final double rating;
    private final int popularity;

    // Tie-break by ID so products with the same score are ordered consistently.
    public static final Comparator<Product> BY_PRICE =
            Comparator.comparingDouble(Product::getPrice).thenComparing(Product::getId);
    public static final Comparator<Product> BY_RATING =
            Comparator.comparingDouble(Product::getRating).reversed().thenComparing(Product::getId);
    public static final Comparator<Product> BY_POPULARITY =
            Comparator.comparingInt(Product::getPopularity).reversed().thenComparing(Product::getId);

    public Product(String id, String name, String category, double price,
                   double rating, int popularity) {
        this.id = normalizeId(id);
        this.name = validateText(name, "Name");
        this.category = validateText(category, "Category");
        if (!Double.isFinite(price) || price < 0) {
            throw new IllegalArgumentException("Price must be a finite, non-negative number.");
        }
        if (!Double.isFinite(rating) || rating < 0 || rating > 5) {
            throw new IllegalArgumentException("Rating must be between 0 and 5.");
        }
        if (popularity < 0) {
            throw new IllegalArgumentException("Popularity cannot be negative.");
        }
        this.price = price == 0.0 ? 0.0 : price;
        this.rating = rating;
        this.popularity = popularity;
    }

    public static String normalizeId(String id) {
        String value = validateText(id, "Product ID").toUpperCase(Locale.ROOT);
        if (!value.matches("[A-Z0-9-]+")) {
            throw new IllegalArgumentException("ID may contain letters, digits and hyphens only.");
        }
        return value;
    }

    private static String validateText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " cannot be empty.");
        }
        if (value.contains(",") || value.contains("\n") || value.contains("\r")) {
            throw new IllegalArgumentException(field + " cannot contain a comma or new line.");
        }
        return value.trim();
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public double getPrice() { return price; }
    public double getRating() { return rating; }
    public int getPopularity() { return popularity; }

    public String toCsv() {
        return String.format(Locale.ROOT, "%s,%s,%s,%.2f,%.1f,%d",
                id, name, category, price, rating, popularity);
    }

    @Override
    public String toString() {
        return String.format(Locale.ROOT, "%-10s %-34s %-18s %10.2f MKD  %3.1f/5  %6d",
                id, name, category, price, rating, popularity);
    }
}
