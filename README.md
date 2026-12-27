<div align="center">

# 🎓 Student Management System
### *Full-Stack Student, Course & Enrollment Management Platform with RBAC, REST API & Swagger UI*

[![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.4.5-6DB33F?style=for-the-badge&logo=spring-boot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Spring Security](https://img.shields.io/badge/Spring_Security-6-6DB33F?style=for-the-badge&logo=springsecurity&logoColor=white)](https://spring.io/projects/spring-security)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1?style=for-the-badge&logo=mysql&logoColor=white)](https://www.mysql.com/)
[![OpenAPI](https://img.shields.io/badge/Swagger_UI-OpenAPI_3-85EA2D?style=for-the-badge&logo=swagger&logoColor=black)](https://swagger.io/)
[![Tests](https://img.shields.io/badge/Tests-21_Passing_(H2)-10b981?style=for-the-badge&logo=junit5&logoColor=white)](#-testing)
[![Docker](https://img.shields.io/badge/Docker-Ready-2496ED?style=for-the-badge&logo=docker&logoColor=white)](#-deploy-on-render--filessio)
[![License: MIT](https://img.shields.io/badge/License-MIT-6366f1?style=for-the-badge)](LICENSE)

<br/>

**A full-stack academic administration platform built with Spring Boot 3, Spring Security 6 (RBAC), MySQL, Thymeleaf, REST APIs with OpenAPI/Swagger UI, and an automated H2 test suite.**

[Features](#-feature-highlights) • [Architecture](#-system-architecture) • [Quick Start](#-quick-start) • [Demo Credentials](#-default-credentials) • [REST API](#-rest-api--swagger-ui) • [Testing](#-testing) • [Deployment](#-deploy-on-render--filessio)

</div>

---

## 🌟 Overview

The **Student Management System** streamlines student registration, course catalog management, multi-course enrollment, tuition fee calculation, and role-secured self-service portals. It exposes **both** a modern server-rendered Thymeleaf web application (dark sidebar + indigo/violet design system) **and** a documented `/api/v1` REST API secured with stateless HTTP Basic authentication.

---

## ⚡ Feature Highlights

### 1. 🔐 Role-Based Access Control (RBAC) & Student Portal
- Separate security chains in Spring Security 6:
  - **Web UI (`@Order(2)`):** Form login, session management, CSRF protection, role-based post-login redirects, and custom `403` / `404` / `500` pages.
  - **REST API (`@Order(1)`):** Stateless HTTP Basic authentication with structured JSON `401` / `403` error bodies.
- **`ADMIN` Portal:** Full access to analytics dashboard, students, courses, enrollments, and Swagger UI.
- **`STUDENT` Portal:** Dedicated read-only self-service views (`/student/dashboard`, `/student/courses`, `/student/profile`) showing the student's own enrolled courses, total tuition, and enrollment status against the course catalog.

### 2. 📊 Analytics Dashboard
- Live counts of **active** students and **active** courses (consistent with list views).
- **Top Performing Course** computed efficiently via JPQL `GROUP BY` (no in-memory `findAll()`).
- **Recently Enrolled Students** sorted by actual `Enrollment.enrolledDate DESC` using two-step ID pagination + `JOIN FETCH` (avoids Hibernate `HHH90003004` in-memory pagination).

### 3. 👨‍🎓 Student & Course Management
- Create, view, edit, and **soft-delete (Deactivate / Reactivate)** students and courses.
- Case-insensitive **keyword search** (student name/email, course name/code) and **status filter** (`Active`, `Inactive`, `All Status`) with filter-preserving pagination.
- Server-side uniqueness checks (email & course code) and strict DTO validation (`@Email`, phone `@Pattern`, `@DecimalMin`, `@Digits`, `@Size`).

### 4. 📝 Multi-Course Enrollment & Billing
- Live client-side tuition calculator while selecting multiple courses.
- Database-level unique constraint (`uk_enrollment_student_course`) on `(student_id, course_id)` plus transactional deduplication of submitted `courseIds`.
- **Unenroll** individual courses directly from the student enrollment details page with automatic redirect when the last course is removed.

### 5. 🧩 `/api/v1` REST API & OpenAPI / Swagger UI
- Documented with **springdoc-openapi (`2.8.6`)** at `/swagger-ui.html` (OpenAPI JSON at `/v3/api-docs`).
- Dedicated `ApiExceptionHandler` returning structured JSON errors (`timestamp`, `status`, `error`, `message`, `fieldErrors`).

---

## 🏗️ System Architecture

```mermaid
graph TD
    Client([🌐 Browser / API Client]) --> Security[🛡️ Spring Security 6 Dual Filter Chains]
    Security -->|Form + CSRF| WebCtrl[🎮 MVC Controllers + Thymeleaf]
    Security -->|HTTP Basic / Stateless| RestCtrl[🔌 REST API Controllers /api/v1]
    RestCtrl -.-> Swagger[📘 OpenAPI / Swagger UI]

    WebCtrl --> Service[⚙️ Transactional Service Layer]
    RestCtrl --> Service
    Service --> Mapper[🔄 ModelMapper & DTO Validation]
    Service --> Repo[🗄️ Spring Data JPA Repositories]
    Repo --> DB[(🛢️ MySQL 8.0 / H2 in Tests)]
```

---

## 🛠️ Technology Stack

| Layer | Technology |
|---|---|
| **Language & Runtime** | Java 21 (LTS) |
| **Framework** | Spring Boot 3.4.5 |
| **Security** | Spring Security 6 (BCrypt, RBAC, CSRF, HTTP Basic) |
| **Persistence** | Spring Data JPA / Hibernate 6, HikariCP |
| **Database** | MySQL 8.0 (Runtime) • H2 MySQL Mode (Tests) |
| **Web UI** | Thymeleaf 3.1, Spring Security Extras, Bootstrap 5.3, Custom CSS |
| **API Docs** | springdoc-openapi-starter-webmvc-ui 2.8.6 (OpenAPI 3 / Swagger UI) |
| **Validation & Mapping** | Jakarta Validation (Hibernate Validator), ModelMapper 3.2.3 |
| **Testing** | JUnit 5, Mockito, Spring Boot Test, MockMvc |
| **Containerization** | Multi-stage Dockerfile (Eclipse Temurin 21 Alpine) |

---

## 🚀 Quick Start

### Prerequisites
- **JDK 21+**
- **MySQL 8.0+** (or skip local MySQL just to run the automated test suite)

### 1. Clone the repository
```bash
git clone <your-repo-url>
cd student-management-system/studentmanagement
```

### 2. Run locally
Configuration is externalized via environment variables in `src/main/resources/application.properties`:

| Variable | Default | Purpose |
|---|---|---|
| `PORT` | `8080` | Server port |
| `SPRING_DATASOURCE_URL` | `jdbc:mysql://localhost:3306/student_mgmt_db?createDatabaseIfNotExist=true&serverTimezone=UTC` | JDBC URL |
| `SPRING_DATASOURCE_USERNAME` | `root` | DB username |
| `SPRING_DATASOURCE_PASSWORD` | *(empty)* | DB password |
| `DB_POOL_SIZE` | `3` | HikariCP max pool size |
| `THYMELEAF_CACHE` | `false` | Enable template caching (`true` in prod) |
| `APP_ADMIN_USERNAME` / `APP_ADMIN_PASSWORD` | `Admin` / `admin@123` | Seeded admin login |
| `APP_STUDENT_USERNAME` / `APP_STUDENT_PASSWORD` | `student` / `student@123` | Seeded demo student login |

**PowerShell (Windows):**
```powershell
$env:SPRING_DATASOURCE_PASSWORD="your_mysql_password"
.\mvnw.cmd spring-boot:run
```

**macOS / Linux:**
```bash
SPRING_DATASOURCE_PASSWORD=your_mysql_password ./mvnw spring-boot:run
```

> **Note:** Enable the `local` Spring profile (`-Dspring-boot.run.profiles=local`) if you also want rolling file logs written to `./logs/studentmanagement.log`. By default, logs go to stdout (cloud/container friendly).

---

## 🔑 Default Credentials

On startup, `DataIntializer` seeds sample courses (8), students (15), enrollments (25), and two demo accounts:

| Role | Username | Password | Landing Page |
|---|---|---|---|
| **ADMIN** | `Admin` | `admin@123` | `/dashboard` |
| **STUDENT** *(linked to Aarav Sharma)* | `student` | `student@123` | `/student/dashboard` |

- Login URL: `http://localhost:8080/login`
- Swagger UI: `http://localhost:8080/swagger-ui.html`

> Override `APP_ADMIN_PASSWORD` and `APP_STUDENT_PASSWORD` via environment variables before exposing this app publicly.

---

## 🔌 REST API & Swagger UI

Interactive documentation is available at **`/swagger-ui.html`** (click **Authorize** and enter `Admin` / `admin@123` or `student` / `student@123`).

| Method | Endpoint | Access | Description |
|---|---|---|---|
| `GET` | `/api/v1/dashboard/stats` | `ADMIN` | Dashboard metrics summary |
| `GET` | `/api/v1/students?page=&size=&keyword=&status=` | `ADMIN` | Search, filter & paginate students |
| `GET` | `/api/v1/students/{id}` | `ADMIN` | Get student by ID |
| `POST` | `/api/v1/students` | `ADMIN` | Create student (`201` / `400` / `409`) |
| `PUT` | `/api/v1/students/{id}` | `ADMIN` | Update student |
| `PATCH` | `/api/v1/students/{id}/toggle-status` | `ADMIN` | Deactivate or reactivate student |
| `GET` | `/api/v1/courses?page=&size=&keyword=&status=` | `ADMIN`, `STUDENT` | Search, filter & paginate courses |
| `GET` | `/api/v1/courses/{id}` | `ADMIN`, `STUDENT` | Get course by ID |
| `POST` | `/api/v1/courses` | `ADMIN` | Create course (`201` / `400` / `409`) |
| `PUT` | `/api/v1/courses/{id}` | `ADMIN` | Update course |
| `PATCH` | `/api/v1/courses/{id}/toggle-status` | `ADMIN` | Deactivate or reactivate course |
| `GET` | `/api/v1/enrollments?page=&size=&keyword=` | `ADMIN` | List & search enrolled students |
| `GET` | `/api/v1/enrollments/students/{studentId}` | `ADMIN` | Student course & fee breakdown |
| `POST` | `/api/v1/enrollments` | `ADMIN` | Enroll student into courses (`201`) |
| `DELETE` | `/api/v1/enrollments/students/{studentId}/courses/{courseId}` | `ADMIN` | Unenroll student from course (`204`) |

---

## 🗺️ Web Route Directory

| Route | Method | Access | Purpose |
|---|:---:|:---:|---|
| `/` | `GET` | Public | Smart redirect to `/login`, `/dashboard`, or `/student/dashboard` |
| `/login` | `GET` | Public | Login portal |
| `/dashboard` | `GET` | `ADMIN` | Analytics dashboard & recent enrollments |
| `/students/list` | `GET` | `ADMIN` | Searchable, status-filtered student directory |
| `/students/new` • `/students/save` | `GET` • `POST` | `ADMIN` | Create student |
| `/students/{id}` • `/students/{id}/edit` • `/students/{id}/update` | `GET` • `GET` • `POST` | `ADMIN` | View & edit student |
| `/students/{id}/toggle-status` | `POST` | `ADMIN` | Deactivate / reactivate student |
| `/course/list` | `GET` | `ADMIN` | Searchable, status-filtered course catalog |
| `/course/new` • `/course` | `GET` • `POST` | `ADMIN` | Create course |
| `/course/{id}` • `/course/{id}/edit` • `/course/{id}/update` | `GET` • `GET` • `POST` | `ADMIN` | View & edit course |
| `/course/{id}/toggle-status` | `POST` | `ADMIN` | Deactivate / reactivate course |
| `/enrollments/showEnroll` • `/enrollments/enrollCourse` | `GET` • `POST` | `ADMIN` | Multi-course enrollment & live fee estimator |
| `/enrollments/enrollmentList` | `GET` | `ADMIN` | Searchable enrolled students ledger |
| `/enrollments/getStudentEnrollmentDetails/{id}` | `GET` | `ADMIN` | Itemized tuition breakdown |
| `/enrollments/{studentId}/courses/{courseId}/unenroll` | `POST` | `ADMIN` | Remove course from student enrollment |
| `/student/dashboard` | `GET` | `STUDENT` | Student's own courses & tuition summary |
| `/student/courses` | `GET` | `STUDENT` | Active course catalog with enrollment status |
| `/student/profile` | `GET` | `STUDENT` | Read-only student profile |
| `/swagger-ui.html` • `/v3/api-docs` | `GET` | Public | OpenAPI 3 / Swagger UI |

---

## 🧪 Testing

The test suite uses an **H2 in-memory database** (`MODE=MySQL`), so no local MySQL installation is needed:

```bash
cd studentmanagement
./mvnw test
```

**21 tests passing:**
- `StudentServiceImplTest` — `404` handling, status toggle, keyword/status filter normalization
- `EnrollmentServiceImplTest` — duplicate `courseIds` deduplication, unenroll `404` & remaining-count behavior, total fee calculation
- `SecurityAndControllerTest` — `/` routing, role-based login redirects, RBAC `403` isolation, `404` pages, CSRF + validation errors
- `RestApiAndSwaggerTest` — `/v3/api-docs`, `/swagger-ui.html`, `401` JSON, `STUDENT` RBAC on `/api/v1/**`, full student + enrollment API lifecycle (`201`, `409`, `400`, `404`, `200`, `204`)
- `StudentmanagementApplicationTests` — Spring context bootstrap on H2

---

## ☁️ Deploy on Render + Filess.io

A multi-stage Java 21 `Dockerfile` (sized for Render's 512 MB free tier with `-XX:MaxRAMPercentage=70.0`) is included under `studentmanagement/`.

1. Create a MySQL database on [Filess.io](https://filess.io/) and copy host, port, database name, username, and password.
2. On **Render → New → Web Service**, connect this repo with:
   - **Root Directory:** `studentmanagement`
   - **Runtime:** `Docker`
   - **Instance Type:** `Free`
   - **Health Check Path:** `/login`
3. Set these Environment Variables:
   - `SPRING_DATASOURCE_URL` = `jdbc:mysql://<host>:<port>/<db_name>?serverTimezone=UTC&allowPublicKeyRetrieval=true&useSSL=false`
   - `SPRING_DATASOURCE_USERNAME` = `<username>`
   - `SPRING_DATASOURCE_PASSWORD` = `<password>`
   - `THYMELEAF_CACHE` = `true`
   - `APP_ADMIN_USERNAME` / `APP_ADMIN_PASSWORD` = `<strong_credentials>`
   - `APP_STUDENT_USERNAME` / `APP_STUDENT_PASSWORD` = `<demo_student_credentials>`

---

## 📄 Attribution & License

Originally created by **Anushka Singh** under the [MIT License](LICENSE) — enhanced with RBAC, Student Portal, search/filtering/unenroll workflows, `/api/v1` REST API + Swagger UI, automated H2 tests, and Docker/Render deployment support.
