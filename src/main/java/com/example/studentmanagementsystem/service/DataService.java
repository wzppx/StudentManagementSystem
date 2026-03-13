package com.example.studentmanagementsystem.service;

import com.example.studentmanagementsystem.model.Grade;
import com.example.studentmanagementsystem.model.Student;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import org.springframework.stereotype.Service;

import java.io.*;
import java.lang.reflect.Type;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class DataService {
    private static final String DATA_DIR = "data/";
    private static final String STUDENTS_FILE = DATA_DIR + "students.json";
    private static final String GRADES_FILE = DATA_DIR + "grades.json";
    
    private final Gson gson;
    
    public DataService() {
        this.gson = new GsonBuilder()
                .setPrettyPrinting()
                .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                .create();
        ensureDataDirectoryExists();
    }
    
    private void ensureDataDirectoryExists() {
        File dataDir = new File(DATA_DIR);
        if (!dataDir.exists()) {
            dataDir.mkdirs();
        }
    }
    
    public List<Student> loadStudents() {
        try {
            File file = new File(STUDENTS_FILE);
            if (!file.exists()) {
                return new ArrayList<>();
            }
            Reader reader = new FileReader(file);
            Type listType = new TypeToken<ArrayList<Student>>(){}.getType();
            List<Student> students = gson.fromJson(reader, listType);
            reader.close();
            return students != null ? students : new ArrayList<>();
        } catch (IOException e) {
            System.err.println("加载学生数据失败: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    
    public void saveStudents(List<Student> students) {
        try {
            ensureDataDirectoryExists();
            Writer writer = new FileWriter(STUDENTS_FILE);
            gson.toJson(students, writer);
            writer.close();
            System.out.println("学生数据已保存到 " + STUDENTS_FILE);
        } catch (IOException e) {
            System.err.println("保存学生数据失败: " + e.getMessage());
        }
    }
    
    public List<Grade> loadGrades() {
        try {
            File file = new File(GRADES_FILE);
            if (!file.exists()) {
                return new ArrayList<>();
            }
            Reader reader = new FileReader(file);
            Type listType = new TypeToken<ArrayList<Grade>>(){}.getType();
            List<Grade> grades = gson.fromJson(reader, listType);
            reader.close();
            return grades != null ? grades : new ArrayList<>();
        } catch (IOException e) {
            System.err.println("加载成绩数据失败: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    
    public void saveGrades(List<Grade> grades) {
        try {
            ensureDataDirectoryExists();
            Writer writer = new FileWriter(GRADES_FILE);
            gson.toJson(grades, writer);
            writer.close();
            System.out.println("成绩数据已保存到 " + GRADES_FILE);
        } catch (IOException e) {
            System.err.println("保存成绩数据失败: " + e.getMessage());
        }
    }
    
    private static class LocalDateAdapter implements com.google.gson.JsonSerializer<LocalDate>, 
            com.google.gson.JsonDeserializer<LocalDate> {
        private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        
        @Override
        public com.google.gson.JsonElement serialize(LocalDate date, Type type, 
                com.google.gson.JsonSerializationContext context) {
            return date == null ? null : new com.google.gson.JsonPrimitive(date.format(formatter));
        }
        
        @Override
        public LocalDate deserialize(com.google.gson.JsonElement json, Type type, 
                com.google.gson.JsonDeserializationContext context) throws com.google.gson.JsonParseException {
            return json == null ? null : LocalDate.parse(json.getAsString(), formatter);
        }
    }
}
