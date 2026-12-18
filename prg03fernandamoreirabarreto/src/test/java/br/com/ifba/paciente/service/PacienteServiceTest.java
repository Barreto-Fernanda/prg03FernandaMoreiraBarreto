package br.com.ifba.paciente.service;

// Amostra que usa o cadastro
import br.com.ifba.amostra.entity.Amostra;
// Paciente usado no teste
import br.com.ifba.paciente.entity.Paciente;
// Exceção que toda regra de negócio lança
import br.com.ifba.infrastructure.exception.NegocioException;
// Tipo da lista usada nos testes
import java.util.List;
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
// Verifica se o valor é nulo
import static org.junit.jupiter.api.Assertions.assertNull;
// Verifica se o código lança a exceção esperada
import static org.junit.jupiter.api.Assertions.assertThrows;

// Testa as regras do cadastro de pacientes contra o MySQL de verdade.
// ATENÇÃO: precisa do MySQL ligado e do application.properties real.
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(PacienteService.class)
class PacienteServiceTest {

    @Autowired
    private PacienteIService service;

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

    @Test
    void cadastraEEncontraPeloNome() {
        Paciente salvo = service.cadastrar("  TESTE-Paula Lima  ", cpfNovo());
        gravarELimpar();

        List<Paciente> achados = service.listar("teste-paula");
        assertEquals(1, achados.size());
        assertEquals(salvo.getId(), achados.get(0).getId());
        assertEquals("TESTE-Paula Lima", achados.get(0).getNome());
    }

    @Test
    void recusaNomeVazioCpfInvalidoECpfRepetido() {
        String cpf = cpfNovo();
        service.cadastrar("TESTE-Um", cpf);

        recusa("Informe o nome do paciente.", () -> service.cadastrar("  ", cpfNovo()));
        recusa("CPF inválido. Use apenas 11 números.", () -> service.cadastrar("TESTE", "123"));
        recusa("Já existe um paciente com este CPF.", () -> service.cadastrar("TESTE-Dois", cpf));
    }

    @Test
    void editaMantendoOProprioCpf() {
        String cpf = cpfNovo();
        Long id = service.cadastrar("TESTE-Nome antigo", cpf).getId();
        gravarELimpar();

        service.editar(id, "TESTE-Nome novo", cpf);
        gravarELimpar();

        assertEquals("TESTE-Nome novo", entityManager.find(Paciente.class, id).getNome());
    }

    @Test
    void recusaEditarParaOCpfDeOutroPaciente() {
        String cpf = cpfNovo();
        service.cadastrar("TESTE-Um", cpf);
        Long outro = service.cadastrar("TESTE-Dois", cpfNovo()).getId();

        recusa("Já existe outro paciente com este CPF.",
                () -> service.editar(outro, "TESTE-Dois", cpf));
    }

    @Test
    void removePacienteSemAmostra() {
        Long id = service.cadastrar("TESTE-Sem amostra", cpfNovo()).getId();
        service.remover(id);
        gravarELimpar();

        assertNull(entityManager.find(Paciente.class, id));
    }

    @Test
    void recusaRemoverPacienteComAmostra() {
        Paciente paciente = service.cadastrar("TESTE-Com amostra", cpfNovo());
        entityManager.persist(new Amostra("Sangue", paciente));
        gravarELimpar();

        recusa("Este paciente tem amostras registradas e não pode ser removido.",
                () -> service.remover(paciente.getId()));
    }
}
