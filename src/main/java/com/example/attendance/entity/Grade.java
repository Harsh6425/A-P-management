package com.example.attendance.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import java.time.LocalDate;

@Entity
@Table(name = "grades")
public class Grade {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id")
    private Student student;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "subject_id")
    private Subject subject;

    @Enumerated(EnumType.STRING)
    @Column(name = "exam_type", nullable = false)
    private ExamType examType;

    @Min(0)
    @Column(name = "marks_obtained", nullable = false)
    private Double marksObtained;

    @Min(1)
    @Column(name = "max_marks", nullable = false)
    private Double maxMarks = 100.0;

    @Column(name = "grade_letter")
    private String gradeLetter;

    @Column(name = "grade_point")
    private Double gradePoint;

    @Min(1)
    @Max(8)
    @Column(nullable = false)
    private Integer semester;

    @Column(name = "exam_date")
    private LocalDate examDate;

    @Column(length = 500)
    private String remarks;

    public Grade() {
    }

    public Grade(Student student, Subject subject, ExamType examType, Double marksObtained, Double maxMarks) {
        this.student = student;
        this.subject = subject;
        this.examType = examType;
        this.marksObtained = marksObtained;
        this.maxMarks = maxMarks;
        this.semester = student.getSemester();
        calculateGrade();
    }

    /**
     * Calculate grade letter and grade point based on 10-point scale
     * 90-100: O (Outstanding) = 10
     * 80-89: A+ (Excellent) = 9
     * 70-79: A (Very Good) = 8
     * 60-69: B+ (Good) = 7
     * 50-59: B (Above Average) = 6
     * 45-49: C (Average) = 5
     * 40-44: P (Pass) = 4
     * <40: F (Fail) = 0
     */
    public void calculateGrade() {
        if (marksObtained == null || maxMarks == null)
            return;

        double percentage = (marksObtained / maxMarks) * 100;

        if (percentage >= 90) {
            this.gradeLetter = "O";
            this.gradePoint = 10.0;
        } else if (percentage >= 80) {
            this.gradeLetter = "A+";
            this.gradePoint = 9.0;
        } else if (percentage >= 70) {
            this.gradeLetter = "A";
            this.gradePoint = 8.0;
        } else if (percentage >= 60) {
            this.gradeLetter = "B+";
            this.gradePoint = 7.0;
        } else if (percentage >= 50) {
            this.gradeLetter = "B";
            this.gradePoint = 6.0;
        } else if (percentage >= 45) {
            this.gradeLetter = "C";
            this.gradePoint = 5.0;
        } else if (percentage >= 40) {
            this.gradeLetter = "P";
            this.gradePoint = 4.0;
        } else {
            this.gradeLetter = "F";
            this.gradePoint = 0.0;
        }
    }

    public double getPercentage() {
        if (marksObtained == null || maxMarks == null || maxMarks == 0)
            return 0;
        return Math.round((marksObtained / maxMarks) * 100 * 100.0) / 100.0;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
        if (student != null)
            this.semester = student.getSemester();
    }

    public Subject getSubject() {
        return subject;
    }

    public void setSubject(Subject subject) {
        this.subject = subject;
    }

    public ExamType getExamType() {
        return examType;
    }

    public void setExamType(ExamType examType) {
        this.examType = examType;
    }

    public Double getMarksObtained() {
        return marksObtained;
    }

    public void setMarksObtained(Double marksObtained) {
        this.marksObtained = marksObtained;
        calculateGrade();
    }

    public Double getMaxMarks() {
        return maxMarks;
    }

    public void setMaxMarks(Double maxMarks) {
        this.maxMarks = maxMarks;
        calculateGrade();
    }

    public String getGradeLetter() {
        return gradeLetter;
    }

    public void setGradeLetter(String gradeLetter) {
        this.gradeLetter = gradeLetter;
    }

    public Double getGradePoint() {
        return gradePoint;
    }

    public void setGradePoint(Double gradePoint) {
        this.gradePoint = gradePoint;
    }

    public Integer getSemester() {
        return semester;
    }

    public void setSemester(Integer semester) {
        this.semester = semester;
    }

    public LocalDate getExamDate() {
        return examDate;
    }

    public void setExamDate(LocalDate examDate) {
        this.examDate = examDate;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}
