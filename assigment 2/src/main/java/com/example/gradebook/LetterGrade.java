package com.example.gradebook;

public enum LetterGrade {
    A(4.0),
    B(3.0),
    C(2.0),
    D(1.0),
    F(0.0);

    private final double gpaPoints;

    LetterGrade(double gpaPoints) {
        this.gpaPoints = gpaPoints;
    }

    public double getGpaPoints() {
        return gpaPoints;
    }

    public static LetterGrade fromPercentage(double percentage) {
        if (percentage >= 90.0) return A;
        if (percentage >= 80.0) return B;
        if (percentage >= 70.0) return C;
        if (percentage >= 60.0) return D;
        return F;
    }
}