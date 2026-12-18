package workspace;

/* Red de módulos: canal simétrico (grafo no dirigido simple). 
 * Los vecinos se recorren en orden ascendente de índice. */
public interface GraphView {
    int vertexCount();
    int edgeCount();
    // Agrega el canal a-b; false si es autoenlace o ya existía. 
    boolean addEdge(int a, int b);
    boolean removeEdge(int a, int b);
    boolean hasEdge(int a, int b);
    int[] outEdges(int v);
    int outDegree(int v);
// BFS desde src: dist[v] = saltos (src = 0, inalcanzable = -1). Devuelve los alcanzados sin contar src.
    int reach(int src, int[] dist);
    // Trabajo acumulado de BFS (aristas o celdas examinadas). 
    long work();
}
