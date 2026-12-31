package com.example.libraryapi.service;

import java.time.LocalDate;
import java.util.UUID;

public record CriarLivroCommand(String isbn, String titulo, LocalDate dataPublicacao, String genero, Double preco,
                                UUID autorId) {
}
