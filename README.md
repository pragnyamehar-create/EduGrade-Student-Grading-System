# EduGrade — Student Grading System

A full-stack Student Grading System with a **vibrant light-theme frontend** and a **Java Spring Boot REST API backend** connected to **MySQL**.

---

## 🗂️ Project Structure

```
student-grading-system/
│
├── index.html                          ← Standalone frontend (open in browser)
│
└── backend/                            ← Java Spring Boot REST API
    ├── pom.xml                         ← Maven dependencies
    ├── src/main/
    │   ├── java/com/edugrade/
    │   │   ├── EduGradeApplication.java        ← Entry point
    │   │   ├── model/
    │   │   │   ├── User.java                   ← Users table entity
    │   │   │   ├── StudentProfile.java          ← Student profiles entity
    │   │   │   ├── Subject.java                ← Subjects entity
    │   │   │   └── Mark.java                   ← Marks entity
    │   │   ├── repository/
    │   │   │   ├── UserRepository.java
    │   │   │   ├── StudentProfileRepository.java
    │   │   │   ├── SubjectRepository.java
    │   │   │   └── MarkRepository.java
    │   │   ├── service/
    │   │   │   ├── AuthService.java             ← Register & login logic
    │   │   │   ├── StudentService.java          ← Student CRUD + grade calc
    │   │   │   ├── SubjectAndMarkService.java   ← Subject & mark operations
    │   │   │   └── GradeService.java            ← Grading logic
    │   │   ├── controller/
    │   │   │   ├── AuthController.java          ← /api/auth/**
    │   │   │   ├── StudentController.java       ← /api/students/**
    │   │   │   └── SubjectMarkGradeController.java ← /api/subjects, /marks, /grades
    │   │   ├── security/
    │   │   │   ├── JwtUtils.java               ← Generate & validate JWT
    │   │   │   ├── JwtAuthFilter.java           ← Intercept & validate requests
    │   │   │   └── UserDetailsServiceImpl.java  ← Load user from DB
    │   │   └── config/
    │   │       ├── SecurityConfig.java          ← CORS, JWT, route permissions
    │   │       ├── DataSeeder.java              ← Auto-seeds demo data
    │   │       └── GlobalExceptionHandler.java  ← Clean JSON error responses
    │   └── resources/
    │       ├── application.properties           ← DB, JWT, CORS config
    │       └── schema.sql                       ← MySQL schema (reference)
    └── src/test/
        └── java/com/edugrade/                   ← Test classes
```

---

## ⚡ Quick Start

### Option A — Browser Only (Zero Install)
```
Just open index.html in Chrome, Firefox, or Edge.
All data is stored in localStorage. No server needed.
```

### Option B — Full Stack (Java + MySQL)

#### Prerequisites
| Tool | Version |
|------|---------|
| Java JDK | 17+ |
| Maven | 3.8+ |
| MySQL | 8.0+ |

#### Step 1 — Set up MySQL
```sql
CREATE DATABASE edugrade_db CHARACTER SET utf8mb4;
CREATE USER 'edugrade'@'localhost' IDENTIFIED BY 'yourpassword';
GRANT ALL PRIVILEGES ON edugrade_db.* TO 'edugrade'@'localhost';
FLUSH PRIVILEGES;
```

#### Step 2 — Configure the backend
Edit `backend/src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/edugrade_db
spring.datasource.username=edugrade
spring.datasource.password=yourpassword

# Replace this with a long random string in production!
app.jwt.secret=YourSuperSecretJwtKeyAtLeast256BitsLong
```

#### Step 3 — Run the backend
```bash
cd backend
mvn clean install
mvn spring-boot:run
```
The API starts at **http://localhost:8080**  
Demo data is seeded automatically on first run.

#### Step 4 — Connect the frontend
Open `index.html` in a browser. The app currently uses localStorage — to connect it to the Java backend, replace the DB functions in `index.html` with `fetch()` calls to `http://localhost:8080/api/...` using the endpoints below.

---

## 🔑 Demo Credentials

> Click **"Need demo credentials?"** on the login screen to reveal them.

| Role | Email | Password |
|------|-------|----------|
| Admin | admin@school.edu | admin123 |
| Student | alice@school.edu | student123 |
| Student | bob@school.edu | student123 |

---

## 🔌 REST API Endpoints

All protected endpoints require:
```
Authorization: Bearer <JWT token>
```

### Auth
| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| POST | `/api/auth/login` | Public | Login → returns JWT |
| POST | `/api/auth/register` | Public | Register new account |

### Students
| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| GET | `/api/students` | Admin | All students with grades |
| GET | `/api/students/me` | Student | Own profile |
| GET | `/api/students/{id}` | Admin | Single student |
| GET | `/api/students/classes` | Admin | Distinct class names |
| GET | `/api/students/search?q=alice&class=10-A` | Admin | Search & filter |
| POST | `/api/students` | Admin | Create student |
| PUT | `/api/students/{id}` | Admin | Update student |
| DELETE | `/api/students/{id}` | Admin | Delete student |

### Subjects
| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| GET | `/api/subjects` | Authenticated | All subjects |
| POST | `/api/subjects` | Admin | Create subject |
| DELETE | `/api/subjects/{id}` | Admin | Delete subject |

### Marks
| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| GET | `/api/marks` | Admin | All marks |
| GET | `/api/marks/my` | Student | Own marks |
| POST | `/api/marks` | Admin | Save / update mark |

### Grades
| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| GET | `/api/grades` | Admin | All grade reports |
| GET | `/api/grades/my` | Student | Own grade report |
| GET | `/api/grades/{id}` | Admin | One student's grade |

---

## 🎓 Grading Scale

| Percentage | Grade | Description |
|------------|-------|-------------|
| 90 – 100 | **A** | Excellent |
| 75 – 89 | **B** | Good |
| 50 – 74 | **C** | Average |
| 0 – 49 | **F** | Fail |

---

## 🛡️ Security

- **BCrypt** (strength 12) for password hashing — passwords never stored plain
- **JWT** tokens with configurable expiry (default 24 hours)
- **Role-based access control** — ADMIN and STUDENT roles enforced at route level
- **CORS** configured for frontend origins
- **Input validation** on all request bodies (`@Valid`, `@NotBlank`, `@Email`, etc.)
- **Global exception handler** — no stack traces exposed to clients

---

## 🛠️ Tech Stack

| Layer | Technology |
|-------|-----------|
| Frontend | HTML5, CSS3, Vanilla JavaScript |
| Charts | Chart.js v4 |
| PDF Export | jsPDF v2.5 |
| Backend | Java 17, Spring Boot 3.2 |
| Security | Spring Security + JWT (jjwt) |
| ORM | Spring Data JPA + Hibernate |
| Database | MySQL 8.0 |
| Build | Maven |
| Boilerplate reduction | Lombok |

---

## 📦 Example API Usage

### Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@school.edu","password":"admin123"}'
```

### Get all students (with JWT)
```bash
curl http://localhost:8080/api/students \
  -H "Authorization: Bearer <your-jwt-token>"
```

### Enter a mark
```bash
curl -X POST http://localhost:8080/api/marks \
  -H "Authorization: Bearer <your-jwt-token>" \
  -H "Content-Type: application/json" \
  -d '{"studentId":2,"subjectId":1,"marks":88}'
```
