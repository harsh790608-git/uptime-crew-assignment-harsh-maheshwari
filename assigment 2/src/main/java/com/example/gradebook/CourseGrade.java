package com.example.gradebook;

public final class CourseGrade {
    private final double percentage;
    private final LetterGrade letterGrade;

    public CourseGrade(double percentage, LetterGrade letterGrade) {
        this.percentage = percentage;
        this.letterGrade = letterGrade;
    }

    public double getPercentage() { return percentage; }
    public LetterGrade getLetterGrade() { return letterGrade; }

    @Override
    public String toString() {
        return String.format("%.2f%% (%s)", percentage, letterGrade);
    }
}