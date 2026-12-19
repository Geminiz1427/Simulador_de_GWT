package workspace;

/**
 * Extensión CS166: pairing heap (Fredman, Sedgewick, Sleator, Tarjan, 1986).
 * Heap enlazado de mínimo. Misma interfaz EntryQueue que el heap binario, así la agenda
 * no cambia de política: solo cambia el costo de insertar y extraer.
 *
 * insert funde el nodo nuevo con la raíz (O(1) estructural).
 * extractMin hace el emparejamiento en dos pasadas de los hijos de la raíz
 * (amortizado; el peor caso de una extracción puede ser lineal en el número de hijos).
 * No hay decrease-key explícito: las actualizaciones de prioridad siguen el borrado perezoso
 * de BroadcastAgenda (se inserta una versión nueva y se descarta la vieja al extraer).
 */
public final class PairingHeap implements EntryQueue {
    private static final class Node {
        final Entry e;
        Node child, next, prev;
        Node(Entry e) { this.e = e; }
    }

    private Node root;
    private int n;
    private int maxSize;
    private long comparisons;

    private boolean less(Entry a, Entry b) {
        comparisons++;
        return Entry.lessThan(a, b);
    }

    /** Funde dos heaps. El menor queda de raíz y el otro cuelga como primer hijo. */
    private Node meld(Node a, Node b) {
        if (a == null) return b;
        if (b == null) return a;
        if (less(b.e, a.e)) { Node t = a; a = b; b = t; }
        b.next = a.child;
        if (a.child != null) a.child.prev = b;
        a.child = b;
        b.prev = a;
        return a;
    }

    @Override public void insert(Entry e) {
        root = meld(root, new Node(e));
        n++;
        if (n > maxSize) maxSize = n;
    }

    @Override public Entry extractMin() {
        if (root == null) return null;
        Entry out = root.e;
        root = pair(root.child);
        n--;
        return out;
    }

    /**
     * Dos pasadas sobre la lista de hijos de la raíz eliminada, sin arreglos auxiliares:
     * 1) de izquierda a derecha se funden los hermanos de a pares; cada ganador se apila reutilizando su campo next;
     * 2) se desapila (el último par primero) fundiendo cada ganador con el acumulado, de derecha a izquierda.
     * Costo extra de memoria O(1). Las comparaciones son las mismas que con un arreglo de ganadores.
     */
    private Node pair(Node first) {
        Node winners = null;
        Node u = first;
        while (u != null) {
            Node a = u;
            Node b = u.next;
            Node nxt = b == null ? null : b.next;
            a.next = a.prev = null;
            if (b != null) { b.next = b.prev = null; }
            Node w = meld(a, b);
            w.next = winners;
            winners = w;
            u = nxt;
        }
        Node r = null;
        while (winners != null) {
            Node w = winners;
            winners = w.next;
            w.next = null;
            r = meld(w, r);
        }
        return r;
    }

    @Override public int size() { return n; }
    @Override public long comparisons() { return comparisons; }
    @Override public int maxSize() { return maxSize; }
}
