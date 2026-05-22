package com.edugrade.service;

import org.springframework.stereotype.Service;

/**
 * GradeService — central grading logic for EduGrade.
 *
 * Grading scale:
 *   90 – 100  →  A  (Excellent)
 *   75 –  89  →  B  (Good)
 *   50 –  74  →  C  (Average)
 *    0 –  49  →  F  (Fail)
 */
@Service
public class GradeService {

    // ── Grade Calculation ─────────────────────────────

    /**
     * Convert a percentage to a letter grade.
     * @param percentage  0–100
     * @return            letter grade: A, B, C, or F
     */
    public String calculateGrade(int percentage) {
        if (percentage >= 90) return "A";
        if (percentage >= 75) return "B";
        if (percentage >= 50) return "C";
        return "F";
    }

    /**
     * Calculate the percentage from total marks and maximum possible marks.
     * @param totalMarks  sum of all subject marks
     * @param maxMarks    number of subjects × 100
     * @return            rounded percentage (0–100)
     */
    public int calculatePercentage(int totalMarks, int maxMarks) {
        if (maxMarks == 0) return 0;
        return (int) Math.round((totalMarks * 100.0) / maxMarks);
    }

    /**
     * Convenience method: grade directly from raw marks and count.
     * @param totalMarks   sum of marks across all subjects
     * @param subjectCount number of subjects taken
     * @return             letter grade
     */
    public String calculateGradeFromMarks(int totalMarks, int subjectCount) {
        if (subjectCount == 0) return "N/A";
        int pct = calculatePercentage(totalMarks, subjectCount * 100);
        return calculateGrade(pct);
    }

    // ── Grade Descriptions ────────────────────────────

    /** Human-readable description for a grade letter */
    public String gradeDescription(String grade) {
        return switch (grade) {
            case "A"  -> "Excellent";
            case "B"  -> "Good";
            case "C"  -> "Average";
            case "F"  -> "Fail — Below Passing";
            default   -> "Unknown";
        };
    }

    /** Whether a grade represents a passing score */
    public boolean isPassing(String grade) {
        return !grade.equals("F");
    }

    // ── GPA Helper (optional extension) ──────────────

    /**
     * Convert letter grade to GPA points (4.0 scale).
     * Useful for future GPA reporting features.
     */
    public double gradeToGpa(String grade) {
        return switch (grade) {
            case "A"  -> 4.0;
            case "B"  -> 3.0;
            case "C"  -> 2.0;
            case "F"  -> 0.0;
            default   -> 0.0;
        };
    }
}
