package com.student.result.api;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.student.result.model.Student;
import com.student.result.model.StudentInput;
import com.student.result.model.SubjectMark;
import com.student.result.service.StudentService;
import com.student.result.util.JsonUtil;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * API for adding students and fetching results.
 *
 * Endpoints:
 * - GET  /api/students
 * - POST /api/students  (application/x-www-form-urlencoded)
 * - GET  /api/students/{rollNumber}
 */
public class StudentApi implements HttpHandler {
    private final StudentService service;

    public StudentApi(StudentService service) {
        this.service = service;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            String method = exchange.getRequestMethod();
            String path = exchange.getRequestURI().getPath();

            if ("/api/students".equals(path)) {
                handleStudentsCollection(exchange, method);
                return;
            }

            if (path != null && path.startsWith("/api/students/")) {
                handleStudentByRoll(exchange, method, path);
                return;
            }

            sendJson(exchange, 404, JsonUtil.toJsonError("Not found."));
        } catch (Exception e) {
            sendJson(exchange, 500, JsonUtil.toJsonError("Server error: " + e.getMessage()));
        }
    }

    private void handleStudentByRoll(HttpExchange exchange, String method, String path) throws IOException {
        if (!"GET".equalsIgnoreCase(method)) {
            sendJson(exchange, 405, JsonUtil.toJsonError("Method not allowed."));
            return;
        }

        String roll = path.substring("/api/students/".length());
        if (roll.isBlank()) {
            sendJson(exchange, 400, JsonUtil.toJsonError("Roll number is missing."));
            return;
        }

        Student student = service.getByRoll(roll);
        if (student == null) {
            sendJson(exchange, 404, JsonUtil.toJsonError("Student not found for roll: " + roll));
            return;
        }

        sendJson(exchange, 200, JsonUtil.toJsonStudent(student));
    }

    private void handleStudentsCollection(HttpExchange exchange, String method) throws IOException {
        if ("GET".equalsIgnoreCase(method)) {
            List<Student> students = service.getAllSorted();
            sendJson(exchange, 200, JsonUtil.toJsonStudents(students));
            return;
        }

        if ("POST".equalsIgnoreCase(method)) {
            String body = readRequestBody(exchange);
            if (body == null || body.trim().isEmpty()) {
                sendJson(exchange, 400, JsonUtil.toJsonError("Request body is missing."));
                return;
            }

            Map<String, String> form = parseUrlEncoded(body);
            try {
                StudentInput input = buildStudentInput(form);
                Student created = service.addOrUpdate(input);

                // Keep the response shape compatible with the frontend.
                String json = "{\"message\":" + JsonUtil.toJsonString("Student result saved successfully.")
                        + ",\"student\":" + JsonUtil.toJsonStudent(created) + "}";
                sendJson(exchange, 200, json);
            } catch (NumberFormatException nfe) {
                sendJson(exchange, 400, JsonUtil.toJsonError("Invalid number value in request."));
            } catch (IllegalArgumentException iae) {
                sendJson(exchange, 400, JsonUtil.toJsonError(iae.getMessage()));
            }
            return;
        }

        sendJson(exchange, 405, JsonUtil.toJsonError("Method not allowed."));
    }

    private StudentInput buildStudentInput(Map<String, String> form) {
        StudentInput input = new StudentInput();
        input.setName(safeGet(form, "name"));
        input.setRollNumber(safeGet(form, "rollNumber"));
        input.setStudentClass(safeGet(form, "studentClass"));

        String subjectCountRaw = safeGet(form, "subjectCount");
        int subjectCount = Integer.parseInt(subjectCountRaw);

        List<SubjectMark> subjects = new ArrayList<>();
        for (int i = 0; i < subjectCount; i++) {
            String subjectKey = "subject" + i;
            String markKey = "mark" + i;

            String subject = safeGet(form, subjectKey);
            String markRaw = safeGet(form, markKey);
            int mark = Integer.parseInt(markRaw);

            SubjectMark sm = new SubjectMark(subject, mark);
            subjects.add(sm);
        }

        input.setSubjects(subjects);
        return input;
    }

    private String safeGet(Map<String, String> map, String key) {
        String v = map.get(key);
        return v == null ? "" : v;
    }

    private Map<String, String> parseUrlEncoded(String body) throws IOException {
        Map<String, String> map = new HashMap<>();
        String[] pairs = body.split("&");
        for (String pair : pairs) {
            if (pair == null || pair.isEmpty()) continue;
            int idx = pair.indexOf('=');
            String k = idx >= 0 ? pair.substring(0, idx) : pair;
            String v = idx >= 0 ? pair.substring(idx + 1) : "";

            k = URLDecoder.decode(k, StandardCharsets.UTF_8.name());
            v = URLDecoder.decode(v, StandardCharsets.UTF_8.name());
            map.put(k, v);
        }
        return map;
    }

    private String readRequestBody(HttpExchange exchange) throws IOException {
        try (InputStream is = exchange.getRequestBody()) {
            byte[] bytes = is.readAllBytes();
            return new String(bytes, StandardCharsets.UTF_8);
        }
    }

    private void sendJson(HttpExchange exchange, int status, String json) throws IOException {
        byte[] responseBytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(status, responseBytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(responseBytes);
        }
    }
}

