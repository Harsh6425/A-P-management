package com.example.attendance.entity;

public enum ExamType {
    INTERNAL("Internal Assessment"),
    MIDTERM("Mid-Term Exam"),
    FINAL("Final Exam"),
    PRACTICAL("Practical Exam"),
    ASSIGNMENT("Assignment");

    private final String displayName;

    ExamType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
