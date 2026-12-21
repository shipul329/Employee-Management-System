package com.shipul.ems.dto;
import java.time.LocalDate;
public record EmployeeResponse(Long id, String name, String email, Long departmentId,
    String departmentName, String jobTitle, String status, LocalDate hireDate) {}
