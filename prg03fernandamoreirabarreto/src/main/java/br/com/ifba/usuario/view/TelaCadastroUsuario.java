package br.com.ifba.usuario.view;
import javax.swing.JOptionPane;
import br.com.ifba.usuario.validar.ValidadorUsuario;
import br.com.ifba.usuario.entity.Usuario;
// Contrato do Controller: a tela só conhece a interface, nunca o DAO nem o Service
import br.com.ifba.usuario.controller.UsuarioIController;
// Controller de Perfil: lista os perfis para o cadastro de usuário
import br.com.ifba.perfil.controller.PerfilIController;
// Perfil escolhido na caixa de perfis
import br.com.ifba.perfil.entity.Perfil;
// Lista com os perfis, na mesma ordem da caixa
import java.util.ArrayList;
import java.util.List;
// Exceção de regra de negócio lançada pelo Service (CPF inválido, senha curta, palavra proibida)
import br.com.ifba.infrastructure.exception.NegocioException;
import br.com.ifba.usuario.exception.LoginDuplicadoException;
// Anotação do Spring que registra esta tela no contêiner (camada VIEW)
import org.springframework.stereotype.Component;
// Cria a tela só quando alguém pedir (hoje ela é aberta com new, pelo login e pela listagem)
import org.springframework.context.annotation.Lazy;
// Indica ao Spring qual construtor usar, já que esta tela tem dois
import org.springframework.beans.factory.annotation.Autowired;

    @Component
    @Lazy
    public class TelaCadastroUsuario extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(TelaCadastroUsuario.class.getName());

              // Controller que recebe os pedidos da tela: ela só chama controller.save(...)
       private final UsuarioIController controller;

       // Controller que entrega os perfis da caixa de escolha
       private final PerfilIController perfilController;

       // Perfis que estão na caixa, na mesma ordem das opções
       private List<Perfil> perfis = new ArrayList<>();

              // @Autowired no CONSTRUTOR: com dois construtores, o Spring precisa saber qual usar.
       // O outro (com Usuario) só é chamado pela listagem, com new
       @Autowired
       public TelaCadastroUsuario(UsuarioIController controller, PerfilIController perfilController) {
           this.controller = controller;
           this.perfilController = perfilController;
           initComponents();
           carregarPerfis();
       }
       
           // Guarda o usuário que está sendo editado.
    // Fica null quando a tela é usada para cadastrar um usuário novo.
    private Usuario usuarioEmEdicao = null;
    
    // Construtor usado pelo botão Editar da tela de listagem:
    // recebe o repositório e o usuário escolhido, e abre a tela já preenchida
        public TelaCadastroUsuario(UsuarioIController controller, PerfilIController perfilController,
                Usuario usuarioEmEdicao) {
        this.controller = controller;
        this.perfilController = perfilController;
        this.usuarioEmEdicao = usuarioEmEdicao;
        initComponents();   // desenha a tela
        carregarPerfis();   // enche a caixa de perfis
        preencherCampos();  // coloca os dados do usuário nos campos
        setTitle("Editar Usuário");               // muda o título da janela
        btnCadastrar.setText("Salvar alterações"); // muda o texto do botão
    }

    // Busca os perfis no banco e coloca o nome de cada um na caixa, sem nenhum escolhido
    private void carregarPerfis() {
        try {
            perfis = perfilController.listar();
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(this,
                    "Não foi possível carregar os perfis: " + e.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
        cmbPerfil.removeAllItems();
        for (Perfil perfil : perfis) {
            cmbPerfil.addItem(perfil.getNome());
        }
        cmbPerfil.setSelectedIndex(-1); // -1 = nenhum: obriga a escolher
    }

    // Perfil escolhido na caixa, ou null se nenhum foi
    private Perfil perfilEscolhido() {
        int posicao = cmbPerfil.getSelectedIndex();
        return posicao == -1 ? null : perfis.get(posicao);
    }

    // Copia os dados do usuário para os campos da tela
    private void preencherCampos() {
        lblNomeCompleto.setText(usuarioEmEdicao.getNome());
        txtCpf.setText(usuarioEmEdicao.getCpf());
        cmbGenero.setSelectedItem(usuarioEmEdicao.getGenero()); // escolhe o gênero na lista
        lblDataNascimento.setText(usuarioEmEdicao.getDataNascimento());
        txtTelefone.setText(usuarioEmEdicao.getTelefone());
        txtEmail.setText(usuarioEmEdicao.getEmail());
        txtLogin.setText(usuarioEmEdicao.getLogin());
        // Marca na caixa o perfil atual do usuário (compara pelo id)
        for (int posicao = 0; posicao < perfis.size(); posicao++) {
            if (usuarioEmEdicao.getPerfil() != null
                    && perfis.get(posicao).getId().equals(usuarioEmEdicao.getPerfil().getId())) {
                cmbPerfil.setSelectedIndex(posicao);
            }
        }
        // A senha entra nos dois campos para a validação da tela continuar passando.
        // Se quiser trocar a senha, é só digitar outra nos dois.
        txtSenha.setText(usuarioEmEdicao.getSenha());
        txtConfirmarSenha.setText(usuarioEmEdicao.getSenha());
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        txtNome3 = new javax.swing.JTextField();
        Nomecompleto = new javax.swing.JLabel();
        Cpf = new javax.swing.JLabel();
        Genero = new javax.swing.JLabel();
        DatadeNascimento = new javax.swing.JLabel();
        Telefone = new javax.swing.JLabel();
        Email = new javax.swing.JLabel();
        Login = new javax.swing.JLabel();
        Senha = new javax.swing.JLabel();
        ConfirmarSenha = new javax.swing.JLabel();
        lblNomeCompleto = new javax.swing.JTextField();
        txtCpf = new javax.swing.JTextField();
        lblDataNascimento = new javax.swing.JTextField();
        txtTelefone = new javax.swing.JTextField();
        txtEmail = new javax.swing.JTextField();
        txtLogin = new javax.swing.JTextField();
        txtSenha = new javax.swing.JPasswordField();
        txtConfirmarSenha = new javax.swing.JPasswordField();
        btnCadastrar = new javax.swing.JButton();
        btnCancelar = new javax.swing.JButton();
        cmbGenero = new javax.swing.JComboBox<>();
        lblPerfil = new javax.swing.JLabel();
        cmbPerfil = new javax.swing.JComboBox<>();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Tela de Cadastro");
        setBackground(new java.awt.Color(204, 204, 204));
        setFont(new java.awt.Font("Arial", 1, 10)); // NOI18N

        Nomecompleto.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        Nomecompleto.setText("Nome Completo:");

        Cpf.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        Cpf.setText("CPF:");

        Genero.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        Genero.setText("Genero:");

        DatadeNascimento.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        DatadeNascimento.setText("Data de Nascimento:");

        Telefone.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        Telefone.setText("Telefone:");

        Email.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        Email.setText("Email:");

        Login.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        Login.setText("Login:");

        Senha.setFont(new java.awt.Font("Arial", 3, 12)); // NOI18N
        Senha.setText("Senha:");

        ConfirmarSenha.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        ConfirmarSenha.setText("Confirmar Senha:");

        lblNomeCompleto.addActionListener(this::lblNomeCompletoActionPerformed);

        lblDataNascimento.addActionListener(this::lblDataNascimentoActionPerformed);

        btnCadastrar.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        btnCadastrar.setText("Cadastrar");
        btnCadastrar.addActionListener(this::btnCadastrarActionPerformed);

        btnCancelar.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        btnCancelar.setText("Cancelar");
        btnCancelar.addActionListener(this::btnCancelarActionPerformed);

        cmbGenero.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Feminino", "Masculino", "Outro" }));
        cmbGenero.addActionListener(this::cmbGeneroActionPerformed);

        lblPerfil.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        lblPerfil.setText("Perfil:");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(33, 33, 33)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(Nomecompleto)
                            .addComponent(DatadeNascimento)
                            .addComponent(Cpf, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(Genero, javax.swing.GroupLayout.PREFERRED_SIZE, 65, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(Telefone, javax.swing.GroupLayout.PREFERRED_SIZE, 98, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(Email, javax.swing.GroupLayout.PREFERRED_SIZE, 61, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(Login, javax.swing.GroupLayout.PREFERRED_SIZE, 69, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(Senha, javax.swing.GroupLayout.PREFERRED_SIZE, 69, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(ConfirmarSenha)
                            .addComponent(lblPerfil, javax.swing.GroupLayout.PREFERRED_SIZE, 69, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(40, 40, 40))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addComponent(btnCadastrar, javax.swing.GroupLayout.PREFERRED_SIZE, 103, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)))
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lblNomeCompleto)
                    .addComponent(txtCpf)
                    .addComponent(lblDataNascimento)
                    .addComponent(txtTelefone)
                    .addComponent(txtEmail)
                    .addComponent(txtLogin)
                    .addComponent(txtSenha)
                    .addComponent(txtConfirmarSenha)
                    .addComponent(btnCancelar, javax.swing.GroupLayout.PREFERRED_SIZE, 104, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbGenero, javax.swing.GroupLayout.PREFERRED_SIZE, 154, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbPerfil, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(35, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(48, 48, 48)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblNomeCompleto, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(Nomecompleto))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtCpf)
                    .addComponent(Cpf))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(Genero)
                    .addComponent(cmbGenero, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblDataNascimento)
                    .addComponent(DatadeNascimento))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtTelefone)
                    .addComponent(Telefone))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtEmail, javax.swing.GroupLayout.PREFERRED_SIZE, 21, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(Email))
                .addGap(27, 27, 27)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtLogin, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(Login))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtSenha, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(Senha))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtConfirmarSenha, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(ConfirmarSenha))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblPerfil)
                    .addComponent(cmbPerfil, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(48, 48, 48)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnCadastrar, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCancelar, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(70, 70, 70))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnCadastrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCadastrarActionPerformed

            if (!camposValidos()) {
            return; // a mensagem de erro já foi mostrada
        }
        Usuario usuario = montarUsuario();
        salvarComFeedback(usuario);
    }

    // Validações de CONVENIÊNCIA: avisam mais cedo, mas não garantem nada.
    // As regras de negócio (CPF, senha mínima, palavra proibida, login repetido)
    // são decididas pelo Service, que vale para qualquer tela
    private boolean camposValidos() {
        String senha = new String(txtSenha.getPassword());
        String confirmarSenha = new String(txtConfirmarSenha.getPassword());

        if (!ValidadorUsuario.camposPreenchidos(lblNomeCompleto.getText(), txtCpf.getText(),
                lblDataNascimento.getText(), txtTelefone.getText(), txtEmail.getText(),
                txtLogin.getText(), senha, confirmarSenha)) {
            mostrarErro("Preencha todos os campos.");
            return false;
        }
        if (!ValidadorUsuario.senhasCoincidem(senha, confirmarSenha)) {
            mostrarErro("As senhas não coincidem.");
            return false;
        }
        if (perfilEscolhido() == null) {
            mostrarErro("Escolha o perfil do usuário.");
            return false;
        }
        return true;
    }

    // Na edição reaproveita o objeto da listagem, porque ele já carrega o id do banco
    // (é o id que faz o merge atualizar a linha certa em vez de criar outra).
    // No cadastro novo cria um objeto vazio, sem id
    private Usuario montarUsuario() {
        Usuario usuario = estaEditando() ? usuarioEmEdicao : new Usuario();

        usuario.setNome(lblNomeCompleto.getText());
        usuario.setCpf(txtCpf.getText());
        usuario.setGenero(cmbGenero.getSelectedItem().toString());
        usuario.setDataNascimento(lblDataNascimento.getText());
        usuario.setTelefone(txtTelefone.getText());
        usuario.setEmail(txtEmail.getText());
        usuario.setLogin(txtLogin.getText());
        usuario.setSenha(new String(txtSenha.getPassword()));
        usuario.setPerfil(perfilEscolhido());
        return usuario;
    }

    // Grava e avisa o resultado. Cada tipo de erro tem a sua mensagem
    private void salvarComFeedback(Usuario usuario) {
        boolean edicao = estaEditando();
        try {
            gravar(usuario);
            mostrarSucesso(usuario, edicao);
            if (edicao) {
                this.dispose(); // na edição, fecha esta tela e volta para a listagem
            }
        } catch (LoginDuplicadoException e) {
            // Vem antes da NegocioException porque é filha dela: o Java testa os catch de cima
            // para baixo. A tela não fecha, para o usuário corrigir o login
            JOptionPane.showMessageDialog(this, e.getMessage(),
                    "Login já cadastrado", JOptionPane.WARNING_MESSAGE);
            txtLogin.requestFocus();
            txtLogin.selectAll();
        } catch (NegocioException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(),
                    "Dados inválidos", JOptionPane.WARNING_MESSAGE);
        } catch (RuntimeException e) {
            // Vai por último porque aceita todas as anteriores (banco fora do ar, CPF repetido...)
            JOptionPane.showMessageDialog(this,
                    "Não foi possível salvar o usuário: " + e.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
        }

    // Edição usa update; cadastro novo usa save
    private void gravar(Usuario usuario) {
        if (estaEditando()) {
            controller.update(usuario);
        } else {
            controller.save(usuario);
        }
    }

    // usuarioEmEdicao fica null quando a tela é usada para cadastrar
    private boolean estaEditando() {
        return usuarioEmEdicao != null;
    }

    private void mostrarErro(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Erro", JOptionPane.ERROR_MESSAGE);
    }

    private void mostrarSucesso(Usuario usuario, boolean edicao) {
        JOptionPane.showMessageDialog(this,
                "Usuário " + usuario.getNome() + (edicao ? " atualizado" : " cadastrado") + " com sucesso!",
                "Cadastro", JOptionPane.INFORMATION_MESSAGE);
    }//GEN-LAST:event_btnCadastrarActionPerformed

    private void cmbGeneroActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbGeneroActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbGeneroActionPerformed

    private void lblDataNascimentoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_lblDataNascimentoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_lblDataNascimentoActionPerformed

    private void btnCancelarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelarActionPerformed

        // dispose() em vez de setVisible(false): só esconder a janela a deixaria viva na memória,
// acumulando uma tela nova a cada vez que o usuário cancela e abre de novo
        // A tela que abriu o cadastro (login ou listagem) continua aberta atrás
        this.dispose();

    }//GEN-LAST:event_btnCancelarActionPerformed

    private void lblNomeCompletoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_lblNomeCompletoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_lblNomeCompletoActionPerformed

   

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel ConfirmarSenha;
    private javax.swing.JLabel Cpf;
    private javax.swing.JLabel DatadeNascimento;
    private javax.swing.JLabel Email;
    private javax.swing.JLabel Genero;
    private javax.swing.JLabel Login;
    private javax.swing.JLabel Nomecompleto;
    private javax.swing.JLabel Senha;
    private javax.swing.JLabel Telefone;
    private javax.swing.JButton btnCadastrar;
    private javax.swing.JButton btnCancelar;
    private javax.swing.JComboBox<String> cmbGenero;
    private javax.swing.JComboBox<String> cmbPerfil;
    private javax.swing.JTextField lblDataNascimento;
    private javax.swing.JTextField lblNomeCompleto;
    private javax.swing.JLabel lblPerfil;
    private javax.swing.JPasswordField txtConfirmarSenha;
    private javax.swing.JTextField txtCpf;
    private javax.swing.JTextField txtEmail;
    private javax.swing.JTextField txtLogin;
    private javax.swing.JTextField txtNome3;
    private javax.swing.JPasswordField txtSenha;
    private javax.swing.JTextField txtTelefone;
    // End of variables declaration//GEN-END:variables
}
