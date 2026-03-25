package com.example.demo.Mqtt_Student;

import javax.persistence.*;

/**
 * Student.java — JPA Entity (MQTT Service)
 *
 * Represents a student's RFID bus/train pass record in the database.
 * This entity is used by the MQTT service to look up a student's pass
 * details when their RFID card is scanned on a bus or train.
 *
 * Note: This is a different Student entity from the UI service.
 * The UI service handles registration (basic info), while this entity
 * holds the complete pass details including bus/train route information.
 *
 * Database Table: students
 * Fields: id (RFID-linked), name, age, role, details, rute1, rute2, rute3
 *
 * Data Flow:
 *   ESP32 reads RFID card → sends UID via MQTT
 *   → MQTT service looks up this entity by the card-linked student ID
 *   → Fields rute1/rute2/rute3 are sent back to device as pipe-delimited string
 *   → Device displays the student's pass and permitted routes
 *
 * @author  EN19361932 — Niroshan S
 * @project RFID-Based Bus and Train Pass System
 */
@Entity
@Table(name = "students")   // Maps to "students" table in MySQL
public class Student {

    /** Student ID — linked to the physical RFID card UID via the card registry */
    @Id
    private String id;

    /** Full name of the student pass holder */
    @Column(name = "Name", nullable = false, length = 20)
    private String name;

    /** Age of the student (stored as String for flexibility) */
    @Column(name = "Age", nullable = false, length = 20)
    private String age;

    /** Student role/category — e.g., "School Student", "University Student" */
    @Column(name = "Role", nullable = false, length = 20)
    private String role;

    /** Additional pass details — e.g., pass validity, special permissions */
    @Column(name = "Details", nullable = false, length = 20)
    private String details;

    /** Primary bus/train route — the main route the pass covers */
    @Column(name = "Rute1", nullable = false, length = 20)
    private String rute1;

    /** Secondary route — an additional permitted route */
    @Column(name = "Rute2", nullable = false, length = 20)
    private String rute2;

    /** Tertiary route — a third permitted route */
    @Column(name = "Rute3", nullable = false, length = 20)
    private String rute3;

    /** Default no-arg constructor required by JPA */
    public Student() {}

    // -------------------------------------------------------------------------
    // Getters and Setters
    // -------------------------------------------------------------------------

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getAge() { return age; }
    public void setAge(String age) { this.age = age; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }

    public String getRute1() { return rute1; }
    public void setRute1(String rute1) { this.rute1 = rute1; }

    public String getRute2() { return rute2; }
    public void setRute2(String rute2) { this.rute2 = rute2; }

    public String getRute3() { return rute3; }
    public void setRute3(String rute3) { this.rute3 = rute3; }
}
