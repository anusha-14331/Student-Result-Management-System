package com.student.result.util;

import com.student.result.model.StudentInput;
import com.student.result.model.SubjectMark;

import java.util.ArrayList;
import java.util.List;

/**
 * Basic input validation for beginner-friendly safety.
 */
public class Validation {
    public static final int MAX_MARK = 100;
    private static final String FORBIDDEN_DELIMITER_CHARS = "|";
    private static final String FORBIDDEN_SUBJECT_DELIMITER_CHARS = ":,|";

    private Validation() {
    }

    public static List<String> validateStudentInput(StudentInput input) {
        List<String> errors = new ArrayList<>();

        if (input == null) {
            errors.add("Request body is missing.");
            return errors;
        }

        if (isBlank(input.getName())) {
            errors.add("Student name cannot be empty.");
        } else if (containsAny(input.getName(), FORBIDDEN_DELIMITER_CHARS)) {
            errors.add("Student name cannot contain '|'.");
        }
        if (isBlank(input.getRollNumber())) {
            errors.add("Roll number cannot be empty.");
        } else if (containsAny(input.getRollNumber(), FORBIDDEN_DELIMITER_CHARS)) {
            errors.add("Roll number cannot contain '|'.");
        }
        if (isBlank(input.getStudentClass())) {
            errors.add("Class cannot be empty.");
        } else if (containsAny(input.getStudentClass(), FORBIDDEN_DELIMITER_CHARS)) {
            errors.add("Class cannot contain '|'.");
        }

        if (input.getSubjects() == null || input.getSubjects().isEmpty()) {
            errors.add("At least one subject is required.");
            return errors;
        }

        for (int i = 0; i < input.getSubjects().size(); i++) {
            SubjectMark sm = input.getSubjects().get(i);
            int index = i + 1;

            if (sm == null) {
                errors.add("Subject #" + index + " is missing.");
                continue;
            }

            if (isBlank(sm.getSubject())) {
                errors.add("Subject #" + index + " name cannot be empty.");
            } else if (containsAny(sm.getSubject(), FORBIDDEN_SUBJECT_DELIMITER_CHARS)) {
                errors.add("Subject #" + index + " cannot contain ':' or ','.");
            }

            // Mark validation
            if (sm.getMark() < 0 || sm.getMark() > MAX_MARK) {
                errors.add("Mark for subject #" + index + " must be between 0 and " + MAX_MARK + ".");
            }
        }

        return errors;
    }

    private static boolean containsAny(String s, String forbiddenChars) {
        if (s == null) return false;
        for (int i = 0; i < forbiddenChars.length(); i++) {
            if (s.indexOf(forbiddenChars.charAt(i)) >= 0) return true;
        }
        return false;
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}

