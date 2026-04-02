package com.example.attendance.controller;

import com.example.attendance.dto.AttendanceDto;
import com.example.attendance.service.ReportService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Controller
public class ReportController {
    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/reports")
    public String reportsPage(@RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month,
            Model model) {
        // Default to current month
        int reportYear = (year != null) ? year : LocalDate.now().getYear();
        int reportMonth = (month != null) ? month : LocalDate.now().getMonthValue();

        List<AttendanceDto> reports = reportService.generateMonthlyReport(reportYear, reportMonth);

        model.addAttribute("reports", reports);
        model.addAttribute("selectedYear", reportYear);
        model.addAttribute("selectedMonth", reportMonth);
        model.addAttribute("monthName", YearMonth.of(reportYear, reportMonth).getMonth().name());

        // Generate list of available years (current year and 2 years back)
        int currentYear = LocalDate.now().getYear();
        model.addAttribute("years", List.of(currentYear - 2, currentYear - 1, currentYear));

        return "reports";
    }

    @GetMapping("/api/reports/export")
    public ResponseEntity<byte[]> exportReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        String csv = reportService.generateCsvReport(startDate, endDate);
        byte[] csvBytes = csv.getBytes();

        String filename = String.format("attendance_report_%s_to_%s.csv", startDate, endDate);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csvBytes);
    }

    @GetMapping("/api/reports/monthly")
    @ResponseBody
    public ResponseEntity<List<AttendanceDto>> getMonthlyReport(
            @RequestParam int year,
            @RequestParam int month) {
        List<AttendanceDto> reports = reportService.generateMonthlyReport(year, month);
        return ResponseEntity.ok(reports);
    }
}
