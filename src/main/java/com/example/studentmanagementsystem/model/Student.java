package com.example.studentmanagementsystem.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Student {
    private String id;
    private String name;
    private int age;
    private Gender gender;
    private LocalDate birthDate;
    private String idCard;
    private String householdRegistration;
    private String homeAddress;
    private String className;
    
    public Student() {}
    
    public Student(String id, String name, int age, Gender gender, LocalDate birthDate,
                   String idCard, String householdRegistration, String homeAddress, String className) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.birthDate = birthDate;
        this.idCard = idCard;
        this.householdRegistration = householdRegistration;
        this.homeAddress = homeAddress;
        this.className = className;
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
    
    public Gender getGender() {
        return gender;
    }
    
    public void setGender(Gender gender) {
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
    
    public String getBirthDateFormatted() {
        if (birthDate == null) return "";
        return birthDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
    }
    
    @Override
    public String toString() {
        return String.format("学号: %s | 姓名: %s | 年龄: %d | 性别: %s | 班级: %s",
                id, name, age, gender.getDescription(), className);
    }
}
