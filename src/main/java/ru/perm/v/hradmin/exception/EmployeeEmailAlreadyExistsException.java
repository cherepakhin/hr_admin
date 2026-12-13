package ru.perm.v.hradmin.exception;

public class EmployeeEmailAlreadyExistsException extends RuntimeException {

    public EmployeeEmailAlreadyExistsException(String message) {
        super(message);
    }
}
