package com.edugrade.controller;

import com.edugrade.model.User;
import com.edugrade.repository.UserRepository;
import com.edugrade.service.StudentService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * StudentController — REST API for student management.
 *
 * Endpoints:
 *   GET    /api/students           → list all students (ADMIN)
 *   GET    /api/students/me        → current student's own profile (STUDENT)
 *   GET    /api/students/{id}      → single student detail (ADMIN)
 *   GET    /api/students/classes   → distinct class names (ADMIN)
 *   GET    /api/students/search    → search/filter students (ADMIN)
 *   POST   /api/students           → create student (ADMIN)
 *   PUT    /api/students/{id}      → update student (ADMIN)
 *   DELETE /api/students/{id}      → delete student (ADMIN)
 */
@RestController
@RequestMapping("/api/students")
public class StudentController {

    @Autowired private StudentService  studentService;
    @Autowired private UserRepository  userRepository;

    // ── GET /api/students ─────────────────────────────

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Map<String, Object>>> getAllStudents() {
        return ResponseEntity.ok(studentService.getAllStudents());
    }

    // ── GET /api/students/me ──────────────────────────

    /** Students use this to fetch their own profile */
    @GetMapping("/me")
    public ResponseEntity<?> getMyProfile(Authentication auth) {
        User user = userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new NoSuchElementException("User not found"));
        return ResponseEntity.ok(studentService.getStudentById(user.getId()));
    }

    // ── GET /api/students/classes ─────────────────────

    @GetMapping("/classes")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<String>> getAllClasses() {
        return ResponseEntity.ok(studentService.getAllClassNames());
    }

    // ── GET /api/students/search ──────────────────────

    /**
     * Search students by name/email and optionally filter by class.
     *
     * Example: GET /api/students/search?q=alice&class=10-A
     */
    @GetMapping("/search")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Map<String, Object>>> searchStudents(
            @RequestParam(value = "q",     required = false) String query,
            @RequestParam(value = "class", required = false) String className) {
        return ResponseEntity.ok(studentService.searchStudents(query, className));
    }

    // ── GET /api/students/{id} ────────────────────────

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getStudentById(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(studentService.getStudentById(id));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // ── POST /api/students ────────────────────────────

    /**
     * Admin creates a new student.
     *
     * Request body:
     * {
     *   "name":      "Jane Doe",
     *   "email":     "jane@school.edu",
     *   "password":  "temp1234",
     *   "className": "11-A"
     * }
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createStudent(@Valid @RequestBody CreateStudentRequest req) {
        try {
            Map<String, Object> student = studentService.createStudent(
                    req.name, req.email, req.password, req.className);
            return ResponseEntity.status(201).body(student);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    // ── PUT /api/students/{id} ────────────────────────

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateStudent(
            @PathVariable Long id,
            @RequestBody UpdateStudentRequest req) {
        try {
            return ResponseEntity.ok(
                    studentService.updateStudent(id, req.name, req.email, req.className));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    // ── DELETE /api/students/{id} ─────────────────────

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteStudent(@PathVariable Long id) {
        try {
            studentService.deleteStudent(id);
            return ResponseEntity.ok(
                    Map.of("success", true, "message", "Student deleted successfully"));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // ── Request DTOs ──────────────────────────────────

    @Data
    static class CreateStudentRequest {
        @NotBlank @Size(max = 100) private String name;
        @NotBlank @Email           private String email;
        @NotBlank @Size(min = 6)   private String password;
        @Size(max = 20)            private String className;
    }

    @Data
    static class UpdateStudentRequest {
        @Size(max = 100) private String name;
        @Email           private String email;
        @Size(max = 20)  private String className;
    }
}
