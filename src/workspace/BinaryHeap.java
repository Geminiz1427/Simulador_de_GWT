package workspace;

import java.util.Arrays;

// S07 - Min-heap binario sobre arreglo propio con comparador total. 
public final class BinaryHeap implements EntryQueue {
    private Entry[] a = new Entry[16];
    private int n;
    private long comparisons;
    private int maxSize;

    private boolean less(Entry x, Entry y) {
        comparisons++;
        return Entry.lessThan(x, y);
    }

    @Override
    public void insert(Entry e) {
        if (n == a.length) a = Arrays.copyOf(a, a.length * 2);
        a[n] = e;
        bubbleUp(n);
        n++;
        if (n > maxSize) maxSize = n;
    }

    private void bubbleUp(int i) {
        while (i > 0) {
            int p = (i - 1) / 2;
            if (less(a[i], a[p])) { swap(i, p); i = p; } else break;
        }
    }

    @Override
    public Entry extractMin() {
        if (n == 0) return null;
        Entry r = a[0];
        n--;
        a[0] = a[n];
        a[n] = null;
        if (n > 0) trickleDown(0);
        return r;
    }

    private void trickleDown(int i) {
        while (true) {
            int l = 2 * i + 1, r = l + 1, m = i;
            if (l < n && less(a[l], a[m])) m = l;
            if (r < n && less(a[r], a[m])) m = r;
            if (m == i) break;
            swap(i, m);
            i = m;
        }
    }

    private void swap(int i, int j) { Entry t = a[i]; a[i] = a[j]; a[j] = t; }

    /** Construye un heap a partir de los primeros n elementos en O(n) 
     *  TrickleDown desde el último padre. 
     * */
    public static BinaryHeap heapify(Entry[] items, int n) {
        BinaryHeap h = new BinaryHeap();
        h.a = Arrays.copyOf(items, Math.max(16, n));
        h.n = n;
        h.maxSize = n;
        for (int i = n / 2 - 1; i >= 0; i--) h.trickleDown(i);
        return h;
    }

    //Propiedad de heap: cada padre ≤ sus hijos (sin contar comparaciones). 
    public boolean isHeap() {
        for (int i = 1; i < n; i++) if (Entry.lessThan(a[i], a[(i - 1) / 2])) return false;
        return true;
    }

    @Override public int size() { return n; }
    @Override public long comparisons() { return comparisons; }
    @Override public int maxSize() { return maxSize; }
}
