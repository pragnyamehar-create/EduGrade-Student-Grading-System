package com.edugrade.repository;

import com.edugrade.model.StudentProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * StudentProfileRepository — data access for student profiles.
 */
@Repository
public interface StudentProfileRepository extends JpaRepository<StudentProfile, Long> {

    /** Find student profile by the linked user's email */
    Optional<StudentProfile> findByUserEmail(String email);

    /** Find all students in a specific class */
    List<StudentProfile> findByClassName(String className);

    /** Find all distinct class names (for filter dropdowns) */
    @Query("SELECT DISTINCT s.className FROM StudentProfile s WHERE s.className IS NOT NULL ORDER BY s.className")
    List<String> findAllDistinctClassNames();
}
