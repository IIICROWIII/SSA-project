package edu.istinye.surgiflow.resources.equipment.application;

public class DuplicateEquipmentCodeException extends RuntimeException {
    public DuplicateEquipmentCodeException(String code) { super("Equipment with code '" + code + "' already exists."); }
}
