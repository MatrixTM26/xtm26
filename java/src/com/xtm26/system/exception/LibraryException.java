package com.xtm26.system.exception;

public class LibraryException extends RuntimeException {

    public LibraryException(String Message) {
        super(Message);
    }

    public LibraryException(String Message, Throwable Cause) {
        super(Message, Cause);
    }
}
