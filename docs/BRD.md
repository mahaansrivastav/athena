# Athena — Learning Management System (LMS)

> A full-stack personal LMS to organize your study material, read it in a clean
> interface, and test yourself with quizzes you author yourself. You bring the
> content (markdown you write or generate with AI elsewhere) and the quizzes (as
> a defined JSON format) — Athena stores, organizes, displays, and grades them.
> Built deliberately at a clean "learner / strong fresher" level — Spring Boot +
> React, only essential libraries, readable code. Deployed locally and on AWS,
> with daily pushes to GitHub.

---

## 1. Context — why we are building this

Today your study notes live as scattered `.md` and `.html` files. Every study
session you re-improvise how to find and open them. There is no structure, no
way to test yourself, and nothing to show for the effort.

This project solves that **and** doubles as a resume-grade, AI-assisted
full-stack project. We will run it like a real software project (mirroring your
office workflow) so you also *learn the SDLC* while building.

**Key working principle:** Athena does **not** generate content or quizzes. You
author content (markdown, often produced with AI) and quizzes (in a fixed JSON
format Athena defines). Athena is the **organizer, reader, importer, and
grader** — a clean, predictable system rather than a magic black box. Everything
is **custom per user**: each logged-in user manages their own subjects, content,
and quizzes.

### Mapping to your office process (so the stages feel familiar)

| Office artifact | Here it becomes | Who plays it |
|---|---|---|
| BRD (Business Requirement Doc) | Section 2 of this plan | You (Business) |
| Feasibility analysis | Section 3 (tech choices) | You (BSA/Architect) |
| BSA / functional design | Sections 4–5 (data model, APIs, schema) | You |
| PL / scheduling | Section 6 (phased roadmap = sprints) | You |
| Maker | Writing the code each phase | You |
| Checker | The self-review checklist per phase | You |

Throughout the build I'll call out **"📚 Teaching note"** so you know *which
SDLC stage* and *which engineering concept* each step represents.

---

## 2. BRD — what the system must do

**Goal:** one place to store, organize, read, and self-test on study material —
all content and quizzes authored by you and imported in.

### Core entities (the mental model)
```
Subject  →  Topic  →  ContentItem  (kind = Chapter | Notes | Info | Lesson | ...)
                  →  Quiz  (imported from JSON)  →  Question  →  Option(s)
                  →  Flashcard (front / back)
```

### MVP functional requirements (v1 — what we commit to)
- **FR-1 Accounts:** register, log in, log out (multi-user; each user's data is
  their own).
- **FR-2 Organize (easy CRUD):** quickly create/edit/delete Subjects, Topics,
  and content items. Adding a new subject/chapter/quiz must be a couple of clicks.
- **FR-3 Content upload:** paste or upload **markdown text** (HTML also accepted).
  Each content item gets a **kind/label** the user chooses — *Chapter, Notes,
  Info, Lesson,* or any custom label — so the same upload mechanism serves all of
  them. App renders markdown/HTML for reading.
- **FR-4 Browse/read:** navigate Subject → Topic → content item and read it.
- **FR-5 Quiz import (no generation):** user **imports a quiz as JSON** in
  Athena's defined schema (questions + options + correct answers + optional
  explanations). Athena validates and stores it. *No auto-generate feature.*
- **FR-6 Take quiz + report:** take an imported quiz; at the end Athena produces
  a **report** — score %, correct/total, and a per-question breakdown (your
  answer vs correct answer + explanation).
- **FR-7 Flashcards:** create flashcards under a topic (manual or simple
  JSON/CSV import); flip-to-reveal study mode.

### Explicitly out of scope for v1 (parked for v2)
AI generation of any kind, progress tracking %, notes/highlights on content,
image/file uploads to S3, sharing between users, rich-text WYSIWYG editor,
storing historical quiz attempts. *(Cut to keep v1 shippable.)*

### Non-functional requirements
- Clean, readable, conventionally-structured code (no clever tricks).
- Only essential libraries.
- Runs identically in **local** and **AWS** via Spring profiles.
- Secrets never committed to Git (env vars only).

---

## 3. Feasibility & technology choices

> 📚 *Teaching note — this is the "feasibility + architecture" stage. We pick
> boring, industry-standard, well-documented tools so help is easy to find.*

| Layer | Choice | Why (kept simple) |
|---|---|---|
| Language/Runtime | **Java 21 (LTS)** | Current long-term-support version |
| Backend framework | **Spring Boot 3.x** | Industry standard; auto-config |
| Build tool | **Maven** | Most common, beginner-friendly, lots of docs |
| Boilerplate reduction | **Lombok** | You've used it before; cuts getter/setter noise |
| Database | **PostgreSQL** | Free, runs locally + on AWS RDS, standard SQL |
| Data access | **Spring Data JPA (Hibernate)** | Clean entity mapping, no hand SQL |
| JSON parsing | **Jackson** (Spring default) | Parse/validate imported quiz JSON |
| Auth | **Spring Security + JWT** | Stateless, fits a separate React app |
| Frontend | **React + Vite** | Fast, modern, the standard SPA setup |
| Routing | **React Router** | Standard client-side routing |
| HTTP client | **Axios** | Simple REST calls |
| Markdown render | **react-markdown** | The one "content" library we genuinely need |
| Cloud | **AWS** | Reinforces your AWS cert |
| CI/CD | **GitHub Actions** | Free, integrates with daily pushes |

**Deliberately NOT using:** MapStruct, Redux/MobX, Tailwind/MUI, GraphQL,
microservices, Docker-in-prod. They'd add noise without teaching value at this
stage. (Plain CSS, plain React state, a layered monolith.)

### Storage decision (you gave me freedom)
Content (markdown/HTML) is stored as a **TEXT column in PostgreSQL** with a
`contentType` flag (`MARKDOWN` | `HTML`) and a free-text `kind` label. Imported
quizzes are parsed from JSON and stored as normal relational rows (Quiz →
Question → Option). This avoids juggling files across two environments. Image
uploads to **S3** are a v2 concern.

---

## 4. Architecture & environments

```
┌─────────────┐     REST/JSON      ┌──────────────────┐      JPA      ┌────────────┐
│  React (Vite)│  ───────────────►  │  Spring Boot API │  ──────────►  │ PostgreSQL │
│   browser    │  ◄───────────────  │ (controllers/svc)│  ◄──────────  │            │
└─────────────┘   JWT in header     └──────────────────┘               └────────────┘

LOCAL env:   Vite dev server (5173)  +  Spring Boot (8080)  +  local Postgres (5432)
AWS env:     React build served by Spring Boot (1 JAR)      +  RDS Postgres
             (one deployable keeps cost/complexity low; React stays a separate
              project in dev and is bundled at build time for prod)
```

**Spring profiles:** `application-local.yml` and `application-prod.yml`; DB
credentials and JWT secret come from **environment variables** in prod.

---

## 5. Data model + quiz import schema

### Entities (first cut)

| Entity | Key fields |
|---|---|
| `User` | id, name, email (unique), passwordHash, role |
| `Subject` | id, title, description, ownerUserId |
| `Topic` | id, subjectId, title, orderIndex |
| `ContentItem` | id, topicId, title, **kind** (label), contentType (MARKDOWN/HTML), content (TEXT), orderIndex |
| `Quiz` | id, topicId, title |
| `Question` | id, quizId, text, type (SINGLE/MULTIPLE/TRUE_FALSE), explanation |
| `Option` | id, questionId, text, isCorrect |
| `Flashcard` | id, topicId, front, back |

### Quiz import format (the fixed schema you'll author against)
You generate this JSON with AI elsewhere, then import it into a topic. Athena
validates it on upload and rejects malformed files with a clear message.

```json
{
  "title": "Spring Boot Basics — Chapter 3",
  "questions": [
    {
      "text": "Which annotation marks a Spring REST controller?",
      "type": "single",                         // single | multiple | true_false
      "options": [
        { "text": "@Service",        "correct": false },
        { "text": "@RestController", "correct": true  },
        { "text": "@Entity",         "correct": false }
      ],
      "explanation": "@RestController = @Controller + @ResponseBody."
    }
  ]
}
```

### End-of-quiz report (FR-6)
After submitting, Athena shows:
- **Score:** e.g. `7 / 10 (70%)`
- **Per-question breakdown:** question text, your answer, correct answer,
  correct/incorrect marker, and the explanation.
*(v1 just displays the report; persisting attempt history is v2.)*

**Sample REST endpoints** (one consistent pattern):
`POST /api/auth/register`, `POST /api/auth/login`,
`GET/POST /api/subjects`, `GET/PUT/DELETE /api/subjects/{id}`,
`GET/POST /api/topics?subjectId=`, `…/api/content-items`,
`POST /api/quizzes/import` (upload JSON), `GET /api/quizzes/{id}`,
`POST /api/quizzes/{id}/grade` (submit answers → report).

---

## 6. Phased roadmap (your sprints)

Each phase = one short sprint. Pattern every phase: **Maker** (build) →
**Checker** (run the self-review checklist) → **push to GitHub**.
Branch per phase (`feature/phaseN-...`), merge to `main` when the checklist passes.

### Phase 0 — Requirements ✅ (this document)
> 📚 *Requirement gathering & sign-off. You are signing off on this BRD now.*

### Phase 1 — Project skeleton & "walking skeleton"
- Create GitHub repo; folder layout: `backend/` (Spring Boot) + `frontend/` (Vite).
- Spring Boot app boots; one `GET /api/health` endpoint.
- React app loads and calls `/api/health` successfully (CORS configured).
- Local Postgres connected; profiles wired.
- **Checker:** both apps run locally; health check is green end-to-end.
> 📚 *"Walking skeleton" — thinnest end-to-end slice proving the stack connects.*

### Phase 2 — Data model & persistence
- JPA entities (with Lombok) + repositories for all Section-5 entities.
- DB schema auto-created; seed a sample Subject/Topic/ContentItem.
- **Checker:** rows visible in Postgres; repository tests pass.
> 📚 *Design → persistence layer. ORM mapping, relationships.*

### Phase 3 — Authentication
- Spring Security + JWT; register/login endpoints; protect `/api/**`.
- React login/register pages; token stored and sent on each request.
- **Checker:** unauthenticated calls rejected; logged-in flow works; each user
  sees only their own data.
> 📚 *Cross-cutting concern: security, stateless auth, per-user data scoping.*

### Phase 4 — Content CRUD + reader (core MVP)
- Backend easy CRUD for Subject/Topic/ContentItem; markdown/HTML upload with a
  user-chosen `kind` label.
- React: sidebar tree (Subject→Topic→item), reader (react-markdown / HTML),
  quick create/edit forms, "paste markdown" upload box.
- **Migrate a few of your existing `.md`/`.html` notes in** to prove it works.
- **Checker:** you can add (in a couple clicks), read, edit, delete real material.
> 📚 *The vertical feature slice — UI ↔ API ↔ DB for one capability.*

### Phase 5 — Quiz import, grading & flashcards
- Backend: `POST /api/quizzes/import` parses + validates the JSON schema and
  stores Quiz/Question/Option; `POST /.../grade` returns the report; flashcard CRUD.
- React: import-JSON screen (with validation errors shown), quiz-taking screen,
  end-of-quiz **report** view; flashcard flip mode.
- **Checker:** import a real AI-authored quiz JSON, take it, get a correct score
  and a clear per-question report; flip flashcards.

### Phase 6 — AWS deployment + CI/CD
- Build React into Spring Boot static resources → single runnable JAR.
- Provision RDS Postgres; deploy JAR (Elastic Beanstalk or EC2).
- GitHub Actions: build + test on every push (deploy step optional/manual first).
- **Checker:** app reachable on an AWS URL; `prod` profile uses RDS via env vars.
> 📚 *Release/deployment + CI. Config-as-environment, secrets management.*

### GitHub daily-push workflow
`main` = always deployable. Work on `feature/...` branches, open a PR to `main`
(you are maker on the branch, checker on the PR), merge when green. Commit daily.

---

## 7. Proposed repository layout
```
athena/
├── README.md
├── docs/                      # this BRD, data model, quiz-schema, decisions log
├── backend/                   # Spring Boot (Maven)
│   ├── pom.xml
│   └── src/main/java/com/athena/
│       ├── config/  security/  controller/  service/
│       ├── repository/  model/  dto/  exception/
│   └── src/main/resources/  (application*.yml)
└── frontend/                  # React (Vite)
    └── src/  (pages/ components/ api/ App.jsx)
```

---

## 8. Verification (how we'll know each phase works)
- **Local end-to-end:** start Postgres → run Spring Boot (`mvn spring-boot:run`)
  → run React (`npm run dev`) → exercise the feature in the browser.
- **Backend tests:** repository + a few service/controller tests per phase
  (including a quiz-JSON parse/validation test in Phase 5).
- **Cloud (Phase 6):** hit the AWS URL; confirm `prod` profile + RDS via env vars;
  confirm GitHub Actions build passes on push.

---

## 9. What I need from you before we start building
1. Confirm you can install locally: **JDK 21, Maven, Node.js, PostgreSQL, Git**
   (I'll guide each install on Windows when we hit Phase 1).
2. Tell me if you already have a **GitHub account / empty repo** to push to.

Once approved, we start **Phase 1 (project skeleton)** and I'll teach as we go.
