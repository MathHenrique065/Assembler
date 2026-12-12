@echo off
rem Uso: assembler caminho\Xxx.asm  ->  gera caminho\Xxx.hack
setlocal
if not exist "%~dp0out\assembler\main\Main.class" call "%~dp0build.bat" || exit /b 1
java -cp "%~dp0out" assembler.main.Main %*
