# Usamos la imagen oficial de Open Liberty con Java 17
FROM icr.io/appcafe/open-liberty:kernel-slim-java17-openj9-ubi

USER root

# Instalamos Maven en la imagen
RUN microdnf install -y maven && microdnf clean all

# Copiamos el server.xml para pre-instalar las features en la capa de Docker
COPY --chown=1001:0 src/main/liberty/config/server.xml /config/
RUN features.sh

# Preparamos el directorio de trabajo
WORKDIR /owasp
RUN chown -R 1001:0 /owasp /root

USER 1001

CMD ["mvn", "liberty:dev"]
