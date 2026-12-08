package assembler.parser;

/**
 * Tipos de instrução da linguagem Assembly Hack.
 */
public enum InstructionType {
    /** Instrução de endereçamento: {@code @xxx}, onde xxx é um número ou símbolo. */
    A_INSTRUCTION,
    /** Instrução de computação: {@code dest=comp;jump}. */
    C_INSTRUCTION,
    /** Pseudo-instrução de rótulo: {@code (XXX)}. */
    L_INSTRUCTION
}
