package com.xtm26.system.exception;

public final class TerminalException extends LibraryException {

    public TerminalException(String Message) {
        super(Message);
    }

    public TerminalException(String Message, Throwable Cause) {
        super(Message, Cause);
    }
}
