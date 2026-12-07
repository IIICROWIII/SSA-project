package edu.istinye.surgiflow.identity.application;

public class BootstrapAlreadyCompletedException extends RuntimeException {
    public BootstrapAlreadyCompletedException() { super("Initial administrator setup has already been completed."); }
}
