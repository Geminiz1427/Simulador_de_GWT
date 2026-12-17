package workspace;

/**
 * S07 - Agenda por prioridad. Usa una EntryQueue (heap binario u otra cola con la misma interfaz) 
 * con la misma política: (prioridad, tick de llegada, id). Las actualizaciones insertan una entrada 
 * con versión nueva; las entradas viejas, de señales ya despachadas o caducadas se descartan al 
 * extraer (borrado perezoso).
 */
public final class BroadcastAgenda implements Agenda {
    private final EntryQueue q;
    private final String label;
    private long inserted, extracted, stale, expired;

    public BroadcastAgenda(EntryQueue q, String label) { this.q = q; this.label = label; }

    public BroadcastAgenda(EntryQueue q) { this(q, "prioridad"); }

    @Override public String name() { return label; }

    @Override public void arrive(SignalLedger l, int sig) { push(l, sig); }

    @Override public void update(SignalLedger l, int sig) { push(l, sig); }

    private void push(SignalLedger l, int sig) {
        q.insert(new Entry(sig, l.version(sig), l.prio(sig), l.arrival(sig), l.id(sig)));
        inserted++;
    }

    /** nextUrgent: siguiente señal vigente con su última prioridad, o -1. */
    @Override public int next(SignalLedger l) {
        while (true) {
            Entry e = q.extractMin();
            if (e == null) return -1;
            extracted++;
            int st = l.state(e.sig);
            if (st == SignalLedger.EXPIRED) { expired++; continue; }
            if (st != SignalLedger.PENDING || e.version != l.version(e.sig)) { stale++; continue; }
            return e.sig;
        }
    }

    @Override public long comparisons() { return q.comparisons(); }
    @Override public long inserted() { return inserted; }
    @Override public long extracted() { return extracted; }
    @Override public long staleDiscards() { return stale; }
    @Override public long expiredDiscards() { return expired; }
    @Override public int maxSize() { return q.maxSize(); }
}
