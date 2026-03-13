package com.example.studentmanagementsystem.model;

import java.util.ArrayList;
import java.util.List;

public class StudentData {
    private List<Student> students;

    public StudentData() {
        this.students = new ArrayList<>();
    }

    public List<Student> getStudents() {
        return students;
    }

    public void setStudents(List<Student> students) {
        this.students = students;
    }
}
