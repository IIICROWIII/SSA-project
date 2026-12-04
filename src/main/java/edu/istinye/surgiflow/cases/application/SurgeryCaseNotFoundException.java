package edu.istinye.surgiflow.cases.application;

import java.util.UUID;

public class SurgeryCaseNotFoundException extends RuntimeException {
    public SurgeryCaseNotFoundException(UUID id) {
        super("Surgery case not found: " + id);
    }
}
