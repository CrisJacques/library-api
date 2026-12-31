package com.example.libraryapi.service;

import com.example.libraryapi.model.Autor;
import com.example.libraryapi.model.GeneroLivro;
import com.example.libraryapi.model.Livro;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class LivroMapper {

    public Livro paraEntidade(CriarLivroCommand comando, Autor autor) {
        Livro livro = new Livro();
        livro.setIsbn(comando.isbn());
        livro.setTitulo(comando.titulo());
        livro.setDataPublicacao(comando.dataPublicacao());
        livro.setGenero(GeneroLivro.valueOf(comando.genero()));
        livro.setPreco(BigDecimal.valueOf(comando.preco()));
        livro.setAutor(autor);
        return livro;
    }
}
