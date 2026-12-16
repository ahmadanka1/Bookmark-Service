# Bookmark Service

A small HTTP service for saving bookmarks, built with Spring Boot. Each caller sees and changes only their own bookmarks.

## Requirements
- Java 21 (JDK)
- Maven is not needed separately. The project includes the Maven wrapper (`mvnw` / `mvnw.cmd`).
- Built with Spring Boot 4.2.0

## Run locally
```bash
git clone https://github.com/ahmadanka1/Bookmark-Service.git
cd Bookmark-Service

./mvnw spring-boot:run        # Mac / Linux / Git Bash
mvnw.cmd spring-boot:run      # Windows CMD / PowerShell
```
The service listens on **http://localhost:8080**. It has started when the log shows `Started BookmarkServiceApplication`.

Data is stored in an in-memory H2 database, so **all data is lost when the app stops**. No environment variables or other setup are needed.

## Identifying the caller
Every request must include an `X-User-Id` header, for example `X-User-Id: u1`. Bookmarks belong to that id. A request without the header returns `400` with `{"field":"X-User-Id","message":"required header is missing"}`.

## Endpoints

| Method | Path | Body | Success | Failures |
|---|---|---|---|---|
| POST | `/bookmarks` | `{"url": "https://..."}` | `201` created, `200` if it already existed (returns the existing bookmark) | `400` url missing, empty, not an http(s) URL, or longer than 2000 characters; `400` body missing or not valid JSON; `400` missing `X-User-Id` |
| GET | `/bookmarks` | none | `200` list of the caller's bookmarks (empty list if none) | `400` missing `X-User-Id` |
| GET | `/bookmarks/{id}` | none | `200` the bookmark | `404` no such bookmark for this caller; `400` id is not a number; `400` missing `X-User-Id` |
| DELETE | `/bookmarks/{id}` | none | `204` no content | `404` no such bookmark for this caller; `400` id is not a number; `400` missing `X-User-Id` |

Every `400` response has the same shape, naming the field at fault:
```json
{"field": "url", "message": "url must be a valid http(s) URL"}
```

No input should produce a `500`. Every malformed-input case above is handled by a central exception handler.

## How repeats are recognised
Two create requests are the same bookmark when they have the **same user id and the same URL** (after trimming whitespace). This is enforced by a **unique constraint on `(user_id, url)`** in the database.

When a repeat arrives, the service returns `200` with the existing bookmark instead of creating a second row. I chose `200` with the original rather than `409` because the caller's goal ("this bookmark should exist") is satisfied, so a retry after a timeout is harmless.

The service first looks the bookmark up and returns it if found. That check alone is not enough: two simultaneous identical requests could both see "not found" and both try to insert. The unique constraint is what guarantees one row, because the database rejects the second insert. The code catches that rejection and returns the row the first request created.

The same URL saved by a different user is a different bookmark.

## Example
First request creates the bookmark:
```bash
curl -i -X POST localhost:8080/bookmarks \
  -H "X-User-Id: demo" -H "Content-Type: application/json" \
  -d '{"url":"https://example.com"}'
```
Response: `201 Created`
```json
{"userId":"demo","url":"https://example.com","createdAt":"2026-12-16T16:47:27.946761Z","id":1}
```
Sending the identical request again returns `200 OK` with the same `id` (1), and no second row is created.

## Limits
What this service does not do, and what is known to be weak:
- **No real authentication.** `X-User-Id` is just a header, so anyone can claim to be any user. It separates users' data but does not prove who is calling.
- **Data is not persistent.** In-memory H2 database, so everything is lost on restart.
- **No pagination.** `GET /bookmarks` returns all of a user's bookmarks in one response.
- **URLs are not normalised.** `https://example.com` and `https://example.com/` (or `http://` vs `https://`) are stored as two different bookmarks. Only surrounding whitespace is trimmed.
- **Validation reports one error at a time.** If several fields were invalid, only the first is returned. Currently `url` is the only body field.
- **Another user's bookmark returns `404`, not `403`**, deliberately, so callers cannot learn that a bookmark id exists.
- **shell script included as test.sh.**