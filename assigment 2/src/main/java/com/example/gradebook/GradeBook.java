package com.example.gradebook;

import java.util.*;

public class GradeBook {
    private final Map<String, Student> studentsById = new HashMap<>();

    public void addStudent(String studentId, String name) {
        if (studentsById.containsKey(studentId)) {
            throw new IllegalArgumentException("Student already exists: " + studentId);
        }
        studentsById.put(studentId, new Student(studentId, name));
    }

    public void enrollInCourse(String studentId, String courseName, int creditHours) {
        Student student = getStudent(studentId);
        Map<Category, Integer> defaultWeights = new EnumMap<>(Category.class);
        defaultWeights.put(Category.HOMEWORK, 20);
        defaultWeights.put(Category.QUIZZES, 20);
        defaultWeights.put(Category.MIDTERM, 25);
        defaultWeights.put(Category.FINAL_EXAM, 35);

        student.enroll(new Course(courseName, creditHours, defaultWeights));
    }

    public void addAssignment(String studentId, String courseName, Assignment assignment) {
        Student student = getStudent(studentId);
        Course course = student.getCourse(courseName);
        course.addAssignment(assignment);
    }

    public double getCategoryAverage(String studentId, String courseName, Category category) {
        Student student = getStudent(studentId);
        Course course = student.getCourse(courseName);
        double avg = course.getCategoryAverage(category);
        return Double.isNaN(avg) ? 0.0 : avg;
    }

    public CourseGrade getCourseGrade(String studentId, String courseName) {
        Student student = getStudent(studentId);
        Course course = student.getCourse(courseName);
        return course.calculateCourseGrade();
    }

    public double calculateGPA(String studentId) {
        Student student = getStudent(studentId);

        double totalQualityPoints = 0.0;
        int totalCredits = 0;

        for (Course course : student.getCourses()) {
            CourseGrade grade = course.calculateCourseGrade();
            totalQualityPoints += grade.getLetterGrade().getGpaPoints() * course.getCreditHours();
            totalCredits += course.getCreditHours();
        }

        if (totalCredits == 0) {
            return 0.0;
        }

        double gpa = totalQualityPoints / totalCredits;
        return Math.round(gpa * 100.0) / 100.0;
    }

    public String generateTranscript(String studentId) {
        Student student = getStudent(studentId);

        StringBuilder sb = new StringBuilder();
        sb.append("Transcript\n");
        sb.append("Student ID: ").append(student.getStudentId()).append("\n");
        sb.append("Name: ").append(student.getName()).append("\n\n");

        for (Course course : student.getCourses()) {
            CourseGrade grade = course.calculateCourseGrade();
            sb.append(course.getCourseName())
                    .append(" (").append(course.getCreditHours()).append(" credits)")
                    .append(" -> ")
                    .append(grade)
                    .append("\n");
        }

        sb.append("\nCumulative GPA: ").append(String.format("%.2f", calculateGPA(studentId))).append("\n");
        return sb.toString();
    }

    private Student getStudent(String studentId) {
        Student student = studentsById.get(studentId);
        if (student == null) {
            throw new NoSuchElementException("Student not found: " + studentId);
        }
        return student;
    }
}
