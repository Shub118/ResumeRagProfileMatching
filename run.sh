#!/bin/bash
export PATH="$PATH:/Users/shubhampandey/Library/Python/3.9/bin"

# --- 1. Environment Variables ---
export DB_HOST=localhost
export DB_PORT=3306
export DB_NAME=resumerag
export DB_USER=shubh118
export DB_PASS=shubham123
export OLLAMA_HOST=localhost
export OLLAMA_PORT=11434
export CHAT_MODEL=gemma4
export EMBED_MODEL=nomic-embed-text
export CHROMA_HOST=http://localhost
export CHROMA_PORT=8000
export RESUME_DIR="./resumes"

echo "🍎 Starting macOS Local Environment Setup..."

# --- 2. Start ChromaDB Server ---
# Checks if port 8000 is occupied using macOS-native lsof
if lsof -Pi :$CHROMA_PORT -sTCP:LISTEN -t >/dev/null ; then
    echo "✅ ChromaDB is already running on port $CHROMA_PORT."
else
    echo "📦 Starting ChromaDB server locally..."
    # On Mac, ensure your python environment is active if chroma was installed via venv
    chroma run --path ./chroma_data --port $CHROMA_PORT > /dev/null 2>&1 &
    disown # Detaches the process so it keeps running if the terminal closes
    sleep 5 # Increased sleep for macOS initialization
fi

# --- 3. Check/Start MySQL via Homebrew ---
if mysqladmin -u$DB_USER -p$DB_PASS ping >/dev/null 2>&1; then
    echo "✅ MySQL is up and reachable."
else
    echo "🔍 MySQL is not responding. Attempting to start via Homebrew..."
    brew services start mysql
    sleep 5
    # Final check
    if ! mysqladmin -u$DB_USER -p$DB_PASS ping >/dev/null 2>&1; then
        echo "❌ Could not start MySQL. Please check 'brew services list'."
        exit 1
    fi
fi

# --- 4. Handle Ollama (macOS App) ---
echo "🤖 Checking Ollama status..."
# On Mac, Ollama usually runs as a menu bar app
if ! curl -s http://$OLLAMA_HOST:$OLLAMA_PORT/api/tags > /dev/null; then
    echo "🚀 Launching Ollama app..."
    open -a Ollama
    sleep 5
fi

echo "📥 Ensuring models are present..."
ollama pull $CHAT_MODEL
ollama pull $EMBED_MODEL

# --- 5. Prepare Resume Directory ---
if [ ! -d "$RESUME_DIR" ]; then
    mkdir -p "$RESUME_DIR"
    echo "📁 Created directory: $RESUME_DIR"
fi

# --- 6. Launch Spring Application ---
echo "☕ Booting up Resume RAG..."
# Using zsh/bash compatible permission check
if [ ! -x "./gradlew" ]; then
    chmod +x gradlew
fi

./gradlew bootRun
