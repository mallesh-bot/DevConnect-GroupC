# DevConnect API — Group C

Spring Boot 4 / Java 17 / Spring Data JPA / PostgreSQL. Developer and Project modules with DTOs at the API boundary.

## Setup
1. Create a PostgreSQL database and user (defaults match `application.properties`):
   ```sql
   CREATE USER devconnect_c WITH PASSWORD 'choose-a-password';
   CREATE DATABASE devconnectc OWNER devconnect_c;
   ```
2. Set the password in your environment (never committed). Optional overrides: `DB_URL`, `DB_USERNAME`.
   ```powershell
   $env:DB_PASSWORD = "choose-a-password"
   ```
3. Run: `./mvnw spring-boot:run` (tables are created by `ddl-auto=update`). API base: `http://localhost:8080/api/v1`.

## Endpoints
| Method | Path | Body | Success | Errors |
|---|---|---|---|---|
| POST | `/developers` | CreateDeveloperRequest | 201 DeveloperResponse | 409 duplicate email/phone, 400 invalid body |
| GET | `/developers` | – | 200 list (empty list if none) | |
| GET | `/developers/{id}` | – | 200 | 404 |
| PUT | `/developers/{id}` | ReplaceDeveloperRequest | 200 | 404, 409 |
| PATCH | `/developers/{id}` | PatchDeveloperRequest | 200 | 404, 409 |
| GET | `/developers/search?skill=` | – | 200 list (empty if no match) | |
| POST | `/projects` | CreateProjectRequest | 201 ProjectResponse | 404 unknown owner, 409 duplicate title for owner |
| GET | `/projects` | – | 200 list | |
| GET | `/projects/{id}` | – | 200 | 404 |
| PUT | `/projects/{id}` | ReplaceProjectRequest | 200 | 404, 409 |
| PATCH | `/projects/{id}` | PatchProjectRequest | 200 | 404, 409 |
| GET | `/projects/search?skill=` | – | 200 list (empty if no match) | |
| GET | `/projects/developer/{developerId}` | – | 200 list of projects the developer owns or is a member of | 404 unknown developer |

Skill searches are case-insensitive exact matches. Results use `DISTINCT`, so no duplicates.

## DTO contracts
**Developer** — request fields: `name`*, `email`*, `phoneNumber`* (`+91-9876543210` format), `bio`*, `yearsOfExperience`*, `city`, `githubUrl`, `linkedInUrl`, `skills` (list of names; unknown skills are created, duplicates ignored). (* = required for POST/PUT)
Response: `id, name, email, phoneNumber, bio, city, yearsOfExperience, githubUrl, linkedInUrl, skills[] (names), createdAt, updatedAt`.

**Project** — request fields: `projectTitle`*, `projectDescription`*, `ownerId`* (existing developer), `skills` (list of strings), `gitHubUrl`.
Response: `projectId, projectTitle, projectDescription, skills[], gitHubUrl, ownerId, ownerName, createdAt`.

IDs and timestamps are server-controlled and never accepted in requests. Related records appear as IDs/names only (no entity graphs).

**PUT** replaces every field: required fields must be present, optional fields that are omitted/null are cleared. **PATCH**: omitted fields **and explicit `null`** are both left unchanged (a PATCH cannot clear a field; use PUT). If `skills` is sent in PATCH it replaces the whole list.

Validation annotations are on the DTOs and enforced via `@Valid` (default Spring 400); there is no custom exception handler. Errors use Spring's default JSON error body.

## Submission checklist (all items checked)

**Environment / servers used**
- Application server: Spring Boot 4.1.2 with embedded Tomcat, Java 17 target (built and run on JDK 26), `http://localhost:8080`.
- Database server: PostgreSQL 16.4, a temporary local instance on port 5432 (schema created by Hibernate `ddl-auto=update`).
- Earlier smoke test only: H2 in PostgreSQL mode (file-backed), used before PostgreSQL was available.
- API client: the requests in `postman/DevConnect.postman_collection.json` were executed in order by a small script (an equivalent API client), not by the Postman desktop app. Import the same collection into Postman to repeat them.

**Setup**
- [x] Starter cloned from Group C, pushed to my own GitHub repository; layered packages and entity model retained
- [x] Application starts against PostgreSQL; no passwords committed (`DB_PASSWORD` environment variable)

**Developer module**
- [x] POST create (201) and GET by id
- [x] GET list
- [x] PUT full update; PATCH partial update (untouched fields unchanged, explicit `null` ignored)
- [x] Skill search: matching skill, non-matching skill (200 with `[]`), case-insensitive
- [x] Unknown id (404); duplicate email/phone (409)

**Project module**
- [x] POST create (201) and GET by id
- [x] GET list
- [x] PUT full update; PATCH partial update (untouched fields unchanged)
- [x] Skill search: matching and non-matching
- [x] Projects by developer id (owned or joined, no duplicates); unknown developer (404)
- [x] Unknown project id (404); unknown owner (404); duplicate title for the same owner (409)

**Persistence and contract**
- [x] Changes persisted in PostgreSQL and still present after restarting the application
- [x] Responses contain only DTO fields; no entities returned, no recursive relationships
- [x] Invalid request body returns 400 (Bean Validation on request DTOs)

**Not done (see Not done / limitations):** project-member endpoints, new automated tests, Project `techStack` unused.

## Checks performed
Ran the whole Postman collection (21 requests) against PostgreSQL 16 and the app started cleanly. Checked: create + get, list, PUT, PATCH, skill search match / no match / case-insensitive, projects by developer, unknown IDs (404), duplicate email/phone (409), duplicate project title for the owner (409), unknown owner (404), invalid body (400). Data was still there after restarting the app. The test database used the default `postgres` database and user rather than `devconnectc` / `devconnect_c`.

## Starter fixes
Starter did not compile / start, so: removed the in-memory stores, fixed the invalid derived method `findByEmailORPhoneNumber` and the skill JPQL, fixed `Developer.setSkills`, added `Skill` getters, and removed `Project.memberIds` (its `@CollectionTable` named `project_members` collided with the `ProjectMember` entity table). DB password moved out of `application.properties` into `DB_PASSWORD`.

## Not done / limitations
No project-member endpoints (members are only read for "projects by developer"); `techStack` on Project is unused (`skills` strings are used for project skill search). No unit/integration tests were added; the generated `contextLoads` test needs a live database.

## Postman
Import `postman/DevConnect.postman_collection.json` (run the requests in order on an empty database).
