@echo off
cd /d "%~dp0"
if not exist bin mkdir bin
echo Compiling Women Safety & Emergency Contact Manager...
dir /s /b src\*.java > sources.txt
javac -encoding UTF-8 -d bin @sources.txt
del sources.txt
if %errorlevel% neq 0 (
    echo Compilation failed!
    pause
    exit /b 1
)
echo Launching application...
java -cp bin ui.MainFrame
