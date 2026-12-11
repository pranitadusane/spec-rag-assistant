# Engineering Spec RAG Assistant

Full-stack Retrieval-Augmented Generation (RAG) application for querying engineering specifications and safety standards with source citations. Built with **Java 21**, **Spring Boot**, **AWS SDK for Java (S3)**, **Terraform**, **React 18**, **TypeScript**, and **Docker**.

## Architecture & Tech Stack
- **Backend:** Java 21, Spring Boot, REST APIs (`/api/ingest`, `/api/query`, `/api/health`), JUnit 5
- **Cloud & Storage:** AWS S3 (`S3DocumentStorage`), Terraform S3 bucket blueprint (`infra/main.tf`)
- **Frontend:** React 18, TypeScript, Vite
- **Containerization:** Docker & Docker Compose

## How to Run Locally
1. Clone the repository:
   ```bash
   git clone [https://github.com/pranitadusane/spec-rag-assistant.git](https://github.com/pranitadusane/spec-rag-assistant.git)
   cd spec-rag-assistant
   
