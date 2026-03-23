package com.student.result.storage;

import com.student.result.model.SubjectMark;
import com.student.result.model.Student;
import com.student.result.service.GradeCalculator;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.nio.charset.StandardCharsets;

/**
 * Simple file-backed repository.
 * Data is stored in: data/students.txt (relative to where the app is launched).
 *
 * Line format:
 * rollNumber|studentName|studentClass|subject1:mark1,subject2:mark2
 */
public class StudentRepository {
    private final Map<String, Student> studentsByRoll = new ConcurrentHashMap<>();

    private final Path dataDir;
    private final Path studentsFile;

    public StudentRepository() throws IOException {
        this.dataDir = Paths.get("data");
        this.studentsFile = dataDir.resolve("students.txt");
        loadFromDisk();
    }

    public synchronized Optional<Student> findByRoll(String rollNumber) {
        if (rollNumber == null) return Optional.empty();
        return Optional.ofNullable(studentsByRoll.get(normalizeRoll(rollNumber)));
    }

    public synchronized List<Student> findAllSorted() {
        List<Student> list = new ArrayList<>(studentsByRoll.values());
        list.sort(Comparator.comparing(Student::getRollNumber, Comparator.nullsLast(String::compareTo)));
        return list;
    }

    public synchronized void upsert(Student student) throws IOException {
        if (student == null || student.getRollNumber() == null) {
            return;
        }
        studentsByRoll.put(normalizeRoll(student.getRollNumber()), student);
        saveToDisk();
    }

    private synchronized void loadFromDisk() throws IOException {
        if (!Files.exists(studentsFile)) {
            // First run: start with empty data.
            return;
        }

        List<String> lines = Files.readAllLines(studentsFile, StandardCharsets.UTF_8);
        for (String line : lines) {
            if (line == null) continue;
            line = line.trim();
            if (line.isEmpty()) continue;

            // Split into exactly 4 parts.
            String[] parts = line.split("\\|", 4);
            if (parts.length != 4) continue;

            String roll = parts[0];
            String name = parts[1];
            String studentClass = parts[2];
            String subjectsPart = parts[3];

            List<SubjectMark> subjects = new ArrayList<>();
            if (!subjectsPart.trim().isEmpty()) {
                String[] items = subjectsPart.split(",");
                for (String item : items) {
                    if (item == null || item.trim().isEmpty()) continue;
                    int idx = item.lastIndexOf(':');
                    if (idx <= 0 || idx >= item.length() - 1) continue;

                    String subject = item.substring(0, idx);
                    String markRaw = item.substring(idx + 1);
                    int mark = Integer.parseInt(markRaw);
                    subjects.add(new SubjectMark(subject, mark));
                }
            }

            GradeCalculator.Result computed = GradeCalculator.calculate(subjects);

            Student student = new Student();
            student.setRollNumber(roll);
            student.setName(name);
            student.setStudentClass(studentClass);
            student.setSubjects(subjects);
            student.setTotal(computed.total);
            student.setAverage(computed.average);
            student.setPercentage(computed.percentage);
            student.setGrade(computed.grade);
            student.setUpdatedAtEpochMs(0);

            if (student.getRollNumber() != null) {
                studentsByRoll.put(normalizeRoll(student.getRollNumber()), student);
            }
        }
    }

    private synchronized void saveToDisk() throws IOException {
        Files.createDirectories(dataDir);

        List<Student> list = new ArrayList<>(studentsByRoll.values());
        list.sort(Comparator.comparing(Student::getRollNumber, Comparator.nullsLast(String::compareTo)));

        List<String> lines = new ArrayList<>();
        for (Student s : list) {
            StringBuilder sb = new StringBuilder();
            sb.append(s.getRollNumber()).append("|");
            sb.append(s.getName()).append("|");
            sb.append(s.getStudentClass()).append("|");

            List<SubjectMark> subjects = s.getSubjects();
            boolean first = true;
            if (subjects != null) {
                for (SubjectMark sm : subjects) {
                    if (!first) sb.append(",");
                    String subject = sm == null ? "" : sm.getSubject();
                    int mark = sm == null ? 0 : sm.getMark();
                    sb.append(subject).append(":").append(mark);
                    first = false;
                }
            }

            lines.add(sb.toString());
        }

        Files.write(studentsFile, lines, StandardCharsets.UTF_8);
    }

    private static String normalizeRoll(String rollNumber) {
        return rollNumber.trim();
    }
}

