FROM maven:3.9.5-eclipse-temurin-21 AS build
WORKDIR /app
  
  # Copia o projeto e faz o build
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests
  
  # Etapa 2: imagem final com JAR gerado
FROM eclipse-temurin:21-jdk
WORKDIR /app
  
  # Copia o JAR gerado
COPY --from=build /app/target/*-runner.jar app.jar
  
  # Expõe a porta padrão do Quarkus
EXPOSE 8080
  
  # Executa a aplicação
ENTRYPOINT ["java", "--add-opens", "java.base/java.lang=ALL-UNNAMED", "-jar", "app.jar"]