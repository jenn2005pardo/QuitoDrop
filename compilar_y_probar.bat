@echo off
if not exist bin mkdir bin
if not exist bin\images mkdir bin\images
copy /y assets\images\*.jpg bin\images\ >nul
dir /s /b src\*.java > sources.txt
javac -encoding UTF-8 -d bin @sources.txt
del sources.txt
if %errorlevel% neq 0 exit /b %errorlevel%
java -cp bin com.quitodrop.tests.PruebasSistema
pause
