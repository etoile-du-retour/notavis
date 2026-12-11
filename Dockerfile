# Image d'exécution de l'API Notavis, construite par la CI à partir du JAR déjà testé :
#   ./mvnw -B package -DskipTests && docker build -t notavis .
#
# Le profil Maven `container` exclut du JAR les fichiers application-*.properties et logback-*.xml :
# la configuration est fournie au lancement (ConfigMap OpenShift montée dans /app/config).
FROM eclipse-temurin:25-jre

WORKDIR /app

COPY rest/target/notavis-rest-*-exec.jar app.jar
COPY rest/src/main/resources/logback-container.xml logback-container.xml
# logback-container.xml est un fragment <included> : on l'enveloppe dans une configuration complète
RUN printf '<configuration>\n    <include file="/app/logback-container.xml"/>\n</configuration>\n' > logback.xml

# Applique les correctifs de sécurité d'Ubuntu sans attendre la reconstruction de l'image de base
RUN apt-get update && apt-get upgrade -y && rm -rf /var/lib/apt/lists/*

# OpenShift lance le conteneur avec un UID arbitraire appartenant au groupe root
RUN mkdir -p /app/config /tmp/logs && chgrp -R 0 /app /tmp/logs && chmod -R g=u /app /tmp/logs
USER 1001

ENV LOGGING_PATH=/tmp/logs \
    JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75 -Dfile.encoding=UTF-8"

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar", \
            "--logging.config=/app/logback.xml", \
            "--spring.config.additional-location=optional:file:/app/config/"]
