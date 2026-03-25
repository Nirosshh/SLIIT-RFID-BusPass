package com.try10.try10.StudentController;

import com.try10.try10.Student.Student;
import com.try10.try10.StudentService.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;

/**
 * StudentController.java — REST API Controller
 *
 * Exposes HTTP endpoints for student registration and management.
 * This is the entry point for the web UI where students register
 * to receive their RFID bus/train pass.
 *
 * All endpoints follow REST principles (GET, POST, PUT, DELETE).
 * The MQTT service uses the student ID (from this database) to look up
 * pass details when an RFID card is scanned on a bus or train.
 *
 * Endpoints:
 *   GET    /get              → list all registered students
 *   GET    /get/{id}         → get one student by ID
 *   POST   /post             → register a new student
 *   PUT    /update           → update student details
 *   DELETE /delete/{id}      → remove a student record
 *
 * @author  EN19361932 — Niroshan S
 * @project RFID-Based Bus and Train Pass System
 */
@RestController     // Marks this as a REST API controller — all methods return JSON
public class StudentController {

    /** StudentService handles all business logic and database operations */
    @Autowired
    private StudentService studentService;

    // -------------------------------------------------------------------------
    // GET /get — Retrieve all students
    // -------------------------------------------------------------------------

    /**
     * Returns a list of all registered students from the database.
     * Used by admin interface to view all pass holders.
     *
     * @return JSON array of all Student objects
     */
    @RequestMapping(path = "/get")
    public List<Student> getStudents() {
        return studentService.getStudentList();
    }

    // -------------------------------------------------------------------------
    // GET /get/{id} — Retrieve one student by ID
    // -------------------------------------------------------------------------

    /**
     * Returns a single student record by their database ID.
     * This is also called internally by the MQTT service when an RFID
     * card is scanned — the card's unique ID is used to look up the student.
     *
     * @param studentId the student's auto-generated database ID
     * @return the Student object wrapped in Optional (empty if not found)
     */
    @RequestMapping(path = "get/{id}")
    public Optional<Student> getStudentInfoById(@PathVariable("id") Long studentId) {
        return studentService.getStudentInfoById(studentId);
    }

    // -------------------------------------------------------------------------
    // POST /post — Register a new student
    // -------------------------------------------------------------------------

    /**
     * Creates a new student record in the database.
     * Called when a student submits the registration form on the web portal.
     * After registration, the student is assigned an RFID card mapped to their ID.
     *
     * @param student the Student object from the JSON request body
     * @return the saved Student object (with assigned ID)
     */
    @RequestMapping(path = "/post", method = RequestMethod.POST)
    public Student createStudent(@RequestBody Student student) {
        return studentService.createStudent(student);
    }

    // -------------------------------------------------------------------------
    // PUT /update — Update student details
    // -------------------------------------------------------------------------

    /**
     * Updates an existing student's information in the database.
     * Used when a student needs to change their email or other details.
     *
     * @param incomingStudent the Student object with updated fields
     * @return the updated Student object
     */
    @RequestMapping(value = "/update", method = RequestMethod.PUT)
    public Student updateStudent(@RequestBody Student incomingStudent) {
        return studentService.updateStudent(incomingStudent);
    }

    // -------------------------------------------------------------------------
    // DELETE /delete/{id} — Remove a student record
    // -------------------------------------------------------------------------

    /**
     * Deletes a student record from the database by ID.
     * This would deactivate the student's RFID pass.
     *
     * @param studentId the student's database ID to delete
     * @return confirmation message string
     */
    @RequestMapping(value = "/delete/{studentId}", method = RequestMethod.DELETE)
    public String deleteByStudentId(@PathVariable Long studentId) {
        return studentService.deleteById(studentId);
    }
}
