@echo off
rem Compila o assembler em out\
setlocal
if exist out rmdir /s /q out
dir /s /b src\main\java\*.java > sources.txt
javac -encoding UTF-8 -d out @sources.txt
set ERR=%ERRORLEVEL%
del sources.txt
if %ERR% neq 0 exit /b %ERR%
echo Build concluido: out\
