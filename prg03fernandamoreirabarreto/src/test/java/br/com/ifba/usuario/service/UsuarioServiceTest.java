package br.com.ifba.usuario.service;

// Exceção de regra de negócio genérica (CPF inválido, senha curta, palavra proibida)
import br.com.ifba.infrastructure.exception.NegocioException;
// Entidade usada nos testes
import br.com.ifba.usuario.entity.Usuario;
// Exceção lançada quando o login já pertence a outro usuário
import br.com.ifba.usuario.exception.LoginDuplicadoException;
// Repositório usado para conferir o que ficou (ou não) gravado no banco
import br.com.ifba.usuario.repository.UsuarioRepository;
// Busca o perfil pelo nome (os perfis vêm da migration V6)
import br.com.ifba.perfil.repository.PerfilRepository;
// @Test marca cada método como um teste que o JUnit executa
import org.junit.jupiter.api.Test;
// Pede ao Spring que entregue os objetos prontos (injeção de dependência)
import org.springframework.beans.factory.annotation.Autowired;
// Com Replace.NONE o teste usa o MySQL de verdade, e não um banco em memória
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
// Sobe só a persistência; cada teste é desfeito no final e nada fica no banco
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
// Permite forçar o envio ao banco e limpar a memória do Hibernate
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
// O @DataJpaTest não carrega Services: este import traz o nosso para o teste
import org.springframework.context.annotation.Import;
// Confere que nada é lançado
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
// Verifica se dois valores são iguais
import static org.junit.jupiter.api.Assertions.assertEquals;
// Verifica se o valor existe (não é nulo)
import static org.junit.jupiter.api.Assertions.assertNotNull;
// Verifica se o valor é nulo
import static org.junit.jupiter.api.Assertions.assertNull;
// Confere que a exceção esperada é lançada
import static org.junit.jupiter.api.Assertions.assertThrows;

// Testa as REGRAS DE NEGÓCIO do UsuarioService contra o MySQL de verdade.
// ATENÇÃO: precisa do MySQL ligado e do application.properties real.
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(UsuarioService.class)
class UsuarioServiceTest {

    // Troque por uma palavra que exista na lista de proibidas do ValidadorUsuario
    private static final String PALAVRA_PROIBIDA = "admin";

    // Contador que ajuda a gerar CPFs e logins que nunca se repetem
    private static long contador = 0;

    @Autowired
    private UsuarioIService service;

    @Autowired
    private UsuarioRepository repository;

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private PerfilRepository perfilRepository;

    // Número que não se repete: assim os usuários do teste não batem com os do seu banco
    private long unico() {
        return System.nanoTime() + contador++;
    }

    // CPF de 11 números que não se repete
    private String cpfNovo() {
        return String.format("%011d", Math.floorMod(unico(), 100_000_000_000L));
    }

    // Login que não se repete (sem "teste", que é palavra proibida no login)
    private String loginNovo() {
        return "usr" + unico();
    }

    // Monta um usuário que passa em todas as regras (inclusive a do perfil)
    private Usuario usuarioValido(String nome, String login) {
        Usuario usuario = new Usuario(nome, cpfNovo(), login, "Senha123");
        usuario.setPerfil(perfilRepository.findByNome("Atendente"));
        return usuario;
    }

    // Manda tudo para o banco e esvazia a memória do Hibernate. Assim o objeto
    // fica "solto", como o que a tela de edição entrega ao Service
    private void gravarELimpar() {
        entityManager.flush();
        entityManager.clear();
    }

    // CAMINHO NORMAL: usuário válido é gravado e recebe id
    @Test
    void saveComDadosValidosGravaEGeraId() {
        String login = loginNovo();

        Usuario salvo = assertDoesNotThrow(() -> service.save(usuarioValido("Ana Souza", login)));

        assertNotNull(salvo.getId());
        assertNotNull(repository.findByLogin(login));
    }

    // Regra: CPF precisa ser válido
    @Test
    void saveComCpfInvalidoLancaNegocioException() {
        String login = loginNovo();
        Usuario u = usuarioValido("Ana Souza", login);
        u.setCpf("123");

        NegocioException erro = assertThrows(NegocioException.class, () -> service.save(u));

        assertEquals("CPF inválido. Use apenas 11 números.", erro.getMessage());
        // A regra barrou antes do banco: nada foi gravado
        assertNull(repository.findByLogin(login));
    }

    // Regra: senha com no mínimo 6 caracteres
    @Test
    void saveComSenhaCurtaLancaNegocioException() {
        String login = loginNovo();
        Usuario u = usuarioValido("Ana Souza", login);
        u.setSenha("123");

        NegocioException erro = assertThrows(NegocioException.class, () -> service.save(u));

        assertEquals("Senha muito curta. Use ao menos 6 caracteres.", erro.getMessage());
        assertNull(repository.findByLogin(login));
    }

    // Regra: login não pode conter palavra proibida
    @Test
    void saveComLoginComPalavraProibidaLancaNegocioException() {
        String login = PALAVRA_PROIBIDA + unico();
        Usuario u = usuarioValido("Ana Souza", login);

        NegocioException erro = assertThrows(NegocioException.class, () -> service.save(u));

        assertEquals("Login contém palavra não permitida.", erro.getMessage());
        assertNull(repository.findByLogin(login));
    }

    // Regra: todo usuário precisa de um perfil
    @Test
    void saveSemPerfilLancaNegocioException() {
        String login = loginNovo();
        Usuario u = usuarioValido("Ana Souza", login);
        u.setPerfil(null);

        NegocioException erro = assertThrows(NegocioException.class, () -> service.save(u));

        assertEquals("Escolha o perfil do usuário.", erro.getMessage());
        assertNull(repository.findByLogin(login));
    }

    // Regra: login repetido no cadastro
    @Test
    void saveComLoginRepetidoLancaLoginDuplicadoException() {
        String login = loginNovo();
        service.save(usuarioValido("Ana Souza", login));
        Usuario outro = usuarioValido("Bruno Lima", login);

        LoginDuplicadoException erro = assertThrows(LoginDuplicadoException.class,
                () -> service.save(outro));

        assertEquals(login, erro.getLogin());
        // Só o primeiro usuário está gravado com esse login
        assertEquals("Ana Souza", repository.findByLogin(login).getNome());
    }

    // Regra: na edição, usar o login de OUTRO usuário é recusado
    @Test
    void updateComLoginDeOutroUsuarioLancaLoginDuplicadoException() {
        String loginAna = loginNovo();
        service.save(usuarioValido("Ana Souza", loginAna));
        Usuario bruno = service.save(usuarioValido("Bruno Lima", loginNovo()));
        gravarELimpar();

        bruno.setLogin(loginAna);

        assertThrows(LoginDuplicadoException.class, () -> service.update(bruno));
    }

    // CAMINHO NORMAL NA EDIÇÃO: manter o PRÓPRIO login não é "repetido"
    @Test
    void updateMantendoOProprioLoginNaoLancaExcecao() {
        Usuario ana = service.save(usuarioValido("Ana Souza", loginNovo()));
        gravarELimpar();

        ana.setTelefone("74999990001");
        assertDoesNotThrow(() -> service.update(ana));
        gravarELimpar();

        // Lê de novo do banco: a mudança foi gravada
        assertEquals("74999990001", repository.findById(ana.getId()).orElseThrow().getTelefone());
    }

    // As mesmas regras valem na edição (não só no cadastro)
    @Test
    void updateComSenhaCurtaLancaNegocioException() {
        Usuario ana = service.save(usuarioValido("Ana Souza", loginNovo()));
        gravarELimpar();

        ana.setSenha("123");

        assertThrows(NegocioException.class, () -> service.update(ana));
    }
}
