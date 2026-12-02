package com.ProjetoExtensao.Projeto.view;

import com.ProjetoExtensao.Projeto.infra.Cores;
import com.ProjetoExtensao.Projeto.infra.IconManager;
import com.ProjetoExtensao.Projeto.infra.PanelsFactory;
import com.ProjetoExtensao.Projeto.servicos.IndicadoresService;
import com.ProjetoExtensao.Projeto.servicos.NavigationService;
import jakarta.annotation.PostConstruct;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import com.ProjetoExtensao.Projeto.infra.TratadorErros;
import com.ProjetoExtensao.Projeto.servicos.IndicadoresDTO;

/**
 * Tela Geral (Dashboard Administrativo).
 *
 * Tela principal do sistema após o login, fornecendo acesso a todos os módulos
 * como Pacientes, Consultas, Prontuários, Eventos Sentinelas, etc.
 *
 * @author José, Alisson, Esdras, Vini, Arthur
 * @version 2.0
 */
@org.springframework.stereotype.Component
@NoArgsConstructor
public class TelaGeral extends JFrame {
    @Autowired
    private PanelsFactory panelsFactory;
    @Autowired
    private IconManager iconManager;
    @Autowired
    private NavigationService navigationService;
    @Autowired
    private IndicadoresService indicadoresService;

    private JLabel lblResidentesAtivas;
    private JLabel lblConsultasHoje;
    private JLabel lblCoberturaVacinal;
    private JLabel lblEventosMes;


    @PostConstruct
    private void initUI() {
        setTitle("Recanto do Sagrado Coração - Painel Administrativo");
        setSize(900, 700);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setMinimumSize(new Dimension(800, 600));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        getContentPane().setBackground(Cores.COR_FUNDO_ESCURO);

        add(panelsFactory.getHeaderPanel(), BorderLayout.NORTH);
        add(panelsFactory.getFooterPanel(), BorderLayout.SOUTH);
        add(createMainPanel(), BorderLayout.CENTER);
    }

    private JPanel createMainPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(20, 20));
        mainPanel.setBackground(Cores.COR_FUNDO_CLARO);
        mainPanel.setBorder(new EmptyBorder(20, 40, 20, 40));

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);

        JLabel titleLabel = new JLabel("Painel Administrativo");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setForeground(Cores.COR_LETRA_PAINEL);
        titleLabel.setBorder(new EmptyBorder(0, 0, 20, 0));

        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 20, 0));
        statsPanel.setOpaque(false);
        statsPanel.setBorder(new EmptyBorder(0, 0, 10, 0));

        lblResidentesAtivas = new JLabel("-");
        lblConsultasHoje    = new JLabel("-");
        lblCoberturaVacinal = new JLabel("-");
        lblEventosMes       = new JLabel("-");

        statsPanel.add(criarCartao("Residentes ativas",  lblResidentesAtivas, Cores.COR_RODAPE));
        statsPanel.add(criarCartao("Consultas de hoje",  lblConsultasHoje,    Cores.COR_AZUL_INFO));
        statsPanel.add(criarCartao("Cobertura vacinal",  lblCoberturaVacinal, Cores.COR_VERDE_ENFERMARIA));
        statsPanel.add(criarCartao("Eventos no mês",     lblEventosMes,       Cores.COR_VERMELHO_IDOSAS));

        topPanel.add(titleLabel, BorderLayout.NORTH);
        topPanel.add(statsPanel, BorderLayout.CENTER);

        mainPanel.add(topPanel, BorderLayout.NORTH);

        JPanel gridPanel = new JPanel(new GridLayout(2, 4, 20, 20));
        gridPanel.setOpaque(false);

        // Botão Pacientes
        JButton btnPacientes = createDashboardButton("Pacientes", "pacientes.png");
        btnPacientes.addActionListener(e -> {
            navigationService.abrirTelaPacientes();
            dispose();
        });

        // Botão Consultas
        JButton btnConsultas = createDashboardButton("Consultas", "consultas.png");
        btnConsultas.addActionListener(e -> {
            navigationService.abrirTelaConsultas();
            dispose();
        });

        // Botão Eventos Sentinelas
        JButton btnEventos = createDashboardButton("Eventos Sentinelas", "eventos.png");
        btnEventos.addActionListener(e -> {
            navigationService.abrirTelaEventosSentinelas();
            dispose();
        });

        // Botão Família (Em desenvolvimento)
        JButton btnFamilia = createDashboardButton("Família", "familia.png");
        btnFamilia.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, "Módulo de Família em desenvolvimento.", "Informação", JOptionPane.INFORMATION_MESSAGE);
        });

        // Botão Documentos (Em desenvolvimento)
        JButton btnDocumentos = createDashboardButton("Documentos", "documentos.png");
        btnDocumentos.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, "Módulo de Documentos em desenvolvimento.", "Informação", JOptionPane.INFORMATION_MESSAGE);
        });

        gridPanel.add(btnPacientes);
        gridPanel.add(btnFamilia);
        gridPanel.add(btnDocumentos);
        gridPanel.add(btnEventos);
        
        JButton btnProntuarios = createDashboardButton("Prontuários", "prontuarios.png");
        btnProntuarios.addActionListener(e -> {
            navigationService.abrirTelaProntuarios();
            dispose();
        });
        gridPanel.add(btnProntuarios);

        gridPanel.add(btnConsultas);

        // Botão Vacinas
        JButton btnVacinas = createDashboardButton("Vacinas", "vacinas.png");
        btnVacinas.addActionListener(e -> {
            navigationService.abrirTelaVacinas();
            dispose();
        });
        gridPanel.add(btnVacinas);

        // Botão Relatórios
        JButton btnRelatorios = createDashboardButton("Relatórios", "relatorios.png");
        btnRelatorios.addActionListener(e -> {
            navigationService.abrirTelaRelatorios();
            dispose();
        });
        gridPanel.add(btnRelatorios);

        mainPanel.add(gridPanel, BorderLayout.CENTER);

        return mainPanel;
    }

    /** Cria um cartão de indicador com título e valor em destaque. */
    private JPanel criarCartao(String titulo, JLabel valor, Color cor) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 6, 0, 0, cor),
                new EmptyBorder(15, 20, 15, 20)));

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(new Font("Arial", Font.PLAIN, 15));
        lblTitulo.setForeground(Cores.COR_LETRA_PAINEL);

        valor.setFont(new Font("Arial", Font.BOLD, 32));
        valor.setForeground(cor);

        card.add(lblTitulo, BorderLayout.NORTH);
        card.add(valor, BorderLayout.CENTER);
        return card;
    }

    /** Recalcula e exibe os indicadores. Chamado sempre que o painel é aberto. */
    public void atualizarIndicadores() {
        try {
            IndicadoresDTO ind = indicadoresService.calcularIndicadores();
            lblResidentesAtivas.setText(String.valueOf(ind.residentesAtivas()));
            lblConsultasHoje.setText(String.valueOf(ind.consultasHoje()));
            lblCoberturaVacinal.setText(String.format("%.1f%%", ind.coberturaVacinal()));
            lblEventosMes.setText(String.valueOf(ind.eventosNoMes()));
        } catch (Exception ex) {
            TratadorErros.mostrarErro(this, "carregar os indicadores", ex);
        }
    }

    private JButton createDashboardButton(String text, String iconName) {
        ImageIcon icon = iconManager.createScaledIcon("/images/" + iconName, 48, 48);

        JButton button = new JButton(text, icon);
        button.setVerticalTextPosition(SwingConstants.BOTTOM);
        button.setHorizontalTextPosition(SwingConstants.CENTER);
        button.setFont(new Font("Arial", Font.PLAIN, 14));
        button.setForeground(Cores.COR_LETRA_PAINEL);
        button.setBackground(Color.WHITE);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(true);
        button.setBorder(BorderFactory.createLineBorder(new Color(0xDDDDDD)));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Efeito de hover moderno
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(Cores.COR_FUNDO_CLARO);
                button.setBorder(BorderFactory.createLineBorder(Cores.COR_RODAPE));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(Color.WHITE);
                button.setBorder(BorderFactory.createLineBorder(new Color(0xDDDDDD)));
            }
        });

        return button;
    }
}
