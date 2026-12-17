package workspace;

/**
 * S06 (alcance reducido). Índice AVL de una ráfaga ordenada por id.
 * Semana 06 del curso: cada nodo guarda su altura; |factor de balance| ≤ 1 tras cada alta.
 * El borrado AVL no se exige. Sirve para mostrar que una ráfaga creciente no resulta en
 * un arbol degenerado, dando lugar a un equivalente a una lista enlazada.
 *
 * Rotaciones locales O(1): LL y RR son simples; LR y RL son dobles.
 * La altura almacenada se contrasta con una altura recomputada (oráculo) en la prueba.
 */
public final class BalancedSignals {
    static final class Node {
        final int id;
        Node left, right;
        int height;
        Node(int id) { this.id = id; }
    }

    private Node root;
    private int n;
    private int rotations;

    public int size() { return n; }
    public int rotations() { return rotations; }

    // Indexa ids en el orden dado. Un duplicado se ignora (no rompe el balance). 
    public void indexBurst(int[] ids) {
        for (int id : ids) root = insert(root, id);
    }

    // Alta individual (O(log n)). false si el id ya estaba. 
    public boolean add(int id) {
        int before = n;
        root = insert(root, id);
        return n > before;
    }

    //Pertenencia por búsqueda binaria, O(log n) gracias al balance.
    public boolean contains(int id) {
        Node u = root;
        while (u != null) {
            if (id == u.id) return true;
            u = id < u.id ? u.left : u.right;
        }
        return false;
    }

    private Node insert(Node u, int id) {
        if (u == null) { n++; return new Node(id); }
        if (id == u.id) return u;
        if (id < u.id) u.left = insert(u.left, id);
        else u.right = insert(u.right, id);
        return balance(u);
    }

    private int height(Node u) { return u == null ? -1 : u.height; }

    private void pull(Node u) {
        u.height = 1 + Math.max(height(u.left), height(u.right));
    }

    private int factor(Node u) { return height(u.left) - height(u.right); }

    private Node balance(Node u) {
        pull(u);
        int f = factor(u);
        if (f > 1) {
            if (factor(u.left) < 0) { u.left = rotateLeft(u.left); } // LR
            return rotateRight(u);                                    // LL
        }
        if (f < -1) {
            if (factor(u.right) > 0) { u.right = rotateRight(u.right); } // RL
            return rotateLeft(u);                                         // RR
        }
        return u;
    }

    private Node rotateRight(Node u) {
        rotations++;
        Node v = u.left;
        u.left = v.right;
        v.right = u;
        pull(u); pull(v);
        return v;
    }

    private Node rotateLeft(Node u) {
        rotations++;
        Node v = u.right;
        u.right = v.left;
        v.left = u;
        pull(u); pull(v);
        return v;
    }

    // |factor| ≤ 1 y la altura guardada coincide con la recomputada.
    public boolean balanced() { return ok(root); }

    private boolean ok(Node u) {
        if (u == null) return true;
        if (Math.abs(factor(u)) > 1) return false;
        int recomputed = 1 + Math.max(height(u.left), height(u.right));
        if (u.height != recomputed) return false;
        return ok(u.left) && ok(u.right);
    }

    public int height() { return height(root); }
}
