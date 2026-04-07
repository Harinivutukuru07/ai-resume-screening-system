Java Servlet Backend Setup

1. Update MySQL credentials in src/main/resources/db.properties.
2. Run schema.sql in MySQL.
3. Build: mvn clean package
4. Deploy WAR to Tomcat webapps:
   C:\apache-tomcat-9.0.73\apache-tomcat-9.0.73\apache-tomcat-9.0.73\webapps
5. Start Tomcat.

API Endpoints:
- POST http://localhost:8080/resume-screening/api/analyze
- GET  http://localhost:8080/resume-screening/api/health
