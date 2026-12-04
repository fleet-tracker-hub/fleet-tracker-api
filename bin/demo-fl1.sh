#!/usr/bin/env bash
# FL-1 acceptance demo against a running fleet-tracker-backend (default http://localhost:18080).
set -euo pipefail

BASE_URL="${BASE_URL:-http://localhost:18080}"
MANAGER="00000000-0000-4000-a000-000000000001"
AVERY="00000000-0000-4000-a000-000000000002"
JORDAN="00000000-0000-4000-a000-000000000003"
SHIPMENT="PL-1042"
VEHICLE="veh_van_18"

auth() { echo "Authorization: Bearer $1"; }

echo "== health =="
curl -sS "$BASE_URL/v1/health"
echo

echo "== unassigned queue =="
curl -sS "$BASE_URL/v1/shipments?status=unassigned" -H "$(auth "$MANAGER")"
echo

echo "== manager assigns Avery + Van 18 =="
curl -sS -X POST "$BASE_URL/v1/shipments/$SHIPMENT/assignment" \
  -H "$(auth "$MANAGER")" \
  -H "Content-Type: application/json" \
  -d "{\"driverId\":\"$AVERY\",\"vehicleId\":\"$VEHICLE\",\"notes\":\"Customer prefers rear alley\"}"
echo

echo "== Avery (assigned) GET shipment — expect 200 =="
curl -sS -o /tmp/fl1-avery-get.json -w "HTTP %{http_code}\n" \
  "$BASE_URL/v1/shipments/$SHIPMENT" \
  -H "$(auth "$AVERY")"
cat /tmp/fl1-avery-get.json
echo

echo "== Jordan (same role, not assigned) GET shipment — expect 403 =="
curl -sS -o /tmp/fl1-jordan-get.json -w "HTTP %{http_code}\n" \
  "$BASE_URL/v1/shipments/$SHIPMENT" \
  -H "$(auth "$JORDAN")"
cat /tmp/fl1-jordan-get.json
echo

echo "== Jordan en-route — expect 403 =="
curl -sS -o /tmp/fl1-jordan-enroute.json -w "HTTP %{http_code}\n" \
  -X POST "$BASE_URL/v1/shipments/$SHIPMENT/delivery-actions/en-route" \
  -H "$(auth "$JORDAN")"
cat /tmp/fl1-jordan-enroute.json
echo

echo "== Avery en-route — expect 200 =="
curl -sS -o /tmp/fl1-avery-enroute.json -w "HTTP %{http_code}\n" \
  -X POST "$BASE_URL/v1/shipments/$SHIPMENT/delivery-actions/en-route" \
  -H "$(auth "$AVERY")"
cat /tmp/fl1-avery-enroute.json
echo

echo "== Avery driver queue =="
curl -sS "$BASE_URL/v1/drivers/me/queue" -H "$(auth "$AVERY")"
echo

python3 - <<'PY'
import json
jordan=json.load(open("/tmp/fl1-jordan-get.json"))
assert jordan["status"]==403, jordan
assert jordan["reasonCode"]=="NOT_ASSIGNED_DRIVER", jordan
assert jordan["callerRoles"]==["driver"], jordan
avery=json.load(open("/tmp/fl1-avery-enroute.json"))
assert avery["status"]=="en_route", avery
print("FL-1 acceptance checks passed.")
PY
