package com.try10.try10;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Try10Application.java — Spring Boot Application Entry Point
 *
 * Launches the UI Service (REST API) for the RFID Bus/Train Pass System.
 * This service handles student registration and exposes CRUD endpoints
 * that allow students to sign up for RFID passes online.
 *
 * Once running, the REST API is accessible at:
 *   http://localhost:8080/get        — list all students
 *   http://localhost:8080/post       — register a student
 *   http://localhost:8080/update     — update student info
 *   http://localhost:8080/delete/{id}— deactivate a pass
 *
 * @author  EN19361932 — Niroshan S
 * @project RFID-Based Bus and Train Pass System
 */
@SpringBootApplication  // Enables auto-configuration, component scanning, and property support
public class Try10Application {

    /**
     * Main entry point — starts the embedded Tomcat server and initialises
     * the Spring application context including JPA, REST controllers, and MySQL connection.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        SpringApplication.run(Try10Application.class, args);
    }
}
