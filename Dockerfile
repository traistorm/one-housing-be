FROM openjdk:8-jdk
WORKDIR /app

# Copy file jar vào image
COPY target/aoede-blog.jar /app/aoede-blog.jar

# Expose port nếu bot có HTTP API (nếu không có thì bỏ)
EXPOSE 9090

# Chạy JAR
CMD ["java", "-jar", "/app/aoede-blog.jar"]
