package com.example.attendance.dto;

public class AttendanceDto {
    private Long employeeId;
    private String employeeName;
    private String departmentName;
    private int totalDaysPresent;
    private int totalDaysLate;
    private int totalDaysEarlyDeparture;
    private double totalHoursWorked;
    private double averageHoursPerDay;
    private int totalLeaveDays;

    public AttendanceDto() {
    }

    public AttendanceDto(Long employeeId, String employeeName, String departmentName) {
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.departmentName = departmentName;
    }

    // Getters and Setters
    public Long getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public void setEmployeeName(String employeeName) {
        this.employeeName = employeeName;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    public int getTotalDaysPresent() {
        return totalDaysPresent;
    }

    public void setTotalDaysPresent(int totalDaysPresent) {
        this.totalDaysPresent = totalDaysPresent;
    }

    public int getTotalDaysLate() {
        return totalDaysLate;
    }

    public void setTotalDaysLate(int totalDaysLate) {
        this.totalDaysLate = totalDaysLate;
    }

    public int getTotalDaysEarlyDeparture() {
        return totalDaysEarlyDeparture;
    }

    public void setTotalDaysEarlyDeparture(int totalDaysEarlyDeparture) {
        this.totalDaysEarlyDeparture = totalDaysEarlyDeparture;
    }

    public double getTotalHoursWorked() {
        return totalHoursWorked;
    }

    public void setTotalHoursWorked(double totalHoursWorked) {
        this.totalHoursWorked = totalHoursWorked;
    }

    public double getAverageHoursPerDay() {
        return averageHoursPerDay;
    }

    public void setAverageHoursPerDay(double averageHoursPerDay) {
        this.averageHoursPerDay = averageHoursPerDay;
    }

    public int getTotalLeaveDays() {
        return totalLeaveDays;
    }

    public void setTotalLeaveDays(int totalLeaveDays) {
        this.totalLeaveDays = totalLeaveDays;
    }

    public String getFormattedTotalHours() {
        int hours = (int) Math.floor(totalHoursWorked);
        int minutes = (int) Math.round((totalHoursWorked - hours) * 60);
        return String.format("%dh %dm", hours, minutes);
    }

    public String getFormattedAverageHours() {
        int hours = (int) Math.floor(averageHoursPerDay);
        int minutes = (int) Math.round((averageHoursPerDay - hours) * 60);
        return String.format("%dh %dm", hours, minutes);
    }
}