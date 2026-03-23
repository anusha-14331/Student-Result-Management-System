package com.student.result.service;

import com.student.result.model.Student;
import com.student.result.model.StudentInput;
import com.student.result.service.GradeCalculator.Result;
import com.student.result.storage.StudentRepository;
import com.student.result.util.Validation;

import java.io.IOException;
import java.util.List;

/**
 * Business logic: validate -> calculate -> store.
 */
public class StudentService {
    private final StudentRepository repository;

    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }

    public Student addOrUpdate(StudentInput input) throws IOException {
        List<String> errors = Validation.validateStudentInput(input);
        if (!errors.isEmpty()) {
            // Throwing an exception is easy for the API handler to translate into a 400 response.
            throw new IllegalArgumentException(String.join(" | ", errors));
        }

        // Calculate totals/percentage/grade.
        Result result = GradeCalculator.calculate(input.getSubjects());

        Student student = new Student();
        student.setName(input.getName().trim());
        student.setRollNumber(input.getRollNumber().trim());
        student.setStudentClass(input.getStudentClass().trim());
        student.setSubjects(input.getSubjects());

        student.setTotal(result.total);
        student.setAverage(result.average);
        student.setPercentage(result.percentage);
        student.setGrade(result.grade);
        student.setUpdatedAtEpochMs(System.currentTimeMillis());

        repository.upsert(student);
        return student;
    }

    public Student getByRoll(String rollNumber) {
        return repository.findByRoll(rollNumber).orElse(null);
    }

    public List<Student> getAllSorted() {
        return repository.findAllSorted();
    }
}

