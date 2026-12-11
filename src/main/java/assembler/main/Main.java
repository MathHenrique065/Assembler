package assembler.main;

import assembler.code.Code;
import assembler.parser.InstructionType;
import assembler.parser.Parser;
import assembler.symboltable.SymbolTable;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Ponto de entrada do Hack Assembler: {@code assembler caminho/Xxx.asm} gera {@code caminho/Xxx.hack}.
 *
 * <p>Funciona em duas passagens:
 * <ol>
 *   <li>registra cada rótulo {@code (XXX)} com o endereço ROM da próxima instrução;</li>
 *   <li>traduz cada instrução, alocando variáveis novas a partir do endereço RAM 16.</li>
 * </ol>
 */
public final class Main {

    /** Primeiro endereço de RAM livre para variáveis. */
    private static final int FIRST_VARIABLE_ADDRESS = 16;

    private Main() {
    }

    public static void main(String[] args) {
        if (args.length != 1 || !args[0].endsWith(".asm")) {
            System.err.println("Uso: assembler caminho/Xxx.asm");
            System.exit(1);
        }
        Path input = Path.of(args[0]);
        Path output = outputPath(input);
        try {
            List<String> binary = assemble(new Parser(input));
            Files.writeString(output, String.join("\n", binary) + "\n", StandardCharsets.UTF_8);
            System.out.println("Gerado: " + output);
        } catch (IOException e) {
            System.err.println("Erro de E/S: " + e.getMessage());
            System.exit(2);
        }
    }

    /** caminho/Xxx.asm -> caminho/Xxx.hack */
    static Path outputPath(Path input) {
        String name = input.getFileName().toString();
        return input.resolveSibling(name.substring(0, name.length() - 4) + ".hack");
    }

    /** Traduz o programa completo (duas passagens) para linhas binárias de 16 bits. */
    public static List<String> assemble(Parser parser) {
        SymbolTable symbols = new SymbolTable();
        firstPass(parser, symbols);
        parser.reset();
        return secondPass(parser, symbols);
    }

    /** Primeira passagem: associa cada rótulo ao endereço ROM da instrução seguinte. */
    static void firstPass(Parser parser, SymbolTable symbols) {
        int romAddress = 0;
        while (parser.hasMoreLines()) {
            parser.advance();
            if (parser.instructionType() == InstructionType.L_INSTRUCTION) {
                symbols.addEntry(parser.symbol(), romAddress);
            } else {
                romAddress++;
            }
        }
    }

    /** Segunda passagem: gera o código binário, resolvendo símbolos e variáveis. */
    static List<String> secondPass(Parser parser, SymbolTable symbols) {
        List<String> out = new ArrayList<>();
        int nextVariable = FIRST_VARIABLE_ADDRESS;
        while (parser.hasMoreLines()) {
            parser.advance();
            switch (parser.instructionType()) {
                case A_INSTRUCTION -> {
                    String symbol = parser.symbol();
                    int value;
                    if (Character.isDigit(symbol.charAt(0))) {
                        value = Integer.parseInt(symbol);
                    } else {
                        if (!symbols.contains(symbol)) {
                            symbols.addEntry(symbol, nextVariable++);
                        }
                        value = symbols.getAddress(symbol);
                    }
                    out.add(toBinary(value));
                }
                case C_INSTRUCTION -> out.add("111"
                        + Code.comp(parser.comp())
                        + Code.dest(parser.dest())
                        + Code.jump(parser.jump()));
                case L_INSTRUCTION -> {
                    // Rótulos não geram código
                }
            }
        }
        return out;
    }

    /** Converte um valor de 0 a 32767 para uma string binária de 16 bits. */
    static String toBinary(int value) {
        String bits = Integer.toBinaryString(value);
        return "0".repeat(16 - bits.length()) + bits;
    }
}
