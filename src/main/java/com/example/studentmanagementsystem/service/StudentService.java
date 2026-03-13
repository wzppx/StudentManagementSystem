package com.example.studentmanagementsystem.service;

import com.example.studentmanagementsystem.model.Student;
import com.example.studentmanagementsystem.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class StudentService {
    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public Student saveStudent(Student student) {
        return studentRepository.save(student);
    }

    public Optional<Student> getStudentById(String id) {
        return studentRepository.findById(id);
    }

    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    public void deleteStudent(String id) {
        studentRepository.deleteById(id);
    }

    public List<Student> getStudentsByClass(String className) {
        return studentRepository.findByClassName(className);
    }

    public List<Student> getStudentsByGrade(int grade) {
        return studentRepository.findByGrade(grade);
    }

    public List<Student> getClassRanking(String className) {
        return studentRepository.findByClassName(className).stream()
                .sorted(Comparator.comparingDouble(Student::getTotalScore).reversed())
                .collect(Collectors.toList());
    }

    public List<Student> getGradeRanking(int grade) {
        return studentRepository.findByGrade(grade).stream()
                .sorted(Comparator.comparingDouble(Student::getTotalScore).reversed())
                .collect(Collectors.toList());
    }

    public double getClassAverageScore(String className) {
        List<Student> students = studentRepository.findByClassName(className);
        if (students.isEmpty()) return 0;
        double total = students.stream().mapToDouble(Student::getTotalScore).sum();
        return total / students.size();
    }

    public double getGradeAverageScore(int grade) {
        List<Student> students = studentRepository.findByGrade(grade);
        if (students.isEmpty()) return 0;
        double total = students.stream().mapToDouble(Student::getTotalScore).sum();
        return total / students.size();
    }

    public int getStudentClassRank(String studentId) {
        Optional<Student> studentOpt = studentRepository.findById(studentId);
        if (studentOpt.isEmpty()) return -1;
        
        Student student = studentOpt.get();
        List<Student> ranking = getClassRanking(student.getClassName());
        
        for (int i = 0; i < ranking.size(); i++) {
            if (ranking.get(i).getId().equals(studentId)) {
                return i + 1;
            }
        }
        return -1;
    }

    public int getStudentGradeRank(String studentId) {
        Optional<Student> studentOpt = studentRepository.findById(studentId);
        if (studentOpt.isEmpty()) return -1;
        
        Student student = studentOpt.get();
        List<Student> ranking = getGradeRanking(student.getGrade());
        
        for (int i = 0; i < ranking.size(); i++) {
            if (ranking.get(i).getId().equals(studentId)) {
                return i + 1;
            }
        }
        return -1;
    }

    public List<String> getAllClasses() {
        return studentRepository.findAll().stream()
                .map(Student::getClassName)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    public List<Integer> getAllGrades() {
        return studentRepository.findAll().stream()
                .map(Student::getGrade)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }
}
