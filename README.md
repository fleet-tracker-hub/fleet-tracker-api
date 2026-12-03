# fleet-tracker-api

Backend API for Fleet Tracker Hub.

- **Java 25**
- **Maven**
- **Spring Boot 4.2.0**

FL-1: Peach Line Dispatch — list unassigned/assigned shipments, available drivers/vehicles, assign (`driverId` + `vehicleId`), driver queue. A second driver cannot retrieve or update a shipment by id (`403 NOT_ASSIGNED_DRIVER`).

Staff statuses: `unassigned` | `assigned` | `en_route`. Shipment ids: `PL-1042`, …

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

FL-1 contract: `src/main/openapi/openapi.yaml` (canonical also in `fleet-tracker-platform/contracts/fleet-api/openapi.yaml`).

`mvn generate-sources` / `mvn test` runs `openapi-generator-maven-plugin` → interfaces under `hub.fleettracker.shipment.generated.openapi`.

## Test

```bash
mvn test
```

## Platform checkout

From `fleet-tracker-platform`:

```bash
./bin/update-source.sh backend
# → source/backend
```

Contract source of truth: `fleet-tracker-platform/contracts/fleet-api/`.
