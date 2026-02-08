package com.example.gradebook;

import java.util.*;

public class Student {
    private final String studentId;
    private final String name;
    private final Map<String, Course> coursesByName;

    public Student(String studentId, String name) {
        this.studentId = Objects.requireNonNull(studentId, "studentId");
        this.name = Objects.requireNonNull(name, "name");
        this.coursesByName = new HashMap<>();
    }

    public String getStudentId() { return studentId; }
    public String getName() { return name; }

    public Collection<Course> getCourses() {
        return Collections.unmodifiableCollection(coursesByName.values());
    }

    public Course getCourse(String courseName) {
        Course course = coursesByName.get(courseName);
        if (course == null) {
            throw new NoSuchElementException("Course not found: " + courseName);
        }
        return course;
    }

    public void enroll(Course course) {
        if (coursesByName.containsKey(course.getCourseName())) {
            throw new IllegalArgumentException("Student already enrolled in: " + course.getCourseName());
        }
        coursesByName.put(course.getCourseName(), course);
    }
}
