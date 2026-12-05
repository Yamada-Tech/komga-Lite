# Komga Lite 1.30.2

Lightweight fork of [Komga](https://github.com/gotson/komga) (baseline: upstream **1.30.2**), bundled with the embedded WebUI.

## About this fork

- **SQLite-only** — PostgreSQL support removed.
- **Trimmed UI and API surface**: page hashes, read history, transient books, book import, authentication activity, `/next` UI, and several series metadata fields (language / publisher / age rating / total count / links / alternate titles / sharing labels) have been removed.
- **Fork features**:
  - Branding: server `siteName` + `logoImage` (Settings UI included).
  - Public collections (`COLLECTION.PUBLIC`) and OPDS filtering.
  - `GET /api/v2/users/recent-reads` (admin) + user `lastLoginDate`.
  - `POST /api/v1/server/optimize-and-restart` (SQLite maintenance + self-restart; not for Docker).
  - Read-only **WebDAV** endpoint at `/webdav/*` (PROPFIND / GET / HEAD, Range + ETag support), disabled by default — enable it in **Server Settings** (`webdavEnabled`).
  - "Completed" (ENDED) corner badge on series thumbnails.
  - Mihon / tachiyomi extension compatibility stubs (`publisher`, `language`, etc. returned as empty defaults; `/api/v1/publishers` returns `[]`).
- **User-level content restrictions removed**: `USER.AGE_RESTRICTION` / `USER_SHARING` columns and tables are dropped on first start. Every user can access every library.
- **No external telemetry**: GitHub release/announcement fetching removed; actuator exposure reduced.
- **External outbound calls**: none by default.

## Migration from standard Komga — IMPORTANT

> **Do not overwrite an existing database.** This fork is NOT backward-compatible with a stock Komga database and vice versa.

1. **Back up first.** Stop Komga, then copy your entire config directory (including `database.sqlite`, `tasks.sqlite`, `sessions.sqlite` and their `-wal`/`-shm` files).
2. **Start with a fresh database.** Point `--komga.config-dir` at a new/empty directory, or delete the old `database.sqlite` / `tasks.sqlite` / `sessions.sqlite`. A database previously used by standard Komga contains schema this fork expects to be absent (and vice versa), and Flyway migrations will conflict.
3. **Re-scan your libraries** after starting with the fresh database. Metadata (libraries, series, books, read lists, collections) is NOT migrated — only re-scanning recreates it. Reading progress is not migrated either.
4. **Users**: existing user accounts are not migrated. Claim the server again on first start (first-run claim via `X-Komga-Email` / `X-Komga-Password` headers, or the WebUI).
5. **Reversing is not possible**: once this fork has run against a database, standard Komga cannot use it afterwards. Keep the backup from step 1 intact if you may roll back.
6. **Java requirement**: Java **25** or newer (classes are compiled for major 69). Java 21 will fail with `UnsupportedClassVersionError`.
7. **Docker**: not supported by this fork's `optimize-and-restart`; Docker images of standard Komga are not interchangeable with this jar.
8. **WebDAV is off by default.** After upgrading, enable it from Server Settings if you use it.

## Install

1. Download `komga-1.30.2.jar` from this release.
2. Stop the running Komga.
3. Replace the jar (or point your service at the new jar).
4. Start with a **fresh config directory** as described above, e.g.:
   ```
   java -jar komga-1.30.2.jar --komga.config-dir=<new-config-dir> --komga.database-location=<path-to-library-dir>
   ```
5. Verify in the log: `Successfully applied ... migrations` and `Started ApplicationKt`.

## Build

Built locally from source (no CI). WebUI is embedded. Source: this repository at tag [`1.30.2-lite`](https://github.com/Yamada-Tech/komga-Lite/tree/1.30.2-lite).

## License

MIT (same as upstream Komga). Credits to the upstream authors — this is a derivative work.