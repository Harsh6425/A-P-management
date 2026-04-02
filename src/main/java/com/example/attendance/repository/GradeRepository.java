package com.example.attendance.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.attendance.entity.ExamType;
import com.example.attendance.entity.Grade;
import com.example.attendance.entity.Student;
import com.example.attendance.entity.Subject;

public interface GradeRepository extends JpaRepository<Grade, Long> {

    List<Grade> findByStudent(Student student);

    List<Grade> findBySubject(Subject subject);

    @Query("SELECT g FROM Grade g WHERE g.student = :student AND g.semester = :semester")
    List<Grade> findByStudentAndSemester(@Param("student") Student student, @Param("semester") Integer semester);

    @Query("SELECT g FROM Grade g WHERE g.student = :student AND g.subject = :subject")
    List<Grade> findByStudentAndSubject(@Param("student") Student student, @Param("subject") Subject subject);

    @Query("SELECT g FROM Grade g WHERE g.student = :student AND g.subject = :subject AND g.examType = :examType")
    List<Grade> findByStudentSubjectAndExamType(
            @Param("student") Student student,
            @Param("subject") Subject subject,
            @Param("examType") ExamType examType);

    @Query("SELECT AVG(g.gradePoint) FROM Grade g WHERE g.student = :student AND g.semester = :semester AND g.examType = 'FINAL'")
    Double calculateSGPA(@Param("student") Student student, @Param("semester") Integer semester);

    @Query("SELECT AVG(g.gradePoint) FROM Grade g WHERE g.student = :student AND g.examType = 'FINAL'")
    Double calculateCGPA(@Param("student") Student student);
}
