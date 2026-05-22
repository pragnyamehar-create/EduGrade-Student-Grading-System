package com.edugrade;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * EduGrade — Student Grading System
 * Spring Boot entry point.
 *
 * Run: mvn spring-boot:run
 * API base: http://localhost:8080/api
 */
@SpringBootApplication
public class EduGradeApplication {

    public static void main(String[] args) {
        SpringApplication.run(EduGradeApplication.class, args);
    }
}
