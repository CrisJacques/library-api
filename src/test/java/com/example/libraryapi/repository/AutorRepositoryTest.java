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
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@SpringBootTest
public class AutorRepositoryTest {

    @Autowired
    AutorRepository repository;

    @Autowired
    LivroRepository livroRepository;

    @Test
    public void salvarTest(){
        Autor autor = new Autor();
        autor.setNome("Maria");
        autor.setNacionalidade("Brasileira");
        autor.setDataNascimento(LocalDate.of(1951, 1, 31));

        var autorSalvo = repository.save(autor);
        System.out.println("Autor salvo: " + autorSalvo);
    }

    @Test
    public void atualizarTest(){
        var id = UUID.fromString("399ad175-5429-47ca-87a5-893db2836fef");

        Optional<Autor> possivelAutor = repository.findById(id);

        if(possivelAutor.isPresent()){// Equivalente no formato funcional: possivelAutor.ifPresent(System.out::println);
            Autor autorEncontrado = possivelAutor.get();
            System.out.println("Dados do autor: ");
            System.out.println(autorEncontrado);

            autorEncontrado.setDataNascimento(LocalDate.of(1960, 1, 30));

            repository.save(autorEncontrado);
        }
    }

    @Test
    public void listarTest(){
        List<Autor> lista = repository.findAll();
        lista.forEach(System.out::println);
    }

    @Test
    public void countTest(){
        System.out.println("Contagem de autores: " + repository.count());
    }

    @Test
    public void deletePorIdTest(){
        var id = UUID.fromString("399ad175-5429-47ca-87a5-893db2836fef");
        repository.deleteById(id);
    }

    @Test
    void salvarAutorComLivrosTest(){
        Autor autor = new Autor();
        autor.setNome("Antonia");
        autor.setNacionalidade("Americana");
        autor.setDataNascimento(LocalDate.of(1970, 8, 2));

        Livro livro = new Livro();
        livro.setIsbn("90887-84878");
        livro.setPreco(BigDecimal.valueOf(210));
        livro.setGenero(GeneroLivro.MISTERIO);
        livro.setTitulo("Quinto Livro");
        livro.setDataPublicacao(LocalDate.of(1998, 11, 9));
        livro.setAutor(autor);

        Livro livro2 = new Livro();
        livro2.setIsbn("90887-84871");
        livro2.setPreco(BigDecimal.valueOf(320));
        livro2.setGenero(GeneroLivro.FICCAO);
        livro2.setTitulo("Sexto Livro");
        livro2.setDataPublicacao(LocalDate.of(2000, 9, 12));
        livro2.setAutor(autor);

        autor.setLivros(new ArrayList<>());
        autor.getLivros().add(livro);
        autor.getLivros().add(livro2);

        repository.save(autor);

        /**
         * Essa linha não será necessária se o Cascade estiver ativado para esse relacionamento (os livros já serão
         * salvos junto com o salvamento do autor).
         */
        livroRepository.saveAll(autor.getLivros());

    }

    @Test
    @Transactional
    void listarLivrosAutorTransactional(){
        var id = UUID.fromString("ed27c00f-f796-46d7-974c-599411f9ea45");
        var autor = repository.findById(id).get();
        autor.getLivros().forEach(System.out::println);
    }

    @Test
    void listarLivrosAutor(){
        var id = UUID.fromString("ed27c00f-f796-46d7-974c-599411f9ea45");
        var autor = repository.findById(id).get();

        List<Livro> livrosLista = livroRepository.findByAutor(autor);
        autor.setLivros(livrosLista);

        autor.getLivros().forEach(System.out::println);
    }
}
