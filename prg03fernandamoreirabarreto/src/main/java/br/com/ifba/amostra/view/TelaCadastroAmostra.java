package br.com.ifba.amostra.view;

// Contrato do Controller: a tela só conhece a interface, nunca o Service nem o banco
import br.com.ifba.amostra.controller.AmostraIController;
// Amostra devolvida depois do cadastro
import br.com.ifba.amostra.entity.Amostra;
// Exames mostrados na lista
import br.com.ifba.amostra.entity.Exame;
// Pacientes mostrados no combo
import br.com.ifba.amostra.entity.Paciente;
// Exceção de regra de negócio lançada pelo Service
import br.com.ifba.infrastructure.exception.NegocioException;
// Quem está cadastrando (o atendente logado)
import br.com.ifba.usuario.entity.Usuario;
// Implementação de lista
import java.util.ArrayList;
// Tipo lista
import java.util.List;
// Janela de aviso
import javax.swing.JOptionPane;

// Tela de Cadastro de Amostra (RF01, RF02 e RF03).
// As regras ficam no Service: a tela só junta os dados e mostra a resposta
public class TelaCadastroAmostra extends javax.swing.JFrame {

    // Controller e usuário recebidos pelo construtor, entregues pelo menu principal
    private final AmostraIController controller;
    private final Usuario usuarioLogado;

    // Os objetos que estão aparecendo no combo e na lista, na mesma ordem:
    // a posição 0 do combo é o item 0 desta lista, e assim por diante
    private List<Paciente> pacientes = new ArrayList<>();
    private List<Exame> exames = new ArrayList<>();

    // Amostra que está sendo editada, ou null quando é um cadastro novo
    private final Amostra amostraEmEdicao;

    // Abre a tela para cadastrar uma amostra nova
    public TelaCadastroAmostra(AmostraIController controller, Usuario usuarioLogado) {
        this(controller, usuarioLogado, null);
    }

    // Abre a tela para editar a amostra recebida (com null, é um cadastro novo)
    public TelaCadastroAmostra(AmostraIController controller, Usuario usuarioLogado,
            Amostra amostraEmEdicao) {
        this.controller = controller;
        this.usuarioLogado = usuarioLogado;
        this.amostraEmEdicao = amostraEmEdicao;
        initComponents();
        carregarOpcoes();
        limparCampos();
        if (amostraEmEdicao != null) {
            preencherParaEdicao();
        }
        setLocationRelativeTo(null); // abre no centro da tela
    }

    // Busca no banco os pacientes e os exames e mostra os nomes
    private void carregarOpcoes() {
        try {
            pacientes = controller.listarPacientes();
            exames = controller.listarExames();
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(this,
                    "Não foi possível carregar pacientes e exames: " + e.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
        cmbPaciente.removeAllItems();
        for (Paciente paciente : pacientes) {
            // O CPF ajuda a diferenciar pacientes com o mesmo nome
            cmbPaciente.addItem(paciente.getNome() + " - CPF " + paciente.getCpf());
        }
        lstExames.setListData(exames.stream().map(Exame::getNome).toArray(String[]::new));
    }

    // Deixa a tela pronta para uma nova amostra, sem nada escolhido
    private void limparCampos() {
        cmbTipo.setSelectedItem("");
        cmbPaciente.setSelectedIndex(-1); // -1 = nenhum
        lstExames.clearSelection();
    }

    // Troca os textos da tela e mostra os dados atuais da amostra
    private void preencherParaEdicao() {
        setTitle("Editar Amostra");
        lblTitulo.setText("Editar Amostra " + amostraEmEdicao.getId());
        btnCadastrar.setText("Salvar");
        cmbTipo.setSelectedItem(amostraEmEdicao.getTipo());

        // Procura o paciente pelo id: a posição dele na lista é a mesma do combo
        for (int posicao = 0; posicao < pacientes.size(); posicao++) {
            if (pacientes.get(posicao).getId().equals(amostraEmEdicao.getPaciente().getId())) {
                cmbPaciente.setSelectedIndex(posicao);
            }
        }
        try {
            // Deixa marcados os exames que já foram pedidos
            List<Exame> pedidos = controller.listarExamesDaAmostra(amostraEmEdicao.getId());
            for (int posicao = 0; posicao < exames.size(); posicao++) {
                if (pedidos.contains(exames.get(posicao))) {
                    lstExames.addSelectionInterval(posicao, posicao);
                }
            }
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(this,
                    "Não foi possível carregar os exames da amostra: " + e.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Paciente escolhido, ou null se nenhum foi (o Service avisa)
    private Paciente pacienteEscolhido() {
        int posicao = cmbPaciente.getSelectedIndex();
        return posicao == -1 ? null : pacientes.get(posicao);
    }

    // Exames marcados na lista; vem vazia se nenhum foi (o Service avisa)
    private List<Exame> examesEscolhidos() {
        List<Exame> escolhidos = new ArrayList<>();
        for (int posicao : lstExames.getSelectedIndices()) {
            escolhidos.add(exames.get(posicao));
        }
        return escolhidos;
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
        lblTipo = new javax.swing.JLabel();
        cmbTipo = new javax.swing.JComboBox<>();
        lblPaciente = new javax.swing.JLabel();
        cmbPaciente = new javax.swing.JComboBox<>();
        lblExames = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        lstExames = new javax.swing.JList<>();
        lblDica = new javax.swing.JLabel();
        btnCadastrar = new javax.swing.JButton();
        btnFechar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Cadastro de Amostra");

        lblTitulo.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        lblTitulo.setText("Cadastro de Amostra");

        lblTipo.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        lblTipo.setText("Tipo da amostra:");

        cmbTipo.setEditable(true);
        cmbTipo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Sangue", "Urina", "Fezes", "Saliva", "Tecido" }));

        lblPaciente.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        lblPaciente.setText("Paciente:");

        lblExames.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        lblExames.setText("Exames:");

        jScrollPane1.setViewportView(lstExames);

        lblDica.setFont(new java.awt.Font("Arial", 0, 11)); // NOI18N
        lblDica.setForeground(new java.awt.Color(102, 102, 102));
        lblDica.setText("Para escolher mais de um exame, segure a tecla Ctrl e clique.");

        btnCadastrar.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        btnCadastrar.setText("Cadastrar");
        btnCadastrar.addActionListener(this::btnCadastrarActionPerformed);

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
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblTipo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblPaciente, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblExames, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(20, 20, 20)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(cmbTipo, javax.swing.GroupLayout.DEFAULT_SIZE, 320, Short.MAX_VALUE)
                            .addComponent(cmbPaciente, javax.swing.GroupLayout.DEFAULT_SIZE, 320, Short.MAX_VALUE)
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 320, Short.MAX_VALUE)
                            .addComponent(lblDica, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(btnCadastrar, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(15, 15, 15)
                                .addComponent(btnFechar, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                .addGap(30, 30, 30))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(25, 25, 25)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTipo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbTipo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(15, 15, 15)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblPaciente, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbPaciente, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(15, 15, 15)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblExames, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 130, Short.MAX_VALUE))
                .addGap(5, 5, 5)
                .addComponent(lblDica, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(25, 25, 25)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnCadastrar, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnFechar, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(25, 25, 25))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnCadastrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCadastrarActionPerformed
        String tipo = cmbTipo.getEditor().getItem().toString();
        try {
            if (amostraEmEdicao != null) {
                controller.editar(amostraEmEdicao.getId(), tipo, pacienteEscolhido(),
                        examesEscolhidos(), usuarioLogado);
                JOptionPane.showMessageDialog(this, "Amostra alterada com sucesso!",
                        "Edição", JOptionPane.INFORMATION_MESSAGE);
                dispose(); // volta ao painel, que se atualiza sozinho
                return;
            }
            Amostra amostra = controller.cadastrar(tipo,
                    pacienteEscolhido(), examesEscolhidos(), usuarioLogado);
            JOptionPane.showMessageDialog(this,
                    "Amostra " + amostra.getId() + " cadastrada com sucesso!\nStatus: "
                    + amostra.getStatus().getDescricao(),
                    "Cadastro", JOptionPane.INFORMATION_MESSAGE);
            limparCampos();
        } catch (NegocioException e) {
            // Regra não atendida: mostra o motivo e mantém o que já foi preenchido
            JOptionPane.showMessageDialog(this, e.getMessage(),
                    "Atenção", JOptionPane.WARNING_MESSAGE);
        } catch (RuntimeException e) {
            // Qualquer outra falha (banco fora do ar, por exemplo)
            JOptionPane.showMessageDialog(this,
                    "Não foi possível salvar a amostra: " + e.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnCadastrarActionPerformed

    private void btnFecharActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFecharActionPerformed
        dispose();
    }//GEN-LAST:event_btnFecharActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCadastrar;
    private javax.swing.JButton btnFechar;
    private javax.swing.JComboBox<String> cmbPaciente;
    private javax.swing.JComboBox<String> cmbTipo;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblDica;
    private javax.swing.JLabel lblExames;
    private javax.swing.JLabel lblPaciente;
    private javax.swing.JLabel lblTipo;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JList<String> lstExames;
    // End of variables declaration//GEN-END:variables
}
