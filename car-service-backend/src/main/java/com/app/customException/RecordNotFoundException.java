package com.app.customException;

public class RecordNotFoundException extends RuntimeException {
    
    private static final long serialVersionUID = 1L;

	public RecordNotFoundException(String message) {
        super(message);
    }
}