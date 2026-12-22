# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project

UFPI Connect is a Smart Campus TCC (undergraduate thesis) project at UFPI. ESP32 beacons broadcast BLE advertising packets, one identifier per physical zone. The Flutter app scans them, works out the most likely zone **on the device**, then asks the REST API for content linked to that zone (notices, events, tutoring sessions, room info). A Next.js admin panel manages locations, beacons and content. The README, docs and code identifiers are in Brazilian Portuguese. Keep new user-facing text and domain names in Portuguese too.

This is a monorepo of independent modules with no shared build. Run each module's commands from inside its own directory:

| Directory | Stack |
|---|---|
| `ufpi-connect-backend/` | Java 21, Spring Boot 4.1.1 (Web MVC, Data JPA, Validation), Maven wrapper. Package `br.ufpi.ufpi_connect_backend` |
| `ufpi-connect-frontend/` | Next.js 16 App Router (`app/`), React 19, TypeScript, Tailwind CSS 4, ESLint 9 |
| `ufpi_connect_app/` | Flutter, Dart SDK ^3.13.4, `flutter_lints` |
| `ufpi-connect-firmware/` | Placeholder only, README but no code. The plan is ESP-IDF (NimBLE) or Arduino |

**Current state:** stage 1 of `docs/plano_de_desenvolvimento.md` is done in the backend (schema for locais, beacons, conteúdos and conteudo_local, plus the public query by location). Users/auth, the admin panel, the app and the firmware are still close to their scaffolds.

## Commands

```bash
# Infra (repo root): PostgreSQL 16 using the credentials in .env
cp .env.example .env && docker compose up -d

# Backend (ufpi-connect-backend/), API on :8080
./mvnw spring-boot:run
./mvnw test
./mvnw test -Dtest=ClassName#method      # single test

# Frontend (ufpi-connect-frontend/), on :3000
npm install && npm run dev
npm run lint
npm run build

# Mobile (ufpi_connect_app/)
flutter pub get && flutter run
flutter analyze
flutter test
flutter test test/widget_test.dart       # single file; add --plain-name "<test name>" for one test
```

BLE scanning needs a physical device. Emulators do not simulate BLE.

## Backend gotchas

- `application.properties` reads its datasource and port from `SPRING_DATASOURCE_*`, `SERVER_PORT` and `SPRING_JPA_HIBERNATE_DDL_AUTO`. When those aren't set, the defaults match `docker-compose.yml` and `.env.example`. Spring Boot does not load the root `.env` file, so exported environment variables are the only way to override the defaults.
- Schema is versioned by Flyway in `src/main/resources/db/migration` (`V<n>__descricao.sql`); Hibernate runs with `ddl-auto=validate`, so every entity change needs a new migration. Never edit an applied migration.
- The `@SpringBootTest` tests connect to the real database, so PostgreSQL must be running before `./mvnw test`. Integration tests are `@Transactional` and roll back their data.
- "Now" comes from the `Clock` bean in `config/RelogioConfig`; tests replace it with `RelogioControlado` to check publication-window boundaries.
- Public route so far: `GET /api/locais/{localId}/conteudos` (public, PUBLICADO, `inicio <= agora < fim`). Demo data: `scripts/dados_demonstracao.sql`.
- The frontend expects the API under the `/api` prefix (`NEXT_PUBLIC_API_URL=http://localhost:8080/api`).

## Domain and architecture (from docs/documentacao_tcc_smart_campus.md)

- Mapping: **beacon → local → conteúdo**. This mapping lives **only in the backend**. Beacons just advertise an ID, and firmware keeps on-device logic to a minimum.
- Planned entities: `Local` (nome, tipo, bloco, andar, descrição, status), `Beacon` (identificador_ble, local_id, potência_tx, intervalo_anuncio, ativo), `Conteudo` (titulo, descrição, categoria, autor_id, início/fim_publicação, visibilidade, status), `ConteudoLocal` (many-to-many link between content and locations), `Usuario` (perfil, permissões).
- Content is served only while it is inside its publication window (`início_publicação`–`fim_publicação`) and its status allows it. Visibility levels: **public** (anyone, visitors included), **academic community** (needs institutional login), **segmented by permission** (use sparingly).
- Admin roles: Administrador do sistema, Gestor de conteúdo (approval and moderation), Responsável por setor/local (publishes only to the locations assigned to them), plus Usuário comum (read-only consumer).
- MVP zone detection in the app: scan over a time window, group readings by beacon ID, smooth RSSI with a moving average or median, drop readings below a threshold, pick the strongest beacon, and apply hysteresis (a time margin) so the zone does not flap. Fingerprinting and trilateration are out of scope for the MVP.
- Every content screen needs a manual navigation fallback (bloco → sala/setor) for accessibility and for users without Bluetooth or without granted permissions.

## Privacy constraints (LGPD / LAI): these are design requirements

- Zone inference must stay on the phone. Do not send continuous location or RSSI streams to the backend, and do not store users' location history.
- Content is limited to institutional or public information. No grades, sensitive personal data or confidential records.

## Conventions

`.editorconfig` sets LF line endings, 2-space indentation in general and 4 spaces for Java/Kotlin/XML/properties/C/C++. A single root `.gitignore` covers every module.
