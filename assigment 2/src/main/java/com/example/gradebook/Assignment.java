package com.example.gradebook;

import java.util.Objects;

public final class Assignment {
    private final String name;
    private final Double pointsEarned;     // can be null -> treated as 0
    private final double pointsPossible;
    private final Category category;

    public Assignment(String name, Double pointsEarned, double pointsPossible, Category category) {
        this.name = Objects.requireNonNull(name, "name");
        this.category = Objects.requireNonNull(category, "category");
        if (pointsPossible <= 0) {
            throw new IllegalArgumentException("pointsPossible must be > 0");
        }
        if (pointsEarned != null && (pointsEarned < 0 || pointsEarned > pointsPossible)) {
            throw new IllegalArgumentException("pointsEarned must be within [0, pointsPossible]");
        }
        this.pointsEarned = pointsEarned;
        this.pointsPossible = pointsPossible;
    }

    public String getName() { return name; }

    public double getPointsEarnedOrZero() {
        return pointsEarned == null ? 0.0 : pointsEarned;
    }

    public double getPointsPossible() { return pointsPossible; }
    public Category getCategory() { return category; }

    public double getPercentage() {
        return (getPointsEarnedOrZero() / pointsPossible) * 100.0;
    }
}