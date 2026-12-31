package com.example.libraryapi.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "autor", schema = "public")
@Getter
@Setter
@ToString(exclude = "livros")
@EntityListeners(AuditingEntityListener.class)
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

    /**
     * Dentro do mappedBy vai o nome do atributo que referencia esta classe na outra classe do relacionamento.
     * O mappedBy indica que este atributo não é uma coluna na tabela que representa esta classe, ele apenas faz o
     * relacionamento entre as duas entidades.
     */
    @OneToMany(mappedBy = "autor") // Um autor (esta classe) pode ter muitos livros (atributo)
    private List<Livro> livros;

    @CreatedDate
    @Column(name = "data_cadastro")
    private LocalDateTime dataCadastro;

    @LastModifiedDate
    @Column(name = "data_atualizacao")
    private LocalDateTime dataAtualizacao;

    @Column(name = "id_usuario")
    private UUID idUsuario;

}
