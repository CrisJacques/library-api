package com.example.libraryapi.repository;

import com.example.libraryapi.model.Autor;
import com.example.libraryapi.model.GeneroLivro;
import com.example.libraryapi.model.Livro;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@SpringBootTest
class LivroRepositoryTest {

    @Autowired
    LivroRepository repository;

    @Autowired
    AutorRepository autorRepository;

    @Test
    void salvarTest(){
        Livro livro = new Livro();
        livro.setIsbn("90887-84879");
        livro.setPreco(BigDecimal.valueOf(100.99));
        livro.setGenero(GeneroLivro.CIENCIA);
        livro.setTitulo("UFO Parte 2");
        livro.setDataPublicacao(LocalDate.of(1990, 1, 2));

        var autorId = UUID.fromString("cbf92981-f0d0-496b-9ae4-2484ca0430d4");
        Autor autor = autorRepository.findById(autorId).orElse(null);

        livro.setAutor(autor);

        repository.save(livro);
    }

    @Test
    void salvarCascadeTest(){
        Livro livro = new Livro();
        livro.setIsbn("90887-84875");
        livro.setPreco(BigDecimal.valueOf(101));
        livro.setGenero(GeneroLivro.BIOGRAFIA);
        livro.setTitulo("A vida de Maria");
        livro.setDataPublicacao(LocalDate.of(1999, 12, 8));

        Autor autor = new Autor();
        autor.setNome("João");
        autor.setNacionalidade("Brasileira");
        autor.setDataNascimento(LocalDate.of(1957, 4, 30));

        livro.setAutor(autor);

        repository.save(livro); // Não precisa chamar o repository do Autor para salvá-lo porque a relação entre
        // autor e livro foi configurada como cascade.ALL na classe do livro
    }

    @Test
    void atualizarAutorDoLivro(){
        var livroParaAtualizar =
                repository.findById(UUID.fromString("d0cbc7f2-a42a-4161-a57a-1d251d1359e6")).orElse(null);

        var autor = autorRepository.findById(UUID.fromString("cbf92981-f0d0-496b-9ae4-2484ca0430d4")).orElse(null);

        if(autor != null && livroParaAtualizar != null){
            livroParaAtualizar.setAutor(autor);
            repository.save(livroParaAtualizar);
        } else {
            throw new RuntimeException("Livro e/ou autor não encontrado.");
        }

    }

    @Test
    void deletar(){
        UUID id = UUID.fromString("d0cbc7f2-a42a-4161-a57a-1d251d1359e6");
        repository.deleteById(id);
    }

    @Test
    @Transactional
    void buscarLivroTest(){
        UUID id = UUID.fromString("c080a0fd-24a9-4068-8164-44cff19ebbd5");
        Livro livro = repository.findById(id).orElse(null);

        System.out.println("Livro:");
        System.out.println(livro.getTitulo());

        System.out.println("Autor:");
        System.out.println(livro.getAutor().getNome());

    }

    @Test
    void listarLivrosPorTituloTest(){
        List<Livro> livros = repository.findByTitulo("Sexto Livro");
        livros.forEach(System.out::println);
    }

    @Test
    void listarLivrosPorIsbnTest(){
        List<Livro> livros = repository.findByIsbn("90887-84874");
        livros.forEach(System.out::println);
    }

    @Test
    void pesquisaPorTituloEPrecoTest(){
        List<Livro> lista = repository.findByTituloAndPreco("UFO", BigDecimal.valueOf(100.00));// valueOf() mantém a
        // precisão
        lista.forEach(System.out::println);
    }

    @Test
    void listarLivrosComQueryJPQL(){
        List<Livro> lista = repository.listarTodosOrdenadoTituloPreco();
        lista.forEach(System.out::println);
    }

    @Test
    void listarAutoresDosLivros(){
        List<Autor> lista = repository.listarAutoresDosLivros();
        lista.forEach(System.out::println);
    }

    @Test
    void listarNomesDiferentesLivros(){
        List<String> lista = repository.listarNomesDiferentesLivros();
        lista.forEach(System.out::println);
    }

    @Test
    void listarGeneroAutoresBrasileiros(){
        List<String> generos = repository.listarGenerosAutoresBrasileiros();
        generos.forEach(System.out::println);
    }

    @Test
    void listarPorGeneroQueryParam(){
        var resultado = repository.buscarPorGenero(GeneroLivro.FICCAO, "dataPublicacao");
        resultado.forEach(System.out::println);
    }

    @Test
    void listarPorGeneroQueryParamPositionalParameters(){
        var resultado = repository.buscarPorGeneroPositionalParameters(GeneroLivro.FICCAO, "dataPublicacao");
        resultado.forEach(System.out::println);
    }

    @Test
    void deletarPorGenero(){
        repository.deleteByGenero(GeneroLivro.CIENCIA);
    }

    @Test
    void atualizarDataPublicacao(){
        repository.updateDataPublicacao("90887-84874", LocalDate.of(1981, 2, 3));
    }

}