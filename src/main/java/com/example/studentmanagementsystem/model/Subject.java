package com.example.studentmanagementsystem.model;

public enum Subject {
    CHINESE("语文"),
    MATH("数学"),
    ENGLISH("英语"),
    PHYSICS("物理"),
    CHEMISTRY("化学"),
    BIOLOGY("生物"),
    HISTORY("历史"),
    GEOGRAPHY("地理"),
    POLITICS("政治");

    private final String displayName;

    Subject(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static Subject fromDisplayName(String displayName) {
        for (Subject subject : values()) {
            if (subject.displayName.equals(displayName)) {
                return subject;
            }
        }
        return null;
    }

    public static void printAllSubjects() {
        System.out.println("可选学科:");
        for (int i = 0; i < values().length; i++) {
            System.out.printf("  %d. %s%n", i + 1, values()[i].getDisplayName());
        }
    }
}
