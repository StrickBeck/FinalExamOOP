package com.social.repository;

/** Signals that a storage operation failed. Hides database-specific exceptions. */
public class RepositoryException extends RuntimeException {

    public RepositoryException(String message, Throwable cause) {
        super(message, cause);
    }
}