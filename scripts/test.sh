#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
source scripts/env.sh
load_database_env
bash scripts/app.sh build
mkdir -p .runtime/tests
classpath=".runtime/tomcat/webapps/student-web/WEB-INF/classes:mysql-connector-java-5.1.7-bin.jar"

# 1. Tests unitaires hors-ligne (securite PBKDF2, modele metier, CSV, regles cascade)
javac --release 17 -encoding UTF-8 -cp "$classpath" -d .runtime/tests \
  student-core/src/test/java/com/s4m/jee/studentmanagement/ApplicationUnitTest.java
java -cp ".runtime/tests:$classpath" com.s4m.jee.studentmanagement.ApplicationUnitTest

# 2. Tests d'integration JDBC & cascades sur MariaDB
if [[ "${UNIT_ONLY:-0}" == "1" ]]; then
  exit 0
fi
javac --release 17 -encoding UTF-8 -cp "$classpath" -d .runtime/tests \
  student-core/src/test/java/com/s4m/jee/studentmanagement/persistence/StudentDaoSmokeTest.java
java -cp ".runtime/tests:$classpath" com.s4m.jee.studentmanagement.persistence.StudentDaoSmokeTest
