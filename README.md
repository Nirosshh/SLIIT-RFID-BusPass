# 🚌 RFID-Based Bus and Train Pass System

A full-stack IoT system that modernises the student bus and train pass process in Sri Lanka. Instead of paper-based monthly passes, students receive a **permanent RFID card** that is scanned on buses and trains for automated pass verification.

> **Design Project — EC3061 | SLIIT — Electrical & Electronic Engineering**  
> **Author:** Niroshan S | **Student ID:** EN19361932 | **Year:** 2021

---

## 🎯 Problem Statement

In Sri Lanka, school students receive government-subsidised bus and train passes. The current system is **entirely manual** — students queue at schools every month, teachers manage paperwork, and paper passes get lost or damaged. This project proposes an **IoT-based RFID pass system** to eliminate all of that.

---

## 🏗️ System Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                     COMPLETE SYSTEM FLOW                        │
└─────────────────────────────────────────────────────────────────┘

  [Student]                [IoT Device]              [Backend]
     │                    ESP32 + RFID               Spring Boot
     │                    + SIM800L                  + MySQL
     │                         │                         │
  Registers ──────────────────────────────────────► UI Service
  online                       │                    REST API
  (one time)                   │                    Port 8080
                               │                         │
  Gets RFID card               │                         │
  (permanent)                  │                         │
                               │                         │
  Taps card ──────────────►  Reads UID               MQTT Service
  on bus/train                 │                         │
                               │  Publish UID            │
                               │  ──────────────────►    │
                               │  topic: "ttestout"  Receives scan
                               │                         │
                               │                    Looks up student
                               │                    in MySQL DB
                               │                         │
                               │  ◄──────────────────    │
                               │  Pass details sent  Publishes back
                               │  topic: "ttestin"       │
                               │                         │
  Pass verified ◄──────── Displays result
  ✅ Valid pass                on screen
```

---

## 📦 Repository Structure

```
SLIIT-RFID-BusPass/
│
├── ui-service/                      # Spring Boot — Student Registration REST API
│   ├── Try10Application.java        # Entry point
│   ├── Student.java                 # JPA entity (id, name, email, password)
│   ├── StudentController.java       # REST endpoints (GET/POST/PUT/DELETE)
│   ├── StudentService.java          # Business logic layer
│   ├── StudentRepository.java       # JPA database interface
│   └── application.properties      # MySQL connection config
│
├── mqtt-service/                    # Spring Boot — IoT MQTT Bridge
│   ├── DemoApplication.java         # Entry point
│   ├── MqttConfig.java              # Broker connection configuration
│   ├── MqttPushClient.java          # MQTT connect / publish / subscribe
│   ├── PushCallback.java            # RFID scan event handler (CORE LOGIC)
│   ├── TestController.java          # REST bridge → formats & publishes pass data
│   ├── UseRunnable.java             # Async HTTP caller (MQTT → REST bridge)
│   ├── Student.java                 # JPA entity with route fields (rute1/2/3)
│   ├── StudentRepository.java       # Lookup by RFID-linked string ID
│   ├── StudentService.java          # Pass lookup service
│   └── application.yml             # MQTT broker config
│
├── .gitignore
└── README.md
```

---

## 🔧 Technologies Used

| Technology | Role |
|---|---|
| **Java Spring Boot 2.4** | Backend framework for both services |
| **Spring Data JPA / Hibernate** | ORM for MySQL database operations |
| **Eclipse Paho MQTT** | MQTT client library for IoT communication |
| **MQTT Protocol** | Lightweight IoT messaging (broker: test.mosquitto.org) |
| **MySQL** | Database for student and pass records |
| **REST API** | HTTP endpoints for student registration |
| **ESP32 + SIM800L** | IoT device with RFID reader (hardware component) |
| **RFID (RC522)** | Card scanner on bus/train |
| **Maven** | Dependency and build management |
| **Lombok** | Reduces boilerplate (getters/setters) |

---

## 🔄 MQTT Topic Design

| Topic | Direction | Purpose |
|---|---|---|
| `ttestout` | IoT Device → Backend | RFID card UID published after each scan |
| `ttestin` | Backend → IoT Device | Student pass details sent back to device |

**Message format sent to IoT device (3 sequential MQTT messages):**
```
Message 1:  "ok"                        (valid card confirmed)
Message 2:  "John|25|Student|Active"    (name | age | role | details)
Message 3:  "Route1|Route2|Route3"      (permitted bus/train routes)

If card not found:
Message 1:  "!ok"                       (invalid / unregistered card)
```

---

## 🗄️ Database Schema

### UI Service — `students` table
| Column | Type | Description |
|---|---|---|
| id | BIGINT (auto) | Auto-generated student ID |
| first_name | VARCHAR(20) | Student first name |
| last_name | VARCHAR(20) | Student last name |
| email | VARCHAR(45) | Unique email (login) |
| password | VARCHAR | Account password |

### MQTT Service — `students` table
| Column | Type | Description |
|---|---|---|
| id | VARCHAR | RFID card-linked student ID |
| Name | VARCHAR(20) | Full name |
| Age | VARCHAR(20) | Age |
| Role | VARCHAR(20) | Student category |
| Details | VARCHAR(20) | Pass details/validity |
| Rute1 | VARCHAR(20) | Primary permitted route |
| Rute2 | VARCHAR(20) | Secondary route |
| Rute3 | VARCHAR(20) | Tertiary route |

---

## 🌐 REST API Endpoints (UI Service)

| Method | Endpoint | Description |
|---|---|---|
| GET | `/get` | List all registered students |
| GET | `/get/{id}` | Get student by ID |
| POST | `/post` | Register a new student |
| PUT | `/update` | Update student details |
| DELETE | `/delete/{id}` | Remove student / deactivate pass |

---

## ▶️ How to Run

### Prerequisites
- Java JDK 11+
- MySQL Server running locally
- Maven

### Step 1 — Set up MySQL
```sql
CREATE DATABASE try3;
```

### Step 2 — Run UI Service (Student Registration)
```bash
cd ui-service
./mvnw spring-boot:run
# Runs on http://localhost:8080
```

### Step 3 — Run MQTT Service (IoT Bridge)
```bash
cd mqtt-service
./mvnw spring-boot:run
# Connects to test.mosquitto.org:1883 on startup
# Subscribes to "ttestout"
```

### Step 4 — Test with Postman
```
POST http://localhost:8080/post
Body (JSON):
{
  "firstName": "Niroshan",
  "lastName": "S",
  "email": "niroshan@example.com",
  "password": "pass123"
}
```

---

## 💡 Key Design Decisions

**Why MQTT over HTTP for IoT?**  
MQTT is lightweight and designed for constrained IoT devices. The ESP32 can easily publish/subscribe over a mobile data connection (SIM800L) with minimal power usage — far more efficient than polling a REST API.

**Why pipe-delimited strings for MQTT messages?**  
The ESP32 has limited RAM. Sending simple delimited strings instead of JSON keeps the message small and easy to parse on the device without a JSON library.

**Why two separate Spring Boot services?**  
Separation of concerns — the UI registration service and the IoT MQTT service have completely different roles, dependencies, and lifecycles. They can be deployed, scaled, and maintained independently.

---

## 📸 Project Screenshots & Hardware

### System Architecture Overview
![Project Overview](images/architecture/project-overview-diagram.png)

---

### 🔧 Hardware — IoT Device (ESP32 + RFID-RC522)
The physical device built and tested for this project:

![IoT Device assembled](images/hardware/iot-device-esp32-rfid-rc522.png)
![IoT Device wiring](images/hardware/iot-device-breadboard-wiring.png)

**Components used:**

| Component | Photo |
|---|---|
| ESP32 SIM800L Module | ![ESP32](images/hardware/esp32-sim800l-module.jpeg) |
| RFID-RC522 Reader | ![RFID](images/hardware/rfid-rc522-reader.jpeg) |
| TFT Display | ![TFT](images/hardware/tft-display-module.jpeg) |

**Technical Diagrams:**

![ESP32 Block Diagram](images/hardware/esp32-block-diagram.png)
![ESP32 SIM800L Pinout](images/hardware/esp32-sim800l-pinout.png)
![RFID Communication](images/hardware/rfid-communication-diagram.png)

---

### 🌐 Web UI — Student Registration Page
![Sign Up Page](images/ui/rfid-signup-page.png)

---

### 🧪 Testing & Results

**Spring Boot startup (compiled successfully):**
![Spring Boot Console](images/testing/springboot-startup-console.png)

**MySQL database running in XAMPP:**
![XAMPP](images/testing/xampp-mysql-running.png)

**phpMyAdmin — student database:**
![phpMyAdmin](images/testing/phpmyadmin-database.png)

**REST API GET — all students (browser):**
![GET all students](images/testing/rest-api-get-all-students-browser.png)

**Postman — GET all students (200 OK):**
![Postman GET](images/testing/postman-get-all-students.png)

**Postman — POST create student (200 OK):**
![Postman POST](images/testing/postman-post-create-student.png)

**MQTT broker — publish/subscribe test:**
![MQTT Broker](images/testing/mqtt-broker-publish-subscribe.png)

**RFID card scan received in Spring Boot console (UID: E4 A7 A4 2A):**
![RFID Scan](images/testing/mqtt-rfid-card-scan-console.png)

---

## 📄 Project Documents

This repository contains the implementation code. The full thesis and presentation are available separately:
- **Thesis:** RFID Based Bus and Train Pass — EN19361932 (2021)
- **Presentation:** Design Project Final Presentation (2021)

---

## 👤 Author

**Niroshan S** | Student ID: EN19361932  
**Module:** EC3061 — Design Project  
**Department:** Electrical & Electronic Engineering  
**Institute:** SLIIT — Sri Lanka Institute of Information Technology  
**Year:** 2021  

**Supervisors:**  
- Dr. Lasantha Seneviratne (Module Coordinator)  
- Mr. Prabhath Buddhika (Project Supervisor)  
- Ms. Shehani Jayasinghe (Co-Supervisor)
