package workspace;

// - Cola FIFO circular de enteros. Poll devuelve -1 si está vacía (los valores válidos son ≥ 0).
public final class BroadcastQueue {
    private int[] buf;
    private int head;
    private int size;

    public BroadcastQueue(int capacity) { buf = new int[Math.max(1, capacity)]; }

    // O(1) amortizado; al llenarse duplica la capacidad copiando en orden lógico (O(n))
    public void enqueue(int v) {
        if (size == buf.length) resize();
        buf[(head + size) % buf.length] = v;
        size++;
    }

    private void resize() {
        int[] newb = new int[buf.length * 2];
        for (int k = 0; k < size; k++) newb[k] = buf[(head + k) % buf.length];
        buf = newb;
        head = 0;
    }

    public int poll() {
        if (size == 0) return -1;
        int v = buf[head];
        head = (head + 1) % buf.length;
        size--;
        return v;
    }

    // Elemento en la posición lógica k =0(frente), vía índice modular.
    public int get(int k) {
        if (k < 0 || k >= size) throw new IndexOutOfBoundsException("posición " + k + ", tamaño " + size);
        return buf[(head + k) % buf.length];
    }

    public int size() { return size; }
    public int capacity() { return buf.length; }
    public int headIndex() { return head; }
    public boolean isEmpty() { return size == 0; }
}
