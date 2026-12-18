package workspace;

// Ordenamiento por mezcla (estable), propio. 
public final class Sorts {
    private Sorts() { }

    /** Devuelve la permutación de índices 0..n-1 ordenada por keys ascendente; 
     * empates conservan el orden original. */
    public static int[] orderBy(int[] keys, int n) {
        int[] idx = new int[n];
        for (int i = 0; i < n; i++) idx[i] = i;
        int[] tmp = new int[n];
        mergeSort(idx, tmp, 0, n, keys);
        return idx;
    }

    /** Ordena los primeros n valores de a (ascendente). */
    public static void sort(int[] a, int n) {
        int[] tmp = new int[n];
        mergeSortValues(a, tmp, 0, n);
    }

    private static void mergeSort(int[] idx, int[] tmp, int lo, int hi, int[] keys) {
        if (hi - lo < 2) return;
        int mid = (lo + hi) >>> 1;
        mergeSort(idx, tmp, lo, mid, keys);
        mergeSort(idx, tmp, mid, hi, keys);
        int i = lo, j = mid, k = lo;
        while (i < mid && j < hi) tmp[k++] = (keys[idx[j]] < keys[idx[i]]) ? idx[j++] : idx[i++]; // estable: empate toma izquierda
        while (i < mid) tmp[k++] = idx[i++];
        while (j < hi) tmp[k++] = idx[j++];
        System.arraycopy(tmp, lo, idx, lo, hi - lo);
    }

    private static void mergeSortValues(int[] a, int[] tmp, int lo, int hi) {
        if (hi - lo < 2) return;
        int mid = (lo + hi) >>> 1;
        mergeSortValues(a, tmp, lo, mid);
        mergeSortValues(a, tmp, mid, hi);
        int i = lo, j = mid, k = lo;
        while (i < mid && j < hi) tmp[k++] = (a[j] < a[i]) ? a[j++] : a[i++];
        while (i < mid) tmp[k++] = a[i++];
        while (j < hi) tmp[k++] = a[j++];
        System.arraycopy(tmp, lo, a, lo, hi - lo);
    }
}
