package com.example.attendance.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.attendance.entity.*;
import com.example.attendance.exception.ResourceNotFoundException;
import com.example.attendance.repository.*;

@Service
public class AttendanceService {
    private final StudentRepository studentRepository;
    private final AttendanceRepository attendanceRepository;
    private final CourseRepository courseRepository;
    private final SubjectRepository subjectRepository;

    public AttendanceService(StudentRepository studentRepository,
            AttendanceRepository attendanceRepository,
            CourseRepository courseRepository,
            SubjectRepository subjectRepository) {
        this.studentRepository = studentRepository;
        this.attendanceRepository = attendanceRepository;
        this.courseRepository = courseRepository;
        this.subjectRepository = subjectRepository;
    }

    // Student methods
    public List<Student> listStudents() {
        return studentRepository.findByIsActiveTrue();
    }

    public Student getStudentById(Long studentId) {
        return studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + studentId));
    }

    public List<Student> searchStudents(String search) {
        if (search == null || search.trim().isEmpty()) {
            return listStudents();
        }
        return studentRepository.searchByName(search);
    }

    public List<Student> getStudentsByCourse(Long courseId) {
        Course course = getCourseById(courseId);
        return studentRepository.findByCourse(course);
    }

    public List<Student> getStudentsByCourseAndSemester(Long courseId, Integer semester) {
        Course course = getCourseById(courseId);
        return studentRepository.findByCourseAndSemester(course, semester);
    }

    @Transactional
    public Student addStudent(String rollNumber, String name, String email, String phone, Integer semester,
            Long courseId) {
        Student student = new Student(rollNumber, name, email);
        student.setPhone(phone);
        student.setSemester(semester);
        student.setAdmissionDate(LocalDate.now());

        if (courseId != null) {
            Course course = getCourseById(courseId);
            student.setCourse(course);
        }

        return studentRepository.save(student);
    }

    @Transactional
    public Student updateStudent(Long studentId, String rollNumber, String name, String email, String phone,
            Integer semester, Long courseId) {
        Student student = getStudentById(studentId);
        student.setRollNumber(rollNumber);
        student.setName(name);
        student.setEmail(email);
        student.setPhone(phone);
        student.setSemester(semester);

        if (courseId != null) {
            Course course = getCourseById(courseId);
            student.setCourse(course);
        } else {
            student.setCourse(null);
        }

        return studentRepository.save(student);
    }

    @Transactional
    public void deleteStudent(Long studentId) {
        Student student = getStudentById(studentId);
        student.setActive(false);
        studentRepository.save(student);
    }

    // Course methods
    public List<Course> listCourses() {
        return courseRepository.findByIsActiveTrue();
    }

    public Course getCourseById(Long courseId) {
        return courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + courseId));
    }

    @Transactional
    public Course addCourse(String code, String name, String description, Integer durationYears) {
        Course course = new Course(code, name, description, durationYears);
        return courseRepository.save(course);
    }

    @Transactional
    public Course updateCourse(Long courseId, String code, String name, String description) {
        Course course = getCourseById(courseId);
        course.setCode(code);
        course.setName(name);
        course.setDescription(description);
        return courseRepository.save(course);
    }

    // Subject methods
    public List<Subject> listSubjects() {
        return subjectRepository.findByIsActiveTrue();
    }

    public Subject getSubjectById(Long subjectId) {
        return subjectRepository.findById(subjectId)
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found with id: " + subjectId));
    }

    public List<Subject> getSubjectsByCourse(Long courseId) {
        Course course = getCourseById(courseId);
        return subjectRepository.findByCourse(course);
    }

    public List<Subject> getSubjectsByCourseAndSemester(Long courseId, Integer semester) {
        Course course = getCourseById(courseId);
        return subjectRepository.findByCourseAndSemester(course, semester);
    }

    public List<Subject> getSubjectsBySemester(Integer semester) {
        return subjectRepository.findBySemester(semester);
    }

    @Transactional
    public Subject addSubject(String code, String name, Integer credits, Integer semester, Long courseId) {
        Course course = getCourseById(courseId);
        Subject subject = new Subject(code, name, credits, semester, course);
        return subjectRepository.save(subject);
    }

    @Transactional
    public Subject updateSubject(Long subjectId, String code, String name, Integer credits, Integer semester) {
        Subject subject = getSubjectById(subjectId);
        subject.setCode(code);
        subject.setName(name);
        subject.setCredits(credits);
        subject.setSemester(semester);
        return subjectRepository.save(subject);
    }

    // Attendance methods
    @Transactional
    public Attendance markAttendance(Long studentId, Long subjectId, LocalDate date, AttendanceStatus status) {
        Student student = getStudentById(studentId);
        Subject subject = getSubjectById(subjectId);

        Optional<Attendance> existing = attendanceRepository.findByStudentAndSubjectAndAttendanceDate(student, subject,
                date);

        Attendance attendance;
        if (existing.isPresent()) {
            attendance = existing.get();
            attendance.setStatus(status);
        } else {
            attendance = new Attendance(student, subject, date, status);
        }

        return attendanceRepository.save(attendance);
    }

    @Transactional
    public void markBulkAttendance(Long subjectId, LocalDate date, List<Long> presentStudentIds,
            List<Long> lateStudentIds) {
        Subject subject = getSubjectById(subjectId);
        List<Student> students = studentRepository.findByCourseAndSemester(subject.getCourse(), subject.getSemester());

        for (Student student : students) {
            AttendanceStatus status;
            if (lateStudentIds.contains(student.getId())) {
                status = AttendanceStatus.LATE;
            } else if (presentStudentIds.contains(student.getId())) {
                status = AttendanceStatus.PRESENT;
            } else {
                status = AttendanceStatus.ABSENT;
            }
            markAttendance(student.getId(), subjectId, date, status);
        }
    }

    public List<Attendance> getAttendanceForDate(LocalDate date) {
        return attendanceRepository.findByAttendanceDate(date);
    }

    public List<Attendance> getAttendanceBySubjectAndDate(Long subjectId, LocalDate date) {
        Subject subject = getSubjectById(subjectId);
        return attendanceRepository.findBySubjectAndAttendanceDate(subject, date);
    }

    public List<Attendance> getStudentAttendance(Long studentId) {
        Student student = getStudentById(studentId);
        return attendanceRepository.findByStudentOrderByDateDesc(student);
    }

    public double getAttendancePercentage(Long studentId, Long subjectId) {
        Student student = getStudentById(studentId);
        Subject subject = getSubjectById(subjectId);

        long present = attendanceRepository.countPresentByStudentAndSubject(student, subject);
        long total = attendanceRepository.countTotalByStudentAndSubject(student, subject);

        if (total == 0)
            return 0.0;
        return Math.round((present * 100.0 / total) * 100.0) / 100.0;
    }

    // Dashboard statistics
    public long countPresentToday() {
        return attendanceRepository.countPresentByDate(LocalDate.now());
    }

    public long countLateToday() {
        return attendanceRepository.countLateByDate(LocalDate.now());
    }

    public long countTotalActiveStudents() {
        return studentRepository.countActiveStudents();
    }

    public long countTotalActiveCourses() {
        return courseRepository.countActiveCourses();
    }

    public long countTotalActiveSubjects() {
        return subjectRepository.countActiveSubjects();
    }
}