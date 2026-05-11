FROM node:20-alpine as build-frontend

WORKDIR /app
COPY blog-frontend/package*.json ./
RUN npm install
COPY blog-frontend/ ./
RUN npm run build

FROM maven:3.8.7-openjdk-17 as build-backend

WORKDIR /app
COPY blog-backend/pom.xml ./
RUN mvn dependency:go-offline -B
COPY blog-backend/src/ ./src
RUN mvn clean package -DskipTests

FROM openjdk:17-jdk-slim as runtime

WORKDIR /app
COPY --from=build-frontend /app/dist /app/frontend
COPY --from=build-backend /app/target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
