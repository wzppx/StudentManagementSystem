package com.example.studentmanagementsystem.repository;

import com.example.studentmanagementsystem.model.Student;
import com.example.studentmanagementsystem.model.StudentData;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Repository;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class StudentRepository {

    private static final String DATA_FILE = "students.json";
    private final ObjectMapper objectMapper;
    private List<Student> students;

    public StudentRepository() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.students = new ArrayList<>();
    }

    @PostConstruct
    public void init() {
        loadData();
    }

    @PreDestroy
    public void cleanup() {
        saveData();
    }

    public void loadData() {
        File file = new File(DATA_FILE);
        if (file.exists()) {
            try {
                StudentData data = objectMapper.readValue(file, StudentData.class);
                this.students = data.getStudents();
                System.out.println("已加载 " + students.size() + " 条学生记录");
            } catch (IOException e) {
                System.err.println("加载数据失败: " + e.getMessage());
                this.students = new ArrayList<>();
            }
        } else {
            System.out.println("数据文件不存在，创建新数据库");
            this.students = new ArrayList<>();
        }
    }

    public void saveData() {
        try {
            StudentData data = new StudentData();
            data.setStudents(students);
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(new File(DATA_FILE), data);
            System.out.println("数据已保存");
        } catch (IOException e) {
            System.err.println("保存数据失败: " + e.getMessage());
        }
    }

    public Student save(Student student) {
        students.removeIf(s -> s.getId().equals(student.getId()));
        students.add(student);
        saveData();
        return student;
    }

    public void deleteById(String id) {
        students.removeIf(s -> s.getId().equals(id));
        saveData();
    }

    public Optional<Student> findById(String id) {
        return students.stream()
                .filter(s -> s.getId().equals(id))
                .findFirst();
    }

    public List<Student> findAll() {
        return new ArrayList<>(students);
    }

    public List<Student> findByClassName(String className) {
        return students.stream()
                .filter(s -> s.getClassName().equals(className))
                .collect(Collectors.toList());
    }

    public List<Student> findByGrade(String grade) {
        return students.stream()
                .filter(s -> s.getGrade().equals(grade))
                .collect(Collectors.toList());
    }

    public List<String> getAllClassNames() {
        return students.stream()
                .map(Student::getClassName)
                .distinct()
                .collect(Collectors.toList());
    }

    public List<String> getAllGrades() {
        return students.stream()
                .map(Student::getGrade)
                .distinct()
                .collect(Collectors.toList());
    }

    public boolean existsByIdCard(String idCard) {
        return students.stream()
                .anyMatch(s -> s.getIdCard().equals(idCard));
    }
}
