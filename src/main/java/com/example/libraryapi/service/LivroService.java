package com.example.libraryapi.service;

import com.example.libraryapi.exceptions.AutorNaoEncontradoException;
import com.example.libraryapi.model.Livro;
import com.example.libraryapi.repository.AutorRepository;
import com.example.libraryapi.repository.LivroRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LivroService {

    private final AutorRepository autorRepository;
    private final LivroRepository livroRepository;
    private final LivroMapper livroMapper;

    public Livro salvar(CriarLivroCommand comando){
        var autor = autorRepository.findById(comando.autorId())
                .orElseThrow(() -> new AutorNaoEncontradoException(comando.autorId()));

        Livro livro = livroMapper.paraEntidade(comando, autor);
        return livroRepository.save(livro);
    }
}
