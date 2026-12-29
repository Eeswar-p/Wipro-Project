#!/usr/bin/env bash
set -euo pipefail

CONTAINER_NAME="${KAFKA_CONTAINER:-sms-kafka}"
BOOTSTRAP_SERVER="${KAFKA_BOOTSTRAP_SERVERS:-localhost:9092}"

TOPICS=(
  "user.registered"
  "course.enrolled"
  "attendance.low"
  "result.published"
)

for topic in "${TOPICS[@]}"; do
  echo "Creating topic: ${topic}"
  docker exec "${CONTAINER_NAME}" /opt/kafka/bin/kafka-topics.sh \
    --bootstrap-server "${BOOTSTRAP_SERVER}" \
    --create --if-not-exists \
    --topic "${topic}" \
    --partitions 3 \
    --replication-factor 1

  dlt_topic="${topic}.dlt"
  echo "Creating dead-letter topic: ${dlt_topic}"
  docker exec "${CONTAINER_NAME}" /opt/kafka/bin/kafka-topics.sh \
    --bootstrap-server "${BOOTSTRAP_SERVER}" \
    --create --if-not-exists \
    --topic "${dlt_topic}" \
    --partitions 3 \
    --replication-factor 1
done

echo "All Kafka topics and DLTs are ready."
