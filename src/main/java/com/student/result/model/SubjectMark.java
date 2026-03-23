package com.student.result.model;

/**
 * Represents a single subject and the mark obtained by the student.
 */
public class SubjectMark {
    private String subject;
    private int mark;

    public SubjectMark() {
        // Default constructor needed for JSON deserialization
    }

    public SubjectMark(String subject, int mark) {
        this.subject = subject;
        this.mark = mark;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public int getMark() {
        return mark;
    }

    public void setMark(int mark) {
        this.mark = mark;
    }
}

