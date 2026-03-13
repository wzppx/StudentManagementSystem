package com.example.studentmanagementsystem.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Student {
    private String id;
    private String name;
    private int age;
    private String gender;
    private LocalDate birthDate;
    private String idCard;
    private String householdLocation;
    private String homeAddress;
    private String className;
    private int grade;
    private List<SubjectScore> scores = new ArrayList<>();

    public Student() {
    }

    public Student(String id, String name, int age, String gender, LocalDate birthDate, 
                   String idCard, String householdLocation, String homeAddress, 
                   String className, int grade) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.birthDate = birthDate;
        this.idCard = idCard;
        this.householdLocation = householdLocation;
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

    public String getHouseholdLocation() {
        return householdLocation;
    }

    public void setHouseholdLocation(String householdLocation) {
        this.householdLocation = householdLocation;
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

    public int getGrade() {
        return grade;
    }

    public void setGrade(int grade) {
        this.grade = grade;
    }

    public List<SubjectScore> getScores() {
        return scores;
    }

    public void setScores(List<SubjectScore> scores) {
        this.scores = scores;
    }

    public double getTotalScore() {
        return scores.stream().mapToDouble(SubjectScore::getScore).sum();
    }

    public double getAverageScore() {
        if (scores.isEmpty()) return 0;
        return getTotalScore() / scores.size();
    }
}
