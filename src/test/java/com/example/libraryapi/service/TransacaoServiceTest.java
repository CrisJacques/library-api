package com.example.libraryapi.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class TransacaoServiceTest {

    @Autowired
    TransacaoService transacaoService;

    @Test
    void transacaoSimplesTest(){
        transacaoService.executar();
    }

    @Test
    void atualizarSemChamarSaveTest(){
        transacaoService.atualizacaoSemChamarMetodoSave();
    }

    @Test
    void criaAlteraLivroTransacionalTest(){
        transacaoService.criaAlteraLivroTransacional();
    }

}