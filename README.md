# BFHL Java SQL Solver (Spring Boot)

Implements the Qualifier 1 (JAVA) assignment:

- On startup, POST to `generateWebhook` to get `webhook` and `accessToken`.
- Determine your question using the last two digits of `regNo` (odd -> Q1, even -> Q2).
- Load your **final SQL** from `/src/main/resources/sql/question1.sql` or `/src/main/resources/sql/question2.sql`.
- Submit JSON `{ "finalQuery": "<YOUR_SQL>" }` to the returned `webhook` with `Authorization: Bearer <accessToken>`.

## Quick Start

```bash
# 1) Set your details in src/main/resources/application.yml (name, regNo, email)
# 2) Put your *final* SQL answers into:
#       src/main/resources/sql/question1.sql  (for odd regNo last-two-digits)
#       src/main/resources/sql/question2.sql  (for even regNo last-two-digits)
# 3) Build
mvn -q -e -DskipTests package

# 4) Run
java -jar target/bfhl-java-sql-solver-1.0.0.jar
```

## Notes

- No controller or web endpoint triggers the flow; it runs on startup via `CommandLineRunner`.
- Uses `RestTemplate` and standard Jackson for JSON.
- Stores a local copy of the API responses and the submission payload under `target/run-artifacts/` for auditing.

## Where to put SQL?

Place your **final SQL query only** (single line or multi-line) inside the appropriate file:

- `src/main/resources/sql/question1.sql`
- `src/main/resources/sql/question2.sql`

The app will automatically pick the correct file based on odd/even of your `regNo`'s last two digits.
