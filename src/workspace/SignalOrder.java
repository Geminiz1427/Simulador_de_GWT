package workspace;

/**
 * S04 y S05 (alcance reducido). Réplica ordenada de señales por la clave (tick, id).
 * BST de búsqueda con enlace al padre, como en las semanas 04 y 05 del curso.
 * No es la agenda de despacho: solo indexa la cronología para buscar y retirar caducadas.
 *
 * Orden total: menor tick primero; a igual tick, menor id. Así dos señales del mismo tick
 * no se fusionan (el id las distingue). Una clave repetida se rechaza.
 */
public final class SignalOrder {
    static final class Node {
        final int tick, id;
        Node left, right, parent;
        Node(int tick, int id, Node parent) { this.tick = tick; this.id = id; this.parent = parent; }
    }

    private Node root;
    private int n;
    private int lastRemoved; // cuántas bajas reales hizo la última llamada a removeExpired

    public int size() { return n; }

    private static int cmp(int tick, int id, Node u) {
        if (tick != u.tick) return tick < u.tick ? -1 : 1;
        if (id != u.id) return id < u.id ? -1 : 1;
        return 0;
    }

    // Alta O(h). false si la clave ya existía (no se inserta un duplicado). 
    public boolean insert(int tick, int id) {
        if (root == null) { root = new Node(tick, id, null); n++; return true; }
        Node u = root, p = null;
        int c = 0;
        while (u != null) {
            p = u;
            c = cmp(tick, id, u);
            if (c == 0) return false;
            u = c < 0 ? u.left : u.right;
        }
        Node z = new Node(tick, id, p);
        if (c < 0) p.left = z; else p.right = z;
        n++;
        return true;
    }

    // Búsqueda. true si (tick,id) está. Una clave ausente no modifica el árbol. 
    public boolean findSignal(int tick, int id) {
        Node u = root;
        while (u != null) {
            int c = cmp(tick, id, u);
            if (c == 0) return true;
            u = c < 0 ? u.left : u.right;
        }
        return false;
    }

    // Recorrido inorder: cronología creciente. O(n). 
    public String inorder() {
        StringBuilder sb = new StringBuilder();
        walk(root, sb);
        return sb.toString();
    }

    private void walk(Node u, StringBuilder sb) {
        if (u == null) return;
        walk(u.left, sb);
        if (sb.length() > 0) sb.append(';');
        sb.append(u.tick).append(':').append(u.id);
        walk(u.right, sb);
    }

    /**
     * S05. Retira todas las señales con tick de llegada < límite (ya caducaron respecto de ese corte)
     * o, si onlyExact, solo la clave exacta (tick, idExact) cuando idExact >= 0.
     * Aquí removeExpired(tickLimite) quita las claves con tick < tickLimite.
     * removeKey quita una clave concreta (0, 1 o 2 hijos).
     */
    public int removeExpired(int tickLimit) {
        int before = n;
        // Recolectar claves a borrar para no invalidar el recorrido.
        IntList ticks = new IntList(), ids = new IntList();
        collectBefore(root, tickLimit, ticks, ids);
        for (int i = 0; i < ticks.size(); i++) removeKey(ticks.get(i), ids.get(i));
        lastRemoved = before - n;
        return lastRemoved;
    }

    public int lastRemoved() { return lastRemoved; }

    private void collectBefore(Node u, int limit, IntList ticks, IntList ids) {
        if (u == null) return;
        collectBefore(u.left, limit, ticks, ids);
        if (u.tick < limit) { ticks.add(u.tick); ids.add(u.id); }
        collectBefore(u.right, limit, ticks, ids);
    }

    // Baja de una clave. false si no existía (n no cambia). 
    public boolean removeKey(int tick, int id) {
        Node u = root;
        while (u != null) {
            int c = cmp(tick, id, u);
            if (c == 0) break;
            u = c < 0 ? u.left : u.right;
        }
        if (u == null) return false;
        if (u.left != null && u.right != null) {
            Node s = u.right;
            while (s.left != null) s = s.left;
            splice(s);                 // el sucesor tiene a lo sumo hijo derecho
            s.left = u.left;
            s.right = u.right;
            if (s.left != null) s.left.parent = s;
            if (s.right != null) s.right.parent = s;
            s.parent = u.parent;
            replaceInParent(u, s);
        } else {
            splice(u);
        }
        n--;
        return true;
    }

    // Empalma un nodo con 0 o 1 hijo y repara el padre del hijo. 
    private void splice(Node u) {
        Node child = u.left != null ? u.left : u.right;
        replaceInParent(u, child);
        if (child != null) child.parent = u.parent;
    }

    private void replaceInParent(Node u, Node child) {
        if (u.parent == null) root = child;
        else if (u.parent.left == u) u.parent.left = child;
        else u.parent.right = child;
    }

    // Todo padre apunta de vuelta y el tamaño coincide con los nodos. Detecta un splice mal hecho. 
    public boolean parentsOk() {
        int[] cnt = {0};
        if (!check(root, null, cnt)) return false;
        return cnt[0] == n;
    }

    private boolean check(Node u, Node p, int[] cnt) {
        if (u == null) return true;
        if (u.parent != p) return false;
        cnt[0]++;
        return check(u.left, u, cnt) && check(u.right, u, cnt);
    }

    public int height() { return h(root); }
    private int h(Node u) { return u == null ? -1 : 1 + Math.max(h(u.left), h(u.right)); }
}
