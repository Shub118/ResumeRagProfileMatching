#!/bin/bash

# --- 1. Load Environment Variables (to ensure ports match) ---
export CHROMA_PORT=8000

echo "🛑 Shutting down macOS Local Environment..."

# --- 2. Stop Spring Boot (Gradle) ---
echo "☕ Stopping Spring Boot application..."
# Finds the PID of the process running the bootRun task and kills it
pkill -f 'bootRun' || echo "⚠️ Spring Boot was not running."

# --- 3. Stop ChromaDB ---
echo "📦 Stopping ChromaDB server..."
# Finds the process ID listening on the Chroma port and kills it
CHROMA_PID=$(lsof -t -i:$CHROMA_PORT)
if [ -z "$CHROMA_PID" ]; then
    echo "⚠️ ChromaDB was not running on port $CHROMA_PORT."
else
    kill $CHROMA_PID
    echo "✅ ChromaDB stopped."
fi

# --- 4. Stop MySQL via Homebrew ---
echo "🔍 Stopping MySQL via Homebrew..."
brew services stop mysql

# --- 5. Quit Ollama (Optional) ---
# Note: Ollama is often a GUI app. This command quits the app entirely.
# Remove these lines if you prefer to keep Ollama running in your menu bar.
echo "🤖 Closing Ollama app..."
osascript -e 'quit app "Ollama"' 2>/dev/null || echo "⚠️ Ollama was not running."

# --- 6. Cleanup Gradle Daemons ---
echo "🧹 Cleaning up Gradle daemons..."
./gradlew --stop

echo "✨ All services stopped successfully."
