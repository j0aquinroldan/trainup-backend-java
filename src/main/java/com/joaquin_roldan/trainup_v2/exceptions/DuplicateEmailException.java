package com.joaquin_roldan.trainup_v2.exceptions;

public class DuplicateEmailException extends RuntimeException {
    public DuplicateEmailException(String msg) {
        super(msg);
    }
    public DuplicateEmailException() {
        super("Email already exists in database");
    }

}
