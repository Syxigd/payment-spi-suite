package com.company.spi.exception;

public class ExtensionLoadException extends ExtensionException {

    public ExtensionLoadException(String message) {
        super(message);
    }

    public ExtensionLoadException(String message, Throwable cause) {
        super(message, cause);
    }
}
