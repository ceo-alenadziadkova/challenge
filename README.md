# Hotel Search

Challenge completed by Alena Dziadkova for the RIU Java Backend Developer role.

Spring Boot service that accepts hotel availability searches, publishes them to Kafka, and counts how many identical searches have been persisted.

Stack: Java 21, Spring Boot 4.2.1, Spring Kafka, Oracle Free 23ai, Flyway, springdoc-openapi 3.3.1.


## Startup

```bash
docker compose up --build
```
Oracle takes 1–2 minutes to become healthy. Compose waits for that healthcheck before starting the application.

When `app` is running:

- API: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI: http://localhost:8080/v3/api-docs

To stop:

```bash
docker compose down
```

## Endpoints

`POST /search`

```bash
curl -s -X POST http://localhost:8080/search \
  -H 'Content-Type: application/json' \
  -d '{"hotelId":"1234aBc","checkIn":"29/12/2023","checkOut":"31/12/2023","ages":[30,29,1,3]}'
```

Response `200 OK`:

```json
{ "searchId": "3f1c0b8e-6a21-4d2f-9c3a-1b7e5d9a0c44" }
```

This `searchId` is only an example. Each `POST /search` returns a different id.

Replace the example `searchId` with the value returned by `POST /search`. 
The search is published to Kafka first and written to Oracle by the consumer, so persistence is asynchronous. If `GET /count` is called immediately, it can return `404` until that write finishes. Retry after a short wait.

`GET /count?searchId=...`

```bash
curl -s 'http://localhost:8080/count?searchId=3f1c0b8e-6a21-4d2f-9c3a-1b7e5d9a0c44'
```

Response `200 OK`:

```json
{
  "searchId": "3f1c0b8e-6a21-4d2f-9c3a-1b7e5d9a0c44",
  "search": {
    "hotelId": "1234aBc",
    "checkIn": "29/12/2023",
    "checkOut": "31/12/2023",
    "ages": [30, 29, 1, 3]
  },
  "count": 1
}
```

More examples are in `requests.http`.

## Tests and coverage

Without local Java or Maven:

```bash
docker compose --profile test run --rm tests
```

The JaCoCo report is written to `target/site/jacoco/index.html`. 
The `jacoco-maven-plugin` fails `verify` if LINE, BRANCH, INSTRUCTION, or METHOD coverage drops below 80%.

After `mvn verify`, JaCoCo reports 100% instruction coverage, 100% line coverage, 100% method coverage, and 100% branch coverage.


## Decisions and Assumptions

### Assumptions

- `hotelId` is case-sensitive, so `1234aBc` is not equal to `1234abc`.
- `hotelId` is limited to 64 characters, each age is between 0 and 120, and a search has at most 128 ages.
- Stay dates may be in the past. The service records the search as received and only requires that check-in is strictly before check-out. The assignment example itself uses `29/12/2023`.

### Decisions

- The assignment says that the order of `ages` affects the count. The example response reorders them, so that example is treated as a typo and the API returns the same order that was received. `[30,29,1,3]` and `[3,29,30,1]` are different searches.
- `searchId` is a random UUID generated in memory without querying the database. It is at most 36 characters.
- The count compares `hotelId`, `checkIn`, `checkOut`, and `ages` and uses `COUNT(*)` in Oracle. Ages are stored as text `30,29,1,3` to preserve order. A composite index on those four columns covers the count query.
- An unknown `searchId` responds with `404`. If it is missing or blank, the response is `400`.
- Unknown JSON fields are rejected with `400`.
- API dates use `dd/MM/yyyy`.
- The consumer is idempotent. `search_id` is the primary key, and a redelivery does not create another row.
- If Oracle is unavailable, `POST /search` still responds with `200` because the message is already in Kafka. The consumer retries with exponential backoff for up to 10 minutes, then the message ends up in `hotel_availability_searches.DLT`. `GET /count` responds with `503` after the 5 second connection timeout.
- The assignment asks for Spring 3+ and recent versions. I used Spring Boot 4.2.1 where Kafka JSON serialization uses `JacksonJsonSerializer` (Jackson 3).
