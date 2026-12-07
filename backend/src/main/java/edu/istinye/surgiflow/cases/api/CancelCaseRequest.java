package edu.istinye.surgiflow.cases.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CancelCaseRequest(@NotBlank @Size(max = 500) String reason) { }
