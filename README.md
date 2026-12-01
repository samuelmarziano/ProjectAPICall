# Project API Call

A Spring Boot REST API that returns public holidays from Nager.Date. The upstream API requires no credentials. This is a practice app to get me acclimated to Java and SpringBoot.

## Requirements

- Java 25 (LTS) or newer
- Apache Maven 3.6.3 or newer

## Run

From the project directory:

```powershell
mvn spring-boot:run
```

Request holidays by year and country code using `/api/holidays/{year}/{countryCode}`. For example:

- `http://localhost:8080/api/holidays/2026/US`
- `http://localhost:8080/api/holidays/2025/CA`

The app calls `https://date.nager.at/api/v3/PublicHolidays/{year}/{countryCode}` and returns its response as a JSON array, for example:

```json
[
  {
    "date": "2026-01-01",
    "localName": "New Year's Day",
    "name": "New Year's Day",
    "countryCode": "US",
    "fixed": false,
    "global": true,
    "counties": null,
    "launchYear": null,
    "types": ["Public"]
  }
]
```

## Error handling

- If Nager.Date is unreachable, the endpoint responds with `503 Service Unavailable`.
- If Nager.Date returns an HTTP error, or its response is empty or invalid, the endpoint responds with `502 Bad Gateway`.
- Application logs include the requested year and country code, plus the upstream status or exception details when available. Upstream response bodies are not logged.

## Test

```powershell
mvn test
```

The tests mock the upstream response, so they do not require an internet connection.
