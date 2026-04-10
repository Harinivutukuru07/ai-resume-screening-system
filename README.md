# AI Resume Screening System

End-to-end resume screening application with:
- React frontend (candidate/job-description input UI)
- Java Servlet backend (PDF parsing, skill analysis, persistence)
- MySQL database (stores analysis history)
- Apache Tomcat deployment target for the backend WAR

## Tech Stack

- Frontend: React 19, Axios
- Backend: Java 11, Servlet API 4, Gson, Apache PDFBox, Maven
- Database: MySQL 8+
- App Server: Tomcat 9

## Repository Layout

- `frontend/` - React UI
- `java-backend/` - Java web app packaged as WAR
- `java-backend/schema.sql` - DB schema
- `java-backend/deploy-tomcat.ps1` - PowerShell deploy helper (requires path updates)

## How It Works

1. User enters a job description and uploads a PDF resume in the frontend.
2. Frontend sends a multipart request to backend endpoint:
   - `POST /resume-screening/api/analyze`
3. Backend:
   - extracts PDF text
   - compares it with job description
   - calculates score, coverage, matched and missing skills
   - stores result in MySQL
   - returns JSON response to frontend
4. Frontend renders score, fit level, skills, summary, and recommendations.
5. Frontend continuously polls:
   - `GET /resume-screening/api/health`

## Prerequisites

Install these before running:

- Node.js 18+ and npm
- Java JDK 11
- Maven 3.8+
- MySQL 8+
- Apache Tomcat 9

## Quick Start (Local Development)

### 1. Configure MySQL

Run schema setup:

```sql
SOURCE java-backend/schema.sql;
```

Or copy/paste the SQL from `java-backend/schema.sql` in your MySQL client.

Update DB credentials in:
- `java-backend/src/main/resources/db.properties`

Default currently set:

```properties
db.url=jdbc:mysql://localhost:3306/resume_screening?useSSL=false&serverTimezone=UTC&connectTimeout=3000&socketTimeout=5000&allowPublicKeyRetrieval=true
db.username=root
db.password=root
```

### 2. Build Backend WAR

From project root:

```powershell
cd java-backend
mvn clean package
```

Generated artifact:
- `java-backend/target/resume-screening.war`

### 3. Deploy Backend to Tomcat

Option A (manual):

1. Copy `java-backend/target/resume-screening.war` to Tomcat `webapps/` directory.
2. Start Tomcat.

Option B (scripted):

1. Open `java-backend/deploy-tomcat.ps1`
2. Update `$projectDir` and `$tomcatWebapps` for your machine.
3. Run script:

```powershell
cd java-backend
./deploy-tomcat.ps1
```

### 4. Start Frontend

In a new terminal:

```powershell
cd frontend
npm install
npm start
```

Frontend URL:
- `http://localhost:3000`

Backend base URL expected by frontend:
- `http://localhost:8080/resume-screening`

## API Reference

### Health Check

- Method: `GET`
- URL: `http://localhost:8080/resume-screening/api/health`

Sample response:

```json
{
  "status": "ok",
  "mysql": "connected"
}
```

If DB is down/misconfigured:

```json
{
  "status": "ok",
  "mysql": "not_connected",
  "mysql_error": "..."
}
```

### Analyze Resume

- Method: `POST`
- URL: `http://localhost:8080/resume-screening/api/analyze`
- Content-Type: `multipart/form-data`
- Fields:
  - `resume` (PDF file)
  - `jobDescription` (text)

Sample `curl`:

```bash
curl -X POST "http://localhost:8080/resume-screening/api/analyze" \
  -F "resume=@sample_resume.pdf" \
  -F "jobDescription=We need Java, Spring, SQL, REST and problem-solving skills."
```

Sample response shape:

```json
{
  "score": 78,
  "keyword_coverage": 72,
  "fit_level": "Good",
  "missing_skills": ["spring boot"],
  "matched_skills": ["java", "sql", "rest"],
  "recommendations": ["Highlight Spring Boot project experience"],
  "summary": "Candidate has strong Java and SQL fundamentals with moderate domain alignment."
}
```

## Important Runtime Notes

- CORS for analyze endpoint is restricted to `http://localhost:3000`.
- Health endpoint currently allows `*` origin.
- Upload size is limited to 10 MB (`@MultipartConfig(maxFileSize = 10 * 1024 * 1024)`).
- Backend requires multipart requests for analysis.

## Troubleshooting

### Frontend says "backend: offline"

- Verify Tomcat is running.
- Check WAR was exploded under `webapps/resume-screening`.
- Open health endpoint directly in browser.

### Frontend shows MySQL not connected

- Verify MySQL service is running.
- Check credentials in `db.properties`.
- Ensure `resume_screening` DB and `analysis_results` table exist.

### `mvn clean package` fails

- Confirm JDK 11 is active (`java -version`).
- Confirm Maven is available (`mvn -version`).

### CORS errors in browser

- Ensure frontend runs on `http://localhost:3000`.
- If using another frontend origin, update CORS headers in:
  - `java-backend/src/main/java/com/resumescreener/controller/AnalyzeServlet.java`

## Module Notes

### `frontend/`

- Main UI file: `frontend/src/App.js`
- Uses Axios for:
  - `GET /api/health` polling every 5 seconds
  - `POST /api/analyze` for resume analysis

### `java-backend/`

- Servlet mappings in `src/main/webapp/WEB-INF/web.xml`
- Core endpoints:
  - `AnalyzeServlet`
  - `HealthServlet`
- DB access utility and DAO persist analysis outputs.

## Future Improvements (Suggested)

- Move backend URL into frontend environment config.
- Add authentication/rate limiting for analyze endpoint.
- Add integration tests for upload + analysis flow.
- Dockerize frontend, backend, and MySQL for one-command startup.
- Add analysis history endpoint and admin dashboard.

## License

No license file is currently defined in this repository. Add a `LICENSE` file if you plan to distribute this project.
