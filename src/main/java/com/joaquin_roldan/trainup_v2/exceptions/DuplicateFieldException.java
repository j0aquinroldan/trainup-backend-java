package com.joaquin_roldan.trainup_v2.exceptions;

public class DuplicateFieldException extends RuntimeException {
    public DuplicateFieldException(String field, String value) {
        super(String.format("%s '%s' already in use",field, value));
    }
    public DuplicateFieldException() {
        super("Field already exists in database");
    }

}
