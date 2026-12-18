package workspace;

/** S11 - Grafo con matriz de adyacencia (variante V). 
 * Misma interfaz y mismo orden de vecinos que la lista. */
public final class MatrixGraph implements GraphView {
    private final int n;
    private final boolean[][] m;
    private final int[] queue;
    private int edges;
    private long work;

    public MatrixGraph(int n) {
        this.n = n;
        m = new boolean[n][n];
        queue = new int[Math.max(1, n)];
    }

    @Override public boolean addEdge(int a, int b) {
        if (a == b || m[a][b]) return false;
        m[a][b] = true; m[b][a] = true;
        edges++;
        return true;
    }

    @Override public boolean removeEdge(int a, int b) {
        if (!m[a][b]) return false;
        m[a][b] = false; m[b][a] = false;
        edges--;
        return true;
    }

    @Override public boolean hasEdge(int a, int b) { return m[a][b]; }

    @Override public int outDegree(int v) {
        int d = 0;
        for (int j = 0; j < n; j++) if (m[v][j]) d++;
        return d;
    }

    @Override public int[] outEdges(int v) {
        int[] r = new int[outDegree(v)];
        int k = 0;
        for (int j = 0; j < n; j++) if (m[v][j]) r[k++] = j;
        return r;
    }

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
            for (int v = 0; v < n; v++) {
                work++;
                if (m[u][v] && dist[v] == -1) { dist[v] = dist[u] + 1; queue[t++] = v; count++; }
            }
        }
        return count;
    }
}
