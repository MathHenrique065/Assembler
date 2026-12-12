package assembler.main;

/**
 * Erro de montagem associado a uma linha do arquivo .asm de origem.
 */
public class AssemblerException extends RuntimeException {

    private final int line;

    public AssemblerException(int line, String message) {
        super("linha " + line + ": " + message);
        this.line = line;
    }

    /** Linha (1-based) do arquivo original onde o erro ocorreu. */
    public int line() {
        return line;
    }
}
