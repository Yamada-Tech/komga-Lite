# Komga Lite 1.30.3

Lightweight fork of [Komga](https://github.com/gotson/komga) (baseline: upstream **1.30.3**), bundled with the embedded WebUI.

## About this fork

- **SQLite-only** — PostgreSQL support removed.
- **Trimmed UI and API surface**: page hashes, read history, transient books, book import, authentication activity, `/next` UI, and several series metadata fields (language / publisher / age rating / total count / links / alternate titles / sharing labels) have been removed.
- **Fork features**:
  - Branding: server `siteName` + `logoImage` (Settings UI included).
  - Public collections (`COLLECTION.PUBLIC`) and OPDS filtering.
  - `GET /api/v2/users/recent-reads` (admin) + user `lastLoginDate`.
  - `POST /api/v1/server/optimize-and-restart` (SQLite maintenance + self-restart; not for Docker).
  - Read-only **WebDAV** endpoint at `/webdav/*` (PROPFIND / GET / HEAD, Range + ETag support), enabled by default — toggle it in **Server Settings** (`webdavEnabled`).
  - "Completed" (ENDED) corner badge on series thumbnails.
  - Mihon / tachiyomi extension compatibility stubs (`publisher`, `language`, etc. returned as empty defaults; `/api/v1/publishers` returns `[]`).
- **User-level content restrictions removed**: `USER.AGE_RESTRICTION` / `USER_SHARING` columns and tables are dropped on first start. Every user can access every library.
- **No external telemetry**: GitHub release/announcement fetching removed; actuator exposure reduced.
- **External outbound calls**: none by default.

## Upgrading from Komga Lite 1.30.2 — read this first

> **Back up your config directory before replacing the database.** The fork is wire-compatible with the previous Lite release, but this build stops using tables/rows that earlier builds wrote (e.g. the `NEXTUI_AS_DEFAULT` setting and other fork-cleaned entries), and first start runs the fork's cleanup migrations against your existing `database.sqlite`. Those rows are dropped, so a stock-Komga-style rollback afterwards needs the backup.

1. **Back up first.** Stop Komga, then copy your entire config directory (including `database.sqlite`, `tasks.sqlite`, `sessions.sqlite` and their `-wal`/`-shm` files).
2. Stop Komga, replace the jar, start it again on the same config directory.
3. Verify in the log: `Started ApplicationKt`.
4. If anything looks wrong, restore the backup from step 1 (and the previous jar) — that is the only rollback path.

## Migration from standard Komga — IMPORTANT

> **Do not overwrite an existing database.** This fork is NOT backward-compatible with a stock Komga database and vice versa.

1. **Back up first.** Stop Komga, then copy your entire config directory (including `database.sqlite`, `tasks.sqlite`, `sessions.sqlite` and their `-wal`/`-shm` files).
2. **Start with a fresh database.** Point `--komga.config-dir` at a new/empty directory, or delete the old `database.sqlite` / `tasks.sqlite` / `sessions.sqlite`. A database previously used by standard Komga contains schema this fork expects to be absent (and vice versa), and Flyway migrations will conflict.
3. **Re-scan your libraries** after starting with the fresh database. Metadata (libraries, series, books, read lists, collections) is NOT migrated — only re-scanning recreates it. Reading progress is not migrated either.
4. **Users**: existing user accounts are not migrated. Claim the server again on first start (first-run claim via `X-Komga-Email` / `X-Komga-Password` headers, or the WebUI).
5. **Reversing is not possible**: once this fork has run against a database, standard Komga cannot use it afterwards. Keep the backup from step 1 intact if you may roll back.
6. **Java requirement**: Java **25** or newer (classes are compiled for major 69). Java 21 will fail with `UnsupportedClassVersionError`.
7. **Docker**: not supported by this fork's `optimize-and-restart`; Docker images of standard Komga are not interchangeable with this jar.

## Install — Java server (`komga-1.30.3.jar`)

1. Download `komga-1.30.3.jar` from this release.
2. Stop the running Komga.
3. Replace the jar (or point your service at the new jar).
4. Start with the config directory described above, e.g.:
   ```
   java -jar komga-1.30.3.jar --komga.config-dir=<config-dir> --komga.database-location=<path-to-library-dir>
   ```
5. Verify in the log: `Successfully applied ... migrations` and `Started ApplicationKt`.

## Native variant (`komga-1.30.3_Native.jar`)

`komga-1.30.3_Native.jar` is the GraalVM Native Image executable for **Windows**, built with the `org.graalvm.buildtools.native` plugin (`:komga:nativeCompile`) under Oracle GraalVM JDK 25 (25.6.5.1). The generated executable is `komga.exe` (263,880,704 bytes), renamed to `komga-1.30.3_Native.jar` for this release asset.

It is **not** a Java jar: run it directly on Windows, **not** with `java -jar`. No JRE is required. The GraalVM native compile also writes companion DLLs in `komga/build/native/nativeCompile/`; keep them alongside the executable.

1. Download `komga-1.30.3_Native.jar` from this release.
2. Start it with the config directory described above, e.g.:
   ```
   komga-1.30.3_Native.jar --komga.config-dir=<config-dir> --komga.database-location=<path-to-library-dir>
   ```
3. Verify in the log: `Successfully applied ... migrations` and `Started ApplicationKt`.

## Go version — portable server (`Komga-Go_1.30.3-windows-amd64.zip`)

A second, **portable** server is attached to this release: `Komga-Go_1.30.3-windows-amd64.zip`. Same idea as the Java server (SQLite + REST API + static WebUI serving), written in Go, with **no JRE required** — one `komga-go.exe` plus its `public/` folder.

1. Download `Komga-Go_1.30.3-windows-amd64.zip` from this release and unpack it into any writable folder (`komga.db` is created in the working directory on first start).
2. Start it:
   ```
   komga-go.exe
   ```
   Defaults: listens on `:8080`, serves the static WebUI from `public/` (SPA history fallback included).
3. Open <http://localhost:8080/> in a browser.

Useful flags (see [`komga-go/main.go`](https://github.com/Yamada-Tech/komga-Lite/blob/1.30.3-lite/komga-go/main.go) and [`komga-go/README.md`](https://github.com/Yamada-Tech/komga-Lite/blob/1.30.3-lite/komga-go/README.md)):

| Flag | Default | Description |
|---|---|---|
| `-static-dir` | `public` | Directory with the static WebUI files |
| `-proxy` | *(none)* | Reverse-proxy non-`/api` requests to another Komga backend, e.g. `http://localhost:25600` |
| `-cors-origins` | `*` | Comma-separated list of allowed CORS origins |
| `-addr` | `:8080` | Listen address |

> The Go server uses its own `komga.db`; it is **not** a drop-in replacement for the Java server's config dir (no Flyway migration of an existing database).

## Build

Built locally from source (no CI). WebUI is embedded. Source: this repository at tag [`1.30.3-lite`](https://github.com/Yamada-Tech/komga-Lite/tree/1.30.3-lite).

## License

MIT (same as upstream Komga). Credits to the upstream authors — this is a derivative work.