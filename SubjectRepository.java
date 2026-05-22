package com.edugrade.repository;

import com.edugrade.model.Subject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * SubjectRepository — data access for subjects.
 */
@Repository
public interface SubjectRepository extends JpaRepository<Subject, Long> {

    /** Prevent duplicate subject names */
    boolean existsByName(String name);

    /** Prevent duplicate subject codes */
    boolean existsByCode(String code);

    /** Look up a subject by its code */
    Optional<Subject> findByCode(String code);
}
