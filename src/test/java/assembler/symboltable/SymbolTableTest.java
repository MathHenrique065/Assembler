package assembler.symboltable;

import static assembler.TestSupport.assertEquals;
import static assembler.TestSupport.assertTrue;
import static assembler.TestSupport.test;

public final class SymbolTableTest {

    private SymbolTableTest() {
    }

    public static void run() {
        System.out.println("SymbolTableTest");

        test("símbolos predefinidos", () -> {
            SymbolTable t = new SymbolTable();
            assertEquals(0, t.getAddress("SP"));
            assertEquals(4, t.getAddress("THAT"));
            assertEquals(15, t.getAddress("R15"));
            assertEquals(16384, t.getAddress("SCREEN"));
            assertEquals(24576, t.getAddress("KBD"));
        });

        test("addEntry e contains", () -> {
            SymbolTable t = new SymbolTable();
            assertTrue(!t.contains("LOOP"), "LOOP não deveria existir");
            t.addEntry("LOOP", 10);
            assertTrue(t.contains("LOOP"), "LOOP deveria existir");
            assertEquals(10, t.getAddress("LOOP"));
        });
    }
}
