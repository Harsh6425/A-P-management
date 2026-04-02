package com.example.attendance.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.attendance.entity.Attendance;
import com.example.attendance.entity.AttendanceStatus;
import com.example.attendance.entity.Student;
import com.example.attendance.entity.Subject;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

        Optional<Attendance> findByStudentAndSubjectAndAttendanceDate(Student student, Subject subject, LocalDate date);

        List<Attendance> findByAttendanceDate(LocalDate date);

        List<Attendance> findBySubjectAndAttendanceDate(Subject subject, LocalDate date);

        @Query("SELECT a FROM Attendance a WHERE a.student = :student " +
                        "AND a.attendanceDate BETWEEN :startDate AND :endDate " +
                        "ORDER BY a.attendanceDate")
        List<Attendance> findByStudentAndDateRange(
                        @Param("student") Student student,
                        @Param("startDate") LocalDate startDate,
                        @Param("endDate") LocalDate endDate);

        @Query("SELECT a FROM Attendance a WHERE a.subject = :subject " +
                        "AND a.attendanceDate BETWEEN :startDate AND :endDate " +
                        "ORDER BY a.attendanceDate")
        List<Attendance> findBySubjectAndDateRange(
                        @Param("subject") Subject subject,
                        @Param("startDate") LocalDate startDate,
                        @Param("endDate") LocalDate endDate);

        @Query("SELECT COUNT(a) FROM Attendance a WHERE a.attendanceDate = :date AND a.status IN ('PRESENT', 'LATE')")
        long countPresentByDate(@Param("date") LocalDate date);

        @Query("SELECT COUNT(a) FROM Attendance a WHERE a.attendanceDate = :date AND a.status = 'LATE'")
        long countLateByDate(@Param("date") LocalDate date);

        @Query("SELECT COUNT(a) FROM Attendance a WHERE a.student = :student AND a.subject = :subject AND a.status IN ('PRESENT', 'LATE')")
        long countPresentByStudentAndSubject(@Param("student") Student student, @Param("subject") Subject subject);

        @Query("SELECT COUNT(a) FROM Attendance a WHERE a.student = :student AND a.subject = :subject")
        long countTotalByStudentAndSubject(@Param("student") Student student, @Param("subject") Subject subject);

        @Query("SELECT a FROM Attendance a WHERE a.student = :student ORDER BY a.attendanceDate DESC")
        List<Attendance> findByStudentOrderByDateDesc(@Param("student") Student student);
}