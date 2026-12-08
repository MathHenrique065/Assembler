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
    private int current = -1;
    private String instruction;

    /** Cria um parser a partir de um arquivo .asm. */
    public Parser(Path file) throws IOException {
        this(Files.readAllLines(file, StandardCharsets.UTF_8));
    }

    /** Cria um parser a partir de linhas já carregadas (útil em testes). */
    public Parser(List<String> rawLines) {
        this.lines = new ArrayList<>();
        for (String raw : rawLines) {
            String clean = clean(raw);
            if (!clean.isEmpty()) {
                lines.add(clean);
            }
        }
    }

    /** Remove comentários ({@code //}) e todos os espaços em branco da linha. */
    static String clean(String line) {
        int comment = line.indexOf("//");
        if (comment >= 0) {
            line = line.substring(0, comment);
        }
        return line.replaceAll("\\s+", "");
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
}
