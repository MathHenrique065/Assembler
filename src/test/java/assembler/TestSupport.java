package assembler;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Mini framework de testes sem dependências externas (dispensa JUnit/Maven).
 */
public final class TestSupport {

    private static int passed;
    private static final List<String> failures = new ArrayList<>();

    private TestSupport() {
    }

    @FunctionalInterface
    public interface TestBody {
        void run() throws Exception;
    }

    /** Executa um caso de teste, registrando sucesso ou falha. */
    public static void test(String name, TestBody body) {
        try {
            body.run();
            passed++;
            System.out.println("  ok    " + name);
        } catch (Throwable t) {
            failures.add(name + " -> " + t.getMessage());
            System.out.println("  FALHA " + name + " -> " + t.getMessage());
        }
    }

    public static void assertEquals(Object expected, Object actual) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError("esperado <" + expected + "> mas foi <" + actual + ">");
        }
    }

    public static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    /** Garante que o trecho lança a exceção indicada. */
    public static void assertThrows(Class<? extends Throwable> type, TestBody body) {
        try {
            body.run();
        } catch (Throwable t) {
            if (type.isInstance(t)) {
                return;
            }
            throw new AssertionError("esperava " + type.getSimpleName() + " mas veio " + t);
        }
        throw new AssertionError("esperava " + type.getSimpleName() + " mas nada foi lançado");
    }

    /** Imprime o resumo e encerra com código 1 se houve falhas. */
    public static void finish() {
        System.out.println();
        System.out.println(passed + " teste(s) ok, " + failures.size() + " falha(s)");
        if (!failures.isEmpty()) {
            System.exit(1);
        }
    }
}
