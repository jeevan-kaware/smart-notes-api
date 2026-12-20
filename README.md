# 🚀 Smart Notes API

<div align="center">

### AI-Powered Smart Notes Management REST API

<p align="center">
  <img src="https://img.shields.io/badge/Java-21-red?style=for-the-badge&logo=openjdk&logoColor=white" />
  <img src="https://img.shields.io/badge/Spring_Boot-3.5.14-brightgreen?style=for-the-badge&logo=springboot" />
  <img src="https://img.shields.io/badge/Spring_AI-Integrated-blue?style=for-the-badge" />
  <img src="https://img.shields.io/badge/Spring_Security-Enabled-green?style=for-the-badge&logo=springsecurity" />
  <img src="https://img.shields.io/badge/JWT-Authentication-orange?style=for-the-badge" />
  <img src="https://img.shields.io/badge/OAuth2-Google%20%7C%20GitHub-4285F4?style=for-the-badge" />
  <img src="https://img.shields.io/badge/PostgreSQL-Database-4169E1?style=for-the-badge&logo=postgresql" />
  <img src="https://img.shields.io/badge/PGVector-Semantic_Search-4169E1?style=for-the-badge" />
  <img src="https://img.shields.io/badge/Docker-Containerized-2496ED?style=for-the-badge&logo=docker" />
  <img src="https://img.shields.io/badge/Maven-Build-C71A36?style=for-the-badge&logo=apachemaven" />
  <img src="https://img.shields.io/badge/GitHub_Actions-CI-2088FF?style=for-the-badge&logo=githubactions" />
  <img src="https://img.shields.io/badge/Swagger-OpenAPI-85EA2D?style=for-the-badge&logo=swagger" />
</p>

<p align="center">
  <img src="https://readme-typing-svg.demolab.com?font=Fira+Code&weight=600&size=20&pause=1000&color=36BCF7&center=true&vCenter=true&width=650&lines=Smart+Notes+Management;AI-Powered+Knowledge+Assistant;Secure+JWT+%26+OAuth2+Authentication;Intelligent+Semantic+Search;AI-Powered+Learning+%26+Revision" alt="Typing SVG" />
</p>

**A backend-only REST API for creating, organizing, searching, summarizing and revising notes with AI-powered capabilities.**

[Live API](https://smart-notes-api-production.up.railway.app) •
[Swagger Documentation](https://smart-notes-api-production.up.railway.app/swagger-ui/index.html#/) •
[GitHub Repository](https://github.com/jeevan-kaware/smart-notes-api)

</div>

---

## 📖 Overview

**Smart Notes API** is an AI-powered backend application developed using Java 21 and Spring Boot 3.5.14.

It helps users securely manage personal notes and transform documents into searchable, organized knowledge using AI-powered processing.

The application combines traditional note management with intelligent capabilities such as:

- AI-generated note titles and summaries.
- PDF upload, text extraction and processing.
- Semantic search using vector embeddings.
- AI-generated flashcards.
- Revision scheduling and review tracking.
- Note version history.
- Knowledge claim extraction and conflict detection.
- Action-item extraction and management.

The application supports email/password authentication using JWT and social authentication through Google and GitHub OAuth2.

PostgreSQL provides persistent data storage, while PGVector supports vector-based semantic search.

The project follows a feature-oriented Spring Boot architecture and includes automated testing, Docker support and GitHub Actions CI.

> **Project type:** Backend-only REST API. No frontend application is included in this repository.

---

## 🌐 Application Links

| Resource | Link |
|---|---|
| Live API Base URL | https://smart-notes-api-production.up.railway.app |
| Swagger UI | https://smart-notes-api-production.up.railway.app/swagger-ui/index.html#/ |
| GitHub Repository | https://github.com/jeevan-kaware/smart-notes-api |

> Live deployment links are retained from the existing project. Service availability should be verified before use.

---

## ✨ Key Features

### 🔐 1. Authentication & Authorization

- User registration.
- Email and password login.
- JWT access token authentication.
- Refresh token generation and validation.
- Refresh token rotation.
- Secure logout.
- BCrypt password hashing.
- Google OAuth2 login.
- GitHub OAuth2 login.
- GitHub verified primary email validation.
- OAuth authorization-code exchange.
- Time-limited, hashed and one-time OAuth codes.
- Protected REST API endpoints.

### 📝 2. Notes Management

- Create, update and delete notes.
- Retrieve notes by ID.
- Retrieve all notes.
- Retrieve authenticated user's notes.
- Search notes by title.
- Sort and filter notes.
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
- Embedding generation and integration.

### 🔎 4. Semantic Search

- Semantic search API.
- Vector embedding generation.
- Meaning-based content retrieval.
- Note indexing and reindexing.
- PGVector integration.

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
- Mark revisions as completed.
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
| Spring AI 1.0.0 | AI integration |
| Spring Data JPA | Database operations |
| Hibernate | ORM |
| PostgreSQL | Relational database |
| PGVector | Vector storage and semantic search |
| JWT | Token-based authentication |
| OAuth2 Client | Google and GitHub authentication |
| BCrypt | Password hashing |
| Maven | Dependency and build management |
| Swagger / OpenAPI | API documentation |
| Bean Validation | Request validation |
| iText PDF | PDF generation |
| Docker | Containerization |
| JUnit | Automated testing |
| Mockito | Mock-based testing |
| JaCoCo | Code coverage reporting |
| GitHub Actions | Continuous Integration |

---

## 🏗️ System Architecture

Smart Notes API follows a layered, feature-oriented backend architecture.

### High-Level Architecture

```mermaid
flowchart TD
    A["API Client"] --> B["Spring Boot REST API"]
    B --> C["Controller Layer"]
    C --> D["Service Layer"]
    D --> E["Repository Layer"]
    E --> F[("PostgreSQL Database")]

    D --> G["Spring AI Integration"]
    G --> H["AI Model Provider"]

    D --> I["PGVector"]
    I --> J["Semantic Search"]

    B --> K["Spring Security"]
    K --> L["JWT Authentication"]
    K --> M["Google / GitHub OAuth2"]

    D --> N["PDF Processing"]
    D --> O["Learning & Knowledge Modules"]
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

### Google & GitHub OAuth2 Authentication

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

### GitHub Email Verification

The GitHub OAuth2 user-processing flow includes additional email validation:

- Retrieves the user's GitHub email information.
- Requires a verified primary email.
- Rejects missing, unverified or non-primary email addresses.
- Uses fallback display-name information when necessary.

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

Frontend callback integration URL:

```text
http://localhost:5173/oauth/callback
```

This is an external frontend integration URL, not a frontend application included in this repository.

### OAuth2 Authorization URLs

```text
http://localhost:8080/oauth2/authorization/google

http://localhost:8080/oauth2/authorization/github
```

### OAuth Code Exchange

```http
POST /auth/oauth/exchange
```

OAuth temporary codes are designed for hashed storage, limited validity and one-time consumption before issuing JWT tokens.

---

## 📡 REST API Documentation

The following API inventory summarizes the endpoint routes documented for the application. Refer to Swagger/OpenAPI for the exact request bodies, response schemas, parameters and status codes.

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

## 🗄️ Database Architecture

The application uses PostgreSQL for persistent data storage and PGVector for vector-based search capabilities.

Core data areas include:

- User accounts.
- Notes.
- Refresh tokens.
- OAuth login codes.
- Flashcards and revision data.
- Note versions.
- Knowledge claims and conflicts.
- Action items.
- Vector embeddings.

### Entity Relationship Overview

The following diagram represents the conceptual data relationships:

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

> This is a conceptual overview, not a substitute for the actual JPA entity relationships or database schema.

---

## 📂 Project Structure

The project follows a layered and feature-oriented backend architecture. Related controllers, DTOs, entities, repositories and services are organized by feature.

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
│   │   │               ├── ai/
│   │   │               ├── auth/
│   │   │               ├── common/
│   │   │               ├── config/
│   │   │               ├── document/
│   │   │               ├── knowledge/
│   │   │               ├── learning/
│   │   │               │   ├── flashcard/
│   │   │               │   ├── progress/
│   │   │               │   └── revision/
│   │   │               ├── notes/
│   │   │               ├── quiz/
│   │   │               ├── search/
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

### Main Package Responsibilities

| Package | Responsibility |
|---|---|
| `action` | Action-item extraction, review and completion |
| `ai` | AI title generation and summarization |
| `auth` | Registration, login, JWT refresh and OAuth exchange |
| `common` | Shared exceptions, responses and utilities |
| `config` | Application configuration |
| `document` | PDF extraction and document processing |
| `knowledge` | Knowledge claims and conflict management |
| `learning` | Flashcards, progress and revision scheduling |
| `notes` | Note creation, retrieval, update and deletion |
| `quiz` | Quiz-related functionality |
| `search` | Semantic search and indexing |
| `security` | JWT, OAuth2 and user-details security |

> The package tree is a high-level overview. Consult the source directory for the exact current class and subpackage structure.

---

## 🧪 Testing & Quality Assurance

Automated testing has been performed using JUnit and Mockito.

### Local Verification Results

The latest recorded full Maven verification completed successfully:

```text
Command:
.\mvnw "-Duser.timezone=UTC" clean verify

Tests run: 395
Failures: 0
Errors: 0
Skipped: 0

BUILD SUCCESS
```

The verification included:

- Automated test execution.
- Maven build verification.
- JAR packaging.
- JaCoCo report generation.

### OAuth2 Test Coverage

Additional OAuth2-focused test classes include:

- `CustomOAuth2UserServiceTest`
- `OAuth2AuthenticationFailureHandlerTest`
- `OAuth2AuthenticationSuccessHandlerTest`
- `OAuthCodeServiceTest`

The GitHub OAuth2 user-service tests cover verified primary email validation, rejected email cases, provider API exception handling and display-name fallback behavior.

### API Testing

API testing was performed during development using:

- Swagger UI / OpenAPI.
- Postman.
- Browser-based Swagger testing.

Testing workflows included authentication, JWT, refresh tokens, logout, notes CRUD, AI endpoints and PDF workflows.

### Continuous Integration — GitHub Actions

The GitHub Actions CI workflow completed successfully:

| Item | Result |
|---|---|
| Workflow | NotePilot AI CI |
| Successful run | #8 |
| Branch | `main` |
| Commit | `8541b73` |
| Status | Success |

> Test results and CI status above refer to the recorded verification run. They are not a claim that every endpoint has automated integration-test coverage.

### Run Tests Locally

Windows PowerShell:

```powershell
.\mvnw "-Duser.timezone=UTC" test
```

Full verification:

```powershell
.\mvnw "-Duser.timezone=UTC" clean verify
```

---

## 🐳 Docker Support

The project includes Docker and Docker Compose configuration for containerized execution.

### Build and Start

```powershell
docker compose up -d --build
```

### Rebuild and Recreate

```powershell
docker compose up -d --build --force-recreate
```

### Check Containers

```powershell
docker compose ps
```

### View Logs

```powershell
docker compose logs --tail=200
```

### Follow Logs

```powershell
docker compose logs -f
```

### Stop Containers

```powershell
docker compose down
```

> Docker execution depends on the environment variables and services configured in the project's Docker Compose file.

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
- PostgreSQL with PGVector support.
- Git.
- Docker Desktop (for containerized execution).

### 3. Configure Environment Variables

Configure database, JWT, AI provider and OAuth credentials through your local environment configuration.

Example property references:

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

> These are illustrative configuration references. Match property names with the current `application.properties` and environment configuration. Never commit actual API keys, passwords, JWT secrets, OAuth credentials or database credentials.

### 4. Run with Maven

Windows PowerShell:

```powershell
.\mvnw spring-boot:run
```

Or, using installed Maven:

```powershell
mvn spring-boot:run
```

### 5. Run with Docker Compose

```powershell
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
    C --> D["PGVector Search"]
    D --> E["Retrieve Relevant Content"]
    E --> F["Return Search Results"]
```

---

## 📸 Screenshots

The following screenshots demonstrate the API documentation, authentication, notes management, AI processing, database operations and project verification.

### 1. Swagger API Documentation

![Swagger Home](Screenshots/01-swagger-home.png)

### 2. User Registration

![Register](Screenshots/02-register-success.png)

### 3. Login & JWT Authentication

![Login](Screenshots/03-login-jwt-token.png)

### 4. JWT Authorization

![Authorize](Screenshots/04-jwt-authorize.png)

### 5. Create Note

![Create Note](Screenshots/05-create-note.png)

### 6. Get All Notes

![Get All Notes](Screenshots/06-get-all-notes.png)

### 7. Update Note

![Update Note](Screenshots/07-update-note.png)

### 8. Search Notes

![Search Notes](Screenshots/08-search-note.png)

### 9. Pagination & Sorting

![Pagination](Screenshots/09-pagination-sort.png)

### 10. Download Note as PDF

![Download PDF](Screenshots/10-download-pdf.png)

### 11. Sort Notes

![Sort Notes](Screenshots/11-sort-notes.png)

### 12. AI Title Generation

![AI Title](Screenshots/12-ai-title-generation.png)

### 13. AI Custom Prompt Summary

![Custom Prompt](Screenshots/13-ai-custom-prompt-summary.png)

### 14. PDF Upload

![Upload PDF](Screenshots/14-ai-pdf-upload.png)

### 15. AI PDF Summary

![PDF Summary](Screenshots/15-ai-pdf-summary-response.png)

### 16. AI PDF Title Generation

![PDF Title](Screenshots/16-ai-pdf-title-generation.png)

### 17. Refresh Token

![Refresh Token](Screenshots/17-refresh-token.png)

### 18. Logout

![Logout](Screenshots/18-logout.png)

### 19. PostgreSQL Database

![Database](Screenshots/19-postgresql-data.png)

### 20. GitHub Actions CI

![GitHub Actions CI](Screenshots/20-github-actions-ci.png)

### 21. Maven Test Results

![Maven Test Results](Screenshots/21-maven-test-results.png)

> Ensure all referenced image files exist in the `Screenshots/` directory. Sensitive information such as tokens, passwords, OAuth codes, API keys and database credentials should be hidden in shared screenshots.

---

## 🎯 Key Highlights

- Java 21 and Spring Boot REST API development.
- Layered, feature-oriented backend architecture.
- JWT-based authentication and refresh-token rotation.
- Google and GitHub OAuth2 authentication.
- GitHub verified primary email validation.
- OAuth authorization-code exchange.
- AI-powered title and summary generation.
- PDF text extraction and processing.
- Semantic search using embeddings and PGVector.
- AI-generated flashcards.
- Revision scheduling and learning progress tracking.
- Note version history.
- Knowledge claim extraction and conflict detection.
- Action-item extraction and management.
- PostgreSQL persistence.
- Swagger/OpenAPI documentation.
- Docker Compose support.
- JUnit and Mockito automated testing.
- GitHub Actions continuous integration.

---

## 🚀 Future Enhancements

Potential areas for further development:

- More integration and end-to-end tests.
- Automated deployment pipeline after CI.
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
- PGVector and semantic search.
- PDF processing and file uploads.
- Swagger/OpenAPI documentation.
- JUnit and Mockito testing.
- Docker and containerized backend execution.
- GitHub Actions CI.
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

</div>git add README.md Screenshots/