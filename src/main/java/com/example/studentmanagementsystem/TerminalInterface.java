package com.example.studentmanagementsystem;

import com.example.studentmanagementsystem.model.Student;
import com.example.studentmanagementsystem.model.SubjectScore;
import com.example.studentmanagementsystem.service.StudentService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

@Component
public class TerminalInterface implements CommandLineRunner {
    private final StudentService studentService;
    private final Scanner scanner;
    private final DateTimeFormatter dateFormatter;

    public TerminalInterface(StudentService studentService) {
        this.studentService = studentService;
        this.scanner = new Scanner(System.in);
        this.dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    }

    @Override
    public void run(String... args) {
        System.out.println("========================================");
        System.out.println("    学生管理系统 V1.0");
        System.out.println("========================================");
        
        while (true) {
            showMainMenu();
            String choice = scanner.nextLine();
            handleChoice(choice);
        }
    }

    private void showMainMenu() {
        System.out.println("\n\n请选择操作：");
        System.out.println("1. 录入学生信息");
        System.out.println("2. 录入学生成绩");
        System.out.println("3. 查询学生信息");
        System.out.println("4. 班级统计排名");
        System.out.println("5. 年级统计排名");
        System.out.println("6. 查看所有学生");
        System.out.println("7. 删除学生");
        System.out.println("0. 退出系统");
        System.out.print("请输入选项：");
    }

    private void handleChoice(String choice) {
        switch (choice) {
            case "1" -> addStudent();
            case "2" -> addStudentScore();
            case "3" -> queryStudent();
            case "4" -> classRanking();
            case "5" -> gradeRanking();
            case "6" -> listAllStudents();
            case "7" -> deleteStudent();
            case "0" -> {
                System.out.println("感谢使用学生管理系统！");
                System.exit(0);
            }
            default -> System.out.println("无效选项，请重新输入！");
        }
    }

    private void addStudent() {
        System.out.println("\n=== 录入学生信息 ===");
        System.out.print("学号：");
        String id = scanner.nextLine();
        
        if (studentService.getStudentById(id).isPresent()) {
            System.out.println("该学号已存在！");
            return;
        }

        System.out.print("姓名：");
        String name = scanner.nextLine();
        
        System.out.print("年龄：");
        int age = Integer.parseInt(scanner.nextLine());
        
        System.out.print("性别（男/女）：");
        String gender = scanner.nextLine();
        
        System.out.print("出生日期（yyyy-MM-dd）：");
        LocalDate birthDate = LocalDate.parse(scanner.nextLine(), dateFormatter);
        
        System.out.print("身份证号：");
        String idCard = scanner.nextLine();
        
        System.out.print("户籍所在地：");
        String householdLocation = scanner.nextLine();
        
        System.out.print("家庭住址：");
        String homeAddress = scanner.nextLine();
        
        System.out.print("班级：");
        String className = scanner.nextLine();
        
        System.out.print("年级：");
        int grade = Integer.parseInt(scanner.nextLine());

        Student student = new Student(id, name, age, gender, birthDate, 
                idCard, householdLocation, homeAddress, className, grade);
        
        studentService.saveStudent(student);
        System.out.println("学生信息录入成功！");
    }

    private void addStudentScore() {
        System.out.println("\n=== 录入学生成绩 ===");
        System.out.print("请输入学生学号：");
        String id = scanner.nextLine();
        
        Optional<Student> studentOpt = studentService.getStudentById(id);
        if (studentOpt.isEmpty()) {
            System.out.println("未找到该学生！");
            return;
        }

        Student student = studentOpt.get();
        System.out.println("学生：" + student.getName() + "（" + student.getClassName() + "）");
        
        List<SubjectScore> scores = new ArrayList<>();
        while (true) {
            System.out.print("请输入科目名称（输入 '完成' 结束录入）：");
            String subjectName = scanner.nextLine();
            if ("完成".equals(subjectName)) {
                break;
            }
            
            System.out.print("请输入成绩：");
            double score = Double.parseDouble(scanner.nextLine());
            
            scores.add(new SubjectScore(subjectName, score));
            System.out.println("科目 " + subjectName + " 成绩已录入！");
        }

        student.setScores(scores);
        studentService.saveStudent(student);
        System.out.println("所有成绩录入成功！");
    }

    private void queryStudent() {
        System.out.println("\n=== 查询学生信息 ===");
        System.out.print("请输入学生学号：");
        String id = scanner.nextLine();
        
        Optional<Student> studentOpt = studentService.getStudentById(id);
        if (studentOpt.isEmpty()) {
            System.out.println("未找到该学生！");
            return;
        }

        Student student = studentOpt.get();
        printStudentDetail(student);
    }

    private void classRanking() {
        System.out.println("\n=== 班级统计排名 ===");
        List<String> classes = studentService.getAllClasses();
        if (classes.isEmpty()) {
            System.out.println("暂无班级数据！");
            return;
        }

        System.out.println("现有班级：" + classes);
        System.out.print("请输入班级名称：");
        String className = scanner.nextLine();

        List<Student> ranking = studentService.getClassRanking(className);
        if (ranking.isEmpty()) {
            System.out.println("该班级暂无学生！");
            return;
        }

        System.out.println("\n班级：" + className + " 平均总分：" + 
                String.format("%.2f", studentService.getClassAverageScore(className)));
        System.out.println("排名\t学号\t姓名\t总分\t平均分\t班级排名");
        System.out.println("-------------------------------------------------------");
        
        for (int i = 0; i < ranking.size(); i++) {
            Student s = ranking.get(i);
            System.out.printf("%d\t%s\t%s\t%.1f\t%.1f\t%d%n",
                    i + 1, s.getId(), s.getName(), s.getTotalScore(), 
                    s.getAverageScore(), i + 1);
        }
    }

    private void gradeRanking() {
        System.out.println("\n=== 年级统计排名 ===");
        List<Integer> grades = studentService.getAllGrades();
        if (grades.isEmpty()) {
            System.out.println("暂无年级数据！");
            return;
        }

        System.out.println("现有年级：" + grades);
        System.out.print("请输入年级：");
        int grade = Integer.parseInt(scanner.nextLine());

        List<Student> ranking = studentService.getGradeRanking(grade);
        if (ranking.isEmpty()) {
            System.out.println("该年级暂无学生！");
            return;
        }

        System.out.println("\n年级：" + grade + " 平均总分：" + 
                String.format("%.2f", studentService.getGradeAverageScore(grade)));
        System.out.println("排名\t学号\t姓名\t班级\t总分\t平均分");
        System.out.println("-------------------------------------------------------");
        
        for (int i = 0; i < ranking.size(); i++) {
            Student s = ranking.get(i);
            System.out.printf("%d\t%s\t%s\t%s\t%.1f\t%.1f%n",
                    i + 1, s.getId(), s.getName(), s.getClassName(),
                    s.getTotalScore(), s.getAverageScore());
        }
    }

    private void listAllStudents() {
        System.out.println("\n=== 所有学生列表 ===");
        List<Student> students = studentService.getAllStudents();
        if (students.isEmpty()) {
            System.out.println("暂无学生数据！");
            return;
        }

        System.out.println("学号\t姓名\t年龄\t班级\t年级");
        System.out.println("----------------------------------------");
        for (Student s : students) {
            System.out.printf("%s\t%s\t%d\t%s\t%d%n",
                    s.getId(), s.getName(), s.getAge(), 
                    s.getClassName(), s.getGrade());
        }
    }

    private void deleteStudent() {
        System.out.println("\n=== 删除学生 ===");
        System.out.print("请输入学生学号：");
        String id = scanner.nextLine();
        
        if (studentService.getStudentById(id).isEmpty()) {
            System.out.println("未找到该学生！");
            return;
        }

        System.out.print("确认删除？(y/n)：");
        String confirm = scanner.nextLine();
        if ("y".equalsIgnoreCase(confirm)) {
            studentService.deleteStudent(id);
            System.out.println("删除成功！");
        } else {
            System.out.println("已取消删除。");
        }
    }

    private void printStudentDetail(Student student) {
        System.out.println("\n==================== 学生详情 ====================");
        System.out.println("学号：" + student.getId());
        System.out.println("姓名：" + student.getName());
        System.out.println("年龄：" + student.getAge());
        System.out.println("性别：" + student.getGender());
        System.out.println("出生日期：" + student.getBirthDate().format(dateFormatter));
        System.out.println("身份证号：" + student.getIdCard());
        System.out.println("户籍所在地：" + student.getHouseholdLocation());
        System.out.println("家庭住址：" + student.getHomeAddress());
        System.out.println("班级：" + student.getClassName());
        System.out.println("年级：" + student.getGrade());
        
        if (!student.getScores().isEmpty()) {
            System.out.println("\n------- 成绩信息 -------");
            for (SubjectScore score : student.getScores()) {
                System.out.println(score.getSubjectName() + "：" + score.getScore());
            }
            System.out.println("------------------------");
            System.out.println("总分：" + student.getTotalScore());
            System.out.println("平均分：" + String.format("%.2f", student.getAverageScore()));
            System.out.println("班级排名：" + studentService.getStudentClassRank(student.getId()));
            System.out.println("年级排名：" + studentService.getStudentGradeRank(student.getId()));
        }
        System.out.println("==================================================");
    }
}
