package assembler.symboltable;

import java.util.HashMap;
import java.util.Map;

/**
 * Tabela de símbolos do Hack Assembler: associa rótulos e variáveis a endereços.
 * Já vem preenchida com os símbolos predefinidos da plataforma Hack.
 */
public class SymbolTable {

    private final Map<String, Integer> table = new HashMap<>();

    public SymbolTable() {
        for (int i = 0; i <= 15; i++) {
            table.put("R" + i, i);
        }
        table.put("SP", 0);
        table.put("LCL", 1);
        table.put("ARG", 2);
        table.put("THIS", 3);
        table.put("THAT", 4);
        table.put("SCREEN", 16384);
        table.put("KBD", 24576);
    }

    /** Adiciona o par (símbolo, endereço) à tabela. */
    public void addEntry(String symbol, int address) {
        table.put(symbol, address);
    }

    /** Indica se a tabela contém o símbolo. */
    public boolean contains(String symbol) {
        return table.containsKey(symbol);
    }

    /** Retorna o endereço associado ao símbolo. */
    public int getAddress(String symbol) {
        Integer address = table.get(symbol);
        if (address == null) {
            throw new IllegalArgumentException("Símbolo não encontrado: " + symbol);
        }
        return address;
    }
}
