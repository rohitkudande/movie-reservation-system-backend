# 🎬 Movie Reservation System - Backend

A secure and scalable **Movie Reservation System Backend** built using **Spring Boot**, **Spring Security**, **JWT Authentication**, **Spring Data JPA**, and **MySQL**. This RESTful API enables users to browse movies, reserve seats, manage bookings, and provides an admin dashboard for theater and movie management.

---

## 🚀 Features

### 👤 User Features
- User Registration & Login
- JWT Authentication & Authorization
- Browse Available Movies
- View Show Timings
- Select Available Seats
- Book Movie Tickets
- View Booking History
- Secure Payment Request API

### 👨‍💼 Admin Features
- Admin Login
- Add, Update, Delete Movies
- Manage Theaters
- Manage Show Timings
- Manage Seats
- View Dashboard Statistics
- Revenue Reports
- Daily & Monthly Booking Reports
- Movie Performance Analytics
- Showtime Occupancy Reports

---

## 🛠️ Tech Stack

| Technology | Description |
|------------|-------------|
| Java 17 | Programming Language |
| Spring Boot 3 | Backend Framework |
| Spring Security | Authentication & Authorization |
| JWT | Token-Based Authentication |
| Spring Data JPA | ORM Framework |
| Hibernate | Database ORM |
| MySQL | Relational Database |
| Maven | Dependency Management |
| Swagger OpenAPI | API Documentation |

---

## 📂 Project Structure

```
src
 ├── controller
 ├── config
 ├── dto
 ├── entity
 ├── exception
 ├── repository
 ├── service
 ├── security
 └── MovieBookingBackendApplication.java
```

---

## 📦 Dependencies

- Spring Boot Starter Web
- Spring Boot Starter Data JPA
- Spring Boot Starter Security
- Spring Boot Validation
- Spring Boot Mail
- MySQL Connector
- JWT (JSON Web Token)
- Swagger OpenAPI
- Lombok

---

## 🔐 Authentication

The application uses **JWT (JSON Web Token)** for authentication.

### Authentication Flow

1. Register a new user
2. Login with email and password
3. Receive JWT Token
4. Include token in every protected API request

Example Header

```
Authorization: Bearer <your-jwt-token>
```

---

## 📋 Main REST APIs

### Authentication

| Method | Endpoint | Description |
|---------|----------|-------------|
| POST | /auth/register | Register User |
| POST | /auth/login | Login |

---

### Movies

| Method | Endpoint |
|---------|-----------|
| GET | /movies |
| GET | /movies/{id} |
| POST | /movies |
| PUT | /movies/{id} |
| DELETE | /movies/{id} |

---

### Bookings

| Method | Endpoint |
|---------|-----------|
| POST | /bookings |
| GET | /bookings/user |
| DELETE | /bookings/{id} |

---

### Seats

| Method | Endpoint |
|---------|-----------|
| GET | /seats/showtime/{id} |
| POST | /seats |

---

### Admin

- Dashboard Statistics
- Revenue Reports
- Movie Performance
- Daily Reports
- Monthly Reports
- Theater Management
- Showtime Management

---

## 💾 Database

Database: **MySQL**

Example Configuration

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/movie_booking
spring.datasource.username=root
spring.datasource.password=your_password

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

---

## ▶️ Running the Project

### Clone Repository

```bash
git clone https://github.com/yourusername/movie-reservation-system-backend.git
```

### Navigate

```bash
cd movie-reservation-system-backend
```

### Build

```bash
mvn clean install
```

### Run

```bash
mvn spring-boot:run
```

Application runs on

```
http://localhost:8080
```

---

## 📖 Swagger API Documentation

After running the application, open

```
http://localhost:8080/swagger-ui/index.html
```

---

## 📊 Reports Supported

- Daily Revenue Report
- Monthly Revenue Report
- Movie Performance Report
- Dashboard Statistics
- Showtime Occupancy
- Booking Analytics

---

## 🔒 Security

- JWT Authentication
- Password Encryption (BCrypt)
- Spring Security
- Role-Based Access Control (Admin/User)

---

## 📈 Future Enhancements

- Online Payment Gateway Integration
- Email Ticket Confirmation
- QR Code Based Ticket
- Seat Locking Mechanism
- Movie Reviews & Ratings
- Coupon & Discount System
- Docker Deployment
- Cloud Deployment (AWS/Render)

---

## 👨‍💻 Author

**Rohit Kudande**

- Java Full Stack Developer
- Spring Boot Developer
- React Developer

GitHub: https://github.com/rohitkudande

---

## ⭐ If you like this project

Give this repository a ⭐ on GitHub to support the project.
