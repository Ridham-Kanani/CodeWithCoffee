package com.codewithcoffee.exceptions;

public class InvalidReactionException extends RuntimeException {
    public InvalidReactionException(String message) {
        super(message);
    }
    public InvalidReactionException(String message, Throwable cause) {
        super(message, cause);
    }
}
