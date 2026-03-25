package com.example.demo.Mqtt_student_Service;

import com.example.demo.Mqtt_Student.Student;
import com.example.demo.Mqtt_Student_Repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Optional;

/**
 * StudentService.java — Service Layer (MQTT Service)
 *
 * Handles the business logic for student pass lookups triggered by RFID scans.
 * Called by TestController when a valid RFID card UID is received via MQTT.
 *
 * Lookup Flow:
 *   RFID card scanned on bus/train
 *     → PushCallback maps UID to student ID
 *       → UseRunnable calls GET /publishTopic/{id}
 *         → TestController calls getStudentInfoById()
 *           → THIS SERVICE queries the database
 *             → Returns student pass details (name, routes, etc.)
 *
 * @author  EN19361932 — Niroshan S
 * @project RFID-Based Bus and Train Pass System
 */
@Service
public class StudentService {

    /** JPA Repository — handles all MySQL queries for student pass records */
    @Autowired
    StudentRepository studentRepository;

    /**
     * Looks up a student's pass details by their RFID-linked ID.
     * Returns empty Optional if the card is not registered in the system.
     *
     * @param studentId the student ID mapped from the scanned RFID card UID
     * @return Optional<Student> — present with pass data if found, empty if invalid card
     */
    public Optional<Student> getStudentInfoById(String studentId) {
        return studentRepository.findById(studentId);
    }
}
