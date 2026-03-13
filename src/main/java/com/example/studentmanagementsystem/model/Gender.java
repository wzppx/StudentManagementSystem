package com.example.studentmanagementsystem.model;

public enum Gender {
    MALE("男"),
    FEMALE("女");
    
    private final String description;
    
    Gender(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
    
    public static Gender fromString(String text) {
        for (Gender gender : Gender.values()) {
            if (gender.description.equals(text) || gender.name().equalsIgnoreCase(text)) {
                return gender;
            }
        }
        throw new IllegalArgumentException("无效的性别: " + text);
    }
}
