package com.example.studentmanagementsystem.service;

import com.example.studentmanagementsystem.model.Grade;
import com.example.studentmanagementsystem.model.Student;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class StatisticsService {
    private final StudentService studentService;
    
    public StatisticsService(StudentService studentService) {
        this.studentService = studentService;
    }
    
    public List<RankingResult> getClassRanking(String className, String semester) {
        List<Grade> grades = studentService.getGradesByClassNameAndSemester(className, semester);
        
        return grades.stream()
                .map(g -> {
                    Student student = studentService.findStudentById(g.getStudentId()).orElse(null);
                    return new RankingResult(
                            g.getStudentId(),
                            student != null ? student.getName() : "未知",
                            className,
                            g.getTotalScore(),
                            g.getAverageScore(),
                            0
                    );
                })
                .sorted(Comparator.comparingDouble(RankingResult::getTotalScore).reversed())
                .collect(Collectors.toList());
    }
    
    public List<RankingResult> getGradeRanking(String semester) {
        List<Grade> grades = studentService.getAllGradesBySemester(semester);
        
        return grades.stream()
                .map(g -> {
                    Student student = studentService.findStudentById(g.getStudentId()).orElse(null);
                    return new RankingResult(
                            g.getStudentId(),
                            student != null ? student.getName() : "未知",
                            g.getClassName(),
                            g.getTotalScore(),
                            g.getAverageScore(),
                            0
                    );
                })
                .sorted(Comparator.comparingDouble(RankingResult::getTotalScore).reversed())
                .collect(Collectors.toList());
    }
    
    public ClassStatistics getClassStatistics(String className, String semester) {
        List<Grade> grades = studentService.getGradesByClassNameAndSemester(className, semester);
        
        if (grades.isEmpty()) {
            return null;
        }
        
        DoubleSummaryStatistics stats = grades.stream()
                .flatMapToDouble(g -> g.getSubjects().values().stream().mapToDouble(Double::doubleValue))
                .summaryStatistics();
        
        double classAverage = grades.stream()
                .mapToDouble(Grade::getAverageScore)
                .average()
                .orElse(0);
        
        return new ClassStatistics(
                className,
                semester,
                grades.size(),
                stats.getMax(),
                stats.getMin(),
                classAverage,
                stats.getAverage()
        );
    }
    
    public Map<String, Double> getSubjectAverages(String className, String semester) {
        List<Grade> grades = studentService.getGradesByClassNameAndSemester(className, semester);
        
        Map<String, Double> subjectAverages = new HashMap<>();
        Map<String, List<Double>> subjectScores = new HashMap<>();
        
        for (Grade grade : grades) {
            grade.getSubjects().forEach((subject, score) -> {
                subjectScores.computeIfAbsent(subject, k -> new ArrayList<>()).add(score);
            });
        }
        
        subjectScores.forEach((subject, scores) -> {
            double avg = scores.stream().mapToDouble(Double::doubleValue).average().orElse(0);
            subjectAverages.put(subject, Math.round(avg * 100.0) / 100.0);
        });
        
        return subjectAverages;
    }
    
    public static class RankingResult {
        private final String studentId;
        private final String studentName;
        private final String className;
        private final double totalScore;
        private final double averageScore;
        private int rank;
        
        public RankingResult(String studentId, String studentName, String className,
                           double totalScore, double averageScore, int rank) {
            this.studentId = studentId;
            this.studentName = studentName;
            this.className = className;
            this.totalScore = totalScore;
            this.averageScore = averageScore;
            this.rank = rank;
        }
        
        public String getStudentId() { return studentId; }
        public String getStudentName() { return studentName; }
        public String getClassName() { return className; }
        public double getTotalScore() { return totalScore; }
        public double getAverageScore() { return averageScore; }
        public int getRank() { return rank; }
        public void setRank(int rank) { this.rank = rank; }
    }
    
    public static class ClassStatistics {
        private final String className;
        private final String semester;
        private final int studentCount;
        private final double maxScore;
        private final double minScore;
        private final double classAverage;
        private final double subjectAverage;
        
        public ClassStatistics(String className, String semester, int studentCount,
                             double maxScore, double minScore, double classAverage, double subjectAverage) {
            this.className = className;
            this.semester = semester;
            this.studentCount = studentCount;
            this.maxScore = maxScore;
            this.minScore = minScore;
            this.classAverage = Math.round(classAverage * 100.0) / 100.0;
            this.subjectAverage = Math.round(subjectAverage * 100.0) / 100.0;
        }
        
        public String getClassName() { return className; }
        public String getSemester() { return semester; }
        public int getStudentCount() { return studentCount; }
        public double getMaxScore() { return maxScore; }
        public double getMinScore() { return minScore; }
        public double getClassAverage() { return classAverage; }
        public double getSubjectAverage() { return subjectAverage; }
    }
}
