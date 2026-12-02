package com.ProjetoExtensao.Projeto.models;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Entidade que representa o Prontuário Médico de um paciente.
 *
 * O prontuário centraliza todo o histórico clínico do paciente,
 * incluindo consultas realizadas, exames solicitados/resultados,
 * prescrições médicas e histórico de internações.
 *
 * Cada paciente possui um único prontuário (relacionamento 1:1).
 *
 * @author José, Alisson, Esdras, Vini, Arthur
 * @version 2.0
 */
@Entity
@Table(name = "prontuarios")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@EqualsAndHashCode(of = "id")
public class Prontuario {

    /** Formato de data usado no resumo (dd/MM/yyyy), independente da camada de interface. */
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /** Identificador único do prontuário, gerado automaticamente pelo banco. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Paciente ao qual este prontuário pertence (relacionamento 1:1). */
    @OneToOne
    @JoinColumn(name = "paciente_id", nullable = false, unique = true)
    private Paciente paciente;

    /** Data em que o prontuário foi criado no sistema. */
    @Column(nullable = false)
    private LocalDate dataCriacao;

    /** Observações gerais sobre o paciente (texto livre). */
    @Column(columnDefinition = "TEXT")
    private String observacoesGerais;

    /**
     * Lista de consultas vinculadas a este prontuário.
     * Relacionamento bidirecional com a entidade {@link Consulta}.
     */
    @OneToMany(mappedBy = "prontuario", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Consulta> consultas = new ArrayList<>();

    /**
     * Lista de exames solicitados/realizados neste prontuário.
     * Relacionamento bidirecional com a entidade {@link Exame}.
     */
    @OneToMany(mappedBy = "prontuario", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Exame> exames = new ArrayList<>();

    /**
     * Lista de prescrições médicas registradas neste prontuário.
     * Relacionamento bidirecional com a entidade {@link Prescricao}.
     */
    @OneToMany(mappedBy = "prontuario", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Prescricao> prescricoes = new ArrayList<>();

    /**
     * Histórico de internações do paciente (lista de strings descritivas).
     * Armazenado em tabela auxiliar via {@code @ElementCollection}.
     */
    @ElementCollection
    @CollectionTable(name = "prontuario_internacoes", joinColumns = @JoinColumn(name = "prontuario_id"))
    @Column(name = "descricao_internacao", columnDefinition = "TEXT")
    private List<String> historicoInternacoes = new ArrayList<>();

    /**
     * Construtor para criação de um novo prontuário.
     *
     * @param paciente         paciente associado
     * @param dataCriacao      data de criação do prontuário
     * @param observacoesGerais observações gerais iniciais
     */
    public Prontuario(Paciente paciente, LocalDate dataCriacao, String observacoesGerais) {
        this.paciente = paciente;
        this.dataCriacao = dataCriacao;
        this.observacoesGerais = observacoesGerais;
    }

    // ========== Métodos exigidos pela especificação ==========

    /**
     * Adiciona uma nova consulta ao prontuário.
     *
     * @param consulta consulta a ser vinculada
     */
    public void adicionarConsulta(Consulta consulta) {
        consultas.add(consulta);
        consulta.setProntuario(this);
    }

    /**
     * Vincula o resultado de um exame ao prontuário.
     *
     * @param exame exame a ser adicionado
     */
    public void vincularExame(Exame exame) {
        exames.add(exame);
        exame.setProntuario(this);
    }

    /**
     * Remove um exame do prontuário.
     *
     * @param exame exame a ser removido
     */
    public void removeExame(Exame exame) {
        exames.remove(exame);
        exame.setProntuario(null);
    }

    /**
     * Adiciona uma prescrição médica ao prontuário.
     *
     * @param prescricao prescrição a ser adicionada
     */
    public void addPrescricao(Prescricao prescricao) {
        prescricoes.add(prescricao);
        prescricao.setProntuario(this);
    }

    /**
     * Remove uma prescrição do prontuário.
     *
     * @param prescricao prescrição a ser removida
     */
    public void removePrescricao(Prescricao prescricao) {
        prescricoes.remove(prescricao);
        prescricao.setProntuario(null);
    }

    /**
     * Adiciona um registro de internação ao histórico.
     *
     * @param descricao descrição da internação
     */
    public void adicionarInternacao(String descricao) {
        historicoInternacoes.add(descricao);
    }

    /**
     * Retorna as prescrições ativas do prontuário.
     *
     * <p>Uma prescrição é considerada ativa quando não possui data de término
     * (uso contínuo) ou quando a data de término ainda não passou
     * (ver {@link Prescricao#isAtiva()}).</p>
     *
     * @return nova lista com as prescrições ativas, da mais recente para a mais antiga
     */
    public List<Prescricao> listarPrescricoesAtivas() {
        return prescricoes.stream()
                .filter(Prescricao::isAtiva)
                .sorted(Comparator.comparing(Prescricao::getDataPrescricao).reversed())
                .collect(Collectors.toList());
    }


    /**
     * Gera o resumo integral do prontuário em texto, sem qualquer dependência de interface gráfica.
     *
     * <p>O resumo contém: dados de identificação (nome, CPF, cartão do SUS, idade calculada,
     * data de nascimento, data de entrada), dados do prontuário, consultas, exames,
     * prescrições ativas, histórico de vacinação, eventos sentinela e internações.</p>
     *
     * <p>Vacinas e eventos sentinela pertencem ao {@link Paciente} (e não ao prontuário),
     * por isso são recebidos por parâmetro — normalmente fornecidos pelo
     * {@code ProntuarioService}.</p>
     *
     * @param vacinas lista de vacinas aplicadas no paciente (aceita {@code null} ou vazia)
     * @param eventos lista de eventos sentinela do paciente (aceita {@code null} ou vazia)
     * @return string formatada com o resumo completo do prontuário
     */
    public String gerarResumo(List<Vacina> vacinas, List<EventoSentinela> eventos) {
        List<Vacina> listaVacinas = vacinas != null ? vacinas : List.of();
        List<EventoSentinela> listaEventos = eventos != null ? eventos : List.of();
        List<Prescricao> prescricoesAtivas = listarPrescricoesAtivas();

        StringBuilder resumo = new StringBuilder();
        resumo.append("=== RESUMO INTEGRAL DO PRONTUÁRIO ===\n\n");

        resumo.append("--- Identificação ---\n");
        resumo.append("Paciente: ").append(paciente.getNomeCompleto()).append("\n");
        resumo.append("Idade: ").append(paciente.calcularIdade()).append(" anos")
                .append(" (nascimento em ").append(formatar(paciente.getDataNascimento())).append(")\n");
        resumo.append("CPF: ").append(paciente.getCpf()).append("\n");
        resumo.append("Cartão SUS: ").append(paciente.getCartaoSUS()).append("\n");
        resumo.append("Data de Entrada: ").append(formatar(paciente.getDataEntrada())).append("\n");
        resumo.append("Situação: ").append(Boolean.TRUE.equals(paciente.getAtivo()) ? "Ativa" : "Inativa").append("\n");
        resumo.append("Prontuário criado em: ").append(formatar(dataCriacao)).append("\n");
        resumo.append("Observações: ").append(observacoesGerais != null && !observacoesGerais.isBlank()
                ? observacoesGerais : "Nenhuma").append("\n\n");

        resumo.append("--- Consultas (").append(consultas.size()).append(") ---\n");
        for (Consulta c : consultas) {
            resumo.append("  • ").append(formatar(c.getData())).append(" - ")
                    .append(c.getTipoConsulta()).append(" - Dr(a). ")
                    .append(c.getResponsavelSaude().getNomeCompleto()).append("\n");
        }

        resumo.append("\n--- Exames (").append(exames.size()).append(") ---\n");
        for (Exame ex : exames) {
            resumo.append("  • ").append(formatar(ex.getDataExame())).append(" - ")
                    .append(ex.getNomeExame()).append(" → ")
                    .append(ex.getResultado() != null ? ex.getResultado() : "Aguardando resultado").append("\n");
        }

        resumo.append("\n--- Prescrições Ativas (").append(prescricoesAtivas.size()).append(") ---\n");
        for (Prescricao p : prescricoesAtivas) {
            resumo.append("  • ").append(p.getMedicamento()).append(" - ").append(p.getDosagem());
            if (p.getInstrucoes() != null && !p.getInstrucoes().isBlank()) {
                resumo.append(" - ").append(p.getInstrucoes());
            }
            resumo.append(" (prescrita em ").append(formatar(p.getDataPrescricao())).append(")\n");
        }

        resumo.append("\n--- Histórico de Vacinação (").append(listaVacinas.size()).append(") ---\n");
        for (Vacina v : listaVacinas) {
            resumo.append("  • ").append(formatar(v.getDataAplicacao())).append(" - ").append(v.getNomeVacina());
            if (v.getDosagem() != null && !v.getDosagem().isBlank()) {
                resumo.append(" (").append(v.getDosagem()).append(")");
            }
            if (v.getFabricante() != null && !v.getFabricante().isBlank()) {
                resumo.append(" - Fabricante: ").append(v.getFabricante());
            }
            if (v.getLote() != null && !v.getLote().isBlank()) {
                resumo.append(" - Lote: ").append(v.getLote());
            }
            if (v.getResponsavelAplicacao() != null && !v.getResponsavelAplicacao().isBlank()) {
                resumo.append(" - Aplicada por: ").append(v.getResponsavelAplicacao());
            }
            resumo.append("\n");
        }

        resumo.append("\n--- Eventos Sentinela (").append(listaEventos.size()).append(") ---\n");
        for (EventoSentinela e : listaEventos) {
            resumo.append("  • ").append(formatar(e.getDataEvento())).append(" - ")
                    .append(e.getEventosOcorridos().name().replace('_', ' ')).append(": ")
                    .append(e.getDescricao()).append("\n");
        }

        resumo.append("\n--- Internações (").append(historicoInternacoes.size()).append(") ---\n");
        for (String internacao : historicoInternacoes) {
            resumo.append("  • ").append(internacao).append("\n");
        }

        return resumo.toString();
    }

    /** Formata uma data no padrão brasileiro; retorna "-" se for nula. */
    private static String formatar(LocalDate data) {
        return data != null ? data.format(FORMATO_DATA) : "-";
    }

    /**
     * Busca consultas do prontuário filtradas por data.
     *
     * @param data data a ser filtrada
     * @return lista de consultas na data especificada
     */
    public List<Consulta> buscarConsultasPorData(LocalDate data) {
        return consultas.stream()
                .filter(c -> c.getData().equals(data))
                .collect(Collectors.toList());
    }

    /**
     * Busca consultas do prontuário filtradas por profissional responsável.
     *
     * @param nomeProfissional nome do profissional
     * @return lista de consultas do profissional especificado
     */
    public List<Consulta> buscarConsultasPorProfissional(String nomeProfissional) {
        return consultas.stream()
                .filter(c -> c.getResponsavelSaude().getNomeCompleto()
                        .toLowerCase().contains(nomeProfissional.toLowerCase()))
                .collect(Collectors.toList());
    }
}