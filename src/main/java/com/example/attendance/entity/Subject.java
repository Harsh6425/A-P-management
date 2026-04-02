package com.example.attendance.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;

@Entity
@Table(name = "subjects")
public class Subject {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Subject code cannot be blank")
    @Column(nullable = false, unique = true)
    private String code;

    @NotBlank(message = "Subject name cannot be blank")
    @Column(nullable = false)
    private String name;

    @Min(1)
    @Max(6)
    @Column(nullable = false)
    private Integer credits = 3;

    @Min(1)
    @Max(8)
    @Column(nullable = false)
    private Integer semester;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    public Subject() {
    }

    public Subject(String code, String name, Integer credits, Integer semester, Course course) {
        this.code = code;
        this.name = name;
        this.credits = credits;
        this.semester = semester;
        this.course = course;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getCredits() {
        return credits;
    }

    public void setCredits(Integer credits) {
        this.credits = credits;
    }

    public Integer getSemester() {
        return semester;
    }

    public void setSemester(Integer semester) {
        this.semester = semester;
    }

    public Course getCourse() {
        return course;
    }

    public void setCourse(Course course) {
        this.course = course;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public String getCourseName() {
        return course != null ? course.getName() : "Unassigned";
    }
}
