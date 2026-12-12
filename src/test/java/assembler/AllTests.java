package assembler;

import assembler.code.CodeTest;
import assembler.main.AssemblerTest;
import assembler.parser.ParserTest;
import assembler.symboltable.SymbolTableTest;

/** Executa todos os testes do projeto. */
public final class AllTests {

    private AllTests() {
    }

    public static void main(String[] args) {
        ParserTest.run();
        CodeTest.run();
        SymbolTableTest.run();
        AssemblerTest.run();
        TestSupport.finish();
    }
}
