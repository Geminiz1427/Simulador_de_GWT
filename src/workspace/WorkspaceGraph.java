package workspace;

// S11 - Grafo con listas de adyacencia ordenadas (ascendente) y BFS que marca al encolar. 
public final class WorkspaceGraph implements GraphView {
    private final int n;
    private final IntList[] adj;
    private final int[] queue;
    private int edges;
    private long work;

    public WorkspaceGraph(int n) {
        this.n = n;
        adj = new IntList[n];
        for (int i = 0; i < n; i++) adj[i] = new IntList(4);
        queue = new int[Math.max(1, n)];
    }

    private static void insertSorted(IntList l, int v) {
        int p = 0;
        while (p < l.size() && l.get(p) < v) p++;
        l.insertAt(p, v);
    }

    @Override public boolean addEdge(int a, int b) {
        if (a == b || hasEdge(a, b)) return false;
        insertSorted(adj[a], b);
        insertSorted(adj[b], a);
        edges++;
        return true;
    }

    @Override public boolean removeEdge(int a, int b) {
        int i = adj[a].indexOf(b);
        if (i < 0) return false;
        adj[a].removeAt(i);
        adj[b].removeAt(adj[b].indexOf(a));
        edges--;
        return true;
    }

    @Override public boolean hasEdge(int a, int b) { return adj[a].indexOf(b) >= 0; }
    @Override public int[] outEdges(int v) { return adj[v].toArray(); }
    @Override public int outDegree(int v) { return adj[v].size(); }
    @Override public int vertexCount() { return n; }
    @Override public int edgeCount() { return edges; }
    @Override public long work() { return work; }

    @Override public int reach(int src, int[] dist) {
        for (int i = 0; i < n; i++) dist[i] = -1;
        int h = 0, t = 0, count = 0;
        dist[src] = 0;
        queue[t++] = src;
        while (h < t) {
            int u = queue[h++];
            IntList l = adj[u];
            for (int k = 0; k < l.size(); k++) {
                work++;
                int v = l.get(k);
                if (dist[v] == -1) { dist[v] = dist[u] + 1; queue[t++] = v; count++; }
            }
        }
        return count;
    }

    // Componentes (S12) y si hubo arista de retorno distinta del padre (ciclo en no dirigido). 
    public static final class Partition {
        public final int components;
        public final boolean cycle;
        public final int[] componentOf;
        public Partition(int components, boolean cycle, int[] componentOf) {
            this.components = components; this.cycle = cycle; this.componentOf = componentOf;
        }
    }

    private static final int WHITE = 0, GRAY = 1, BLACK = 2;

    /**
     * S12. DFS recursivo sobre la red no dirigida.
     * WHITE = no visto, GRAY = en el camino activo, BLACK = terminado.
     * Una arista hacia un GRAY que no es el padre es ciclo.
     * Cada vértice se etiqueta una sola vez. Los aislados son componentes de tamaño 1.
     * Costo O(V+E) porque cada lista de adyacencia se recorre una vez.
     */
    public Partition scanPartitions() {
        int[] color = new int[n];
        int[] comp = new int[n];
        int[] comps = {0};
        boolean[] cycle = {false};
        for (int v = 0; v < n; v++) {
            if (color[v] == WHITE) {
                dfs(v, -1, color, comp, comps[0], cycle);
                comps[0]++;
            }
        }
        return new Partition(comps[0], cycle[0], comp);
    }

    private void dfs(int u, int parent, int[] color, int[] comp, int id, boolean[] cycle) {
        color[u] = GRAY;
        comp[u] = id;
        IntList l = adj[u];
        for (int k = 0; k < l.size(); k++) {
            int v = l.get(k);
            if (v == parent) continue;                 // la arista al padre no es ciclo
            if (color[v] == GRAY) cycle[0] = true;     // retorno al camino activo
            else if (color[v] == WHITE) dfs(v, u, color, comp, id, cycle);
        }
        color[u] = BLACK;
    }
}
