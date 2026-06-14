# Protiker Backend - Technical Documentation

This document provides a comprehensive analysis of the Protiker backend architecture, technology stack, directory layout, database entities, and exposed API endpoints.

---

## 🛠️ Technology Stack

The Protiker backend is a secure, lightweight, and AI-powered enterprise-grade application built with the following core technologies:

| Category | Technology | Purpose |
| :--- | :--- | :--- |
| **Language & SDK** | Java 21 | Modern, high-performance object-oriented backend programming. |
| **Framework** | Spring Boot 4.0.6 | Core REST API controller, dependency injection, and JPA management. |
| **ORM / Persistence**| Spring Data JPA / Hibernate 6 | Mappings of Java objects to relational tables with automatic update schemas. |
| **Database** | MySQL (Aiven Cloud MySQL) | Cloud-managed relational database with secure SSL transport. |
| **Vector DB (RAG)** | Pinecone Vector Database | Storing and querying vector embeddings for semantic document search. |
| **AI Integration** | Gemini API (Google AI) | Embedding generation (`gemini-embedding-001`) and chatbot logic. |
| **PDF Processing** | Apache PDFBox 3.0.2 | Parsing uploaded PDF files for ingestion and embedding generation. |
| **Serialization** | Google Gson 2.11.0 | Fast, lightweight JSON mapping for external RAG/API requests. |
| **Authentication** | Custom SessionToken + Cryptography | Lightweight session validation using `spring-security-crypto` BCrypt. |

---

## 📂 Folder Structure & Logic Breakdown

The project follows a standard layered architecture under `src/main/java/com/pothikar/protikerbackend/`:

```
c:\app\protiker-backend\src\main\java\com\pothikar\protikerbackend\
├── ProtikerBackendApplication.java    # Main Spring Boot Entry Point
├── config/                             # Seeders and CORS configurations
├── controller/                         # REST controllers (expose API endpoints)
├── dto/                                # Data Transfer Objects for JSON payloads
├── entity/                             # JPA Hibernate entities (database models)
├── enums/                              # Standard Enum classes (Roles, Statuses)
├── repository/                         # Spring Data JPA repositories (DB queries)
├── service/                            # Core Business logic, LLM integrations & RAG
└── util/                               # Authentication utility classes
```

### 1. `config` (Configurations & Seeding)
* **`WebConfig.java`**: Implements CORS configurations allowing requests from the Vite frontend development server (`http://localhost:5173`).
* **`DocumentDataSeeder.java`**: Automatically populates mock legal document templates, categories, and form fields in the database at startup.
* **`LibraryDataSeeder.java`**: Seeds initial articles and category data inside the Rights Library on application boot.

### 2. `controller` (HTTP Request Processing)
Processes HTTP requests, extracts request headers/parameters, and returns JSON payloads:
* **`AuthController.java`**: Manages registration, login, and token-based self checks (`/me`).
* **`ChatController.java`**: Handles conversation flows with the LLM chatbot, saves message history, retrieves past sessions, fetches statistics, and processes PDF documents.
* **`DocumentController.java`**: Manages document automator resources (user-generated legal documents, templates, categories, and PDF rendering).
* **`LibraryController.java`**: Exposes search endpoints, articles queue, and handles moderation (approving/rejecting submissions).

### 3. `service` (Business & AI Logic)
* **`AuthService.java`**: Encrypts user passwords using BCrypt, registers new profiles, validates credentials, and manages user session token creation.
* **`ChatbotService.java`**: Handles vector semantic search context injection, builds LLM prompts, queries Gemini, saves message records, and parses PDF uploads.
* **`DocumentPdfService.java`**: Renders legal document strings dynamically into PDF binary streams.
* **`DocumentService.java`**: Performs CRUD operations on user documents, maps template fields, and counts dashboard stats.
* **`LibraryService.java`**: Handles articles publishing, voting metrics, category listings, and moderates researchers' review workflows.
* **`LibraryRAGService.java`**: Links Gemini embeddings and Pinecone query logic to retrieve relative context chunks and source citations.
* **`GeminiEmbeddingService.java`**: Communicates with the Google Gemini API to translate document text chunks into 768-dimension vectors.
* **`PineconeService.java`**: Upserts document index vectors and executes cosine similarity searches.

### 4. `entity` (Database Models)
* **`User`**: System users (role enums: `CITIZEN`, `NGO_WORKER`, `LAW_STUDENT`, `RESEARCHER`).
* **`ChatSessions`**: Chats history metadata (associated user, category, threat severity).
* **`ChatMessage`**: Chat thread logs (sender indicator: `USER` or `PROTI`, timestamp, content).
* **`DocumentTemplate`**: Reusable legal template outlines (e.g. rent eviction notice, unpaid salary complaint).
* **`TemplateField`**: Dynamic inputs linked to a template (variable name, type, requirement).
* **`GeneratedDocuments`**: Instances filled and created by users, storing filled form values in JSON structure.
* **`LibraryArticle`**: Knowledge articles (associated author, status, view counts, ratings).
* **`RagSource`**: Maps specific citation sources retrieved from semantic indexes back to LLM responses.

---

## 🗄️ Database Relationships (JPA Entities)

```mermaid
classDiagram
    class User {
        +Long id
        +String name
        +String email
        +String passwordHash
        +Role role
        +String sessionToken
    }
    class ChatSessions {
        +Long id
        +User user
        +String titel
        +SessionStatus sessionStatus
        +String severity
    }
    class ChatMessage {
        +Long id
        +ChatSessions session
        +Sender sender
        +String content
        +String structuredJson
    }
    class GeneratedDocuments {
        +Long id
        +User user
        +DocumentTemplate template
        +DocStatus docStatus
        +String formData (JSON)
        +String generatedContent
    }
    class DocumentTemplate {
        +Short id
        +String slug
        +String nameBn
        +String nameEn
        +String legalBasis
        +String addressedTo
    }
    class TemplateField {
        +Long id
        +DocumentTemplate template
        +String fieldKey
        +String labelBn
        +FieldType fieldType
        +Boolean isRequired
    }
    class LibraryArticle {
        +Long id
        +User author
        +String slug
        +String titleBn
        +String content
        +Boolean isApproved
    }

    User "1" --> "0..*" ChatSessions : owns
    User "1" --> "0..*" GeneratedDocuments : creates
    ChatSessions "1" --> "0..*" ChatMessage : contains
    GeneratedDocuments "0..*" --> "1" DocumentTemplate : instances
    DocumentTemplate "1" --> "0..*" TemplateField : configures
    User "1" --> "0..*" LibraryArticle : writes
```

---

## 📡 REST API Reference

Exposed endpoints at URL `http://localhost:8080/api`:

### 🔐 1. Authentication (`/api/auth`)

#### `POST /api/auth/register`
* **Purpose**: Registers a new account.
* **Request Payload (`RegisterRequest`)**:
  ```json
  {
    "name": "Jane Doe",
    "email": "jane@example.com",
    "password": "securepassword123",
    "phone": "01712345678",
    "division": "ঢাকা",
    "role": "researcher"
  }
  ```
* **Response**: User profiles data and the generated `sessionToken`.

#### `POST /api/auth/login`
* **Purpose**: Authenticates a user and starts a new session.
* **Request Payload (`LoginRequest`)**:
  ```json
  {
    "email": "jane@example.com",
    "password": "securepassword123"
  }
  ```
* **Response**: Returns session details on success.

#### `GET /api/auth/me`
* **Purpose**: Fetches the currently authenticated profile.
* **Authorization**: Requires `Authorization: Bearer <sessionToken>` header.

---

### 💬 2. Chatbot & RAG Engine (`/api/chat`)

#### `POST /api/chat/ask`
* **Purpose**: Queries the AI chatbot. The chatbot uses Gemini embeddings and Pinecone search to match relevant legal library entries to build an expert context.
* **Parameters**: `question` (String), `sessionId` (Long), `userId` (Long).
* **Response**: Plain text AI assistant answer.

#### `POST /api/chat/upload-pdf` (Internal Utility)
* **Purpose**: Ingests reference legal PDFs, divides text into chunks, generates vector embeddings, and stores them in Pinecone. Used for training the RAG dataset.
* **Request**: Multipart file (`file`).

#### `GET /api/chat/sessions`
* **Purpose**: Fetches logged-in user's past chat history sessions with metadata.
* **Authorization**: Requires `Authorization: Bearer <sessionToken>`.

#### `GET /api/chat/session/{sessionId}/messages`
* **Purpose**: Fetches all chat messages within a specific session.
* **Authorization**: Requires `Authorization: Bearer <sessionToken>`.

#### `GET /api/chat/stats`
* **Purpose**: Returns count of user's active days, case logs, documents count, and chats.
* **Authorization**: Requires `Authorization: Bearer <sessionToken>`.

---

### 📄 3. Legal Documents Automator (`/api/documents`)

#### `GET /api/documents/categories`
* **Purpose**: Lists all valid categories for legal document templates.

#### `GET /api/documents/templates`
* **Purpose**: Lists all available templates. Can filter by `@RequestParam String category`.

#### `GET /api/documents/templates/{slug}`
* **Purpose**: Retrieves a specific template schema (including all dynamic inputs needed for rendering the form).

#### `GET /api/documents`
* **Purpose**: Lists all documents generated/drafted by the logged-in user. Can filter by status.
* **Authorization**: Requires `Authorization: Bearer <sessionToken>`.

#### `POST /api/documents`
* **Purpose**: Creates a new document draft or generated document.
* **Request Payload**:
  ```json
  {
    "templateSlug": "unpaid-salary-notice",
    "fieldValues": {
      "applicant_name": "Rahim",
      "applicant_address": "Dhaka",
      "notice_date": "2026-06-14"
    },
    "saveAsDraft": false,
    "generationMethod": "STANDALONE",
    "language": "BN"
  }
  ```

#### `GET /api/documents/{id}/download`
* **Purpose**: Generates and downloads a custom PDF of the document.
* **Response**: PDF Binary Stream.

---

### 📚 4. Rights Library (`/api/library`)

#### `GET /api/library/home`
* **Purpose**: Combines categories, most read articles, and recent publications in a single payload.

#### `GET /api/library/search?query={q}`
* **Purpose**: Performs a free-text search across all approved library articles and category titles.

#### `POST /api/library/articles/submit`
* **Purpose**: Submits a new article draft (Researcher/Law Student only).
* **Authorization**: Requires `Authorization: Bearer <sessionToken>`.

#### `GET /api/library/articles/pending`
* **Purpose**: Returns the queue of articles awaiting approval (Researcher role only).
* **Authorization**: Requires `Authorization: Bearer <sessionToken>`.

#### `POST /api/library/articles/{id}/review`
* **Purpose**: Approves or rejects a submitted article.
* **Request Payload**:
  ```json
  {
    "approve": true,
    "reason": "সব কিছু সঠিক আছে।"
  }
  ```
* **Authorization**: Requires `Authorization: Bearer <sessionToken>` (Researcher role only).
