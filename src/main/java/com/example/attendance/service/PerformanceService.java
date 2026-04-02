package com.example.attendance.service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.attendance.entity.*;
import com.example.attendance.exception.ResourceNotFoundException;
import com.example.attendance.repository.*;

@Service
public class PerformanceService {
    private final StudentRepository studentRepository;
    private final SubjectRepository subjectRepository;
    private final GradeRepository gradeRepository;

    public PerformanceService(StudentRepository studentRepository,
            SubjectRepository subjectRepository,
            GradeRepository gradeRepository) {
        this.studentRepository = studentRepository;
        this.subjectRepository = subjectRepository;
        this.gradeRepository = gradeRepository;
    }

    public Student getStudentById(Long studentId) {
        return studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + studentId));
    }

    public Subject getSubjectById(Long subjectId) {
        return subjectRepository.findById(subjectId)
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found with id: " + subjectId));
    }

    // Grade methods
    public List<Grade> listGrades() {
        return gradeRepository.findAll();
    }

    public Grade getGradeById(Long gradeId) {
        return gradeRepository.findById(gradeId)
                .orElseThrow(() -> new ResourceNotFoundException("Grade not found with id: " + gradeId));
    }

    public List<Grade> getGradesByStudent(Long studentId) {
        Student student = getStudentById(studentId);
        return gradeRepository.findByStudent(student);
    }

    public List<Grade> getGradesByStudentAndSemester(Long studentId, Integer semester) {
        Student student = getStudentById(studentId);
        return gradeRepository.findByStudentAndSemester(student, semester);
    }

    public List<Grade> getGradesBySubject(Long subjectId) {
        Subject subject = getSubjectById(subjectId);
        return gradeRepository.findBySubject(subject);
    }

    @Transactional
    public Grade addGrade(Long studentId, Long subjectId, ExamType examType,
            Double marksObtained, Double maxMarks, LocalDate examDate, String remarks) {
        Student student = getStudentById(studentId);
        Subject subject = getSubjectById(subjectId);

        Grade grade = new Grade(student, subject, examType, marksObtained, maxMarks);
        grade.setExamDate(examDate);
        grade.setRemarks(remarks);

        return gradeRepository.save(grade);
    }

    @Transactional
    public Grade updateGrade(Long gradeId, Double marksObtained, Double maxMarks, String remarks) {
        Grade grade = getGradeById(gradeId);
        grade.setMarksObtained(marksObtained);
        grade.setMaxMarks(maxMarks);
        grade.setRemarks(remarks);
        return gradeRepository.save(grade);
    }

    @Transactional
    public void deleteGrade(Long gradeId) {
        gradeRepository.deleteById(gradeId);
    }

    // SGPA Calculation (Semester Grade Point Average)
    public Double calculateSGPA(Long studentId, Integer semester) {
        Student student = getStudentById(studentId);
        Double sgpa = gradeRepository.calculateSGPA(student, semester);
        return sgpa != null ? Math.round(sgpa * 100.0) / 100.0 : 0.0;
    }

    // CGPA Calculation (Cumulative Grade Point Average)
    public Double calculateCGPA(Long studentId) {
        Student student = getStudentById(studentId);
        Double cgpa = gradeRepository.calculateCGPA(student);
        return cgpa != null ? Math.round(cgpa * 100.0) / 100.0 : 0.0;
    }

    // Get SGPA for all semesters
    public Map<Integer, Double> getSGPAHistory(Long studentId) {
        Student student = getStudentById(studentId);
        Map<Integer, Double> sgpaHistory = new HashMap<>();

        for (int sem = 1; sem <= student.getSemester(); sem++) {
            Double sgpa = gradeRepository.calculateSGPA(student, sem);
            if (sgpa != null) {
                sgpaHistory.put(sem, Math.round(sgpa * 100.0) / 100.0);
            }
        }

        return sgpaHistory;
    }

    // Student report card data
    public Map<String, Object> getStudentReportCard(Long studentId, Integer semester) {
        Student student = getStudentById(studentId);
        List<Grade> grades = gradeRepository.findByStudentAndSemester(student, semester);
        Double sgpa = calculateSGPA(studentId, semester);
        Double cgpa = calculateCGPA(studentId);

        Map<String, Object> reportCard = new HashMap<>();
        reportCard.put("student", student);
        reportCard.put("semester", semester);
        reportCard.put("grades", grades);
        reportCard.put("sgpa", sgpa);
        reportCard.put("cgpa", cgpa);

        return reportCard;
    }

    // Performance statistics
    public Map<String, Long> getGradeDistribution(Long subjectId) {
        Subject subject = getSubjectById(subjectId);
        List<Grade> grades = gradeRepository.findBySubject(subject);

        Map<String, Long> distribution = new HashMap<>();
        distribution.put("O", grades.stream().filter(g -> "O".equals(g.getGradeLetter())).count());
        distribution.put("A+", grades.stream().filter(g -> "A+".equals(g.getGradeLetter())).count());
        distribution.put("A", grades.stream().filter(g -> "A".equals(g.getGradeLetter())).count());
        distribution.put("B+", grades.stream().filter(g -> "B+".equals(g.getGradeLetter())).count());
        distribution.put("B", grades.stream().filter(g -> "B".equals(g.getGradeLetter())).count());
        distribution.put("C", grades.stream().filter(g -> "C".equals(g.getGradeLetter())).count());
        distribution.put("P", grades.stream().filter(g -> "P".equals(g.getGradeLetter())).count());
        distribution.put("F", grades.stream().filter(g -> "F".equals(g.getGradeLetter())).count());

        return distribution;
    }
}
