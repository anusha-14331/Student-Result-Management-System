package com.student.result.model;

import java.util.List;

/**
 * Stored student result with computed totals/grade.
 */
public class Student {
    private String name;
    private String rollNumber;
    private String studentClass;
    private List<SubjectMark> subjects;

    private int total;
    private double average;
    private double percentage;
    private String grade;

    private long updatedAtEpochMs;

    public Student() {
        // Default constructor needed for JSON deserialization
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRollNumber() {
        return rollNumber;
    }

    public void setRollNumber(String rollNumber) {
        this.rollNumber = rollNumber;
    }

    public String getStudentClass() {
        return studentClass;
    }

    public void setStudentClass(String studentClass) {
        this.studentClass = studentClass;
    }

    public List<SubjectMark> getSubjects() {
        return subjects;
    }

    public void setSubjects(List<SubjectMark> subjects) {
        this.subjects = subjects;
    }

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public double getAverage() {
        return average;
    }

    public void setAverage(double average) {
        this.average = average;
    }

    public double getPercentage() {
        return percentage;
    }

    public void setPercentage(double percentage) {
        this.percentage = percentage;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    public long getUpdatedAtEpochMs() {
        return updatedAtEpochMs;
    }

    public void setUpdatedAtEpochMs(long updatedAtEpochMs) {
        this.updatedAtEpochMs = updatedAtEpochMs;
    }
}

