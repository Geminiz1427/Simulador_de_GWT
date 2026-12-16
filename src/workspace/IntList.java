package workspace;

import java.util.Arrays;

// Lista dinámica de enteros: arreglo con prefijo lógico (tamaño ≤ capacidad). 
public final class IntList {
    private int[] a;
    private int n;

    public IntList() { this(8); }

    public IntList(int capacity) { a = new int[Math.max(1, capacity)]; }

    public int size() { return n; }

    public void add(int v) {
        if (n == a.length) a = Arrays.copyOf(a, a.length * 2);
        a[n++] = v;
    }

    public int get(int i) {
        if (i < 0 || i >= n) throw new IndexOutOfBoundsException("índice " + i + ", tamaño " + n);
        return a[i];
    }

    public void set(int i, int v) {
        if (i < 0 || i >= n) throw new IndexOutOfBoundsException("índice " + i + ", tamaño " + n);
        a[i] = v;
    }

    // Inserta v en la posición i desplazando hacia el lado derecho 
    public void insertAt(int i, int v) {
        if (i < 0 || i > n) throw new IndexOutOfBoundsException("índice " + i + ", tamaño " + n);
        if (n == a.length) a = Arrays.copyOf(a, a.length * 2);
        System.arraycopy(a, i, a, i + 1, n - i);
        a[i] = v;
        n++;
    }

    public void removeAt(int i) {
        if (i < 0 || i >= n) throw new IndexOutOfBoundsException("índice " + i + ", tamaño " + n);
        System.arraycopy(a, i + 1, a, i, n - i - 1);
        n--;
    }

    public int indexOf(int v) {
        for (int i = 0; i < n; i++) if (a[i] == v) return i;
        return -1;
    }

    public int[] toArray() { return Arrays.copyOf(a, n); }
}
