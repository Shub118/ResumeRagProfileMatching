
# Resume RAG Profile Matching Application

An intelligent, AI-powered Resume Profiling and Matching application built using **Spring Boot**, **Spring AI**, and **Ollama**. The system parses PDF resumes, stores their text profiles in a relational MySQL database, chunks and embeds the text using vector models, and uses Retrieval-Augmented Generation (RAG) to allow semantic queries over your local talent pool.

---

## 🏗️ Architecture Blueprint

The application implements a classic modern RAG architecture entirely on your local machine:
1. **Ingestion**: Scans a directory for PDFs, extracts structured layout text using Apache PDFBox, and maps it to a database entity.
2. **Vectorization**: Uses Spring AI's `TokenTextSplitter` to safely fragment text, passes fragments to Ollama for embedding generation, and updates **ChromaDB**.
3. **Retrieval**: Leverages Spring AI's `QuestionAnswerAdvisor` to intercept user search prompts, inject context from ChromaDB, and generate contextual analytical answers via local LLMs.

---

## 🛠️ Prerequisites & Tech Stack

Before running the application, make sure your macOS environment is equipped with:
* **Java**: Version 17 or higher
* **Database**: MySQL Server (v8.0 or v9.x)
* **Vector DB**: ChromaDB (via Python 3.9+)
* **LLM Engine**: Ollama (Running locally)

---

## 🚀 Step-by-Step Setup

### 1. Initialize Local AI and Vector Models
Ensure your local Ollama engine is running, and pull the required open-source AI models:

# Pull the LLM for reasoning
ollama pull gemma

# Pull the high-performance embedding model
ollama pull nomic-embed-text

# Install ChromaDB
python3 -m pip install chromadb

# Permanently add the script binaries folder to your terminal shell path
export PATH="$PATH:$HOME/Library/Python/3.9/bin"

SQL
Initialize MySQL Schema
Log into your MySQL instance using your root user account and prepare the target execution schema:

CREATE DATABASE IF NOT EXISTS resumerag;
⚙️ Application Properties Configuration
Ensure your src/main/resources/application.properties matches your local setup requirements:

Properties
# Server Configuration
server.port=8080

# Database Configuration (MySQL 9.x / Hibernate 7)
spring.datasource.url=jdbc:mysql://localhost:3306/resumerag
spring.datasource.username=root
spring.datasource.password=
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.open-in-view=false

# Ollama AI Configuration
spring.ai.ollama.base-url=http://localhost:11434
spring.ai.ollama.chat.model=gemma
spring.ai.ollama.embedding.model=nomic-embed-text

# Chroma Vector Store Configuration
spring.ai.vectorstore.chroma.client.host=http://localhost
spring.ai.vectorstore.chroma.client.port=8000

# File Storage Properties
app.resume.directory=./resumes
🏃 Execution Guide
Your project is built using a coordinated automated shell script (run.sh).

Make the Script Executable
If you are running the project for the first time, make sure to grant script execution permissions:

chmod +x run.sh
Launch the Stack
Execute the runner script. This will automatically check port bindings, start ChromaDB, compile your Java classes, and boot up the Spring container:

./run.sh

🔌 API Endpoints Reference
1. Ingest Resumes
Drop your .pdf resumes directly into the root ./resumes/ directory of this project, then trigger the structural mapping and vector ingestion pipeline:

Endpoint: /resume/ingestion/all

Method: POST

cURL Example:

curl -X POST http://localhost:8080/resume/ingestion/all

2. Semantic Profile Search (RAG Query)
Query your candidate profile index naturally without relying on hardcoded keyword matching algorithms.

Endpoint: /resume/search

Method: GET

Parameters: query (String)

cURL Example:

curl -G "http://localhost:8080/resume/search" --data-urlencode "query=Find candidates with 3 years of experience in Java and Spring Boot"

🛑 Teardown

To shut down the web container gracefully, press Ctrl + C in the running application terminal tab.

Because ChromaDB runs as a detached background service via run.sh, clear its port binding manually whenever you want to close down your database environment completely:

Bash
lsof -ti:8000 | xargs kill -9
