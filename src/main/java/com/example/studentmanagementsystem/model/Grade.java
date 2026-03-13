package com.example.studentmanagementsystem.model;

import java.util.HashMap;
import java.util.Map;

public class Grade {
    private String studentId;
    private String className;
    private String semester;
    private Map<String, Double> subjects;
    
    public Grade() {
        this.subjects = new HashMap<>();
    }
    
    public Grade(String studentId, String className, String semester) {
        this.studentId = studentId;
        this.className = className;
        this.semester = semester;
        this.subjects = new HashMap<>();
    }
    
    public void addSubjectScore(String subjectName, double score) {
        subjects.put(subjectName, score);
    }
    
    public Double getSubjectScore(String subjectName) {
        return subjects.get(subjectName);
    }
    
    public double getTotalScore() {
        return subjects.values().stream().mapToDouble(Double::doubleValue).sum();
    }
    
    public double getAverageScore() {
        if (subjects.isEmpty()) return 0;
        return subjects.values().stream().mapToDouble(Double::doubleValue).average().orElse(0);
    }
    
    public String getStudentId() {
        return studentId;
    }
    
    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }
    
    public String getClassName() {
        return className;
    }
    
    public void setClassName(String className) {
        this.className = className;
    }
    
    public String getSemester() {
        return semester;
    }
    
    public void setSemester(String semester) {
        this.semester = semester;
    }
    
    public Map<String, Double> getSubjects() {
        return subjects;
    }
    
    public void setSubjects(Map<String, Double> subjects) {
        this.subjects = subjects;
    }
}
