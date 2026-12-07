FROM node:24-bookworm-slim AS frontend
WORKDIR /frontend
COPY laure-perfumeria-frontend/package*.json ./
RUN npm ci --no-audit --no-fund
COPY laure-perfumeria-frontend/ ./
ENV NG_BUILD_MAX_WORKERS=2
RUN npm run build && cp dist/laure-perfumeria-frontend/browser/index.csr.html dist/laure-perfumeria-frontend/browser/index.html

FROM maven:3.9-eclipse-temurin-21 AS backend
WORKDIR /build
COPY backend/pom.xml ./
COPY backend/src ./src
COPY --from=frontend /frontend/dist/laure-perfumeria-frontend/browser/ ./src/main/resources/static/
RUN mvn -B -DskipTests package

FROM eclipse-temurin:21-jre-jammy
WORKDIR /app
COPY --from=backend /build/target/backend-0.0.1-SNAPSHOT.jar app.jar
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=65 -XX:+UseSerialGC"
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
