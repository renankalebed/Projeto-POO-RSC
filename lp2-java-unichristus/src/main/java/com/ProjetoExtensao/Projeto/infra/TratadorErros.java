package com.ProjetoExtensao.Projeto.infra;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;

import javax.swing.*;
import java.awt.Component;

/** Centraliza o tratamento de erros: registra em log e mostra mensagem amigável. */
public final class TratadorErros {

    private static final Logger log = LoggerFactory.getLogger(TratadorErros.class);

    private TratadorErros() {}

    public static void mostrarErro(Component pai, String acao, Throwable e) {
        log.error("Falha ao {}", acao, e);   // rastreamento completo vai só para o log
        JOptionPane.showMessageDialog(pai,
                "Não foi possível " + acao + ".\n\n" + traduzir(e),
                "Erro", JOptionPane.ERROR_MESSAGE);
    }

    private static String traduzir(Throwable e) {
        if (e instanceof DataIntegrityViolationException) {
            return "Já existe um registro com esses dados (CPF ou Cartão SUS duplicado).";
        }
        if (e instanceof java.time.DateTimeException) {
            return "Data inválida. Use o formato dd/MM/aaaa.";
        }
        if (e instanceof RuntimeException && e.getMessage() != null
                && e.getMessage().contains("não encontrad")) {
            return e.getMessage();           // mensagens nossas, já em português
        }
        return "Ocorreu um erro inesperado. Tente novamente ou contate o suporte.";
    }
}