package com.example.attendance.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.attendance.entity.Course;
import com.example.attendance.entity.Subject;

public interface SubjectRepository extends JpaRepository<Subject, Long> {
    List<Subject> findByIsActiveTrue();

    Optional<Subject> findByCode(String code);

    @Query("SELECT s FROM Subject s WHERE s.isActive = true AND s.course = :course")
    List<Subject> findByCourse(@Param("course") Course course);

    @Query("SELECT s FROM Subject s WHERE s.isActive = true AND s.course = :course AND s.semester = :semester")
    List<Subject> findByCourseAndSemester(@Param("course") Course course, @Param("semester") Integer semester);

    @Query("SELECT s FROM Subject s WHERE s.isActive = true AND s.semester = :semester")
    List<Subject> findBySemester(@Param("semester") Integer semester);

    @Query("SELECT COUNT(s) FROM Subject s WHERE s.isActive = true")
    long countActiveSubjects();
}
