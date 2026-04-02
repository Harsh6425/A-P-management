package com.example.attendance.controller;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.example.attendance.entity.*;
import com.example.attendance.service.AttendanceService;
import com.example.attendance.service.PerformanceService;

import jakarta.annotation.PostConstruct;

@Controller
public class AttendanceController {

    private final AttendanceService service;
    private final PerformanceService performanceService;

    public AttendanceController(AttendanceService service, PerformanceService performanceService) {
        this.service = service;
        this.performanceService = performanceService;
    }

    @PostConstruct
    public void init() {
        // Initialize default courses if empty
        if (service.listCourses().isEmpty()) {
            service.addCourse("AIDS", "B.Tech AI & Data Science", "Artificial Intelligence and Data Science", 4);
            service.addCourse("CSE", "B.Tech Computer Science", "Computer Science and Engineering", 4);
            service.addCourse("ECE", "B.Tech Electronics", "Electronics and Communication Engineering", 4);
        }

        // Initialize default subjects if empty
        if (service.listSubjects().isEmpty()) {
            List<Course> courses = service.listCourses();
            Course aids = courses.stream().filter(c -> "AIDS".equals(c.getCode())).findFirst().orElse(courses.get(0));

            // Semester 1
            service.addSubject("AIDS101", "Maths 1", 4, 1, aids.getId());
            service.addSubject("AIDS102", "Physics", 4, 1, aids.getId());
            service.addSubject("AIDS103", "EGD", 3, 1, aids.getId());

            // Semester 2
            service.addSubject("AIDS201", "Maths 2", 4, 2, aids.getId());
            service.addSubject("AIDS202", "Chemistry", 4, 2, aids.getId());
            service.addSubject("AIDS203", "EM", 3, 2, aids.getId());

            // Semester 3
            service.addSubject("AIDS301", "DBMS", 4, 3, aids.getId());
            service.addSubject("AIDS302", "Maths 3", 4, 3, aids.getId());
            service.addSubject("AIDS303", "Data Structure", 4, 3, aids.getId());

            // Semester 4
            service.addSubject("AIDS401", "IAI", 4, 4, aids.getId());
            service.addSubject("AIDS402", "DSDCO", 4, 4, aids.getId());
            service.addSubject("AIDS403", "Maths 4", 4, 4, aids.getId());
            service.addSubject("AIDS404", "DAA", 4, 4, aids.getId());

            // Semester 5
            service.addSubject("AIDS501", "Machine Learning", 4, 5, aids.getId());
            service.addSubject("AIDS502", "Computer Networks", 4, 5, aids.getId());
            service.addSubject("AIDS503", "Operating Systems", 4, 5, aids.getId());

            // Semester 6
            service.addSubject("AIDS601", "Deep Learning", 4, 6, aids.getId());
            service.addSubject("AIDS602", "Big Data Analytics", 4, 6, aids.getId());
            service.addSubject("AIDS603", "Software Engineering", 3, 6, aids.getId());

            // Semester 7
            service.addSubject("AIDS701", "Natural Language Processing", 4, 7, aids.getId());
            service.addSubject("AIDS702", "Cloud Computing", 4, 7, aids.getId());
            service.addSubject("AIDS703", "Cyber Security", 3, 7, aids.getId());

            // Semester 8
            service.addSubject("AIDS801", "AI Ethics & Governance", 3, 8, aids.getId());
            service.addSubject("AIDS802", "Project Work", 6, 8, aids.getId());
            service.addSubject("AIDS803", "Data Visualization", 3, 8, aids.getId());
        }

        // Initialize default students if empty
        if (service.listStudents().isEmpty()) {
            List<Course> courses = service.listCourses();
            Course aids = courses.stream().filter(c -> "AIDS".equals(c.getCode())).findFirst().orElse(courses.get(0));

            service.addStudent("AIDS2024001", "Rahul Sharma", "rahul@college.edu", "9876543210", 1, aids.getId());
            service.addStudent("AIDS2024002", "Priya Patel", "priya@college.edu", "9876543211", 1, aids.getId());
            service.addStudent("AIDS2024003", "Amit Kumar", "amit@college.edu", "9876543212", 1, aids.getId());
        }
    }

    @GetMapping({ "/", "/index" })
    public String index(Model model) {
        LocalDate today = LocalDate.now();
        long totalStudents = service.countTotalActiveStudents();
        long totalCourses = service.countTotalActiveCourses();
        long totalSubjects = service.countTotalActiveSubjects();
        long presentToday = service.countPresentToday();
        long absentToday = totalStudents - presentToday;
        long lateToday = service.countLateToday();

        model.addAttribute("totalStudents", totalStudents);
        model.addAttribute("totalCourses", totalCourses);
        model.addAttribute("totalSubjects", totalSubjects);
        model.addAttribute("presentToday", presentToday);
        model.addAttribute("absentToday", absentToday);
        model.addAttribute("lateToday", lateToday);
        model.addAttribute("courses", service.listCourses());
        model.addAttribute("todayRecords", service.getAttendanceForDate(today));

        return "index";
    }

    @GetMapping("/students")
    public String studentsPage(@RequestParam(required = false) String search, Model model) {
        List<Student> students = (search != null && !search.isEmpty())
                ? service.searchStudents(search)
                : service.listStudents();
        model.addAttribute("students", students);
        model.addAttribute("courses", service.listCourses());
        model.addAttribute("search", search);
        return "students";
    }

    @GetMapping("/subjects")
    public String subjectsPage(Model model) {
        model.addAttribute("subjects", service.listSubjects());
        model.addAttribute("courses", service.listCourses());
        return "subjects";
    }

    @GetMapping("/attendance")
    public String attendancePage(
            @RequestParam(value = "date", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(value = "subjectId", required = false) Long subjectId,
            @RequestParam(value = "semester", required = false) Integer semester,
            Model model) {
        LocalDate theDate = (date == null) ? LocalDate.now() : date;
        model.addAttribute("date", theDate);
        model.addAttribute("subjects", service.listSubjects());
        model.addAttribute("courses", service.listCourses());
        model.addAttribute("selectedSemester", semester);

        if (subjectId != null) {
            Subject subject = service.getSubjectById(subjectId);
            List<Student> students = service.getStudentsByCourseAndSemester(subject.getCourse().getId(),
                    subject.getSemester());
            model.addAttribute("selectedSubject", subject);
            model.addAttribute("students", students);
            model.addAttribute("records", service.getAttendanceBySubjectAndDate(subjectId, theDate));
        } else {
            model.addAttribute("students", new ArrayList<>());
            model.addAttribute("records", service.getAttendanceForDate(theDate));
        }

        return "attendance";
    }

    // API to get subjects filtered by semester
    @GetMapping("/api/subjects/by-semester")
    @ResponseBody
    public ResponseEntity<List<Map<String, Object>>> getSubjectsBySemester(@RequestParam Integer semester) {
        List<Subject> subjects = service.getSubjectsBySemester(semester);
        List<Map<String, Object>> result = subjects.stream().map(s -> {
            Map<String, Object> map = new java.util.LinkedHashMap<>();
            map.put("id", s.getId());
            map.put("code", s.getCode());
            map.put("name", s.getName());
            map.put("semester", s.getSemester());
            map.put("credits", s.getCredits());
            return map;
        }).toList();
        return ResponseEntity.ok(result);
    }

    @GetMapping("/performance")
    public String performancePage(@RequestParam(required = false) Long studentId, Model model) {
        model.addAttribute("students", service.listStudents());
        model.addAttribute("subjects", service.listSubjects());

        if (studentId != null) {
            Student student = service.getStudentById(studentId);
            model.addAttribute("selectedStudent", student);
            model.addAttribute("grades", performanceService.getGradesByStudent(studentId));
            model.addAttribute("cgpa", performanceService.calculateCGPA(studentId));
            model.addAttribute("sgpaHistory", performanceService.getSGPAHistory(studentId));
        }

        return "performance";
    }

    // Mark attendance for a single student
    @PostMapping("/api/attendance/mark")
    @ResponseBody
    public ResponseEntity<Attendance> markAttendance(@RequestBody Map<String, Object> payload) {
        Long studentId = Long.valueOf(payload.get("studentId").toString());
        Long subjectId = Long.valueOf(payload.get("subjectId").toString());
        String statusStr = payload.get("status").toString();
        LocalDate date = LocalDate.parse(payload.get("date").toString());

        AttendanceStatus status = AttendanceStatus.valueOf(statusStr);
        Attendance attendance = service.markAttendance(studentId, subjectId, date, status);
        return ResponseEntity.ok(attendance);
    }

    // Bulk mark attendance for a class
    @PostMapping("/api/attendance/bulk")
    @ResponseBody
    public ResponseEntity<String> bulkMarkAttendance(@RequestBody Map<String, Object> payload) {
        Long subjectId = Long.valueOf(payload.get("subjectId").toString());
        LocalDate date = LocalDate.parse(payload.get("date").toString());

        @SuppressWarnings("unchecked")
        List<Long> presentIds = ((List<Number>) payload.get("presentIds")).stream()
                .map(Number::longValue).toList();
        @SuppressWarnings("unchecked")
        List<Long> lateIds = ((List<Number>) payload.get("lateIds")).stream()
                .map(Number::longValue).toList();

        service.markBulkAttendance(subjectId, date, presentIds, lateIds);
        return ResponseEntity.ok("Attendance marked successfully");
    }

    // Student CRUD
    @PostMapping("/students")
    public String addStudent(@RequestParam String rollNumber,
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam(required = false) String phone,
            @RequestParam Integer semester,
            @RequestParam(required = false) Long courseId) {
        if (name != null && !name.trim().isEmpty() && email != null && !email.trim().isEmpty()) {
            try {
                service.addStudent(rollNumber, name, email, phone, semester, courseId);
            } catch (Exception e) {
                System.err.println("Error adding student: " + e.getMessage());
            }
        }
        return "redirect:/students";
    }

    @PostMapping("/students/delete/{id}")
    public String deleteStudent(@PathVariable Long id) {
        service.deleteStudent(id);
        return "redirect:/students";
    }

    @PostMapping("/students/update/{id}")
    public String updateStudent(@PathVariable Long id,
            @RequestParam String rollNumber,
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam(required = false) String phone,
            @RequestParam Integer semester,
            @RequestParam(required = false) Long courseId) {
        service.updateStudent(id, rollNumber, name, email, phone, semester, courseId);
        return "redirect:/students";
    }

    // Subject CRUD
    @PostMapping("/subjects")
    public String addSubject(@RequestParam String code,
            @RequestParam String name,
            @RequestParam Integer credits,
            @RequestParam Integer semester,
            @RequestParam Long courseId) {
        service.addSubject(code, name, credits, semester, courseId);
        return "redirect:/subjects";
    }

    @PostMapping("/subjects/update/{id}")
    public String updateSubject(@PathVariable Long id,
            @RequestParam String code,
            @RequestParam String name,
            @RequestParam Integer credits,
            @RequestParam Integer semester) {
        service.updateSubject(id, code, name, credits, semester);
        return "redirect:/subjects";
    }

    // Course CRUD
    @PostMapping("/courses")
    public String addCourse(@RequestParam String code,
            @RequestParam String name,
            @RequestParam(required = false) String description,
            @RequestParam(defaultValue = "4") Integer durationYears) {
        service.addCourse(code, name, description, durationYears);
        return "redirect:/students";
    }

    // Grade CRUD
    @PostMapping("/grades")
    public String addGrade(@RequestParam Long studentId,
            @RequestParam Long subjectId,
            @RequestParam String examType,
            @RequestParam Double marksObtained,
            @RequestParam Double maxMarks,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate examDate,
            @RequestParam(required = false) String remarks) {
        performanceService.addGrade(studentId, subjectId, ExamType.valueOf(examType),
                marksObtained, maxMarks, examDate, remarks);
        return "redirect:/performance?studentId=" + studentId;
    }

    @PostMapping("/grades/delete/{id}")
    public String deleteGrade(@PathVariable Long id, @RequestParam Long studentId) {
        performanceService.deleteGrade(id);
        return "redirect:/performance?studentId=" + studentId;
    }
}