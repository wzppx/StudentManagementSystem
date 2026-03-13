package com.example.studentmanagementsystem;

import com.example.studentmanagementsystem.model.Student;
import com.example.studentmanagementsystem.model.SubjectScore;
import com.example.studentmanagementsystem.service.StudentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class StudentManagementSystemTests {

    @Autowired
    private StudentService studentService;

    @Test
    void testAddAndRetrieveStudent() {
        Student student = new Student("S001", "张三", 18, "男",
                LocalDate.of(2005, 5, 15), "440106200505151234",
                "广东省广州市", "广州市天河区", "高一(1)班", 10);

        studentService.saveStudent(student);

        var retrieved = studentService.getStudentById("S001");
        assertTrue(retrieved.isPresent());
        assertEquals("张三", retrieved.get().getName());
        assertEquals("高一(1)班", retrieved.get().getClassName());
    }

    @Test
    void testStudentScoreAndRanking() {
        Student s1 = new Student("R001", "学生1", 17, "女",
                LocalDate.of(2006, 1, 1), "111111111111111111",
                "北京", "北京", "高二(1)班", 11);
        s1.setScores(List.of(new SubjectScore("语文", 90), new SubjectScore("数学", 95)));

        Student s2 = new Student("R002", "学生2", 17, "男",
                LocalDate.of(2006, 1, 2), "222222222222222222",
                "北京", "北京", "高二(1)班", 11);
        s2.setScores(List.of(new SubjectScore("语文", 85), new SubjectScore("数学", 80)));

        studentService.saveStudent(s1);
        studentService.saveStudent(s2);

        List<Student> ranking = studentService.getClassRanking("高二(1)班");
        assertEquals(2, ranking.size());
        assertEquals("学生1", ranking.get(0).getName());
        assertEquals(185.0, ranking.get(0).getTotalScore());
    }

    @Test
    void testDeleteStudent() {
        Student student = new Student("D001", "测试删除", 16, "男",
                LocalDate.of(2007, 1, 1), "333333333333333333",
                "上海", "上海", "高一(2)班", 10);

        studentService.saveStudent(student);
        assertTrue(studentService.getStudentById("D001").isPresent());

        studentService.deleteStudent("D001");
        assertFalse(studentService.getStudentById("D001").isPresent());
    }

    @Test
    void testGradeRanking() {
        Student s1 = new Student("G001", "年级生1", 16, "男",
                LocalDate.of(2007, 1, 1), "444444444444444444",
                "深圳", "深圳", "高一(1)班", 10);
        s1.setScores(List.of(new SubjectScore("英语", 95)));

        Student s2 = new Student("G002", "年级生2", 16, "女",
                LocalDate.of(2007, 1, 2), "555555555555555555",
                "深圳", "深圳", "高一(2)班", 10);
        s2.setScores(List.of(new SubjectScore("英语", 98)));

        studentService.saveStudent(s1);
        studentService.saveStudent(s2);

        List<Student> ranking = studentService.getGradeRanking(10);
        assertTrue(ranking.stream().anyMatch(s -> s.getName().equals("年级生2")));
    }
}
