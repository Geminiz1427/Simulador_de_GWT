package workspace;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * VERIFICADOR INDEPENDIENTE (solo pruebas). Reimplementa el contrato con colecciones de java.util y búsqueda lineal,
 * sin compartir código con src/. Solo admite entradas válidas (las que produce RandomCase).
 */
final class Oracle {
    final List<int[]> broadcasts = new ArrayList<>(); // {tick, id, receptores, espera}
    final List<Integer> expired = new ArrayList<>();

    static Oracle run(Path dir, boolean priority) throws IOException {
        List<String> mods = rows(dir.resolve("modules.csv"));
        Map<Integer, List<Integer>> adj = new HashMap<>();
        for (String m : mods) adj.put(Integer.parseInt(m), new ArrayList<>());
        for (String l : rows(dir.resolve("links.csv"))) {
            String[] f = l.split(",");
            int a = Integer.parseInt(f[0]), b = Integer.parseInt(f[1]);
            adj.get(a).add(b);
            adj.get(b).add(a);
        }
        List<int[]> sigs = new ArrayList<>(); // {id, tick, modulo, prio, vence}
        for (String l : rows(dir.resolve("signals.csv"))) {
            String[] f = l.split(",");
            sigs.add(new int[] {Integer.parseInt(f[0]), Integer.parseInt(f[1]), Integer.parseInt(f[2]), Integer.parseInt(f[3]), Integer.parseInt(f[4])});
        }
        List<int[]> ops = new ArrayList<>(); // {tick, id, prio}
        Path opsFile = dir.resolve("ops.csv");
        if (Files.exists(opsFile)) {
            for (String l : rows(opsFile)) {
                String[] f = l.split(",");
                ops.add(new int[] {Integer.parseInt(f[0]), Integer.parseInt(f[1]), Integer.parseInt(f[2])});
            }
        }
        Collections.sort(sigs, (x, y) -> Integer.compare(x[1], y[1])); // estable
        Collections.sort(ops, (x, y) -> Integer.compare(x[0], y[0]));
        int maxT = -1;
        for (int[] s : sigs) maxT = Math.max(maxT, s[4]);

        Oracle o = new Oracle();
        List<int[]> pending = new ArrayList<>(); // orden de llegada
        int ai = 0, oi = 0;
        for (int t = 0; t <= maxT; t++) {
            while (ai < sigs.size() && sigs.get(ai)[1] == t) pending.add(sigs.get(ai++).clone());
            while (oi < ops.size() && ops.get(oi)[0] == t) {
                int[] op = ops.get(oi++);
                for (int[] p : pending) if (p[0] == op[1]) p[3] = op[2];
            }
            for (int i = 0; i < pending.size(); ) {
                if (pending.get(i)[4] <= t) { o.expired.add(pending.get(i)[0]); pending.remove(i); } else i++;
            }
            if (pending.isEmpty()) continue;
            int best = 0;
            if (priority) {
                for (int i = 1; i < pending.size(); i++) {
                    int[] x = pending.get(i), y = pending.get(best);
                    if (x[3] < y[3] || (x[3] == y[3] && (x[1] < y[1] || (x[1] == y[1] && x[0] < y[0])))) best = i;
                }
            }
            int[] s = pending.remove(best);
            // BFS independiente
            Map<Integer, Integer> seen = new HashMap<>();
            ArrayDeque<Integer> q = new ArrayDeque<>();
            seen.put(s[2], 0);
            q.add(s[2]);
            while (!q.isEmpty()) {
                int u = q.poll();
                for (int v : adj.get(u)) if (!seen.containsKey(v)) { seen.put(v, seen.get(u) + 1); q.add(v); }
            }
            o.broadcasts.add(new int[] {t, s[0], seen.size() - 1, t - s[1]});
        }
        return o;
    }

    private static List<String> rows(Path p) throws IOException {
        List<String> all = Files.readAllLines(p);
        List<String> r = new ArrayList<>();
        for (int i = 1; i < all.size(); i++) if (!all.get(i).trim().isEmpty()) r.add(all.get(i).trim());
        return r;
    }

    /**
     * Verificador independiente del importador de mapas Moving AI: BFS con ArrayDeque y HashMap
     * (4 direcciones: arriba, abajo, izquierda, derecha) sobre las primeras max celdas transitables;
     * devuelve las aristas ortogonales inducidas {i, j} con i &lt; j (índices = orden de descubrimiento).
     */
    static int[][] mapEdges(Path map, int max) throws IOException {
        List<String> all = Files.readAllLines(map);
        List<String> grid = all.subList(4, all.size());
        int h = grid.size(), w = grid.get(0).length();
        int start = -1;
        for (int r = 0; r < h && start < 0; r++) for (int c = 0; c < w; c++) if (grid.get(r).charAt(c) == '.') { start = r * w + c; break; }
        Map<Integer, Integer> idx = new HashMap<>();
        List<Integer> order = new ArrayList<>();
        ArrayDeque<Integer> q = new ArrayDeque<>();
        Map<Integer, Boolean> seen = new HashMap<>();
        q.add(start); seen.put(start, true);
        int[] dr = {-1, 1, 0, 0}, dc = {0, 0, -1, 1};
        while (!q.isEmpty() && order.size() < max) {
            int u = q.poll();
            idx.put(u, order.size()); order.add(u);
            for (int k = 0; k < 4; k++) {
                int r = u / w + dr[k], c = u % w + dc[k];
                if (r < 0 || c < 0 || r >= h || c >= w || grid.get(r).charAt(c) != '.') continue;
                int v = r * w + c;
                if (seen.containsKey(v)) continue;
                seen.put(v, true); q.add(v);
            }
        }
        List<int[]> edges = new ArrayList<>();
        for (int u : order) for (int k = 0; k < 4; k++) {
            int r = u / w + dr[k], c = u % w + dc[k];
            if (r < 0 || c < 0 || r >= h || c >= w) continue;
            Integer j = idx.get(r * w + c);
            if (j != null && j > idx.get(u)) edges.add(new int[] {idx.get(u), j});
        }
        return edges.toArray(new int[0][]);
    }
}
