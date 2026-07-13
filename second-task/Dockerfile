FROM openjdk:17-jdk-slim

WORKDIR /app

# Копируем JAR файл
COPY target/skillbox-second-task-*.jar app.jar

# Открываем порт (если нужно)
EXPOSE 8080

# Запускаем приложение
ENTRYPOINT ["java", "-jar", "app.jar"]