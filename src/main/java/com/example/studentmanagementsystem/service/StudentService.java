package com.example.studentmanagementsystem.service;

import com.example.studentmanagementsystem.model.Grade;
import com.example.studentmanagementsystem.model.Student;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class StudentService {
    private final DataService dataService;
    private List<Student> students;
    private List<Grade> grades;
    
    public StudentService(DataService dataService) {
        this.dataService = dataService;
        this.students = new ArrayList<>();
        this.grades = new ArrayList<>();
        loadData();
    }
    
    public void loadData() {
        students = dataService.loadStudents();
        grades = dataService.loadGrades();
    }
    
    public void saveData() {
        dataService.saveStudents(students);
        dataService.saveGrades(grades);
    }
    
    public void addStudent(Student student) {
        if (findStudentById(student.getId()).isPresent()) {
            throw new IllegalArgumentException("学号已存在: " + student.getId());
        }
        students.add(student);
        saveData();
    }
    
    public Optional<Student> findStudentById(String id) {
        return students.stream()
                .filter(s -> s.getId().equals(id))
                .findFirst();
    }
    
    public List<Student> getAllStudents() {
        return new ArrayList<>(students);
    }
    
    public List<Student> getStudentsByClassName(String className) {
        return students.stream()
                .filter(s -> s.getClassName().equals(className))
                .collect(Collectors.toList());
    }
    
    public List<String> getAllClassNames() {
        return students.stream()
                .map(Student::getClassName)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }
    
    public boolean updateStudent(Student updatedStudent) {
        for (int i = 0; i < students.size(); i++) {
            if (students.get(i).getId().equals(updatedStudent.getId())) {
                students.set(i, updatedStudent);
                saveData();
                return true;
            }
        }
        return false;
    }
    
    public boolean deleteStudent(String id) {
        boolean removed = students.removeIf(s -> s.getId().equals(id));
        if (removed) {
            grades.removeIf(g -> g.getStudentId().equals(id));
            saveData();
        }
        return removed;
    }
    
    public void addOrUpdateGrade(Grade grade) {
        grades.removeIf(g -> g.getStudentId().equals(grade.getStudentId()) 
                && g.getSemester().equals(grade.getSemester()));
        grades.add(grade);
        saveData();
    }
    
    public List<Grade> getGradesByStudentId(String studentId) {
        return grades.stream()
                .filter(g -> g.getStudentId().equals(studentId))
                .collect(Collectors.toList());
    }
    
    public List<Grade> getGradesByClassNameAndSemester(String className, String semester) {
        return grades.stream()
                .filter(g -> g.getClassName().equals(className) && g.getSemester().equals(semester))
                .collect(Collectors.toList());
    }
    
    public List<Grade> getAllGradesBySemester(String semester) {
        return grades.stream()
                .filter(g -> g.getSemester().equals(semester))
                .collect(Collectors.toList());
    }
    
    public List<Grade> getAllGrades() {
        return new ArrayList<>(grades);
    }
    
    public List<String> getAllSemesters() {
        return grades.stream()
                .map(Grade::getSemester)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }
}
