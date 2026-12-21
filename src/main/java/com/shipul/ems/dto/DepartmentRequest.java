package com.shipul.ems.dto;
import jakarta.validation.constraints.*;
public record DepartmentRequest(@NotBlank @Size(max=100) String name) {}
