# uploadFilesDeduplicationLLD

A classic LLD client-server file upload application with **content-based deduplication** and **concurrency control** using Redis distributed locks.

---

## ✨ Features

- **File Upload API** — Multipart file upload via REST endpoint
- **Content Deduplication** — SHA-256 hashing detects identical files; duplicates share a single storage entry with a reference count
- **Distributed Locking** — Redisson-backed Redis lock (`file-lock:<hash>`) prevents race conditions during concurrent uploads of the same file
- **S3-Compatible Storage** — Pluggable `saveToS3()` method for actual cloud storage upload
- **PostgreSQL Persistence** — JPA entities for file metadata and per-user file mappings

---

## 🏗️ Project Architecture

### High-Level Flow

```
Client
  │
  │  POST /api/files/upload
  │  (multipart/form-data: file + userId)
  ▼
┌─────────────────────┐
│   FileController    │  REST layer — delegates to service
└────────┬────────────┘
         │
         ▼
┌─────────────────────┐
│  FileStorageService │  Core business logic
│                     │
│  1. Compute SHA-256 hash of file bytes (HashUtil)
│  2. Acquire Redis distributed lock on hash key
│  3. Check if hash already exists in DB
│     ├── EXISTS  → increment refCount, reuse URL
│     └── NEW     → upload to S3, create FileMetadata row
│  4. Create UserFileInfo row (user ↔ file mapping)
│  5. Release lock
└──┬──────────────┬───┘
   │              │
   ▼              ▼
PostgreSQL       Redis (Redisson)
(JPA/Hibernate)  Distributed Lock
```

---

### Package Structure

```
com.lld.fileupload/
├── FileuploadApplication.java       # Spring Boot entry point
│
├── config/
│   └── RedissonConfig.java          # Redisson client bean (single-server mode)
│
├── controller/
│   └── FileController.java          # POST /api/files/upload endpoint
│
├── dto/
│   ├── InputFileData.java           # Request record  (file, userId)
│   └── FileResponse.java            # Response record (message)
│
├── entity/
│   ├── FileMetadata.java            # Stores hash, S3 URL, size, refCount
│   └── UserFileInfo.java            # Maps userId + filename → FileMetadata
│
├── repository/
│   ├── FileMetadataRepository.java  # JPA repo – findByHash()
│   ├── UserFileInfoRepository.java  # JPA repo – user file mappings
│   └── UserInfoRepository.java      # JPA repo – user info
│
├── service/
│   └── FileStorageService.java      # Deduplication + lock orchestration
│
└── util/
    └── HashUtil.java                # SHA-256 streaming hash computation
```

---

### Data Model

#### `file_metadata` table

| Column      | Type    | Description                                    |
|-------------|---------|------------------------------------------------|
| `id`        | BIGINT  | Primary key (auto-generated)                   |
| `hash`      | VARCHAR | SHA-256 hex digest of file content             |
| `file_url`  | VARCHAR | S3 (or storage) URL of the physical file       |
| `size`      | BIGINT  | File size in bytes                             |
| `ref_count` | INTEGER | Number of users referencing this file (dedup)  |

#### `user_file_info` table

| Column               | Type    | Description                        |
|----------------------|---------|------------------------------------|
| `id`                 | BIGINT  | Primary key (auto-generated)       |
| `original_file_name` | VARCHAR | User-visible filename              |
| `user_id`            | BIGINT  | Owner of the upload                |
| `file_metadata_id`   | BIGINT  | FK → `file_metadata.id`            |

---

### Deduplication Strategy

```
Upload Request
      │
      ▼
  SHA-256(file bytes)  ──→  fileHash
      │
      ▼
  Redis Lock("file-lock:<fileHash>")   ← prevents concurrent writes for same content
      │
  ┌───┴──────────────────────────────────┐
  │  DB lookup: FileMetadata.hash == ?   │
  │                                      │
  │  Found?                              │
  │   YES → refCount++, reuse fileUrl   │
  │   NO  → upload to S3, new row       │
  └──────────────────────────────────────┘
      │
  Save UserFileInfo (userId, filename, → FileMetadata)
      │
  Release Lock
```

> The `refCount` field tracks how many logical copies point to the same physical file, enabling storage savings without storing duplicate bytes.

---

### Concurrency Control

| Mechanism      | Detail                                              |
|----------------|-----------------------------------------------------|
| **Library**    | Redisson 3.45.0                                     |
| **Lock key**   | `"file-lock:<sha256-hash>"`                         |
| **Wait timeout**  | 10 seconds                                       |
| **Lease timeout** | 30 seconds (auto-release on crash)               |
| **Mode**       | `RLock.tryLock()` — non-blocking with timeout       |

---

## 🛠️ Tech Stack

| Layer           | Technology                    |
|-----------------|-------------------------------|
| Language        | Java 21                       |
| Framework       | Spring Boot 4.1.0             |
| ORM             | Spring Data JPA / Hibernate   |
| Database        | PostgreSQL                    |
| Cache / Lock    | Redis 7 (via Redisson 3.45.0) |
| Build           | Gradle                        |
| Containerisation| Docker Compose (Redis)        |
| Lombok          | Boilerplate reduction         |

---

## 🚀 Getting Started

### Prerequisites

- Java 21+
- Docker (for Redis)
- PostgreSQL instance

### Run
Before if windows start docker by opening docker desktop then run below,
```bash
# Start Redis
docker-compose up -d

# Build & run the Spring Boot app
./gradlew bootRun
```

### API

```
POST /api/files/upload
Content-Type: multipart/form-data

Fields:
  file    — the file to upload
  userId  — the ID of the uploading user
```

**Success response:**
```json
{ "message": "file saved success!!" }
```

**Duplicate upload:** No extra bytes stored — only a new `user_file_info` row is created pointing to the existing `file_metadata` entry.

Additionally enforce unique constraint on hash in file_metadata table in postgresql.
and handle gracefully by catching DataIntegrityViolationException.