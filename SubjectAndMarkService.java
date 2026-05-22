package com.edugrade.service;

import com.edugrade.model.Mark;
import com.edugrade.model.StudentProfile;
import com.edugrade.model.Subject;
import com.edugrade.repository.MarkRepository;
import com.edugrade.repository.StudentProfileRepository;
import com.edugrade.repository.SubjectRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

// ═══════════════════════════════════════════════════════════
//  SubjectService
// ═══════════════════════════════════════════════════════════

/**
 * SubjectService — CRUD for subjects.
 */
@Service
class SubjectService {

    @Autowired private SubjectRepository subjectRepository;
    @Autowired private MarkRepository    markRepository;

    /** Get all subjects with mark counts and class averages */
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getAllSubjects() {
        return subjectRepository.findAll().stream()
                .map(s -> {
                    long count = markRepository.countBySubjectId(s.getId());
                    Double avg = markRepository.findAverageMarksBySubjectId(s.getId());
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("id",           s.getId());
                    m.put("name",         s.getName());
                    m.put("code",         s.getCode());
                    m.put("markCount",    count);
                    m.put("averageMarks", avg != null ? Math.round(avg * 10.0) / 10.0 : null);
                    return m;
                })
                .toList();
    }

    /** Create a new subject */
    @Transactional
    public Subject createSubject(String name, String code) {
        if (subjectRepository.existsByName(name)) {
            throw new IllegalArgumentException("Subject already exists: " + name);
        }
        String resolvedCode = (code != null && !code.isBlank())
                ? code
                : name.toUpperCase().replaceAll("\\s+", "").substring(0, Math.min(name.length(), 7));

        Subject subject = Subject.builder().name(name).code(resolvedCode).build();
        return subjectRepository.save(subject);
    }

    /** Delete a subject and all its associated marks */
    @Transactional
    public void deleteSubject(Long id) {
        if (!subjectRepository.existsById(id)) {
            throw new NoSuchElementException("Subject not found: " + id);
        }
        subjectRepository.deleteById(id);  // marks cascade-deleted
    }
}

// ═══════════════════════════════════════════════════════════
//  MarkService
// ═══════════════════════════════════════════════════════════

/**
 * MarkService — entering, updating, and reading marks.
 *
 * Uses an "upsert" pattern: if a mark already exists for the
 * student/subject pair, it is updated; otherwise a new one is inserted.
 */
@Service
class MarkService {

    @Autowired private MarkRepository           markRepository;
    @Autowired private StudentProfileRepository studentProfileRepository;
    @Autowired private SubjectRepository        subjectRepository;
    @Autowired private GradeService             gradeService;

    /** Save or update a mark (upsert) */
    @Transactional
    public Map<String, Object> saveMark(Long studentId, Long subjectId, int marks) {
        // Validate range
        if (marks < 0 || marks > 100) {
            throw new IllegalArgumentException("Marks must be between 0 and 100");
        }

        StudentProfile student = studentProfileRepository.findById(studentId)
                .orElseThrow(() -> new NoSuchElementException("Student not found: " + studentId));

        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> new NoSuchElementException("Subject not found: " + subjectId));

        // Check if a mark entry already exists → update it
        Optional<Mark> existing = markRepository.findByStudentIdAndSubjectId(studentId, subjectId);
        Mark mark;
        boolean updated;

        if (existing.isPresent()) {
            mark = existing.get();
            mark.setMarks(marks);
            updated = true;
        } else {
            mark = Mark.builder()
                    .student(student)
                    .subject(subject)
                    .marks(marks)
                    .build();
            updated = false;
        }
        markRepository.save(mark);

        return Map.of(
                "id",          mark.getId(),
                "studentId",   studentId,
                "studentName", student.getUser().getName(),
                "subjectId",   subjectId,
                "subjectName", subject.getName(),
                "marks",       marks,
                "grade",       gradeService.calculateGrade(marks),
                "updated",     updated
        );
    }

    /** Get all mark records (admin view) */
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getAllMarks() {
        return markRepository.findAll().stream()
                .map(m -> {
                    Map<String, Object> r = new LinkedHashMap<>();
                    r.put("id",          m.getId());
                    r.put("studentId",   m.getStudent().getId());
                    r.put("studentName", m.getStudent().getUser().getName());
                    r.put("subjectId",   m.getSubject().getId());
                    r.put("subjectName", m.getSubject().getName());
                    r.put("marks",       m.getMarks());
                    r.put("grade",       gradeService.calculateGrade(m.getMarks()));
                    r.put("enteredAt",   m.getEnteredAt());
                    r.put("updatedAt",   m.getUpdatedAt());
                    return r;
                })
                .toList();
    }

    /** Get all marks for a specific student (used by student dashboard) */
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getMarksForStudent(Long studentId) {
        return markRepository.findByStudentIdWithSubject(studentId).stream()
                .map(m -> Map.of(
                        "subjectId",   m.getSubject().getId(),
                        "subjectName", m.getSubject().getName(),
                        "subjectCode", m.getSubject().getCode() != null ? m.getSubject().getCode() : "",
                        "marks",       (Object) m.getMarks(),
                        "grade",       gradeService.calculateGrade(m.getMarks())
                ))
                .toList();
    }
}
