# DevConnect — Group C

## Local setup
Requirements: Java 17+ and PostgreSQL.

1. Create database `devconnectc` and a local PostgreSQL user (or choose your own).
2. Set environment variables before starting:
   - `DB_URL=jdbc:postgresql://localhost:5432/devconnectc`
   - `DB_USERNAME=your_local_db_user`
   - `DB_PASSWORD=your_local_db_password`
3. Run on Windows: `mvnw.cmd spring-boot:run`; macOS/Linux: `./mvnw spring-boot:run`.

The repository intentionally contains no database password. The starter previously included a plaintext password; rotate that credential if it was ever used/shared.

## API

All endpoints use JSON.

### Developer — `/api/v1/developers`
- `POST /` — create. Fields: `name`, `email`, `phoneNumber`, `bio`, optional `city`, `yearsOfExperience`, `githubUrl`, `linkedInUrl`, `skills` (array of skill names).
- `GET /` — list all.
- `GET /{id}` — get one.
- `GET /search?skill=Java` — case-insensitive skill search.
- `PUT /{id}` — full replacement; same fields as create.
- `PATCH /{id}` — partial update; accepted fields are the same as create.

### Project — `/api/v1/projects`
- `POST /` — create. Fields: `projectTitle`, `projectDescription`, `skills` (string array), `ownerDeveloperId`, `gitHubUrl`.
- `GET /` — list all.
- `GET /{projectId}` — get one.
- `GET /search?skill=Java` — case-insensitive search in the project's skills collection.
- `GET /developer/{developerId}` — projects owned by the developer.
- `PUT /{projectId}` — full replacement; same fields as create.
- `PATCH /{projectId}` — partial update.

## DTO and update contract
Responses contain scalar fields and bounded relationship summaries only: developers expose skill names; projects expose owner ID/name. No JPA entities or nested entity graphs cross the controller boundary. IDs and creation timestamps are server-controlled.

For PATCH, omitted properties remain unchanged. Explicit `null` clears nullable fields (`city`, `yearsOfExperience`, `githubUrl`, `linkedInUrl` on Developer; `gitHubUrl` on Project). Explicit null for required fields (`name`, `email`, `phoneNumber`, `bio`, project title/description/owner) returns 400. Setting `skills` to null clears the skill list. Unknown JSON properties return 400.

Expected statuses: create 201; successful reads/updates 200; missing record 404; duplicate developer email/phone 409; malformed/invalid patch fields 400. A missing owner developer returns 404.

## Manual API verification checklist
- [ ] Create developer; save returned `id`.
- [ ] Get developer by ID and list developers.
- [ ] PUT developer with all fields; verify ID and creation timestamp remain server-controlled.
- [ ] PATCH only `city`; verify other fields remain unchanged.
- [ ] Search developers for an existing and a non-existing skill.
- [ ] Create project using the developer ID; save returned `projectId`.
- [ ] Get project by ID and list projects.
- [ ] PUT project; PATCH only `gitHubUrl`; verify untouched fields remain unchanged.
- [ ] Search projects for matching and nonmatching skills.
- [ ] List projects by developer ID; check unknown developer and project IDs.
- [ ] Attempt duplicate developer email and phone; expect 409.
- [ ] Restart the application and verify saved data remains in PostgreSQL.

No Postman collection is included yet; the checklist above is the equivalent request checklist. Run these checks against your own local PostgreSQL instance before submission.
