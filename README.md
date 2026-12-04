# fleet-tracker-backend

Backend implementation for Fleet Tracker Hub (formerly `fleet-tracker-api`).

- **Java 25**
- **Maven**
- **Spring Boot 4.2.0**

Implements [`fleet-tracker-api-spec`](https://github.com/fleet-tracker-hub/fleet-tracker-api-spec) (OpenAPI-first). FL-1: Peach Line Dispatch — list/assign shipments, driver queue, `403 NOT_ASSIGNED_DRIVER` / `409 ALREADY_ASSIGNED`.

## Run

```bash
./bin/run.sh
# http://localhost:18080
```

## Demo (FL-1)

```bash
./bin/demo-fl1.sh
```

Local auth: `Authorization: Bearer <user-uuid>` (FusionAuth persona ids). Roles: `manager`, `driver`, `viewer`.

## OpenAPI

Canonical spec: **[fleet-tracker-api-spec](https://github.com/fleet-tracker-hub/fleet-tracker-api-spec)**.

From `fleet-tracker-platform`:

```bash
./bin/update-source.sh api-spec backend
# source/api-spec/openapi.yaml  ← used by codegen
# source/backend
```

`mvn generate-sources` / `mvn test` run `openapi-generator-maven-plugin` → `hub.fleettracker.shipment.generated.openapi`.

Default `openapi.spec.path` = `../api-spec/openapi.yaml` (platform sibling). If that file is missing, the `vendored-openapi` profile uses `src/main/openapi/openapi.yaml` (keep in sync with api-spec).

## Test

```bash
mvn test
```

## Platform checkout

```bash
./bin/update-source.sh api-spec backend
cd source/backend
```
