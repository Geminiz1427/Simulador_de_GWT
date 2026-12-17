package workspace;

/** Agenda de despacho: decide qué señal ocupa el canal en un tick. 
 * Las dos políticas comparten esta interfaz. */
public interface Agenda {
    String name();
    // Una señal acaba de llegar (ya está en el ledger).
    void arrive(SignalLedger l, int sig);
    // La prioridad de la señal cambió (el ledger ya tiene la nueva prioridad y versión).
    void update(SignalLedger l, int sig);
    // Devuelve la posición de la señal a despachar o -1; descarta entradas caducadas u obsoletas. 
    int next(SignalLedger l);
    long comparisons();
    long inserted();
    long extracted();
    long staleDiscards();
    long expiredDiscards();
    int maxSize();
}
