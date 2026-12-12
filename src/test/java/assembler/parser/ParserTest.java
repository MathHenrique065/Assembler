package assembler.parser;

import static assembler.TestSupport.assertEquals;
import static assembler.TestSupport.assertTrue;
import static assembler.TestSupport.test;

import java.util.List;

public final class ParserTest {

    private ParserTest() {
    }

    public static void run() {
        System.out.println("ParserTest");

        test("ignora comentários, linhas vazias e espaços", () -> {
            Parser p = new Parser(List.of("// comentário", "", "   @2   // inline", "  D = A  "));
            p.advance();
            assertEquals("@2", p.currentInstruction());
            assertEquals(3, p.lineNumber());
            p.advance();
            assertEquals("D=A", p.currentInstruction());
            assertTrue(!p.hasMoreLines(), "não deveria haver mais linhas");
        });

        test("identifica tipos A, C e L", () -> {
            Parser p = new Parser(List.of("@x", "(LOOP)", "0;JMP"));
            p.advance();
            assertEquals(InstructionType.A_INSTRUCTION, p.instructionType());
            p.advance();
            assertEquals(InstructionType.L_INSTRUCTION, p.instructionType());
            p.advance();
            assertEquals(InstructionType.C_INSTRUCTION, p.instructionType());
        });

        test("symbol de instruções A e L", () -> {
            Parser p = new Parser(List.of("@sum", "(END)"));
            p.advance();
            assertEquals("sum", p.symbol());
            p.advance();
            assertEquals("END", p.symbol());
        });

        test("dest, comp e jump com campos omitidos", () -> {
            Parser p = new Parser(List.of("MD=M-1", "D;JGT", "AM=M+1;JNE", "0"));
            p.advance();
            assertEquals("MD", p.dest());
            assertEquals("M-1", p.comp());
            assertEquals("", p.jump());
            p.advance();
            assertEquals("", p.dest());
            assertEquals("D", p.comp());
            assertEquals("JGT", p.jump());
            p.advance();
            assertEquals("AM", p.dest());
            assertEquals("M+1", p.comp());
            assertEquals("JNE", p.jump());
            p.advance();
            assertEquals("0", p.comp());
        });

        test("reset volta ao início", () -> {
            Parser p = new Parser(List.of("@1", "@2"));
            p.advance();
            p.advance();
            p.reset();
            assertTrue(p.hasMoreLines(), "deveria ter linhas após reset");
            p.advance();
            assertEquals("@1", p.currentInstruction());
        });
    }
}
