package workspace;

import java.util.Arrays;

/**
 * S01 - Registro de señales y sucesos de cada tick (arreglo dinámico propio).
 * Invariante: 0 ≤ tamaño ≤ capacidad y cada señal conserva id, origen, prioridad y vencimiento al crecer.
 */
public final class SignalLedger {
    public static final int PENDING = 0, DISPATCHED = 1, EXPIRED = 2;
    public static final int EV_ARRIVAL = 0, EV_UPDATE = 1, EV_EXPIRE = 2, EV_BROADCAST = 3;

    private int[] id, tick, module, prio, vence, state, version;
    private int n, cap;
    private int[] evTick, evType, evSig;
    private int en, ecap;

    public SignalLedger(int initialCapacity) {
        cap = Math.max(1, initialCapacity);
        id = new int[cap]; tick = new int[cap]; module = new int[cap]; prio = new int[cap];
        vence = new int[cap]; state = new int[cap]; version = new int[cap];
        ecap = cap;
        evTick = new int[ecap]; evType = new int[ecap]; evSig = new int[ecap];
    }

    /** Agrega una señal (estado PENDING, versión 0) y devuelve su posición. Add O(1) amortizado; 
     * crecimiento geométrico x2. 
     * */
    public int appendSignal(int sigId, int arrivalTick, int moduleIdx, int priority, int expiry) {
        if (n == cap) grow();
        id[n] = sigId; tick[n] = arrivalTick; module[n] = moduleIdx; prio[n] = priority;
        vence[n] = expiry; state[n] = PENDING; version[n] = 0;
        return n++;
    }

    private void grow() {
        int nc = cap * 2;
        id = Arrays.copyOf(id, nc); tick = Arrays.copyOf(tick, nc); module = Arrays.copyOf(module, nc);
        prio = Arrays.copyOf(prio, nc); vence = Arrays.copyOf(vence, nc);
        state = Arrays.copyOf(state, nc); version = Arrays.copyOf(version, nc);
        cap = nc;
    }

    public void logEvent(int atTick, int type, int sigIdx) {
        if (en == ecap) {
            ecap *= 2;
            evTick = Arrays.copyOf(evTick, ecap); evType = Arrays.copyOf(evType, ecap); evSig = Arrays.copyOf(evSig, ecap);
        }
        evTick[en] = atTick; evType[en] = type; evSig[en] = sigIdx;
        en++;
    }

    private int chk(int i) {
        if (i < 0 || i >= n) throw new IndexOutOfBoundsException("señal " + i + ", tamaño " + n);
        return i;
    }

    public int size() { return n; }
    public int capacity() { return cap; }
    public int eventCount() { return en; }
    public int eventTick(int i) { return evTick[i]; }
    public int eventType(int i) { return evType[i]; }
    public int eventSignal(int i) { return evSig[i]; }

    public int id(int i) { return id[chk(i)]; }
    public int arrival(int i) { return tick[chk(i)]; }
    public int module(int i) { return module[chk(i)]; }
    public int prio(int i) { return prio[chk(i)]; }
    public int vence(int i) { return vence[chk(i)]; }
    public int state(int i) { return state[chk(i)]; }
    public int version(int i) { return version[chk(i)]; }
    public void setPrio(int i, int p) { prio[chk(i)] = p; }
    public void setState(int i, int s) { state[chk(i)] = s; }
    public void bumpVersion(int i) { version[chk(i)]++; }

    public boolean checkInvariants() { return n >= 0 && n <= cap && en <= ecap; }
}
