package com.example.URL_Shortener_Service.with.Analytics.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown when a shortened URL has expired
 */
public class UrlExpiredException extends ApiBaseException {

    public UrlExpiredException(String message) {
        super(message, HttpStatus.GONE);
    }

    public UrlExpiredException(String shortCode, String message) {
        super(String.format("Short URL '%s' %s", shortCode, message), HttpStatus.GONE);
    }
}

