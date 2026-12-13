#!/usr/bin/env bash
set -e

DIR="$(cd "$(dirname "$0")" && pwd)"

if [ -z "$JAVA_HOME" ]; then
  LOCAL_JDK="$HOME/.jdk/jdk-25.0.2/jdk-25.0.2+10/Contents/Home"
  if [ -x "$LOCAL_JDK/bin/java" ]; then
    export JAVA_HOME="$LOCAL_JDK"
  fi
fi

if command -v mvn >/dev/null 2>&1; then
  MVN=mvn
else
  MVN="$HOME/.workbuddy/tools/maven/bin/mvn"
fi

exec "$MVN" -f "$DIR/pom.xml" spring-boot:run
