package edu.istinye.surgiflow.cases.api;

import edu.istinye.surgiflow.cases.application.SurgeryCaseNotFoundException;
import edu.istinye.surgiflow.resources.application.OperatingRoomNotFoundException;
import edu.istinye.surgiflow.resources.application.DuplicateOperatingRoomCodeException;
import edu.istinye.surgiflow.resources.staff.application.DuplicateStaffCodeException;
import edu.istinye.surgiflow.resources.equipment.application.DuplicateEquipmentCodeException;
import edu.istinye.surgiflow.resources.availability.application.OverlappingRoomBlockException;
import edu.istinye.surgiflow.scheduling.application.ScheduleConflictException;
import edu.istinye.surgiflow.identity.application.BootstrapAlreadyCompletedException;
import edu.istinye.surgiflow.identity.application.DuplicateAccountException;
import edu.istinye.surgiflow.identity.application.InvalidCredentialsException;
import edu.istinye.surgiflow.cases.application.CaseAccessDeniedException;
import edu.istinye.surgiflow.cases.application.CaseLifecycleConflictException;
import java.net.URI;
import java.time.Instant;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(SurgeryCaseNotFoundException.class)
    ProblemDetail handleNotFound(SurgeryCaseNotFoundException exception) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
        detail.setTitle("Surgery case not found");
        detail.setType(URI.create("https://surgiflow.local/problems/case-not-found"));
        detail.setProperty("timestamp", Instant.now());
        return detail;
    }

    @ExceptionHandler(OperatingRoomNotFoundException.class)
    ProblemDetail handleOperatingRoomNotFound(OperatingRoomNotFoundException exception) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
        detail.setTitle("Operating room not found");
        detail.setType(URI.create("https://surgiflow.local/problems/operating-room-not-found"));
        detail.setProperty("timestamp", Instant.now());
        return detail;
    }

    @ExceptionHandler(DuplicateOperatingRoomCodeException.class)
    ProblemDetail handleDuplicateOperatingRoomCode(DuplicateOperatingRoomCodeException exception) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, exception.getMessage());
        detail.setTitle("Operating room code already exists");
        detail.setType(URI.create("https://surgiflow.local/problems/duplicate-operating-room-code"));
        detail.setProperty("timestamp", Instant.now());
        return detail;
    }

    @ExceptionHandler({DuplicateStaffCodeException.class, DuplicateEquipmentCodeException.class,
            OverlappingRoomBlockException.class, ScheduleConflictException.class,
            BootstrapAlreadyCompletedException.class, DuplicateAccountException.class,
            CaseLifecycleConflictException.class})
    ProblemDetail handleResourceConflict(RuntimeException exception) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, exception.getMessage());
        detail.setTitle("Resource conflict");
        detail.setType(URI.create("https://surgiflow.local/problems/resource-conflict"));
        detail.setProperty("timestamp", Instant.now());
        return detail;
    }

    @ExceptionHandler(CaseAccessDeniedException.class)
    ProblemDetail handleCaseAccessDenied(CaseAccessDeniedException exception) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, exception.getMessage());
        detail.setTitle("Forbidden");
        detail.setProperty("code", "FORBIDDEN");
        detail.setProperty("timestamp", Instant.now());
        return detail;
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    ProblemDetail handleInvalidCredentials(InvalidCredentialsException exception) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, exception.getMessage());
        detail.setTitle("Invalid credentials");
        detail.setProperty("code", "INVALID_CREDENTIALS");
        detail.setProperty("timestamp", Instant.now());
        return detail;
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ProblemDetail handleInvalidDomainInput(IllegalArgumentException exception) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());
        detail.setTitle("Invalid request");
        detail.setProperty("timestamp", Instant.now());
        return detail;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail handleValidation(MethodArgumentNotValidException exception) {
        ProblemDetail detail = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        detail.setTitle("Request validation failed");
        detail.setDetail("One or more request fields are invalid.");
        detail.setProperty("timestamp", Instant.now());
        Map<String, String> errors = exception.getBindingResult().getFieldErrors().stream()
                .collect(java.util.stream.Collectors.toMap(
                        error -> error.getField(),
                        error -> error.getDefaultMessage() == null ? "Invalid value" : error.getDefaultMessage(),
                        (first, ignored) -> first
                ));
        detail.setProperty("errors", errors);
        return detail;
    }
}
