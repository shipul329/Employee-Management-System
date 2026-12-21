package com.shipul.ems.dto;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
public record EmployeeRequest(@NotBlank @Size(max=100) String name,
    @NotBlank @Email @Size(max=254) String email,
    @NotNull @Positive Long departmentId,
    @NotBlank @Size(max=100) String jobTitle,
    @NotNull @Pattern(regexp="ACTIVE|ON_LEAVE|INACTIVE") String status,
    @NotNull @PastOrPresent LocalDate hireDate) {}
