package workspace;

/**
 * Pruebas sin dependencias externas. Uso: java -cp out workspace.TestMain [--case S01..S09].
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
        else if (args.length != 0) { System.err.println("Uso: TestMain [--case S01..S09]"); System.exit(2); }
        String[] names = {"S01", "S02", "S03", "S04", "S05", "S06", "S07", "S08", "S09"};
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
            case "S04": s04(); return true;
            case "S05": s05(); return true;
            case "S06": s06(); return true;
            case "S07": s07(); return true;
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

    // ---------------------------------------------------------------- S04
    private static void s04() {
        SignalOrder t = new SignalOrder();
        int[][] seq = {{2, 5}, {1, 3}, {2, 1}, {4, 0}, {1, 9}};
        for (int[] k : seq) check(t.insert(k[0], k[1]), "alta");
        check(!t.insert(2, 5), "duplicado rechazado");
        eq(5, t.size(), "n no crece con duplicado");
        check(t.findSignal(2, 1), "presente");
        check(!t.findSignal(3, 3), "ausente");
        eqS("1:3;1:9;2:1;2:5;4:0", t.inorder(), "inorder");
        check(t.parentsOk(), "padres");
        SignalOrder skewed = new SignalOrder();
        for (int i = 0; i < 8; i++) skewed.insert(i, i);
        check(skewed.height() >= 7, "alta creciente degenera (BST sin balance)");
        System.out.println("OK S04: BST no fusiona el mismo tick y rechaza duplicados (detectaría un inorder que no es creciente)");
    }

    // ---------------------------------------------------------------- S05
    private static void s05() {
        SignalOrder t = new SignalOrder();
        t.insert(2, 10); // raíz
        t.insert(1, 1);  // hoja izquierda
        t.insert(3, 1);  // hijo derecho
        t.insert(4, 2);  // hoja
        t.insert(0, 5);
        check(t.removeKey(4, 2), "baja de hoja");
        check(!t.findSignal(4, 2), "hoja ausente");
        check(t.removeKey(3, 1), "baja de un hijo (el 3 solo tenía al 4, ya borrado: ahora es hoja) o unaria");
        check(t.removeKey(2, 10), "baja de raíz");
        check(t.parentsOk() && !t.findSignal(2, 10), "raíz nueva y padres");
        SignalOrder two = new SignalOrder();
        two.insert(5, 1); two.insert(2, 1); two.insert(8, 1); two.insert(7, 1); two.insert(9, 1);
        check(two.removeKey(5, 1), "raíz con dos hijos");
        check(!two.findSignal(5, 1) && two.findSignal(8, 1) && two.findSignal(7, 1), "sucesor conserva el resto");
        check(two.parentsOk(), "padres tras dos hijos");
        eq(4, two.size(), "n baja una vez");
        check(!two.removeKey(5, 1), "clave ausente");
        eq(4, two.size(), "ausente no cambia n");
        int gone = two.removeExpired(3);
        eq(1, gone, "caduca tick 2");
        check(!two.findSignal(2, 1), "la de tick 2 salió");
        System.out.println("OK S05: baja hoja, un hijo, dos hijos, raíz y ausente (detectaría un padre colgando)");
    }

    // ---------------------------------------------------------------- S06
    private static void s06() {
        int[][] bursts = {
            {1, 2, 3, 4, 5, 6, 7},
            {7, 6, 5, 4, 3, 2, 1},
            {4, 2, 6, 1, 3, 5, 7},
            {4, 6, 5, 2, 1, 3, 7}
        };
        for (int[] b : bursts) {
            BalancedSignals a = new BalancedSignals();
            a.indexBurst(b);
            check(a.balanced(), "AVL balanceado");
            check(a.height() <= 3, "altura logarítmica frente a ráfaga de 7");
        }
        BalancedSignals look = new BalancedSignals();
        for (int id : new int[] {5, 3, 8, 1}) check(look.add(id), "alta individual");
        check(!look.add(3), "alta repetida devuelve false");
        check(look.contains(8) && look.contains(1) && !look.contains(4), "pertenencia exacta");
        BalancedSignals dup = new BalancedSignals();
        dup.indexBurst(new int[] {1, 1, 1});
        eq(1, dup.size(), "duplicado no se inserta");
        check(dup.balanced(), "un nodo está balanceado");
        System.out.println("OK S06: cuatro ráfagas quedan con |factor|≤1 (detectaría olvidar una rotación LR/RL)");
    }

    // ---------------------------------------------------------------- S07
    private static void s07() {
        int[][] raw = {{3, 0, 10}, {3, 0, 11}, {1, 0, 12}, {5, 0, 13}, {0, 1, 14}, {3, 0, 9}, {1, 2, 8}};
        Entry[] es = new Entry[raw.length];
        for (int i = 0; i < raw.length; i++) es[i] = new Entry(i, 0, raw[i][0], raw[i][1], raw[i][2]);
        BinaryHeap viaHeapify = BinaryHeap.heapify(es, es.length);
        check(viaHeapify.isHeap(), "heapify debe producir un heap");
        BinaryHeap viaInserts = new BinaryHeap();
        for (Entry e : es) { viaInserts.insert(e); check(viaInserts.isHeap(), "heap tras cada alta"); }
        int prev = -1;
        int[] expectedIds = {14, 12, 8, 9, 10, 11, 13};     // por (prio, tick, id)
        for (int k = 0; k < raw.length; k++) {
            Entry a = viaHeapify.extractMin(), b = viaInserts.extractMin();
            eq(expectedIds[k], a.id, "orden con heapify");
            eq(a.id, b.id, "heapify y altas sucesivas deben coincidir");
            check(viaHeapify.isHeap() && viaInserts.isHeap(), "heap tras extraer");
            prev = a.id;
        }
        check(prev == 13 && viaHeapify.extractMin() == null, "heap vacío devuelve null");
        // agenda: empate, caducidad y actualización en un lote
        SignalLedger l = new SignalLedger(4);
        int a = l.appendSignal(10, 0, 0, 3, 10), b = l.appendSignal(11, 0, 0, 3, 10);
        int c = l.appendSignal(12, 0, 0, 1, 2), d = l.appendSignal(13, 0, 0, 5, 10);
        BroadcastAgenda ag = new BroadcastAgenda(new BinaryHeap());
        for (int i = 0; i < 4; i++) ag.arrive(l, i);
        l.setPrio(d, 0); l.bumpVersion(d); ag.update(l, d);   // actualización: 13 pasa a prioridad 0
        l.setState(c, SignalLedger.EXPIRED);                  // 12 caduca
        eq(d, ag.next(l), "primero la señal actualizada");
        l.setState(d, SignalLedger.DISPATCHED);
        eq(a, ag.next(l), "empate 3/0: gana el id menor (10)");
        l.setState(a, SignalLedger.DISPATCHED);
        eq(b, ag.next(l), "segunda del empate (11)");
        l.setState(b, SignalLedger.DISPATCHED);
        eq(-1, ag.next(l), "solo quedan entradas obsoletas/caducadas");
        eq(1, ag.expiredDiscards(), "una entrada caducada descartada");
        eq(1, ag.staleDiscards(), "una entrada obsoleta (versión 0 de la señal 13) descartada");
        // diferencia semántica: con el mismo ledger FIFO ignora la prioridad y la actualización
        SignalLedger lf = new SignalLedger(4);
        for (int i = 0; i < 4; i++) lf.appendSignal(10 + i, 0, 0, i == 3 ? 5 : 3, 10);
        Agenda fifo = new FifoAgenda();
        for (int i = 0; i < 4; i++) fifo.arrive(lf, i);
        lf.setPrio(3, 0); lf.bumpVersion(3); fifo.update(lf, 3);
        eq(0, fifo.next(lf), "FIFO despacha por llegada aunque la señal 3 sea ahora la más urgente");
        lf.setState(0, SignalLedger.DISPATCHED);
        eq(1, fifo.next(lf), "FIFO sigue el orden de llegada");
        System.out.println("OK S07: min-heap con empates por id, heapify = altas sucesivas, caducadas y obsoletas descartadas (detectaría un comparador no total o servir la versión vieja)");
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
