package com.example.libraryapi.controller;

import com.example.libraryapi.exceptions.AutorNaoEncontradoException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(AutorNaoEncontradoException.class)
    public ResponseEntity<Void> handleAutorNaoEncontrado(AutorNaoEncontradoException exception) {
        return ResponseEntity.notFound().build();
    }
}
