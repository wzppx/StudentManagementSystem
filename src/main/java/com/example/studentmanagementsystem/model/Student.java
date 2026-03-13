package com.example.studentmanagementsystem.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateSerializer;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class Student {
    private String id;
    private String name;
    private int age;
    private String gender;

    @JsonSerialize(using = LocalDateSerializer.class)
    @JsonDeserialize(using = LocalDateDeserializer.class)
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate birthDate;

    private String idCard;
    private String householdRegistration;
    private String homeAddress;
    private String className;
    private String grade;

    private Map<String, Double> scores;

    public Student() {
        this.id = UUID.randomUUID().toString();
        this.scores = new HashMap<>();
    }

    public Student(String name, int age, String gender, LocalDate birthDate, String idCard,
                   String householdRegistration, String homeAddress, String className, String grade) {
        this();
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.birthDate = birthDate;
        this.idCard = idCard;
        this.householdRegistration = householdRegistration;
        this.homeAddress = homeAddress;
        this.className = className;
        this.grade = grade;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }

    public String getIdCard() {
        return idCard;
    }

    public void setIdCard(String idCard) {
        this.idCard = idCard;
    }

    public String getHouseholdRegistration() {
        return householdRegistration;
    }

    public void setHouseholdRegistration(String householdRegistration) {
        this.householdRegistration = householdRegistration;
    }

    public String getHomeAddress() {
        return homeAddress;
    }

    public void setHomeAddress(String homeAddress) {
        this.homeAddress = homeAddress;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    public Map<String, Double> getScores() {
        return scores;
    }

    public void setScores(Map<String, Double> scores) {
        this.scores = scores;
    }

    public void addScore(String subject, Double score) {
        this.scores.put(subject, score);
    }

    public Double getScore(String subject) {
        return this.scores.get(subject);
    }

    @JsonIgnore
    public double getTotalScore() {
        return scores.values().stream().mapToDouble(Double::doubleValue).sum();
    }

    @JsonIgnore
    public double getAverageScore() {
        if (scores.isEmpty()) {
            return 0.0;
        }
        return getTotalScore() / scores.size();
    }

    @Override
    public String toString() {
        return String.format(
            "学生信息:\n" +
            "  ID: %s\n" +
            "  姓名: %s\n" +
            "  年龄: %d\n" +
            "  性别: %s\n" +
            "  出生日期: %s\n" +
            "  身份证号: %s\n" +
            "  户籍所在地: %s\n" +
            "  家庭住址: %s\n" +
            "  班级: %s\n" +
            "  年级: %s\n" +
            "  成绩: %s\n" +
            "  总分: %.2f\n" +
            "  平均分: %.2f",
            id, name, age, gender, birthDate, idCard, householdRegistration,
            homeAddress, className, grade, scores, getTotalScore(), getAverageScore()
        );
    }
}
