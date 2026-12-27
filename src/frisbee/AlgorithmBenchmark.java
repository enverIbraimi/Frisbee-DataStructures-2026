package frisbee;

import edu.princeton.cs.algs4.BST;
import edu.princeton.cs.algs4.SeparateChainingHashST;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/** Compares the same product IDs using plain BST and a hash symbol table. */
public final class AlgorithmBenchmark {
    private static final int QUERIES = 10_000;
    private static final int ROUNDS = 7;
    private static volatile int checksum;

    private AlgorithmBenchmark() {}

    public static void main(String[] args) throws IOException {
        runAndSave(Path.of("results", "benchmark.csv"));
    }

    public static void runAndSave(Path output) throws IOException {
        List<String> rows = new ArrayList<>();
        rows.add("products,structure,median_insert_ms,median_hit_ms,median_miss_ms,queries,rounds");
        // Warm-up both structures before recording data.
        for (int i = 0; i < 3; i++) benchmark(500, false, rows);
        for (int size : new int[]{500, 1000, 5000, 10000}) {
            benchmark(size, true, rows);
        }
        if (output.getParent() != null) Files.createDirectories(output.getParent());
        Files.write(output, rows);
        System.out.println("Median times in milliseconds (insert N products, "
                + QUERIES + " hit/miss queries each, " + ROUNDS + " rounds).");
        for (String row : rows) System.out.println(row);
        System.out.println("Results written to " + output);
    }

    private static void benchmark(int n, boolean record, List<String> rows) {
        List<Product> products = new ArrayList<>();
        // Use even-numbered IDs so absent odd IDs have the same prefix and length
        // and fall throughout the key range rather than all beyond the maximum.
        List<Product> generated = DatasetGenerator.generate(n, 2026L);
        for (int i = 0; i < n; i++) {
            Product p = generated.get(i);
            products.add(new Product(String.format("F-%05d", 2 * (i + 1)), p.getName(),
                    p.getCategory(), p.getPrice(), p.getRating(), p.getPopularity()));
        }
        // Shuffle so a plain BST is not forced into a chain by sorted IDs.
        Collections.shuffle(products, new Random(17L));
        String[] hits = new String[QUERIES];
        String[] misses = new String[QUERIES];
        Random random = new Random(42L);
        for (int i = 0; i < QUERIES; i++) {
            hits[i] = products.get(random.nextInt(n)).getId();
            misses[i] = String.format("F-%05d", 2 * random.nextInt(n) + 1);
        }

        long[][] bstTimes = new long[3][ROUNDS];
        long[][] hashTimes = new long[3][ROUNDS];
        for (int r = 0; r < ROUNDS; r++) {
            // Alternate execution order to reduce order bias.
            if (r % 2 == 0) {
                measureBst(products, hits, misses, bstTimes, r);
                measureHash(products, hits, misses, hashTimes, r);
            } else {
                measureHash(products, hits, misses, hashTimes, r);
                measureBst(products, hits, misses, bstTimes, r);
            }
        }
        if (record) {
            rows.add(formatRow(n, "BST", bstTimes));
            rows.add(formatRow(n, "SeparateChainingHashST", hashTimes));
        }
    }

    private static void measureBst(List<Product> products, String[] hits, String[] misses,
                                   long[][] times, int round) {
        BST<String, Product> table = new BST<>();
        long start = System.nanoTime();
        for (Product p : products) table.put(p.getId(), p);
        times[0][round] = System.nanoTime() - start;
        int found = 0;
        start = System.nanoTime();
        for (String key : hits) if (table.get(key) != null) found++;
        times[1][round] = System.nanoTime() - start;
        validate(found, hits.length);

        found = 0;
        start = System.nanoTime();
        for (String key : misses) if (table.get(key) != null) found++;
        times[2][round] = System.nanoTime() - start;
        validate(found, 0);
    }

    private static void measureHash(List<Product> products, String[] hits, String[] misses,
                                    long[][] times, int round) {
        SeparateChainingHashST<String, Product> table = new SeparateChainingHashST<>();
        long start = System.nanoTime();
        for (Product p : products) table.put(p.getId(), p);
        times[0][round] = System.nanoTime() - start;
        int found = 0;
        start = System.nanoTime();
        for (String key : hits) if (table.get(key) != null) found++;
        times[1][round] = System.nanoTime() - start;
        validate(found, hits.length);

        found = 0;
        start = System.nanoTime();
        for (String key : misses) if (table.get(key) != null) found++;
        times[2][round] = System.nanoTime() - start;
        validate(found, 0);
    }

    private static void validate(int actual, int expected) {
        if (actual != expected) throw new IllegalStateException("Benchmark lookup returned wrong results.");
        checksum += actual; // Keep the lookup result observable.
    }

    private static double medianMs(long[] times) {
        long[] sorted = times.clone();
        java.util.Arrays.sort(sorted);
        return sorted[sorted.length / 2] / 1_000_000.0;
    }

    private static String formatRow(int size, String type, long[][] times) {
        return String.format(Locale.ROOT, "%d,%s,%.6f,%.6f,%.6f,%d,%d", size, type,
                medianMs(times[0]), medianMs(times[1]), medianMs(times[2]), QUERIES, ROUNDS);
    }
}
