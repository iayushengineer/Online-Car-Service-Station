package com.app.customException;

import org.springframework.security.core.AuthenticationException;

public class UserDeactivateException extends AuthenticationException {
    
    private static final long serialVersionUID = 1L;

	public UserDeactivateException(String message) {
        super(message);
    }
}