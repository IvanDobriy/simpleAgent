package com.example.userapi.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class ServiceNotAssignedException extends ResponseStatusException {
    public ServiceNotAssignedException(String message) {
        super(HttpStatus.NOT_FOUND, message);
    }
}
