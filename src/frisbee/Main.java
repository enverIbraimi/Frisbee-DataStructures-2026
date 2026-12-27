package frisbee;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

/** Menu-driven console application for the Frisbee catalog. */
public final class Main {
    private final ProductCatalog catalog;
    private final Scanner scanner;

    private Main(ProductCatalog catalog, Scanner scanner) {
        this.catalog = catalog;
        this.scanner = scanner;
    }

    public static void main(String[] args) {
        Path file = args.length > 0 ? Path.of(args[0]) : Path.of("data", "products.csv");
        try {
            ProductCatalog products = CsvLoader.load(file);
            System.out.println("Loaded " + products.size() + " simulated products from " + file);
            new Main(products, new Scanner(System.in)).run();
        } catch (IOException e) {
            System.err.println("Could not load the dataset: " + e.getMessage());
            System.err.println("Run DatasetGenerator first, or check the working directory.");
        }
    }

    private void run() {
        while (true) {
            printMenu();
            if (!scanner.hasNextLine()) return;
            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> add();
                    case "2" -> update();
                    case "3" -> remove();
                    case "4" -> searchId();
                    case "5" -> searchName();
                    case "6" -> filter();
                    case "7" -> sort();
                    case "8" -> show(catalog.highestRated(topCount()));
                    case "9" -> show(catalog.cheapest(topCount()));
                    case "10" -> show(catalog.mostExpensive(topCount()));
                    case "11" -> showPopularSearches();
                    case "12" -> show(catalog.mostPopular(topCount()));
                    case "13" -> AlgorithmBenchmark.runAndSave(Path.of("results", "benchmark.csv"));
                    case "14" -> show(catalog.allProducts());
                    case "0" -> {
                        System.out.println("Thank you for using Frisbee Product System.");
                        return;
                    }
                    default -> System.out.println("Invalid option. Try again.");
                }
            } catch (IllegalArgumentException | IOException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (java.util.NoSuchElementException e) {
                System.out.println("Input ended.");
                return;
            }
        }
    }

    private void printMenu() {
        System.out.println("\n====================================================");
        System.out.println("             FRISBEE PRODUCT SYSTEM");
        System.out.println("             Catalog size: " + catalog.size());
        System.out.println("====================================================");
        System.out.println(" 1. Add product             8. Highest rated products");
        System.out.println(" 2. Update product          9. Cheapest products");
        System.out.println(" 3. Remove product         10. Most expensive products");
        System.out.println(" 4. Search by ID           11. Most frequently searched");
        System.out.println(" 5. Search by name         12. Most popular products");
        System.out.println(" 6. Filter products        13. BST vs HashST benchmark");
        System.out.println(" 7. Sort products           0. Exit");
        System.out.println("14. List all products");
        System.out.print("Select option: ");
    }

    private String ask(String message) {
        System.out.print(message);
        return scanner.nextLine().trim();
    }

    private double askDouble(String message) {
        return Double.parseDouble(ask(message));
    }

    private int askInt(String message) {
        return Integer.parseInt(ask(message));
    }

    private int topCount() {
        int k = askInt("How many products? ");
        if (k < 1) throw new IllegalArgumentException("Enter a positive number.");
        return k;
    }

    private Product readProduct(String id) {
        return new Product(id, ask("Product name: "), ask("Category: "),
                askDouble("Price (MKD): "), askDouble("Rating (0-5): "),
                askInt("Popularity (0 or higher): "));
    }

    private void add() {
        String id = ask("New product ID: ");
        catalog.add(readProduct(id));
        System.out.println("Product added successfully.");
    }

    private void update() {
        String id = ask("ID to update: ");
        Product existing = catalog.getProduct(id);
        if (existing == null) {
            System.out.println("Product not found.");
            return;
        }
        System.out.println("Current: " + existing);
        catalog.update(readProduct(id));
        System.out.println("Product updated successfully.");
    }

    private void remove() {
        String id = ask("ID to remove: ");
        System.out.println(catalog.remove(id) ? "Product removed." : "Product not found.");
    }

    private void searchId() {
        Product product = catalog.searchById(ask("Product ID: "));
        if (product == null) System.out.println("Product not found.");
        else show(List.of(product));
    }

    private void searchName() {
        show(catalog.searchByName(ask("Product name or part of name: ")));
    }

    private void filter() {
        System.out.println("Available dataset categories: " + String.join(", ", DatasetGenerator.CATEGORIES));
        String category = ask("Category (blank means all): ");
        double min = askDouble("Minimum price (MKD): ");
        double max = askDouble("Maximum price (MKD): ");
        List<Product> result = catalog.filter(category, min, max);
        Product[] ordered = result.toArray(new Product[0]);
        MergeSorter.sort(ordered, Product.BY_PRICE);
        show(Arrays.asList(ordered));
    }

    private void sort() {
        System.out.println("1. Price (low to high)  2. Rating (high to low)  3. Popularity (high to low)");
        switch (ask("Sort by: ")) {
            case "1" -> show(Arrays.asList(catalog.sorted(Product.BY_PRICE)));
            case "2" -> show(Arrays.asList(catalog.sorted(Product.BY_RATING)));
            case "3" -> show(Arrays.asList(catalog.sorted(Product.BY_POPULARITY)));
            default -> System.out.println("Invalid sort option.");
        }
    }

    private void showPopularSearches() {
        List<Product> result = catalog.mostSearched(topCount());
        if (result.isEmpty()) {
            System.out.println("No successful searches recorded yet.");
            return;
        }
        for (Product p : result) {
            System.out.println(p.getId() + " | " + p.getName() + " | searches: "
                    + catalog.getSearchCount(p.getId()));
        }
    }

    private static void show(List<Product> products) {
        if (products.isEmpty()) {
            System.out.println("No matching products found.");
            return;
        }
        System.out.printf("%-10s %-34s %-18s %14s  %6s  %6s%n",
                "ID", "NAME", "CATEGORY", "PRICE", "RATING", "POPULAR");
        System.out.println("-".repeat(100));
        for (Product p : products) System.out.println(p);
        System.out.println("Total results: " + products.size());
    }
}
