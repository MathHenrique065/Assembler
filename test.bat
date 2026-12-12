@echo off
rem Compila codigo + testes e executa todos os testes
setlocal
if exist out-test rmdir /s /q out-test
dir /s /b src\main\java\*.java src\test\java\*.java > sources.txt
javac -encoding UTF-8 -d out-test @sources.txt
set ERR=%ERRORLEVEL%
del sources.txt
if %ERR% neq 0 exit /b %ERR%
java -cp out-test assembler.AllTests
