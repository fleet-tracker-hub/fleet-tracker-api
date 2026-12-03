# fleet-tracker-api

Backend API for Fleet Tracker Hub.

- **Java 25**
- **Maven**
- **Spring Boot 4.2.0**

FL-1: shipment assignment and driver queue. A second driver cannot retrieve or update a shipment by id (`403 NOT_ASSIGNED_DRIVER`).

## Run

```bash
./bin/run.sh
# http://localhost:18080
```

## Demo (FL-1)

```bash
./bin/demo-fl1.sh
```

Local auth: `Authorization: Bearer <user-uuid>` (FusionAuth persona ids). See `bin/demo-fl1.sh`.

## Test

```bash
mvn test
```

## Platform checkout

From `fleet-tracker-platform`:

```bash
./bin/update-source.sh api
# → source/api
```
