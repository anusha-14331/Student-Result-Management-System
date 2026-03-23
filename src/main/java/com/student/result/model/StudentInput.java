package com.student.result.model;

import java.util.List;

/**
 * Request payload coming from the frontend when adding/updating a student.
 */
public class StudentInput {
    private String name;
    private String rollNumber;
    private String studentClass;
    private List<SubjectMark> subjects;

    public StudentInput() {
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
}

