package com.example.URL_Shortener_Service.with.Analytics.exception;

import org.springframework.http.HttpStatus;

public class RecordNotFoundExciption extends ApiBaseException {

    public RecordNotFoundExciption(String message) {
        super(message, HttpStatus.NOT_FOUND);
    }
}
