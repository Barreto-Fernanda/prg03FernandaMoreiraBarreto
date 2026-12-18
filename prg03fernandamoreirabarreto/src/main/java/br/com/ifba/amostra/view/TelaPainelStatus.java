package br.com.ifba.amostra.view;

// Contrato do Controller: a tela só conhece a interface, nunca o Service nem o banco
import br.com.ifba.amostra.controller.AmostraIController;
// Amostras mostradas na tabela
import br.com.ifba.amostra.entity.Amostra;
// Laudo da amostra, quando já foi emitido
import br.com.ifba.laudo.entity.Laudo;
// Status usados no filtro
import br.com.ifba.amostra.enums.StatusAmostra;
// Exceção de regra de negócio lançada pelo Service
import br.com.ifba.infrastructure.exception.NegocioException;
// Quem está usando o painel (o técnico logado)
import br.com.ifba.usuario.entity.Usuario;
// Implementação de lista
import java.util.ArrayList;
// Tipo lista
import java.util.List;
// "Caixa" que pode vir vazia, usada na busca do laudo
import java.util.Optional;
// Janela de aviso e de confirmação
import javax.swing.JOptionPane;
// Opções de seleção da tabela (aqui, uma linha por vez)
import javax.swing.ListSelectionModel;
// Modelo da tabela: é nele que as linhas entram e saem
import javax.swing.table.DefaultTableModel;
// Tela de emissão e leitura do laudo
import br.com.ifba.laudo.view.TelaEmissaoLaudo;

// Painel de Status (RF04, RF05, RF06 e RF10): lista as amostras, avança e rejeita.
// As regras ficam no Service: a tela só pede e mostra a resposta
public class TelaPainelStatus extends javax.swing.JFrame {

    // Controller e usuário recebidos pelo construtor, entregues pelo menu principal
    private final AmostraIController controller;
    private final Usuario usuarioLogado;

    // Amostras que estão na tabela, na mesma ordem das linhas
    private List<Amostra> amostrasExibidas = new ArrayList<>();

    public TelaPainelStatus(AmostraIController controller, Usuario usuarioLogado) {
        this.controller = controller;
        this.usuarioLogado = usuarioLogado;
        initComponents();
        tblAmostras.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblAmostras.setRowHeight(24);
        // Larguras iniciais: número estreito, paciente mais largo
        tblAmostras.getColumnModel().getColumn(0).setPreferredWidth(50);
        tblAmostras.getColumnModel().getColumn(2).setPreferredWidth(200);
        carregarTabela();
        setLocationRelativeTo(null); // abre no centro da tela
    }

    // RF10: busca no banco as amostras do filtro escolhido e mostra na tabela
    private void carregarTabela() {
        try {
            amostrasExibidas = controller.listarPorStatus(statusDoFiltro());
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(this,
                    "Não foi possível carregar as amostras: " + e.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
            return; // mantém na tela o que já estava
        }
        DefaultTableModel modelo = (DefaultTableModel) tblAmostras.getModel();
        modelo.setRowCount(0); // apaga as linhas antigas
        for (Amostra amostra : amostrasExibidas) {
            Usuario atendente = amostra.getAtendente();
            modelo.addRow(new Object[]{
                amostra.getId(), amostra.getTipo(), amostra.getPaciente().getNome(),
                amostra.getStatus().getDescricao(),
                atendente == null ? "" : atendente.getNome()
            });
        }
        lblTotal.setText(amostrasExibidas.size() + " amostra(s)");
    }

    // O combo tem "Todas" na posição 0 e depois os status, na mesma ordem do enum.
    // null = sem filtro
    private StatusAmostra statusDoFiltro() {
        int posicao = cmbFiltro.getSelectedIndex();
        return posicao <= 0 ? null : StatusAmostra.values()[posicao - 1];
    }

    // Amostra da linha escolhida; se não houver, avisa e devolve null
    private Amostra amostraSelecionada() {
        int linha = tblAmostras.getSelectedRow();
        if (linha == -1) {
            JOptionPane.showMessageDialog(this, "Selecione uma amostra na tabela.",
                    "Atenção", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return amostrasExibidas.get(linha);
    }

    // Recarrega a tabela e deixa a mesma amostra marcada, se ela ainda aparecer no filtro
    private void recarregarMantendo(Long amostraId) {
        carregarTabela();
        for (int linha = 0; linha < amostrasExibidas.size(); linha++) {
            if (amostrasExibidas.get(linha).getId().equals(amostraId)) {
                tblAmostras.setRowSelectionInterval(linha, linha);
                return;
            }
        }
    }

    // Executa a mudança de status e trata os erros num lugar só.
    // Runnable é "um trecho de código para rodar": o avanço ou a rejeição
    private void executar(Amostra amostra, Runnable mudanca) {
        try {
            mudanca.run();
        } catch (NegocioException e) {
            // Mudança não permitida: mostra o motivo (RF06)
            JOptionPane.showMessageDialog(this, e.getMessage(),
                    "Atenção", JOptionPane.WARNING_MESSAGE);
        } catch (RuntimeException e) {
            // Qualquer outra falha (banco fora do ar, por exemplo)
            JOptionPane.showMessageDialog(this,
                    "Não foi possível mudar o status: " + e.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
        recarregarMantendo(amostra.getId());
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblTitulo = new javax.swing.JLabel();
        lblFiltro = new javax.swing.JLabel();
        cmbFiltro = new javax.swing.JComboBox<>();
        btnAtualizar = new javax.swing.JButton();
        lblTotal = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblAmostras = new javax.swing.JTable();
        btnAvancar = new javax.swing.JButton();
        btnRejeitar = new javax.swing.JButton();
        btnEditar = new javax.swing.JButton();
        btnHistorico = new javax.swing.JButton();
        btnEmitirLaudo = new javax.swing.JButton();
        btnFechar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Painel de Status");

        lblTitulo.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        lblTitulo.setText("Painel de Status");

        lblFiltro.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        lblFiltro.setText("Mostrar:");

        cmbFiltro.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Todas", "Recebida", "Em Análise", "Análise Concluída", "Laudo Liberado", "Rejeitada" }));
        cmbFiltro.addActionListener(this::cmbFiltroActionPerformed);

        btnAtualizar.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        btnAtualizar.setText("Atualizar");
        btnAtualizar.addActionListener(this::btnAtualizarActionPerformed);

        lblTotal.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        lblTotal.setText("0 amostra(s)");

        tblAmostras.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Nº", "Tipo", "Paciente", "Status", "Registrada por"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(tblAmostras);

        btnAvancar.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        btnAvancar.setText("Avançar Status");
        btnAvancar.addActionListener(this::btnAvancarActionPerformed);

        btnRejeitar.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        btnRejeitar.setText("Rejeitar");
        btnRejeitar.addActionListener(this::btnRejeitarActionPerformed);

        btnEditar.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        btnEditar.setText("Editar");
        btnEditar.addActionListener(this::btnEditarActionPerformed);

        btnHistorico.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        btnHistorico.setText("Ver Histórico");
        btnHistorico.addActionListener(this::btnHistoricoActionPerformed);

        btnEmitirLaudo.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        btnEmitirLaudo.setText("Emitir/Ver Laudo");
        btnEmitirLaudo.addActionListener(this::btnEmitirLaudoActionPerformed);

        btnFechar.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        btnFechar.setText("Fechar");
        btnFechar.addActionListener(this::btnFecharActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblFiltro, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(cmbFiltro, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(btnAtualizar, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(20, 20, 20)
                        .addComponent(lblTotal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 840, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnAvancar, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addComponent(btnRejeitar, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addComponent(btnEditar, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addComponent(btnHistorico, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addComponent(btnEmitirLaudo, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(btnFechar, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(30, 30, 30))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblFiltro, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbFiltro, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnAtualizar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblTotal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(15, 15, 15)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 300, Short.MAX_VALUE)
                .addGap(20, 20, 20)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnAvancar, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnRejeitar, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnEditar, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnHistorico, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnEmitirLaudo, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnFechar, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(25, 25, 25))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void cmbFiltroActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbFiltroActionPerformed
        carregarTabela();
    }//GEN-LAST:event_cmbFiltroActionPerformed

    private void btnAtualizarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAtualizarActionPerformed
        carregarTabela();
    }//GEN-LAST:event_btnAtualizarActionPerformed

    private void btnAvancarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAvancarActionPerformed
        Amostra amostra = amostraSelecionada();
        if (amostra != null) {
            executar(amostra, () -> controller.avancarStatus(amostra.getId(), usuarioLogado));
        }
    }//GEN-LAST:event_btnAvancarActionPerformed

    private void btnRejeitarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRejeitarActionPerformed
        Amostra amostra = amostraSelecionada();
        if (amostra == null) {
            return;
        }
        // A rejeição não tem volta, então pergunta antes
        int opcao = JOptionPane.showConfirmDialog(this,
                "Rejeitar a amostra " + amostra.getId() + "? Esta ação não pode ser desfeita.",
                "Confirmar rejeição", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (opcao == JOptionPane.YES_OPTION) {
            executar(amostra, () -> controller.rejeitar(amostra.getId(), usuarioLogado));
        }
    }//GEN-LAST:event_btnRejeitarActionPerformed

    private void btnEditarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditarActionPerformed
        Amostra amostra = amostraSelecionada();
        if (amostra == null) {
            return;
        }
        // Aviso de CONVENIÊNCIA: evita preencher uma edição que seria recusada.
        // Quem garante a regra é o Service
        if (amostra.getStatus() != StatusAmostra.RECEBIDA) {
            JOptionPane.showMessageDialog(this,
                    "Só é possível editar uma amostra \"Recebida\". Status atual: "
                    + amostra.getStatus().getDescricao() + ".",
                    "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }
        // A mesma tela do cadastro, aberta já com os dados desta amostra
        TelaCadastroAmostra tela = new TelaCadastroAmostra(controller, usuarioLogado, amostra);
        // Quando a tela fechar, atualiza a tabela com os dados novos
        tela.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                recarregarMantendo(amostra.getId());
            }
        });
        tela.setVisible(true);
    }//GEN-LAST:event_btnEditarActionPerformed

    private void btnHistoricoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHistoricoActionPerformed
        Amostra amostra = amostraSelecionada();
        if (amostra != null) {
            new TelaHistorico(controller, amostra).setVisible(true);
        }
    }//GEN-LAST:event_btnHistoricoActionPerformed

    private void btnEmitirLaudoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEmitirLaudoActionPerformed
        Amostra amostra = amostraSelecionada();
        if (amostra == null) {
            return;
        }
        try {
            // Se o laudo já existe, abre só para leitura
            Optional<Laudo> laudo = controller.buscarLaudo(amostra.getId());
            if (laudo.isPresent()) {
                new TelaEmissaoLaudo(amostra, laudo.get()).setVisible(true);
                return;
            }
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(this,
                    "Não foi possível buscar o laudo: " + e.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }
        // Aviso de CONVENIÊNCIA: evita escrever um laudo que seria recusado.
        // Quem garante a regra é o Service (RF09)
        if (amostra.getStatus() != StatusAmostra.ANALISE_CONCLUIDA) {
            JOptionPane.showMessageDialog(this,
                    "O laudo só pode ser emitido com a análise concluída. Status atual: "
                    + amostra.getStatus().getDescricao() + ".",
                    "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }
        TelaEmissaoLaudo tela = new TelaEmissaoLaudo(controller, amostra, usuarioLogado);
        // Quando a tela do laudo fechar, atualiza a tabela com o novo status
        tela.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                recarregarMantendo(amostra.getId());
            }
        });
        tela.setVisible(true);
    }//GEN-LAST:event_btnEmitirLaudoActionPerformed

    private void btnFecharActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFecharActionPerformed
        dispose();
    }//GEN-LAST:event_btnFecharActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAtualizar;
    private javax.swing.JButton btnAvancar;
    private javax.swing.JButton btnEmitirLaudo;
    private javax.swing.JButton btnFechar;
    private javax.swing.JButton btnHistorico;
    private javax.swing.JButton btnRejeitar;
    private javax.swing.JButton btnEditar;
    private javax.swing.JComboBox<String> cmbFiltro;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblFiltro;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblTotal;
    private javax.swing.JTable tblAmostras;
    // End of variables declaration//GEN-END:variables
}
