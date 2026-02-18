package com.joaquin_roldan.trainup_v2.exceptions;

public class MissingTokenException extends RuntimeException {
    public MissingTokenException(String message){
        super(message);
    }
}
