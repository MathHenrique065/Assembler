// Programa de exemplo do Capítulo 15 ("Construindo o Assembler")
// Calcula RAM[1] = 1 + 2 + ... + RAM[0]

   @R0
   D=M
   @i
   M=D       // i = RAM[0]
   @sum
   M=0       // sum = 0
(LOOP)
   @i
   D=M
   @END
   D;JEQ     // se i == 0, vá para END
   @sum
   D=M
   @i
   D=D+M
   @sum
   M=D       // sum = sum + i
   @i
   M=M-1     // i = i - 1
   @LOOP
   0;JMP     // volte para LOOP
(END)
   @sum
   D=M
   @R1
   M=D       // RAM[1] = sum
(HALT)
   @HALT
   0;JMP     // laço infinito: todo programa Hack termina assim
