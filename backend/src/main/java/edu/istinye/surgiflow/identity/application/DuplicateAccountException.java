package edu.istinye.surgiflow.identity.application;

public class DuplicateAccountException extends RuntimeException {
    public DuplicateAccountException() { super("An account with this email already exists."); }
}
