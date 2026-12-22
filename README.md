
<h1 align="center">SKYPMS</h1>

<h3 align="center">Campus Placement Management System</h3>

<p align="center">
  A full-stack platform for managing and streamlining campus recruitment activities.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white"/>
  <img src="https://img.shields.io/badge/Spring_Boot-6DB33F?style=for-the-badge&logo=springboot&logoColor=white"/>
  <img src="https://img.shields.io/badge/Next.js-000000?style=for-the-badge&logo=nextdotjs&logoColor=white"/>
  <img src="https://img.shields.io/badge/MySQL-4479A1?style=for-the-badge&logo=mysql&logoColor=white"/>
  <img src="https://img.shields.io/badge/JWT-Authentication-black?style=for-the-badge&logo=jsonwebtokens"/>
</p>

<p align="center">
  <a href="https://skypms.vercel.app">
    <img src="https://img.shields.io/badge/Visit_Application-000000?style=for-the-badge&logo=vercel&logoColor=white"/>
  </a>
</p>

---

## 📌 Project Overview

SKYPMS is a full-stack web application developed to simplify campus placement management by bringing students, placement administrators and recruitment activities into a centralized platform.

The system manages the placement lifecycle, including company registration, placement drives, student eligibility verification, applications, interviews, offer letters and placement analytics.

It reduces manual administrative work and provides a structured, secure and transparent recruitment process.

---

## 🎯 Problem Statement

Traditional campus placement processes often rely on spreadsheets, emails, messaging platforms and manual record management.

This can lead to:

- Difficulty in managing student and company records.
- Manual verification of student eligibility.
- Delays in communicating placement opportunities.
- Inefficient application and interview tracking.
- Difficulty in generating placement reports.

SKYPMS addresses these challenges through a centralized digital platform.

---

## ✨ Key Features

### 👨‍💼 Administrator Module

- Administrative dashboard with placement statistics.
- Student profile management.
- Student filtering, searching and pagination.
- Company management.
- Placement drive creation and management.
- Configurable eligibility criteria.
- Dynamic application forms.
- Application status management.
- Interview scheduling.
- Offer letter management.
- Placement reports and analytics.
- Administrative audit logs.

### 🎓 Student Module

- Secure registration and login.
- Email OTP verification.
- Student profile management.
- Personalized student dashboard.
- Browse available placement drives.
- View placement eligibility.
- Apply for eligible placement opportunities.
- Save placement drives for later.
- Track application status.
- View interview schedules.
- Access offer letters.
- Receive notifications and email alerts.

### 🔔 Notification System

- Application submission notifications.
- Application status updates.
- Interview scheduling notifications.
- Email alerts for eligible students when new drives are created.
- In-application notification management.

### 📊 Placement Analytics

- Total student statistics.
- Placement and offer statistics.
- Highest package tracking.
- Placement performance visualization.
- Administrative reporting.

---

## 🛠️ Technology Stack

| Layer | Technologies |
|-------|-------------|
| Programming Language | Java 21, JavaScript |
| Backend | Spring Boot |
| Frontend | Next.js, React |
| Database | MySQL |
| ORM | Hibernate, Spring Data JPA |
| Security | Spring Security, JWT, BCrypt |
| Validation | Jakarta Bean Validation |
| File Storage | Cloudinary |
| Email Services | Spring Mail, Email OTP |
| Testing | JUnit, Mockito, H2 |
| Logging | SLF4J, Logback |
| Build Tools | Maven, npm |
| Version Control | Git, GitHub |
| Frontend Deployment | Vercel |

---

## 🏗️ System Architecture

```mermaid
flowchart TD
    A[Students and Administrators] --> B[Next.js Frontend]
    B -->|REST API and JWT| C[Spring Boot Backend]
    C --> D[Spring Security]
    D --> E[Controller Layer]
    E --> F[Service Layer]
    F --> G[Repository Layer]
    G --> H[(MySQL Database)]
    F --> I[Email and OTP Services]
    F --> J[Cloudinary Storage]
    F --> K[Notifications and Audit Logs]
```

The application follows a layered architecture that separates the user interface, business logic, security and database operations.

---

## 🔄 Placement Workflow

```mermaid
flowchart TD
    A[Admin Creates Placement Drive]
    A --> B[Configure Eligibility Criteria]
    B --> C[Identify Eligible Students]
    C --> D[Send Notifications]
    D --> E[Student Submits Application]
    E --> F[Admin Reviews Application]
    F --> G{Application Decision}
    G -->|Shortlisted| H[Schedule Interview]
    G -->|Rejected| I[Update Application Status]
    H --> J{Interview Result}
    J -->|Selected| K[Issue Offer Letter]
    J -->|Rejected| I
    K --> L[Update Placement Statistics]
```

---

## 🔐 Security Implementation

SKYPMS incorporates multiple security mechanisms:

- JWT-based stateless authentication.
- Role-based access control.
- BCrypt password hashing.
- Email OTP verification.
- OTP rate limiting.
- Protected REST API endpoints.
- Server-side input validation.
- Configurable CORS policies.
- Administrative audit logging.

Sensitive configuration values should be managed through environment variables and must not be committed to version control.

---

## 🗄️ Database Design

The database includes entities for managing:

- Users
- Students
- Companies
- Placement Drives
- Applications
- Dynamic Forms
- Form Fields
- Form Responses
- Notifications
- Interviews
- Offer Letters
- Saved Drives
- Audit Logs

Spring Data JPA and Hibernate are used for database persistence and entity relationship management.

---

## 📁 Project Structure

```text
SKYPMS/
│
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   └── resources/
│   │   └── test/
│   └── pom.xml
│
├── placement-hub/
│   ├── package.json
│   └── Frontend source files
│
├── .gitignore
└── README.md
```

---

## 🧪 Testing

The backend includes automated tests to validate application functionality and improve reliability.

Testing technologies:

- JUnit
- Mockito
- Spring Boot Test
- H2 Database

Testing areas include:

- Authentication and authorization.
- Controller functionality.
- Repository operations.
- Student management.
- Application management.
- Audit logging.
- OTP security and rate limiting.

---

## ⚙️ Getting Started

### Prerequisites

- Java JDK 21
- Maven
- Node.js
- npm
- MySQL
- Git

### 1. Clone the Repository

```bash
git clone https://github.com/Sivakumar4304/SKYPMS.git
cd SKYPMS
```

### 2. Configure the Backend

```bash
cd backend
```

Configure the required database, JWT, email and Cloudinary settings according to the backend configuration.

Do not expose passwords, API keys or other sensitive credentials.

### 3. Run the Backend

```bash
mvn spring-boot:run
```

### 4. Run the Frontend

Open another terminal from the repository root.

```bash
cd placement-hub
npm install
npm run dev
```

Open the frontend in your browser:

```text
http://localhost:3000
```

Ensure that the frontend API configuration points to the running backend.

### 5. Run Backend Tests

From the backend directory:

```bash
mvn test
```

---

## 🌐 Application Link

[Visit SKYPMS](https://skypms.vercel.app)

---

## 🚀 Future Enhancements

- AI-powered placement recommendations.
- Intelligent resume analysis.
- Advanced recruitment analytics.
- Enhanced recruiter collaboration.
- Automated interview assistance.
- Improved mobile experience.

---

## 👨‍💻 Development

SKYPMS originated as a collaborative academic project and was subsequently extended through continued individual development.

The project demonstrates practical experience in full-stack development, REST API design, database management, authentication, security, testing and software architecture.

### Developer

**Boda Prasanna Venkata Siva Kumar**

[![GitHub](https://img.shields.io/badge/GitHub-Sivakumar4304-181717?style=for-the-badge&logo=github)](https://github.com/Sivakumar4304)

[![LinkedIn](https://img.shields.io/badge/LinkedIn-Siva_Kumar_Boda-0077B5?style=for-the-badge&logo=linkedin)](https://www.linkedin.com/in/siva-kumar-boda-463b50324/)

[View All Contributors](https://github.com/Sivakumar4304/SKYPMS/graphs/contributors)

---

<p align="center">
  <b>SKYPMS — Simplifying Campus Recruitment Through Technology</b>
</p>
