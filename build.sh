#!/bin/bash
# ============================================================
# build.sh - Compile and package the Scientific Calculator
# ============================================================
# Usage:
#   chmod +x build.sh
#   ./build.sh          → Compile + run tests + build JAR
#   ./build.sh run      → Run the GUI after building
#   ./build.sh test     → Run unit tests only
# ============================================================

SRC_DIR="src"
OUT_DIR="out"
JAR_NAME="ScientificCalculator.jar"

echo "🔧 Scientific Calculator Build Script"
echo "======================================"

# Step 1: Clean output directory
echo "[1/4] Cleaning output directory..."
rm -rf "$OUT_DIR"
mkdir -p "$OUT_DIR"

# Step 2: Compile all Java source files
echo "[2/4] Compiling sources..."
find "$SRC_DIR" -name "*.java" > sources.txt
javac -d "$OUT_DIR" @sources.txt
if [ $? -ne 0 ]; then
    echo "❌ Compilation failed!"
    exit 1
fi
rm sources.txt
echo "      ✓ Compilation successful"

# Step 3: Run unit tests
echo "[3/4] Running unit tests..."
java -cp "$OUT_DIR" calculator.MathEngineTest
if [ $? -ne 0 ]; then
    echo "⚠️  Some tests may have failed (check output above)"
fi

# Step 4: Package as executable JAR
echo "[4/4] Packaging JAR..."
jar cfm "$JAR_NAME" manifest.txt -C "$OUT_DIR" .
if [ $? -ne 0 ]; then
    echo "❌ JAR packaging failed!"
    exit 1
fi
echo "      ✓ Created: $JAR_NAME"

echo ""
echo "======================================"
echo "✅ Build complete!"
echo ""
echo "To run the calculator:"
echo "  java -jar $JAR_NAME"
echo ""

# Optionally launch GUI
if [ "$1" == "run" ]; then
    echo "🚀 Launching GUI..."
    java -jar "$JAR_NAME"
fi

if [ "$1" == "test" ]; then
    echo "🧪 Tests already run above."
fi
