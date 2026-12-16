package workspace;

/**
 * S02 (alcance reducido). Diario de borradores de una ráfaga.
 * Adaptado de la idea de clase (semana 02): SLList con head/tail y DLList con centinela.
 * No sustituye al ledger (fuente de verdad). Sirve para retirar un borrador intermedio
 * en O(1) si ya se tiene el predecesor (SL) o el nodo (DL), y en O(n) si hay que localizarlo.
 *
 * Por qué dos listas: la misma secuencia debe dejar el mismo orden de llegada.
 * Si solo se borrara por índice de arreglo, no se acreditaría la semana de referencias.
 */
public final class SignalJournal {
    /** Lista simplemente enlazada. Invariante: tail es el último nodo o null si está vacía; 
     * size cuenta nodos. 
     * */
    public static final class SLList {
        static final class Node {
            final int id;
            Node next;
            Node(int id) { this.id = id; }
        }
        private Node head, tail;
        private int n;

        public void addLast(int id) {
            Node u = new Node(id);
            if (tail == null) head = u;
            else tail.next = u;
            tail = u;
            n++;
        }

        // Quita la primera ocurrencia de id. Devuelve false si no estaba (no cambia la lista)
        public boolean drop(int id) {
            Node prev = null, u = head;
            while (u != null && u.id != id) { prev = u; u = u.next; }
            if (u == null) return false;
            if (prev == null) head = u.next;
            else prev.next = u.next;          // O(1) dado el predecesor
            if (u == tail) tail = prev;
            n--;
            return true;
        }

        public int size() { return n; }
        public int first() { return head == null ? -1 : head.id; }
        public int last() { return tail == null ? -1 : tail.id; }

        public String order() {
            StringBuilder sb = new StringBuilder();
            for (Node u = head; u != null; u = u.next) {
                if (sb.length() > 0) sb.append(',');
                sb.append(u.id);
            }
            return sb.toString();
        }
    }

    /**
     * Lista doblemente enlazada con nodo dummy.
     * Invariante de clase: dummy.next.prev == dummy y dummy.prev.next == dummy.
     * El centinela evita casos especiales al borrar el primero o el último.
     */
    public static final class DLList {
        static final class Node {
            final int id;
            Node prev, next;
            Node(int id) { this.id = id; }
        }
        private final Node dummy = new Node(0);
        private int n;

        public DLList() {
            dummy.next = dummy;
            dummy.prev = dummy;
        }

        public void addLast(int id) {
            Node u = new Node(id);
            u.prev = dummy.prev;
            u.next = dummy;
            dummy.prev.next = u;
            dummy.prev = u;
            n++;
        }

        public boolean drop(int id) {
            Node u = dummy.next;
            while (u != dummy && u.id != id) u = u.next;
            if (u == dummy) return false;
            u.prev.next = u.next;             // desconectar en O(1) una vez hallado el nodo
            u.next.prev = u.prev;
            n--;
            return true;
        }

        public int size() { return n; }
        public int first() { return dummy.next == dummy ? -1 : dummy.next.id; }
        public int last() { return dummy.prev == dummy ? -1 : dummy.prev.id; }

        // Reciprocidad de enlaces y que el recorrido inverso coincide con el directo invertido. 
        public boolean linksOk() {
            if (dummy.next.prev != dummy || dummy.prev.next != dummy) return false;
            int seen = 0;
            for (Node u = dummy.next; u != dummy; u = u.next) {
                if (u.next.prev != u || u.prev.next != u) return false;
                seen++;
            }
            return seen == n;
        }

        public String order() {
            StringBuilder sb = new StringBuilder();
            for (Node u = dummy.next; u != dummy; u = u.next) {
                if (sb.length() > 0) sb.append(',');
                sb.append(u.id);
            }
            return sb.toString();
        }
    }

    private final SLList sl = new SLList();
    private final DLList dl = new DLList();

    // Misma alta en ambas representaciones para poder comparar el orden. 
    public void record(int id) { sl.addLast(id); dl.addLast(id); }

    /**
     * Retira un borrador de las dos listas. Si el id no está, ninguna cambia.
     * Devuelve true solo si ambas lo quitaron (deben coincidir).
     */
    public boolean dropDraft(int id) {
        boolean a = sl.drop(id);
        boolean b = dl.drop(id);
        return a && b;
    }

    public SLList sl() { return sl; }
    public DLList dl() { return dl; }
    public boolean sameOrder() { return sl.order().equals(dl.order()) && sl.size() == dl.size(); }
}
