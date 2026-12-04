package edu.istinye.surgiflow.resources.staff.application;

public class DuplicateStaffCodeException extends RuntimeException {
    public DuplicateStaffCodeException(String code) { super("A staff member with code '" + code + "' already exists."); }
}
