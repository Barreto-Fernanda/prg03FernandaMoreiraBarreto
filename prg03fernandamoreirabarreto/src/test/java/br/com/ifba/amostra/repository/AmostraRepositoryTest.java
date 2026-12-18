package br.com.ifba.amostra.repository;

// Entidade principal do teste
import br.com.ifba.amostra.entity.Amostra;
// O "1" da relação 1
import br.com.ifba.paciente.entity.Paciente;
// Status esperado da amostra recém-cadastrada
import br.com.ifba.amostra.enums.StatusAmostra;
// Tipo da lista que a consulta devolve
import java.util.List;
// @Test marca cada método como um teste que o JUnit executa
import org.junit.jupiter.api.Test;
// Pede ao Spring que entregue os objetos prontos (injeção de dependência)
import org.springframework.beans.factory.annotation.Autowired;
// Com Replace.NONE o teste usa o MySQL de verdade, e não um banco em memória
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
// Sobe só a persistência; cada teste é desfeito no final e nada fica no banco
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
// Permite forçar a gravação e limpar a memória do Hibernate
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
// Erro do Spring quando uma regra do banco é violada
import org.springframework.dao.DataIntegrityViolationException;
// Verifica se dois valores são iguais
import static org.junit.jupiter.api.Assertions.assertEquals;
// Verifica se o código lança a exceção esperada
import static org.junit.jupiter.api.Assertions.assertThrows;
// Repositório do Spring Data para Paciente
import br.com.ifba.paciente.repository.PacienteRepository;

// Testa o mapeamento da Amostra contra o MySQL de verdade.
// ATENÇÃO: precisa do MySQL ligado e do application.properties real.
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class AmostraRepositoryTest {

    @Autowired
    private AmostraRepository amostraRepository;

    @Autowired
    private PacienteRepository pacienteRepository;

    @Autowired
    private TestEntityManager entityManager;

    // Grava um paciente com CPF que não se repete (o banco exige CPF único)
    private Paciente novoPaciente(String nome) {
        String cpf = String.format("%011d", Math.floorMod(System.nanoTime(), 100_000_000_000L));
        return pacienteRepository.save(new Paciente(nome, cpf));
    }

    // Manda tudo para o banco e esvazia a memória do Hibernate:
    // assim a próxima busca lê mesmo do MySQL
    private void gravarELimpar() {
        entityManager.flush();
        entityManager.clear();
    }

    // Relação 1: a amostra volta do banco com o paciente e o status inicial (RF01 e RF02)
    @Test
    void amostraVoltaDoBancoComPacienteEStatusRecebida() {
        Paciente paciente = novoPaciente("Paciente Teste");
        Long id = amostraRepository.save(new Amostra("Sangue", paciente)).getId();
        gravarELimpar();

        Amostra lida = amostraRepository.findById(id).orElseThrow();

        assertEquals("Sangue", lida.getTipo());
        assertEquals("Paciente Teste", lida.getPaciente().getNome());
        assertEquals(StatusAmostra.RECEBIDA, lida.getStatus());
    }

    // Relação 1 (lado N): um paciente pode ter várias amostras, sem misturar com outro paciente
    @Test
    void umPacientePodeTerVariasAmostras() {
        Paciente paciente = novoPaciente("Paciente Teste");
        Paciente outro = novoPaciente("Outro Paciente");
        amostraRepository.save(new Amostra("Sangue", paciente));
        amostraRepository.save(new Amostra("Urina", paciente));
        amostraRepository.save(new Amostra("Saliva", outro));
        gravarELimpar();

        List<String> tipos = amostraRepository.findByPaciente(paciente).stream()
                .map(Amostra::getTipo).sorted().toList();

        assertEquals(List.of("Sangue", "Urina"), tipos);
    }

    // Relação 1: não existe amostra sem paciente
    @Test
    void amostraSemPacienteNaoEhGravada() {
        assertThrows(DataIntegrityViolationException.class,
                () -> amostraRepository.saveAndFlush(new Amostra("Sangue", null)));
    }
}
