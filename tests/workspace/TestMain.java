package workspace;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Random;

/**
 * Pruebas sin dependencias externas. Uso: java -cp out workspace.TestMain [--case S01..S13|E2E|CS166|EXT].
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
        else if (args.length != 0) { System.err.println("Uso: TestMain [--case S01..S13|E2E|CS166|EXT]"); System.exit(2); }
        String[] names = {"S01", "S02", "S03", "S04", "S05", "S06", "S07", "S08", "S09", "S10", "S11", "S12", "S13", "E2E", "CS166", "EXT"};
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
            case "S10": s10(); return true;
            case "S11": s11(); return true;
            case "S12": s12(); return true;
            case "S13": s13(); return true;
            case "E2E": e2e(); return true;
            case "CS166": cs166(); return true;
            case "EXT": ext(); return true;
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

    private static void eqB(boolean x, boolean y, String what) {
        if (x != y) throw new AssertionError(what + ": lista y matriz discrepan");
    }

    // ---------------------------------------------------------------- S10
    private static void s10() {
        BroadcastTotals tot = new BroadcastTotals();
        check(!tot.containsKey(3), "ausencia");
        eq(-1, tot.get(3), "get de ausente");
        int n = tot.countByModule(0, new int[] {0, 2, 2, 5});
        eq(2, n, "el receptor 2 no se cuenta dos veces");
        eq(1, tot.get(0), "frecuencia del origen");
        tot.put(0, 9);
        eq(9, tot.get(0), "actualización de map");
        tot.addFrequency(0);
        eq(10, tot.get(0), "frecuencia tras actualización");
        // contraste de los dos Sets (hash y AVL) con dos caminos al mismo receptor
        BroadcastTotals hashSide = new BroadcastTotals(), avlSide = new BroadcastTotals();
        int[] reached = {0, 2, 3, 2, 3, 7};          // 2 y 3 llegan por dos caminos
        eq(3, hashSide.countByModule(0, reached), "Set hash: receptores distintos");
        eq(3, avlSide.countByModuleOrdered(0, reached), "Set AVL: receptores distintos");
        BroadcastTotals.ReceiverSet hs = new BroadcastTotals.ReceiverSet();
        BroadcastTotals.OrderedReceiverSet os = new BroadcastTotals.OrderedReceiverSet();
        for (int m : new int[] {4, 9, 4, 1, 9, 9}) eqB(hs.add(m), os.add(m), "add en ambos Sets");
        eq(3, hs.size(), "tamaño hash"); eq(hs.size(), os.size(), "tamaños iguales");
        check(hs.contains(9) && os.contains(9) && !hs.contains(5) && !os.contains(5), "pertenencia y ausencia iguales");
        // el módulo origen no cuenta como receptor aunque aparezca en el alcance
        eq(0, new BroadcastTotals().countByModule(4, new int[] {4}), "solo el origen: cero receptores");
        eq(0, new BroadcastTotals().countByModule(4, null), "sin alcance: cero receptores");
        System.out.println("OK S10: dos caminos al mismo receptor cuentan una vez en el Set hash y en el AVL (detectaría un Set que no compara la clave)");
    }

    private static GraphView diamond(GraphView g) {
        g.addEdge(0, 1); g.addEdge(0, 2); g.addEdge(1, 3); g.addEdge(2, 3);
        return g;
    }

    // ---------------------------------------------------------------- S11
    private static void s11() {
        GraphView[] gs = {diamond(new WorkspaceGraph(5)), diamond(new MatrixGraph(5))};   // vértice 4 aislado
        int[][] dists = new int[2][5];
        for (int k = 0; k < 2; k++) {
            GraphView g = gs[k];
            eq(3, g.reach(0, dists[k]), "alcanzados desde 0 (" + (k == 0 ? "lista" : "matriz") + ")");
            int[] want = {0, 1, 1, 2, -1};
            for (int v = 0; v < 5; v++) eq(want[v], dists[k][v], "distancia a " + v);
            check(!g.addEdge(0, 1) && !g.addEdge(1, 0) && !g.addEdge(2, 2), "duplicado y autoenlace se rechazan");
            check(g.hasEdge(3, 1) && g.hasEdge(1, 3), "simetría");
            eq(2, g.outDegree(3), "grado de 3"); eq(0, g.outEdges(1)[0], "vecinos ascendentes de 1: primero 0"); eq(3, g.outEdges(1)[1], "vecinos ascendentes de 1: luego 3");
            eq(0, g.reach(4, dists[k]), "desde el aislado solo se alcanza a sí mismo"); eq(0, dists[k][4], "fuente a distancia 0");
            check(g.removeEdge(1, 3) && !g.hasEdge(3, 1) && !g.removeEdge(1, 3), "baja de arista en ambas orientaciones");
            g.reach(0, dists[k]);
            eq(2, dists[k][3], "3 sigue a 2 saltos por 0-2-3");
            g.removeEdge(0, 2);
            g.reach(0, dists[k]);
            eq(-1, dists[k][3], "sin 0-2 el vértice 3 es inalcanzable");
        }
        Random rnd = new Random(11);
        for (int iter = 0; iter < 300; iter++) {
            int n = 1 + rnd.nextInt(12);
            GraphView a = new WorkspaceGraph(n), b = new MatrixGraph(n);
            int m = rnd.nextInt(n * 2 + 1);
            for (int e = 0; e < m; e++) { int x = rnd.nextInt(n), y = rnd.nextInt(n); eqB(a.addEdge(x, y), b.addEdge(x, y), "addEdge"); }
            int[] da = new int[n], db = new int[n];
            for (int s = 0; s < n; s++) {
                eq(a.reach(s, da), b.reach(s, db), "conteo de alcanzados");
                for (int v = 0; v < n; v++) eq(da[v], db[v], "niveles lista vs matriz");
            }
        }
        System.out.println("OK S11: BFS por niveles igual en lista y matriz (diamante, aislado, 300 grafos aleatorios) (detectaría marcar al desencolar o niveles incorrectos)");
    }

    // ---------------------------------------------------------------- S12
    private static void s12() {
        WorkspaceGraph g = new WorkspaceGraph(6);
        g.addEdge(0, 1); g.addEdge(1, 2); g.addEdge(2, 0); // triángulo
        g.addEdge(3, 4); // camino de longitud 1; el 5 queda aislado
        WorkspaceGraph.Partition p = g.scanPartitions();
        eq(3, p.components, "triángulo, camino y aislado");
        check(p.cycle, "el triángulo es ciclo");
        eq(p.componentOf[0], p.componentOf[1], "0 y 1 juntos");
        eq(p.componentOf[0], p.componentOf[2], "0 y 2 juntos");
        check(p.componentOf[3] != p.componentOf[0], "el camino es otra componente");
        check(p.componentOf[5] != p.componentOf[3], "el aislado es otra");
        WorkspaceGraph line = new WorkspaceGraph(4);
        line.addEdge(0, 1); line.addEdge(1, 2); line.addEdge(2, 3);
        WorkspaceGraph.Partition q = line.scanPartitions();
        eq(1, q.components, "un camino largo es una componente");
        check(!q.cycle, "un camino no tiene ciclo");
        System.out.println("OK S12: componentes y ciclo (detectaría marcar la arista al padre como ciclo)");
    }

    // ---------------------------------------------------------------- S13
    private static void s13() {
        SignalLedger l = new SignalLedger(2);
        WorkspaceTick tick = new WorkspaceTick(l, new BroadcastAgenda(new BinaryHeap()));
        check(tick.submit(1, 0, 0, 3, 10), "llegada de la señal 1");
        check(tick.submit(2, 0, 1, 1, 10), "llegada de la señal 2");
        eq(2, l.size(), "dos señales en el ledger"); check(l.checkInvariants(), "invariantes tras las llegadas");
        check(!tick.submit(2, 0, 1, 9, 10), "reenviar un id pendiente se rechaza");
        eq(2, l.size(), "el reenvío no altera el ledger"); eq(1, l.prio(1), "ni la prioridad de la señal original");
        check(!tick.submit(3, 5, 0, 1, 5), "vence no posterior a la llegada se rechaza");
        eq(2, l.size(), "la operación inválida no altera el ledger");
        check(tick.updateIfPending(1, 0), "actualización de pendiente (la posición 1, id 2, pasa a prioridad 0)");
        eq(1, tick.version(1), "versión sube"); eq(0, tick.version(0), "la otra señal no cambia de versión");
        int got = tick.commitBroadcast(new int[] {0, 1, 1});
        eq(1, got, "la señal actualizada (posición 1, prioridad 0) sale antes que la de prioridad 3");
        eq(SignalLedger.DISPATCHED, tick.state(1), "queda despachada");
        check(!tick.updateIfPending(1, 7), "no revive una despachada"); eq(SignalLedger.DISPATCHED, tick.state(1), "sigue despachada");
        check(!tick.submit(2, 6, 1, 0, 20), "reenviar el id de una señal despachada se rechaza");
        eq(2, l.size(), "el reenvío tras despachar tampoco crea una señal nueva");
        int ver = tick.version(1);
        check(!tick.expireIfPending(1), "no caduca una despachada"); eq(ver, tick.version(1), "versión intacta tras operación inválida");
        eq(1, tick.totals().get(1), "frecuencia del módulo origen (el 1) tras un despacho"); eq(-1, tick.totals().get(0), "el módulo 0 aún no ha difundido");
        check(tick.expireIfPending(0), "caduca la otra"); eq(SignalLedger.EXPIRED, tick.state(0), "queda caducada");
        check(!tick.submit(1, 7, 0, 0, 30), "reenviar el id de una caducada se rechaza");
        eq(-1, tick.commitBroadcast(new int[] {0}), "no hay pendiente");
        eq(1, tick.broadcasts(), "un único despacho");
        check(l.checkInvariants(), "invariantes del ledger al final");
        System.out.println("OK S13: llegada, actualización, despacho, caducidad y reenvío de id con revisión tras cada paso (detectaría mutar el ledger en una orden inválida)");
    }

    private static String read(Path p) throws IOException { return new String(Files.readAllBytes(p), StandardCharsets.UTF_8); }

    private static void golden(String input, String kind, String goldenDir) throws IOException {
        InputData d = InputData.load(Paths.get(input));
        Agenda a = Main.makeAgenda(kind);
        Simulator.Result r = Simulator.run(d, a);
        Path g = Paths.get("tests/golden", goldenDir);
        eqS(read(g.resolve("broadcasts.csv")), Report.broadcastsCsv(r), goldenDir + "/broadcasts.csv");
        eqS(read(g.resolve("expired.csv")), Report.expiredCsv(r), goldenDir + "/expired.csv");
        eqS(read(g.resolve("rejected.csv")), Report.rejectedCsv(d, r), goldenDir + "/rejected.csv");
        eqS(read(g.resolve("stats.csv")), Report.statsCsv(d, r, a), goldenDir + "/stats.csv");
    }

    private static void expectInputError(Path dir, String what) {
        try { InputData.load(dir); } catch (InputException e) { return; }
        throw new AssertionError(what + ": debía lanzar InputException");
    }

    private static void write(Path dir, String name, String content) throws IOException {
        Files.write(dir.resolve(name), content.getBytes(StandardCharsets.UTF_8));
    }

    private static void randomCase(Path dir, Random rnd) throws IOException {
        int nm = 1 + rnd.nextInt(8);
        StringBuilder mods = new StringBuilder("id\n"), links = new StringBuilder("a,b\n"), sigs = new StringBuilder("id,tick,modulo,prioridad,vence\n"), ops = new StringBuilder("tick,id,nueva_prioridad\n");
        int[] modId = new int[nm];
        for (int i = 0; i < nm; i++) { modId[i] = i * 3 + 1; mods.append(modId[i]).append('\n'); }
        for (int e = rnd.nextInt(nm * 2); e > 0; e--) {
            int a = rnd.nextInt(nm), b = rnd.nextInt(nm);
            if (a != b) links.append(modId[a]).append(',').append(modId[b]).append('\n');   // duplicados se ignoran por contrato; el oráculo tolera repetidos
        }
        int ns = rnd.nextInt(26);
        int[] sid = new int[ns], stick = new int[ns];
        for (int i = 0; i < ns; i++) {
            sid[i] = 1000 + i * 7 + rnd.nextInt(5);
            stick[i] = rnd.nextInt(10);
            sigs.append(sid[i]).append(',').append(stick[i]).append(',').append(modId[rnd.nextInt(nm)]).append(',').append(rnd.nextInt(10)).append(',').append(stick[i] + 1 + rnd.nextInt(8)).append('\n');
        }
        if (ns > 0) for (int o = rnd.nextInt(11); o > 0; o--) {
            int k = rnd.nextInt(ns);
            ops.append(stick[k] + rnd.nextInt(6)).append(',').append(sid[k]).append(',').append(rnd.nextInt(10)).append('\n');
        }
        write(dir, "modules.csv", mods.toString()); write(dir, "links.csv", links.toString());
        write(dir, "signals.csv", sigs.toString()); write(dir, "ops.csv", ops.toString());
    }

    // ---------------------------------------------------------------- E2E (flujo completo)
    private static void e2e() throws Exception {
        golden("data/demo", "prioridad", "demo_prioridad");
        golden("data/demo", "fifo", "demo_fifo");
        golden("data/demo_invalid", "prioridad", "demo_invalid_prioridad");
        // entradas ilegibles o inválidas para la corrida -> InputException (el CLI sale con código 2)
        Path tmp = Files.createTempDirectory("g08");
        expectInputError(tmp, "directorio sin archivos");
        write(tmp, "modules.csv", "id\n0\n"); write(tmp, "links.csv", "a;b\n"); write(tmp, "signals.csv", "id,tick,modulo,prioridad,vence\n");
        expectInputError(tmp, "cabecera de links.csv incorrecta");
        write(tmp, "links.csv", "a,b\n"); write(tmp, "signals.csv", "");
        expectInputError(tmp, "signals.csv vacío");
        write(tmp, "signals.csv", "id,tick,modulo,prioridad,vence\n");   // caso vacío válido: sin señales
        InputData empty = InputData.load(tmp);
        Simulator.Result er = Simulator.run(empty, new FifoAgenda());
        eq(0, er.bTick.size(), "sin señales no hay difusiones");
        eqS("tick,id,receptores,espera\n", Report.broadcastsCsv(er), "cabecera sola con entrada vacía");
        // equivalencia contra el oráculo independiente en entradas aleatorias pequeñas
        for (int seed = 1; seed <= 300; seed++) {
            Path dir = Files.createTempDirectory("g08r");
            randomCase(dir, new Random(seed));
            for (int p = 0; p < 2; p++) {
                boolean prio = p == 1;
                Oracle o = Oracle.run(dir, prio);
                InputData d = InputData.load(dir);
                Simulator.Result r = Simulator.run(d, Main.makeAgenda(prio ? "prioridad" : "fifo"));
                String ctx = "semilla " + seed + (prio ? " prioridad" : " fifo");
                eq(o.broadcasts.size(), r.bTick.size(), ctx + ": número de difusiones");
                for (int i = 0; i < o.broadcasts.size(); i++) {
                    int[] w = o.broadcasts.get(i);
                    eq(w[0], r.bTick.get(i), ctx + ": tick #" + i); eq(w[1], r.bId.get(i), ctx + ": id #" + i);
                    eq(w[2], r.bRecv.get(i), ctx + ": receptores #" + i); eq(w[3], r.bWait.get(i), ctx + ": espera #" + i);
                }
                eq(o.expired.size(), r.expId.size(), ctx + ": caducadas");
                for (int i = 0; i < o.expired.size(); i++) eq(o.expired.get(i), r.expId.get(i), ctx + ": id caducada #" + i);
            }
        }
        System.out.println("OK E2E: salidas doradas (demo, demo_invalid), errores de entrada y 300 casos aleatorios contra el oráculo independiente");
    }

    // ---------------------------------------------------------------- CS166 (extensión)
    private static void cs166() {
        // traza propia: cuatro señales del mismo tick; sale por prioridad y, a igual prioridad, por id
        int[] prios = {3, 6, 2, 5};
        int[] want = {12, 10, 13, 11};
        EntryQueue bin = new BinaryHeap(), pai = new PairingHeap();
        for (int i = 0; i < 4; i++) { Entry e = new Entry(i, 0, prios[i], 0, 10 + i); bin.insert(e); pai.insert(e); }
        for (int k = 0; k < 4; k++) {
            eq(want[k], pai.extractMin().id, "pairing: orden de la traza #" + k);
            eq(want[k], bin.extractMin().id, "binario: orden de la traza #" + k);
        }
        check(pai.extractMin() == null && bin.extractMin() == null, "ambas vacías devuelven null");
        // equivalencia en secuencias aleatorias de altas y extracciones (cola con empates)
        Random rnd = new Random(166);
        for (int it = 0; it < 200; it++) {
            EntryQueue b = new BinaryHeap(), p = new PairingHeap();
            int next = 0;
            for (int step = 0; step < 150; step++) {
                if (rnd.nextInt(3) > 0 || b.size() == 0) {
                    Entry e = new Entry(next, 0, rnd.nextInt(4), rnd.nextInt(3), next);
                    next++;
                    b.insert(e); p.insert(e);
                } else {
                    Entry x = b.extractMin(), y = p.extractMin();
                    eq(x.id, y.id, "extracción " + it + "/" + step);
                }
                eq(b.size(), p.size(), "tamaños iguales");
            }
            while (b.size() > 0) eq(b.extractMin().id, p.extractMin().id, "vaciado " + it);
            eq(0, p.size(), "pairing vacío");
        }
        // misma política con actualizaciones y caducidades: las dos agendas despachan lo mismo y descartan lo mismo
        for (int it = 0; it < 100; it++) {
            SignalLedger l = new SignalLedger(4);
            BroadcastAgenda a = new BroadcastAgenda(new BinaryHeap()), c = new BroadcastAgenda(new PairingHeap());
            int n = 0;
            for (int step = 0; step < 120; step++) {
                int r = rnd.nextInt(10);
                if (r < 4 || n == 0) {
                    int idx = l.appendSignal(n++, step, 0, rnd.nextInt(10), step + 1 + rnd.nextInt(30));
                    a.arrive(l, idx); c.arrive(l, idx);
                } else if (r < 6) {
                    int idx = rnd.nextInt(n);
                    if (l.state(idx) == SignalLedger.PENDING) { l.setPrio(idx, rnd.nextInt(10)); l.bumpVersion(idx); a.update(l, idx); c.update(l, idx); }
                } else if (r < 7) {
                    int idx = rnd.nextInt(n);
                    if (l.state(idx) == SignalLedger.PENDING) l.setState(idx, SignalLedger.EXPIRED);
                } else {
                    int sa = a.next(l), sc = c.next(l);
                    eq(sa, sc, "misma señal despachada " + it + "/" + step);
                    if (sa >= 0) l.setState(sa, SignalLedger.DISPATCHED);
                }
            }
            eq(a.inserted(), c.inserted(), "insertadas"); eq(a.extracted(), c.extracted(), "extraídas");
            eq(a.staleDiscards(), c.staleDiscards(), "obsoletas descartadas"); eq(a.expiredDiscards(), c.expiredDiscards(), "caducadas descartadas");
        }
        check(pai.comparisons() > 0 && bin.comparisons() > 0, "las comparaciones se cuentan");
        // contraejemplo de peor caso: altas crecientes dejan la raíz con n-1 hijos y la primera extracción paga por todos
        EntryQueue b1 = new BinaryHeap(), p1 = new PairingHeap();
        for (int i = 1; i <= 1000; i++) { Entry e = new Entry(i, 0, i, 0, i); b1.insert(e); p1.insert(e); }
        long bc = b1.comparisons(), pc = p1.comparisons();
        b1.extractMin(); p1.extractMin();
        eq(18, b1.comparisons() - bc, "binario: comparaciones de la primera extracción");
        eq(998, p1.comparisons() - pc, "pairing: la primera extracción cuesta n-2 comparaciones (peor caso)");
        while (b1.size() > 0) { b1.extractMin(); p1.extractMin(); }
        eq(15965, b1.comparisons(), "binario: total de 1000 altas y 1000 extracciones");
        eq(4261, p1.comparisons(), "pairing: total; gana en conjunto por amortización");
        System.out.println("OK CS166: pairing heap y heap binario despachan lo mismo, con empates, actualizaciones y caducadas; contraejemplo de peor caso reproducido (detectaría perder un hijo en la segunda pasada)");
    }

    private static void writeMap(Path dir, String name, String body, int h, int w) throws IOException {
        write(dir, name, "type octile\nheight " + h + "\nwidth " + w + "\nmap\n" + body);
    }

    // ---------------------------------------------------------------- EXT (carga externa)
    private static void ext() throws Exception {
        Path tmp = Files.createTempDirectory("g08map");
        // 2x2 abierto: orden BFS (0,0), (1,0), (0,1), (1,1); las cuatro aristas ortogonales forman un ciclo
        writeMap(tmp, "a.map", "..\n..\n", 2, 2);
        WorkspaceGraph sq = MovingAi.load(tmp.resolve("a.map"), 48);
        eq(4, sq.vertexCount(), "2x2: módulos"); eq(4, sq.edgeCount(), "2x2: aristas");
        check(sq.hasEdge(0, 1) && sq.hasEdge(0, 2) && sq.hasEdge(1, 3) && sq.hasEdge(2, 3), "2x2: aristas ortogonales");
        check(!sq.hasEdge(0, 3) && !sq.hasEdge(1, 2), "2x2: sin diagonales");
        // el orden de vecinos (arriba, abajo, izquierda, derecha) fija los índices: abajo se descubre antes que derecha
        writeMap(tmp, "o.map", "...\n.@@\n", 2, 3);
        WorkspaceGraph ord = MovingAi.load(tmp.resolve("o.map"), 48);
        eq(4, ord.vertexCount(), "orden: módulos"); eq(3, ord.edgeCount(), "orden: aristas");
        check(ord.hasEdge(0, 1) && ord.hasEdge(0, 2) && ord.hasEdge(2, 3), "orden: (0,0)-(1,0), (0,0)-(0,1) y (0,1)-(0,2)");
        check(!ord.hasEdge(1, 3), "orden: si la derecha se descubriera antes que abajo, el canal sería 1-3");
        // un muro corta el mapa: solo cuenta lo alcanzable desde la primera celda
        writeMap(tmp, "b.map", "..@..\n", 1, 5);
        WorkspaceGraph cut = MovingAi.load(tmp.resolve("b.map"), 48);
        eq(2, cut.vertexCount(), "con muro: solo las celdas alcanzables"); eq(1, cut.edgeCount(), "con muro: una arista");
        // límite de módulos
        WorkspaceGraph two = MovingAi.load(tmp.resolve("a.map"), 2);
        eq(2, two.vertexCount(), "límite de módulos"); eq(1, two.edgeCount(), "límite: una arista");
        // sin celdas transitables / cabecera inválida
        writeMap(tmp, "c.map", "@@\n", 1, 2);
        boolean failed = false;
        try { MovingAi.load(tmp.resolve("c.map"), 48); } catch (IOException e) { failed = true; }
        check(failed, "mapa sin celdas transitables debe fallar");
        write(tmp, "d.map", "nada\n");
        failed = false;
        try { MovingAi.load(tmp.resolve("d.map"), 48); } catch (IOException e) { failed = true; }
        check(failed, "mapa sin cabecera type debe fallar");
        // mapa real contra el verificador independiente (java.util, otra implementación del BFS)
        Path real = Paths.get("data/movingai/16room_000.map");
        WorkspaceGraph g = MovingAi.load(real, 48);
        eq(48, g.vertexCount(), "mapa real: 48 módulos");
        int[][] edges = Oracle.mapEdges(real, 48);
        eq(edges.length, g.edgeCount(), "mapa real: número de aristas coincide con el verificador");
        for (int[] e : edges) check(g.hasEdge(e[0], e[1]), "arista " + e[0] + "-" + e[1] + " del verificador presente");
        eq(77, g.edgeCount(), "mapa real: 77 aristas inducidas");
        WorkspaceGraph.Partition part = g.scanPartitions();
        eq(1, part.components, "las 48 celdas descubiertas por BFS forman una sola componente");
        System.out.println("OK EXT: importador Moving AI (2x2, muro, límite, errores y mapa real contra el verificador independiente) (detectaría un orden de vecinos o una arista duplicada distintos)");
    }
}
