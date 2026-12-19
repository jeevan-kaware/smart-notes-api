# 🚀 Smart Notes API

<div align="center">

# 📝 Smart Notes API

### AI-Powered Smart Notes Management REST API

<p align="center">
  <img src="https://img.shields.io/badge/Java-21-red?style=for-the-badge&logo=openjdk&logoColor=white" />
  <img src="https://img.shields.io/badge/Spring_Boot-3.5.14-brightgreen?style=for-the-badge&logo=springboot" />
  <img src="https://img.shields.io/badge/Spring_AI-Integrated-blue?style=for-the-badge" />
  <img src="https://img.shields.io/badge/Spring_Security-Enabled-green?style=for-the-badge&logo=springsecurity" />
  <img src="https://img.shields.io/badge/JWT-Authentication-orange?style=for-the-badge" />
  <img src="https://img.shields.io/badge/OAuth2-Google%20%7C%20GitHub-4285F4?style=for-the-badge" />
  <img src="https://img.shields.io/badge/PostgreSQL-Database-4169E1?style=for-the-badge&logo=postgresql" />
  <img src="https://img.shields.io/badge/Docker-Containerized-2496ED?style=for-the-badge&logo=docker" />
  <img src="https://img.shields.io/badge/Maven-Build-C71A36?style=for-the-badge&logo=apachemaven" />
  <img src="https://img.shields.io/badge/Swagger-OpenAPI-85EA2D?style=for-the-badge&logo=swagger" />
</p>

<p align="center">
  <img src="https://readme-typing-svg.demolab.com?font=Fira+Code&weight=600&size=20&pause=1000&color=36BCF7&center=true&vCenter=true&width=650&lines=Smart+Notes+Management;AI-Powered+Knowledge+Assistant;Secure+Authentication+with+JWT+%26+OAuth2;Intelligent+Search+%26+Revision+System" alt="Typing SVG" />
</p>

**A backend platform for creating, organizing, searching, summarizing and revising notes with AI-powered capabilities.**

[Live API](https://smart-notes-api-production.up.railway.app) •
[Swagger Documentation](https://smart-notes-api-production.up.railway.app/swagger-ui/index.html#/) •
[GitHub Repository](https://github.com/jeevan-kaware/smart-notes-api)

</div>

---

## 📖 Overview

**Smart Notes API** is an AI-powered REST API developed using Java 21 and Spring Boot. It helps users securely manage their personal notes and transform their documents into searchable, organized knowledge.

The application combines traditional note management with AI-powered capabilities, including:

- AI-generated note titles and summaries.
- PDF upload and text extraction.
- Semantic search using AI embeddings.
- AI-generated flashcards.
- Revision scheduling and review tracking.
- Note version history.
- Knowledge claim extraction and conflict detection.
- Action-item extraction and management.

Authentication is supported through traditional email/password login using JWT and OAuth2 login with Google and GitHub.

The backend uses PostgreSQL for persistent data storage and provides API documentation through Swagger/OpenAPI.

---

## 🌐 Live Application

| Resource | Link |
|---|---|
| Live API Base URL | https://smart-notes-api-production.up.railway.app |
| Swagger UI | https://smart-notes-api-production.up.railway.app/swagger-ui/index.html#/ |
| GitHub Repository | https://github.com/jeevan-kaware/smart-notes-api |

> The deployment URLs above are retained from the existing project. Availability of the live service should be checked before use.

---

## ✨ Key Features

### 🔐 1. Authentication & Authorization

- User registration.
- Email and password login.
- JWT access token authentication.
- Refresh token generation.
- Refresh token validation and rotation.
- Secure logout.
- BCrypt password hashing.
- Google OAuth2 login.
- GitHub OAuth2 login.
- OAuth authorization-code exchange.
- Protected REST endpoints.

### 📝 2. Notes Management

- Create notes.
- Update notes.
- Delete notes.
- Retrieve notes by ID.
- Retrieve all notes.
- Retrieve authenticated user's notes.
- Search notes by title.
- Sort notes.
- Filter notes.
- Pagination.
- Latest notes retrieval.
- PDF upload.
- Download notes as PDF.

### 🤖 3. AI-Powered Features

- AI note title generation.
- AI note summarization.
- Custom-prompt-based summaries.
- PDF title generation.
- PDF summarization.
- AI-powered content processing.
- Embedding generation and testing.

### 🔎 4. Semantic Search

- Semantic search API.
- Search using vector embeddings.
- Note indexing and reindexing.
- Meaning-based content retrieval.

### 🧠 5. AI Flashcards

- Generate flashcards from notes.
- Retrieve note flashcards.
- Archive flashcards.
- Restore archived flashcards.
- Delete flashcards.
- Review flashcards.

### 📅 6. Revision & Learning System

- Schedule flashcard revisions.
- Retrieve revision schedules.
- Retrieve due flashcards.
- Mark flashcards as completed.
- Track flashcard review history.
- Track learning progress.
- Identify weak topics.

### 🕒 7. Note Version History

- Create version checkpoints.
- Retrieve note versions.
- Retrieve a particular version.

### 🧩 8. Knowledge Management

**Knowledge Claims**

- Extract knowledge claims from notes.
- Retrieve extracted claims.

**Knowledge Conflicts**

- Detect conflicts between knowledge in notes.
- Retrieve detected conflicts.
- Review conflicts.

### ✅ 9. Action Management

- Extract action items from notes.
- Retrieve note-specific actions.
- Retrieve available actions.
- Review extracted actions.
- Mark actions as completed.

### 📄 10. PDF Processing

- Upload PDF documents.
- Extract PDF text.
- Generate AI summaries.
- Generate AI-powered titles.
- Save processed content as notes.
- Download notes as PDF.

---

## 🛠 Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Backend programming |
| Spring Boot 3.5.14 | Application framework |
| Spring Web | REST API development |
| Spring Security | Application security |
| Spring AI | AI integration |
| Spring Data JPA | Database operations |
| Hibernate | ORM |
| PostgreSQL | Relational database |
| JWT | Token-based authentication |
| OAuth2 Client | Google and GitHub login |
| BCrypt | Password hashing |
| Maven | Dependency and build management |
| Swagger / OpenAPI | API documentation |
| Bean Validation | Request validation |
| iText PDF | PDF generation |
| Docker | Containerization |
| JUnit / Mockito | Unit testing |

---

## 🏗️ System Architecture

Smart Notes API follows a layered, feature-oriented backend architecture.

```mermaid
flowchart TD
    A["Frontend / API Client"] --> B["Spring Boot REST API"]
    B --> C["Controller Layer"]
    C --> D["Service Layer"]
    D --> E["Repository Layer"]
    E --> F[("PostgreSQL Database")]

    D --> G["Spring AI Integration"]
    G --> H["AI Model Provider"]

    C --> I["Spring Security"]
    I --> J["JWT Authentication"]
    I --> K["Google / GitHub OAuth2"]

    D --> L["PDF Processing"]
    D --> M["Semantic Search & Embeddings"]
```

### Request Processing Flow

```mermaid
sequenceDiagram
    participant Client
    participant Security as Security Filter
    participant Controller
    participant Service
    participant Repository
    participant DB as PostgreSQL

    Client->>Security: HTTP Request + JWT
    Security->>Security: Validate Authentication
    Security->>Controller: Authorized Request
    Controller->>Service: Business Operation
    Service->>Repository: Data Operation
    Repository->>DB: Database Query
    DB-->>Repository: Database Result
    Repository-->>Service: Entity / Result
    Service-->>Controller: Response DTO
    Controller-->>Client: HTTP Response
```

---

## 🔐 Authentication Architecture

The application supports two authentication approaches.

### Email & Password Authentication

```mermaid
flowchart TD
    A["User Login"] --> B["Validate Credentials"]
    B --> C["BCrypt Password Verification"]
    C --> D["Generate JWT Access Token"]
    D --> E["Generate Refresh Token"]
    E --> F["Persist Refresh Token"]
    F --> G["Return Authentication Response"]
    G --> H["Access Protected APIs"]
```

### Google & GitHub OAuth2

```mermaid
flowchart TD
    A["User Selects Google / GitHub"] --> B["Spring Security OAuth2"]
    B --> C["Provider Authentication"]
    C --> D["OAuth2 User Processing"]
    D --> E["Create / Retrieve User"]
    E --> F["Generate Temporary OAuth Code"]
    F --> G["Frontend OAuth Callback"]
    G --> H["POST /auth/oauth/exchange"]
    H --> I["Validate and Consume Code"]
    I --> J["Issue JWT Access & Refresh Tokens"]
```

### Authorization Header

Protected APIs require:

```http
Authorization: Bearer YOUR_ACCESS_TOKEN
```

### OAuth2 Callback Configuration

| Provider | Backend Callback |
|---|---|
| Google | `http://localhost:8080/login/oauth2/code/google` |
| GitHub | `http://localhost:8080/login/oauth2/code/github` |

Frontend callback:

```text
http://localhost:5173/oauth/callback
```

OAuth2 authorization URLs:

```text
http://localhost:8080/oauth2/authorization/google

http://localhost:8080/oauth2/authorization/github
```

OAuth exchange endpoint:

```http
POST /auth/oauth/exchange
```

OAuth temporary codes are stored using PostgreSQL, hashed before persistence, time-limited and designed for one-time consumption.

---

## 📡 REST API Documentation

The following API inventory documents the implemented endpoint routes and their purposes. Refer to Swagger for exact request bodies, response schemas, parameters and status codes.

### 🔐 Authentication APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/auth/register` | Register a user |
| POST | `/auth/login` | User login |
| POST | `/auth/refresh` | Refresh access token |
| POST | `/auth/logout` | Logout |
| POST | `/auth/oauth/exchange` | Exchange OAuth code for tokens |

### 📝 Notes APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/notes` | Create note |
| GET | `/notes` | Get all notes |
| GET | `/notes/{id}` | Get note by ID |
| PUT | `/notes/{id}` | Update note |
| DELETE | `/notes/{id}` | Delete note |
| POST | `/notes/upload` | Upload PDF |
| GET | `/notes/download/{id}` | Download note PDF |
| GET | `/notes/search/{title}` | Search by title |
| GET | `/notes/pagination` | Paginated notes |
| GET | `/notes/pagination/sort` | Paginated and sorted notes |
| GET | `/notes/sort` | Sort notes |
| GET | `/notes/my-notes` | Get user's notes |
| GET | `/notes/latest` | Get latest notes |
| GET | `/notes/filter` | Filter notes |

### 🤖 AI APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/ai/title` | Generate AI title |
| POST | `/ai/summarize` | Generate AI summary |
| POST | `/ai/file-title` | Generate title from PDF |
| POST | `/ai/file-summary` | Generate summary from PDF |

### 🔎 Semantic Search & Indexing

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/search/semantic` | Perform semantic search |
| POST | `/api/search/reindex` | Reindex notes |
| GET | `/api/ai/embeddings/test` | Test embedding integration |

### 🧠 Flashcard APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/notes/{noteId}/flashcards/generate` | Generate flashcards |
| GET | `/api/notes/{noteId}/flashcards` | Get note flashcards |
| PATCH | `/api/notes/{noteId}/flashcards/{flashcardId}/archive` | Archive flashcard |
| PATCH | `/api/notes/{noteId}/flashcards/{flashcardId}/restore` | Restore flashcard |
| DELETE | `/api/notes/{noteId}/flashcards/{flashcardId}` | Delete flashcard |

### 📅 Revision APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/revisions/flashcards/{flashcardId}/schedule` | Schedule revision |
| PATCH | `/api/revisions/flashcards/{flashcardId}/complete` | Complete revision |
| GET | `/api/revisions/schedules` | Get revision schedules |
| GET | `/api/revisions/flashcards/{flashcardId}` | Get flashcard schedule |
| GET | `/api/revisions/due` | Get due revisions |

### 📈 Flashcard Review & Progress APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/flashcards/{flashcardId}/review` | Submit flashcard review |
| GET | `/api/flashcards/{flashcardId}/reviews` | Get review history |
| GET | `/api/flashcards/weak-topics` | Get weak topics |
| GET | `/api/flashcards/progress` | Get learning progress |

### 🕒 Note Version APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/notes/{noteId}/versions/checkpoint` | Create version checkpoint |
| GET | `/api/notes/{noteId}/versions` | Get note versions |
| GET | `/api/notes/{noteId}/versions/{versionId}` | Get a specific version |

### 🧩 Knowledge Claim APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/notes/{noteId}/claims/extract` | Extract knowledge claims |
| GET | `/api/notes/{noteId}/claims` | Retrieve knowledge claims |

### ⚠️ Knowledge Conflict APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/notes/{noteId}/conflicts/detect` | Detect knowledge conflicts |
| PATCH | `/api/notes/{noteId}/conflicts/{conflictId}/review` | Review a conflict |
| GET | `/api/notes/{noteId}/conflicts` | Get note conflicts |

### ✅ Action Management APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/notes/{noteId}/actions/extract` | Extract action items |
| PATCH | `/api/actions/{actionId}/review` | Review an action |
| PATCH | `/api/actions/{actionId}/complete` | Complete an action |
| GET | `/api/notes/{noteId}/actions` | Get note actions |
| GET | `/api/actions` | Get available actions |

---

## 🗄️ Database

The application uses PostgreSQL for persistent data storage.

Core data areas include:

- User accounts.
- Notes.
- Refresh tokens.
- OAuth login codes.
- Flashcards and revision data.
- Note versions.
- Knowledge claims and conflicts.
- Action items.

### Entity Relationship Overview

The following diagram illustrates the main conceptual relationships. It is not a substitute for the actual database schema.

```mermaid
erDiagram
    USERS ||--o{ NOTES : owns
    USERS ||--o{ REFRESH_TOKENS : has
    USERS ||--o{ OAUTH_LOGIN_CODES : receives
    NOTES ||--o{ NOTE_VERSIONS : records
    NOTES ||--o{ FLASHCARDS : generates
    NOTES ||--o{ KNOWLEDGE_CLAIMS : contains
    NOTES ||--o{ KNOWLEDGE_CONFLICTS : detects
    NOTES ||--o{ ACTIONS : contains
    FLASHCARDS ||--o{ FLASHCARD_REVIEWS : tracks
    FLASHCARDS ||--o{ REVISION_SCHEDULES : schedules
```

> The exact entity names, foreign keys and cardinalities should be verified against the current JPA entities and database migrations.

---

## 📂 Project Structure

The project follows a layered and feature-oriented backend architecture. Each feature module keeps its related controllers, DTOs, entities, repositories and services together.

```text
smart-notes-api/
│
├── .github/
│   └── workflows/
│
├── .mvn/
│   └── wrapper/
│
├── Screenshots/
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── jeevan/
│   │   │           └── smart_notes_api/
│   │   │               │
│   │   │               ├── action/
│   │   │               │   ├── controller/
│   │   │               │   ├── dto/
│   │   │               │   │   ├── request/
│   │   │               │   │   └── response/
│   │   │               │   ├── entity/
│   │   │               │   ├── exception/
│   │   │               │   ├── mapper/
│   │   │               │   ├── repository/
│   │   │               │   └── service/
│   │   │               │
│   │   │               ├── ai/
│   │   │               │   ├── controller/
│   │   │               │   └── service/
│   │   │               │
│   │   │               ├── auth/
│   │   │               │   ├── controller/
│   │   │               │   ├── dto/
│   │   │               │   │   ├── request/
│   │   │               │   │   └── response/
│   │   │               │   ├── entity/
│   │   │               │   ├── mapper/
│   │   │               │   ├── repository/
│   │   │               │   └── service/
│   │   │               │
│   │   │               ├── common/
│   │   │               │   ├── exception/
│   │   │               │   ├── response/
│   │   │               │   └── util/
│   │   │               │
│   │   │               ├── config/
│   │   │               │
│   │   │               ├── document/
│   │   │               │   ├── extractor/
│   │   │               │   └── service/
│   │   │               │
│   │   │               ├── knowledge/
│   │   │               │   ├── controller/
│   │   │               │   ├── dto/
│   │   │               │   │   ├── request/
│   │   │               │   │   └── response/
│   │   │               │   ├── entity/
│   │   │               │   ├── repository/
│   │   │               │   └── service/
│   │   │               │
│   │   │               ├── learning/
│   │   │               │   ├── flashcard/
│   │   │               │   │   ├── controller/
│   │   │               │   │   ├── dto/
│   │   │               │   │   │   ├── request/
│   │   │               │   │   │   └── response/
│   │   │               │   │   ├── entity/
│   │   │               │   │   ├── repository/
│   │   │               │   │   └── service/
│   │   │               │   │
│   │   │               │   ├── progress/
│   │   │               │   │   ├── controller/
│   │   │               │   │   ├── dto/
│   │   │               │   │   │   ├── request/
│   │   │               │   │   │   └── response/
│   │   │               │   │   ├── entity/
│   │   │               │   │   ├── repository/
│   │   │               │   │   └── service/
│   │   │               │   │
│   │   │               │   └── revision/
│   │   │               │       ├── controller/
│   │   │               │       ├── dto/
│   │   │               │       │   ├── request/
│   │   │               │       │   └── response/
│   │   │               │       ├── entity/
│   │   │               │       ├── repository/
│   │   │               │       └── service/
│   │   │               │
│   │   │               ├── notes/
│   │   │               │   ├── controller/
│   │   │               │   ├── dto/
│   │   │               │   │   ├── request/
│   │   │               │   │   └── response/
│   │   │               │   ├── entity/
│   │   │               │   ├── repository/
│   │   │               │   └── service/
│   │   │               │
│   │   │               ├── quiz/
│   │   │               │   ├── controller/
│   │   │               │   ├── dto/
│   │   │               │   │   ├── request/
│   │   │               │   │   └── response/
│   │   │               │   ├── entity/
│   │   │               │   ├── repository/
│   │   │               │   └── service/
│   │   │               │
│   │   │               ├── search/
│   │   │               │   ├── controller/
│   │   │               │   ├── dto/
│   │   │               │   │   ├── request/
│   │   │               │   │   └── response/
│   │   │               │   └── service/
│   │   │               │
│   │   │               └── security/
│   │   │                   ├── jwt/
│   │   │                   ├── oauth2/
│   │   │                   └── userdetails/
│   │   │
│   │   └── resources/
│   │       ├── static/
│   │       ├── templates/
│   │       └── application.properties
│   │
│   └── test/
│       ├── java/
│       │   └── com/
│       │       └── jeevan/
│       │           └── smart_notes_api/
│       │               ├── action/
│       │               │   ├── repository/
│       │               │   └── service/
│       │               ├── ai/
│       │               │   └── service/
│       │               ├── auth/
│       │               │   ├── repository/
│       │               │   └── service/
│       │               ├── knowledge/
│       │               │   ├── repository/
│       │               │   └── service/
│       │               ├── learning/
│       │               │   ├── flashcard/
│       │               │   │   ├── repository/
│       │               │   │   └── service/
│       │               │   └── revision/
│       │               │       ├── repository/
│       │               │       └── service/
│       │               ├── notes/
│       │               │   ├── repository/
│       │               │   └── service/
│       │               ├── quiz/
│       │               │   └── service/
│       │               ├── search/
│       │               │   └── service/
│       │               └── security/
│       │                   ├── jwt/
│       │                   └── userdetails/
│       │
│       └── resources/
│
├── .gitignore
├── Dockerfile
├── docker-compose.yml
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```

### Main Package Organization

| Package | Responsibility |
|---|---|
| `action` | Action-item extraction, review and completion |
| `ai` | AI title generation and summarization |
| `auth` | Registration, login, JWT refresh and OAuth exchange |
| `common` | Shared exceptions, responses and utility classes |
| `config` | Application and security configuration |
| `document` | PDF text extraction and document processing |
| `knowledge` | Knowledge claims and conflict management |
| `learning` | Flashcards, learning progress and revision scheduling |
| `notes` | Note creation, retrieval, update and deletion |
| `quiz` | Quiz-related functionality |
| `search` | Semantic search and note indexing |
| `security` | JWT, OAuth2 and user-details security components |

> The structure above reflects the feature-oriented organization identified in the project tree. Individual Java class names are intentionally omitted to keep the documentation focused on package responsibilities. Runtime folders such as `logs/`, `uploads/` and generated build output such as `target/` are not part of the source-code architecture.

---

## 🧪 Testing

Testing has been carried out at unit-test and API-testing levels during development.

### Unit Testing

The following test classes were identified in the project's testing work:

- `FlashcardReviewServiceTest`
- `RevisionScheduleServiceTest`
- `FlashcardGenerationServiceTest`
- `AiServiceTest`
- `EmbeddingServiceTest`
- `VectorStoreServiceTest`
- `RefreshTokenServiceTest`

**Testing technologies:**

- JUnit
- Mockito

### API Testing

API testing and endpoint verification have been performed using:

- Swagger UI / OpenAPI.
- Postman.
- Browser-based Swagger testing.

### Areas Covered During API Testing

- User registration and login.
- JWT authentication.
- Refresh token flow.
- Logout.
- Notes CRUD operations.
- AI title and summary endpoints.
- PDF upload and download workflows.
- Google and GitHub OAuth2 login flow.
- Additional AI and knowledge-management endpoints.

> This README does not claim a specific test coverage percentage or that every endpoint has passed an automated integration test. Run the current test suite to verify the latest code.

### Run Tests

Windows:

```cmd
mvnw.cmd test
```

Or, using Maven:

```cmd
mvn test
```

---

## 🐳 Docker Support

The backend includes Docker Compose support for containerized execution.

Rebuild and start the application:

```cmd
docker compose up -d --build --force-recreate
```

Check running containers:

```cmd
docker compose ps
```

View application logs:

```cmd
docker compose logs --tail=200
```

Stop containers:

```cmd
docker compose down
```

---

## ⚙️ Getting Started

### 1. Clone Repository

```bash
git clone https://github.com/jeevan-kaware/smart-notes-api.git
```

```bash
cd smart-notes-api
```

### 2. Requirements

Install the following:

- Java 21.
- Maven (optional when using Maven Wrapper).
- PostgreSQL.
- Git.
- Docker Desktop (for containerized execution).

### 3. Configure Environment Variables

Configure the database, JWT, AI provider and OAuth credentials through environment variables or your local environment configuration.

Example configuration:

```properties
spring.datasource.url=${DB_URL}
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}

jwt.secret=${JWT_SECRET}
jwt.expiration=1800000
jwt.refresh-expiration=604800000

spring.ai.openai.api-key=${AI_API_KEY}

spring.security.oauth2.client.registration.google.client-id=${GOOGLE_CLIENT_ID}
spring.security.oauth2.client.registration.google.client-secret=${GOOGLE_CLIENT_SECRET}

spring.security.oauth2.client.registration.github.client-id=${GITHUB_CLIENT_ID}
spring.security.oauth2.client.registration.github.client-secret=${GITHUB_CLIENT_SECRET}
```

> Property names and configuration should be matched with the current `application.properties` file. Never commit real API keys, passwords, JWT secrets or OAuth client secrets to GitHub.

### 4. Run with Maven

Windows CMD:

```cmd
mvnw.cmd spring-boot:run
```

Or:

```cmd
mvn spring-boot:run
```

### 5. Run with Docker Compose

```cmd
docker compose up -d --build
```

### 6. Open Swagger UI

Local Swagger:

```text
http://localhost:8080/swagger-ui/index.html
```

Live Swagger:

https://smart-notes-api-production.up.railway.app/swagger-ui/index.html#/

---

## 📄 PDF Processing Workflow

```mermaid
flowchart TD
    A["User Uploads PDF"] --> B["PDF Text Extraction"]
    B --> C["Extracted Content"]
    C --> D["Spring AI Processing"]
    D --> E["Generate AI Summary"]
    D --> F["Generate AI Title"]
    E --> G["Save Note"]
    F --> G
    G --> H["Download Note as PDF"]
```

---

## 🔎 Semantic Search Workflow

```mermaid
flowchart TD
    A["User Search Query"] --> B["Semantic Search API"]
    B --> C["Generate Query Embedding"]
    C --> D["Vector Search"]
    D --> E["Retrieve Relevant Content"]
    E --> F["Return Search Results"]
```

---

## 📸 Screenshots

The following screenshots are retained from the existing project documentation.

### Swagger Home

![Swagger Home](Screenshots/01-swagger-home.png)

### User Registration

![Register](Screenshots/02-register-success.png)

### Login & JWT Token

![Login](Screenshots/03-login-jwt-token.png)

### JWT Authorization

![Authorize](Screenshots/04-jwt-authorize.png)

### Create Note

![Create Note](Screenshots/05-create-note.png)

### Get All Notes

![Get All Notes](Screenshots/06-get-all-notes.png)

### Update Note

![Update Note](Screenshots/07-update-note.png)

### Search Notes

![Search Notes](Screenshots/08-search-note.png)

### Pagination

![Pagination](Screenshots/09-pagination-sort.png)

### Download Note as PDF

![Download PDF](Screenshots/10-download-pdf.png)

### Sort Notes

![Sort Notes](Screenshots/11-sort-notes.png)

### AI Title Generation

![AI Title](Screenshots/12-ai-title-generation.png)

### AI Custom Prompt Summary

![Custom Prompt](Screenshots/13-ai-custom-prompt-summary.png)

### Upload PDF

![Upload PDF](Screenshots/14-ai-pdf-upload.png)

### AI PDF Summary

![PDF Summary](Screenshots/15-ai-pdf-summary-response.png)

### AI PDF Title Generation

![PDF Title](Screenshots/16-ai-pdf-title-generation.png)

### Refresh Token

![Refresh Token](Screenshots/17-refresh-token.png)

### Logout

![Logout](Screenshots/18-logout.png)

### PostgreSQL Database

![Database](Screenshots/19-postgresql-data.png)

---

## 🎯 Key Highlights

- Layered Spring Boot architecture.
- REST API development with Java 21.
- JWT-based authentication.
- Google and GitHub OAuth2 integration.
- Refresh token management.
- AI-powered title and summary generation.
- PDF text extraction and processing.
- Semantic search and embeddings.
- AI-generated flashcards.
- Revision scheduling and progress tracking.
- Note version history.
- Knowledge claim extraction.
- Knowledge conflict detection.
- Action-item extraction and management.
- PostgreSQL persistence.
- Swagger/OpenAPI documentation.
- Docker Compose support.
- JUnit and Mockito unit testing.

---

## 🚀 Future Enhancements

Potential areas for further development:

- Advanced integration and end-to-end testing.
- Automated CI/CD pipeline.
- Redis caching.
- Email verification.
- Password reset workflow.
- Note sharing and collaboration.
- Image OCR support.
- Additional document formats.
- Voice notes.
- Advanced analytics.
- Cloud monitoring and observability.

---

## 📚 Learning Outcomes

Working on Smart Notes API provided practical experience in:

- Java 21 and Spring Boot.
- REST API design and development.
- Spring Security and JWT.
- OAuth2 authentication.
- Refresh token management.
- Spring AI integration.
- AI prompt engineering.
- PostgreSQL and Spring Data JPA.
- Hibernate ORM.
- Semantic search and embeddings.
- PDF processing and file uploads.
- Swagger/OpenAPI documentation.
- JUnit and Mockito testing.
- Docker and containerized backend execution.
- Layered architecture and backend development practices.

---

## 👨‍💻 Author

### Jeevan Kaware

**Java Backend Developer**

| Platform | Link |
|---|---|
| GitHub | https://github.com/jeevan-kaware |
| Project Repository | https://github.com/jeevan-kaware/smart-notes-api |
| LinkedIn | https://www.linkedin.com/in/jeevan-kaware-080643355 |
| Portfolio | https://smart-portfolio-kappa-eight.vercel.app/ |

---

<div align="center">

## ⭐ Support the Project

If you find this project useful, consider giving the repository a ⭐ on GitHub.

Your support motivates me to keep learning and building better software.

---

### 🚀 Built with Java, Spring Boot, Spring Security, Spring AI, PostgreSQL and ❤️

**Thank you for visiting Smart Notes API!**

</div>
