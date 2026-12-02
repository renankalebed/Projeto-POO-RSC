package com.ProjetoExtensao.Projeto.servicos;

import com.ProjetoExtensao.Projeto.repositorios.ConsultaRepositorio;
import com.ProjetoExtensao.Projeto.repositorios.EventoSentinelaRepositorio;
import com.ProjetoExtensao.Projeto.repositorios.PacienteRepositorio;
import com.ProjetoExtensao.Projeto.repositorios.VacinaRepositorio;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;

/** Calcula os indicadores do painel inicial. */
@Service
@AllArgsConstructor
public class IndicadoresService {

    private final PacienteRepositorio pacienteRepositorio;
    private final ConsultaRepositorio consultaRepositorio;
    private final VacinaRepositorio vacinaRepositorio;
    private final EventoSentinelaRepositorio eventoSentinelaRepositorio;

    @Transactional(readOnly = true)
    public IndicadoresDTO calcularIndicadores() {
        LocalDate hoje = LocalDate.now();

        long ativas = pacienteRepositorio.countByAtivo(true);
        long consultasHoje = consultaRepositorio.countByData(hoje);

        long vacinadas = vacinaRepositorio.contarPacientesAtivosVacinadas();
        double cobertura = ativas == 0 ? 0.0 : (vacinadas * 100.0) / ativas;

        YearMonth mes = YearMonth.from(hoje);
        long eventosMes = eventoSentinelaRepositorio
                .countByDataEventoBetween(mes.atDay(1), mes.atEndOfMonth());

        return new IndicadoresDTO(ativas, consultasHoje, cobertura, eventosMes);
    }
}