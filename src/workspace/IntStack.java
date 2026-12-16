package workspace;

import java.util.Arrays;

// S03 - Pila LIFO de enteros . Pop devuelve -1 si está vacía. 
public final class IntStack {
    private int[] a = new int[8];
    private int n;

    public void push(int v) {
        if (n == a.length) a = Arrays.copyOf(a, a.length * 2);
        a[n++] = v;
    }

    public int pop() { return n == 0 ? -1 : a[--n]; }
    public int peek() { return n == 0 ? -1 : a[n - 1]; }
    public int size() { return n; }
}
