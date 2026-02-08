package com.example.gradebook;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class GradeBookTest {

    @Test
    void shouldValidateAssignmentInputs() {
        assertThrows(IllegalArgumentException.class, () ->
                new Assignment("A1", 5.0, 0.0, Category.HOMEWORK)
        );

        assertThrows(IllegalArgumentException.class, () ->
                new Assignment("A2", -1.0, 10.0, Category.HOMEWORK)
        );

        assertThrows(IllegalArgumentException.class, () ->
                new Assignment("A3", 11.0, 10.0, Category.HOMEWORK)
        );
    }

    @Test
    void shouldTreatNullPointsEarnedAsZero() {
        Assignment a = new Assignment("HW1", null, 10.0, Category.HOMEWORK);
        assertEquals(0.0, a.getPointsEarnedOrZero(), 0.0001);
        assertEquals(0.0, a.getPercentage(), 0.0001);
    }

    @Test
    void shouldComputeCategoryAverageAsAverageOfAssignmentsInThatCategory() {
        GradeBook gb = new GradeBook();
        gb.addStudent("S1", "Aarav");
        gb.enrollInCourse("S1", "Math", 4);

        gb.addAssignment("S1", "Math", new Assignment("HW1", 18.0, 20.0, Category.HOMEWORK)); // 90%
        gb.addAssignment("S1", "Math", new Assignment("HW2", 10.0, 20.0, Category.HOMEWORK)); // 50%

        double avg = gb.getCategoryAverage("S1", "Math", Category.HOMEWORK);
        assertEquals(70.0, avg, 0.0001);
    }

    @Test
    void shouldExcludeEmptyCategoriesAndRenormalizeWeights() {
        GradeBook gb = new GradeBook();
        gb.addStudent("S1", "Diya");
        gb.enrollInCourse("S1", "English", 3);

        // Only HOMEWORK assignments exist. Other categories are empty and should be excluded.
        gb.addAssignment("S1", "English", new Assignment("HW1", 8.0, 10.0, Category.HOMEWORK)); // 80%
        gb.addAssignment("S1", "English", new Assignment("HW2", 10.0, 10.0, Category.HOMEWORK)); // 100%
        // HOMEWORK avg = 90%

        CourseGrade grade = gb.getCourseGrade("S1", "English");
        assertEquals(90.0, grade.getPercentage(), 0.0001);
        assertEquals(LetterGrade.A, grade.getLetterGrade());
    }

    @Test
    void shouldComputeWeightedCourseGradeWithAllCategoriesPresent() {
        GradeBook gb = new GradeBook();
        gb.addStudent("S1", "Kabir");
        gb.enrollInCourse("S1", "Math", 4);

        // HOMEWORK avg 90
        gb.addAssignment("S1", "Math", new Assignment("HW1", 18.0, 20.0, Category.HOMEWORK)); // 90%

        // QUIZZES avg 80
        gb.addAssignment("S1", "Math", new Assignment("Q1", 8.0, 10.0, Category.QUIZZES)); // 80%

        // MIDTERM 70
        gb.addAssignment("S1", "Math", new Assignment("Midterm", 70.0, 100.0, Category.MIDTERM)); // 70%

        // FINAL 85
        gb.addAssignment("S1", "Math", new Assignment("Final", 85.0, 100.0, Category.FINAL_EXAM)); // 85%

        // Weighted:
        // 0.20*90 + 0.20*80 + 0.25*70 + 0.35*85
        // = 18 + 16 + 17.5 + 29.75 = 81.25
        CourseGrade grade = gb.getCourseGrade("S1", "Math");
        assertEquals(81.25, grade.getPercentage(), 0.0001);
        assertEquals(LetterGrade.B, grade.getLetterGrade());
    }

    @Test
    void shouldCalculateGpaWeightedByCreditHours() {
        GradeBook gb = new GradeBook();
        gb.addStudent("S1", "Aarav");

        gb.enrollInCourse("S1", "Math", 4);
        gb.enrollInCourse("S1", "History", 3);

        // Math -> A (90)
        gb.addAssignment("S1", "Math", new Assignment("HW1", 18.0, 20.0, Category.HOMEWORK)); // 90% and only category -> A
        // History -> C (75)
        gb.addAssignment("S1", "History", new Assignment("Final", 75.0, 100.0, Category.FINAL_EXAM)); // only category -> 75% -> C

        double gpa = gb.calculateGPA("S1");
        // (A=4.0)*4 + (C=2.0)*3 = 16 + 6 = 22
        // 22 / 7 = 3.142857 -> 3.14 rounded
        assertEquals(3.14, gpa, 0.0001);
    }

    @Test
    void shouldGenerateTranscriptWithCoursesAndCumulativeGpa() {
        GradeBook gb = new GradeBook();
        gb.addStudent("S1", "Diya");
        gb.enrollInCourse("S1", "Physics", 4);

        gb.addAssignment("S1", "Physics", new Assignment("Final", 95.0, 100.0, Category.FINAL_EXAM));

        String transcript = gb.generateTranscript("S1");
        assertTrue(transcript.contains("Transcript"));
        assertTrue(transcript.contains("Diya"));
        assertTrue(transcript.contains("Physics"));
        assertTrue(transcript.contains("Cumulative GPA"));
    }
}