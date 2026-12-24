# LifeOS Changelog

## Sprint 2 - Core Modules

### Completed
- Workspace, member, party, tag, document and timeline APIs
- Sign-in with registered users, and access control by workspace role
- Flyway migrations, including an upgrade for existing databases
- API documentation, API tests and CI

### Fixed
- Passwords were stored and returned as plain text
- Anyone could register as SUPER_ADMIN, and list every user, without signing in
- Creating a party saved its notes as its name
- Creating a workspace did not save its owner

### Changed
- Every endpoint except registration needs a signed-in user
- `craetedAt` is now `createdAt`
- The user who creates a workspace owns it, so `ownerUserId` is no longer used
- Creating a workspace or party returns 201, and `GET /api/parties` returns a page

### Next
- Knowledge Module
- Investment Module

## Sprint 1 - User Foundation

### Completed
- Spring Boot Setup
- PostgreSQL Integration
- User Entity
- Role Enum
- User Repository
- User Service
- User Controller
- Basic Authentication
- DTO Validation
- GitHub Repository Setup

### Next
- Workspace Module
- Person Module
- Document Module