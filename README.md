# Smart Hospital Management
Java 21, Spring Boot 3.5.0, MySQL. Open pom.xml in IntelliJ, set MySQL password in application.properties, run application.

POST /api/patients
```json
{"patientName":"Rahul","gender":"Male","patientAge":22,"address":"Bhopal","phoneNo":"9876543210","email":"rahul@example.com"}
```
POST /api/doctors
```json
{"doctorName":"Dr Sharma","doctorSpecialization":"Cardiology","phoneNo":"9876543211","fees":500}
```
GET /api/doctors

POST /api/appointments (use returned IDs)
```json
{"patientId":1,"doctorId":1,"appointmentDate":"2026-12-18","appointmentTime":"10:00","emergency":true}
```
GET /api/appointments/1

PUT /api/appointments/1/status with {"status":"COMPLETED"}

GET /api/appointments/queue?date=2026-12-18 (defaults to today)

PUT /api/doctors/1/availability with {"available":false}

Specialization remains a string as in original project. Token is appointment ID. Cancelled slots remain reserved. No authentication. Runtime exceptions use default Spring error handling.
