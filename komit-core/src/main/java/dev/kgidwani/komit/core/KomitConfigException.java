package dev.kgidwani.komit.core;

/** Thrown when a Komit configuration file is invalid or cannot be loaded. */
public class KomitConfigException extends RuntimeException {

    public KomitConfigException(String message) {
        super(message);
    }

    public KomitConfigException(String message, Throwable cause) {
        super(message, cause);
    }
}
