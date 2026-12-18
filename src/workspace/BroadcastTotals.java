package workspace;

/**
 * S10. Acumulados de difusión: frecuencia por módulo (Map) y receptores únicos (Set).
 * Semanas 08 y 10: el Map es una tabla con encadenamiento (no java.util.HashMap).
 * Hay dos Sets de receptores con la misma interfaz: uno hash (SignalIds, S08/S09)
 *  y uno ordenado (AVL de S06, BalancedSignals). Ambos solo guardan pertenencia por id de módulo 
 *  y deben dar el mismo conteo.
 *
 * Por qué un Set: dos caminos BFS al mismo receptor no deben contarlo dos veces.
 * La frecuencia del módulo origen sí aumenta en cada difusión que sale de él.
 */
public final class BroadcastTotals {
    private static final class Node {
        final int key;
        int value;
        Node next;
        Node(int key, int value, Node next) { this.key = key; this.value = value; this.next = next; }
    }

    private Node[] buckets = new Node[16];
    private int n;

    private int index(int key) {
        int h = key * 0x9E3779B1;
        h ^= h >>> 16;
        return h & (buckets.length - 1);
    }

    // put: si la clave existe, reemplaza el valor (actualización). 
    public void put(int key, int value) {
        int b = index(key);
        for (Node x = buckets[b]; x != null; x = x.next) {
            if (x.key == key) { x.value = value; return; }
        }
        if (n + 1 > buckets.length) grow();
        b = index(key);
        buckets[b] = new Node(key, value, buckets[b]);
        n++;
    }

    public boolean containsKey(int key) {
        for (Node x = buckets[index(key)]; x != null; x = x.next) if (x.key == key) return true;
        return false;
    }

    // get: -1 si la clave no está (ausencia explícita, no un cero ambiguo). 
    public int get(int key) {
        for (Node x = buckets[index(key)]; x != null; x = x.next) if (x.key == key) return x.value;
        return -1;
    }

    public void addFrequency(int module) {
        int cur = get(module);
        put(module, cur < 0 ? 1 : cur + 1);
    }

    private void grow() {
        Node[] old = buckets;
        buckets = new Node[old.length * 2];
        n = 0;
        for (Node head : old) for (Node x = head; x != null; x = x.next) put(x.key, x.value);
    }

    // Set hash de receptores ya vistos en una difusión. 
    public static final class ReceiverSet {
        private final SignalIds ids = new SignalIds();
        public boolean add(int module) { return ids.add(module, 1); }
        public boolean contains(int module) { return ids.contains(module); }
        public int size() { return ids.size(); }
    }

// Set ordenado de receptores: AVL (S06). Mismo contrato que ReceiverSet, costo O(log n) por operación. 
    public static final class OrderedReceiverSet {
        private final BalancedSignals tree = new BalancedSignals();
        public boolean add(int module) { return tree.add(module); }
        public boolean contains(int module) { return tree.contains(module); }
        public int size() { return tree.size(); }
    }

    /*
     * Cuenta receptores distintos. Si el mismo módulo llega por dos caminos, size no sube dos veces.
     * También suma una frecuencia al módulo origen.
     */
    public int countByModule(int origin, int[] reached) {
        addFrequency(origin);
        ReceiverSet set = new ReceiverSet();
        if (reached != null) for (int m : reached) if (m != origin) set.add(m);
        return set.size();
    }

    // Igual que countByModule pero con el Set ordenado AVL (para contrastar ambos Sets). 
    public int countByModuleOrdered(int origin, int[] reached) {
        addFrequency(origin);
        OrderedReceiverSet set = new OrderedReceiverSet();
        if (reached != null) for (int m : reached) if (m != origin) set.add(m);
        return set.size();
    }

    public int mapSize() { return n; }
}
