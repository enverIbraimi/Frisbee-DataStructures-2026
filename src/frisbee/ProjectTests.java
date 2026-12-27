package frisbee;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.ArrayList;

/** Lightweight automated tests; no additional dependencies needed. */
public final class ProjectTests {
    private static int passed;
    private static final List<String> results = new ArrayList<>();
    private ProjectTests() {}

    public static void main(String[] args) throws Exception {
        test("Add and ID lookup", () -> {
            ProductCatalog c = sample();
            check(c.size() == 3, "Wrong size");
            check(c.searchById("f-1").getName().equals("Compact Stroller"), "ID lookup failed");
        });
        test("Exact and partial name searches", () -> {
            ProductCatalog c = sample();
            check(c.searchByName("compact stroller").size() == 2, "Exact duplicates lost");
            check(c.searchByName("stroller").size() == 2, "Partial search failed");
        });
        test("Duplicate ID rejected", () -> {
            ProductCatalog c = sample();
            expectInvalid(() -> c.add(new Product("F-1", "Duplicate", "Cribs", 10, 4, 1)));
            check(c.size() == 3, "Duplicate changed catalog size");
        });
        test("Update price/name indexes and preserve search count", () -> {
            ProductCatalog c = sample();
            c.searchById("F-1");
            check(c.update(new Product("F-1", "Modern Stroller", "Strollers", 100, 3.5, 1)), "Update failed");
            check(c.getSearchCount("F-1") == 1, "Search count was reset");
            check(c.filter("", 100, 100).size() == 1, "New price absent");
            check(c.searchByName("Compact Stroller").size() == 1, "Old name index stale");
            check(c.filter("", 200, 200).size() == 1, "Old price index stale");
            check(!c.update(new Product("F-99", "Unknown", "Cribs", 100, 4, 1)), "Unknown update succeeded");
        });
        test("Remove existing and unknown IDs", () -> {
            ProductCatalog c = sample();
            check(c.remove("F-1"), "Remove failed");
            check(c.searchById("F-1") == null, "Removed ID still searchable");
            check(c.filter("", 200, 200).size() == 1, "Shared price bucket damaged");
            check(!c.remove("F-99"), "Unknown remove succeeded");
        });
        test("Category and inclusive range with duplicate price", () -> {
            ProductCatalog c = sample();
            check(c.filter("Strollers", 200, 200).size() == 2, "Range/category issue");
            check(c.filter("Cribs", 200, 200).isEmpty(), "Wrong category");
            check(c.filter("", 200, 300).size() == 3, "Boundary issue");
        });
        test("Merge sort by price, rating and popularity", () -> {
            ProductCatalog c = sample();
            Product[] price = c.sorted(Product.BY_PRICE);
            check(price[0].getPrice() == 200 && price[2].getPrice() == 300, "Price order wrong");
            check(c.sorted(Product.BY_RATING)[0].getId().equals("F-2"), "Rating order wrong");
            check(c.sorted(Product.BY_POPULARITY)[0].getId().equals("F-3"), "Popularity order wrong");
            Product[] empty = {};
            MergeSorter.sort(empty, Product.BY_PRICE);
        });
        test("MinPQ and MaxPQ rankings", () -> {
            ProductCatalog c = sample();
            check(c.cheapest(1).get(0).getPrice() == 200, "Cheapest wrong");
            check(c.mostExpensive(1).get(0).getPrice() == 300, "Expensive wrong");
            check(c.highestRated(1).get(0).getId().equals("F-2"), "Rating wrong");
            check(c.mostPopular(1).get(0).getId().equals("F-3"), "Popularity wrong");
            check(c.cheapest(20).size() == 3, "Oversized top-k wrong");
        });
        test("Frequency counts track only successful user searches", () -> {
            ProductCatalog c = sample();
            c.searchById("F-1");
            c.searchById("F-1");
            c.searchByName("Compact Stroller");
            c.searchById("F-99");
            check(c.getSearchCount("F-1") == 3, "Wrong count F-1");
            check(c.getSearchCount("F-2") == 1, "Wrong count F-2");
            check(c.mostSearched(10).size() == 2 && c.mostSearched(1).get(0).getId().equals("F-1"), "Wrong ranking");
        });
        test("Empty catalog, unknown input and invalid fields", () -> {
            ProductCatalog c = new ProductCatalog();
            check(c.searchById("UNKNOWN") == null && c.searchByName("missing").isEmpty(), "Unknown search failed");
            check(c.cheapest(5).isEmpty() && c.filter("", 0, 100).isEmpty(), "Empty catalog failed");
            expectInvalid(() -> c.searchByName(" "));
            expectInvalid(() -> c.filter("", 100, 1));
            expectInvalid(() -> c.cheapest(0));
            expectInvalid(() -> new Product("F-2", "Name", "Category", -1, 4, 1));
            expectInvalid(() -> new Product("F-2", "Name", "Category", 10, 6, 1));
            expectInvalid(() -> new Product("F-2", " ", "Category", 10, 3, 1));
        });
        test("CSV dataset contains at least 500 rows and 10 categories", () -> {
            ProductCatalog c = CsvLoader.load(Path.of("data", "products.csv"));
            Set<String> categories = new HashSet<>();
            for (Product p : c.allProducts()) categories.add(p.getCategory());
            check(c.size() >= 500, "Too few products");
            check(categories.size() >= 10, "Too few categories");
        });
        test("Generator and malformed CSV validation", () -> {
            check(DatasetGenerator.generate(10, 1L).size() == 10, "Generator failed");
            Path temp = Files.createTempFile("frisbee-invalid", ".csv");
            try {
                Files.writeString(temp, "id,name,category,price,rating,popularity\nBAD,invalid");
                try {
                    CsvLoader.load(temp);
                    throw new AssertionError("Malformed CSV accepted");
                } catch (IOException expected) {
                    check(expected.getMessage().contains("line 2"), "Missing CSV error location");
                }
            } finally {
                Files.deleteIfExists(temp);
            }
        });
        String summary = "PASS: " + passed + " of 12 tests";
        results.add(summary);
        System.out.println(summary);
        Files.createDirectories(Path.of("results"));
        Files.write(Path.of("results", "tests.txt"), results);
    }

    private static ProductCatalog sample() {
        ProductCatalog c = new ProductCatalog();
        c.add(new Product("F-1", "Compact Stroller", "Strollers", 200, 4.0, 30));
        c.add(new Product("F-2", "Compact Stroller", "Strollers", 200, 4.9, 20));
        c.add(new Product("F-3", "Baby Crib", "Cribs", 300, 4.5, 100));
        return c;
    }

    @FunctionalInterface
    private interface TestCase { void run() throws Exception; }

    private static void test(String name, TestCase action) throws Exception {
        action.run();
        passed++;
        String line = "PASS " + passed + ": " + name;
        results.add(line);
        System.out.println(line);
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private static void expectInvalid(Runnable action) {
        try {
            action.run();
            throw new AssertionError("Expected IllegalArgumentException.");
        } catch (IllegalArgumentException expected) {
            // Correct rejection of invalid input.
        }
    }
}
