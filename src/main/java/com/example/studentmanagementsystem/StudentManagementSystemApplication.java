package com.example.studentmanagementsystem;

import com.example.studentmanagementsystem.ui.ConsoleUI;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;

@SpringBootApplication
public class StudentManagementSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(StudentManagementSystemApplication.class, args);
    }

    @Bean
    @Profile("!test")
    public CommandLineRunner runner(ConsoleUI consoleUI) {
        return args -> consoleUI.start();
    }
}
