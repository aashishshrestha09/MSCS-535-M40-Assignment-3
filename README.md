# Secure Software Development (MSCS-535-M40) - Assignment 3

![Java Version](https://img.shields.io/badge/Java-17-blue)
![Build Status](https://img.shields.io/badge/build-passing-brightgreen)

## Table of Contents

1. [Overview](#overview)
2. [Features](#features)
3. [Project Structure](#project-structure)
4. [Quick Start](#quick-start)
5. [Automated Tests](#automated-tests)
6. [Endpoint Examples](#endpoint-examples)
7. [Java Code Samples](#java-code-samples)

## Overview

This project demonstrates secure application layer protections using Spring Boot, including input validation, output encoding, and a one-time pad encryption example. It uses an H2 in-memory database for demonstration.

## Features

- Secure login REST API (`/login`) with JDBC-backed authentication
- User credentials stored in H2 in-memory database
- One-time pad encryption endpoints (`/otp`, `/otp/generate`)
- Input validation and basic security
- Academic documentation and APA references

## Project Structure

```
.
├── docs/
│   └── screenshots/
│       ├── login-blank.png
│       ├── login-fail.png
│       ├── login-malicious.png
│       ├── login-success.png
│       ├── otp-auto-good.png
│       ├── otp-good.png
│       ├── otp-long.png
│       └── otp-short.png
├── pom.xml
├── README.md
├── test_endpoints.sh
└── src/
    ├── main/
    │   ├── java/com/example/secureapp/
    │   │   ├── controller/LoginController.java
    │   │   ├── model/User.java
    │   │   ├── repository/UserRepository.java
    │   │   ├── service/OneTimePadService.java
    │   │   └── SecureAppApplication.java
    │   └── resources/
    │       ├── application.properties
    │       └── import.sql
    └── test/
        └── java/com/example/secureapp/LoginControllerTest.java
```

## Quick Start

1. **Build the project:**
   ```sh
   mvn clean package
   ```
2. **Start the Spring Boot app:**
   ```sh
   mvn spring-boot:run
   ```
3. **Default user:**
   - Username: `student`
   - Password: `securepass`
   - You can add more users by editing `src/main/resources/import.sql`.

## Automated Tests

You can run automated unit and integration tests for the application using Maven:

```sh
mvn test
```

This will execute all JUnit tests in `src/test/java/com/example/secureapp/LoginControllerTest.java`, covering:

- Successful login
- Failed login
- OTP encryption

## Endpoint Examples

### Login

**Screenshots:**

| Case                | Screenshot                                               |
| ------------------- | -------------------------------------------------------- |
| Good credentials    | ![Login Success](docs/screenshots/login-success.png)     |
| Wrong credentials   | ![Login Fail](docs/screenshots/login-fail.png)           |
| Missing/blank input | ![Login Blank](docs/screenshots/login-blank.png)         |
| Malicious input     | ![Login Malicious](docs/screenshots/login-malicious.png) |

**Good case:**

```sh
curl -X POST -d "username=student&password=securepass" http://localhost:8080/login
# Response: { "status": "success", "message": "Login successful" }
```

**Bad case (wrong credentials):**

```sh
curl -X POST -d "username=bad&password=wrong" http://localhost:8080/login
# Response: { "status": "fail", "message": "Login failed" }
```

**Bad case (missing/blank input):**

```sh
curl -X POST -d "username=&password=" http://localhost:8080/login
# Response: { "status": "error", "message": "Invalid input." }
```

**Bad case (malicious input):**

```sh
curl -X POST -d "username=<script>alert(1)</script>&password=123" http://localhost:8080/login
# Response: { "status": "fail", "message": "Login failed" }
```

### OTP Encryption (manual key)

**Screenshots:**

| Case               | Screenshot                                           |
| ------------------ | ---------------------------------------------------- |
| Good case          | ![OTP Good](docs/screenshots/otp-good.png)           |
| Key too short      | ![OTP Short](docs/screenshots/otp-short.png)         |
| Key too long       | ![OTP Long](docs/screenshots/otp-long.png)           |
| Good case Auto Key | ![OTP Auto Good](docs/screenshots/otp-auto-good.png) |

**Good case:**

```sh
curl -X POST -d "text=MY NAME IS UNKNOWN&key=RBJIGILZUSIGJHFNUZ" http://localhost:8080/otp
# Response: (hex cipher)
```

**Bad case (key too short):**

```sh
curl -X POST -d "text=MY NAME IS UNKNOWN&key=SHORTKEY" http://localhost:8080/otp
# Response: Key must be same length as text.
```

**Bad case (key too long):**

```sh
curl -X POST -d "text=MY NAME IS UNKNOWN&key=TOOLONGKEYTOOLONGKEY" http://localhost:8080/otp
# Response: Key must be same length as text.
```

### OTP Encryption (auto key and cipher generation)

**Screenshots:**

| Case      | Screenshot                                           |
| --------- | ---------------------------------------------------- |
| Good case | ![OTP Auto Good](docs/screenshots/otp-auto-good.png) |

**Good case:**

```sh
curl -X POST -d "text=MY NAME IS UNKNOWN" http://localhost:8080/otp/generate
# Response:
# {
#   "text": "MY NAME IS UNKNOWN",
#   "key": "RANDOMKEYOF17CHARS",
#   "cipher": "ENCRYPTEDHEX"
# }
```

## Java Code Samples

**Secure Application Layer (Layer 7) Protection:**

- See `LoginController.java` for input validation, output encoding, and REST API best practices.
- See `User.java` and `UserRepository.java` for JDBC-backed authentication using Spring Data JPA.

**One-Time Pad Encryption:**

- See `OneTimePadService.java` for Java implementation of OTP encryption and decryption.
