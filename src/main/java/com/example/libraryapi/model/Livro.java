package com.example.libraryapi.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.ToString;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Data
@ToString(exclude = "autor") // Isso é importante para evitar StackOverflowError ao usar o ToString, pois o livro tem
// seu autor, mas o autor tem livros e vira um loop infinito
@EntityListeners(AuditingEntityListener.class)
public class Livro {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(length = 20, nullable = false)
    private String isbn;

    @Column(length = 150, nullable = false)
    private String titulo;

    @Column(name = "data_publicacao", nullable = false)
    private LocalDate dataPublicacao;

    @Enumerated(EnumType.STRING)
    @Column(length = 30, nullable = false)
    private GeneroLivro genero;

    @Column(precision = 18, scale = 2)
    private BigDecimal preco;

    /**
     * Muitos livros (esta classe) para um autor (atributo da chave estrangeira)
     */
    @ManyToOne//(
            //cascade = CascadeType.ALL,
            //fetch = FetchType.LAZY) -> O padrão para relacionamentos ManyToOne é FetchType.EAGER
    @JoinColumn(name = "id_autor") // O JoinColumn é a anotação que dá nome a colunas que fazem relacionamento entre
    // entidades
    private Autor autor; // Como está sendo feito um mapeamento objeto relacional, devemos indicar um objeto aqui, ao
    // invés do id do autor

    @CreatedDate
    @Column(name = "data_cadastro")
    private LocalDateTime dataCadastro;

    @LastModifiedDate
    @Column(name = "data_atualizacao")
    private LocalDateTime dataAtualizacao;
}
