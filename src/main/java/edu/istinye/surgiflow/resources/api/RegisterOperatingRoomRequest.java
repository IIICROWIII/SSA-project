package edu.istinye.surgiflow.resources.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.Set;

public record RegisterOperatingRoomRequest(
        @NotBlank @Size(max = 24) String roomCode,
        @NotBlank @Size(max = 120) String name,
        @NotBlank @Size(max = 160) String location,
        @NotEmpty Set<@NotBlank @Size(max = 80) String> capabilities
) { }
