package br.com.ifba.amostra.repository;

// Entidade dona do histórico
import br.com.ifba.amostra.entity.Amostra;
// Cada linha do histórico
import br.com.ifba.amostra.entity.MovimentacaoAmostra;
// Toda amostra precisa de um paciente
import br.com.ifba.paciente.entity.Paciente;
// Status usados nas comparações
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
// Verifica se dois valores são iguais
import static org.junit.jupiter.api.Assertions.assertEquals;
// Verifica se o valor não é null
import static org.junit.jupiter.api.Assertions.assertNotNull;
// Verifica se o valor é null
import static org.junit.jupiter.api.Assertions.assertNull;
// Verifica se o código lança a exceção esperada
import static org.junit.jupiter.api.Assertions.assertThrows;
// Repositório do Spring Data para Paciente
import br.com.ifba.paciente.repository.PacienteRepository;

// Testa a relação 3 (Amostra 1—N MovimentacaoAmostra) contra o MySQL de verdade.
// ATENÇÃO: precisa do MySQL ligado e do application.properties real.
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class MovimentacaoAmostraTest {

    @Autowired
    private AmostraRepository amostraRepository;

    @Autowired
    private PacienteRepository pacienteRepository;

    @Autowired
    private MovimentacaoAmostraRepository movimentacaoRepository;

    @Autowired
    private TestEntityManager entityManager;

    // Grava uma amostra nova, com um paciente de CPF que não se repete
    private Long gravarAmostra() {
        String cpf = String.format("%011d", Math.floorMod(System.nanoTime(), 100_000_000_000L));
        Paciente paciente = pacienteRepository.save(new Paciente("Paciente Teste", cpf));
        Long id = amostraRepository.save(new Amostra("Sangue", paciente)).getId();
        gravarELimpar();
        return id;
    }

    // Manda tudo para o banco e esvazia a memória do Hibernate:
    // assim a próxima busca lê mesmo do MySQL
    private void gravarELimpar() {
        entityManager.flush();
        entityManager.clear();
    }

    // CU01: cadastrar a amostra já grava a primeira movimentação, sem status anterior
    @Test
    void amostraNovaJaTemAPrimeiraMovimentacao() {
        Long id = gravarAmostra();

        List<MovimentacaoAmostra> historico =
                movimentacaoRepository.findByAmostraIdOrderByDataHoraAscIdAsc(id);

        assertEquals(1, historico.size());
        assertNull(historico.get(0).getStatusAnterior());
        assertEquals(StatusAmostra.RECEBIDA, historico.get(0).getStatusNovo());
        assertNotNull(historico.get(0).getDataHora());
    }

    // RF07 e RF08: cada mudança vira uma linha, em ordem, com o status anterior e o novo
    @Test
    void cadaMudancaDeStatusEntraNoHistoricoEmOrdem() {
        Long id = gravarAmostra();
        Amostra amostra = amostraRepository.findById(id).orElseThrow();
        amostra.alterarStatus(StatusAmostra.EM_ANALISE);
        amostra.alterarStatus(StatusAmostra.ANALISE_CONCLUIDA);
        gravarELimpar();

        List<String> historico = movimentacaoRepository
                .findByAmostraIdOrderByDataHoraAscIdAsc(id).stream()
                .map(m -> m.getStatusAnterior() + " -> " + m.getStatusNovo()).toList();

        assertEquals(List.of(
                "null -> RECEBIDA",
                "RECEBIDA -> EM_ANALISE",
                "EM_ANALISE -> ANALISE_CONCLUIDA"), historico);
        Amostra lida = amostraRepository.findById(id).orElseThrow();
        assertEquals(StatusAmostra.ANALISE_CONCLUIDA, lida.getStatus());
        // A lista da própria amostra (@OneToMany) traz as mesmas três linhas
        assertEquals(3, lida.getMovimentacoes().size());
    }

    // RNF03: o histórico devolvido pela amostra não aceita remoção
    @Test
    void historicoNaoPodeSerAlteradoPelaLista() {
        Amostra amostra = amostraRepository.findById(gravarAmostra()).orElseThrow();

        assertThrows(UnsupportedOperationException.class,
                () -> amostra.getMovimentacoes().clear());
    }
}
