# Canvas / Agent Catch-Up Notes — CST-339

Instructor working notes for Cursor (and future lab forks). **Not a student handout.**  
Do not confuse this file with the course `README.md`. Prefer updating this file over the student README when recording track-specific or instructor-only context.

---

## Tracks (critical)

The course conceptually has two tracks:

| Track | Scope | Delivery style |
| --- | --- | --- |
| **Tutorial lab track** | Often **Album-only** CRUD (narrower API surface) | Step-by-step lab writeups / tutorials |
| **Milestone track** | CRUD across Chinook-style entities | **User stories**, no tutorial narrative |

**This repo is Milestone-track code only because a separate fork was not created** when Lab 5 was started from Lab 4—not because this tree is meant to serve both tracks. Treat it as milestone/group codebase. Do not assume tutorial students clone this full-entity tree.

**Do not modify the student `README.md` to explain milestone-vs-tutorial scope** — that confuses students if README text is reused on the tutorial track.

When writing shared security wording, prefer `/api/**` and “a representative API resource” so the same policy can apply on an Album-only tutorial fork later.

### Milestone / group workflow (planned pattern)

- Milestones are written as **user stories** (acceptance-focused), **without** a tutorial walkthrough.
- Work is **group work**.
- Expect a **multi-branch repository**, likely **one branch per user story** (then PR/merge), not a single shared long-lived branch for all stories.
- Instructor grades from GitHub history / PRs; groups should keep story branches small and reviewable.

---

## Lab 5 — Spring Security (current focus)

### Source of truth for students

- `CST-339-Lab5-Spring-Security.md` — full 12-branch lab guide.
- Ignore / do not regenerate PDF from the guide unless the instructor asks (`CST-339-Lab5-Spring-Security.pdf` was removed as unused).

### Starter baseline

- Lab 5 starts from **Lab 4 level**: Thymeleaf register / **hand-rolled login** / change-password / admin, PostgreSQL `users` table, **no Spring Security**.
- Commit `fcd7ea9` restored that baseline on GitHub after an early Security push was walked back.

### Roles and authorities (decided)

- Database / domain roles: **`USER`** and **`ADMIN`** (Lab 4 convention — keep it).
- **Do not** store or require `ROLE_USER` / `ROLE_ADMIN` in the database.
- Grant Spring authorities as the **exact** stored values.
- Authorize with **`hasAuthority("ADMIN")`** / **`hasAuthority("USER")`**, not `hasRole(...)` (avoids the `ROLE_` prefix convention).

### Role Authorization Policy (finished Lab 5 target)

| Authority | `/api/**` GET | `/api/**` POST, PUT, DELETE | Swagger UI / OpenAPI | Thymeleaf `/admin/**` |
| --- | --- | --- | --- | --- |
| Anonymous | Denied | Denied | Denied | Denied |
| `USER` | Allowed | Denied (403) | Allowed (writes still 403) | Denied |
| `ADMIN` | Allowed | Allowed | Allowed | Allowed |

- Swagger requires an **authenticated** user.
- A `USER` can open Swagger and run GETs; write try-outs must fail.
- Full API/Swagger matrix is **Branch 12**; earlier branches must not jump ahead.
- Branch 4 may temporarily leave `/api/**` and Swagger open while teaching page authentication.

### Other Lab 5 design decisions

- **No in-memory users** — PostgreSQL / `UserRepository` only.
- **Keep Lab 4 Thymeleaf login page**; wire it into Spring Security `formLogin`. Do **not** use Spring’s default login page.
- Branch 1: add Security + open `permitAll` filter chain (otherwise Boot shows default login + generated password). CSRF disabled temporarily so Lab 4 forms without tokens still POST.
- BCrypt starts at **Branch 9**; seed hash migration **Branch 10**. Introducing BCrypt earlier breaks Lab 4 plaintext passwords.
- Self-registration always assigns **`USER`** (Branch 11).
- Git workflow: each branch → commit → push → PR → **merge to main** → checkout main → pull → next branch.
- Instructor is added as GitHub collaborator; grade by ordered PR history.

### Branch map (12 PRs)

1. Open Security filter chain (`permitAll`)
2. DB `UserDetailsService` (authorities = `USER`/`ADMIN`)
3. Wire Thymeleaf login into `formLogin` (remove hand-rolled POST compare)
4. Public vs authenticated pages
5. `/admin/**` → `hasAuthority("ADMIN")`
6. Logout + auth-aware navbar (Thymeleaf Security dialect)
7. Forced password-change success handler
8. Change password via authenticated `Principal`
9. BCrypt on register / change-password
10. Seed hashed admin + remove NoOp
11. Harden registration (no self-ADMIN)
12. API method rules + Swagger auth + security tests

### Lab 5 implementation status (as of Branch 4 in progress)

- Branches 1–3 merged to `main`.
- Branch 4: `feature/lab5-pr04-protect-pages` — public matchers vs `authenticated()`; API/Swagger still permitAll until Branch 12; `/admin/**` any authenticated user until Branch 5.
- Next after merge: Branch 5 (`hasAuthority("ADMIN")` for `/admin/**`).

### Key paths

- Security: `src/main/java/com/sparkco/lab2_api/features/user/SecurityConfig.java`
- Users: `.../features/user/` (entity, repo, service, login/register/admin controllers, Thymeleaf templates)
- Guide: `CST-339-Lab5-Spring-Security.md`
- Package/artifact naming: **keep Java package `com.sparkco.lab2_api`** (intentional — do not rename packages). Surface labels (navbar, index, main application class) may say Lab 5; Maven `artifactId` / `spring.application.name` may still say `lab2-api` as leftover debt. Do not churn the package tree for cosmetics.

---

## Lab 6 — Planned (future fork)

Lab 6 should be a **separate fork/repo** (correct the missing-fork situation). When that workspace opens, copy or re-add this file so the agent can catch up.

### Expected Lab 6 themes

- API **paging**
- **Filtering**
- **Multiple table joins** (and related query/DTO shaping)

### Track split for Lab 6

| Track | Entity scope | How it’s assigned |
| --- | --- | --- |
| Tutorial | Paging / filtering / joins on **Albums** (album-related joins) | Tutorial lab writeup |
| Milestone | Same patterns across **all** entities that already have CRUD | **User stories**, group work, **branch per user story** |

Lab 5 security should already protect `/api/**` by method + role before Lab 6 enrichment. Assume Lab 5 authz unless the new fork’s starter says otherwise.

### Catch-up checklist when opening the Lab 6 fork

1. Confirm the clone is **tutorial** (Album-focused) or **milestone** (all entities + user stories).
2. If milestone: expect **group** collaboration and **one Git branch per user story** merging via PRs.
3. Confirm Lab 5 security is present: `hasAuthority`, USER GET vs ADMIN writes, Swagger authenticated.
4. Do **not** rewrite the student README for the other track.
5. Re-read this file (and Lab 5 security guide if carried forward) before implementing.

---

## Instructor prefs (Cursor)

- Designer role; prefers working directly in code.
- Lab guides in Markdown are preferred over PDF generation.
- Commit/push when asked; merge-then-pull-main before the next lab branch.
- Avoid in-memory security shortcuts; use the real PostgreSQL users table.
- Keep student-facing README stable; put instructor/track notes here instead.
- Milestones = user stories + group multi-branch workflow; labs = tutorial writeups.

---

## Repo remotes (Lab 5)

- Origin example: `https://github.com/ru-sparks/cst339-lab5-api.git`
- Update this section if Lab 6 fork URL differs.
