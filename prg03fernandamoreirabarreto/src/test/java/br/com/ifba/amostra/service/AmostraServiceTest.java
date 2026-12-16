package br.com.ifba.amostra.service;

// Entidade principal do ciclo de vida
import br.com.ifba.amostra.entity.Amostra;
// Exames pedidos e realizados
import br.com.ifba.amostra.entity.Exame;
// Documento final da análise
import br.com.ifba.amostra.entity.Laudo;
// Dono da amostra
import br.com.ifba.amostra.entity.Paciente;
// Status possíveis da amostra
import br.com.ifba.amostra.enums.StatusAmostra;
// Exceção que toda regra de negócio lança
import br.com.ifba.infrastructure.exception.NegocioException;
// Quem está fazendo a ação
import br.com.ifba.usuario.entity.Usuario;
// Tipo da lista usada nas comparações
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
// Verifica se a condição é falsa
import static org.junit.jupiter.api.Assertions.assertFalse;
// Verifica se o código lança a exceção esperada
import static org.junit.jupiter.api.Assertions.assertThrows;
// Verifica se a condição é verdadeira
import static org.junit.jupiter.api.Assertions.assertTrue;

// Testa as regras do ciclo de vida da amostra contra o MySQL de verdade.
// ATENÇÃO: precisa do MySQL ligado e do application.properties real.
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(AmostraService.class)
class AmostraServiceTest {

    @Autowired
    private AmostraIService service;

    @Autowired
    private TestEntityManager entityManager;

    // Dados novos a cada teste
    private Usuario usuario;
    private Paciente paciente;
    private Exame exameA;
    private Exame exameB;

    @BeforeEach
    void prepararDados() {
        String cpf = String.format("%011d", Math.floorMod(System.nanoTime(), 100_000_000_000L));
        usuario = entityManager.persist(new Usuario("Usuário Teste", cpf, "teste_" + cpf, "Senha123"));
        paciente = entityManager.persist(new Paciente("Paciente Teste", cpf));
        exameA = entityManager.persist(new Exame("TESTE-Exame A"));
        exameB = entityManager.persist(new Exame("TESTE-Exame B"));
        gravarELimpar();
    }

    // Manda tudo para o banco e esvazia a memória do Hibernate
    private void gravarELimpar() {
        entityManager.flush();
        entityManager.clear();
    }

    // Cadastra uma amostra com o exame A e devolve o id
    private Long cadastrar() {
        Long id = service.cadastrar("Sangue", paciente, List.of(exameA), usuario).getId();
        gravarELimpar();
        return id;
    }

    // Avança a amostra a quantidade de vezes pedida
    private void avancar(Long id, int vezes) {
        for (int i = 0; i < vezes; i++) {
            service.avancarStatus(id, usuario);
        }
        gravarELimpar();
    }

    // Lê o status direto do banco
    private StatusAmostra status(Long id) {
        gravarELimpar();
        return entityManager.find(Amostra.class, id).getStatus();
    }

    // Confere que a operação foi recusada e devolve a mensagem mostrada ao usuário
    private String mensagemDeErro(Executable operacao) {
        return assertThrows(NegocioException.class, operacao).getMessage();
    }

    // RF01, RF02 e RF03
    @Test
    void cadastroGravaStatusExamesEPrimeiraMovimentacao() {
        Long id = service.cadastrar("  Sangue ", paciente, List.of(exameA, exameB), usuario).getId();
        gravarELimpar();

        Amostra lida = entityManager.find(Amostra.class, id);
        assertEquals("Sangue", lida.getTipo());
        assertEquals(StatusAmostra.RECEBIDA, lida.getStatus());
        assertEquals(usuario, lida.getAtendente());
        assertEquals(2, service.listarExamesDaAmostra(id).size());
        assertEquals(1, service.consultarHistorico(id).size());
    }

    // RF01: cada campo obrigatório tem a sua mensagem
    @Test
    void cadastroIncompletoEhRecusado() {
        assertEquals("Informe o tipo da amostra.",
                mensagemDeErro(() -> service.cadastrar(" ", paciente, List.of(exameA), usuario)));
        assertEquals("Selecione o paciente.",
                mensagemDeErro(() -> service.cadastrar("Sangue", null, List.of(exameA), usuario)));
        assertEquals("Selecione pelo menos um exame.",
                mensagemDeErro(() -> service.cadastrar("Sangue", paciente, List.of(), usuario)));
        assertEquals("É preciso estar logado para fazer esta operação.",
                mensagemDeErro(() -> service.cadastrar("Sangue", paciente, List.of(exameA), null)));
    }

    // RF04 e RF07: avança na ordem e cada passo entra no histórico, com quem fez
    @Test
    void avancoSegueASequenciaERegistraHistorico() {
        Long id = cadastrar();

        avancar(id, 1);
        assertEquals(StatusAmostra.EM_ANALISE, status(id));
        avancar(id, 1);
        assertEquals(StatusAmostra.ANALISE_CONCLUIDA, status(id));

        List<String> historico = service.consultarHistorico(id).stream()
                .map(m -> m.getStatusNovo() + " por " + m.getUsuario().getNome()).toList();
        assertEquals(List.of("RECEBIDA por Usuário Teste", "EM_ANALISE por Usuário Teste",
                "ANALISE_CONCLUIDA por Usuário Teste"), historico);
    }

    // RF06: pular etapa é recusado, com o motivo, e nada muda
    @Test
    void pularEtapaEhRecusadoComMotivo() {
        Long id = cadastrar();

        String mensagem = mensagemDeErro(
                () -> service.alterarStatus(id, StatusAmostra.ANALISE_CONCLUIDA, usuario));

        assertEquals("Não é possível mudar de \"Recebida\" para \"Análise Concluída\". "
                + "O próximo status é \"Em Análise\".", mensagem);
        assertEquals(StatusAmostra.RECEBIDA, status(id));
        assertEquals(1, service.consultarHistorico(id).size());
    }

    // RF06: também não é possível voltar
    @Test
    void voltarEtapaEhRecusado() {
        Long id = cadastrar();
        avancar(id, 1);

        mensagemDeErro(() -> service.alterarStatus(id, StatusAmostra.RECEBIDA, usuario));

        assertEquals(StatusAmostra.EM_ANALISE, status(id));
    }

    // RF09: avançar não libera a amostra sem laudo
    @Test
    void avancarNaoLiberaSemLaudo() {
        Long id = cadastrar();
        avancar(id, 2);

        assertEquals("A análise já foi concluída. Para liberar, emita o laudo.",
                mensagemDeErro(() -> service.avancarStatus(id, usuario)));
        assertEquals(StatusAmostra.ANALISE_CONCLUIDA, status(id));
    }

    // RF05: dá para rejeitar em qualquer uma das três etapas antes da liberação
    @Test
    void rejeitaEmQualquerEtapaAntesDaLiberacao() {
        for (int avancos = 0; avancos <= 2; avancos++) {
            Long id = cadastrar();
            avancar(id, avancos);

            service.rejeitar(id, usuario);

            assertEquals(StatusAmostra.REJEITADA, status(id));
        }
    }

    // CU03: depois de rejeitada, nada mais é permitido
    @Test
    void amostraRejeitadaNaoMudaMais() {
        Long id = cadastrar();
        service.rejeitar(id, usuario);
        gravarELimpar();

        String esperado = "A amostra está com o status \"Rejeitada\" e não pode mais mudar.";
        assertEquals(esperado, mensagemDeErro(() -> service.avancarStatus(id, usuario)));
        assertEquals(esperado, mensagemDeErro(() -> service.rejeitar(id, usuario)));
        assertEquals(2, service.consultarHistorico(id).size());
    }

    // RF09: emite o laudo, muda o status e registra no histórico
    @Test
    void emitirLaudoLiberaAAmostra() {
        Long id = cadastrar();
        avancar(id, 2);

        service.emitirLaudo(id, "Sem alterações", List.of(exameA), usuario);

        assertEquals(StatusAmostra.LAUDO_LIBERADO, status(id));
        Laudo laudo = service.buscarLaudo(id).orElseThrow();
        assertEquals("Sem alterações", laudo.getResultado());
        assertEquals(usuario, laudo.getResponsavel());
        assertEquals(List.of(exameA), laudo.getExames());
        assertEquals(4, service.consultarHistorico(id).size());
        // Liberada é status final: não dá para rejeitar nem emitir outro laudo
        mensagemDeErro(() -> service.rejeitar(id, usuario));
        mensagemDeErro(() -> service.emitirLaudo(id, "Outro", List.of(exameA), usuario));
    }

    // RF09: antes de concluir a análise, o laudo é recusado
    @Test
    void laudoAntesDaAnaliseConcluidaEhRecusado() {
        Long id = cadastrar();

        assertEquals("O laudo só pode ser emitido com a análise concluída. "
                + "Status atual: Recebida.",
                mensagemDeErro(() -> service.emitirLaudo(id, "Normal", List.of(exameA), usuario)));
        assertTrue(service.buscarLaudo(id).isEmpty());
    }

    // RF09: laudo precisa de resultado e só aceita exame pedido para a amostra
    @Test
    void laudoIncompletoOuComExameNaoPedidoEhRecusado() {
        Long id = cadastrar(); // pedido: só o exame A
        avancar(id, 2);

        assertEquals("Informe o resultado do laudo.",
                mensagemDeErro(() -> service.emitirLaudo(id, "", List.of(exameA), usuario)));
        assertEquals("Selecione pelo menos um exame realizado.",
                mensagemDeErro(() -> service.emitirLaudo(id, "Normal", List.of(), usuario)));
        assertEquals("O laudo só pode ter exames pedidos para esta amostra.",
                mensagemDeErro(() -> service.emitirLaudo(id, "Normal", List.of(exameB), usuario)));
        assertEquals(StatusAmostra.ANALISE_CONCLUIDA, status(id));
    }

    // RF10: o filtro traz só o status pedido; sem filtro, traz todas
    @Test
    void listagemFiltraPorStatus() {
        Long recebida = cadastrar();
        Long emAnalise = cadastrar();
        avancar(emAnalise, 1);

        List<Long> filtradas = service.listarPorStatus(StatusAmostra.EM_ANALISE).stream()
                .map(Amostra::getId).toList();
        List<Long> todas = service.listarPorStatus(null).stream().map(Amostra::getId).toList();

        assertTrue(filtradas.contains(emAnalise));
        assertFalse(filtradas.contains(recebida));
        assertTrue(todas.containsAll(List.of(recebida, emAnalise)));
    }

    // RF08: amostra que não existe gera aviso, e não uma lista vazia
    @Test
    void historicoDeAmostraInexistenteAvisa() {
        assertEquals("Amostra -1 não encontrada.",
                mensagemDeErro(() -> service.consultarHistorico(-1L)));
    }
}
