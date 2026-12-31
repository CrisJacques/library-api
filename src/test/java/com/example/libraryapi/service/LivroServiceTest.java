package com.example.libraryapi.service;

import com.example.libraryapi.exceptions.AutorNaoEncontradoException;
import com.example.libraryapi.model.Autor;
import com.example.libraryapi.model.GeneroLivro;
import com.example.libraryapi.model.Livro;
import com.example.libraryapi.repository.AutorRepository;
import com.example.libraryapi.repository.LivroRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class LivroServiceTest {

    private final AutorRepository autorRepository = mock(AutorRepository.class);
    private final LivroRepository livroRepository = mock(LivroRepository.class);
    private final LivroService service = new LivroService(autorRepository, livroRepository, new LivroMapper());

    @Test
    void salvarComAutorExistenteAssociaAutorEncontrado() {
        UUID autorId = UUID.randomUUID();
        Autor autor = new Autor();
        autor.setId(autorId);
        CriarLivroCommand comando = comando(autorId);

        when(autorRepository.findById(autorId)).thenReturn(Optional.of(autor));
        when(livroRepository.save(any(Livro.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Livro livroSalvo = service.salvar(comando);

        assertSame(autor, livroSalvo.getAutor());
        assertEquals("978-1234567890", livroSalvo.getIsbn());
        assertEquals("Livro de teste", livroSalvo.getTitulo());
        assertEquals(LocalDate.of(2025, 1, 1), livroSalvo.getDataPublicacao());
        assertEquals(GeneroLivro.FICCAO, livroSalvo.getGenero());
        assertEquals(BigDecimal.valueOf(19.90), livroSalvo.getPreco());
        verify(livroRepository).save(any(Livro.class));
    }

    @Test
    void salvarComAutorInexistenteFalhaSemPersistirLivro() {
        UUID autorId = UUID.randomUUID();
        when(autorRepository.findById(autorId)).thenReturn(Optional.empty());

        assertThrows(AutorNaoEncontradoException.class, () -> service.salvar(comando(autorId)));

        verifyNoInteractions(livroRepository);
    }

    private CriarLivroCommand comando(UUID autorId) {
        return new CriarLivroCommand("978-1234567890", "Livro de teste", LocalDate.of(2025, 1, 1),
                GeneroLivro.FICCAO.name(), 19.90, autorId);
    }
}
