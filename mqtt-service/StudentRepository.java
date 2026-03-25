package com.example.demo.Mqtt_Student_Repository;

import com.example.demo.Mqtt_Student.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

/**
 * StudentRepository.java — JPA Repository (MQTT Service)
 *
 * Provides database access for Student pass records.
 * The key method is findById() — called when an RFID card is scanned
 * to retrieve the student's pass and route information.
 *
 * Note: Student ID here is a String (RFID-linked), unlike the UI service
 * where ID is a Long (auto-generated).
 *
 * @author  EN19361932 — Niroshan S
 * @project RFID-Based Bus and Train Pass System
 */
public interface StudentRepository extends JpaRepository<Student, String> {

    /**
     * Finds a student by their RFID-linked string ID.
     * Called by the MQTT service when a card scan event arrives.
     *
     * @param studentId the student ID linked to the RFID card UID
     * @return Optional<Student> — present if card is registered, empty if not
     */
    Optional<Student> findById(String studentId);
}
