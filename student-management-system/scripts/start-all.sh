#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
RUN_DIR="$REPO_ROOT/.run"
LOG_DIR="$REPO_ROOT/.logs"

BUILD_JARS=false
WITH_FRONTEND=false

for arg in "$@"; do
  case "$arg" in
    --build) BUILD_JARS=true ;;
    --with-frontend) WITH_FRONTEND=true ;;
    *) echo "Unknown argument: $arg"; exit 1 ;;
  esac
done

# 1. Validate JDK 21, Maven, Docker
if ! JAVA_HOME_21=$(/usr/libexec/java_home -v 21 2>/dev/null); then
  echo "ERROR: JDK 21 not found via /usr/libexec/java_home -v 21"
  exit 1
fi
export JAVA_HOME="$JAVA_HOME_21"
export PATH="$JAVA_HOME/bin:$PATH"

command -v mvn >/dev/null 2>&1 || { echo "ERROR: mvn not found"; exit 1; }
command -v docker >/dev/null 2>&1 || { echo "ERROR: docker not found"; exit 1; }

if [[ ! -f "$REPO_ROOT/.env" ]]; then
  echo "ERROR: $REPO_ROOT/.env not found. Copy .env.example to .env first."
  exit 1
fi

if [[ ! -f "$REPO_ROOT/infra/keys/private.pem" || ! -f "$REPO_ROOT/infra/keys/public.pem" ]]; then
  echo "ERROR: RSA keys missing in $REPO_ROOT/infra/keys/"
  exit 1
fi

# 2. Load .env and resolve key paths to absolute paths
set -a
source "$REPO_ROOT/.env"
set +a

export JWT_PRIVATE_KEY_PATH="file:$REPO_ROOT/infra/keys/private.pem"
export JWT_PUBLIC_KEY_PATH="file:$REPO_ROOT/infra/keys/public.pem"
export EUREKA_INSTANCE_PREFER_IP_ADDRESS=true

mkdir -p "$RUN_DIR" "$LOG_DIR"

# 3. Start Docker Infrastructure
echo "Starting MySQL 8.0 and Kafka KRaft..."
(cd "$REPO_ROOT" && docker compose up -d)

echo "Waiting for MySQL healthcheck..."
for i in $(seq 1 30); do
  if docker inspect -f '{{.State.Health.Status}}' sms-mysql 2>/dev/null | grep -q "healthy"; then
    echo "MySQL is healthy."
    break
  fi
  sleep 2
  if [[ "$i" -eq 30 ]]; then
    echo "ERROR: MySQL failed to become healthy."
    exit 1
  fi
done

echo "Waiting for Kafka readiness..."
for i in $(seq 1 30); do
  if docker exec sms-kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:9092 --list >/dev/null 2>&1; then
    echo "Kafka is ready."
    break
  fi
  sleep 2
  if [[ "$i" -eq 30 ]]; then
    echo "ERROR: Kafka failed to become ready."
    exit 1
  fi
done

echo "Ensuring Kafka topics exist..."
bash "$REPO_ROOT/infra/kafka/create-topics.sh"

# 4. Build JARs if requested or missing
SERVICES=(
  "eureka-server:8761"
  "auth-service:8081"
  "user-service:8082"
  "student-service:8083"
  "faculty-service:8084"
  "course-service:8085"
  "attendance-service:8086"
  "result-service:8087"
  "notification-service:8088"
  "api-gateway:8080"
)

NEED_BUILD="$BUILD_JARS"
for entry in "${SERVICES[@]}"; do
  svc="${entry%%:*}"
  if ! compgen -G "$REPO_ROOT/backend/$svc/target/$svc-*.jar" >/dev/null; then
    NEED_BUILD=true
  fi
done

if [[ "$NEED_BUILD" == "true" ]]; then
  echo "Building backend JARs with JDK 21..."
  (cd "$REPO_ROOT" && mvn -DskipTests package)
fi

start_service() {
  local svc="$1"
  local port="$2"
  local pid_file="$RUN_DIR/$svc.pid"
  local log_file="$LOG_DIR/$svc.log"

  if [[ -s "$pid_file" ]] && [[ "$(cat "$pid_file")" -gt 0 ]] && kill -0 "$(cat "$pid_file")" 2>/dev/null; then
    echo "$svc already running (PID $(cat "$pid_file"))"
    return 0
  fi

  local jar_file
  jar_file=$(ls "$REPO_ROOT/backend/$svc/target/$svc-"*.jar | grep -v "sources.jar" | head -n 1)
  nohup java -Xms128m -Xmx256m -XX:TieredStopAtLevel=1 -jar "$jar_file" >"$log_file" 2>&1 &
  echo $! >"$pid_file"
}

wait_for_health() {
  local svc="$1"
  local port="$2"
  local url="http://localhost:$port/actuator/health"
  for i in $(seq 1 45); do
    if curl -fsS "$url" 2>/dev/null | grep -q '"status":"UP"'; then
      return 0
    fi
    sleep 2
  done
  echo "ERROR: $svc on port $port failed health check ($url). Check $LOG_DIR/$svc.log"
  return 1
}

echo "Starting eureka-server (8761)..."
start_service "eureka-server" 8761
wait_for_health "eureka-server" 8761

echo "Starting auth-service (8081)..."
start_service "auth-service" 8081
wait_for_health "auth-service" 8081
curl -fsS "http://localhost:8081/.well-known/jwks.json" >/dev/null

echo "Starting domain microservices (8082-8088)..."
DOMAIN_SERVICES=(
  "user-service:8082"
  "student-service:8083"
  "faculty-service:8084"
  "course-service:8085"
  "attendance-service:8086"
  "result-service:8087"
  "notification-service:8088"
)
for entry in "${DOMAIN_SERVICES[@]}"; do
  svc="${entry%%:*}"
  port="${entry##*:}"
  start_service "$svc" "$port"
done

for entry in "${DOMAIN_SERVICES[@]}"; do
  svc="${entry%%:*}"
  port="${entry##*:}"
  wait_for_health "$svc" "$port"
done

echo "Starting api-gateway (8080)..."
start_service "api-gateway" 8080
wait_for_health "api-gateway" 8080

echo ""
printf "%-22s %-6s %-8s %-38s %s\n" "SERVICE" "PORT" "PID" "HEALTH" "SWAGGER"
for entry in "${SERVICES[@]}"; do
  svc="${entry%%:*}"
  port="${entry##*:}"
  pid="$(cat "$RUN_DIR/$svc.pid")"
  swagger="-"
  if [[ "$svc" == "api-gateway" ]]; then
    swagger="http://localhost:8080/swagger-ui.html"
  fi
  printf "%-22s %-6s %-8s %-38s %s\n" "$svc" "$port" "$pid" "http://localhost:$port/actuator/health" "$swagger"
done

echo ""
echo "Checking Eureka registrations..."
sleep 5
curl -fsS -H "Accept: application/json" http://localhost:8761/eureka/apps \
  | node -e "const d=JSON.parse(require('fs').readFileSync(0,'utf8')); const apps=d.applications?.application||[]; console.log('Registered Eureka apps ('+apps.length+'):', apps.map(a=>a.name+':'+(a.instance?.[0]?.status||'UNKNOWN')).join(', '));"

if [[ "$WITH_FRONTEND" == "true" ]]; then
  echo "Starting React frontend on :5173..."
  (cd "$REPO_ROOT/frontend/sms-web" && nohup npm run dev >"$LOG_DIR/frontend.log" 2>&1 & echo $! >"$RUN_DIR/frontend.pid")
  echo "Frontend started (PID $(cat "$RUN_DIR/frontend.pid")) at http://localhost:5173"
else
  echo "To start frontend: cd \"$REPO_ROOT/frontend/sms-web\" && npm run dev"
fi

