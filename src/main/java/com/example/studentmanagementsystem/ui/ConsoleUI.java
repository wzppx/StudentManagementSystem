package com.example.studentmanagementsystem.ui;

import com.example.studentmanagementsystem.model.Gender;
import com.example.studentmanagementsystem.model.Grade;
import com.example.studentmanagementsystem.model.Student;
import com.example.studentmanagementsystem.service.StatisticsService;
import com.example.studentmanagementsystem.service.StatisticsService.ClassStatistics;
import com.example.studentmanagementsystem.service.StatisticsService.RankingResult;
import com.example.studentmanagementsystem.service.StudentService;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

@Component
public class ConsoleUI {
    private final StudentService studentService;
    private final StatisticsService statisticsService;
    private final Scanner scanner;
    
    public ConsoleUI(StudentService studentService, StatisticsService statisticsService) {
        this.studentService = studentService;
        this.statisticsService = statisticsService;
        this.scanner = new Scanner(System.in);
    }
    
    public void start() {
        System.out.println("\n========================================");
        System.out.println("    欢迎使用学生管理系统");
        System.out.println("========================================");
        
        while (true) {
            showMainMenu();
            int choice = readInt("请选择操作: ");
            
            switch (choice) {
                case 1 -> manageStudents();
                case 2 -> manageGrades();
                case 3 -> showStatistics();
                case 4 -> showAllStudents();
                case 0 -> {
                    System.out.println("感谢使用，再见！");
                    return;
                }
                default -> System.out.println("无效选择，请重新输入！");
            }
        }
    }
    
    private void showMainMenu() {
        System.out.println("\n---------- 主菜单 ----------");
        System.out.println("1. 学生信息管理");
        System.out.println("2. 成绩管理");
        System.out.println("3. 统计与排名");
        System.out.println("4. 查看所有学生");
        System.out.println("0. 退出系统");
        System.out.println("----------------------------");
    }
    
    private void manageStudents() {
        while (true) {
            System.out.println("\n------- 学生信息管理 -------");
            System.out.println("1. 添加学生");
            System.out.println("2. 修改学生信息");
            System.out.println("3. 删除学生");
            System.out.println("4. 查询学生");
            System.out.println("0. 返回上级");
            System.out.println("----------------------------");
            
            int choice = readInt("请选择操作: ");
            
            switch (choice) {
                case 1 -> addStudent();
                case 2 -> updateStudent();
                case 3 -> deleteStudent();
                case 4 -> queryStudent();
                case 0 -> { return; }
                default -> System.out.println("无效选择！");
            }
        }
    }
    
    private void addStudent() {
        System.out.println("\n--- 添加新学生 ---");
        
        String id = readString("请输入学号: ");
        if (studentService.findStudentById(id).isPresent()) {
            System.out.println("学号已存在！");
            return;
        }
        
        String name = readString("请输入姓名: ");
        int age = readInt("请输入年龄: ");
        Gender gender = readGender();
        LocalDate birthDate = readDate("请输入出生日期(yyyy-MM-dd): ");
        String idCard = readString("请输入身份证号: ");
        String household = readString("请输入户籍所在地: ");
        String address = readString("请输入家庭住址: ");
        String className = readString("请输入班级: ");
        
        Student student = new Student(id, name, age, gender, birthDate, idCard, household, address, className);
        
        try {
            studentService.addStudent(student);
            System.out.println("学生添加成功！");
        } catch (Exception e) {
            System.out.println("添加失败: " + e.getMessage());
        }
    }
    
    private void updateStudent() {
        System.out.println("\n--- 修改学生信息 ---");
        String id = readString("请输入要修改的学生学号: ");
        
        var studentOpt = studentService.findStudentById(id);
        if (studentOpt.isEmpty()) {
            System.out.println("未找到该学生！");
            return;
        }
        
        Student student = studentOpt.get();
        System.out.println("当前学生信息: " + student);
        System.out.println("(直接回车保持原值不变)");
        
        String name = readStringOptional("姓名 [" + student.getName() + "]: ");
        if (!name.isEmpty()) student.setName(name);
        
        String ageStr = readStringOptional("年龄 [" + student.getAge() + "]: ");
        if (!ageStr.isEmpty()) student.setAge(Integer.parseInt(ageStr));
        
        System.out.print("性别 [" + student.getGender().getDescription() + "]: ");
        String genderStr = scanner.nextLine().trim();
        if (!genderStr.isEmpty()) {
            try {
                student.setGender(Gender.fromString(genderStr));
            } catch (Exception e) {
                System.out.println("性别格式错误，保持原值");
            }
        }
        
        String dateStr = readStringOptional("出生日期 [" + student.getBirthDateFormatted() + "]: ");
        if (!dateStr.isEmpty()) {
            try {
                student.setBirthDate(LocalDate.parse(dateStr, DateTimeFormatter.ofPattern("yyyy-MM-dd")));
            } catch (Exception e) {
                System.out.println("日期格式错误，保持原值");
            }
        }
        
        String idCard = readStringOptional("身份证号 [" + student.getIdCard() + "]: ");
        if (!idCard.isEmpty()) student.setIdCard(idCard);
        
        String household = readStringOptional("户籍所在地 [" + student.getHouseholdRegistration() + "]: ");
        if (!household.isEmpty()) student.setHouseholdRegistration(household);
        
        String address = readStringOptional("家庭住址 [" + student.getHomeAddress() + "]: ");
        if (!address.isEmpty()) student.setHomeAddress(address);
        
        String className = readStringOptional("班级 [" + student.getClassName() + "]: ");
        if (!className.isEmpty()) student.setClassName(className);
        
        studentService.updateStudent(student);
        System.out.println("学生信息更新成功！");
    }
    
    private void deleteStudent() {
        System.out.println("\n--- 删除学生 ---");
        String id = readString("请输入要删除的学生学号: ");
        
        var studentOpt = studentService.findStudentById(id);
        if (studentOpt.isEmpty()) {
            System.out.println("未找到该学生！");
            return;
        }
        
        System.out.println("找到学生: " + studentOpt.get());
        String confirm = readString("确认删除？(y/n): ");
        
        if (confirm.equalsIgnoreCase("y")) {
            studentService.deleteStudent(id);
            System.out.println("删除成功！");
        } else {
            System.out.println("已取消删除");
        }
    }
    
    private void queryStudent() {
        System.out.println("\n--- 查询学生 ---");
        String id = readString("请输入学号: ");
        
        var studentOpt = studentService.findStudentById(id);
        if (studentOpt.isEmpty()) {
            System.out.println("未找到该学生！");
            return;
        }
        
        Student student = studentOpt.get();
        System.out.println("\n========== 学生详情 ==========");
        System.out.println("学号: " + student.getId());
        System.out.println("姓名: " + student.getName());
        System.out.println("年龄: " + student.getAge());
        System.out.println("性别: " + student.getGender().getDescription());
        System.out.println("出生日期: " + student.getBirthDateFormatted());
        System.out.println("身份证号: " + student.getIdCard());
        System.out.println("户籍所在地: " + student.getHouseholdRegistration());
        System.out.println("家庭住址: " + student.getHomeAddress());
        System.out.println("班级: " + student.getClassName());
        
        List<Grade> grades = studentService.getGradesByStudentId(id);
        if (!grades.isEmpty()) {
            System.out.println("\n---------- 成绩记录 ----------");
            for (Grade grade : grades) {
                System.out.println("学期: " + grade.getSemester());
                grade.getSubjects().forEach((subject, score) -> 
                    System.out.println("  " + subject + ": " + score));
                System.out.printf("  总分: %.1f | 平均分: %.2f\n", grade.getTotalScore(), grade.getAverageScore());
            }
        }
        System.out.println("==============================");
    }
    
    private void manageGrades() {
        while (true) {
            System.out.println("\n--------- 成绩管理 ---------");
            System.out.println("1. 录入成绩");
            System.out.println("2. 查看学生成绩");
            System.out.println("3. 查看班级成绩");
            System.out.println("0. 返回上级");
            System.out.println("----------------------------");
            
            int choice = readInt("请选择操作: ");
            
            switch (choice) {
                case 1 -> addGrade();
                case 2 -> viewStudentGrades();
                case 3 -> viewClassGrades();
                case 0 -> { return; }
                default -> System.out.println("无效选择！");
            }
        }
    }
    
    private void addGrade() {
        System.out.println("\n--- 录入成绩 ---");
        String studentId = readString("请输入学号: ");
        
        var studentOpt = studentService.findStudentById(studentId);
        if (studentOpt.isEmpty()) {
            System.out.println("未找到该学生！");
            return;
        }
        
        Student student = studentOpt.get();
        String semester = readString("请输入学期(如: 2024-2025-1): ");
        
        Grade grade = new Grade(studentId, student.getClassName(), semester);
        
        System.out.println("请输入各科成绩(输入空行结束):");
        while (true) {
            String subject = readString("科目名称: ");
            if (subject.isEmpty()) break;
            
            double score = readDouble("成绩: ");
            grade.addSubjectScore(subject, score);
        }
        
        studentService.addOrUpdateGrade(grade);
        System.out.println("成绩录入成功！");
        System.out.printf("总分: %.1f | 平均分: %.2f\n", grade.getTotalScore(), grade.getAverageScore());
    }
    
    private void viewStudentGrades() {
        String studentId = readString("请输入学号: ");
        List<Grade> grades = studentService.getGradesByStudentId(studentId);
        
        if (grades.isEmpty()) {
            System.out.println("该学生暂无成绩记录！");
            return;
        }
        
        System.out.println("\n---------- 成绩列表 ----------");
        for (Grade grade : grades) {
            System.out.println("\n学期: " + grade.getSemester() + " | 班级: " + grade.getClassName());
            System.out.println("--------------------------------");
            grade.getSubjects().forEach((subject, score) -> 
                System.out.printf("%-15s: %.1f\n", subject, score));
            System.out.printf("%-15s: %.1f\n", "总分", grade.getTotalScore());
            System.out.printf("%-15s: %.2f\n", "平均分", grade.getAverageScore());
        }
    }
    
    private void viewClassGrades() {
        String className = readString("请输入班级: ");
        String semester = readString("请输入学期: ");
        
        List<Grade> grades = studentService.getGradesByClassNameAndSemester(className, semester);
        
        if (grades.isEmpty()) {
            System.out.println("该班级该学期暂无成绩记录！");
            return;
        }
        
        System.out.println("\n======== " + className + " " + semester + " 成绩表 ========");
        System.out.printf("%-10s %-10s", "学号", "姓名");
        grades.get(0).getSubjects().keySet().forEach(subject -> 
            System.out.printf("%-10s", subject));
        System.out.printf("%-10s%-10s\n", "总分", "平均分");
        System.out.println("-".repeat(80));
        
        for (Grade grade : grades) {
            Student student = studentService.findStudentById(grade.getStudentId()).orElse(null);
            System.out.printf("%-10s %-10s", grade.getStudentId(), 
                student != null ? student.getName() : "未知");
            for (String subject : grades.get(0).getSubjects().keySet()) {
                Double score = grade.getSubjectScore(subject);
                System.out.printf("%-10s", score != null ? String.format("%.1f", score) : "-");
            }
            System.out.printf("%-10.1f%-10.2f\n", grade.getTotalScore(), grade.getAverageScore());
        }
    }
    
    private void showStatistics() {
        while (true) {
            System.out.println("\n------- 统计与排名 -------");
            System.out.println("1. 班级排名");
            System.out.println("2. 年级排名");
            System.out.println("3. 班级统计");
            System.out.println("4. 各科平均分");
            System.out.println("0. 返回上级");
            System.out.println("----------------------------");
            
            int choice = readInt("请选择操作: ");
            
            switch (choice) {
                case 1 -> showClassRanking();
                case 2 -> showGradeRanking();
                case 3 -> showClassStatistics();
                case 4 -> showSubjectAverages();
                case 0 -> { return; }
                default -> System.out.println("无效选择！");
            }
        }
    }
    
    private void showClassRanking() {
        String className = readString("请输入班级: ");
        String semester = readString("请输入学期: ");
        
        List<RankingResult> rankings = statisticsService.getClassRanking(className, semester);
        
        if (rankings.isEmpty()) {
            System.out.println("暂无排名数据！");
            return;
        }
        
        System.out.println("\n======== " + className + " " + semester + " 排名 ========");
        System.out.printf("%-6s%-10s%-10s%-10s%-10s\n", "排名", "学号", "姓名", "总分", "平均分");
        System.out.println("-".repeat(50));
        
        for (int i = 0; i < rankings.size(); i++) {
            RankingResult r = rankings.get(i);
            System.out.printf("%-6d%-10s%-10s%-10.1f%-10.2f\n", 
                i + 1, r.getStudentId(), r.getStudentName(), r.getTotalScore(), r.getAverageScore());
        }
    }
    
    private void showGradeRanking() {
        String semester = readString("请输入学期: ");
        
        List<RankingResult> rankings = statisticsService.getGradeRanking(semester);
        
        if (rankings.isEmpty()) {
            System.out.println("暂无排名数据！");
            return;
        }
        
        System.out.println("\n======== 年级 " + semester + " 排名 ========");
        System.out.printf("%-6s%-10s%-10s%-12s%-10s%-10s\n", "排名", "学号", "姓名", "班级", "总分", "平均分");
        System.out.println("-".repeat(60));
        
        for (int i = 0; i < rankings.size(); i++) {
            RankingResult r = rankings.get(i);
            System.out.printf("%-6d%-10s%-10s%-12s%-10.1f%-10.2f\n", 
                i + 1, r.getStudentId(), r.getStudentName(), r.getClassName(), 
                r.getTotalScore(), r.getAverageScore());
        }
    }
    
    private void showClassStatistics() {
        String className = readString("请输入班级: ");
        String semester = readString("请输入学期: ");
        
        ClassStatistics stats = statisticsService.getClassStatistics(className, semester);
        
        if (stats == null) {
            System.out.println("暂无统计数据！");
            return;
        }
        
        System.out.println("\n======== " + className + " " + semester + " 统计 ========");
        System.out.println("学生人数: " + stats.getStudentCount());
        System.out.printf("班级平均分: %.2f\n", stats.getClassAverage());
        System.out.printf("科目平均分: %.2f\n", stats.getSubjectAverage());
        System.out.printf("最高分: %.1f\n", stats.getMaxScore());
        System.out.printf("最低分: %.1f\n", stats.getMinScore());
    }
    
    private void showSubjectAverages() {
        String className = readString("请输入班级: ");
        String semester = readString("请输入学期: ");
        
        Map<String, Double> averages = statisticsService.getSubjectAverages(className, semester);
        
        if (averages.isEmpty()) {
            System.out.println("暂无数据！");
            return;
        }
        
        System.out.println("\n======== " + className + " " + semester + " 各科平均分 ========");
        averages.forEach((subject, avg) -> 
            System.out.printf("%-15s: %.2f\n", subject, avg));
    }
    
    private void showAllStudents() {
        List<Student> students = studentService.getAllStudents();
        
        if (students.isEmpty()) {
            System.out.println("\n暂无学生数据！");
            return;
        }
        
        System.out.println("\n========== 所有学生 ==========");
        System.out.printf("%-10s%-10s%-6s%-6s%-15s%-15s\n", 
            "学号", "姓名", "年龄", "性别", "班级", "户籍");
        System.out.println("-".repeat(70));
        
        for (Student s : students) {
            System.out.printf("%-10s%-10s%-6d%-6s%-15s%-15s\n",
                s.getId(), s.getName(), s.getAge(), 
                s.getGender().getDescription(), s.getClassName(), 
                s.getHouseholdRegistration());
        }
        System.out.println("共 " + students.size() + " 名学生");
    }
    
    private String readString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }
    
    private String readStringOptional(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }
    
    private int readInt(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("请输入有效数字！");
            }
        }
    }
    
    private double readDouble(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Double.parseDouble(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("请输入有效数字！");
            }
        }
    }
    
    private Gender readGender() {
        while (true) {
            System.out.print("请输入性别(男/女): ");
            try {
                return Gender.fromString(scanner.nextLine().trim());
            } catch (IllegalArgumentException e) {
                System.out.println("请输入 '男' 或 '女'！");
            }
        }
    }
    
    private LocalDate readDate(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return LocalDate.parse(scanner.nextLine().trim(), DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            } catch (DateTimeParseException e) {
                System.out.println("日期格式错误，请使用 yyyy-MM-dd 格式！");
            }
        }
    }
}
