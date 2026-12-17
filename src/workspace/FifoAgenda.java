package workspace;

/** Agenda FIFO: la señal pendiente más antigua (orden de llegada). 
 * Las actualizaciones de prioridad no alteran el orden. */
public final class FifoAgenda implements Agenda {
    private final BroadcastQueue q = new BroadcastQueue(16);
    private long inserted, extracted, stale, expired;
    private int maxSize;

    @Override public String name() { return "fifo"; }

    @Override public void arrive(SignalLedger l, int sig) {
        q.enqueue(sig);
        inserted++;
        if (q.size() > maxSize) maxSize = q.size();
    }

    @Override public void update(SignalLedger l, int sig) { /* intencionalmente vacío: FIFO ordena solo por llegada  */ }

    @Override public int next(SignalLedger l) {
        while (!q.isEmpty()) {
            int s = q.poll();
            extracted++;
            int st = l.state(s);
            if (st == SignalLedger.PENDING) return s;
            if (st == SignalLedger.EXPIRED) expired++; else stale++;
        }
        return -1;
    }

    @Override public long comparisons() { return 0; }
    @Override public long inserted() { return inserted; }
    @Override public long extracted() { return extracted; }
    @Override public long staleDiscards() { return stale; }
    @Override public long expiredDiscards() { return expired; }
    @Override public int maxSize() { return maxSize; }
}
