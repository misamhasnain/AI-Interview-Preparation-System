package com.aiinterview.backend.dsa;

/** Thrown when removing or peeking from an empty structure. */
public class EmptyStructureException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public EmptyStructureException(String message) {
        super(message);
    }
}
