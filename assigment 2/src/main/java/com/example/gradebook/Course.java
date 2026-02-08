package com.example.gradebook;

import java.util.*;

public class Course {
    private final String courseName;
    private final int creditHours;
    private final Map<Category, Integer> categoryWeights; // percent weights
    private final List<Assignment> assignments;

    public Course(String courseName, int creditHours, Map<Category, Integer> categoryWeights) {
        this.courseName = Objects.requireNonNull(courseName, "courseName");
        if (creditHours <= 0) {
            throw new IllegalArgumentException("creditHours must be > 0");
        }
        this.creditHours = creditHours;

        this.categoryWeights = new EnumMap<>(Category.class);
        this.categoryWeights.putAll(Objects.requireNonNull(categoryWeights, "categoryWeights"));
        validateWeightsTotal100(this.categoryWeights);

        this.assignments = new ArrayList<>();
    }

    public String getCourseName() { return courseName; }
    public int getCreditHours() { return creditHours; }

    public List<Assignment> getAssignments() {
        return Collections.unmodifiableList(assignments);
    }

    public void addAssignment(Assignment assignment) {
        assignments.add(Objects.requireNonNull(assignment, "assignment"));
    }

    public double getCategoryAverage(Category category) {
        Objects.requireNonNull(category, "category");

        double totalPercent = 0.0;
        int count = 0;

        for (Assignment a : assignments) {
            if (a.getCategory() == category) {
                totalPercent += a.getPercentage();
                count++;
            }
        }
        if (count == 0) {
            return Double.NaN; // no assignments in this category
        }
        return totalPercent / count;
    }

    public CourseGrade calculateCourseGrade() {
        // Exclude categories with no assignments and re-normalize weights over included categories.
        Map<Category, Double> categoryAverages = new EnumMap<>(Category.class);

        for (Category c : Category.values()) {
            double avg = getCategoryAverage(c);
            if (!Double.isNaN(avg)) {
                categoryAverages.put(c, avg);
            }
        }

        if (categoryAverages.isEmpty()) {
            double pct = 0.0;
            return new CourseGrade(pct, LetterGrade.fromPercentage(pct));
        }

        int includedWeightSum = 0;
        for (Category c : categoryAverages.keySet()) {
            includedWeightSum += categoryWeights.getOrDefault(c, 0);
        }

        double weightedSum = 0.0;
        for (Map.Entry<Category, Double> entry : categoryAverages.entrySet()) {
            Category c = entry.getKey();
            double avg = entry.getValue();
            int weight = categoryWeights.getOrDefault(c, 0);
            weightedSum += avg * weight;
        }

        double finalPercent = weightedSum / includedWeightSum;
        finalPercent = roundToTwoDecimals(finalPercent);

        return new CourseGrade(finalPercent, LetterGrade.fromPercentage(finalPercent));
    }

    private static void validateWeightsTotal100(Map<Category, Integer> weights) {
        int sum = 0;
        for (Category c : Category.values()) {
            Integer w = weights.get(c);
            if (w == null) {
                throw new IllegalArgumentException("Missing weight for category: " + c);
            }
            if (w < 0) {
                throw new IllegalArgumentException("Weight cannot be negative: " + c);
            }
            sum += w;
        }
        if (sum != 100) {
            throw new IllegalArgumentException("Category weights must total 100, got: " + sum);
        }
    }

    private static double roundToTwoDecimals(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}