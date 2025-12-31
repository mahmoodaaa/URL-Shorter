package com.example.URL_Shortener_Service.with.Analytics.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown for bad request errors (invalid input)
 */
public class BadRequestException extends ApiBaseException {

    public BadRequestException(String message) {
        super(message, HttpStatus.BAD_REQUEST);
    }
}

