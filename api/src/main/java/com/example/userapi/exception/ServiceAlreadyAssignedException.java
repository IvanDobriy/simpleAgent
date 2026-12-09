package com.example.userapi.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class ServiceAlreadyAssignedException extends ResponseStatusException {
    public ServiceAlreadyAssignedException(String message) {
        super(HttpStatus.CONFLICT, message);
    }
}
