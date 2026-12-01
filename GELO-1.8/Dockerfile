# ---------- Etapa 1: compilar o projeto com Maven ----------
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build

# A pasta do projeto tem espaço no nome ("GELO 1.8"), por isso o COPY usa o formato com colchetes.
# Copia primeiro só o pom.xml para o Docker reaproveitar o cache das dependências.
COPY ["GELO 1.8/pom.xml", "./"]
RUN mvn -q -B dependency:go-offline

# Código Java + front-end (src/main/webapp) e gera o .war (testes pulados para o deploy ser mais rápido)
COPY ["GELO 1.8/src", "./src"]
RUN mvn -q -B -DskipTests package

# ---------- Etapa 2: imagem final, só com o Java para rodar ----------
FROM eclipse-temurin:17-jre
WORKDIR /app

# A aplicação grava o SQLite em ./data/gelo.db -> /app/data/gelo.db.
# Na nuvem, monte um volume persistente em /app/data para não perder os dados.
RUN mkdir -p /app/data

# O WAR do Spring Boot é executável, igual a um JAR (Tomcat embutido).
COPY --from=build /build/target/gelo-1.0.0.war app.war

# Limita a memória do Java para caber em planos gratuitos (~512 MB)
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75 -XX:+UseSerialGC"

# A nuvem informa a porta pela variável PORT (localmente continua 8081)
EXPOSE 8081
CMD ["sh", "-c", "java $JAVA_OPTS -jar app.war"]
