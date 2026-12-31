package com.example.libraryapi.repository;

import com.example.libraryapi.model.Autor;
import com.example.libraryapi.model.GeneroLivro;
import com.example.libraryapi.model.Livro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface LivroRepository extends JpaRepository<Livro, UUID> {

    // Os métodos de consulta customizada que declaramos dentro do Repository são chamados de Query Methods

    // select * from livro where id_autor = id do objeto autor passado por parâmetro (o JPA sabe que ele precisa
    // procurar pela coluna id_autor porque ela está anotada com @JoinColumn dentro de Livro)
    List<Livro> findByAutor(Autor autor);

    // select * from livro where titulo = ?
    List<Livro> findByTitulo(String titulo);

    // select * from livro where isbn = ?
    List<Livro> findByIsbn(String isbn);

    // select * from livro where titulo = ? and preco = ?
    List<Livro> findByTituloAndPreco(String titulo, BigDecimal preco);

    // select * from livro where titulo = ? or isbn = ?
    List<Livro> findByTituloOrIsbn(String titulo, String isbn);

    // select * from livro where data_publicacao between ? and ?
    List<Livro> findByDataPublicacaoBetween(LocalDate inicio, LocalDate fim);

    // JPQL -> referencia as entidades e as propriedades
    // select l.* from livro as l order by l.titulo, l.preco -> SQL equivalente
    @Query("select l from Livro as l order by l.titulo, l.preco")
    List<Livro> listarTodosOrdenadoTituloPreco();

    /**
     * SQL equivalente ao JPQL abaixo:
     * select distinct a.*
     * from livro l
     * join autor a on a.id = l.id_autor
     */
    @Query("select distinct a from Livro l join l.autor a")
    List<Autor> listarAutoresDosLivros();

    @Query("select distinct l.titulo from Livro l")
    List<String> listarNomesDiferentesLivros();

    @Query("""
        select l.genero
        from Livro l
        join l.autor a
        where a.nacionalidade = 'Brasileira'
        order by l.genero
    """)
    List<String> listarGenerosAutoresBrasileiros();

    // Query usando named parameters
    @Query("select l from Livro l where l.genero = :nomeDoParametro order by :paramOrdenacao")
    List<Livro> buscarPorGenero(@Param("nomeDoParametro") GeneroLivro generoLivro,
                                @Param("paramOrdenacao") String nomePropriedade);

    // Query usando positional parameters
    @Query("select l from Livro l where l.genero = ?1 order by ?2")
    List<Livro> buscarPorGeneroPositionalParameters(GeneroLivro generoLivro, String nomePropriedade);

    @Modifying
    @Transactional
    @Query("delete from Livro where genero = ?1")
    void deleteByGenero(GeneroLivro genero);

    @Modifying
    @Transactional
    @Query("update Livro set dataPublicacao = ?2 where isbn = ?1")
    void updateDataPublicacao(String isbn, LocalDate novaData);

    boolean existsByAutor(Autor autor);
}
