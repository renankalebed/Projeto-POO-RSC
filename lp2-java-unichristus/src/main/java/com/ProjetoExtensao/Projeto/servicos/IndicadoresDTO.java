package com.ProjetoExtensao.Projeto.servicos;

/** Indicadores exibidos no painel inicial. */
public record IndicadoresDTO(long residentesAtivas,
                             long consultasHoje,
                             double coberturaVacinal,
                             long eventosNoMes) {}