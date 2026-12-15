# Engineering Spec RAG Assistant

Full-stack Retrieval-Augmented Generation (RAG) application for querying engineering specifications and safety standards with source citations. Built with Java 21, Spring Boot, AWS SDK for Java (S3), Terraform, React 18, TypeScript, and Docker.

## Architecture & Tech Stack
- Backend: Java 21, Spring Boot, REST APIs (/api/ingest, /api/query, /api/health), JUnit 5
- Cloud & Storage: AWS S3 (S3DocumentStorage), Terraform S3 bucket blueprint (infra/main.tf)
- Frontend: React 18, TypeScript, Vite
- Containerization: Docker & Docker Compose

## How to Run Locally
1. Clone the repository:
   git clone https://github.com/pranitadusane/spec-rag-assistant.git
   cd spec-rag-assistant
2. Start the services with Docker:
   docker-compose up --build
3. Open http://localhost:3000 in your browser.
## Architecture Overview
```mermaid
flowchart LR
    UI["React 18 + TypeScript UI\n(:3000)"] -->|REST API| API["Spring Boot Backend\n(:8080)"]
    API -->|Ingest / Retrieve| RAG["RAG Service\n(/api/ingest, /api/query)"]
    API -->|Store Specs| S3["AWS S3 Bucket\n(S3DocumentStorage)"]
    TF["Terraform\n(infra/main.tf)"] -.->|Provisions| S3
    