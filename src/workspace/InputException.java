package workspace;

/** Entrada ilegible o inválida para toda la corrida (el CLI termina con código distinto de cero). */
public final class InputException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public InputException(String msg) { super(msg); }
}
