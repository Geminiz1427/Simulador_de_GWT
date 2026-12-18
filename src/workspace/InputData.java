package workspace;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Lectura y validación de modules.csv, links.csv, signals.csv y ops.csv (contrato en docs/CONTRATO.md).
 * Fila inválida: se rechaza, se anota en rejected.csv y se continúa (no queda ningún índice inconsistente).
 * Archivo ilegible/ausente, vacío o con cabecera distinta: InputException (salida distinta de cero).
 */
public final class InputData {
    public static final int MAX_TICK = 1_000_000;
    public static final int MAX_ID = 1_000_000_000;
    public static final int MAX_PRIO = 9;
    private static final int BAD = Integer.MIN_VALUE;

    public final IntList moduleIds = new IntList();
    public final SignalIds moduleIndex = new SignalIds();     // id de módulo -> índice 0..N-1
    public GraphView graph;
    public final IntList sId = new IntList(), sTick = new IntList(), sMod = new IntList(), sPrio = new IntList(), sVence = new IntList();
    public final SignalIds sigRow = new SignalIds();          // id de señal -> fila aceptada
    public final IntList oTick = new IntList(), oId = new IntList(), oPrio = new IntList(), oLine = new IntList();
    public final StringBuilder rejected = new StringBuilder();
    public int rejectedCount;
    private final Path dir;

    private InputData(Path dir) { this.dir = dir; }

    private interface Rows { void row(int line, String[] f); }

    public static InputData load(Path dir) { return load(dir, false); }

    /** @param matrix true usa matriz de adyacencia en vez de listas (variante V de S11). */
    public static InputData load(Path dir, boolean matrix) {
        InputData d = new InputData(dir);
        d.readAll(matrix);
        return d;
    }

    private void reject(String file, int line, String motivo) {
        rejected.append(file).append(',').append(line).append(',').append(motivo).append('\n');
        rejectedCount++;
    }

    private static int parse(String s) {
        if (s.isEmpty()) return BAD;
        try { return Integer.parseInt(s); } catch (NumberFormatException e) { return BAD; }
    }

    private void read(String name, String header, int cols, boolean optional, Rows r) {
        read(name, header, null, cols, optional, r);
    }

    /** @param altHeader cabecera alternativa aceptada (por ejemplo sin tilde), o null. */
    private void read(String name, String header, String altHeader, int cols, boolean optional, Rows r) {
        Path p = dir.resolve(name);
        if (!Files.exists(p)) {
            if (optional) return;
            throw new InputException("No existe el archivo requerido: " + p);
        }
        try (BufferedReader br = Files.newBufferedReader(p, StandardCharsets.UTF_8)) {
            String line = br.readLine();
            if (line == null) throw new InputException("Archivo vacío (falta la cabecera): " + p);
            if (line.startsWith("\uFEFF")) line = line.substring(1);
            String h = line.trim();
            if (!h.equals(header) && !(altHeader != null && h.equals(altHeader))) throw new InputException("Cabecera incorrecta en " + p + ": se esperaba '" + header + "'");
            int no = 1;
            while ((line = br.readLine()) != null) {
                no++;
                if (line.trim().isEmpty()) continue;
                String[] f = line.split(",", -1);
                if (f.length != cols) { reject(name, no, "columnas_incorrectas"); continue; }
                for (int i = 0; i < f.length; i++) f[i] = f[i].trim();
                r.row(no, f);
            }
        } catch (IOException e) {
            throw new InputException("No se pudo leer " + p + ": " + e.getMessage());
        }
    }

    private void readAll(boolean matrix) {
        read("modules.csv", "id", 1, false, (no, f) -> {
            int id = parse(f[0]);
            if (id == BAD || id < 0 || id > MAX_ID) { reject("modules.csv", no, "id_invalido"); return; }
            if (!moduleIndex.add(id, moduleIds.size())) { reject("modules.csv", no, "duplicado"); return; }
            moduleIds.add(id);
        });
        int n = moduleIds.size();
        graph = matrix ? new MatrixGraph(n) : new WorkspaceGraph(n);

        read("links.csv", "a,b", 2, false, (no, f) -> {
            int a = parse(f[0]), b = parse(f[1]);
            if (a == BAD || b == BAD) { reject("links.csv", no, "id_invalido"); return; }
            int ia = moduleIndex.get(a), ib = moduleIndex.get(b);
            if (ia < 0 || ib < 0) { reject("links.csv", no, "modulo_desconocido"); return; }
            if (ia == ib) { reject("links.csv", no, "autoenlace"); return; }
            if (!graph.addEdge(ia, ib)) reject("links.csv", no, "duplicado");
        });

        read("signals.csv", "id,tick,módulo,prioridad,vence", "id,tick,modulo,prioridad,vence", 5, false, (no, f) -> {
            int id = parse(f[0]), tick = parse(f[1]), mod = parse(f[2]), prio = parse(f[3]), vence = parse(f[4]);
            if (id == BAD || tick == BAD || mod == BAD || prio == BAD || vence == BAD) { reject("signals.csv", no, "campo_invalido"); return; }
            if (id < 0 || id > MAX_ID || tick < 0 || tick > MAX_TICK || prio < 0 || prio > MAX_PRIO || vence < 0 || vence > MAX_TICK) {
                reject("signals.csv", no, "fuera_de_rango");
                return;
            }
            int mi = moduleIndex.get(mod);
            if (mi < 0) { reject("signals.csv", no, "modulo_desconocido"); return; }
            if (vence <= tick) { reject("signals.csv", no, "vence_no_posterior_a_llegada"); return; }
            if (!sigRow.add(id, sId.size())) { reject("signals.csv", no, "duplicado"); return; }
            sId.add(id); sTick.add(tick); sMod.add(mi); sPrio.add(prio); sVence.add(vence);
        });

        read("ops.csv", "tick,id,nueva_prioridad", 3, true, (no, f) -> {
            int tick = parse(f[0]), id = parse(f[1]), prio = parse(f[2]);
            if (tick == BAD || id == BAD || prio == BAD) { reject("ops.csv", no, "campo_invalido"); return; }
            if (tick < 0 || tick > MAX_TICK || prio < 0 || prio > MAX_PRIO) { reject("ops.csv", no, "fuera_de_rango"); return; }
            int row = sigRow.get(id);
            if (row < 0) { reject("ops.csv", no, "id_desconocido"); return; }
            if (tick < sTick.get(row)) { reject("ops.csv", no, "op_antes_de_llegada"); return; }
            oTick.add(tick); oId.add(id); oPrio.add(prio); oLine.add(no);
        });
    }
}
