package com.example.attendance.service;

import com.example.attendance.dto.AttendanceDto;
import com.example.attendance.entity.*;
import com.example.attendance.repository.*;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class ReportService {
    private final AttendanceRepository attendanceRepository;
    private final StudentRepository studentRepository;
    private final SubjectRepository subjectRepository;

    public ReportService(AttendanceRepository attendanceRepository,
            StudentRepository studentRepository,
            SubjectRepository subjectRepository) {
        this.attendanceRepository = attendanceRepository;
        this.studentRepository = studentRepository;
        this.subjectRepository = subjectRepository;
    }

    public List<AttendanceDto> generateMonthlyReport(int year, int month) {
        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.withDayOfMonth(startDate.lengthOfMonth());
        return generateReport(startDate, endDate);
    }

    public List<AttendanceDto> generateWeeklyReport(LocalDate weekStart) {
        LocalDate endDate = weekStart.plusDays(6);
        return generateReport(weekStart, endDate);
    }

    public List<AttendanceDto> generateReport(LocalDate startDate, LocalDate endDate) {
        List<Student> students = studentRepository.findByIsActiveTrue();
        List<AttendanceDto> reports = new ArrayList<>();

        for (Student student : students) {
            List<Attendance> attendances = attendanceRepository.findByStudentAndDateRange(student, startDate, endDate);

            AttendanceDto dto = new AttendanceDto(
                    student.getId(),
                    student.getName(),
                    student.getCourseName());

            int daysPresent = 0;
            int daysLate = 0;
            int daysAbsent = 0;

            for (Attendance att : attendances) {
                if (att.getStatus() == AttendanceStatus.PRESENT) {
                    daysPresent++;
                } else if (att.getStatus() == AttendanceStatus.LATE) {
                    daysPresent++;
                    daysLate++;
                } else if (att.getStatus() == AttendanceStatus.ABSENT) {
                    daysAbsent++;
                }
            }

            dto.setTotalDaysPresent(daysPresent);
            dto.setTotalDaysLate(daysLate);
            dto.setTotalDaysEarlyDeparture(daysAbsent); // Repurposed for absent count

            int totalClasses = daysPresent + daysAbsent;
            double attendancePercentage = totalClasses > 0 ? (daysPresent * 100.0 / totalClasses) : 0;
            dto.setAverageHoursPerDay(Math.round(attendancePercentage * 100.0) / 100.0); // Repurposed for attendance %

            reports.add(dto);
        }

        return reports;
    }

    public String generateCsvReport(LocalDate startDate, LocalDate endDate) {
        List<AttendanceDto> reports = generateReport(startDate, endDate);
        StringBuilder csv = new StringBuilder();

        // Header
        csv.append("Student ID,Student Name,Course,Days Present,Days Late,Days Absent,Attendance %\n");

        for (AttendanceDto dto : reports) {
            csv.append(String.format("%d,%s,%s,%d,%d,%d,%.2f\n",
                    dto.getEmployeeId(),
                    dto.getEmployeeName().replace(",", " "),
                    dto.getDepartmentName().replace(",", " "),
                    dto.getTotalDaysPresent(),
                    dto.getTotalDaysLate(),
                    dto.getTotalDaysEarlyDeparture(),
                    dto.getAverageHoursPerDay()));
        }

        return csv.toString();
    }
}
