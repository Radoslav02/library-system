package com.example.rental_service.exception;

public class BookServiceUnavailableException extends RuntimeException {
    public BookServiceUnavailableException(String message) { super(message); }
}
