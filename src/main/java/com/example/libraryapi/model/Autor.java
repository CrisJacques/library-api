package com.example.libraryapi.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "autor", schema = "public")
@Getter
@Setter
public class Autor {

    @Id
    @Column(name = "id") // @Column permite modificar propriedades da coluna, assim como o @Table
    @GeneratedValue(strategy = GenerationType.UUID) // O id será gerado automaticamente pelo JPA
    private UUID id;

    @Column(name  = "nome", length = 100, nullable = false)
    private String nome;

    @Column(name = "data_nascimento", nullable = false)
    private LocalDate dataNascimento;

    @Column(name = "nacionalidade", length = 50, nullable = false)
    private String nacionalidade;

}
