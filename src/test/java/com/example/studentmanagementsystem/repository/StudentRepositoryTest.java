package com.example.studentmanagementsystem.repository;

import com.example.studentmanagementsystem.model.Student;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class StudentRepositoryTest {

    private StudentRepository studentRepository;

    @BeforeEach
    void setUp() {
        studentRepository = new StudentRepository();
    }

    @Test
    void testSaveAndFindById() {
        Student student = new Student();
        student.setName("张三");
        student.setAge(18);
        student.setGender("男");
        student.setBirthDate(LocalDate.of(2006, 5, 15));
        student.setIdCard("110101200605150001");
        student.setHouseholdRegistration("北京市");
        student.setHomeAddress("北京市海淀区");
        student.setClassName("一班");
        student.setGrade("高三");

        Student saved = studentRepository.save(student);
        assertNotNull(saved.getId());

        Optional<Student> found = studentRepository.findById(saved.getId());
        assertTrue(found.isPresent());
        assertEquals("张三", found.get().getName());
    }

    @Test
    void testFindAll() {
        Student student1 = new Student();
        student1.setName("张三");
        student1.setIdCard("110101200605150001");
        student1.setClassName("一班");
        student1.setGrade("高三");

        Student student2 = new Student();
        student2.setName("李四");
        student2.setIdCard("110101200703100002");
        student2.setClassName("二班");
        student2.setGrade("高三");

        studentRepository.save(student1);
        studentRepository.save(student2);

        List<Student> all = studentRepository.findAll();
        assertEquals(2, all.size());
    }

    @Test
    void testDeleteById() {
        Student student = new Student();
        student.setName("张三");
        student.setIdCard("110101200605150001");
        student.setClassName("一班");
        student.setGrade("高三");

        Student saved = studentRepository.save(student);
        String id = saved.getId();

        studentRepository.deleteById(id);

        Optional<Student> found = studentRepository.findById(id);
        assertFalse(found.isPresent());
    }

    @Test
    void testFindByClassName() {
        Student student1 = new Student();
        student1.setName("张三");
        student1.setIdCard("110101200605150001");
        student1.setClassName("一班");
        student1.setGrade("高三");

        Student student2 = new Student();
        student2.setName("李四");
        student2.setIdCard("110101200703100002");
        student2.setClassName("二班");
        student2.setGrade("高三");

        Student student3 = new Student();
        student3.setName("王五");
        student3.setIdCard("110101200608200003");
        student3.setClassName("一班");
        student3.setGrade("高三");

        studentRepository.save(student1);
        studentRepository.save(student2);
        studentRepository.save(student3);

        List<Student> classOne = studentRepository.findByClassName("一班");
        assertEquals(2, classOne.size());
    }

    @Test
    void testFindByGrade() {
        Student student1 = new Student();
        student1.setName("张三");
        student1.setIdCard("110101200605150001");
        student1.setClassName("一班");
        student1.setGrade("高三");

        Student student2 = new Student();
        student2.setName("李四");
        student2.setIdCard("110101200703100002");
        student2.setClassName("一班");
        student2.setGrade("高二");

        studentRepository.save(student1);
        studentRepository.save(student2);

        List<Student> gradeThree = studentRepository.findByGrade("高三");
        assertEquals(1, gradeThree.size());
        assertEquals("张三", gradeThree.get(0).getName());
    }

    @Test
    void testExistsByIdCard() {
        Student student = new Student();
        student.setName("张三");
        student.setIdCard("110101200605150001");
        student.setClassName("一班");
        student.setGrade("高三");

        studentRepository.save(student);

        assertTrue(studentRepository.existsByIdCard("110101200605150001"));
        assertFalse(studentRepository.existsByIdCard("110101200605150002"));
    }

    @Test
    void testGetAllClassNames() {
        Student student1 = new Student();
        student1.setName("张三");
        student1.setIdCard("110101200605150001");
        student1.setClassName("一班");
        student1.setGrade("高三");

        Student student2 = new Student();
        student2.setName("李四");
        student2.setIdCard("110101200703100002");
        student2.setClassName("二班");
        student2.setGrade("高三");

        studentRepository.save(student1);
        studentRepository.save(student2);

        List<String> classNames = studentRepository.getAllClassNames();
        assertEquals(2, classNames.size());
        assertTrue(classNames.contains("一班"));
        assertTrue(classNames.contains("二班"));
    }

    @Test
    void testGetAllGrades() {
        Student student1 = new Student();
        student1.setName("张三");
        student1.setIdCard("110101200605150001");
        student1.setClassName("一班");
        student1.setGrade("高三");

        Student student2 = new Student();
        student2.setName("李四");
        student2.setIdCard("110101200703100002");
        student2.setClassName("一班");
        student2.setGrade("高二");

        studentRepository.save(student1);
        studentRepository.save(student2);

        List<String> grades = studentRepository.getAllGrades();
        assertEquals(2, grades.size());
        assertTrue(grades.contains("高三"));
        assertTrue(grades.contains("高二"));
    }

    @Test
    void testUpdateStudent() {
        Student student = new Student();
        student.setName("张三");
        student.setAge(18);
        student.setIdCard("110101200605150001");
        student.setClassName("一班");
        student.setGrade("高三");

        Student saved = studentRepository.save(student);
        String id = saved.getId();

        saved.setName("张三丰");
        saved.setAge(19);
        studentRepository.save(saved);

        Optional<Student> updated = studentRepository.findById(id);
        assertTrue(updated.isPresent());
        assertEquals("张三丰", updated.get().getName());
        assertEquals(19, updated.get().getAge());
    }
}
