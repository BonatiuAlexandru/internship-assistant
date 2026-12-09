# Internship Assistant

Asistent pentru căutarea de internship-uri, cu potrivire și pregătire de interviu cu AI.
Aplicație distribuită: **server Spring Boot**, **site React**, **aplicație mobilă Expo** și **AI (Gemini)**.

Pune joburile într-un singur loc, spune cât de bine te potrivești cu fiecare (în procente), te ajută să urmărești
aplicațiile pe etape (Kanban) și te anunță live când se întâmplă ceva.

## Ce poate face

- **Pentru tine:** lista joburilor, cu procent de potrivire calculat din skill-urile tale, căutare și filtru „doar remote”
- **Pagina unui job:** detalii, skill-uri cerute, salvare în aplicații și **analiză AI** (scor, puncte forte, ce îți lipsește, sfat)
- **Aplicațiile mele:** Kanban cu etapele Salvate → Aplicat → Interviu → Ofertă / Respins. Mutările respectă un automat de stări (din Salvate nu poți sări direct în Ofertă)
- **Adaugă anunț:** lipești textul unui anunț, iar AI-ul îi extrage titlul, firma, orașul și skill-urile și creează jobul
- **Notificări live** prin WebSocket, pe site și pe telefon
- **Aplicația mobilă:** joburi cu potrivire, salvare, aplicații și notificări

## Arhitectura

Diagramele (bloc, use-case, secvență) sunt în [`docs/diagrame.md`](docs/diagrame.md) și se desenează automat pe GitHub.

```
Site React (5173)  ─┐
                    ├── HTTP + JSON ──> Server Spring Boot (8080) ──> PostgreSQL
Aplicație Expo     ─┘                        │        │
        ▲                                    │        └──> Gemini API (AI)
        └──────── WebSocket (notificări live) ◄────────┘
```

Server pe straturi: **controller → service → repository**, cu DTO-uri, validare și un handler global de erori.

### Tehnologii

| Parte | Tehnologii |
|---|---|
| Server | Java 25, Spring Boot 4.2, Spring Data JPA (Hibernate), Spring WebSocket, Lombok |
| Bază de date | PostgreSQL 17 |
| Site | React, Vite, Tailwind CSS |
| Mobil | React Native cu Expo (Expo Go) |
| AI | Gemini (API REST), cu OllamaClient ca alternativă locală |

### Baza de date (11 tabele)

`users`, `skills`, `user_skills`, `companies`, `job_sources`, `jobs`, `job_skills`, `applications`, `interviews`,
`prep_questions`, `notifications`. Tabelele sunt create de Hibernate la pornire. Datele inițiale (skill-uri, surse) vin din `DataSeeder`.

## API

**Operații CRUD** (23 de endpoint-uri): `/api/companies`, `/api/skills`, `/api/users` (inclusiv `/api/users/{id}/skills`), `/api/jobs`.

**Endpoint-uri complexe:**

| Endpoint | Ce face |
|---|---|
| `GET /api/users/{id}/matches` | Interogare SQL nativă: joburile deschise, ordonate după procentul de skill-uri potrivite cu ale tale |
| `GET /api/users/{id}/stats` | Interogare JPQL: câte aplicații ai în fiecare etapă |
| `GET /api/stats/top-companies` | Interogare SQL nativă: firmele cu cele mai multe aplicații |
| `PATCH /api/applications/{id}/stage` | Schimbă etapa, cu automatul de stări, și creează o notificare |
| `GET /api/jobs/search` | Căutare după text, remote, nivel și skill |
| `POST /api/users/{id}/applications` | Salvează un job (fără dubluri, doar joburi deschise) |
| `POST /api/applications/{id}/interviews` | Adaugă un interviu și mută automat aplicația în etapa Interviu |
| `PATCH /api/jobs/{id}/close` | Închide un job |

**AI:**

| Endpoint | Ce face |
|---|---|
| `POST /api/applications/{id}/analyze` | Scor de potrivire 0–100 și analiză |
| `POST /api/applications/{id}/prep` | Întrebări de interviu adaptate jobului |
| `POST /api/jobs/extract` | Extrage un job din textul unui anunț |

**Server activ:** `ws://localhost:8080/ws/notifications?userId=1` trimite notificările în timp real.

## Rulare locală

Ai nevoie de: Java 25, PostgreSQL 17, Node.js, Git și o cheie Gemini gratuită (https://aistudio.google.com/apikey).

### 1. Baza de date

Creează în PostgreSQL o bază de date numită `internship_assistant` (utilizator `postgres`).

### 2. Server

```
cd backend/src/main/resources
copy secrets.properties.example secrets.properties
```

Completează în `secrets.properties` parola bazei de date și cheia Gemini (`ai.gemini.api-key=...`).
Fișierul e în `.gitignore`, deci nu ajunge pe GitHub. Numele modelului se schimbă în `application.properties` (`ai.gemini.model`).

Pornește aplicația din IntelliJ (clasa `BackendApplication`) sau din terminal:

```
cd backend
mvnw.cmd spring-boot:run
```

Serverul rulează pe http://localhost:8080.

### 3. Site

```
cd frontend
npm install
npm run dev
```

Site-ul rulează pe http://localhost:5173.

### 4. Aplicația mobilă

```
cd mobile
npm install
npx expo start
```

În `mobile/App.js`, schimbă `HOST` cu adresa IPv4 a calculatorului (din `ipconfig`). Pe telefon `localhost` nu merge.
Scanează codul QR cu aplicația Expo Go, cu telefonul pe același Wi-Fi ca și calculatorul.

## Structura proiectului

```
backend/   server Spring Boot (controller, service, repository, entity, dto, ai, websocket)
frontend/  site React (pages, components)
mobile/    aplicație Expo
docs/      diagrame
```

## Despre proiect

Proiect individual pentru materia SCD, UTCN. Dezvoltat pe branch-uri separate, cu commit-uri mici și Pull Request-uri.
