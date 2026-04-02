package com.airtribe.ridewise.exception;

/**
 * Thrown when a matching strategy cannot find any eligible driver.
 * Extends RuntimeException — callers can handle it explicitly but are not forced to.
 */
public class NoDriverAvailableException extends RuntimeException {

    public NoDriverAvailableException(String message) {
        super(message);
    }
}
