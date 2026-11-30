FROM tomcat:9.0-jdk11-openjdk-slim

# Clean default webapps
RUN rm -rf /usr/local/tomcat/webapps/*

# Deploy PROJECT1.war as ROOT.war so it is accessible directly at '/'
COPY dist/PROJECT1.war /usr/local/tomcat/webapps/ROOT.war

# Default port
ENV PORT=8080
EXPOSE 8080

# Dynamically adjust Tomcat HTTP port if the cloud platform provides a $PORT env var (Cloud Run, Railway, Render)
CMD sh -c "sed -i \"s/port=\\\"8080\\\"/port=\\\"${PORT:-8080}\\\"/g\" /usr/local/tomcat/conf/server.xml && catalina.sh run"
