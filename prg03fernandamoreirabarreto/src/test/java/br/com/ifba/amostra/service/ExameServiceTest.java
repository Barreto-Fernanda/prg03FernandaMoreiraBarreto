package br.com.ifba.amostra.service;

// Amostra que usa o cadastro
import br.com.ifba.amostra.entity.Amostra;
// Exame usado no teste
import br.com.ifba.amostra.entity.Exame;
// Laudo que usa o exame
import br.com.ifba.amostra.entity.Laudo;
// Paciente usado no teste
import br.com.ifba.amostra.entity.Paciente;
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

// Testa as regras do cadastro de exames contra o MySQL de verdade.
// ATENÇÃO: precisa do MySQL ligado e do application.properties real.
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(ExameService.class)
class ExameServiceTest {

    @Autowired
    private ExameIService service;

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

    // Cria uma amostra que pediu o exame
    private Amostra amostraCom(Exame exame) {
        Paciente paciente = entityManager.persist(new Paciente("Paciente Teste", cpfNovo()));
        Amostra amostra = new Amostra("Sangue", paciente);
        amostra.adicionarExame(exame);
        return entityManager.persist(amostra);
    }

    @Test
    void cadastraEEncontraPeloNome() {
        service.cadastrar("  TESTE-Creatinina  ");
        gravarELimpar();

        List<Exame> achados = service.listar("teste-creat");
        assertEquals(1, achados.size());
        assertEquals("TESTE-Creatinina", achados.get(0).getNome());
    }

    @Test
    void recusaNomeVazioERepetido() {
        service.cadastrar("TESTE-Creatinina");

        recusa("Informe o nome do exame.", () -> service.cadastrar(" "));
        // Maiúsculas e minúsculas não fazem diferença
        recusa("Já existe um exame com este nome.", () -> service.cadastrar("teste-creatinina"));
    }

    @Test
    void editaERecusaNomeDeOutroExame() {
        service.cadastrar("TESTE-Um");
        Long id = service.cadastrar("TESTE-Dois").getId();
        service.editar(id, "TESTE-Três");
        gravarELimpar();

        assertEquals("TESTE-Três", entityManager.find(Exame.class, id).getNome());
        recusa("Já existe outro exame com este nome.", () -> service.editar(id, "TESTE-Um"));
    }

    @Test
    void recusaEditarExameQueJaEstaEmLaudo() {
        Exame exame = service.cadastrar("TESTE-No laudo");
        entityManager.persist(new Laudo(amostraCom(exame), "Normal", null, List.of(exame)));
        gravarELimpar();

        recusa("Este exame já está em um laudo emitido e não pode ser alterado.",
                () -> service.editar(exame.getId(), "TESTE-Outro nome"));
    }

    @Test
    void removeExameSemUsoERecusaExamePedido() {
        Long semUso = service.cadastrar("TESTE-Sem uso").getId();
        Exame pedido = service.cadastrar("TESTE-Pedido");
        amostraCom(pedido);
        service.remover(semUso);
        gravarELimpar();

        assertNull(entityManager.find(Exame.class, semUso));
        recusa("Este exame já foi pedido em uma amostra e não pode ser removido.",
                () -> service.remover(pedido.getId()));
    }
}
