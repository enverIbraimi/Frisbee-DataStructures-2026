package frisbee;

import edu.princeton.cs.algs4.SeparateChainingHashST;
import edu.princeton.cs.algs4.RedBlackBST;
import edu.princeton.cs.algs4.MinPQ;
import edu.princeton.cs.algs4.MaxPQ;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** Catalog indexes and operations; the console is kept in a separate class. */
public final class ProductCatalog {
    // SeparateChainingHashST is Princeton's hash symbol table implementation.
    private final SeparateChainingHashST<String, Product> byId = new SeparateChainingHashST<>();
    private final SeparateChainingHashST<String, ArrayList<Product>> byName =
            new SeparateChainingHashST<>();
    // Group equal-price products together to avoid overwriting duplicates.
    private final RedBlackBST<Double, ArrayList<Product>> byPrice = new RedBlackBST<>();
    private final SeparateChainingHashST<String, Integer> searchCounts =
            new SeparateChainingHashST<>();

    public int size() { return byId.size(); }

    public void add(Product p) {
        if (p == null) throw new IllegalArgumentException("Product cannot be null.");
        if (byId.contains(p.getId())) {
            throw new IllegalArgumentException("Duplicate product ID: " + p.getId());
        }
        insertIndexes(p);
        searchCounts.put(p.getId(), 0);
    }

    private void insertIndexes(Product p) {
        byId.put(p.getId(), p);
        String nameKey = normalize(p.getName());
        ArrayList<Product> names = byName.get(nameKey);
        if (names == null) {
            names = new ArrayList<>();
            byName.put(nameKey, names);
        }
        names.add(p);
        ArrayList<Product> prices = byPrice.get(p.getPrice());
        if (prices == null) {
            prices = new ArrayList<>();
            byPrice.put(p.getPrice(), prices);
        }
        prices.add(p);
    }

    private void removeIndexes(Product p) {
        byId.delete(p.getId());
        String nameKey = normalize(p.getName());
        ArrayList<Product> names = byName.get(nameKey);
        names.remove(p);
        if (names.isEmpty()) byName.delete(nameKey);
        ArrayList<Product> prices = byPrice.get(p.getPrice());
        prices.remove(p);
        if (prices.isEmpty()) byPrice.delete(p.getPrice());
    }

    // Update the same ID and preserve the number of previous searches.
    public boolean update(Product updated) {
        if (updated == null) throw new IllegalArgumentException("Product cannot be null.");
        Product original = byId.get(updated.getId());
        if (original == null) return false;
        removeIndexes(original);
        insertIndexes(updated);
        return true;
    }

    public boolean remove(String id) {
        Product p = getProduct(id);
        if (p == null) return false;
        removeIndexes(p);
        searchCounts.delete(p.getId());
        return true;
    }

    // Internal lookup does not increase the search counter.
    public Product getProduct(String id) {
        return byId.get(Product.normalizeId(id));
    }

    public Product searchById(String id) {
        Product p = getProduct(id);
        if (p != null) countSearch(p);
        return p;
    }

    // An exact, case-insensitive match is fast via the name hash table.
    public List<Product> searchByName(String name) {
        String query = normalize(name);
        if (query.isEmpty()) throw new IllegalArgumentException("Search text cannot be empty.");
        ArrayList<Product> result = new ArrayList<>();
        ArrayList<Product> exact = byName.get(query);
        if (exact != null) {
            result.addAll(exact);
        } else {
            // If there is no exact match, allow case-insensitive partial names.
            for (String key : byName.keys()) {
                if (key.contains(query)) result.addAll(byName.get(key));
            }
        }
        for (Product p : result) countSearch(p);
        return result;
    }

    private void countSearch(Product p) {
        int count = searchCounts.get(p.getId());
        searchCounts.put(p.getId(), count + 1);
    }

    public int getSearchCount(String id) {
        Integer count = searchCounts.get(Product.normalizeId(id));
        return count == null ? 0 : count;
    }

    public List<Product> allProducts() {
        List<Product> result = new ArrayList<>();
        for (String id : byId.keys()) result.add(byId.get(id));
        return result;
    }

    public List<Product> filter(String category, double minimum, double maximum) {
        if (!Double.isFinite(minimum) || !Double.isFinite(maximum)
                || minimum < 0 || maximum < minimum) {
            throw new IllegalArgumentException("Enter a valid non-negative price range.");
        }
        String requestedCategory = normalize(category);
        List<Product> result = new ArrayList<>();
        // Range search visits only keys between the two price limits.
        for (Double price : byPrice.keys(minimum, maximum)) {
            for (Product p : byPrice.get(price)) {
                if (requestedCategory.isEmpty()
                        || normalize(p.getCategory()).equals(requestedCategory)) {
                    result.add(p);
                }
            }
        }
        return result;
    }

    public Product[] sorted(Comparator<Product> comparator) {
        Product[] products = allProducts().toArray(new Product[0]);
        MergeSorter.sort(products, comparator);
        return products;
    }

    public List<Product> cheapest(int k) {
        if (k < 1) throw new IllegalArgumentException("Top count must be positive.");
        MinPQ<Product> pq = new MinPQ<>(Product.BY_PRICE);
        for (Product p : allProducts()) pq.insert(p);
        List<Product> result = new ArrayList<>();
        while (!pq.isEmpty() && result.size() < k) result.add(pq.delMin());
        return result;
    }

    public List<Product> mostExpensive(int k) {
        return topMax(k, Product.BY_PRICE);
    }

    public List<Product> highestRated(int k) {
        return topMax(k, Product.BY_RATING.reversed());
    }

    public List<Product> mostPopular(int k) {
        return topMax(k, Product.BY_POPULARITY.reversed());
    }

    private List<Product> topMax(int k, Comparator<Product> comparator) {
        if (k < 1) throw new IllegalArgumentException("Top count must be positive.");
        MaxPQ<Product> pq = new MaxPQ<>(comparator);
        for (Product p : allProducts()) pq.insert(p);
        List<Product> result = new ArrayList<>();
        while (!pq.isEmpty() && result.size() < k) result.add(pq.delMax());
        return result;
    }

    public List<Product> mostSearched(int k) {
        Comparator<Product> order = Comparator
                .comparingInt((Product p) -> getSearchCount(p.getId()))
                .thenComparing(Product::getId, Comparator.reverseOrder());
        List<Product> result = topMax(k, order);
        result.removeIf(p -> getSearchCount(p.getId()) == 0);
        return result;
    }

    private static String normalize(String text) {
        if (text == null) throw new IllegalArgumentException("Text cannot be null.");
        return text.trim().toLowerCase(Locale.ROOT);
    }
}
