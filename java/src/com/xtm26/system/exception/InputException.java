package com.xtm26.system.exception;

public final class InputException extends LibraryException {

    public InputException(String Message) {
        super(Message);
    }

    public InputException(String Message, Throwable Cause) {
        super(Message, Cause);
    }
}
