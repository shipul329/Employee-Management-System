package com.shipul.ems.dto;
import jakarta.validation.constraints.*;
public record AuthRequest(@NotBlank @Email @Size(max=254) String email, @NotBlank @Size(max=72) String password) {}
