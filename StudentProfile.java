package com.edugrade.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * StudentProfile — extra student-specific info.
 * Linked 1-to-1 with User (role = STUDENT).
 */
@Entity
@Table(name = "student_profiles")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class StudentProfile {

    @Id
    private Long id;                  // Same ID as User

    @OneToOne
    @MapsId
    @JoinColumn(name = "id")
    private User user;

    @Column(name = "class_name", length = 20)
    private String className;         // e.g. "10-A"

    // One student can have many mark entries
    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Mark> marks = new ArrayList<>();
}
