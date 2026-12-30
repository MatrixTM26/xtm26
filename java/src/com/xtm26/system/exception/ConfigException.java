package com.xtm26.system.exception;

public final class ConfigException extends LibraryException {

    public ConfigException(String Message) {
        super(Message);
    }

    public ConfigException(String Message, Throwable Cause) {
        super(Message, Cause);
    }
}
