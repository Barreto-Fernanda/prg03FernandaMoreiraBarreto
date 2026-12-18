package br.com.ifba.amostra.repository;

// Entidade principal do teste
import br.com.ifba.amostra.entity.Amostra;
// O outro lado da relação 2
import br.com.ifba.exame.entity.Exame;
// Toda amostra precisa de um paciente
import br.com.ifba.paciente.entity.Paciente;
// Tipo da lista usada nas comparações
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
// Repositório do Spring Data para Paciente
import br.com.ifba.paciente.repository.PacienteRepository;
// Repositório do Spring Data para Exame
import br.com.ifba.exame.repository.ExameRepository;

// Testa a relação 2 (Amostra N—N Exame) contra o MySQL de verdade.
// ATENÇÃO: precisa do MySQL ligado e do application.properties real.
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class AmostraExameTest {

    @Autowired
    private AmostraRepository amostraRepository;

    @Autowired
    private PacienteRepository pacienteRepository;

    @Autowired
    private ExameRepository exameRepository;

    @Autowired
    private TestEntityManager entityManager;

    // Grava um paciente com CPF que não se repete (o banco exige CPF único)
    private Paciente novoPaciente() {
        String cpf = String.format("%011d", Math.floorMod(System.nanoTime(), 100_000_000_000L));
        return pacienteRepository.save(new Paciente("Paciente Teste", cpf));
    }

    // Manda tudo para o banco e esvazia a memória do Hibernate:
    // assim a próxima busca lê mesmo do MySQL
    private void gravarELimpar() {
        entityManager.flush();
        entityManager.clear();
    }

    // Busca a amostra no banco e devolve os nomes dos exames dela, em ordem alfabética
    private List<String> nomesDosExames(Long idAmostra) {
        return amostraRepository.findById(idAmostra).orElseThrow()
                .getExames().stream().map(Exame::getNome).sorted().toList();
    }

    // RF03: uma amostra com vários exames, e o mesmo exame em duas amostras (N—N)
    @Test
    void amostrasPodemTerVariosExamesECompartilharOMesmoExame() {
        Exame exameA = exameRepository.save(new Exame("TESTE-Exame A"));
        Exame exameB = exameRepository.save(new Exame("TESTE-Exame B"));
        Paciente paciente = novoPaciente();

        Amostra sangue = new Amostra("Sangue", paciente);
        sangue.adicionarExame(exameA);
        sangue.adicionarExame(exameB);
        Amostra urina = new Amostra("Urina", paciente);
        urina.adicionarExame(exameA); // o mesmo exame da outra amostra

        Long idSangue = amostraRepository.save(sangue).getId();
        Long idUrina = amostraRepository.save(urina).getId();
        gravarELimpar();

        assertEquals(List.of("TESTE-Exame A", "TESTE-Exame B"), nomesDosExames(idSangue));
        assertEquals(List.of("TESTE-Exame A"), nomesDosExames(idUrina));
    }

    // Adicionar duas vezes o mesmo exame não duplica nem dá erro de chave no banco
    @Test
    void exameRepetidoEntraUmaVezSo() {
        Exame exame = exameRepository.save(new Exame("TESTE-Exame A"));
        Amostra amostra = new Amostra("Sangue", novoPaciente());
        amostra.adicionarExame(exame);
        amostra.adicionarExame(exame);

        Long id = amostraRepository.save(amostra).getId();
        gravarELimpar();

        assertEquals(List.of("TESTE-Exame A"), nomesDosExames(id));
    }

    // A lista devolvida é uma cópia: mexer nela não muda a amostra
    @Test
    void alterarAListaDevolvidaNaoMudaAAmostra() {
        Amostra amostra = new Amostra("Sangue", novoPaciente());
        amostra.adicionarExame(new Exame("TESTE-Exame A"));

        amostra.getExames().clear();

        assertEquals(1, amostra.getExames().size());
    }
}
