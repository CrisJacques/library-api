package com.example.libraryapi.controller;

import com.example.libraryapi.controller.dto.LivroDTO;
import com.example.libraryapi.service.CriarLivroCommand;
import com.example.libraryapi.service.LivroService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/livros")
@RequiredArgsConstructor
public class LivroController {

    private final LivroService livroService;

    @PostMapping
    public ResponseEntity<Void> salvar(@RequestBody LivroDTO livroDTO){
        var comando = new CriarLivroCommand(
                livroDTO.isbn(),
                livroDTO.titulo(),
                livroDTO.dataPublicacao(),
                livroDTO.genero(),
                livroDTO.preco(),
                livroDTO.autorId());
        var livroSalvo = livroService.salvar(comando);

        URI pathLivro =
                ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(livroSalvo.getId()).toUri();

        return ResponseEntity.created(pathLivro).build();
    }

}
