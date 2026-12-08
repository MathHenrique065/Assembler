package assembler.code;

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

    private Code() {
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
