package workspace;

/**
 * S13. Un tick visto como composición de estructuras ya construidas.
 * La fuente de verdad es el SignalLedger (estado, versión, prioridad).
 * La agenda y el conjunto de receptores son vistas derivadas: si una operación es inválida,
 * no se toca el ledger y por tanto las vistas tampoco cambian.
 *
 * Orden del contrato dentro del tick: llegada (submit), actualización, expiración, un despacho.
 * Aquí commitBroadcast solo despacha si la señal sigue PENDING; si no, devuelve false
 * y deja contadores como estaban.
 */
public final class WorkspaceTick {
    private final SignalLedger ledger;
    private final Agenda agenda;
    private final BroadcastTotals totals = new BroadcastTotals();
    private final SignalIds registry = new SignalIds();   // ids ya aceptados (pendientes, despachados o caducados)
    private int broadcasts;

    public WorkspaceTick(SignalLedger ledger, Agenda agenda) {
        this.ledger = ledger;
        this.agenda = agenda;
    }

    // Registra una llegada ya anexada al ledger. 
    public void noteArrival(int sig) { agenda.arrive(ledger, sig); }

    /**
     * Acepta una señal nueva. Reenviar un id ya aceptado (aunque esté despachado o caducado) se rechaza como
     * duplicado y no toca ni el ledger ni la agenda. También se rechaza si el vencimiento no es posterior a la llegada.
     */
    public boolean submit(int sigId, int arrivalTick, int moduleIdx, int prio, int vence) {
        if (vence <= arrivalTick || registry.contains(sigId)) return false;
        int idx = ledger.appendSignal(sigId, arrivalTick, moduleIdx, prio, vence);
        registry.add(sigId, idx);
        ledger.logEvent(arrivalTick, SignalLedger.EV_ARRIVAL, idx);
        agenda.arrive(ledger, idx);
        return true;
    }

    /**
     * Actualiza la prioridad solo si la señal sigue pendiente.
     * Una señal despachada o caducada no revive (el contrato lo prohíbe).
     * Devuelve false y no altera versión ni agenda.
     */
    public boolean updateIfPending(int sig, int newPrio) {
        if (ledger.state(sig) != SignalLedger.PENDING) return false;
        int before = ledger.version(sig);
        ledger.setPrio(sig, newPrio);
        ledger.bumpVersion(sig);
        agenda.update(ledger, sig);
        return ledger.version(sig) == before + 1;
    }

    // Caduca una pendiente. Si ya no está pendiente, no cambia el estado. 
    public boolean expireIfPending(int sig) {
        if (ledger.state(sig) != SignalLedger.PENDING) return false;
        ledger.setState(sig, SignalLedger.EXPIRED);
        return true;
    }

    /**
     * Despacha la siguiente señal vigente y cuenta receptores únicos.
     * receivers incluye el origen; countByModule no lo cuenta como receptor.
     */
    public int commitBroadcast(int[] reachedIncludingOrigin) {
        int sig = agenda.next(ledger);
        if (sig < 0) return -1;
        ledger.setState(sig, SignalLedger.DISPATCHED);
        broadcasts++;
        totals.countByModule(ledger.module(sig), reachedIncludingOrigin);
        return sig;
    }

    public int broadcasts() { return broadcasts; }
    public BroadcastTotals totals() { return totals; }
    public int state(int sig) { return ledger.state(sig); }
    public int version(int sig) { return ledger.version(sig); }
}
