FROM eclipse-temurin:25-jdk AS build
WORKDIR /project

COPY server/tomcat/ server/tomcat/
COPY core/src/main/java/ core/src/main/java/
COPY web/src/main/java/ web/src/main/java/
COPY web/src/main/webapp/ web/src/main/webapp/
COPY demo/src/ demo/src/
COPY lib/ lib/
COPY scripts/app.sh scripts/env.sh scripts/
RUN TOMCAT_ADDRESS=0.0.0.0 bash scripts/app.sh build

FROM eclipse-temurin:25-jre
ENV CATALINA_HOME=/opt/tomcat
ENV CATALINA_BASE=/opt/tomcat
WORKDIR /opt/tomcat

COPY --from=build /project/server/tomcat/bin/ bin/
COPY --from=build /project/server/tomcat/conf/ conf/
COPY --from=build /project/server/tomcat/lib/ lib/
COPY --from=build /project/.runtime/tomcat/webapps/ webapps/
RUN groupadd --system app && useradd --system --gid app --home-dir /opt/tomcat app \
    && mkdir -p logs temp work && chown -R app:app /opt/tomcat
USER app

EXPOSE 8080
CMD ["bash", "bin/catalina.sh", "run"]
