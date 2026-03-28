@echo off
REM ============================================================
REM build.bat - Compile and package the Scientific Calculator
REM ============================================================
REM Usage:
REM   build.bat         → Compile + run tests + build JAR
REM   build.bat run     → Run the GUI after building
REM ============================================================

set SRC_DIR=src
set OUT_DIR=out
set JAR_NAME=ScientificCalculator.jar

echo Scientific Calculator Build Script
echo =====================================

REM Step 1: Clean
echo [1/4] Cleaning output...
if exist "%OUT_DIR%" rmdir /s /q "%OUT_DIR%"
mkdir "%OUT_DIR%"

REM Step 2: Compile
echo [2/4] Compiling sources...
dir /s /b "%SRC_DIR%\*.java" > sources.txt
javac -d "%OUT_DIR%" @sources.txt
if %errorlevel% neq 0 (
    echo Compilation FAILED!
    exit /b 1
)
del sources.txt
echo      Compilation successful

REM Step 3: Run tests
echo [3/4] Running unit tests...
java -cp "%OUT_DIR%" calculator.MathEngineTest

REM Step 4: Package JAR
echo [4/4] Packaging JAR...
jar cfm "%JAR_NAME%" manifest.txt -C "%OUT_DIR%" .
if %errorlevel% neq 0 (
    echo JAR packaging FAILED!
    exit /b 1
)
echo      Created: %JAR_NAME%

echo.
echo =====================================
echo Build complete!
echo.
echo To run the calculator:
echo   java -jar %JAR_NAME%
echo.

if "%1"=="run" (
    echo Launching GUI...
    java -jar "%JAR_NAME%"
)
