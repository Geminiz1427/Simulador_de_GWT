package workspace;

/** Cola de prioridad de entradas (mínimo primero). La agenda por prioridad solo 
 * depende de esta interfaz, no de la estructura concreta. */
public interface EntryQueue {
    void insert(Entry e);
    // Extrae el mínimo o devuelve null si está vacía.
    Entry extractMin();
    int size();
    // Comparaciones de entradas realizadas hasta ahora. 
    long comparisons();
    // Tamaño máximo alcanzado (proxy del pico de memoria).
    int maxSize();
}
