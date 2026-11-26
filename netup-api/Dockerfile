# receita pra hospedagem montar e rodar a nossa API
# primeiro a gente compila o projeto numa imagem com o JDK completo...
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
COPY . .
# os testes precisam do banco, então na hora de montar pra hospedagem a gente pula eles
RUN chmod +x mvnw && ./mvnw -q -DskipTests package

# ...e depois roda só o .jar numa imagem menor, que tem só o necessário pra executar
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
# o plano grátis tem pouca memória, então limitamos o java a 75% dela
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75"
EXPOSE 8080
CMD ["java", "-jar", "app.jar"]
