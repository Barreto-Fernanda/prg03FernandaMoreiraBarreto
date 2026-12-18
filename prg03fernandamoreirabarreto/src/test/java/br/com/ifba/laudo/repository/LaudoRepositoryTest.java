package br.com.ifba.laudo.repository;

// O outro lado da relação 4
import br.com.ifba.amostra.entity.Amostra;
// Entidade principal do teste
import br.com.ifba.laudo.entity.Laudo;
// Toda amostra precisa de um paciente
import br.com.ifba.paciente.entity.Paciente;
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
// Verifica se a condição é verdadeira
import static org.junit.jupiter.api.Assertions.assertTrue;
// Repositório do Spring Data para Paciente
import br.com.ifba.paciente.repository.PacienteRepository;
// Repositório do Spring Data para Amostra
import br.com.ifba.amostra.repository.AmostraRepository;

// Testa a relação 4 (Amostra 1—1 Laudo) contra o MySQL de verdade.
// ATENÇÃO: precisa do MySQL ligado e do application.properties real.
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class LaudoRepositoryTest {

    @Autowired
    private AmostraRepository amostraRepository;

    @Autowired
    private PacienteRepository pacienteRepository;

    @Autowired
    private LaudoRepository laudoRepository;

    @Autowired
    private TestEntityManager entityManager;

    // Grava uma amostra nova, com um paciente de CPF que não se repete
    private Amostra novaAmostra() {
        String cpf = String.format("%011d", Math.floorMod(System.nanoTime(), 100_000_000_000L));
        Paciente paciente = pacienteRepository.save(new Paciente("Paciente Teste", cpf));
        return amostraRepository.save(new Amostra("Sangue", paciente));
    }

    // O laudo volta do banco com o resultado, a data e a amostra certa
    @Test
    void laudoVoltaDoBancoLigadoAAmostra() {
        Amostra amostra = novaAmostra();
        Laudo emitido = laudoRepository.save(new Laudo(amostra, "Sem alterações"));
        // Manda tudo para o banco e esvazia a memória: a busca lê mesmo do MySQL
        entityManager.flush();
        entityManager.clear();

        Laudo lido = laudoRepository.findByAmostraId(amostra.getId()).orElseThrow();

        assertEquals("Sem alterações", lido.getResultado());
        assertEquals(emitido.getDataEmissao(), lido.getDataEmissao());
        assertEquals("Sangue", lido.getAmostra().getTipo());
    }

    // Relação 1—1: o banco recusa um segundo laudo para a mesma amostra
    @Test
    void amostraNaoPodeTerDoisLaudos() {
        Amostra amostra = novaAmostra();
        laudoRepository.saveAndFlush(new Laudo(amostra, "Primeiro laudo"));

        assertThrows(DataIntegrityViolationException.class,
                () -> laudoRepository.saveAndFlush(new Laudo(amostra, "Segundo laudo")));
    }

    // Amostra sem laudo: a busca vem vazia, e não null
    @Test
    void amostraSemLaudoDevolveVazio() {
        Amostra amostra = novaAmostra();

        assertTrue(laudoRepository.findByAmostraId(amostra.getId()).isEmpty());
    }
}
