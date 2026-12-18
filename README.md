# Smart Hospital Management

A Spring Boot application for managing hospital patients, doctors, and prioritized appointment queues, featuring both a server-rendered Thymeleaf web UI and RESTful JSON APIs backed by MySQL.

## Tech Stack

- **Java:** 21
- **Framework:** Spring Boot 3.5.0 (Spring Web, Spring Data JPA, Spring Security, Thymeleaf)
- **Database:** MySQL (`mysql-connector-j`)
- **Utilities:** Lombok 1.18.48
- **Build Tool:** Maven (via included Maven Wrapper `mvnw` / `mvnw.cmd`)
- **Testing:** JUnit 5, Spring Boot Test, Spring Security Test (`MockMvc` / `@WebMvcTest`)

---

## Features

- **Role-Based Authentication & Registration:** Separate Thymeleaf login (`/login`) and registration (`/register`) pages using Spring Security, BCrypt password hashing, and role-based access control (`ADMIN`, `DOCTOR`, `PATIENT`).
- **Patient Management:** Register patients with duplicate email and phone number checks, and view all registered patients (`ADMIN`, `DOCTOR`).
- **Doctor Management:** Register doctors with specialization and consultation fees (`ADMIN`), view available doctors, and toggle doctor availability (`ADMIN`, `DOCTOR`).
- **Appointment Booking & Lookup:** Book appointments for available doctors with double-booking prevention per `(doctor, date, time)` slot and lookup appointments by token/appointment ID.
- **Priority Appointment Queue:** View daily queues filtered to active (`BOOKED` and `WAITING`) appointments, automatically ordered with **emergency** cases first, then by appointment time and token ID.
- **Status Lifecycle Tracking:** Transition appointments across `BOOKED`, `WAITING`, `INPROGRESS`, `COMPLETED`, and `CANCELLED` (`ADMIN`, `DOCTOR`).
- **Dual Interface:** Use the built-in Thymeleaf web interface or integrate via `/api/**` REST endpoints.

---

## Getting Started

### Prerequisites

- **JDK 21**
- **MySQL 8.x** running locally on port `3306`
- Maven (optional, `./mvnw` / `mvnw.cmd` is included)

### Configuration

Database settings are defined in `src/main/resources/application.properties`:

```properties
spring.application.name=smarthospitalmanagment

spring.datasource.url=jdbc:mysql://localhost:3306/HospitalManagment?createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=root123

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

Update `spring.datasource.username` and `spring.datasource.password` to match your local MySQL credentials. The `HospitalManagment` database will be created automatically on startup if it does not exist.

### Running the Application

**Using Maven Wrapper (Windows PowerShell / CMD):**
```powershell
.\mvnw.cmd spring-boot:run
```

**Using Maven Wrapper (Linux / macOS):**
```bash
./mvnw spring-boot:run
```

**Using an IDE:**
Open `pom.xml` in IntelliJ IDEA (or another Java IDE) and run `SmarthospitalmanagmentApplication`.

Once started, the application is available at `http://localhost:8080` (unauthenticated browser requests redirect to `/login`).

### Default Seeded Account & Roles

On first startup, `DataInitializer` seeds a default administrator account if none exists:
- **Username:** `admin`
- **Password:** `admin123`
- **Role:** `ADMIN`

You can also register new **Patient** accounts at `/register` (or `POST /api/auth/register`). Only one Admin exists, and Doctors are created by Admin when registering a doctor:

| Role | Post-Login Landing | Access Summary |
| :--- | :--- | :--- |
| `ADMIN` | `/` (Queue) | Single seeded account (`admin` / `admin123`); views queue, all patients & doctors, registers patients & doctors (with login credentials), manages all appointments, and marks appointment status (`COMPLETED`, etc.) |
| `DOCTOR` | `/doctor` | Login only (account created by Admin); views his own appointments and marks himself available or unavailable |
| `PATIENT` | `/appointments` | Self-registers & logs in; views available doctors, books appointments for himself, and views his existing appointments |

---

## Web UI Routes

| Route | Method | Access | Description |
| :--- | :--- | :--- | :--- |
| `/login` | `GET` / `POST` | Public | Standalone Thymeleaf login page |
| `/register` | `GET` / `POST` | Public | Standalone Thymeleaf patient registration page |
| `/logout` | `POST` | Authenticated | Sign out and invalidate session |
| `/access-denied` | `GET` | Authenticated | 403 Access Denied page |
| `/` | `GET` | `ADMIN` | Appointment Queue dashboard (optional `?date=YYYY-MM-DD`, defaults to today) |
| `/patients` | `GET` / `POST` | `ADMIN` | Register a new patient and view all registered patients |
| `/doctors` | `GET` | `ADMIN`, `PATIENT` | Admin sees all doctors; Patient sees only available doctors |
| `/doctors` | `POST` | `ADMIN` | Register a new doctor (and create their `DOCTOR` login) |
| `/doctors/{id}/availability` | `POST` | `ADMIN` | Toggle a doctor's availability (`available=true\|false`) |
| `/doctor` | `GET` | `DOCTOR` | Doctor dashboard showing his own appointments and availability toggle |
| `/doctor/availability` | `POST` | `DOCTOR` | Toggle his own availability (`available=true\|false`) |
| `/appointments` | `GET` / `POST` | `ADMIN`, `PATIENT` | Patient books & views own appointments; Admin manages all appointments |
| `/appointments/{id}/status` | `POST` | `ADMIN` | Mark appointment status (`COMPLETED`, `CANCELLED`, etc.) |

---

## REST API Reference

`/api/**` endpoints use HTTP Basic Auth (or an authenticated session cookie) and return `401 Unauthorized` when unauthenticated (except `POST /api/auth/register`).

### Authentication

- **Register User**
  - `POST /api/auth/register` *(Public)*
  - Request body:
    ```json
    {
      "fullName": "Rahul Verma",
      "username": "rahul",
      "email": "rahul@example.com",
      "password": "secret123",
      "confirmPassword": "secret123",
      "role": "PATIENT"
    }
    ```
  - Returns `UserResponse` (`id`, `username`, `fullName`, `email`, `role`).

### Patients

- **Register Patient**
  - `POST /api/patients` *(also mapped at `/api/patients/reg`, `/patient`, and `/patient/reg`)*
  - Request body:
    ```json
    {
      "patientName": "Rahul",
      "gender": "Male",
      "patientAge": 22,
      "address": "Bhopal",
      "phoneNo": "9876543210",
      "email": "rahul@example.com"
    }
    ```
  - Returns `PatientResponse` with generated `id`.

### Doctors

- **Register Doctor**
  - `POST /api/doctors`
  - Request body:
    ```json
    {
      "doctorName": "Dr Sharma",
      "doctorSpecialization": "Cardiology",
      "phoneNo": "9876543211",
      "fees": 500
    }
    ```
  - Returns `DoctorResponse` (`available` defaults to `true`).

- **List Available Doctors**
  - `GET /api/doctors`
  - Returns all doctors where `available` is `true`.

- **Update Doctor Availability**
  - `PUT /api/doctors/{id}/availability`
  - Request body:
    ```json
    {
      "available": false
    }
    ```

### Appointments

- **Book Appointment**
  - `POST /api/appointments`
  - Request body:
    ```json
    {
      "patientId": 1,
      "doctorId": 1,
      "appointmentDate": "2026-12-18",
      "appointmentTime": "10:00",
      "emergency": true
    }
    ```
  - Returns `AppointmentResponse` with `id`, `tokenNumber` (same as `id`), and `status` (`BOOKED`).

- **Get Appointment by ID / Token**
  - `GET /api/appointments/{id}`

- **Update Appointment Status**
  - `PUT /api/appointments/{id}/status`
  - Request body:
    ```json
    {
      "status": "COMPLETED"
    }
    ```
  - Allowed statuses: `BOOKED`, `WAITING`, `INPROGRESS`, `COMPLETED`, `CANCELLED`.

- **Get Daily Priority Queue**
  - `GET /api/appointments/queue?date=2026-12-18`
  - `date` query parameter is optional (ISO format `YYYY-MM-DD`; defaults to current date).
  - Returns `BOOKED` and `WAITING` appointments ordered by `emergency DESC`, `appointmentTime ASC`, `id ASC`.

---

## Business Rules & Notes

- **Token Number:** The generated appointment `id` serves as the `tokenNumber`.
- **Slot Uniqueness:** A unique constraint on `(doctor_id, appointment_date, appointment_time)` prevents double-booking a doctor at the same date and time. Cancelled slots remain stored and reserved.
- **Specialization:** Stored as a plain string field (`doctorSpecialization`).
- **Security & Error Handling:** Spring Security enforces role-based access control across MVC routes and REST endpoints using BCrypt password encoding (`SecurityConfig`). REST endpoints use HTTP Basic / session auth and default Spring Boot error handling, while the Thymeleaf UI displays error banners via redirect flash attributes.

---

## Project Structure

```text
src/
├── main/
│   ├── java/com/hcl/smarthospitalmanagment/
│   │   ├── SmarthospitalmanagmentApplication.java
│   │   ├── Enum/          # AppointmentStatus enum
│   │   ├── controller/    # REST controllers & Thymeleaf WebController
│   │   ├── dto/           # Request & response DTOs
│   │   ├── entity/        # JPA entities (Patient, Doctor, Appointment)
│   │   ├── repository/    # Spring Data JPA repositories
│   │   └── service/       # Service interfaces & implementations
│   └── resources/
│       ├── application.properties
│       ├── static/        # style.css
│       └── templates/     # Thymeleaf views (index, patients, doctors, appointments, fragments)
└── test/
    └── java/com/hcl/smarthospitalmanagment/
        ├── SmarthospitalmanagmentApplicationTests.java
        └── controller/WebControllerTest.java
```

---

## Running Tests

Run the MVC and auth unit tests (uses mocked services/repositories, no MySQL required):

```powershell
.\mvnw.cmd test -Dtest="WebControllerTest,AuthControllerTest,AuthServiceImplTest"
```

Run the full test suite (requires a running MySQL instance matching `application.properties` for `SmarthospitalmanagmentApplicationTests`):

```powershell
.\mvnw.cmd test
```
