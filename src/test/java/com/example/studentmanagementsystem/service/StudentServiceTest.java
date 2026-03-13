package com.example.studentmanagementsystem.service;

import com.example.studentmanagementsystem.model.Student;
import com.example.studentmanagementsystem.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class StudentServiceTest {

    private StudentService studentService;
    private StudentRepository studentRepository;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        studentRepository = new StudentRepository();
        studentService = new StudentService(studentRepository);
    }

    @Test
    void testAddStudent() {
        Student student = studentService.addStudent(
                "张三", 18, "男", LocalDate.of(2006, 5, 15),
                "110101200605150001", "北京市", "北京市海淀区",
                "一班", "高三"
        );

        assertNotNull(student);
        assertNotNull(student.getId());
        assertEquals("张三", student.getName());
        assertEquals(18, student.getAge());
        assertEquals("男", student.getGender());
        assertEquals("一班", student.getClassName());
        assertEquals("高三", student.getGrade());
    }

    @Test
    void testAddStudentWithDuplicateIdCard() {
        studentService.addStudent(
                "张三", 18, "男", LocalDate.of(2006, 5, 15),
                "110101200605150001", "北京市", "北京市海淀区",
                "一班", "高三"
        );

        assertThrows(IllegalArgumentException.class, () -> {
            studentService.addStudent(
                    "李四", 17, "女", LocalDate.of(2007, 3, 10),
                    "110101200605150001", "北京市", "北京市朝阳区",
                    "二班", "高三"
            );
        });
    }

    @Test
    void testGetStudentById() {
        Student added = studentService.addStudent(
                "张三", 18, "男", LocalDate.of(2006, 5, 15),
                "110101200605150001", "北京市", "北京市海淀区",
                "一班", "高三"
        );

        Optional<Student> found = studentService.getStudentById(added.getId());
        assertTrue(found.isPresent());
        assertEquals("张三", found.get().getName());
    }

    @Test
    void testDeleteStudent() {
        Student added = studentService.addStudent(
                "张三", 18, "男", LocalDate.of(2006, 5, 15),
                "110101200605150001", "北京市", "北京市海淀区",
                "一班", "高三"
        );

        studentService.deleteStudent(added.getId());
        Optional<Student> found = studentService.getStudentById(added.getId());
        assertFalse(found.isPresent());
    }

    @Test
    void testAddScore() {
        Student student = studentService.addStudent(
                "张三", 18, "男", LocalDate.of(2006, 5, 15),
                "110101200605150001", "北京市", "北京市海淀区",
                "一班", "高三"
        );

        Student updated = studentService.addScore(student.getId(), "语文", 85.5);
        assertEquals(85.5, updated.getScore("语文"));
    }

    @Test
    void testAddScoreWithInvalidValue() {
        Student student = studentService.addStudent(
                "张三", 18, "男", LocalDate.of(2006, 5, 15),
                "110101200605150001", "北京市", "北京市海淀区",
                "一班", "高三"
        );

        assertThrows(IllegalArgumentException.class, () -> {
            studentService.addScore(student.getId(), "语文", 105.0);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            studentService.addScore(student.getId(), "语文", -5.0);
        });
    }

    @Test
    void testGetClassRanking() {
        Student s1 = studentService.addStudent(
                "张三", 18, "男", LocalDate.of(2006, 5, 15),
                "110101200605150001", "北京市", "北京市海淀区",
                "一班", "高三"
        );
        Student s2 = studentService.addStudent(
                "李四", 17, "女", LocalDate.of(2007, 3, 10),
                "110101200703100002", "北京市", "北京市朝阳区",
                "一班", "高三"
        );
        Student s3 = studentService.addStudent(
                "王五", 18, "男", LocalDate.of(2006, 8, 20),
                "110101200608200003", "北京市", "北京市西城区",
                "一班", "高三"
        );

        studentService.addScore(s1.getId(), "语文", 85.0);
        studentService.addScore(s1.getId(), "数学", 90.0);

        studentService.addScore(s2.getId(), "语文", 95.0);
        studentService.addScore(s2.getId(), "数学", 88.0);

        studentService.addScore(s3.getId(), "语文", 80.0);
        studentService.addScore(s3.getId(), "数学", 85.0);

        List<Student> ranking = studentService.getClassRanking("一班");

        assertEquals(3, ranking.size());
        assertEquals("李四", ranking.get(0).getName());
        assertEquals("张三", ranking.get(1).getName());
        assertEquals("王五", ranking.get(2).getName());
    }

    @Test
    void testGetGradeRanking() {
        Student s1 = studentService.addStudent(
                "张三", 18, "男", LocalDate.of(2006, 5, 15),
                "110101200605150001", "北京市", "北京市海淀区",
                "一班", "高三"
        );
        Student s2 = studentService.addStudent(
                "李四", 17, "女", LocalDate.of(2007, 3, 10),
                "110101200703100002", "北京市", "北京市朝阳区",
                "二班", "高三"
        );

        studentService.addScore(s1.getId(), "语文", 85.0);
        studentService.addScore(s2.getId(), "语文", 95.0);

        List<Student> ranking = studentService.getGradeRanking("高三");

        assertEquals(2, ranking.size());
        assertEquals("李四", ranking.get(0).getName());
    }

    @Test
    void testGetClassStatistics() {
        Student s1 = studentService.addStudent(
                "张三", 18, "男", LocalDate.of(2006, 5, 15),
                "110101200605150001", "北京市", "北京市海淀区",
                "一班", "高三"
        );
        Student s2 = studentService.addStudent(
                "李四", 17, "女", LocalDate.of(2007, 3, 10),
                "110101200703100002", "北京市", "北京市朝阳区",
                "一班", "高三"
        );

        studentService.addScore(s1.getId(), "语文", 85.0);
        studentService.addScore(s1.getId(), "数学", 90.0);
        studentService.addScore(s2.getId(), "语文", 95.0);
        studentService.addScore(s2.getId(), "数学", 88.0);

        Map<String, Object> stats = studentService.getClassStatistics("一班");

        assertEquals(2, stats.get("totalStudents"));
        assertEquals(2, stats.get("studentsWithScores"));

        @SuppressWarnings("unchecked")
        Map<String, Double> subjectAverages = (Map<String, Double>) stats.get("subjectAverages");
        assertEquals(90.0, subjectAverages.get("语文"));
        assertEquals(89.0, subjectAverages.get("数学"));
    }

    @Test
    void testSearchStudentsByName() {
        studentService.addStudent(
                "张三丰", 18, "男", LocalDate.of(2006, 5, 15),
                "110101200605150001", "北京市", "北京市海淀区",
                "一班", "高三"
        );
        studentService.addStudent(
                "张三", 17, "女", LocalDate.of(2007, 3, 10),
                "110101200703100002", "北京市", "北京市朝阳区",
                "二班", "高三"
        );
        studentService.addStudent(
                "李四", 18, "男", LocalDate.of(2006, 8, 20),
                "110101200608200003", "北京市", "北京市西城区",
                "一班", "高三"
        );

        List<Student> results = studentService.searchStudentsByName("张三");
        assertEquals(2, results.size());
    }

    @Test
    void testCalculateTotalAndAverageScore() {
        Student student = studentService.addStudent(
                "张三", 18, "男", LocalDate.of(2006, 5, 15),
                "110101200605150001", "北京市", "北京市海淀区",
                "一班", "高三"
        );

        studentService.addScore(student.getId(), "语文", 80.0);
        studentService.addScore(student.getId(), "数学", 90.0);
        studentService.addScore(student.getId(), "英语", 85.0);

        Optional<Student> updated = studentService.getStudentById(student.getId());
        assertTrue(updated.isPresent());

        assertEquals(255.0, updated.get().getTotalScore(), 0.01);
        assertEquals(85.0, updated.get().getAverageScore(), 0.01);
    }
}
