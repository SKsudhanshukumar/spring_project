# Smart Campus Placement & Skill Analytics System (MVP)

A beginner-friendly final-year project starter built with Spring Boot, Spring Data JPA, H2, and plain HTML/CSS/JavaScript.

## Features in this advanced working model
- Student record creation, listing, editing, and deletion
- Job opening creation, listing, and deletion
- Dashboard metrics: student count, jobs, placed students, placement rate, and application count
- CGPA eligibility and case-insensitive skill matching with matched/missing skill lists
- Apply to a job from the match results (CGPA validation and duplicate-application prevention)
- Student application tracker with current status and application date
- Placement-cell API to view applicants and update application status
- Application analytics grouped by status
- Demo data loaded automatically on first launch
- Persistent local H2 database

## Requirements
- Java 17 or later
- Maven 3.8+ (or use the Maven wrapper added by your IDE)

## Run
1. Extract the ZIP and open the `campus-placement-mvp` folder in IntelliJ IDEA, Eclipse, or VS Code.
2. Run `mvn spring-boot:run` from the project root.
3. Open http://localhost:8080 in your browser.

The app uses H2 file storage in `./data/campusplacement`, so records remain after restarting. H2 console: http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:file:./data/campusplacement`
- User: `sa`
- Password: (blank)

## REST API
- `GET /api/dashboard`
- `GET /api/students`
- `POST /api/students`
- `PUT /api/students/{id}`
- `DELETE /api/students/{id}`
- `GET /api/jobs`
- `POST /api/jobs`
- `DELETE /api/jobs/{id}`
- `GET /api/students/{id}/matches`
- `POST /api/students/{studentId}/jobs/{jobId}/apply`
- `GET /api/students/{studentId}/applications`
- `GET /api/jobs/{jobId}/applications`
- `PATCH /api/applications/{applicationId}/status` with JSON `{ "status": "SHORTLISTED" }`
- `GET /api/analytics/applications`

Allowed application statuses: `APPLIED`, `SHORTLISTED`, `INTERVIEW`, `REJECTED`, `SELECTED`. Marking an application `SELECTED` also marks that student as placed.

### Apply example
```bash
curl -X POST http://localhost:8080/api/students/1/jobs/1/apply -H "Content-Type: application/json" -d "{}"
```

### Update application status example
```bash
curl -X PATCH http://localhost:8080/api/applications/1/status -H "Content-Type: application/json" -d "{\"status\":\"INTERVIEW\"}"
```

Example student JSON:
```json
{
  "name": "Riya Sharma",
  "email": "riya@example.com",
  "department": "CSE",
  "cgpa": 8.1,
  "skills": "java,sql,spring boot",
  "placed": false
}
```

Example job JSON:
```json
{
  "company": "Example Tech",
  "title": "Java Developer",
  "minCgpa": 7.0,
  "requiredSkills": "java,spring boot,sql"
}
```

## Notes / next improvements
- This is a functional prototype, not a production-ready placement platform. Authentication, role-based access, resume file handling, pagination, stronger validation, and tests should be added before real deployment.
- Skill matching is rule-based, not machine learning. A future version can add resume parsing and a separately trained placement prediction model, with consent and appropriate evaluation.
- H2 is used to keep setup simple. Replace it with MySQL for the final submission if required.
