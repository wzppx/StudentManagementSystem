package com.example.studentmanagementsystem.ui;

import com.example.studentmanagementsystem.model.Student;
import com.example.studentmanagementsystem.model.Subject;
import com.example.studentmanagementsystem.service.StudentService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

@Component
public class ConsoleUI implements CommandLineRunner {

    private final StudentService studentService;
    private final Scanner scanner;
    private final DateTimeFormatter dateFormatter;

    public ConsoleUI(StudentService studentService) {
        this.studentService = studentService;
        this.scanner = new Scanner(System.in);
        this.dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    }

    @Override
    public void run(String... args) {
        System.out.println("========================================");
        System.out.println("    欢迎使用学生管理系统");
        System.out.println("========================================");

        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = getIntInput("请选择操作: ");

            switch (choice) {
                case 1 -> addStudent();
                case 2 -> viewAllStudents();
                case 3 -> searchStudent();
                case 4 -> updateStudent();
                case 5 -> deleteStudent();
                case 6 -> addScore();
                case 7 -> viewScores();
                case 8 -> classRanking();
                case 9 -> gradeRanking();
                case 10 -> classStatistics();
                case 11 -> gradeStatistics();
                case 0 -> {
                    running = false;
                    System.out.println("感谢使用，再见！");
                }
                default -> System.out.println("无效选择，请重试");
            }
        }
    }

    private void printMainMenu() {
        System.out.println("\n---------- 主菜单 ----------");
        System.out.println("1. 录入学生信息");
        System.out.println("2. 查看所有学生");
        System.out.println("3. 查询学生");
        System.out.println("4. 修改学生信息");
        System.out.println("5. 删除学生");
        System.out.println("6. 录入成绩");
        System.out.println("7. 查看成绩");
        System.out.println("8. 班级排名");
        System.out.println("9. 年级排名");
        System.out.println("10. 班级统计");
        System.out.println("11. 年级统计");
        System.out.println("0. 退出系统");
        System.out.println("----------------------------");
    }

    private void addStudent() {
        System.out.println("\n----- 录入学生信息 -----");

        String name = getStringInput("姓名: ");
        int age = getIntInput("年龄: ");
        String gender = getStringInput("性别: ");
        LocalDate birthDate = getDateInput("出生日期 (yyyy-MM-dd): ");
        String idCard = getStringInput("身份证号: ");
        String householdRegistration = getStringInput("户籍所在地: ");
        String homeAddress = getStringInput("家庭住址: ");
        String className = getStringInput("班级: ");
        String grade = getStringInput("年级: ");

        try {
            Student student = studentService.addStudent(name, age, gender, birthDate, idCard,
                    householdRegistration, homeAddress, className, grade);
            System.out.println("学生添加成功！");
            System.out.println(student);
        } catch (IllegalArgumentException e) {
            System.out.println("添加失败: " + e.getMessage());
        }
    }

    private void viewAllStudents() {
        System.out.println("\n----- 所有学生 -----");
        List<Student> students = studentService.getAllStudents();
        if (students.isEmpty()) {
            System.out.println("暂无学生记录");
        } else {
            for (Student student : students) {
                System.out.println("\n" + student);
                System.out.println("-------------------");
            }
        }
    }

    private void searchStudent() {
        System.out.println("\n----- 查询学生 -----");
        System.out.println("1. 按ID查询");
        System.out.println("2. 按姓名查询");
        int choice = getIntInput("请选择: ");

        switch (choice) {
            case 1 -> {
                String id = getStringInput("请输入学生ID: ");
                Optional<Student> student = studentService.getStudentById(id);
                student.ifPresentOrElse(
                        s -> System.out.println("\n" + s),
                        () -> System.out.println("未找到该学生")
                );
            }
            case 2 -> {
                String name = getStringInput("请输入学生姓名: ");
                List<Student> students = studentService.searchStudentsByName(name);
                if (students.isEmpty()) {
                    System.out.println("未找到匹配的学生");
                } else {
                    for (Student s : students) {
                        System.out.println("\n" + s);
                        System.out.println("-------------------");
                    }
                }
            }
            default -> System.out.println("无效选择");
        }
    }

    private void updateStudent() {
        System.out.println("\n----- 修改学生信息 -----");
        String id = getStringInput("请输入学生ID: ");

        Optional<Student> existing = studentService.getStudentById(id);
        if (existing.isEmpty()) {
            System.out.println("学生不存在");
            return;
        }

        Student student = existing.get();
        System.out.println("当前信息:\n" + student);
        System.out.println("\n请输入新信息（直接回车保持不变）:");

        String name = getStringInputWithDefault("姓名", student.getName());
        int age = getIntInputWithDefault("年龄", student.getAge());
        String gender = getStringInputWithDefault("性别", student.getGender());
        LocalDate birthDate = getDateInputWithDefault("出生日期 (yyyy-MM-dd)", student.getBirthDate());
        String idCard = getStringInputWithDefault("身份证号", student.getIdCard());
        String householdRegistration = getStringInputWithDefault("户籍所在地", student.getHouseholdRegistration());
        String homeAddress = getStringInputWithDefault("家庭住址", student.getHomeAddress());
        String className = getStringInputWithDefault("班级", student.getClassName());
        String grade = getStringInputWithDefault("年级", student.getGrade());

        try {
            Student updated = studentService.updateStudent(id, name, age, gender, birthDate, idCard,
                    householdRegistration, homeAddress, className, grade);
            System.out.println("更新成功！");
            System.out.println(updated);
        } catch (IllegalArgumentException e) {
            System.out.println("更新失败: " + e.getMessage());
        }
    }

    private void deleteStudent() {
        System.out.println("\n----- 删除学生 -----");
        String id = getStringInput("请输入学生ID: ");

        Optional<Student> existing = studentService.getStudentById(id);
        if (existing.isEmpty()) {
            System.out.println("学生不存在");
            return;
        }

        System.out.println("将要删除以下学生:");
        System.out.println(existing.get());
        String confirm = getStringInput("确认删除? (y/n): ");

        if (confirm.equalsIgnoreCase("y")) {
            studentService.deleteStudent(id);
            System.out.println("删除成功");
        } else {
            System.out.println("已取消删除");
        }
    }

    private void addScore() {
        System.out.println("\n----- 录入成绩 -----");
        String id = getStringInput("请输入学生ID: ");

        Optional<Student> existing = studentService.getStudentById(id);
        if (existing.isEmpty()) {
            System.out.println("学生不存在");
            return;
        }

        Student student = existing.get();
        System.out.println("学生: " + student.getName() + " (" + student.getClassName() + ")");

        Subject.printAllSubjects();
        String subjectName = getStringInput("请选择学科名称: ");
        double score = getDoubleInput("请输入成绩 (0-100): ");

        try {
            studentService.addScore(id, subjectName, score);
            System.out.println("成绩录入成功！");
        } catch (IllegalArgumentException e) {
            System.out.println("录入失败: " + e.getMessage());
        }
    }

    private void viewScores() {
        System.out.println("\n----- 查看成绩 -----");
        String id = getStringInput("请输入学生ID: ");

        Optional<Student> existing = studentService.getStudentById(id);
        if (existing.isEmpty()) {
            System.out.println("学生不存在");
            return;
        }

        Student student = existing.get();
        System.out.println("\n学生: " + student.getName());
        System.out.println("班级: " + student.getClassName());
        System.out.println("\n成绩列表:");

        Map<String, Double> scores = student.getScores();
        if (scores.isEmpty()) {
            System.out.println("暂无成绩记录");
        } else {
            scores.forEach((subject, score) ->
                System.out.printf("  %s: %.2f%n", subject, score));
            System.out.printf("\n总分: %.2f%n", student.getTotalScore());
            System.out.printf("平均分: %.2f%n", student.getAverageScore());
        }
    }

    private void classRanking() {
        System.out.println("\n----- 班级排名 -----");
        List<String> classes = studentService.getAllClassNames();
        if (classes.isEmpty()) {
            System.out.println("暂无班级数据");
            return;
        }

        System.out.println("可用班级: " + String.join(", ", classes));
        String className = getStringInput("请输入班级名称: ");

        List<Student> ranking = studentService.getClassRanking(className);
        printRanking(ranking, "班级: " + className);
    }

    private void gradeRanking() {
        System.out.println("\n----- 年级排名 -----");
        List<String> grades = studentService.getAllGrades();
        if (grades.isEmpty()) {
            System.out.println("暂无年级数据");
            return;
        }

        System.out.println("可用年级: " + String.join(", ", grades));
        String grade = getStringInput("请输入年级: ");

        List<Student> ranking = studentService.getGradeRanking(grade);
        printRanking(ranking, "年级: " + grade);
    }

    private void printRanking(List<Student> ranking, String scope) {
        System.out.println("\n===== " + scope + " 排名 =====");

        List<Student> withScores = ranking.stream()
                .filter(s -> !s.getScores().isEmpty())
                .toList();

        if (withScores.isEmpty()) {
            System.out.println("该" + scope + "暂无成绩数据");
            return;
        }

        System.out.printf("%-4s %-10s %-10s %-8s %-10s %-10s%n",
                "排名", "姓名", "班级", "总分", "平均分", "学科数");
        System.out.println("-".repeat(60));

        int rank = 1;
        for (Student student : withScores) {
            System.out.printf("%-4d %-10s %-10s %-8.2f %-10.2f %-10d%n",
                    rank++,
                    student.getName(),
                    student.getClassName(),
                    student.getTotalScore(),
                    student.getAverageScore(),
                    student.getScores().size());
        }
    }

    private void classStatistics() {
        System.out.println("\n----- 班级统计 -----");
        List<String> classes = studentService.getAllClassNames();
        if (classes.isEmpty()) {
            System.out.println("暂无班级数据");
            return;
        }

        System.out.println("可用班级: " + String.join(", ", classes));
        String className = getStringInput("请输入班级名称: ");

        Map<String, Object> stats = studentService.getClassStatistics(className);
        printStatistics(stats);
    }

    private void gradeStatistics() {
        System.out.println("\n----- 年级统计 -----");
        List<String> grades = studentService.getAllGrades();
        if (grades.isEmpty()) {
            System.out.println("暂无年级数据");
            return;
        }

        System.out.println("可用年级: " + String.join(", ", grades));
        String grade = getStringInput("请输入年级: ");

        Map<String, Object> stats = studentService.getGradeStatistics(grade);
        printStatistics(stats);
    }

    @SuppressWarnings("unchecked")
    private void printStatistics(Map<String, Object> stats) {
        System.out.println("\n===== " + stats.get("scope") + " 统计 =====");
        System.out.println("学生总数: " + stats.get("totalStudents"));
        System.out.println("有成绩学生数: " + stats.get("studentsWithScores"));
        System.out.println("平均总分: " + String.format("%.2f", stats.get("averageTotalScore")));

        Map<String, Double> subjectAverages = (Map<String, Double>) stats.get("subjectAverages");
        if (subjectAverages != null && !subjectAverages.isEmpty()) {
            System.out.println("\n各学科平均分:");
            subjectAverages.forEach((subject, avg) ->
                System.out.printf("  %s: %.2f%n", subject, avg));
        }

        Student topStudent = (Student) stats.get("topStudent");
        if (topStudent != null) {
            System.out.println("\n最高分学生: " + topStudent.getName() +
                    " (总分: " + String.format("%.2f", topStudent.getTotalScore()) + ")");
        }
    }

    private String getStringInput(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private int getIntInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("请输入有效的数字");
            }
        }
    }

    private int getIntInputWithDefault(String prompt, int defaultValue) {
        System.out.print(prompt + " [" + defaultValue + "]: ");
        String input = scanner.nextLine().trim();
        if (input.isEmpty()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    private double getDoubleInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Double.parseDouble(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("请输入有效的数字");
            }
        }
    }

    private LocalDate getDateInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                String input = scanner.nextLine().trim();
                return LocalDate.parse(input, dateFormatter);
            } catch (DateTimeParseException e) {
                System.out.println("请输入有效的日期格式 (yyyy-MM-dd)");
            }
        }
    }

    private LocalDate getDateInputWithDefault(String prompt, LocalDate defaultValue) {
        System.out.print(prompt + " [" + defaultValue + "]: ");
        String input = scanner.nextLine().trim();
        if (input.isEmpty()) {
            return defaultValue;
        }
        try {
            return LocalDate.parse(input, dateFormatter);
        } catch (DateTimeParseException e) {
            return defaultValue;
        }
    }

    private String getStringInputWithDefault(String prompt, String defaultValue) {
        System.out.print(prompt + " [" + defaultValue + "]: ");
        String input = scanner.nextLine().trim();
        return input.isEmpty() ? defaultValue : input;
    }
}
