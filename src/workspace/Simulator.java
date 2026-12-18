package workspace;

/**
 * Simulador del espacio de trabajo global simbólico. Orden dentro de un tick:
 * 1) llegadas, 2) actualizaciones de prioridad, 3) expiración, 4) un único despacho (difusión por BFS).
 * Una señal con tick == vence ya está caducada en la fase 3 de ese tick.
 */
public final class Simulator {
    public static final int URGENT_MAX = 2;   // clase urgente: prioridad 0..2; ordinaria: 3..9

    public static final class Result {
        public final IntList bTick = new IntList(), bId = new IntList(), bRecv = new IntList(), bWait = new IntList();
        public final IntList expId = new IntList();
        public final IntList waitUrgent = new IntList(), waitOrdinary = new IntList();
        public int expiredUrgent, expiredOrdinary;
        public final StringBuilder runtimeRejected = new StringBuilder();
        public int runtimeRejectedCount;
        public boolean[] reached;
        public double coverageSum;
        public int ticks;
        public int modules;
    }

    private Simulator() { }

    public static Result run(InputData in, Agenda agenda) {
        GraphView g = in.graph;
        int nMod = g.vertexCount();
        Result r = new Result();
        r.modules = nMod;
        r.reached = new boolean[nMod];
        int[] dist = new int[Math.max(1, nMod)];

        int nSig = in.sId.size(), nOps = in.oTick.size();
        int[] ordS = Sorts.orderBy(in.sTick.toArray(), nSig);
        int[] ordO = Sorts.orderBy(in.oTick.toArray(), nOps);
        int maxTick = -1;
        for (int i = 0; i < nSig; i++) if (in.sVence.get(i) > maxTick) maxTick = in.sVence.get(i);

        SignalLedger ledger = new SignalLedger(16);
        SignalIds registry = new SignalIds();
        int ai = 0, oi = 0;

        for (int t = 0; t <= maxTick; t++) {
            // 1) llegadas
            while (ai < nSig && in.sTick.get(ordS[ai]) == t) {
                int row = ordS[ai++];
                int idx = ledger.appendSignal(in.sId.get(row), t, in.sMod.get(row), in.sPrio.get(row), in.sVence.get(row));
                registry.add(in.sId.get(row), idx);
                ledger.logEvent(t, SignalLedger.EV_ARRIVAL, idx);
                agenda.arrive(ledger, idx);
            }
            // 2) actualizaciones (en el orden del archivo para un mismo tick)
            while (oi < nOps && in.oTick.get(ordO[oi]) == t) {
                int row = ordO[oi++];
                int idx = registry.get(in.oId.get(row));
                if (idx < 0 || ledger.state(idx) != SignalLedger.PENDING) {
                    r.runtimeRejected.append("ops.csv,").append(in.oLine.get(row)).append(",senal_finalizada\n");
                    r.runtimeRejectedCount++;
                    continue;
                }
                int np = in.oPrio.get(row);
                if (np == ledger.prio(idx)) continue; // misma prioridad: no hay cambio
                ledger.setPrio(idx, np);
                ledger.bumpVersion(idx);
                ledger.logEvent(t, SignalLedger.EV_UPDATE, idx);
                agenda.update(ledger, idx);
            }
            // 3) expiración
            for (int i = 0; i < ledger.size(); i++) {
                if (ledger.state(i) == SignalLedger.PENDING && ledger.vence(i) <= t) {
                    ledger.setState(i, SignalLedger.EXPIRED);
                    ledger.logEvent(t, SignalLedger.EV_EXPIRE, i);
                    r.expId.add(ledger.id(i));
                    if (ledger.prio(i) <= URGENT_MAX) r.expiredUrgent++; else r.expiredOrdinary++;
                }
            }
            // 4) despacho y difusión
            int s = agenda.next(ledger);
            if (s >= 0) {
                ledger.setState(s, SignalLedger.DISPATCHED);
                ledger.logEvent(t, SignalLedger.EV_BROADCAST, s);
                int recv = g.reach(ledger.module(s), dist);
                for (int v = 0; v < nMod; v++) if (dist[v] > 0) r.reached[v] = true;
                int wait = t - ledger.arrival(s);
                r.bTick.add(t); r.bId.add(ledger.id(s)); r.bRecv.add(recv); r.bWait.add(wait);
                if (ledger.prio(s) <= URGENT_MAX) r.waitUrgent.add(wait); else r.waitOrdinary.add(wait);
                r.coverageSum += (nMod > 1) ? (double) recv / (nMod - 1) : 1.0;
            }
        }
        // órdenes con tick posterior al último vencimiento: su señal ya terminó, se rechazan por fila (no se pierden en silencio)
        while (oi < nOps) {
            int row = ordO[oi++];
            r.runtimeRejected.append("ops.csv,").append(in.oLine.get(row)).append(",senal_finalizada\n");
            r.runtimeRejectedCount++;
        }
        r.ticks = maxTick + 1;
        return r;
    }
}
