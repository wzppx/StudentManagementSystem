package com.example.studentmanagementsystem;

import com.example.studentmanagementsystem.model.Gender;
import com.example.studentmanagementsystem.model.Grade;
import com.example.studentmanagementsystem.model.Student;
import com.example.studentmanagementsystem.service.DataService;
import com.example.studentmanagementsystem.service.StatisticsService;
import com.example.studentmanagementsystem.service.StudentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class StudentManagementSystemApplicationTests {

    @Autowired
    private DataService dataService;
    
    @Autowired
    private StudentService studentService;
    
    @Autowired
    private StatisticsService statisticsService;

    @BeforeEach
    void setUp() {
        studentService.loadData();
    }

    @Test
    void testAddStudent() {
        Student student = new Student(
            "TEST001", 
            "测试学生", 
            18, 
            Gender.MALE, 
            LocalDate.of(2006, 1, 15),
            "110101200601150011",
            "北京市海淀区",
            "北京市海淀区学院路1号",
            "高三1班"
        );
        
        studentService.addStudent(student);
        
        var found = studentService.findStudentById("TEST001");
        assertTrue(found.isPresent());
        assertEquals("测试学生", found.get().getName());
        assertEquals(Gender.MALE, found.get().getGender());
        
        studentService.deleteStudent("TEST001");
    }

    @Test
    void testAddGrade() {
        Student student = new Student(
            "TEST002", 
            "成绩测试", 
            17, 
            Gender.FEMALE, 
            LocalDate.of(2007, 5, 20),
            "110101200705200022",
            "北京市朝阳区",
            "北京市朝阳区建国路100号",
            "高二1班"
        );
        studentService.addStudent(student);
        
        Grade grade = new Grade("TEST002", "高二1班", "2024-2025-1");
        grade.addSubjectScore("语文", 85.5);
        grade.addSubjectScore("数学", 92.0);
        grade.addSubjectScore("英语", 88.5);
        
        studentService.addOrUpdateGrade(grade);
        
        List<Grade> grades = studentService.getGradesByStudentId("TEST002");
        assertFalse(grades.isEmpty());
        assertEquals(266.0, grades.get(0).getTotalScore(), 0.01);
        assertEquals(88.67, grades.get(0).getAverageScore(), 0.1);
        
        studentService.deleteStudent("TEST002");
    }

    @Test
    void testClassRanking() {
        Student s1 = new Student("RANK001", "排名测试1", 18, Gender.MALE, 
            LocalDate.of(2006, 3, 1), "110101200603010011", "北京", "北京", "排名班");
        Student s2 = new Student("RANK002", "排名测试2", 18, Gender.FEMALE, 
            LocalDate.of(2006, 4, 1), "110101200604010022", "北京", "北京", "排名班");
        
        studentService.addStudent(s1);
        studentService.addStudent(s2);
        
        Grade g1 = new Grade("RANK001", "排名班", "2024-2025-1");
        g1.addSubjectScore("数学", 90.0);
        studentService.addOrUpdateGrade(g1);
        
        Grade g2 = new Grade("RANK002", "排名班", "2024-2025-1");
        g2.addSubjectScore("数学", 95.0);
        studentService.addOrUpdateGrade(g2);
        
        List<StatisticsService.RankingResult> rankings = 
            statisticsService.getClassRanking("排名班", "2024-2025-1");
        
        assertEquals(2, rankings.size());
        assertEquals("RANK002", rankings.get(0).getStudentId());
        assertEquals(95.0, rankings.get(0).getTotalScore(), 0.01);
        
        studentService.deleteStudent("RANK001");
        studentService.deleteStudent("RANK002");
    }

    @Test
    void testClassStatistics() {
        Student s = new Student("STAT001", "统计测试", 18, Gender.MALE, 
            LocalDate.of(2006, 6, 1), "110101200606010011", "北京", "北京", "统计班");
        studentService.addStudent(s);
        
        Grade g = new Grade("STAT001", "统计班", "2024-2025-1");
        g.addSubjectScore("语文", 80.0);
        g.addSubjectScore("数学", 90.0);
        studentService.addOrUpdateGrade(g);
        
        StatisticsService.ClassStatistics stats = 
            statisticsService.getClassStatistics("统计班", "2024-2025-1");
        
        assertNotNull(stats);
        assertEquals(1, stats.getStudentCount());
        assertEquals(85.0, stats.getSubjectAverage(), 0.01);
        
        studentService.deleteStudent("STAT001");
    }

    @Test
    void testSubjectAverages() {
        Student s1 = new Student("SUBJ001", "科目测试1", 18, Gender.MALE, 
            LocalDate.of(2006, 7, 1), "110101200607010011", "北京", "北京", "科目班");
        Student s2 = new Student("SUBJ002", "科目测试2", 18, Gender.FEMALE, 
            LocalDate.of(2006, 8, 1), "110101200608010022", "北京", "北京", "科目班");
        
        studentService.addStudent(s1);
        studentService.addStudent(s2);
        
        Grade g1 = new Grade("SUBJ001", "科目班", "2024-2025-1");
        g1.addSubjectScore("语文", 80.0);
        g1.addSubjectScore("数学", 90.0);
        studentService.addOrUpdateGrade(g1);
        
        Grade g2 = new Grade("SUBJ002", "科目班", "2024-2025-1");
        g2.addSubjectScore("语文", 70.0);
        g2.addSubjectScore("数学", 100.0);
        studentService.addOrUpdateGrade(g2);
        
        Map<String, Double> averages = statisticsService.getSubjectAverages("科目班", "2024-2025-1");
        
        assertEquals(75.0, averages.get("语文"), 0.01);
        assertEquals(95.0, averages.get("数学"), 0.01);
        
        studentService.deleteStudent("SUBJ001");
        studentService.deleteStudent("SUBJ002");
    }

    @Test
    void testDataPersistence() {
        Student student = new Student(
            "PERSIST001", 
            "持久化测试", 
            19, 
            Gender.MALE, 
            LocalDate.of(2005, 12, 25),
            "110101200512250011",
            "上海市浦东新区",
            "上海市浦东新区陆家嘴",
            "高三2班"
        );
        
        studentService.addStudent(student);
        studentService.loadData();
        
        var found = studentService.findStudentById("PERSIST001");
        assertTrue(found.isPresent());
        assertEquals("持久化测试", found.get().getName());
        assertEquals("上海市浦东新区", found.get().getHouseholdRegistration());
        
        studentService.deleteStudent("PERSIST001");
    }
}
