#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
GATEWAY="${API_GATEWAY_URL:-http://localhost:8080}"

set -a
source "$REPO_ROOT/.env"
set +a

ADMIN_EMAIL="${ADMIN_SEED_EMAIL:-admin@sms.local}"
ADMIN_PASSWORD="${ADMIN_SEED_PASSWORD:-ChangeMe@123!}"
DEMO_PASSWORD="Password@123"

json_field() {
  node -e "const d=JSON.parse(require('fs').readFileSync(0,'utf8')); const k=process.argv[1]; console.log(k.split('.').reduce((o,p)=>o?.[p], d) ?? '');" "$1"
}

login_user() {
  local email="$1"
  local password="$2"
  curl -fsS -X POST "$GATEWAY/api/auth/login" \
    -H "Content-Type: application/json" \
    -d "{\"email\":\"$email\",\"password\":\"$password\"}"
}

echo "1. Logging in as seeded Admin ($ADMIN_EMAIL)..."
ADMIN_TOKEN=$(login_user "$ADMIN_EMAIL" "$ADMIN_PASSWORD" | json_field "accessToken")
if [[ -z "$ADMIN_TOKEN" ]]; then
  echo "ERROR: Admin login failed."
  exit 1
fi

echo "2. Ensuring CSE and ECE departments exist..."
DEPTS_JSON=$(curl -fsS "$GATEWAY/api/departments" -H "Authorization: Bearer $ADMIN_TOKEN")
CSE_ID=$(echo "$DEPTS_JSON" | node -e "const d=JSON.parse(require('fs').readFileSync(0,'utf8')); console.log(d.find(x=>x.code==='CSE')?.id ?? '');")
if [[ -z "$CSE_ID" ]]; then
  CSE_ID=$(curl -fsS -X POST "$GATEWAY/api/departments" \
    -H "Authorization: Bearer $ADMIN_TOKEN" \
    -H "Content-Type: application/json" \
    -d '{"code":"CSE","name":"Computer Science & Engineering"}' | json_field "id")
fi
ECE_ID=$(echo "$DEPTS_JSON" | node -e "const d=JSON.parse(require('fs').readFileSync(0,'utf8')); console.log(d.find(x=>x.code==='ECE')?.id ?? '');")
if [[ -z "$ECE_ID" ]]; then
  ECE_ID=$(curl -fsS -X POST "$GATEWAY/api/departments" \
    -H "Authorization: Bearer $ADMIN_TOKEN" \
    -H "Content-Type: application/json" \
    -d '{"code":"ECE","name":"Electronics & Communication"}' | json_field "id")
fi
echo "Departments: CSE=$CSE_ID, ECE=$ECE_ID"

echo "3. Ensuring Semester 5 courses and 2026-FALL offerings exist..."
COURSES_JSON=$(curl -fsS "$GATEWAY/api/courses?size=100" -H "Authorization: Bearer $ADMIN_TOKEN")
ensure_course() {
  local code="$1" title="$2" credits="$3"
  local cid
  cid=$(echo "$COURSES_JSON" | node -e "const d=JSON.parse(require('fs').readFileSync(0,'utf8')); console.log((d.content||[]).find(x=>x.code===process.argv[1])?.id ?? '');" "$code")
  if [[ -z "$cid" ]]; then
    cid=$(curl -fsS -X POST "$GATEWAY/api/courses" \
      -H "Authorization: Bearer $ADMIN_TOKEN" \
      -H "Content-Type: application/json" \
      -d "{\"departmentId\":$CSE_ID,\"code\":\"$code\",\"title\":\"$title\",\"credits\":$credits,\"semester\":5}" | json_field "id")
  fi
  echo "$cid"
}

C1_ID=$(ensure_course "CS501" "Distributed Systems" 4)
C2_ID=$(ensure_course "CS502" "Database Internals" 4)
C3_ID=$(ensure_course "CS503" "Cloud Architecture" 3)

OFFERINGS_JSON=$(curl -fsS "$GATEWAY/api/offerings?academicTerm=2026-FALL" -H "Authorization: Bearer $ADMIN_TOKEN")
ensure_offering() {
  local course_id="$1"
  local oid
  oid=$(echo "$OFFERINGS_JSON" | node -e "const d=JSON.parse(require('fs').readFileSync(0,'utf8')); console.log(d.find(x=>String(x.courseId)===process.argv[1])?.id ?? '');" "$course_id")
  if [[ -z "$oid" ]]; then
    oid=$(curl -fsS -X POST "$GATEWAY/api/offerings" \
      -H "Authorization: Bearer $ADMIN_TOKEN" \
      -H "Content-Type: application/json" \
      -d "{\"courseId\":$course_id,\"academicTerm\":\"2026-FALL\",\"section\":\"A\",\"maxSeats\":60,\"enrollmentOpen\":true}" | json_field "id")
  fi
  echo "$oid"
}

O1_ID=$(ensure_offering "$C1_ID")
O2_ID=$(ensure_offering "$C2_ID")
O3_ID=$(ensure_offering "$C3_ID")
echo "Offerings (2026-FALL): CS501=$O1_ID, CS502=$O2_ID, CS503=$O3_ID"

echo "4. Registering Faculty & Students (idempotent)..."
curl -s -o /dev/null -X POST "$GATEWAY/api/auth/register" \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  -d "{\"email\":\"faculty@sms.local\",\"password\":\"$DEMO_PASSWORD\",\"fullName\":\"Dr. Alan Turing\",\"departmentId\":$CSE_ID,\"role\":\"ROLE_FACULTY\"}" || true

curl -s -o /dev/null -X POST "$GATEWAY/api/auth/register" \
  -H "Content-Type: application/json" \
  -d "{\"email\":\"alice@sms.local\",\"password\":\"$DEMO_PASSWORD\",\"fullName\":\"Alice Johnson\",\"phone\":\"555-0101\",\"departmentId\":$CSE_ID,\"batchYear\":2026}" || true

curl -s -o /dev/null -X POST "$GATEWAY/api/auth/register" \
  -H "Content-Type: application/json" \
  -d "{\"email\":\"bob@sms.local\",\"password\":\"$DEMO_PASSWORD\",\"fullName\":\"Bob Smith\",\"phone\":\"555-0102\",\"departmentId\":$CSE_ID,\"batchYear\":2026}" || true

echo "Waiting 4s for Kafka user.registered provisioning..."
sleep 4

FACULTY_TOKEN=$(login_user "faculty@sms.local" "$DEMO_PASSWORD" | json_field "accessToken")
ALICE_TOKEN=$(login_user "alice@sms.local" "$DEMO_PASSWORD" | json_field "accessToken")
BOB_TOKEN=$(login_user "bob@sms.local" "$DEMO_PASSWORD" | json_field "accessToken")

FACULTY_ID=$(curl -fsS "$GATEWAY/api/faculty/me" -H "Authorization: Bearer $FACULTY_TOKEN" | json_field "id")
ALICE_ID=$(curl -fsS "$GATEWAY/api/students/me" -H "Authorization: Bearer $ALICE_TOKEN" | json_field "id")
BOB_ID=$(curl -fsS "$GATEWAY/api/students/me" -H "Authorization: Bearer $BOB_TOKEN" | json_field "id")
echo "IDs: Faculty=$FACULTY_ID, Alice=$ALICE_ID, Bob=$BOB_ID"

echo "5. Assigning Faculty to CSE offerings..."
for oid in "$O1_ID" "$O2_ID" "$O3_ID"; do
  curl -s -o /dev/null -X POST "$GATEWAY/api/faculty/$FACULTY_ID/assignments" \
    -H "Authorization: Bearer $ADMIN_TOKEN" \
    -H "Content-Type: application/json" \
    -d "{\"offeringId\":$oid,\"academicTerm\":\"2026-FALL\"}" || true
done

echo "6. Enrolling Alice (3 offerings) and Bob (2 offerings)..."
for oid in "$O1_ID" "$O2_ID" "$O3_ID"; do
  curl -s -o /dev/null -X POST "$GATEWAY/api/enrollments" \
    -H "Authorization: Bearer $ALICE_TOKEN" \
    -H "Content-Type: application/json" \
    -d "{\"offeringId\":$oid}" || true
done
for oid in "$O1_ID" "$O2_ID"; do
  curl -s -o /dev/null -X POST "$GATEWAY/api/enrollments" \
    -H "Authorization: Bearer $BOB_TOKEN" \
    -H "Content-Type: application/json" \
    -d "{\"offeringId\":$oid}" || true
done

echo "7. Recording 4 attendance sessions (Alice 50% in CS501, 100% in CS502)..."
record_session() {
  local oid="$1" date="$2" alice_st="$3" bob_st="$4"
  curl -s -o /dev/null -X POST "$GATEWAY/api/attendance/sessions" \
    -H "Authorization: Bearer $FACULTY_TOKEN" \
    -H "Content-Type: application/json" \
    -d "{\"offeringId\":$oid,\"sessionDate\":\"$date\",\"slot\":\"GENERAL\",\"topic\":\"Lecture $date\",\"records\":[{\"studentId\":$ALICE_ID,\"status\":\"$alice_st\"},{\"studentId\":$BOB_ID,\"status\":\"$bob_st\"}]}" || true
}

record_session "$O1_ID" "2026-09-01" "PRESENT" "PRESENT"
record_session "$O1_ID" "2026-09-02" "ABSENT" "PRESENT"
record_session "$O1_ID" "2026-09-03" "PRESENT" "PRESENT"
record_session "$O1_ID" "2026-09-04" "ABSENT" "PRESENT"

record_session "$O2_ID" "2026-09-01" "PRESENT" "PRESENT"
record_session "$O2_ID" "2026-09-02" "PRESENT" "PRESENT"

echo "8. Entering marks for Alice (DRAFT -> verify hidden -> PUBLISH)..."
curl -fsS -X POST "$GATEWAY/api/results/internal" \
  -H "Authorization: Bearer $FACULTY_TOKEN" \
  -H "Content-Type: application/json" \
  -d "{\"offeringId\":$O1_ID,\"entries\":[{\"studentId\":$ALICE_ID,\"marks\":36},{\"studentId\":$BOB_ID,\"marks\":30}]}" >/dev/null

curl -fsS -X POST "$GATEWAY/api/results/external" \
  -H "Authorization: Bearer $FACULTY_TOKEN" \
  -H "Content-Type: application/json" \
  -d "{\"offeringId\":$O1_ID,\"entries\":[{\"studentId\":$ALICE_ID,\"marks\":52}]}" >/dev/null

curl -fsS -X POST "$GATEWAY/api/results/internal" \
  -H "Authorization: Bearer $FACULTY_TOKEN" \
  -H "Content-Type: application/json" \
  -d "{\"offeringId\":$O2_ID,\"entries\":[{\"studentId\":$ALICE_ID,\"marks\":34}]}" >/dev/null

curl -fsS -X POST "$GATEWAY/api/results/external" \
  -H "Authorization: Bearer $FACULTY_TOKEN" \
  -H "Content-Type: application/json" \
  -d "{\"offeringId\":$O2_ID,\"entries\":[{\"studentId\":$ALICE_ID,\"marks\":48}]}" >/dev/null

DRAFT_VISIBLE=$(curl -fsS "$GATEWAY/api/results/me/semester/5" -H "Authorization: Bearer $ALICE_TOKEN")
echo "Alice semester 5 before publish (should be empty unless already published): $DRAFT_VISIBLE"

curl -s -o /dev/null -X POST "$GATEWAY/api/results/publish" \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  -d "{\"academicTerm\":\"2026-FALL\",\"semester\":5,\"offeringId\":$O1_ID}" || true

curl -s -o /dev/null -X POST "$GATEWAY/api/results/publish" \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  -d "{\"academicTerm\":\"2026-FALL\",\"semester\":5,\"offeringId\":$O2_ID}" || true

echo ""
echo "=== Demo Accounts (Local Dev Only) ==="
echo "Admin:   $ADMIN_EMAIL / $ADMIN_PASSWORD (ROLE_ADMIN)"
echo "Faculty: faculty@sms.local / $DEMO_PASSWORD (ROLE_FACULTY)"
echo "Student: alice@sms.local / $DEMO_PASSWORD (ROLE_STUDENT)"
echo "Student: bob@sms.local / $DEMO_PASSWORD (ROLE_STUDENT)"

