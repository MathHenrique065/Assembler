package assembler.code;

import static assembler.TestSupport.assertEquals;
import static assembler.TestSupport.assertThrows;
import static assembler.TestSupport.test;

public final class CodeTest {

    private CodeTest() {
    }

    public static void run() {
        System.out.println("CodeTest");

        test("dest em qualquer ordem", () -> {
            assertEquals("000", Code.dest(""));
            assertEquals("011", Code.dest("MD"));
            assertEquals("011", Code.dest("DM"));
            assertEquals("111", Code.dest("AMD"));
        });

        test("jump", () -> {
            assertEquals("000", Code.jump(""));
            assertEquals("001", Code.jump("JGT"));
            assertEquals("111", Code.jump("JMP"));
        });

        test("comp com a=0 e a=1", () -> {
            assertEquals("0101010", Code.comp("0"));
            assertEquals("0000010", Code.comp("D+A"));
            assertEquals("1000010", Code.comp("D+M"));
            assertEquals("1110010", Code.comp("M-1"));
        });

        test("formas comutativas", () -> {
            assertEquals(Code.comp("D+A"), Code.comp("A+D"));
            assertEquals(Code.comp("D&M"), Code.comp("M&D"));
        });

        test("mnemônicos inválidos lançam exceção", () -> {
            assertThrows(IllegalArgumentException.class, () -> Code.comp("X+1"));
            assertThrows(IllegalArgumentException.class, () -> Code.dest("MM"));
            assertThrows(IllegalArgumentException.class, () -> Code.jump("JXX"));
        });
    }
}
