package assembler.parser;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Lê um programa Assembly Hack, descarta comentários e espaços em branco
 * e permite percorrer as instruções uma a uma.
 */
public class Parser {

    private final List<String> lines;
    /** Número da linha original (1-based) de cada instrução, para mensagens de erro. */
    private final List<Integer> lineNumbers;
    private int current = -1;
    private String instruction;

    /** Cria um parser a partir de um arquivo .asm. */
    public Parser(Path file) throws IOException {
        this(Files.readAllLines(file, StandardCharsets.UTF_8));
    }

    /** Cria um parser a partir de linhas já carregadas (útil em testes). */
    public Parser(List<String> rawLines) {
        this.lines = new ArrayList<>(rawLines.size());
        this.lineNumbers = new ArrayList<>(rawLines.size());
        for (int i = 0; i < rawLines.size(); i++) {
            String clean = clean(rawLines.get(i));
            if (!clean.isEmpty()) {
                lines.add(clean);
                lineNumbers.add(i + 1);
            }
        }
    }

    /** Remove comentários ({@code //}) e todos os espaços em branco da linha. */
    static String clean(String line) {
        int end = line.indexOf("//");
        if (end < 0) {
            end = line.length();
        }
        // Remove espaços sem usar regex (mais rápido em arquivos grandes) e ignora BOM
        StringBuilder sb = new StringBuilder(end);
        for (int i = 0; i < end; i++) {
            char c = line.charAt(i);
            if (!Character.isWhitespace(c) && c != '\uFEFF') {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    /** Indica se ainda há instruções a serem lidas. */
    public boolean hasMoreLines() {
        return current + 1 < lines.size();
    }

    /** Avança para a próxima instrução, que passa a ser a instrução corrente. */
    public void advance() {
        if (!hasMoreLines()) {
            throw new IllegalStateException("Não há mais instruções para ler");
        }
        current++;
        instruction = lines.get(current);
    }

    /** Volta ao início do arquivo (usado entre a primeira e a segunda passagem). */
    public void reset() {
        current = -1;
        instruction = null;
    }

    /** Retorna o texto (já limpo) da instrução corrente. */
    public String currentInstruction() {
        return instruction;
    }

    /** Retorna o número da linha, no arquivo original, da instrução corrente. */
    public int lineNumber() {
        return current >= 0 ? lineNumbers.get(current) : 0;
    }

    /** Retorna o tipo da instrução corrente. */
    public InstructionType instructionType() {
        if (instruction.startsWith("@")) {
            return InstructionType.A_INSTRUCTION;
        }
        if (instruction.startsWith("(") && instruction.endsWith(")")) {
            return InstructionType.L_INSTRUCTION;
        }
        return InstructionType.C_INSTRUCTION;
    }

    /**
     * Retorna o símbolo ou número decimal de {@code @xxx} ou o rótulo de {@code (xxx)}.
     * Só deve ser chamado para instruções A ou L.
     */
    public String symbol() {
        return switch (instructionType()) {
            case A_INSTRUCTION -> instruction.substring(1);
            case L_INSTRUCTION -> instruction.substring(1, instruction.length() - 1);
            default -> throw new IllegalStateException("symbol() chamado em instrução C: " + instruction);
        };
    }

    /** Retorna o campo dest da instrução C corrente ("" se omitido). */
    public String dest() {
        requireC("dest");
        int eq = instruction.indexOf('=');
        return eq >= 0 ? instruction.substring(0, eq) : "";
    }

    /** Retorna o campo comp da instrução C corrente. */
    public String comp() {
        requireC("comp");
        int eq = instruction.indexOf('=');
        int semi = instruction.indexOf(';');
        int start = eq >= 0 ? eq + 1 : 0;
        int end = semi >= 0 ? semi : instruction.length();
        return instruction.substring(start, end);
    }

    /** Retorna o campo jump da instrução C corrente ("" se omitido). */
    public String jump() {
        requireC("jump");
        int semi = instruction.indexOf(';');
        return semi >= 0 ? instruction.substring(semi + 1) : "";
    }

    private void requireC(String method) {
        if (instructionType() != InstructionType.C_INSTRUCTION) {
            throw new IllegalStateException(method + "() só vale para instruções C: " + instruction);
        }
    }
}
