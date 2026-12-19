package workspace;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;

/** CLI: java -cp out workspace.Main --input DIR --output DIR [--agenda fifo|prioridad|pairing]. 
 * Códigos: 0 ok, 2 uso/entrada inválida, 1 fallo interno. */
public final class Main {
    private Main() { }

    static Agenda makeAgenda(String kind) {
        switch (kind) {
            case "fifo": return new FifoAgenda();
            case "prioridad": return new BroadcastAgenda(new BinaryHeap(), "prioridad");
            case "pairing": return new BroadcastAgenda(new PairingHeap(), "pairing");
            default: return null;
        }
    }

    public static void main(String[] args) {
        String in = null, out = null, kind = "prioridad";
        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "--input": if (i + 1 < args.length) in = args[++i]; break;
                case "--output": if (i + 1 < args.length) out = args[++i]; break;
                case "--agenda": if (i + 1 < args.length) kind = args[++i]; break;
                default: usage("argumento desconocido: " + args[i]);
            }
        }
        if (in == null || out == null) usage("faltan --input y/o --output");
        Agenda agenda = makeAgenda(kind);
        if (agenda == null) usage("agenda desconocida: " + kind);
        try {
            InputData data = InputData.load(Paths.get(in));
            Simulator.Result r = Simulator.run(data, agenda);
            Path o = Paths.get(out);
            Report.write(o, data, r, agenda);
            System.out.println("OK agenda=" + agenda.name() + " modulos=" + r.modules + " senales=" + data.sId.size()
                    + " despachadas=" + r.bTick.size() + " caducadas=" + r.expId.size()
                    + " rechazadas=" + (data.rejectedCount + r.runtimeRejectedCount) + " -> " + o);
        } catch (InputException e) {
            System.err.println("ERROR de entrada: " + e.getMessage());
            System.exit(2);
        } catch (IOException e) {
            System.err.println("ERROR de salida: " + e.getMessage());
            System.exit(1);
        }
    }

    private static void usage(String msg) {
        System.err.println("Uso: java -cp out workspace.Main --input DIR --output DIR [--agenda fifo|prioridad|pairing]  (" + msg + ")");
        System.exit(2);
    }
}
