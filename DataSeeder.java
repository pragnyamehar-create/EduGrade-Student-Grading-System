package com.edugrade.config;

import com.edugrade.model.*;
import com.edugrade.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

/**
 * DataSeeder — populates the MySQL database with sample data
 * the first time the application starts (when tables are empty).
 *
 * Seeds:
 *   - 1 Admin user
 *   - 5 Student users with profiles
 *   - 5 Subjects
 *   - Marks for all students across all subjects
 */
@Configuration
public class DataSeeder {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    @Autowired private UserRepository           userRepo;
    @Autowired private StudentProfileRepository profileRepo;
    @Autowired private SubjectRepository        subjectRepo;
    @Autowired private MarkRepository           markRepo;
    @Autowired private PasswordEncoder          encoder;

    @Bean
    public CommandLineRunner seedDatabase() {
        return args -> {
            // Only seed if the DB is empty
            if (userRepo.count() > 0) {
                log.info("Database already has data — skipping seed.");
                return;
            }

            log.info("Seeding database with demo data...");

            // ── Admin ────────────────────────────────────
            User admin = userRepo.save(User.builder()
                    .name("Admin User")
                    .email("admin@school.edu")
                    .password(encoder.encode("admin123"))
                    .role(User.Role.ADMIN)
                    .build());

            // ── Subjects ──────────────────────────────────
            Subject math = subjectRepo.save(Subject.builder().name("Mathematics").code("MATH101").build());
            Subject phys = subjectRepo.save(Subject.builder().name("Physics").code("PHY101").build());
            Subject chem = subjectRepo.save(Subject.builder().name("Chemistry").code("CHEM101").build());
            Subject eng  = subjectRepo.save(Subject.builder().name("English").code("ENG101").build());
            Subject cs   = subjectRepo.save(Subject.builder().name("Computer Science").code("CS101").build());

            List<Subject> subjects = List.of(math, phys, chem, eng, cs);

            // ── Students + Marks ──────────────────────────
            seedStudent("Alice Johnson", "alice@school.edu", "10-A", subjects,
                    new int[]{92, 85, 78, 90, 95});

            seedStudent("Bob Smith", "bob@school.edu", "10-B", subjects,
                    new int[]{55, 62, 48, 70, 65});

            seedStudent("Carol Davis", "carol@school.edu", "10-A", subjects,
                    new int[]{88, 91, 84, 76, 89});

            seedStudent("David Lee", "david@school.edu", "11-A", subjects,
                    new int[]{40, 35, 55, 60, 45});

            seedStudent("Emma Wilson", "emma@school.edu", "11-B", subjects,
                    new int[]{76, 80, 72, 88, 83});

            log.info("✅ Seed complete: {} users, {} subjects, {} marks",
                    userRepo.count(), subjectRepo.count(), markRepo.count());
        };
    }

    /** Helper: create one student user + profile + marks */
    private void seedStudent(String name, String email, String className,
                              List<Subject> subjects, int[] marks) {
        // Create user account (BCrypt hashed password)
        User user = userRepo.save(User.builder()
                .name(name)
                .email(email)
                .password(encoder.encode("student123"))
                .role(User.Role.STUDENT)
                .build());

        // Create student profile
        StudentProfile profile = profileRepo.save(StudentProfile.builder()
                .user(user)
                .className(className)
                .build());

        // Enter marks for each subject
        for (int i = 0; i < subjects.size(); i++) {
            markRepo.save(Mark.builder()
                    .student(profile)
                    .subject(subjects.get(i))
                    .marks(marks[i])
                    .build());
        }

        log.info("  Seeded student: {} ({})", name, className);
    }
}
