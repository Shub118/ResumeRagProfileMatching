# Resume RAG Profile Matching Application

An AI-powered **Resume Profiling & Semantic Candidate Matching System** built using Spring Boot, Spring AI, Ollama, and ChromaDB.

This application enables intelligent resume ingestion, semantic search, and Retrieval-Augmented Generation (RAG) over locally stored candidate profiles. Instead of relying on traditional keyword matching, the system understands contextual meaning using embeddings and local LLMs.

---

# ✨ Features

- 📄 Automatic PDF resume ingestion
- 🧠 Semantic candidate search using vector embeddings
- 🔍 Retrieval-Augmented Generation (RAG) powered querying
- 🗂️ Local vector storage with ChromaDB
- ⚡ Fully local AI stack using Ollama
- 🧩 Modular Spring Boot architecture
- 🐳 Easy local development setup
- 🔐 No external API dependency required

---

# 🏗️ System Architecture

The application follows a modern end-to-end RAG pipeline:

```text
                +-------------------+
                |   PDF Resumes     |
                +---------+---------+
                          |
                          v
                +-------------------+
                | PDF Text Extraction|
                |   (Apache PDFBox) |
                +---------+---------+
                          |
                          v
                +-------------------+
                |  MySQL Database   |
                | Resume Metadata   |
                +---------+---------+
                          |
                          v
                +-------------------+
                | Text Chunking     |
                | TokenTextSplitter |
                +---------+---------+
                          |
                          v
                +-------------------+
                | Embedding Model   |
                | nomic-embed-text  |
                +---------+---------+
                          |
                          v
                +-------------------+
                |     ChromaDB      |
                |  Vector Storage   |
                +---------+---------+
                          |
                          v
                +-------------------+
                |   RAG Retrieval   |
                | QuestionAnswerAdv |
                +---------+---------+
                          |
                          v
                +-------------------+
                |   Local LLM       |
                |      Gemma        |
                +-------------------+
```

---

# ⚙️ Tech Stack

| Category | Technology |
|---|---|
| Backend | Java 17, Spring Boot |
| AI Framework | Spring AI |
| LLM Runtime | Ollama |
| Embedding Model | nomic-embed-text |
| Chat Model | gemma |
| Vector Database | ChromaDB |
| Relational Database | MySQL |
| PDF Parsing | Apache PDFBox |
| Build Tool | Gradle |
| Language | Java |

---

# 📋 Prerequisites

Before running the application, ensure the following are installed:

- Java 17+
- Gradle 8.x (or use the included Gradle wrapper)
- MySQL 8+
- Python 3.9+
- Ollama
- ChromaDB

---

# 🚀 Local Setup Guide

## 1. Clone the Repository

```bash
git clone <your-repository-url>
cd <repository-name>
```

---

## 2. Pull Required AI Models

Start Ollama and download the required models:

```bash
# Chat / reasoning model
ollama pull gemma

# Embedding model
ollama pull nomic-embed-text
```

Verify Ollama is running locally:

```bash
ollama serve
```

---

## 3. Install ChromaDB

```bash
python3 -m pip install chromadb
```

(Optional) Add Python binaries to PATH:

```bash
export PATH="$PATH:$HOME/Library/Python/3.9/bin"
```

Start ChromaDB:

```bash
chroma run --host localhost --port 8000
```

---

## 4. Configure MySQL

Create the database schema:

```sql
CREATE DATABASE IF NOT EXISTS resumerag;
```

---

# 🔧 Application Configuration

Update your `src/main/resources/application.properties`:

```properties
# -----------------------------------
# Server Configuration
# -----------------------------------
server.port=8080

# -----------------------------------
# MySQL Configuration
# -----------------------------------
spring.datasource.url=jdbc:mysql://localhost:3306/resumerag
spring.datasource.username=root
spring.datasource.password=

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.open-in-view=false

# -----------------------------------
# Ollama Configuration
# -----------------------------------
spring.ai.ollama.base-url=http://localhost:11434
spring.ai.ollama.chat.model=gemma
spring.ai.ollama.embedding.model=nomic-embed-text

# -----------------------------------
# ChromaDB Configuration
# -----------------------------------
spring.ai.vectorstore.chroma.client.host=http://localhost
spring.ai.vectorstore.chroma.client.port=8000

# -----------------------------------
# Resume Storage Directory
# -----------------------------------
app.resume.directory=./resumes
```

---

# ▶️ Running the Application

## Make the Startup Script Executable

```bash
chmod +x run.sh
```

## Start the Entire Stack

```bash
./run.sh
```

The script automatically:

- Starts ChromaDB
- Validates required ports
- Builds the Spring Boot application
- Launches the backend service

---

# 📂 Resume Ingestion Workflow

1. Place PDF resumes inside:

```text
./resumes/
```

2. Trigger ingestion:

```bash
curl -X POST http://localhost:8080/resume/ingestion/all
```

The system will:

- Extract PDF text
- Store structured profile data in MySQL
- Chunk resume content
- Generate embeddings
- Store vectors in ChromaDB

---

# 🔎 Semantic Candidate Search

Search candidates using natural language queries:

```bash
curl "http://localhost:8080/resume/retrieve/Find%20backend%20engineers%20with%203%20years%20of%20Java%20and%20Spring%20Boot%20experience"
```

---

# 📡 API Reference

## 1. Ingest All Resumes

| Property | Value |
|---|---|
| Endpoint | `/resume/ingestion/all` |
| Method | `POST` |

### Example

```bash
curl -X POST http://localhost:8080/resume/ingestion/all
```

---

## 2. Semantic Resume Search

| Property | Value |
|---|---|
| Endpoint | `/resume/retrieve/{query}` |
| Method | `GET` |
| Path Param | `query` |

### Example

```bash
curl "http://localhost:8080/resume/retrieve/Find%20candidates%20experienced%20in%20microservices%20and%20Spring%20Boot"
```

---

# 🧠 How RAG Works in This Project

The application uses a Retrieval-Augmented Generation workflow:

1. Resume text is converted into embeddings
2. Embeddings are stored in ChromaDB
3. User queries are also embedded
4. Similar resume chunks are retrieved semantically
5. Retrieved context is injected into the LLM prompt
6. The LLM generates contextual candidate insights

This enables:

- Better semantic understanding
- Context-aware profile matching
- Reduced hallucinations
- Natural language candidate discovery

---

# 📁 Project Structure

```text
src/
├── controller/
├── service/
├── repository/
├── entity/
├── config/
├── advisor/
└── resources/

resumes/
run.sh
build.gradle.kts
README.md
```

---

# 🛑 Shutdown & Cleanup

Stop the Spring Boot application:

```bash
CTRL + C
```

Terminate ChromaDB manually if needed:

```bash
lsof -ti:8000 | xargs kill -9
```

---

# 🔮 Future Enhancements

- Multi-format resume support (DOCX, TXT)
- Hybrid search (keyword + vector)
- Candidate ranking score
- Resume summarization
- REST authentication & authorization
- Docker & Kubernetes deployment
- Frontend dashboard
- Multi-tenant recruiter support

---

# 🤝 Contributing

Contributions, improvements, and feature suggestions are welcome.

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Open a pull request

---

# 📜 License

This project is licensed under the MIT License.

---

# 👨‍💻 Author

Built for experimenting with:
- Local LLM applications
- AI-powered recruitment systems
- Spring AI integrations
- Retrieval-Augmented Generation (RAG)
- Vector databases and semantic search
