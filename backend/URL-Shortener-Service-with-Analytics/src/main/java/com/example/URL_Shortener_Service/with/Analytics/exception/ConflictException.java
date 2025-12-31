package com.example.URL_Shortener_Service.with.Analytics.exception;

import org.springframework.http.HttpStatus;

public class ConflictException extends ApiBaseException {

    public ConflictException(String message) {
        super(message, HttpStatus.CONFLICT);
    }
}
