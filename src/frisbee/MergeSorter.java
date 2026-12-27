package frisbee;

import java.util.Comparator;

/** Core algorithm implemented from scratch: stable, top-down merge sort. */
public final class MergeSorter {
    private MergeSorter() {}

    public static void sort(Product[] products, Comparator<Product> comparator) {
        Product[] auxiliary = new Product[products.length];
        sort(products, auxiliary, 0, products.length - 1, comparator);
    }

    private static void sort(Product[] a, Product[] aux, int lo, int hi,
                             Comparator<Product> comparator) {
        if (hi <= lo) return;
        int mid = lo + (hi - lo) / 2;
        sort(a, aux, lo, mid, comparator);
        sort(a, aux, mid + 1, hi, comparator);
        merge(a, aux, lo, mid, hi, comparator);
    }

    private static void merge(Product[] a, Product[] aux, int lo, int mid, int hi,
                              Comparator<Product> comparator) {
        // Copy the entire range before overwriting it.
        for (int k = lo; k <= hi; k++) aux[k] = a[k];
        int left = lo;
        int right = mid + 1;

        for (int k = lo; k <= hi; k++) {
            if (left > mid) {
                a[k] = aux[right++];
            } else if (right > hi) {
                a[k] = aux[left++];
            } else if (comparator.compare(aux[left], aux[right]) <= 0) {
                a[k] = aux[left++]; // Equal elements come from the left first: stable.
            } else {
                a[k] = aux[right++];
            }
        }
    }
}
