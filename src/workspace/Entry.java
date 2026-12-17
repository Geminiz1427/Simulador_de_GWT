package workspace;

// Entrada de una agenda de prioridad: apunta a una señal en una versión concreta de su prioridad. 
public final class Entry {
    public final int sig;      // posición de la señal en el SignalLedger
    public final int version;  // versión de prioridad con que se insertó
    public final int prio;     // prioridad (0 = más urgente)
    public final int tick;     // tick de llegada de la señal
    public final int id;       // id de la señal

    public Entry(int sig, int version, int prio, int tick, int id) {
        this.sig = sig; this.version = version; this.prio = prio; this.tick = tick; this.id = id;
    }

    // Comparador total: (prioridad, tick de llegada, id, versión más nueva primero). 
    public static boolean lessThan(Entry x, Entry y) {
        if (x.prio != y.prio) return x.prio < y.prio;
        if (x.tick != y.tick) return x.tick < y.tick;
        if (x.id != y.id) return x.id < y.id;
        return x.version > y.version;
    }
}
