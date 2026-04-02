package com.example.attendance.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.attendance.entity.Course;
import com.example.attendance.entity.Student;

public interface StudentRepository extends JpaRepository<Student, Long> {
    List<Student> findByIsActiveTrue();

    Optional<Student> findByEmail(String email);

    Optional<Student> findByRollNumber(String rollNumber);

    @Query("SELECT s FROM Student s WHERE s.isActive = true AND s.course = :course")
    List<Student> findByCourse(@Param("course") Course course);

    @Query("SELECT s FROM Student s WHERE s.isActive = true AND s.course = :course AND s.semester = :semester")
    List<Student> findByCourseAndSemester(@Param("course") Course course, @Param("semester") Integer semester);

    @Query("SELECT s FROM Student s WHERE s.isActive = true AND s.semester = :semester")
    List<Student> findBySemester(@Param("semester") Integer semester);

    @Query("SELECT s FROM Student s WHERE s.isActive = true " +
            "AND LOWER(s.name) LIKE LOWER(CONCAT('%', :search, '%'))")
    List<Student> searchByName(@Param("search") String search);

    @Query("SELECT COUNT(s) FROM Student s WHERE s.isActive = true")
    long countActiveStudents();

    @Query("SELECT COUNT(s) FROM Student s WHERE s.isActive = true AND s.course = :course")
    long countByCourse(@Param("course") Course course);
}
