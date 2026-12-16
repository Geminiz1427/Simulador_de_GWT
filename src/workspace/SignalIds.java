package workspace;

/**
 * S08/S09 - Tabla hash con encadenamiento , clave int → valor int (≥ 0).
 * Capacidad potencia de 2; α = n/m factor de carga; 
 * crece (rehash por reinserción de nodos) cuando n+1 > m.
 */
public final class SignalIds {
    private static final class Node {
        final int key;
        int value;
        Node next;
        Node(int key, int value, Node next) { this.key = key; this.value = value; this.next = next; }
    }

    private Node[] buckets;         // en cada bucket se guarda una cadena de nodos
    private int n;
    private final boolean mix;
    private int rehashes;

    public SignalIds() { this(16, true); }

    /** @param capacity potencia de 2; 
     *  @param mix false = dispersión identidad (útil para forzar colisiones en pruebas). 
     * */
    public SignalIds(int capacity, boolean mix) {
    /**El operador & compara los bits uno a uno y devuelve un numero cuyos bits son 1 cuando
      * ambos bits comparados son 1, caso contrario es 0. Además notemos que toda potencia de 2
      * tiene un unico 1 y el resto de bits son 0, al restar 1 los bits de la derecha al unico bit 1
      * se vuelven 1 y el unico bit 1(antes de restar) pasa a ser 0. Al aplicar & entre el número 
      * y su resultante al restar 1, este debe dar 0(de ser potencia de 2, mayor que 1)
      * ejemplo: Si capacity= 100(binario) entonces capacity -1= 011, al aplicar el operador resulta 0.
    **/
        if (capacity < 1 || (capacity & (capacity - 1)) != 0) throw new IllegalArgumentException("capacidad debe ser potencia de 2");
        this.buckets = new Node[capacity];
        this.mix = mix;
    }
    /* El operador ^(XOR) compara los bits, de ambos numeros uno a uno, y devuelve 1 cuando ambos bits
    *  comparados son distintos, caso contrario 0.
    *
    */
    private static int mixHash(int k) {
        int h = k * 0x9E3779B1;
        return h ^ (h >>> 16);
    }

    private int indexIn(int key, int m) { return (mix ? mixHash(key) : key) & (m - 1); }

    public int bucketOf(int key) { return indexIn(key, buckets.length); }

    /** Agrega (key,value) si la clave es nueva. Devuelve false si ya existía, 
     * no modifica la tabla, ni la capacidad. 
     * */
    public boolean add(int key, int value) {
        if (contains(key)) return false;
        if (n + 1 > buckets.length) growIndex();        //política de crecimiento(α<=1)
        int b = indexIn(key, buckets.length);
        buckets[b] = new Node(key, value, buckets[b]);  //Se pasa el primer nodo antes de insertar, para que apunte al antiguo primer nodo
        n++;
        return true;
    }

    public boolean contains(int key) { return find(key) != null; }

    /** Valor asociado o -1 si no existe. */
    public int get(int key) {
        Node x = find(key);
        return x == null ? -1 : x.value;
    }

    private Node find(int key) {
        for (Node x = buckets[indexIn(key, buckets.length)]; x != null; x = x.next){ 
            if (x.key == key) return x;
        }
        return null;
    }
    /*  Note que no se usa find. Esto debido a que unicamente guardamos next, no sirve de mucho
     *  encontrar el nodo, si lo que deseo es remover el nodo.
     */
    public boolean remove(int key) {
        int b = indexIn(key, buckets.length);
        Node prev = null;
        // Recorre toda la lista, hasta encontrar al nodo, siempre guardando el previo(para remover x)
        for (Node x = buckets[b]; x != null; prev = x, x = x.next) {
            if (x.key == key) {
                if (prev == null) buckets[b] = x.next;  //x.next pasa a ser el primero 
                else prev.next = x.next;                //desconecta a x
                n--;
                return true;
            }
        }
        return false;
    }

    /** Duplica la capacidad y reubica cada nodo existente (Θ(n+m), sin búsquedas por duplicados). */
    private void growIndex() {
        Node[] nb = new Node[buckets.length * 2];
        for (int b = 0; b < buckets.length; b++) {
            Node x = buckets[b];
            //Recorre el bucket. Si esta vacio, no entra.
            while (x != null) {
                Node next = x.next; //Almacena el siguiente, pues al insertar en el nuevo bucket, se modificará next
                int nbIndex = indexIn(x.key, nb.length);
                x.next = nb[nbIndex];//Conecta x con el primer elemento del bucket
                nb[nbIndex] = x;     //Inserta x como el primero
                x = next;            //Actualiza x para recorrer todo el bucket de la tabla antigua   
            }
        }
        buckets = nb;
        rehashes++;
    }

    public int size() { return n; }
    public int capacity() { return buckets.length; }
    public int rehashCount() { return rehashes; }

    /** Verifica cada nodo está en el bucket que le corresponde, no hay claves repetidas y
     *  el conteo coincide con n. 
     * */
    public boolean checkInvariant() {
        int count = 0;
        for (int b = 0; b < buckets.length; b++) {
            for (Node x = buckets[b]; x != null; x = x.next) {
                if (indexIn(x.key, buckets.length) != b) return false;
                for (Node y = x.next; y != null; y = y.next){
                    if (y.key == x.key) return false;
                }
                count++;
            }
        }
        return count == n;
    }
}
