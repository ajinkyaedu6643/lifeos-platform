# 🌐 LifeOS Platform

> A modular personal life management platform — manage health, finance, knowledge, projects, personal work, documents, and family activities from a single application.

![Java](https://img.shields.io/badge/Java-21-orange?style=flat-square&logo=java)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-brightgreen?style=flat-square&logo=springboot)
![Spring Security](https://img.shields.io/badge/Spring%20Security-enabled-green?style=flat-square&logo=springsecurity)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-blue?style=flat-square&logo=postgresql)
![Status](https://img.shields.io/badge/Status-In%20Development-yellow?style=flat-square)
![License](https://img.shields.io/badge/License-MIT-lightgrey?style=flat-square)

---

## 📌 About

**LifeOS Platform** is a personal learning project — an ambitious modular life management system built with Java 21 and Spring Boot 3. The goal is to consolidate all personal life domains — health, finance, knowledge, projects, personal work, documents, and family — into one unified platform with a clean REST API backend.

---

## ✨ Current Features

- **Users:** registration, HTTP Basic sign-in, hashed passwords, platform roles
- **Workspaces:** separate areas for family, freelance, farm and so on, each with its own members and roles
- **Parties:** people and organizations, with roles such as doctor, bank or client, and search
- **Document vault:** upload, download, tag and search files, each with a SHA-256 checksum
- **Timeline:** who did what in a workspace, newest first

---

## 🗺️ Roadmap

| Module | Description | Status |
|---|---|---|
| User Management | Auth, roles, validation | ✅ Done |
| Workspace Management | Multi-workspace support | ✅ Done |
| Person Management | Family & contacts | ✅ Done |
| Document Vault | Secure document storage | ✅ Done |
| Investment Tracking | MF, gold, SIP tracking | 🔄 Planned |
| Knowledge Management | Notes, learnings, resources | 🔄 Planned |
| Passbook Vault Integration | Bank account management | 🔄 Planned |
| AI Assistant | Smart life insights | 🔄 Planned |

---

## 🛠️ Technology Stack

| Technology | Version |
|---|---|
| Java | 21 |
| Spring Boot | 3.x |
| Spring Security | Latest |
| Spring Data JPA | Latest |
| Flyway | Latest |
| PostgreSQL | Latest |
| Maven | Latest |

---

## 🚀 Getting Started

### Prerequisites
- Java 21+
- PostgreSQL, or Docker to run it

### Try It

Needs only Java 21. This uses a temporary database that is discarded when you stop it, so it
never touches your own.

```bash
./mvnw spring-boot:test-run      # on Windows: .\mvnw.cmd spring-boot:test-run
```

Then open http://localhost:8080/swagger-ui.html.

### Run Locally

```bash
git clone https://github.com/ajinkyaedu6643/lifeos-platform.git
cd lifeos-platform

# Start PostgreSQL (skip this if you already run your own)
docker compose up -d

./mvnw spring-boot:run
```

Open http://localhost:8080/swagger-ui.html to browse and try the API. Register the first
user there, then click **Authorize** to sign in. **The first user to register becomes the
SUPER_ADMIN**, so do this before anyone else can reach the server. Put the application behind
HTTPS before you use it over a network, because Basic authentication sends the password with
every request.

### Configuration

Set these environment variables, or put Spring properties in
`src/main/resources/application-local.properties`, which Git ignores.

| Variable | Default |
|---|---|
| `LIFEOS_DB_URL` | `jdbc:postgresql://localhost:5432/lifeos` |
| `LIFEOS_DB_USERNAME` | `lifeos` |
| `LIFEOS_DB_PASSWORD` | `lifeos` |
| `LIFEOS_STORAGE_ROOT` | `./data/documents` |

Back up the database and the storage folder together: one holds the document details, the
other the files.

### Upgrading a database from before Flyway

Back it up, then start the application. It upgrades the schema, hashes the plain-text
passwords (users keep the password they have) and sets each workspace's owner. This cannot be
undone without the backup.

### Test

```bash
./mvnw test
```

The tests start their own PostgreSQL, so they need neither Docker nor a database.

---

## 🔌 API

| Path | Methods | Purpose |
|---|---|---|
| `/api/users` | POST, GET | Register (public), list users (administrators) |
| `/api/users/me` | GET | The signed-in user |
| `/api/users/me/password` | PUT | Change password |
| `/api/users/{id}/role` | PUT | Change a platform role (SUPER_ADMIN) |
| `/api/workspaces`, `/{id}` | POST, GET, PUT | Manage workspaces |
| `/api/workspaces/{id}/members`, `/{userId}` | GET, POST, PUT, DELETE | Manage members |
| `/api/workspaces/{id}/timeline` | GET | Activity |
| `/api/parties`, `/{id}` | POST, GET, PUT, DELETE | People and organizations; filter with `workspaceId`, `type`, `role`, `q` |
| `/api/tags`, `/{id}` | POST, GET, PUT, DELETE | Tags |
| `/api/documents`, `/{id}` | POST, GET, PUT, DELETE | Documents; filter with `workspaceId`, `tagId`, `q` |
| `/api/documents/{id}/content` | GET | Download the file |

Parties, documents and the timeline are paged with `page` and `size`. Errors use the
[problem detail](https://www.rfc-editor.org/rfc/rfc9457) format.

---

## 🏗️ Design

```
controller  →  service  →  repository  →  PostgreSQL
                  ├── WorkspaceAccessService   who may do what in a workspace
                  ├── TimelineService          records every change
                  └── DocumentStorage          file contents (local disk)
```

- **The workspace is the security boundary.** Parties, tags, documents and events each belong to
  one workspace. Anyone who is not a member gets a 404, and that includes platform administrators.
- **Two kinds of roles.** The platform role covers accounts. The workspace role covers content:
  VIEWER reads, MEMBER edits, ADMIN also manages members, and the single OWNER also manages ADMINs.
- **Flyway owns the schema.** Add a new file in `src/main/resources/db/migration` for each change
  and never edit one that has run. Hibernate only checks that the entities match.
- **Entities stay inside the services.** Controllers accept and return records from `dto`.

To add a module, follow `Party`: a migration, an entity, a service that calls
`WorkspaceAccessService` first and `TimelineService` after a change, and an API test.

---

## 💡 Vision

LifeOS aims to be a self-hosted personal ERP system — replacing scattered spreadsheets, apps, and tools with one unified, API-first platform tailored for individual and family life management.

---

## 📜 License

This project is licensed under the [MIT License](LICENSE).

---

> 💡 *This is a personal portfolio project built for learning Spring Boot, Spring Security, modular architecture, and full-stack development concepts.*
