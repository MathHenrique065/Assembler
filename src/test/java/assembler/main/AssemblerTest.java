package assembler.main;

import static assembler.TestSupport.assertEquals;
import static assembler.TestSupport.assertThrows;
import static assembler.TestSupport.test;

import assembler.parser.Parser;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Testes de ponta a ponta: monta cada programa de tests/programs e compara
 * com o .hack esperado em tests/expected.
 */
public final class AssemblerTest {

    private AssemblerTest() {
    }

    public static void run() {
        System.out.println("AssemblerTest");

        for (String name : List.of("Add", "MaxL", "Max", "RectL", "Rect", "Sum")) {
            test("monta " + name + ".asm igual ao esperado", () -> {
                Path asm = Path.of("tests", "programs", name + ".asm");
                Path hack = Path.of("tests", "expected", name + ".hack");
                List<String> expected = Files.readAllLines(hack).stream()
                        .map(String::strip).filter(s -> !s.isEmpty()).toList();
                assertEquals(expected, Main.assemble(new Parser(asm)));
            });
        }

        test("versões com símbolos geram o mesmo .hack que as versões L", () -> {
            assertEquals(
                    Main.assemble(new Parser(Path.of("tests", "programs", "MaxL.asm"))),
                    Main.assemble(new Parser(Path.of("tests", "programs", "Max.asm"))));
            assertEquals(
                    Main.assemble(new Parser(Path.of("tests", "programs", "RectL.asm"))),
                    Main.assemble(new Parser(Path.of("tests", "programs", "Rect.asm"))));
        });

        test("variáveis começam em 16 e rótulos não contam endereço", () -> {
            List<String> out = Main.assemble(new Parser(List.of("@a", "(L)", "@b", "@a", "@L")));
            assertEquals(List.of(Main.toBinary(16), Main.toBinary(17), Main.toBinary(16), Main.toBinary(1)), out);
        });

        test("rótulo usado antes de ser declarado", () -> {
            List<String> out = Main.assemble(new Parser(List.of("@END", "0;JMP", "(END)", "@END")));
            assertEquals(Main.toBinary(2), out.get(0));
        });

        test("erros de montagem", () -> {
            assertThrows(AssemblerException.class, () -> Main.assemble(new Parser(List.of("@32768"))));
            assertThrows(AssemblerException.class, () -> Main.assemble(new Parser(List.of("@1x"))));
            assertThrows(AssemblerException.class, () -> Main.assemble(new Parser(List.of("(A)", "(A)"))));
            assertThrows(AssemblerException.class, () -> Main.assemble(new Parser(List.of("(SP)"))));
            assertThrows(AssemblerException.class, () -> Main.assemble(new Parser(List.of("D=Q"))));
        });

        test("mensagem de erro informa a linha", () -> {
            try {
                Main.assemble(new Parser(List.of("// c", "@1", "D=Q")));
            } catch (AssemblerException e) {
                assertEquals(3, e.line());
                return;
            }
            throw new AssertionError("deveria ter lançado AssemblerException");
        });
    }
}
