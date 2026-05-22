package com.edugrade.controller;

import com.edugrade.model.User;
import com.edugrade.repository.UserRepository;
import com.edugrade.service.GradeService;
import com.edugrade.service.StudentService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

// ═══════════════════════════════════════════════════════════
//  SubjectController  —  /api/subjects
// ═══════════════════════════════════════════════════════════

/**
 * Endpoints:
 *   GET    /api/subjects       → all subjects (authenticated)
 *   POST   /api/subjects       → create subject (ADMIN)
 *   DELETE /api/subjects/{id}  → delete subject (ADMIN)
 */
@RestController
@RequestMapping("/api/subjects")
class SubjectController {

    @Autowired private ApplicationContext ctx;

    private com.edugrade.service.SubjectService subjectService() {
        return ctx.getBean(com.edugrade.service.SubjectService.class);
    }

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getAll() {
        return ResponseEntity.ok(subjectService().getAllSubjects());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> create(@Valid @RequestBody SubjectRequest req) {
        try {
            return ResponseEntity.status(201).body(subjectService().createSubject(req.name, req.code));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        try {
            subjectService().deleteSubject(id);
            return ResponseEntity.ok(Map.of("success", true, "message", "Subject deleted"));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @Data
    static class SubjectRequest {
        @NotBlank @Size(max = 100) private String name;
        @Size(max = 20)            private String code;
    }
}

// ═══════════════════════════════════════════════════════════
//  MarkController  —  /api/marks
// ═══════════════════════════════════════════════════════════

/**
 * Endpoints:
 *   GET  /api/marks        → all marks (ADMIN)
 *   GET  /api/marks/my     → current student's own marks (STUDENT)
 *   POST /api/marks        → save/update a mark (ADMIN)
 */
@RestController
@RequestMapping("/api/marks")
class MarkController {

    @Autowired private ApplicationContext ctx;
    @Autowired private UserRepository     userRepository;

    private com.edugrade.service.MarkService markService() {
        return ctx.getBean(com.edugrade.service.MarkService.class);
    }

    /** Admin: get all marks across all students and subjects */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Map<String, Object>>> getAllMarks() {
        return ResponseEntity.ok(markService().getAllMarks());
    }

    /** Student: get own marks only */
    @GetMapping("/my")
    public ResponseEntity<?> getMyMarks(Authentication auth) {
        User user = userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new NoSuchElementException("User not found"));
        return ResponseEntity.ok(markService().getMarksForStudent(user.getId()));
    }

    /** Admin: enter or update a mark */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> saveMark(@Valid @RequestBody SaveMarkRequest req) {
        try {
            Map<String, Object> result = markService().saveMark(
                    req.studentId, req.subjectId, req.marks);
            return ResponseEntity.ok(result);
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @Data
    static class SaveMarkRequest {
        @NotNull private Long    studentId;
        @NotNull private Long    subjectId;
        @NotNull @Min(0) @Max(100) private Integer marks;
    }
}

// ═══════════════════════════════════════════════════════════
//  GradeController  —  /api/grades
// ═══════════════════════════════════════════════════════════

/**
 * Endpoints:
 *   GET /api/grades         → grade report for all students (ADMIN)
 *   GET /api/grades/my      → current student's own grade (STUDENT)
 *   GET /api/grades/{id}    → one student's grade (ADMIN)
 */
@RestController
@RequestMapping("/api/grades")
class GradeController {

    @Autowired private StudentService studentService;
    @Autowired private UserRepository userRepository;
    @Autowired private GradeService   gradeService;

    /** Admin: full grade report for all students */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Map<String, Object>>> getAllGrades() {
        // Reuse getAllStudents — it already computes grades
        return ResponseEntity.ok(studentService.getAllStudents());
    }

    /** Student: own grade summary */
    @GetMapping("/my")
    public ResponseEntity<?> getMyGrade(Authentication auth) {
        User user = userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new NoSuchElementException("User not found"));
        Map<String, Object> data = studentService.getStudentById(user.getId());
        // Return a concise grade summary
        return ResponseEntity.ok(Map.of(
                "studentId",  user.getId(),
                "name",       user.getName(),
                "totalMarks", data.get("totalMarks"),
                "maxMarks",   data.get("maxMarks"),
                "percentage", data.get("percentage"),
                "grade",      data.get("grade"),
                "description",gradeService.gradeDescription(
                        data.get("grade") != null ? (String) data.get("grade") : "F"),
                "passing",    gradeService.isPassing(
                        data.get("grade") != null ? (String) data.get("grade") : "F"),
                "subjectMarks", data.get("marks")
        ));
    }

    /** Admin: grade summary for a specific student */
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getGradeById(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(studentService.getStudentById(id));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
