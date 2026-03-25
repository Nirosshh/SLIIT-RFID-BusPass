package com.try10.try10.StudentService;

import com.try10.try10.Student.Student;
import com.try10.try10.StudentRepository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * StudentService.java — Service Layer
 *
 * Contains all business logic for student registration and management.
 * Acts as the intermediary between the REST controller and the database repository.
 *
 * Spring Architecture:
 *   Controller (HTTP) → Service (Business Logic) → Repository (Database)
 *
 * @author  EN19361932 — Niroshan S
 * @project RFID-Based Bus and Train Pass System
 */
@Service    // Marks this as a Spring-managed service bean
public class StudentService {

    /** JPA Repository — handles all direct database queries */
    @Autowired
    StudentRepository studentRepository;

    // -------------------------------------------------------------------------
    // Read Operations
    // -------------------------------------------------------------------------

    /**
     * Retrieves all student records from the database.
     * Iterates over JPA results and builds a List for the controller.
     *
     * @return List of all Student objects in the database
     */
    public List<Student> getStudentList() {
        List<Student> studentList = new ArrayList<>();
        // findAll() returns all rows from the "students" table
        studentRepository.findAll().forEach(student -> studentList.add(student));
        return studentList;
    }

    /**
     * Retrieves a single student by their database ID.
     * Used by the MQTT service to look up pass details when an RFID card is scanned.
     *
     * @param studentId the student's unique ID
     * @return Optional<Student> — present if found, empty if no match
     */
    public Optional<Student> getStudentInfoById(Long studentId) {
        return studentRepository.findById(studentId);
    }

    // -------------------------------------------------------------------------
    // Write Operations
    // -------------------------------------------------------------------------

    /**
     * Saves a new student record to the database.
     * Called when a student registers on the web portal for a new RFID pass.
     *
     * @param student the new Student object to save
     * @return the saved Student object with assigned ID
     */
    public Student createStudent(Student student) {
        return studentRepository.save(student);
    }

    /**
     * Updates an existing student's record in the database.
     * Uses JPA's save() which performs an UPDATE if the ID already exists.
     *
     * @param incomingStudent the Student object with updated field values
     * @return the updated Student object
     */
    public Student updateStudent(Student incomingStudent) {
        return studentRepository.save(incomingStudent);     // save() = INSERT or UPDATE based on ID
    }

    // -------------------------------------------------------------------------
    // Delete Operations
    // -------------------------------------------------------------------------

    /**
     * Removes a student record from the database.
     * This effectively deactivates the student's RFID bus/train pass.
     *
     * @param studentId the ID of the student to remove
     * @return confirmation message string
     */
    public String deleteById(Long studentId) {
        studentRepository.deleteById(studentId);
        return "Deleted Successfully";
    }
}
