#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
source scripts/env.sh
load_database_env
bash scripts/app.sh build

mkdir -p .runtime/tests
app_classpath=".runtime/tomcat/webapps/school/WEB-INF/classes:lib/mysql-connector-java-5.1.7-bin.jar"
demo_classpath=".runtime/tomcat/webapps/demo/WEB-INF/classes:server/tomcat/lib/servlet-api.jar"

# 1. Offline core unit tests (PBKDF2, domain entities, averages, CSV sanitization, cascade rules)
javac --release 17 -encoding UTF-8 -cp "$app_classpath" -d .runtime/tests \
  core/src/test/java/com/s4m/jee/school/UnitTestSuite.java
java -cp ".runtime/tests:$app_classpath" com.s4m.jee.school.UnitTestSuite

# 2. Offline demo servlet XSS regression test
javac --release 17 -encoding UTF-8 -cp "$demo_classpath" -d .runtime/tests \
  demo/src/test/java/com/s4m/jee/demo/web/HelloServletXssTest.java
java -cp ".runtime/tests:$demo_classpath" com.s4m.jee.demo.web.HelloServletXssTest

# 3. End-to-end JDBC & cascade integration tests against MariaDB
if [[ "${UNIT_ONLY:-0}" == "1" ]]; then
  exit 0
fi
javac --release 17 -encoding UTF-8 -cp "$app_classpath" -d .runtime/tests \
  core/src/test/java/com/s4m/jee/school/IntegrationTestSuite.java
java -cp ".runtime/tests:$app_classpath" com.s4m.jee.school.IntegrationTestSuite
