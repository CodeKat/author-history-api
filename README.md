# Author History API

A Spring Boot service that returns an author's history, built from the HackerRank mock
[`article_users`](https://jsonmock.hackerrank.com/api/article_users) and
[`articles`](https://jsonmock.hackerrank.com/api/articles) APIs.

## Setup

You need JDK 17 or later, Maven 3.6.3 or later, and internet access. No credentials are needed.

```bash
git clone https://github.com/CodeKat/author-history-api.git
cd author-history-api
mvn test
mvn spring-boot:run
```

The tests don't call the live API. The service listens on port 8080. To use another port:

```bash
mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=9090
```

## Usage

`GET /api/authors/{username}/history`

```bash
curl http://localhost:8080/api/authors/WisNorCan/history
```

```json
["bayesian optimist", "Switch from Chrome to Firefox"]
```

| Case | Response |
|---|---|
| Known author | `200` with `about` first, then article titles in API order |
| `about` is null or empty | It is left out |
| `title` is null or empty | `story_title` is used instead |
| `title` and `story_title` are both null or empty | The article is skipped |
| Unknown author | `200` with `[]` |
| Articles API fails, times out or returns an unusable body | `502` with a problem-details body |

Useful authors to try: `coloneltcb` (two pages), `patricktomas` (title fallback),
`WisNorCan` (skipped article), `saintamh` (empty `about`).

## Code

| Class                     | Responsibility |
|---------------------------|---|
| `HackerrankClient`        | Calls the API and follows `total_pages` |
| `AuthorHistoryService`    | `getAuthorHistory(String author)`: the rules for what goes in the history |
| `AuthorHistoryController` | The endpoint, and mapping API failures to `502` |

The API address and timeouts are in `src/main/resources/application.properties`.

## AI tools used

GH Copilot - (Claude Opus 4.7) read the brief, wrote the code, tests and this README, and ran the tests
and the live API check, working from my instructions on the stack, the endpoint, the order of work and
the cases to test.

For the live check, the service's output was compared with a separate script applying the same rules.
It matched for all 15 authors in the live API on 2026-12-28. That script is not in this repository.

## Known limitations

- **Unknown authors look like authors with no history.** Both return `200` with `[]`, because the brief
  does not define a "not found" response.
- **All or nothing.** If any page fails, the whole request fails with `502`. There are no retries.
- **Pages are fetched one at a time, with no caching.** This is fine for the current data (two pages at
  most), but slow for an author with many pages.
- **No limit on history size.** The full history is held in memory and returned in one response.
- **Only null and empty values count as missing.** A title made only of spaces is kept.
- **`about` is returned as the API provides it, including any HTML.** Escape it before showing it on a page.
- **No authentication or rate limiting.**
