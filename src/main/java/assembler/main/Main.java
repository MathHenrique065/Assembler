package assembler.main;

import assembler.code.Code;
import assembler.parser.InstructionType;
import assembler.parser.Parser;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Ponto de entrada do Hack Assembler: {@code assembler caminho/Xxx.asm} gera {@code caminho/Xxx.hack}.
 * Esta versão ainda trata apenas programas sem símbolos.
 */
public final class Main {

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

    /** Traduz todas as instruções do parser para linhas binárias de 16 bits. */
    public static List<String> assemble(Parser parser) {
        List<String> out = new ArrayList<>();
        while (parser.hasMoreLines()) {
            parser.advance();
            if (parser.instructionType() == InstructionType.A_INSTRUCTION) {
                out.add(toBinary(Integer.parseInt(parser.symbol())));
            } else if (parser.instructionType() == InstructionType.C_INSTRUCTION) {
                out.add("111" + Code.comp(parser.comp()) + Code.dest(parser.dest()) + Code.jump(parser.jump()));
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
