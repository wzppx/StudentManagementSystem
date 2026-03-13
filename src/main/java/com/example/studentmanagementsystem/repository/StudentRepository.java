package com.example.studentmanagementsystem.repository;

import com.example.studentmanagementsystem.model.Student;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.stereotype.Repository;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class StudentRepository {
    private static final String FILE_PATH = "students.json";
    private final ObjectMapper objectMapper;
    private final File dataFile;

    public StudentRepository() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.dataFile = new File(FILE_PATH);
        initDataFile();
    }

    private void initDataFile() {
        if (!dataFile.exists()) {
            try {
                objectMapper.writeValue(dataFile, new ArrayList<Student>());
            } catch (IOException e) {
                throw new RuntimeException("Failed to create data file", e);
            }
        }
    }

    public List<Student> findAll() {
        try {
            return objectMapper.readValue(dataFile, new TypeReference<List<Student>>() {});
        } catch (IOException e) {
            throw new RuntimeException("Failed to read students data", e);
        }
    }

    public Optional<Student> findById(String id) {
        return findAll().stream()
                .filter(student -> student.getId().equals(id))
                .findFirst();
    }

    public List<Student> findByClassName(String className) {
        return findAll().stream()
                .filter(student -> student.getClassName().equals(className))
                .toList();
    }

    public List<Student> findByGrade(int grade) {
        return findAll().stream()
                .filter(student -> student.getGrade() == grade)
                .toList();
    }

    public Student save(Student student) {
        List<Student> students = findAll();
        students.removeIf(s -> s.getId().equals(student.getId()));
        students.add(student);
        try {
            objectMapper.writeValue(dataFile, students);
            return student;
        } catch (IOException e) {
            throw new RuntimeException("Failed to save student", e);
        }
    }

    public void deleteById(String id) {
        List<Student> students = findAll();
        students.removeIf(student -> student.getId().equals(id));
        try {
            objectMapper.writeValue(dataFile, students);
        } catch (IOException e) {
            throw new RuntimeException("Failed to delete student", e);
        }
    }
}
