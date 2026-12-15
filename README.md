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

## Checks performed
Run against the app with a file-backed database (H2 in PostgreSQL mode, because Docker/PostgreSQL was not available on the dev machine at the time). Create + get, list, PUT, PATCH (untouched fields unchanged, `null` ignored), skill search match/no-match/case-insensitive, projects by developer, unknown IDs (404), duplicate email (409), duplicate project title for owner (409), unknown owner (404), invalid body (400), data still present after restarting the app. The JPQL/derived queries are standard JPA, but **re-run `postman/DevConnect.postman_collection.json` against PostgreSQL** before relying on it.

## Starter fixes
Starter did not compile / start, so: removed the in-memory stores, fixed the invalid derived method `findByEmailORPhoneNumber` and the skill JPQL, fixed `Developer.setSkills`, added `Skill` getters, and removed `Project.memberIds` (its `@CollectionTable` named `project_members` collided with the `ProjectMember` entity table). DB password moved out of `application.properties` into `DB_PASSWORD`.

## Not done / limitations
No project-member endpoints (members are only read for "projects by developer"); `techStack` on Project is unused (`skills` strings are used for project skill search). No unit/integration tests were added; the generated `contextLoads` test needs a live database.

## Postman
Import `postman/DevConnect.postman_collection.json` (run the requests in order on an empty database).
