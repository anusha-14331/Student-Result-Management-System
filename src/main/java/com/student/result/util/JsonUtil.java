package com.student.result.util;

import com.student.result.model.Student;
import com.student.result.model.SubjectMark;

import java.util.List;

/**
 * Minimal JSON builder (no external libraries).
 * Used only for API responses.
 */
public class JsonUtil {
    private JsonUtil() {
    }

    public static String toJsonError(String message) {
        return "{\"error\":" + toJsonString(message) + "}";
    }

    public static String toJsonStudent(Student student) {
        if (student == null) return "null";

        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"name\":").append(toJsonString(student.getName()));
        sb.append(",\"rollNumber\":").append(toJsonString(student.getRollNumber()));
        sb.append(",\"studentClass\":").append(toJsonString(student.getStudentClass()));
        sb.append(",\"subjects\":").append(toJsonSubjects(student.getSubjects()));

        sb.append(",\"total\":").append(student.getTotal());
        sb.append(",\"average\":").append(student.getAverage());
        sb.append(",\"percentage\":").append(student.getPercentage());
        sb.append(",\"grade\":").append(toJsonString(student.getGrade()));

        sb.append(",\"updatedAtEpochMs\":").append(student.getUpdatedAtEpochMs());
        sb.append("}");
        return sb.toString();
    }

    public static String toJsonStudents(List<Student> students) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\"students\":[");

        boolean first = true;
        for (Student s : students) {
            if (!first) sb.append(",");
            sb.append(toJsonStudent(s));
            first = false;
        }

        sb.append("]}");
        return sb.toString();
    }

    private static String toJsonSubjects(List<SubjectMark> subjects) {
        if (subjects == null) return "[]";

        StringBuilder sb = new StringBuilder();
        sb.append("[");
        boolean first = true;
        for (SubjectMark sm : subjects) {
            if (!first) sb.append(",");
            String subject = sm == null ? "" : sm.getSubject();
            int mark = sm == null ? 0 : sm.getMark();
            sb.append("{\"subject\":").append(toJsonString(subject)).append(",\"mark\":").append(mark).append("}");
            first = false;
        }
        sb.append("]");
        return sb.toString();
    }

    public static String toJsonString(String s) {
        if (s == null) s = "";
        return "\"" + escapeJson(s) + "\"";
    }

    private static String escapeJson(String s) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"':
                    sb.append("\\\"");
                    break;
                case '\\':
                    sb.append("\\\\");
                    break;
                case '\b':
                    sb.append("\\b");
                    break;
                case '\f':
                    sb.append("\\f");
                    break;
                case '\n':
                    sb.append("\\n");
                    break;
                case '\r':
                    sb.append("\\r");
                    break;
                case '\t':
                    sb.append("\\t");
                    break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
            }
        }
        return sb.toString();
    }
}

