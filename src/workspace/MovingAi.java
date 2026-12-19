package workspace;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Carga externa mínima (Moving AI, mapa octile de Sturtevant).
 * Toma las primeras 48 celdas transitables alcanzables por BFS 4-direccional
 * desde la primera celda transitable en orden fila-columna.
 * Las señales no vienen del mapa: el mapa solo aporta módulos y canales.
 * Así se separa el grafo real del generador de señales del aula.
 */
public final class MovingAi {
    private MovingAi() { }

    public static WorkspaceGraph load(Path mapFile, int maxModules) throws IOException {
        char[][] grid;
        int h, w;
        try (BufferedReader br = Files.newBufferedReader(mapFile, StandardCharsets.UTF_8)) {
            String type = br.readLine();
            if (type == null || !type.startsWith("type")) throw new IOException("mapa sin cabecera type");
            h = Integer.parseInt(br.readLine().trim().split("\\s+")[1]);
            w = Integer.parseInt(br.readLine().trim().split("\\s+")[1]);
            String map = br.readLine();
            if (map == null || !map.equals("map")) throw new IOException("falta línea map");
            grid = new char[h][w];
            for (int r = 0; r < h; r++) {
                String line = br.readLine();
                if (line == null || line.length() < w) throw new IOException("fila corta " + r);
                for (int c = 0; c < w; c++) grid[r][c] = line.charAt(c);
            }
        }
        int start = -1;
        int[] cellR = new int[h * w], cellC = new int[h * w];
        int cells = 0;
        int[] idOf = new int[h * w];
        for (int i = 0; i < idOf.length; i++) idOf[i] = -1;
        for (int r = 0; r < h && start < 0; r++) {
            for (int c = 0; c < w; c++) {
                if (grid[r][c] == '.') { start = r * w + c; break; }
            }
        }
        if (start < 0) throw new IOException("sin celdas transitables");
        int[] q = new int[h * w];
        boolean[] seen = new boolean[h * w];
        int head = 0, tail = 0;
        q[tail++] = start;
        seen[start] = true;
        int[] dr = {-1, 1, 0, 0}, dc = {0, 0, -1, 1};
        while (head < tail && cells < maxModules) {
            int u = q[head++];
            int r = u / w, c = u % w;
            idOf[u] = cells;
            cellR[cells] = r;
            cellC[cells] = c;
            cells++;
            for (int k = 0; k < 4; k++) {
                int rr = r + dr[k], cc = c + dc[k];
                if (rr < 0 || cc < 0 || rr >= h || cc >= w) continue;
                int v = rr * w + cc;
                if (seen[v] || grid[rr][cc] != '.') continue;
                seen[v] = true;
                q[tail++] = v;
            }
        }
        WorkspaceGraph g = new WorkspaceGraph(cells);
        for (int i = 0; i < cells; i++) {
            int r = cellR[i], c = cellC[i];
            for (int k = 0; k < 4; k++) {
                int rr = r + dr[k], cc = c + dc[k];
                if (rr < 0 || cc < 0 || rr >= h || cc >= w) continue;
                int v = rr * w + cc;
                int j = idOf[v];
                if (j > i) g.addEdge(i, j); // una sola vez; addEdge ya es simétrico
            }
        }
        return g;
    }

    /** Escribe modules.csv y links.csv de las primeras 48 celdas. 
     * Las señales las pone el generador aparte. */
    public static void writeGraph(Path mapFile, Path dir, int maxModules) throws IOException {
        WorkspaceGraph g = load(mapFile, maxModules);
        Files.createDirectories(dir);
        StringBuilder mod = new StringBuilder("id\n");
        for (int i = 0; i < g.vertexCount(); i++) mod.append(i).append('\n');
        StringBuilder links = new StringBuilder("a,b\n");
        for (int i = 0; i < g.vertexCount(); i++) {
            for (int j : g.outEdges(i)) if (i < j) links.append(i).append(',').append(j).append('\n');
        }
        Files.writeString(dir.resolve("modules.csv"), mod.toString(), StandardCharsets.UTF_8);
        Files.writeString(dir.resolve("links.csv"), links.toString(), StandardCharsets.UTF_8);
    }

    /** Uso: MovingAi MAPA DIR_SALIDA [maxModulos=48]  (escribe modules.csv y links.csv en DIR_SALIDA). */
    public static void main(String[] args) throws IOException {
        if (args.length < 2 || args.length > 3) {
            System.err.println("Uso: MovingAi MAPA DIR_SALIDA [maxModulos=48]");
            System.exit(2);
        }
        int max = args.length == 3 ? Integer.parseInt(args[2]) : 48;
        writeGraph(Path.of(args[0]), Path.of(args[1]), max);
        System.out.println("OK " + max + " módulos máx. -> " + args[1]);
    }
}
