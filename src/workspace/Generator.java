package workspace;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Generador determinista de entradas del contrato (ver experiments/protocol.md).
 *
 * Red: camino 0-1-...-(c-1) más un canal de 0 a c/2, con c = módulos conectados.
 * Los últimos módulos/12 módulos quedan aislados (sin canales): permiten medir cobertura menor que 1.
 *
 * Tres regímenes de señales (capacidad del canal = 1 despacho por tick):
 *  normal: una señal cada 2 ticks, vida larga. No hay cola: sirve de control (las dos agendas deben coincidir).
 *  estructurado: ráfagas de 8 señales en el mismo tick cada 3 ticks (carga 2,7 por tick), vida corta: hay cola y caducidades.
 *  adversarial: ráfagas de 16 señales en el mismo tick cada 10 ticks (carga 1,6 por tick), vida larga y
 *               repriorización de una de cada dos señales: cola larga y muchas entradas obsoletas en la agenda.
 *
 * Aleatoriedad: un LCG propio (sin java.util.Random) para que cada CSV sea reproducible; se usan los bits altos
 * del estado porque los bajos de un LCG tienen periodo corto. La semilla fija toda la entrada.
 */
public final class Generator {
    private Generator() { }

    /** Módulos aislados para un total dado: uno de cada doce. */
    public static int isolated(int modules) { return modules / 12; }

    public static void write(Path dir, int modules, int signals, String regime, int seed) throws IOException {
        writeGraph(dir, modules);
        writeSignals(dir, modules, signals, regime, seed);
    }

    /** modules.csv y links.csv. */
    public static void writeGraph(Path dir, int modules) throws IOException {
        Files.createDirectories(dir);
        int c = modules - isolated(modules);
        StringBuilder mod = new StringBuilder("id\n");
        for (int i = 0; i < modules; i++) mod.append(i).append('\n');
        StringBuilder links = new StringBuilder("a,b\n");
        for (int i = 1; i < c; i++) links.append(i - 1).append(',').append(i).append('\n');   // camino
        if (c > 3) links.append("0,").append(c / 2).append('\n');                              // un ciclo
        Files.writeString(dir.resolve("modules.csv"), mod.toString(), StandardCharsets.UTF_8);
        Files.writeString(dir.resolve("links.csv"), links.toString(), StandardCharsets.UTF_8);
    }

    /** signals.csv y ops.csv para un conjunto de módulos 0..modules-1 ya existente. */
    public static void writeSignals(Path dir, int modules, int signals, String regime, int seed) throws IOException {
        Files.createDirectories(dir);
        int state = seed == 0 ? 1 : seed;
        StringBuilder sig = new StringBuilder("id,tick,módulo,prioridad,vence\n");
        StringBuilder ops = new StringBuilder("tick,id,nueva_prioridad\n");
        for (int i = 0; i < signals; i++) {
            state = lcg(state);
            int prio = high(state, 16, 10);
            int module = high(state, 9, modules);
            int tick, life;
            if ("estructurado".equals(regime)) {
                tick = (i / 8) * 3;
                life = 30 + high(state, 3, 20);
            } else if ("adversarial".equals(regime)) {
                tick = (i / 16) * 10;
                life = 60 + high(state, 3, 240);
                if (i % 2 == 0) {
                    int when = tick + 1 + high(state, 12, 5);
                    int newPrio = high(state, 20, 10);
                    ops.append(when).append(',').append(i).append(',').append(newPrio).append('\n');
                }
            } else if ("normal".equals(regime)) {
                tick = i * 2;
                life = 40 + high(state, 3, 40);
            } else {
                throw new IllegalArgumentException("régimen desconocido: " + regime);
            }
            sig.append(i).append(',').append(tick).append(',').append(module).append(',').append(prio).append(',').append(tick + life).append('\n');
        }
        Files.writeString(dir.resolve("signals.csv"), sig.toString(), StandardCharsets.UTF_8);
        Files.writeString(dir.resolve("ops.csv"), ops.toString(), StandardCharsets.UTF_8);
    }

    private static int lcg(int x) {
        return (int) ((1103515245L * (x & 0xffffffffL) + 12345L) & 0x7fffffff);
    }

    /** Valor en [0, mod) tomado de los bits del estado a partir de la posición shift. */
    private static int high(int state, int shift, int mod) { return Math.floorMod(state >>> shift, mod); }

    /**
     * Uso:
     *   Generator DIR modulos senales regimen semilla          (red y señales)
     *   Generator senales DIR modulos senales regimen semilla  (solo señales, para una red ya escrita)
     */
    public static void main(String[] args) throws IOException {
        try {
            if (args.length == 6 && args[0].equals("senales")) {
                writeSignals(Path.of(args[1]), Integer.parseInt(args[2]), Integer.parseInt(args[3]), args[4], Integer.parseInt(args[5]));
            } else if (args.length == 5) {
                write(Path.of(args[0]), Integer.parseInt(args[1]), Integer.parseInt(args[2]), args[3], Integer.parseInt(args[4]));
            } else {
                throw new IllegalArgumentException("número de argumentos incorrecto");
            }
        } catch (IllegalArgumentException e) {
            System.err.println("Uso: Generator DIR modulos senales normal|estructurado|adversarial semilla");
            System.err.println("     Generator senales DIR modulos senales normal|estructurado|adversarial semilla  (" + e.getMessage() + ")");
            System.exit(2);
        }
    }
}
