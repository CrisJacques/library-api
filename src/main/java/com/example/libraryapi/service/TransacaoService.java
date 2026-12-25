package com.example.libraryapi.service;

import com.example.libraryapi.model.Autor;
import com.example.libraryapi.model.GeneroLivro;
import com.example.libraryapi.model.Livro;
import com.example.libraryapi.repository.AutorRepository;
import com.example.libraryapi.repository.LivroRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Service
public class TransacaoService {

    @Autowired
    private AutorRepository autorRepository;

    @Autowired
    private LivroRepository livroRepository;

    /**
     * Neste caso, não precisa chamar o método save do repository porque o resultado da atualização já vai ser salvo
     * no banco quando for feito o commit da transação. Isso ocorre porque a entidade ao ser buscada do banco passa
     * para o status Managed.
     */
    @Transactional
    public void atualizacaoSemChamarMetodoSave(){
        var livroParaAtualizar =
                livroRepository.findById(UUID.fromString("bdaec9de-432b-4082-a0cb-24b1ba4c829d")).orElse(null);

        livroParaAtualizar.setDataPublicacao(LocalDate.of(2025, 1, 2));
    }

    /**
     * Ilustrando quando precisamos chamar o save dentro de transações:
     * - Foi necessário chamar o save após criar a entidade, porque ao ser criada ela está no estado Transient, e o
     * save fará ela evoluir para o estado Managed, além de disponibilizar o id que poderá ser útil em seguida.
     * - Estando no estado Managed, alterações a partir daí serão salvas automaticamente pelo JPA ao fazer o commit
     * no final da transação. Observe que não foi chamado o save para salvar as alterações por causa disso.
     */
    @Transactional
    public void criaAlteraLivroTransacional(){
        Livro livro = new Livro();
        livro.setIsbn("90887-84893");
        livro.setPreco(BigDecimal.valueOf(202.87));
        livro.setGenero(GeneroLivro.CIENCIA);
        livro.setTitulo("Mistérios de Duna parte 2");
        livro.setDataPublicacao(LocalDate.of(2025, 12, 11));

        livroRepository.save(livro); // Aqui preciso chamar o save, pois a entidade está no estado Transient

        livro.setDataPublicacao(LocalDate.of(2025, 12, 12)); // Essa atualização já será salva automaticamente no
        // banco ao final da transação, não preciso chamar o save novamente aqui (lembrando que isso é válido porque
        // o método está anotado com @Transactional)
    }

    @Transactional
    public void executar(){
        // salva o autor
        Autor autor = new Autor();
        autor.setNome("José Pedro");
        autor.setNacionalidade("Brasileira");
        autor.setDataNascimento(LocalDate.of(1959, 5, 28));

        autorRepository.save(autor);

        // salva o livro
        Livro livro = new Livro();
        livro.setIsbn("90887-84873");
        livro.setPreco(BigDecimal.valueOf(101.98));
        livro.setGenero(GeneroLivro.CIENCIA);
        livro.setTitulo("Mistérios de Duna");
        livro.setDataPublicacao(LocalDate.of(2025, 12, 10));

        livro.setAutor(autor);

        livroRepository.save(livro);
    }


}
