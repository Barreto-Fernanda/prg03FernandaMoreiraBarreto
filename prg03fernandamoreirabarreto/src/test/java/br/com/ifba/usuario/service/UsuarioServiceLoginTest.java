package br.com.ifba.usuario.service;

// DAO de mentira (guarda os usuários numa lista, sem banco); o espião abaixo herda dele
import br.com.ifba.usuario.dao.FakeUsuarioDao;
// Entidade usada nos testes
import br.com.ifba.usuario.entity.Usuario;
// Exceção lançada quando o login já pertence a outro usuário
import br.com.ifba.usuario.exception.LoginDuplicadoException;
// @BeforeEach roda antes de cada teste
import org.junit.jupiter.api.BeforeEach;
// @Test marca cada método como um teste que o JUnit executa
import org.junit.jupiter.api.Test;
// assertDoesNotThrow confere que nada é lançado; assertEquals compara valores;
// assertThrows confere que a exceção esperada é lançada
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

// Testa a regra "login repetido" do UsuarioService depois da troca pela consulta
// barata (existsBy...), sem banco nenhum. Fica numa classe NOVA para não alterar
// o UsuarioServiceTest, que precisa continuar passando exatamente como estava.
class UsuarioServiceLoginTest {

    // Dois CPFs válidos (são os mesmos usados no UsuarioServiceTest)
    private static final String CPF_ANA = "11144477735";
    private static final String CPF_BRUNO = "52998224725";

    // ESPIÃO: um FakeUsuarioDao que, além de funcionar normalmente, ANOTA qual consulta
    // o Service usou. Assim o teste prova qual caminho a regra seguiu.
    // static class: não precisa de um objeto da classe de teste para existir.
    static class DaoEspiao extends FakeUsuarioDao {
        int chamadasExistsByLogin = 0;
        int chamadasExistsByLoginAndIdNot = 0;
        Long ultimoIdIgnorado = null; // o id que o Service passou para existsByLoginAndIdNot

        @Override
        public boolean existsByLogin(String login) {
            chamadasExistsByLogin++;
            return super.existsByLogin(login); // comportamento normal do Fake
        }

        @Override
        public boolean existsByLoginAndIdNot(String login, Long id) {
            chamadasExistsByLoginAndIdNot++;
            ultimoIdIgnorado = id;
            return super.existsByLoginAndIdNot(login, id);
        }

        // Zera as contagens, para o teste olhar só o que acontece DEPOIS do preparo
        void zerarContadores() {
            chamadasExistsByLogin = 0;
            chamadasExistsByLoginAndIdNot = 0;
            ultimoIdIgnorado = null;
        }
    }

    private DaoEspiao dao;
    private UsuarioIService service;

    // Antes de cada teste: espião vazio e Service novo, para um teste não afetar o outro
    @BeforeEach
    void preparar() {
        dao = new DaoEspiao();
        service = new UsuarioService(dao);
    }

    // Monta um usuário que passa em todas as outras regras (CPF, senha, palavra proibida)
    private Usuario usuarioValido(String login, String cpf) {
        return new Usuario("Teste", cpf, login, "Senha123");
    }

    // USUÁRIO NOVO (id null): a regra deve usar existsByLogin.
    // existsByLoginAndIdNot com id nulo não serviria: "id <> NULL" nunca é verdadeiro em SQL.
    @Test
    void cadastroDeUsuarioNovoUsaExistsByLogin() {
        service.save(usuarioValido("ana", CPF_ANA));

        assertEquals(1, dao.chamadasExistsByLogin);
        assertEquals(0, dao.chamadasExistsByLoginAndIdNot);
    }

    // EDIÇÃO: a regra deve usar existsByLoginAndIdNot, passando o id do próprio usuário
    @Test
    void edicaoUsaExistsByLoginAndIdNotComOIdDoUsuario() {
        Usuario ana = service.save(usuarioValido("ana", CPF_ANA));
        dao.zerarContadores(); // só interessa o que o update faz

        ana.setTelefone("74999990001");

        // manter o PRÓPRIO login não é repetição, então não lança exceção
        assertDoesNotThrow(() -> service.update(ana));
        assertEquals(1, dao.chamadasExistsByLoginAndIdNot);
        assertEquals(0, dao.chamadasExistsByLogin);
        assertEquals(ana.getId(), dao.ultimoIdIgnorado);
    }

    // CASO DE ERRO NO CADASTRO: login que já existe
    @Test
    void cadastroComLoginRepetidoLancaLoginDuplicadoException() {
        service.save(usuarioValido("ana", CPF_ANA));
        Usuario outro = usuarioValido("ana", CPF_BRUNO); // mesmo login, CPF diferente

        LoginDuplicadoException erro = assertThrows(LoginDuplicadoException.class,
                () -> service.save(outro));

        assertEquals("ana", erro.getLogin());
        // A regra barrou antes do DAO: só o primeiro usuário está gravado
        assertEquals(1, dao.findAll().size());
    }

    // CASO DE ERRO NA EDIÇÃO: trocar para o login de OUTRO usuário
    @Test
    void edicaoParaLoginDeOutroUsuarioLancaLoginDuplicadoException() {
        service.save(usuarioValido("ana", CPF_ANA));
        Usuario bruno = service.save(usuarioValido("bruno", CPF_BRUNO));

        bruno.setLogin("ana"); // tenta usar o login da Ana

        assertThrows(LoginDuplicadoException.class, () -> service.update(bruno));
    }
}