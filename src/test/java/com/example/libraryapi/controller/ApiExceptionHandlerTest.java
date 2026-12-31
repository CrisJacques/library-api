package com.example.libraryapi.controller;

import com.example.libraryapi.exceptions.AutorNaoEncontradoException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ApiExceptionHandlerTest {

    @Test
    void autorNaoEncontradoRetorna404() {
        var response = new ApiExceptionHandler()
                .handleAutorNaoEncontrado(new AutorNaoEncontradoException(UUID.randomUUID()));

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }
}
