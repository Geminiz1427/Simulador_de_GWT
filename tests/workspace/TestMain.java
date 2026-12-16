package workspace;

/**
 * Pruebas sin dependencias externas. Uso: java -cp out workspace.TestMain [--case S01|S02|S03|S08|S09].
 * Código de salida: 0 todo bien, 1 alguna falla, 3 hay casos pendientes (aún no implementados), 2 uso incorrecto.
 * Cada prueba incluye una aserción falsable y dice qué defecto detectaría.
 */
public final class TestMain {
    private TestMain() { }

    private static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
    }

    private static void eq(long expected, long actual, String what) {
        if (expected != actual) throw new AssertionError(what + ": esperado " + expected + " pero fue " + actual);
    }

    private static void eqS(String expected, String actual, String what) {
        if (!expected.equals(actual)) throw new AssertionError(what + ": difiere.\n--- esperado\n" + expected + "--- actual\n" + actual);
    }

    public static void main(String[] args) {
        String only = null;
        if (args.length == 2 && args[0].equals("--case")) only = args[1];
        else if (args.length != 0) { System.err.println("Uso: TestMain [--case S01|S02|S03|S08|S09]"); System.exit(2); }
        String[] names = {"S01", "S02", "S03", "S08", "S09"};
        int ok = 0, fail = 0, pend = 0;
        boolean matched = false;
        for (String n : names) {
            if (only != null && !only.equalsIgnoreCase(n)) continue;
            matched = true;
            try {
                if (run(n)) ok++; else { pend++; System.out.println("PENDIENTE " + n); }
            } catch (Throwable t) {
                fail++;
                System.out.println("FALLA " + n + ": " + t.getMessage());
            }
        }
        if (!matched) { System.err.println("Caso desconocido: " + only); System.exit(2); }
        System.out.println("Resumen: ok=" + ok + " fallas=" + fail + " pendientes=" + pend);
        System.exit(fail > 0 ? 1 : (pend > 0 ? 3 : 0));
    }

    private static boolean run(String n) throws Exception {
        switch (n) {
            case "S01": s01(); return true;
            case "S02": s02(); return true;
            case "S03": s03(); return true;
            case "S08": s08(); return true;
            case "S09": s09(); return true;
            default: return false;
        }
    }

    // ---------------------------------------------------------------- S01
    private static void s01() {
        SignalLedger l = new SignalLedger(1);
        int first = l.appendSignal(100, 0, 3, 5, 9);   // primera señal de un módulo aislado (índice 3)
        for (int k = 1; k < 9; k++) l.appendSignal(100 + k, k, 0, 4, 20 + k);
        eq(9, l.size(), "tamaño");
        eq(16, l.capacity(), "capacidad tras crecer 1→2→4→8→16");
        check(l.checkInvariants(), "0 ≤ tamaño ≤ capacidad");
        eq(100, l.id(first), "id de la primera señal tras crecer");
        eq(3, l.module(first), "módulo de origen de la primera señal tras crecer");
        eq(9, l.vence(first), "vencimiento de la primera señal tras crecer");
        eq(5, l.prio(first), "prioridad de la primera señal tras crecer");
        eq(28, l.vence(8), "vencimiento de la última señal");
        boolean thrown = false;
        try { l.id(9); } catch (IndexOutOfBoundsException e) { thrown = true; }
        check(thrown, "leer fuera del prefijo lógico debe fallar");
        l.logEvent(0, SignalLedger.EV_ARRIVAL, 0);
        l.logEvent(1, SignalLedger.EV_BROADCAST, 0);
        eq(2, l.eventCount(), "sucesos registrados");
        // IntList: el mismo patrón de arreglo dinámico, con inserción y baja en posición
        IntList xs = new IntList(1);
        for (int v = 0; v < 10; v++) xs.add(v * 10);
        eq(10, xs.size(), "IntList: tamaño tras crecer desde capacidad 1");
        eq(90, xs.get(9), "IntList: último valor tras crecer");
        xs.insertAt(0, -5); xs.insertAt(11, 999);
        eq(-5, xs.get(0), "IntList: insertAt al inicio desplaza el sufijo"); eq(0, xs.get(1), "IntList: el antiguo primero pasó a la posición 1");
        eq(999, xs.get(11), "IntList: insertAt al final (i = tamaño) es válido");
        xs.removeAt(0);
        eq(0, xs.get(0), "IntList: removeAt cierra el hueco"); eq(11, xs.size(), "IntList: tamaño tras la baja");
        eq(3, xs.indexOf(30), "IntList: indexOf"); eq(-1, xs.indexOf(12345), "IntList: indexOf de ausente");
        boolean bad = false;
        try { xs.insertAt(13, 1); } catch (IndexOutOfBoundsException e) { bad = true; }
        check(bad, "IntList: insertAt más allá del tamaño debe fallar");
        System.out.println("OK S01: ledger conserva origen, clave y vencimiento al cruzar la capacidad; IntList conserva el orden al insertar y quitar (detectaría un resize que no copie algún arreglo o un desplazamiento mal hecho)");
    }

    // ---------------------------------------------------------------- S02
    private static void s02() {
        SignalJournal j = new SignalJournal();
        int[] ids = {4, 7, 7, 9, 2};
        for (int id : ids) j.record(id);
        check(j.dropDraft(7), "quita la primera ocurrencia intermedia");
        check(j.sameOrder(), "SL y DL conservan el mismo orden");
        eqS("4,7,9,2", j.sl().order(), "orden tras quitar un 7");
        check(j.dl().linksOk(), "reciprocidad del centinela");
        eq(4, j.sl().first(), "frente SL");
        eq(2, j.sl().last(), "último SL");
        eq(4, j.dl().size(), "cardinalidad");
        check(!j.dropDraft(99), "id ausente no muta");
        eq(4, j.sl().size(), "tamaño intacto si no está");
        while (j.sl().size() > 0) j.dropDraft(j.sl().first());
        eq(0, j.sl().size(), "vacía");
        eq(-1, j.dl().first(), "DL vacía");
        check(j.dl().linksOk(), "centinela tras vaciar");
        System.out.println("OK S02: dropDraft quita un intermedio y vacía; SL y DL coinciden (detectaría perder el enlace del predecesor)");
    }

    // ---------------------------------------------------------------- S03
    private static void s03() {
        BroadcastQueue q = new BroadcastQueue(4);
        q.enqueue(10); q.enqueue(11); q.enqueue(12);
        eq(10, q.poll(), "poll"); eq(11, q.poll(), "poll");
        eq(2, q.headIndex(), "índice inicial tras dos polls");
        q.enqueue(13); q.enqueue(14); q.enqueue(15);       // envuelve sin crecer
        eq(4, q.capacity(), "sin resize al llenarse exactamente");
        eq(12, q.get(0), "posición lógica 0"); eq(15, q.get(3), "posición lógica 3 con wrap-around");
        for (int v = 12; v <= 15; v++) eq(v, q.poll(), "orden FIFO con wrap-around");
        eq(2, q.headIndex(), "vuelta del índice inicial (2+4 mod 4)");
        eq(-1, q.poll(), "poll en cola vacía");
        BroadcastQueue g = new BroadcastQueue(4);          // resize con head desplazado
        g.enqueue(0); g.enqueue(1); g.poll();
        for (int v = 2; v <= 5; v++) g.enqueue(v);          // el quinto elemento fuerza crecimiento con head=1
        eq(8, g.capacity(), "capacidad tras resize");
        eq(0, g.headIndex(), "el resize reubica el frente en 0");
        for (int v = 1; v <= 5; v++) eq(v, g.poll(), "orden FIFO conservado tras resize");
        IntStack s = new IntStack();                        // traza de difusión con pila: inversión LIFO
        int[] ids = {7, 8, 9};
        for (int v : ids) s.push(v);
        eq(9, s.pop(), "LIFO"); eq(8, s.pop(), "LIFO"); eq(7, s.pop(), "LIFO"); eq(-1, s.pop(), "pila vacía");
        System.out.println("OK S03: cola circular (wrap-around y resize) y pila LIFO (detectaría copiar el arreglo sin respetar head)");
    }

    // ---------------------------------------------------------------- S08
    private static void s08() {
        SignalIds t = new SignalIds(8, false);              // dispersión identidad: 1, 9 y 17 colisionan en el bucket 1
        check(t.add(1, 100) && t.add(9, 109) && t.add(17, 117), "alta de claves con colisión");
        eq(t.bucketOf(1), t.bucketOf(9), "colisión 1/9"); eq(t.bucketOf(9), t.bucketOf(17), "colisión 9/17");
        eq(3, t.size(), "tamaño");
        check(t.contains(1) && t.contains(9) && t.contains(17), "las tres siguen distinguibles");
        eq(117, t.get(17), "valor de la clave 17");
        check(!t.contains(25), "consulta de ausente (mismo bucket)");
        check(t.remove(9), "baja de un elemento en bucket compartido");
        check(t.contains(1) && t.contains(17) && !t.contains(9), "no se pierde el otro elemento del bucket");
        check(!t.remove(9), "segunda baja del mismo elemento");
        check(!t.add(17, 999), "duplicado se rechaza"); eq(117, t.get(17), "el duplicado no pisa el valor");
        check(t.checkInvariant(), "invariante de tabla");
        eq(8, t.capacity(), "la capacidad no cambió");
        System.out.println("OK S08: encadenamiento con colisión forzada, baja sin perder al vecino, duplicados (detectaría sobrescribir el bucket o no comparar la clave)");
    }

    // ---------------------------------------------------------------- S09
    private static void s09() {
        SignalIds t = new SignalIds(4, false);
        for (int k = 0; k < 4; k++) t.add(k, k * 10);
        eq(4, t.capacity(), "n = m sin exceso no crece");
        check(!t.add(2, 0), "duplicado"); eq(4, t.capacity(), "un duplicado no cambia la capacidad"); eq(0, t.rehashCount(), "sin rehash");
        check(t.add(100, 1000), "clave nueva con n+1 > m");
        eq(8, t.capacity(), "crece al duplicar"); eq(1, t.rehashCount(), "un rehash");
        eq(5, t.size(), "n tras crecer");
        for (int k = 0; k < 4; k++) { check(t.contains(k), "clave " + k + " tras rehash"); eq(k * 10, t.get(k), "valor de " + k); eq(k & 7, t.bucketOf(k), "bucket nuevo de " + k); }
        eq(1000, t.get(100), "valor de la clave que causó el crecimiento");
        check(t.checkInvariant(), "invariante tras rehash");
        System.out.println("OK S09: α=n/m, crecimiento solo con n+1>m, rehash conserva claves y buckets (detectaría perder nodos o un índice mal recalculado)");
    }
}
