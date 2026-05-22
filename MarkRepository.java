package com.edugrade.repository;

import com.edugrade.model.Mark;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * MarkRepository — data access for marks/grades.
 */
@Repository
public interface MarkRepository extends JpaRepository<Mark, Long> {

    /** All marks for one student (by student profile ID) */
    List<Mark> findByStudentId(Long studentId);

    /** All marks for one subject */
    List<Mark> findBySubjectId(Long subjectId);

    /** Find a specific mark entry (student + subject pair) */
    Optional<Mark> findByStudentIdAndSubjectId(Long studentId, Long subjectId);

    /** Check if a mark entry already exists for this student/subject */
    boolean existsByStudentIdAndSubjectId(Long studentId, Long subjectId);

    /** Average marks for a subject across all students */
    @Query("SELECT AVG(m.marks) FROM Mark m WHERE m.subject.id = :subjectId")
    Double findAverageMarksBySubjectId(@Param("subjectId") Long subjectId);

    /** All marks for a student, joined with subject info */
    @Query("SELECT m FROM Mark m JOIN FETCH m.subject WHERE m.student.id = :studentId")
    List<Mark> findByStudentIdWithSubject(@Param("studentId") Long studentId);

    /** Count how many marks have been entered for a subject */
    long countBySubjectId(Long subjectId);
}
