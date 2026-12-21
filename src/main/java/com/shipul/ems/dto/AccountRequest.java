package com.shipul.ems.dto;
import jakarta.validation.constraints.*;
public record AccountRequest(@NotBlank @Size(max=100) String name,
    @NotBlank @Email @Size(max=254) String email,
    @NotBlank @Size(min=12,max=72) String password,
    @NotNull @Pattern(regexp="ADMIN|VIEWER") String role) {}
