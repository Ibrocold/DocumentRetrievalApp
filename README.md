# DocumentRetrievalApp

A Spring Boot retrieval-augmented generation (RAG) demo that answers employee questions using a small set of company documents. The application embeds documentation with Google Gemini, stores it in PostgreSQL with pgvector, retrieves the closest matches for a question, and sends the retrieved context to a Gemini chat model.

## Features

- Google Gemini embeddings for document and query vectors
- PostgreSQL/pgvector storage using a cosine-distance HNSW index
- Automatic pgvector schema initialization
- Spring AI `VectorStore` similarity search
- A Gemini-backed `ChatClient` grounded with retrieved documents
- A single REST endpoint for question answering
- Maven Wrapper scripts for Unix-like systems and Windows

## How It Works

1. `DocumentService` defines three short annual-leave documents.
2. When the REST endpoint is called, the service sends those documents to the configured Gemini embedding model and adds them to the pgvector store.
3. The employee's question is embedded and compared with the stored vectors.
4. The top three most relevant documents are collected as context.
5. `GoogleGenAIController` sends the context and question to the Gemini chat model.
6. The model's response is returned as plain text.

The configured system prompt tells the model to act as a professional company Q&A assistant and to say that it does not know when the answer is not in the documentation.

## Technology Stack

| Component | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 4.2.1 |
| AI integration | Spring AI 2.1.1 |
| Models | Google Gemini (`gemini-3.5-flash-lite`) and Gemini embeddings (`gemini-embedding-001`) |
| Vector database | PostgreSQL with pgvector |
| Build tool | Maven |
| Test framework | JUnit 5 with Spring Boot test support |

## API

### Ask a question

```http
GET /api/{message}
```

| Parameter | Location | Description |
|---|---|---|
| `message` | URL path | The employee question. Use URL encoding for spaces and other reserved characters. |

**Success response**

- Status: `200 OK`
- Content type: `text/plain`
- Body: The generated answer

**Example**

```bash
curl "http://localhost:8080/api/How%20many%20days%20of%20annual%20leave%20do%20employees%20receive%3F"
```

Example answer text:

```text
Employees receive 20 days of annual leave.
```

## Project Structure

```text
src/
├── main/
│   ├── java/com/Ibrocold/DocumentRetrievalApp/
│   │   ├── AIConfiguration.java
│   │   ├── DocumentRetrievalAppApplication.java
│   │   ├── GoogleGenAIController.java
│   │   └── services/
│   │       └── DocumentService.java
│   └── resources/
│       └── application.properties
└── test/
    └── java/com/Ibrocold/DocumentRetrievalApp/
        └── DocumentRetrievalAppApplicationTests.java
```

### Key classes

- `DocumentRetrievalAppApplication` — starts the Spring Boot application.
- `AIConfiguration` — creates the Spring AI `ChatClient` and defines the default system prompt.
- `DocumentService` — creates the demo documents, writes them to the vector store, and performs similarity search.
- `GoogleGenAIController` — exposes `/api/{message}` and combines retrieval results with the Gemini prompt.

## Prerequisites

Before running the application, install:

- Java 21 or newer
- Maven 3.9+ or use the included Maven Wrapper
- PostgreSQL 15+ with the pgvector extension
- A Google Gemini API key

No separate Maven installation is required if you use `./mvnw` on Unix-like systems or `mvnw.cmd` on Windows.

## PostgreSQL and pgvector Setup

The application uses environment variables for the database name, username, and password.

### 1. Create the database

```sql
CREATE DATABASE document_retrieval;
```

### 2. Enable pgvector

Connect to the `document_retrieval` database and run:

```sql
CREATE EXTENSION IF NOT EXISTS vector;
```

The pgvector package must be installed on your PostgreSQL server before this SQL can run.

### 3. Configure a database user

You can use an existing PostgreSQL role or create a dedicated role:

```sql
CREATE ROLE document_app WITH LOGIN PASSWORD 'change-this-password';
GRANT ALL PRIVILEGES ON DATABASE document_retrieval TO document_app;
```

Granting the required privileges for schema/table creation depends on your PostgreSQL version and ownership model. The application is configured to initialize its schema automatically.

## Environment Variables

Set these variables before starting the application:

| Variable | Required | Purpose |
|---|---:|---|
| `Gemini_API_KEY` | Yes | API key used by Gemini chat and embedding clients |
| `DATABASE_NAME` | Yes | PostgreSQL database name |
| `USERNAME` | Yes | PostgreSQL username |
| `PASSWORD` | Yes | PostgreSQL password |

On Unix-like systems:

```bash
export Gemini_API_KEY="your-gemini-api-key"
export DATABASE_NAME="document_retrieval"
export USERNAME="document_app"
export PASSWORD="change-this-password"
```

On Windows PowerShell:

```powershell
$env:Gemini_API_KEY="your-gemini-api-key"
$env:DATABASE_NAME="document_retrieval"
$env:USERNAME="document_app"
$env:PASSWORD="change-this-password"
```

Do not commit real API keys or database credentials to source control.

## Running the Application

Ensure PostgreSQL is running locally on port `5432`, then start the application.

### Unix-like systems

```bash
chmod +x mvnw
./mvnw spring-boot:run
```

### Windows

```powershell
.\mvnw.cmd spring-boot:run
```

By default, Spring Boot listens on `http://localhost:8080`.

You can also build and run a JAR:

```bash
./mvnw clean package
java -jar target/DocumentRetrievalApp-0.0.1-SNAPSHOT.jar
```

## Configuration

The application's `application.properties` configures the following:

```properties
spring.ai.google.genai.embedding.api-key=${Gemini_API_KEY}
spring.ai.google.genai.embedding.text.model=gemini-embedding-001
spring.ai.google.genai.embedding.text.dimensions=1536
spring.ai.google.genai.embedding.text.task-type=RETRIEVAL_DOCUMENT

spring.ai.google.genai.api-key=${Gemini_API_KEY}
spring.ai.google.genai.chat.model=gemini-3.5-flash-lite

spring.datasource.url=jdbc:postgresql://localhost:5432/${DATABASE_NAME}
spring.datasource.username=${USERNAME}
spring.datasource.password=${PASSWORD}

spring.ai.vectorstore.pgvector.initialize-schema=true
spring.ai.vectorstore.pgvector.index-type=HNSW
spring.ai.vectorstore.pgvector.distance-type=COSINE_DISTANCE
spring.ai.vectorstore.pgvector.dimensions=1536
```

The chat and embedding credentials use the same `Gemini_API_KEY`. The configured dimensions must match the selected embedding model and pgvector table schema.

## Tests

Run the test suite with:

```bash
./mvnw test
```

The current test suite contains a Spring context-load test. It requires the application's PostgreSQL and Gemini configuration to be available during the test run.

## Troubleshooting

### Missing environment variable

If a startup property cannot be resolved, confirm that all required variables are exported in the same shell or process that starts Spring Boot.

### PostgreSQL connection refused

Verify PostgreSQL is running and that:

- The server listens on `localhost:5432`
- `DATABASE_NAME` names an existing database
- `USERNAME` and `PASSWORD` are valid
- The database role is allowed to connect

### pgvector extension errors

Confirm pgvector is installed for the PostgreSQL server and enabled in the target database:

```sql
CREATE EXTENSION IF NOT EXISTS vector;
```

You can verify it with:

```sql
SELECT * FROM pg_available_extensions WHERE name = 'vector';
```

### Gemini authentication or model errors

Verify `Gemini_API_KEY`, confirm that the API key is valid, and check that the configured Gemini account has access to `gemini-embedding-001` and `gemini-3.5-flash-lite`.
