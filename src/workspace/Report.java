package workspace;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

/** Escritura de broadcasts.csv, expired.csv, stats.csv y rejected.csv (cabecera y orden de columnas fijos). */
public final class Report {
    private Report() { }

    public static String broadcastsCsv(Simulator.Result r) {
        StringBuilder sb = new StringBuilder("tick,id,receptores,espera\n");
        for (int i = 0; i < r.bTick.size(); i++)
            sb.append(r.bTick.get(i)).append(',').append(r.bId.get(i)).append(',').append(r.bRecv.get(i)).append(',').append(r.bWait.get(i)).append('\n');
        return sb.toString();
    }

    public static String expiredCsv(Simulator.Result r) {
        StringBuilder sb = new StringBuilder("id,motivo\n");
        for (int i = 0; i < r.expId.size(); i++) sb.append(r.expId.get(i)).append(",caducada\n");
        return sb.toString();
    }

    public static String rejectedCsv(InputData in, Simulator.Result r) {
        return "archivo,linea,motivo\n" + in.rejected + r.runtimeRejected;
    }

    private static String mean(IntList l) {
        if (l.size() == 0) return "NA";
        long s = 0;
        for (int i = 0; i < l.size(); i++) s += l.get(i);
        return String.format(Locale.ROOT, "%.4f", (double) s / l.size());
    }

    /** Mediana inferior: elemento en la posición (n-1)/2 del arreglo ordenado. */
    private static String median(IntList l) {
        if (l.size() == 0) return "NA";
        int[] a = l.toArray();
        Sorts.sort(a, a.length);
        return Integer.toString(a[(a.length - 1) / 2]);
    }

    private static String max(IntList l) {
        if (l.size() == 0) return "NA";
        int m = l.get(0);
        for (int i = 1; i < l.size(); i++) if (l.get(i) > m) m = l.get(i);
        return Integer.toString(m);
    }

    public static String statsCsv(InputData in, Simulator.Result r, Agenda a) {
        StringBuilder sb = new StringBuilder("metrica,valor\n");
        row(sb, "agenda", a.name());
        row(sb, "modulos", r.modules);
        row(sb, "enlaces", in.graph.edgeCount());
        row(sb, "senales_aceptadas", in.sId.size());
        row(sb, "filas_rechazadas", in.rejectedCount + r.runtimeRejectedCount);
        row(sb, "ticks_simulados", r.ticks);
        row(sb, "despachadas", r.bTick.size());
        row(sb, "caducadas", r.expId.size());
        row(sb, "cobertura_media", r.bTick.size() == 0 ? "NA" : String.format(Locale.ROOT, "%.4f", r.coverageSum / r.bTick.size()));
        int uncovered = 0;
        for (int i = 0; i < r.modules; i++) if (!r.reached[i]) uncovered++;
        row(sb, "modulos_sin_cobertura", uncovered);
        row(sb, "despachadas_urgentes", r.waitUrgent.size());
        row(sb, "caducadas_urgentes", r.expiredUrgent);
        row(sb, "espera_media_urgente", mean(r.waitUrgent));
        row(sb, "espera_mediana_urgente", median(r.waitUrgent));
        row(sb, "espera_max_urgente", max(r.waitUrgent));
        row(sb, "despachadas_ordinarias", r.waitOrdinary.size());
        row(sb, "caducadas_ordinarias", r.expiredOrdinary);
        row(sb, "espera_media_ordinaria", mean(r.waitOrdinary));
        row(sb, "espera_mediana_ordinaria", median(r.waitOrdinary));
        row(sb, "espera_max_ordinaria", max(r.waitOrdinary));
        row(sb, "agenda_comparaciones", a.comparisons());
        row(sb, "agenda_insertadas", a.inserted());
        row(sb, "agenda_extraidas", a.extracted());
        row(sb, "agenda_descartes_obsoletos", a.staleDiscards());
        row(sb, "agenda_descartes_caducados", a.expiredDiscards());
        row(sb, "agenda_tam_max", a.maxSize());
        row(sb, "bfs_trabajo", in.graph.work());
        return sb.toString();
    }

    private static void row(StringBuilder sb, String k, Object v) { sb.append(k).append(',').append(v).append('\n'); }

    public static void write(Path out, InputData in, Simulator.Result r, Agenda a) throws IOException {
        Files.createDirectories(out);
        Files.write(out.resolve("broadcasts.csv"), broadcastsCsv(r).getBytes(StandardCharsets.UTF_8));
        Files.write(out.resolve("expired.csv"), expiredCsv(r).getBytes(StandardCharsets.UTF_8));
        Files.write(out.resolve("stats.csv"), statsCsv(in, r, a).getBytes(StandardCharsets.UTF_8));
        Files.write(out.resolve("rejected.csv"), rejectedCsv(in, r).getBytes(StandardCharsets.UTF_8));
    }
}
