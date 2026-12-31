package com.example.libraryapi.controller.dto;

import java.time.LocalDate;
import java.util.UUID;

public record LivroDTO(String isbn, String titulo, LocalDate dataPublicacao, String genero, Double preco,
                       UUID autorId) {
}
