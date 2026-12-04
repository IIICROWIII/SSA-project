package edu.istinye.surgiflow.resources.staff.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.Set;

public record RegisterStaffMemberRequest(
        @NotBlank @Size(max = 24) String staffCode,
        @NotBlank @Pattern(regexp = "SURGEON|ANESTHESIOLOGIST|NURSE|TECHNICIAN|OTHER") String role,
        @NotEmpty Set<@NotBlank @Size(max = 80) String> capabilities
) { }
