package br.com.ifba.amostra.repository;

// Todo laudo precisa de uma amostra
import br.com.ifba.amostra.entity.Amostra;
// Exame realizado
import br.com.ifba.amostra.entity.Exame;
// Entidade principal do teste
import br.com.ifba.amostra.entity.Laudo;
// Toda amostra precisa de um paciente
import br.com.ifba.amostra.entity.Paciente;
// Responsável técnico que emitiu
import br.com.ifba.usuario.entity.Usuario;
// Tipo da lista usada na comparação
import java.util.List;
// @Test marca cada método como um teste que o JUnit executa
import org.junit.jupiter.api.Test;
// Pede ao Spring que entregue os objetos prontos (injeção de dependência)
import org.springframework.beans.factory.annotation.Autowired;
// Com Replace.NONE o teste usa o MySQL de verdade, e não um banco em memória
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
// Sobe só a persistência; cada teste é desfeito no final e nada fica no banco
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
// Permite gravar e desligar os objetos do banco
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
// Verifica se dois valores são iguais
import static org.junit.jupiter.api.Assertions.assertEquals;

// A tela lê o laudo depois que a conexão com o banco já fechou. Por isso a busca precisa
// trazer de uma vez tudo o que a tela mostra: os exames e o responsável.
// ATENÇÃO: precisa do MySQL ligado e do application.properties real.
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class LaudoLidoPelaTelaTest {

    @Autowired
    private LaudoRepository laudoRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void laudoTrazExamesEResponsavelMesmoDesligadoDoBanco() {
        String cpf = String.format("%011d", Math.floorMod(System.nanoTime(), 100_000_000_000L));
        Usuario responsavel = entityManager.persist(
                new Usuario("Rita Responsável", cpf, "teste_" + cpf, "Senha123"));
        Paciente paciente = entityManager.persist(new Paciente("Paciente Teste", cpf));
        Exame exame = entityManager.persist(new Exame("TESTE-Exame A"));
        Amostra amostra = entityManager.persist(new Amostra("Sangue", paciente));
        laudoRepository.save(new Laudo(amostra, "Normal", responsavel, List.of(exame)));
        entityManager.flush();
        entityManager.clear();

        Laudo laudo = laudoRepository.findByAmostraId(amostra.getId()).orElseThrow();
        // Desliga o laudo do banco, como acontece quando ele chega na tela
        entityManager.clear();

        assertEquals("Rita Responsável", laudo.getResponsavel().getNome());
        assertEquals(List.of(exame), laudo.getExames());
    }
}
