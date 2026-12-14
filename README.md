# Hack Assembler — Assembly Hack → Código de Máquina

Assembler completo da linguagem **Assembly Hack** para código binário (`.hack`),
desenvolvido para o **Project 06 do Nand2Tetris**.

## Integrantes

| Nome completo | Matrícula |
|---------------|-----------|
| _PREENCHER_   | _PREENCHER_ |
| _PREENCHER_   | _PREENCHER_ |

## Linguagem e versão

- **Java 21** (testado com OpenJDK/Oracle JDK 21.0.9)
- Sem dependências externas: compila só com `javac`. O `pom.xml` permite usar Maven, se preferir.

**Por que Java?** Tipagem estática, `enum`/`switch` modernos para os tipos de instrução,
`Map` para as tabelas de tradução e a mesma linguagem do VMTranslator, o que facilita reaproveitar a organização.

## Estrutura

```
src/main/java/assembler/
├── parser/        Parser.java, InstructionType.java  → lê o .asm e separa os campos
├── code/          Code.java                          → traduz dest/comp/jump para bits
├── symboltable/   SymbolTable.java                   → símbolos predefinidos, rótulos e variáveis
└── main/          Main.java, AssemblerException.java → CLI e as duas passagens
src/test/java/assembler/                              → testes unitários e de ponta a ponta
tests/programs/    Add, MaxL, Max, RectL, Rect, Sum (.asm)
tests/expected/    saídas .hack esperadas
```

## Como funciona

1. **Primeira passagem:** percorre o programa e associa cada rótulo `(XXX)` ao endereço ROM da próxima instrução.
2. **Segunda passagem:** traduz cada instrução:
   - `@valor` → `0` + valor em 15 bits;
   - `@simbolo` → endereço da tabela; variáveis novas recebem endereços a partir de **RAM[16]**;
   - `dest=comp;jump` → `111` + `a c1..c6` + `d1d2d3` + `j1j2j3`.

Erros (constante fora de 0..32767, símbolo inválido, rótulo duplicado, mnemônico desconhecido)
são informados com o **número da linha** do arquivo de origem.

## Build e execução

### Windows

```bat
build.bat
assembler.bat caminho\Xxx.asm      &:: gera caminho\Xxx.hack
test.bat                           &:: roda todos os testes
```

### Linux / macOS

```sh
chmod +x *.sh
./build.sh
./assembler.sh caminho/Xxx.asm     # gera caminho/Xxx.hack
./test.sh                          # roda todos os testes
```

### Direto com javac/java

```sh
javac -encoding UTF-8 -d out $(find src/main/java -name '*.java')
java -cp out assembler.main.Main caminho/Xxx.asm
```

### Com Maven (opcional)

```sh
mvn package
java -jar target/assembler-1.0.0.jar caminho/Xxx.asm
```

## Testes

`test.bat` / `test.sh` executam:

- testes do **Parser** (comentários, espaços, tipos, campos);
- testes do **Code** (tabelas dest/comp/jump, formas comutativas, erros);
- testes da **SymbolTable** (predefinidos e novas entradas);
- testes de **ponta a ponta**: `Add`, `MaxL`, `Max`, `RectL`, `Rect` e `Sum` (exemplo do capítulo 15) são montados e comparados com os `.hack` esperados, garantindo também que `Max`/`MaxL` e `Rect`/`RectL` geram saídas idênticas.

### Resultado dos testes

| Programa | Etapa | O que testa | Status |
| --- | --- | --- | --- |
| `Add.asm` | Etapa 1 | `RAM[0] = 2 + 3` (sem símbolos) | ✅ Passou (idêntico ao esperado) |
| `MaxL.asm` | Etapa 1 | `RAM[2] = max(RAM[0], RAM[1])` (sem símbolos) | ✅ Passou (idêntico ao esperado) |
| `RectL.asm` | Etapa 1 | Retângulo 16×`RAM[0]` na tela (sem símbolos) | ✅ Passou (idêntico ao esperado) |
| `Max.asm` | Etapa 2 | Rótulos + pré-definidos (`R0`, `R1`, `R2`) | ✅ Passou (idêntico a `MaxL.hack`) |
| `Rect.asm` | Etapa 2 | Rótulos + variáveis + `SCREEN` + `MD=`/`DM=` | ✅ Passou (idêntico a `RectL.hack`) |
| `Sum.asm` | Etapa 2 | Exemplo do cap. 15 (`1 + 2 + ... + RAM[0]`) | ✅ Passou (idêntico à listagem do livro) |

Os arquivos gerados também podem ser conferidos no **Assembler** ou no **CPU Emulator** oficiais do Nand2Tetris (inclusive `PongL.asm` e `Pong.asm`).

## 🎥 Vídeo de Apresentação

- **Link do vídeo**: _INSERIR LINK PÚBLICO AQUI (YouTube não listado / Google Drive / Vimeo)_

