package com.example.libraryapi.validator;

import com.example.libraryapi.exceptions.RegistroDuplicadoException;
import com.example.libraryapi.model.Autor;
import com.example.libraryapi.repository.AutorRepository;
import org.springframework.stereotype.Component;

@Component
public class AutorValidator {

    private AutorRepository repository;

    public AutorValidator(AutorRepository repository) {
        this.repository = repository;
    }

    public void validar(Autor autor){
        if(existeAutorCadastrado(autor)){
            throw new RegistroDuplicadoException("Autor já cadastrado!");
        }
    }

    /**
     * Para criação: valida se os dados do autor a ser cadastrado não são os mesmos de algum registro no banco
     * Para atualização: valida se os novos dados do autor sendo atualizado não vão colidir com algum outro autor que
     * já exista no banco, de id diferente
     */
    private boolean existeAutorCadastrado(Autor autor){
        var autorOpcional = repository.findByNomeAndDataNascimentoAndNacionalidade(autor.getNome(),
                autor.getDataNascimento(), autor.getNacionalidade());

        if(autor.getId() == null){// Ou seja, se está sendo feito um cadastro de autor
            return autorOpcional.isPresent();
        }

        /**
         * Verifica se após a atualização o autor não vai ficar igual a um que já exista no banco, com id diferente
         * (o que também não pode acontecer)
         */
        return !autor.getId().equals(autorOpcional.get().getId()) && autorOpcional.isPresent();
    }
}
