package assembler.code;

import java.util.HashMap;
import java.util.Map;

/**
 * Traduz os campos mnemônicos de uma instrução C para seus códigos binários.
 */
public final class Code {

    private static final Map<String, String> DEST = Map.of(
            "", "000",
            "M", "001",
            "D", "010",
            "DM", "011",
            "A", "100",
            "AM", "101",
            "AD", "110",
            "ADM", "111");

    private static final Map<String, String> JUMP = Map.of(
            "", "000",
            "JGT", "001",
            "JEQ", "010",
            "JGE", "011",
            "JLT", "100",
            "JNE", "101",
            "JLE", "110",
            "JMP", "111");

    /** comp -> 7 bits (bit a seguido de c1..c6). */
    private static final Map<String, String> COMP = new HashMap<>();

    static {
        // a = 0 (opera sobre A)
        COMP.put("0", "0101010");
        COMP.put("1", "0111111");
        COMP.put("-1", "0111010");
        COMP.put("D", "0001100");
        COMP.put("A", "0110000");
        COMP.put("!D", "0001101");
        COMP.put("!A", "0110001");
        COMP.put("-D", "0001111");
        COMP.put("-A", "0110011");
        COMP.put("D+1", "0011111");
        COMP.put("A+1", "0110111");
        COMP.put("D-1", "0001110");
        COMP.put("A-1", "0110010");
        COMP.put("D+A", "0000010");
        COMP.put("D-A", "0010011");
        COMP.put("A-D", "0000111");
        COMP.put("D&A", "0000000");
        COMP.put("D|A", "0010101");
        // a = 1 (opera sobre M)
        COMP.put("M", "1110000");
        COMP.put("!M", "1110001");
        COMP.put("-M", "1110011");
        COMP.put("M+1", "1110111");
        COMP.put("M-1", "1110010");
        COMP.put("D+M", "1000010");
        COMP.put("D-M", "1010011");
        COMP.put("M-D", "1000111");
        COMP.put("D&M", "1000000");
        COMP.put("D|M", "1010101");
        // Formas comutativas equivalentes aceitas pelo assembler oficial
        COMP.put("1+D", COMP.get("D+1"));
        COMP.put("1+A", COMP.get("A+1"));
        COMP.put("1+M", COMP.get("M+1"));
        COMP.put("A+D", COMP.get("D+A"));
        COMP.put("M+D", COMP.get("D+M"));
        COMP.put("A&D", COMP.get("D&A"));
        COMP.put("M&D", COMP.get("D&M"));
        COMP.put("A|D", COMP.get("D|A"));
        COMP.put("M|D", COMP.get("D|M"));
    }

    private Code() {
    }

    /** Retorna os 7 bits (a c1 c2 c3 c4 c5 c6) do campo comp. */
    public static String comp(String mnemonic) {
        String bits = COMP.get(mnemonic);
        if (bits == null) {
            throw new IllegalArgumentException("comp inválido: " + mnemonic);
        }
        return bits;
    }

    /**
     * Retorna os 3 bits do campo dest. A ordem dos registradores é indiferente
     * (por exemplo, {@code MD} e {@code DM} geram o mesmo código).
     */
    public static String dest(String mnemonic) {
        String key = normalizeDest(mnemonic);
        String bits = DEST.get(key);
        if (bits == null) {
            throw new IllegalArgumentException("dest inválido: " + mnemonic);
        }
        return bits;
    }

    /** Retorna os 3 bits do campo jump. */
    public static String jump(String mnemonic) {
        String bits = JUMP.get(mnemonic);
        if (bits == null) {
            throw new IllegalArgumentException("jump inválido: " + mnemonic);
        }
        return bits;
    }

    private static String normalizeDest(String mnemonic) {
        StringBuilder sb = new StringBuilder();
        for (char reg : new char[] {'A', 'D', 'M'}) {
            if (mnemonic.indexOf(reg) >= 0) {
                sb.append(reg);
            }
        }
        // Garante que não há caracteres estranhos nem repetidos
        return sb.length() == mnemonic.length() ? sb.toString() : "?";
    }
}
