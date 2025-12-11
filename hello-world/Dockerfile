# Use Tomcat with Java 17
FROM tomcat:9.0.82-jdk17-temurin

# Metadata
LABEL maintainer="chideraojimba878@gmail.com"
LABEL version="1.0"
LABEL description="Hello World Java Web Application"

# Remove default webapps
RUN rm -rf /usr/local/tomcat/webapps/*

# Copy the WAR file
COPY ./webapp/target/webapp.war /usr/local/tomcat/webapps/webapp.war

# Create non-root user
RUN groupadd -r tomcat && useradd -r -g tomcat tomcat && \
    chown -R tomcat:tomcat /usr/local/tomcat

# Switch to non-root user
USER tomcat

# Expose port
EXPOSE 8080

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=40s --retries=3 \
  CMD curl -f http://localhost:8080/webapp/ || exit 1

# Start Tomcat
CMD ["catalina.sh", "run"]

