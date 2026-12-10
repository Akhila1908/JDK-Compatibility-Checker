#!/usr/bin/env bash
# Starts the demo workload with a loopback-only, unauthenticated JMX connector.
# Safe only because the connector is bound to 127.0.0.1. Extra arguments are passed to the demo
# (for example: --seconds 60 --leak-classes).
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
JAR="$ROOT/demo-app/target/demo-app.jar"
JMX_PORT="${JMX_PORT:-9010}"

if [ ! -f "$JAR" ]; then
  echo "demo-app.jar not found; run ./mvnw -B verify first" >&2
  exit 1
fi

if [ -n "${JAVA_HOME:-}" ]; then
  JAVA="$JAVA_HOME/bin/java"
else
  JAVA="java"
fi

exec "$JAVA" \
  -XX:MaxMetaspaceSize=64m \
  -Dcom.sun.management.jmxremote.port="$JMX_PORT" \
  -Dcom.sun.management.jmxremote.rmi.port="$JMX_PORT" \
  -Dcom.sun.management.jmxremote.host=127.0.0.1 \
  -Djava.rmi.server.hostname=127.0.0.1 \
  -Dcom.sun.management.jmxremote.authenticate=false \
  -Dcom.sun.management.jmxremote.ssl=false \
  -jar "$JAR" "$@"
