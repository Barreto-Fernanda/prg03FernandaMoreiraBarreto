package br.com.ifba.amostra.service;

// Amostra que usa o cadastro
import br.com.ifba.amostra.entity.Amostra;
// Exame usado no teste
import br.com.ifba.amostra.entity.Exame;
// Paciente usado no teste
import br.com.ifba.amostra.entity.Paciente;
// Status possíveis da amostra
import br.com.ifba.amostra.enums.StatusAmostra;
// Exceção que toda regra de negócio lança
import br.com.ifba.infrastructure.exception.NegocioException;
// Quem está fazendo a ação
import br.com.ifba.usuario.entity.Usuario;
// Tipo da lista usada nos testes
import java.util.List;
// Roda o método antes de cada teste
import org.junit.jupiter.api.BeforeEach;
// @Test marca cada método como um teste que o JUnit executa
import org.junit.jupiter.api.Test;
// Representa um trecho de código que pode lançar exceção
import org.junit.jupiter.api.function.Executable;
// Pede ao Spring que entregue os objetos prontos (injeção de dependência)
import org.springframework.beans.factory.annotation.Autowired;
// Com Replace.NONE o teste usa o MySQL de verdade, e não um banco em memória
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
// Sobe só a persistência; cada teste é desfeito no final e nada fica no banco
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
// Permite gravar, forçar o envio ao banco e limpar a memória do Hibernate
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
// O @DataJpaTest não carrega Services: este import traz o nosso para o teste
import org.springframework.context.annotation.Import;
// Verifica se dois valores são iguais
import static org.junit.jupiter.api.Assertions.assertEquals;
// Verifica se o código lança a exceção esperada
import static org.junit.jupiter.api.Assertions.assertThrows;

// Testa a edição da amostra, permitida só enquanto ela está "Recebida".
// ATENÇÃO: precisa do MySQL ligado e do application.properties real.
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(AmostraService.class)
class AmostraEdicaoTest {

    @Autowired
    private AmostraIService service;

    @Autowired
    private TestEntityManager entityManager;

    // Manda tudo para o banco e esvazia a memória do Hibernate
    private void gravarELimpar() {
        entityManager.flush();
        entityManager.clear();
    }

    // CPF diferente a cada chamada, para não repetir o de alguém do banco
    private String cpfNovo() {
        return String.format("%011d", Math.floorMod(System.nanoTime(), 100_000_000_000L));
    }

    // Confere que a ação foi recusada com a mensagem esperada
    private void recusa(String mensagem, Executable acao) {
        assertEquals(mensagem, assertThrows(NegocioException.class, acao).getMessage());
    }

    private Usuario usuario;
    private Paciente paciente;
    private Exame exameA;
    private Exame exameB;
    private Long id;

    // Uma amostra "Recebida", com o exame A
    @BeforeEach
    void prepararDados() {
        String cpf = cpfNovo();
        usuario = entityManager.persist(
                new Usuario("Usuário Teste", cpf, "teste_" + cpf, "Senha123"));
        paciente = entityManager.persist(new Paciente("Paciente Teste", cpf));
        exameA = entityManager.persist(new Exame("TESTE-Exame A"));
        exameB = entityManager.persist(new Exame("TESTE-Exame B"));
        id = service.cadastrar("Sangue", paciente, List.of(exameA), usuario).getId();
        gravarELimpar();
    }

    @Test
    void trocaTipoPacienteEExames() {
        Paciente outro = entityManager.persist(new Paciente("Outro Paciente", cpfNovo()));
        service.editar(id, "Urina", outro, List.of(exameB), usuario);
        gravarELimpar();

        Amostra lida = entityManager.find(Amostra.class, id);
        assertEquals("Urina", lida.getTipo());
        assertEquals("Outro Paciente", lida.getPaciente().getNome());
        assertEquals(List.of(exameB), lida.getExames());
        // Editar não muda o status nem mexe no histórico
        assertEquals(StatusAmostra.RECEBIDA, lida.getStatus());
        assertEquals(1, lida.getMovimentacoes().size());
    }

    @Test
    void recusaEditarDepoisQueAAnaliseComeca() {
        service.avancarStatus(id, usuario);
        gravarELimpar();

        recusa("Só é possível editar uma amostra \"Recebida\". Status atual: Em Análise.",
                () -> service.editar(id, "Urina", paciente, List.of(exameA), usuario));
        assertEquals("Sangue", entityManager.find(Amostra.class, id).getTipo());
    }

    @Test
    void recusaEditarSemExame() {
        recusa("Selecione pelo menos um exame.",
                () -> service.editar(id, "Urina", paciente, List.of(), usuario));
    }
}
