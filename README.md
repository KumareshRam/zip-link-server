# ZipLink URL Shortener

A REST API that stores destination URLs in MySQL, assigns each one a compact Base62 code, and redirects short links to their destinations. Redis is used as a cache when resolving links.

## Requirements

- Java 21
- MySQL
- Redis

## Run locally

Create a MySQL database named `url_shortener`, then start MySQL and Redis. The application uses the following defaults:

| Setting | Environment variable | Default |
| --- | --- | --- |
| MySQL JDBC URL | `DB_URL` | `jdbc:mysql://localhost:3306/url_shortener` |
| MySQL username | `DB_USERNAME` | `root` |
| MySQL password | `DB_PASSWORD` | empty |
| Redis host | `REDIS_HOST` | `localhost` |
| Redis port | `REDIS_PORT` | `6379` |

Set these environment variables if your local services use different credentials or addresses. Then run:

```bash
./mvnw spring-boot:run
```

The service listens on port `8090` by default.

## API

### Create a short URL

`POST /api/v1/urls`

Request:

```json
{
  "longUrl": "https://example.com/some/long/path"
}
```

`longUrl` must be an absolute HTTP or HTTPS URL. On success, the API returns `201 Created`, a `Location` header containing the short link, and a JSON response:

```json
{
  "shortCode": "1",
  "shortUrl": "http://localhost:8090/1"
}
```

Example with curl:

```bash
curl -i http://localhost:8090/api/v1/urls \
  -H 'Content-Type: application/json' \
  -d '{"longUrl":"https://example.com/some/long/path"}'
```

### Follow a short URL

`GET /{shortCode}` returns `302 Found` with a `Location` header pointing to the saved destination. For example:

```bash
curl -i http://localhost:8090/1
```

Unknown or invalid codes return `404 Not Found`. Invalid destination URLs return `400 Bad Request`.

## Configuration notes

URL records are stored in the MySQL `urls` table. Hibernate updates the schema on startup. Resolved URLs are cached in Redis for 24 hours; Redis lookup and write failures fall back to the database and do not prevent redirects.

## Tests

Run the JUnit test suite with:

```bash
./mvnw test
```

Generate the JaCoCo coverage report with:

```bash
./mvnw verify
```

The report is written to `target/site/jacoco/index.html`.
