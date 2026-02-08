package com.example.gradebook;

public class Main {
    public static void main(String[] args) {
        GradeBook gradeBook = new GradeBook();

        gradeBook.addStudent("S1", "Aarav");
        gradeBook.addStudent("S2", "Diya");
        gradeBook.addStudent("S3", "Kabir");

        // Enroll courses
        gradeBook.enrollInCourse("S1", "Math", 4);
        gradeBook.enrollInCourse("S1", "History", 3);

        gradeBook.enrollInCourse("S2", "Math", 4);
        gradeBook.enrollInCourse("S2", "Physics", 4);
        gradeBook.enrollInCourse("S2", "English", 3);

        gradeBook.enrollInCourse("S3", "History", 3);
        gradeBook.enrollInCourse("S3", "Chemistry", 4);

        // Add assignments (varying categories)
        gradeBook.addAssignment("S1", "Math", new Assignment("HW1", 18.0, 20.0, Category.HOMEWORK));
        gradeBook.addAssignment("S1", "Math", new Assignment("Quiz1", 8.0, 10.0, Category.QUIZZES));
        gradeBook.addAssignment("S1", "Math", new Assignment("Midterm", 70.0, 100.0, Category.MIDTERM));
        gradeBook.addAssignment("S1", "Math", new Assignment("Final", 85.0, 100.0, Category.FINAL_EXAM));

        // Missing pointsEarned -> treated as zero
        gradeBook.addAssignment("S1", "History", new Assignment("HW1", null, 10.0, Category.HOMEWORK));
        gradeBook.addAssignment("S1", "History", new Assignment("Final", 90.0, 100.0, Category.FINAL_EXAM));

        gradeBook.addAssignment("S2", "Math", new Assignment("HW1", 20.0, 20.0, Category.HOMEWORK));
        gradeBook.addAssignment("S2", "Math", new Assignment("Quiz1", 9.0, 10.0, Category.QUIZZES));

        gradeBook.addAssignment("S2", "Physics", new Assignment("Midterm", 88.0, 100.0, Category.MIDTERM));
        gradeBook.addAssignment("S2", "Physics", new Assignment("Final", 92.0, 100.0, Category.FINAL_EXAM));

        // Category with no assignments excluded (English has only homework here)
        gradeBook.addAssignment("S2", "English", new Assignment("HW1", 7.0, 10.0, Category.HOMEWORK));
        gradeBook.addAssignment("S2", "English", new Assignment("HW2", 8.0, 10.0, Category.HOMEWORK));

        gradeBook.addAssignment("S3", "History", new Assignment("Final", 55.0, 100.0, Category.FINAL_EXAM));
        gradeBook.addAssignment("S3", "Chemistry", new Assignment("Quiz1", 6.0, 10.0, Category.QUIZZES));
        gradeBook.addAssignment("S3", "Chemistry", new Assignment("Final", 70.0, 100.0, Category.FINAL_EXAM));

        System.out.println(gradeBook.generateTranscript("S1"));
        System.out.println(gradeBook.generateTranscript("S2"));
        System.out.println(gradeBook.generateTranscript("S3"));
    }
}