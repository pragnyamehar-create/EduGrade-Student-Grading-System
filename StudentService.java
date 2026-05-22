package com.edugrade.service;

import com.edugrade.model.Mark;
import com.edugrade.model.StudentProfile;
import com.edugrade.model.User;
import com.edugrade.repository.MarkRepository;
import com.edugrade.repository.StudentProfileRepository;
import com.edugrade.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * StudentService — business logic for student management.
 *
 * Admins can:
 *   - Create, read, update, delete student accounts
 *   - Search and filter by name / class
 *
 * Students can:
 *   - Read their own profile and marks
 */
@Service
public class StudentService {

    @Autowired private UserRepository           userRepository;
    @Autowired private StudentProfileRepository studentProfileRepository;
    @Autowired private MarkRepository           markRepository;
    @Autowired private PasswordEncoder          passwordEncoder;
    @Autowired private GradeService             gradeService;

    // ── Create ────────────────────────────────────────

    /**
     * Admin creates a new student account.
     */
    @Transactional
    public Map<String, Object> createStudent(
            String name, String email, String rawPassword, String className) {

        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already registered: " + email);
        }

        // Create user account
        User user = User.builder()
                .name(name)
                .email(email)
                .password(passwordEncoder.encode(rawPassword))
                .role(User.Role.STUDENT)
                .build();
        userRepository.save(user);

        // Create student profile
        StudentProfile profile = StudentProfile.builder()
                .user(user)
                .className(className != null ? className : "Unassigned")
                .build();
        studentProfileRepository.save(profile);

        return buildStudentResponse(user, profile, Collections.emptyList());
    }

    // ── Read ──────────────────────────────────────────

    /** Get all students with their computed grades */
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getAllStudents() {
        List<User> students = userRepository.findByRole(User.Role.STUDENT);
        List<Map<String, Object>> result = new ArrayList<>();

        for (User user : students) {
            studentProfileRepository.findById(user.getId()).ifPresent(profile -> {
                List<Mark> marks = markRepository.findByStudentIdWithSubject(user.getId());
                result.add(buildStudentResponse(user, profile, marks));
            });
        }
        return result;
    }

    /** Get one student by their user ID */
    @Transactional(readOnly = true)
    public Map<String, Object> getStudentById(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("Student not found: " + userId));

        StudentProfile profile = studentProfileRepository.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("Student profile not found: " + userId));

        List<Mark> marks = markRepository.findByStudentIdWithSubject(userId);
        return buildStudentResponse(user, profile, marks);
    }

    /** Get all distinct class names (for filter dropdowns) */
    @Transactional(readOnly = true)
    public List<String> getAllClassNames() {
        return studentProfileRepository.findAllDistinctClassNames();
    }

    /** Search students by name (case-insensitive substring) */
    @Transactional(readOnly = true)
    public List<Map<String, Object>> searchStudents(String query, String className) {
        List<Map<String, Object>> all = getAllStudents();
        return all.stream()
                .filter(s -> {
                    String name  = ((String) s.get("name")).toLowerCase();
                    String email = ((String) s.get("email")).toLowerCase();
                    String cls   = (String) s.get("className");
                    boolean matchesQuery = query == null || query.isBlank()
                            || name.contains(query.toLowerCase())
                            || email.contains(query.toLowerCase());
                    boolean matchesClass = className == null || className.isBlank()
                            || className.equals(cls);
                    return matchesQuery && matchesClass;
                })
                .toList();
    }

    // ── Update ────────────────────────────────────────

    @Transactional
    public Map<String, Object> updateStudent(Long userId, String name, String email, String className) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("Student not found: " + userId));

        if (name  != null && !name.isBlank())  user.setName(name);
        if (email != null && !email.isBlank()) {
            if (!email.equals(user.getEmail()) && userRepository.existsByEmail(email)) {
                throw new IllegalArgumentException("Email already in use: " + email);
            }
            user.setEmail(email);
        }
        userRepository.save(user);

        StudentProfile profile = studentProfileRepository.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("Profile not found: " + userId));

        if (className != null && !className.isBlank()) profile.setClassName(className);
        studentProfileRepository.save(profile);

        List<Mark> marks = markRepository.findByStudentIdWithSubject(userId);
        return buildStudentResponse(user, profile, marks);
    }

    // ── Delete ────────────────────────────────────────

    @Transactional
    public void deleteStudent(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new NoSuchElementException("Student not found: " + userId);
        }
        // Cascades: StudentProfile and Marks are deleted via CascadeType.ALL
        userRepository.deleteById(userId);
    }

    // ── Response Builder ──────────────────────────────

    /**
     * Assembles a student response map including computed grade/percentage.
     * Keeps business logic out of the controller layer.
     */
    private Map<String, Object> buildStudentResponse(
            User user, StudentProfile profile, List<Mark> marks) {

        int totalMarks  = marks.stream().mapToInt(Mark::getMarks).sum();
        int maxMarks    = marks.size() * 100;
        int percentage  = gradeService.calculatePercentage(totalMarks, maxMarks);
        String grade    = marks.isEmpty() ? null : gradeService.calculateGrade(percentage);

        // Build per-subject detail list
        List<Map<String, Object>> markDetails = marks.stream()
                .map(m -> {
                    int subPct   = m.getMarks();
                    String subGrade = gradeService.calculateGrade(subPct);
                    return (Map<String, Object>) Map.of(
                            "subjectId",   m.getSubject().getId(),
                            "subjectName", m.getSubject().getName(),
                            "subjectCode", m.getSubject().getCode() != null
                                           ? m.getSubject().getCode() : "",
                            "marks",       m.getMarks(),
                            "grade",       subGrade
                    );
                })
                .toList();

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("id",          user.getId());
        response.put("name",        user.getName());
        response.put("email",       user.getEmail());
        response.put("className",   profile.getClassName());
        response.put("totalMarks",  totalMarks);
        response.put("maxMarks",    maxMarks);
        response.put("percentage",  marks.isEmpty() ? null : percentage);
        response.put("grade",       grade);
        response.put("marks",       markDetails);
        return response;
    }
}
