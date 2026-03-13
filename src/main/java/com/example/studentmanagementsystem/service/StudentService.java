package com.example.studentmanagementsystem.service;

import com.example.studentmanagementsystem.model.Student;
import com.example.studentmanagementsystem.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public Student addStudent(String name, int age, String gender, LocalDate birthDate,
                              String idCard, String householdRegistration, String homeAddress,
                              String className, String grade) {
        if (studentRepository.existsByIdCard(idCard)) {
            throw new IllegalArgumentException("身份证号已存在");
        }

        Student student = new Student(name, age, gender, birthDate, idCard,
                householdRegistration, homeAddress, className, grade);
        return studentRepository.save(student);
    }

    public Student updateStudent(String id, String name, int age, String gender, LocalDate birthDate,
                                  String idCard, String householdRegistration, String homeAddress,
                                  String className, String grade) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("学生不存在"));

        student.setName(name);
        student.setAge(age);
        student.setGender(gender);
        student.setBirthDate(birthDate);
        student.setIdCard(idCard);
        student.setHouseholdRegistration(householdRegistration);
        student.setHomeAddress(homeAddress);
        student.setClassName(className);
        student.setGrade(grade);

        return studentRepository.save(student);
    }

    public void deleteStudent(String id) {
        studentRepository.deleteById(id);
    }

    public Optional<Student> getStudentById(String id) {
        return studentRepository.findById(id);
    }

    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    public Student addScore(String studentId, String subject, Double score) {
        if (score < 0 || score > 100) {
            throw new IllegalArgumentException("成绩必须在0-100之间");
        }

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("学生不存在"));

        student.addScore(subject, score);
        return studentRepository.save(student);
    }

    public Student updateScores(String studentId, Map<String, Double> scores) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("学生不存在"));

        for (Map.Entry<String, Double> entry : scores.entrySet()) {
            if (entry.getValue() < 0 || entry.getValue() > 100) {
                throw new IllegalArgumentException("成绩必须在0-100之间");
            }
            student.addScore(entry.getKey(), entry.getValue());
        }

        return studentRepository.save(student);
    }

    public List<Student> getClassRanking(String className) {
        List<Student> classStudents = studentRepository.findByClassName(className);
        return classStudents.stream()
                .sorted((s1, s2) -> Double.compare(s2.getTotalScore(), s1.getTotalScore()))
                .collect(Collectors.toList());
    }

    public List<Student> getGradeRanking(String grade) {
        List<Student> gradeStudents = studentRepository.findByGrade(grade);
        return gradeStudents.stream()
                .sorted((s1, s2) -> Double.compare(s2.getTotalScore(), s1.getTotalScore()))
                .collect(Collectors.toList());
    }

    public Map<String, Object> getClassStatistics(String className) {
        List<Student> classStudents = studentRepository.findByClassName(className);
        return calculateStatistics(classStudents, "班级: " + className);
    }

    public Map<String, Object> getGradeStatistics(String grade) {
        List<Student> gradeStudents = studentRepository.findByGrade(grade);
        return calculateStatistics(gradeStudents, "年级: " + grade);
    }

    private Map<String, Object> calculateStatistics(List<Student> students, String scope) {
        Map<String, Object> stats = new HashMap<>();
        stats.put("scope", scope);
        stats.put("totalStudents", students.size());

        if (students.isEmpty()) {
            return stats;
        }

        double totalScoreSum = 0;
        int studentsWithScores = 0;
        Map<String, List<Double>> subjectScores = new HashMap<>();

        for (Student student : students) {
            if (!student.getScores().isEmpty()) {
                totalScoreSum += student.getTotalScore();
                studentsWithScores++;

                for (Map.Entry<String, Double> entry : student.getScores().entrySet()) {
                    subjectScores.computeIfAbsent(entry.getKey(), k -> new ArrayList<>()).add(entry.getValue());
                }
            }
        }

        stats.put("studentsWithScores", studentsWithScores);
        stats.put("averageTotalScore", studentsWithScores > 0 ? totalScoreSum / studentsWithScores : 0);

        Map<String, Double> subjectAverages = new HashMap<>();
        for (Map.Entry<String, List<Double>> entry : subjectScores.entrySet()) {
            double avg = entry.getValue().stream().mapToDouble(Double::doubleValue).average().orElse(0);
            subjectAverages.put(entry.getKey(), avg);
        }
        stats.put("subjectAverages", subjectAverages);

        List<Student> rankedStudents = students.stream()
                .filter(s -> !s.getScores().isEmpty())
                .sorted((s1, s2) -> Double.compare(s2.getTotalScore(), s1.getTotalScore()))
                .collect(Collectors.toList());

        if (!rankedStudents.isEmpty()) {
            stats.put("topStudent", rankedStudents.get(0));
            stats.put("lowestStudent", rankedStudents.get(rankedStudents.size() - 1));
        }

        return stats;
    }

    public List<String> getAllClassNames() {
        return studentRepository.getAllClassNames();
    }

    public List<String> getAllGrades() {
        return studentRepository.getAllGrades();
    }

    public List<Student> searchStudentsByName(String name) {
        return studentRepository.findAll().stream()
                .filter(s -> s.getName().contains(name))
                .collect(Collectors.toList());
    }
}
