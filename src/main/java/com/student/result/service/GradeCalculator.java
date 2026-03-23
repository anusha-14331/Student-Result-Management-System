package com.student.result.service;

import com.student.result.model.SubjectMark;

import java.math.RoundingMode;
import java.util.List;

/**
 * Calculates total, average, percentage and grade using marks.
 */
public class GradeCalculator {

    private static final int MAX_MARK = 100;

    public static Result calculate(List<SubjectMark> subjects) {
        int total = 0;
        for (SubjectMark sm : subjects) {
            total += sm.getMark();
        }

        int n = subjects.size();
        double average = n == 0 ? 0 : (double) total / n;
        double percentage = (n == 0) ? 0 : (total * 100.0) / (n * MAX_MARK);

        average = round(average, 2);
        percentage = round(percentage, 2);

        String grade = gradeFromPercentage(percentage);
        return new Result(total, average, percentage, grade);
    }

    /**
     * Typical grading scale (resume-friendly and easy to understand).
     */
    private static String gradeFromPercentage(double percentage) {
        if (percentage >= 90) return "A";
        if (percentage >= 80) return "B";
        if (percentage >= 70) return "C";
        if (percentage >= 60) return "D";
        if (percentage >= 50) return "E";
        return "F";
    }

    private static double round(double value, int decimals) {
        // Avoid BigDecimal boilerplate with a small, readable rounding approach.
        java.math.BigDecimal bd = java.math.BigDecimal.valueOf(value);
        bd = bd.setScale(decimals, RoundingMode.HALF_UP);
        return bd.doubleValue();
    }

    /**
     * Holds computed fields so service/repository stay clean.
     */
    public static class Result {
        public final int total;
        public final double average;
        public final double percentage;
        public final String grade;

        public Result(int total, double average, double percentage, String grade) {
            this.total = total;
            this.average = average;
            this.percentage = percentage;
            this.grade = grade;
        }
    }
}

