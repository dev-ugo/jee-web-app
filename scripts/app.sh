#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
export CATALINA_HOME="$PWD/server/tomcat"
export CATALINA_BASE="$PWD/.runtime/tomcat"
export CATALINA_PID="$CATALINA_BASE/tomcat.pid"
source scripts/env.sh

build() {
  command -v javac >/dev/null || { echo 'JDK 17 or higher is required.' >&2; exit 1; }
  mkdir -p "$CATALINA_BASE"/{conf,logs,temp,webapps,work}
  cp "$CATALINA_HOME"/conf/* "$CATALINA_BASE/conf/"
  # Bind local launches to loopback; Docker publishes its own loopback port.
  sed -i 's/<Connector port="8080"/<Connector address="'"${TOMCAT_ADDRESS:-127.0.0.1}"'" port="8080"/' "$CATALINA_BASE/conf/server.xml"

  local app="$CATALINA_BASE/webapps/school"
  rm -rf "$app"
  mkdir -p "$app/WEB-INF/classes" "$app/WEB-INF/lib"
  cp -R web/src/main/webapp/. "$app/"
  cp lib/mysql-connector-java-5.1.7-bin.jar "$app/WEB-INF/lib/"

  # Compile core without Servlet dependencies, then compile web against core + Servlet API.
  find core/src/main/java -name '*.java' | sort > .runtime/core-sources.txt
  find web/src/main/java -name '*.java' | sort > .runtime/web-sources.txt
  cat .runtime/core-sources.txt .runtime/web-sources.txt > .runtime/sources.txt
  javac --release 17 -encoding UTF-8 -d "$app/WEB-INF/classes" @.runtime/core-sources.txt
  javac --release 17 -encoding UTF-8 -cp "$app/WEB-INF/classes:$CATALINA_HOME/lib/servlet-api.jar" -d "$app/WEB-INF/classes" @.runtime/web-sources.txt

  generate_javadoc "$app/javadoc"

  local demo="$CATALINA_BASE/webapps/demo"
  rm -rf "$demo"
  mkdir -p "$demo/WEB-INF/classes"
  cp -R demo/src/main/webapp/. "$demo/"
  find demo/src/main/java -name '*.java' | sort > .runtime/demo-sources.txt
  javac --release 17 -encoding UTF-8 -cp "$CATALINA_HOME/lib/servlet-api.jar" -d "$demo/WEB-INF/classes" @.runtime/demo-sources.txt
}

generate_javadoc() {
  local target="${1:-$CATALINA_BASE/webapps/school/javadoc}"
  command -v javadoc >/dev/null || { echo 'JDK javadoc tool is required.' >&2; exit 1; }
  rm -rf "$target"
  mkdir -p "$target"
  javadoc -quiet -d "$target" \
    -encoding UTF-8 -charset UTF-8 -docencoding UTF-8 \
    -sourcepath core/src/main/java:web/src/main/java \
    -cp "$CATALINA_HOME/lib/servlet-api.jar" \
    -subpackages com.s4m.jee.school \
    -windowtitle "School Management - Javadoc" \
    -doctitle "School Management · Java EE API Documentation"
}

package_war() {
  build
  command -v jar >/dev/null || { echo 'JDK jar tool is required to package WAR archives.' >&2; exit 1; }
  mkdir -p .runtime/dist
  jar -cf .runtime/dist/school.war -C "$CATALINA_BASE/webapps/school" .
  jar -cf .runtime/dist/demo.war -C "$CATALINA_BASE/webapps/demo" .
  echo "WAR archives generated in .runtime/dist/:"
  ls -lh .runtime/dist/*.war
}

case "${1:-start}" in
  build) build ;;
  javadoc) generate_javadoc; echo "Javadoc generated in $CATALINA_BASE/webapps/school/javadoc/" ;;
  package) package_war ;;
  start) load_database_env; build; echo 'Application: http://localhost:8080/school/'; exec bash "$CATALINA_HOME/bin/catalina.sh" run ;;
  stop) exec bash "$CATALINA_HOME/bin/catalina.sh" stop ;;
  *) echo 'Usage: bash scripts/app.sh [build|javadoc|package|start|stop]' >&2; exit 1 ;;
esac
