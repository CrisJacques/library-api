package com.example.libraryapi.exceptions;

import java.util.UUID;

public class AutorNaoEncontradoException extends RuntimeException {

    public AutorNaoEncontradoException(UUID autorId) {
        super("Autor não encontrado: " + autorId);
    }
}
