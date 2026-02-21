# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

A full-stack digital forum application (graduation project) with a Vue 3 frontend and Spring Boot backend.

## Commands

### Frontend (`digital-forum/`)
```bash
npm run serve    # Dev server at http://localhost:8080
npm run build    # Production build
npm run lint     # ESLint
```

### Backend (`digitalforum-backend/`)
```bash
mvn spring-boot:run    # Run at http://localhost:8088
mvn clean install      # Build
mvn test               # Run tests
```

## Architecture

**Stack:** Vue 3 (Composition API) + Spring Boot 3.2 + MySQL

**Communication:** Frontend calls `http://localhost:8088/api` via Axios (`digital-forum/src/api/index.js`). All API calls are centralized there.

**Backend layers:**
- `controller/` → `service/` → `repository/` (Spring Data JPA) → MySQL
- `entity/` — JPA entities; `dto/` — request/response shapes
- File uploads stored in `digitalforum-backend/uploads/` (avatars and post images)

**Frontend routing:** `digital-forum/src/router/index.js` — views in `src/views/`

## Key Domain Concepts

- Posts belong to a category + subcategory, can have images
- Users have levels (tracked by `LevelService`) based on activity
- Interactions: likes (`PostLike`), favorites (`PostFavorite`), browse history (`BrowseHistory`)
- Comments support nesting via `parentId`

## Database

MySQL. Connection configured in `digitalforum-backend/src/main/resources/application.yml`.
