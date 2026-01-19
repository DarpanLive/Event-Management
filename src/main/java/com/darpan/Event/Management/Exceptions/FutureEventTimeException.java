package com.darpan.Event.Management.Exceptions;

public class FutureEventTimeException extends RuntimeException {
    public FutureEventTimeException(String message) {
        super(message);
    }
}
