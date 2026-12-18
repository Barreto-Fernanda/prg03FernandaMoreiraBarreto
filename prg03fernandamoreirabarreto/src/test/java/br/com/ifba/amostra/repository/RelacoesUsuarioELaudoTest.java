package br.com.ifba.amostra.repository;

// Amostra registrada por um atendente
import br.com.ifba.amostra.entity.Amostra;
// Exames realizados que entram no laudo
import br.com.ifba.exame.entity.Exame;
// Laudo emitido por um responsável técnico
import br.com.ifba.laudo.entity.Laudo;
// Cada linha do histórico
import br.com.ifba.amostra.entity.MovimentacaoAmostra;
// Toda amostra precisa de um paciente
import br.com.ifba.paciente.entity.Paciente;
// Status usados nos testes
import br.com.ifba.amostra.enums.StatusAmostra;
// Usuário do sistema
import br.com.ifba.usuario.entity.Usuario;
// Busca o perfil pelo nome (os perfis vêm da migration V6)
import br.com.ifba.perfil.repository.PerfilRepository;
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
// Permite gravar, forçar o envio ao banco e limpar a memória do Hibernate
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
// Verifica se dois valores são iguais
import static org.junit.jupiter.api.Assertions.assertEquals;
// Repositório do Spring Data para Laudo
import br.com.ifba.laudo.repository.LaudoRepository;

// Testa as relações 5 a 8 contra o MySQL de verdade.
// ATENÇÃO: precisa do MySQL ligado e do application.properties real.
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class RelacoesUsuarioELaudoTest {

    // Contador que ajuda a gerar CPFs e logins que nunca se repetem
    private static long contador = 0;

    @Autowired
    private AmostraRepository amostraRepository;

    @Autowired
    private LaudoRepository laudoRepository;

    @Autowired
    private MovimentacaoAmostraRepository movimentacaoRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private PerfilRepository perfilRepository;

    // CPF de 11 dígitos que não se repete
    private String cpfUnico() {
        return String.format("%011d",
                Math.floorMod(System.nanoTime() + contador++, 100_000_000_000L));
    }

    // Grava um usuário com o perfil informado
    private Usuario novoUsuario(String nome, String nomePerfil) {
        String cpf = cpfUnico();
        Usuario usuario = new Usuario(nome, cpf, "teste_" + cpf, "Senha123");
        usuario.setPerfil(perfilRepository.findByNome(nomePerfil));
        return entityManager.persist(usuario);
    }

    // Grava uma amostra registrada pelo atendente informado
    private Amostra novaAmostra(Usuario atendente) {
        Paciente paciente = entityManager.persist(new Paciente("Paciente Teste", cpfUnico()));
        return amostraRepository.save(new Amostra("Sangue", paciente, atendente));
    }

    // Manda tudo para o banco e esvazia a memória do Hibernate:
    // assim a próxima busca lê mesmo do MySQL
    private void gravarELimpar() {
        entityManager.flush();
        entityManager.clear();
    }

    // Relação 5: a amostra guarda quem a registrou
    @Test
    void amostraGuardaOAtendenteQueRegistrou() {
        Long id = novaAmostra(novoUsuario("Ana Atendente", "Atendente")).getId();
        gravarELimpar();

        Amostra lida = amostraRepository.findById(id).orElseThrow();

        assertEquals("Ana Atendente", lida.getAtendente().getNome());
    }

    // Relação 6: cada linha do histórico guarda quem fez aquela mudança
    @Test
    void historicoGuardaQuemFezCadaMudanca() {
        Amostra amostra = novaAmostra(novoUsuario("Ana Atendente", "Atendente"));
        amostra.alterarStatus(StatusAmostra.EM_ANALISE, novoUsuario("Téo Técnico", "Técnico de Laboratório"));
        gravarELimpar();

        List<String> nomes = movimentacaoRepository
                .findByAmostraIdOrderByDataHoraAscIdAsc(amostra.getId()).stream()
                .map(MovimentacaoAmostra::getUsuario).map(Usuario::getNome).toList();

        assertEquals(List.of("Ana Atendente", "Téo Técnico"), nomes);
    }

    // Relações 7 e 8: o laudo guarda quem emitiu e os exames realizados
    @Test
    void laudoGuardaResponsavelEExamesRealizados() {
        Amostra amostra = novaAmostra(novoUsuario("Ana Atendente", "Atendente"));
        Usuario responsavel = novoUsuario("Rita Responsável", "Responsável Técnico");
        Exame exameA = entityManager.persist(new Exame("TESTE-Exame A"));
        Exame exameB = entityManager.persist(new Exame("TESTE-Exame B"));
        laudoRepository.save(new Laudo(amostra, "Normal", responsavel, List.of(exameA, exameB)));
        gravarELimpar();

        Laudo lido = laudoRepository.findByAmostraId(amostra.getId()).orElseThrow();

        assertEquals("Rita Responsável", lido.getResponsavel().getNome());
        assertEquals(List.of("TESTE-Exame A", "TESTE-Exame B"),
                lido.getExames().stream().map(Exame::getNome).sorted().toList());
    }

    // Relação 8 (N—N): o mesmo exame pode aparecer em laudos diferentes
    @Test
    void mesmoExamePodeAparecerEmDoisLaudos() {
        Usuario atendente = novoUsuario("Ana Atendente", "Atendente");
        Usuario responsavel = novoUsuario("Rita Responsável", "Responsável Técnico");
        Exame exame = entityManager.persist(new Exame("TESTE-Exame A"));
        Amostra primeira = novaAmostra(atendente);
        Amostra segunda = novaAmostra(atendente);
        laudoRepository.save(new Laudo(primeira, "Normal", responsavel, List.of(exame)));
        laudoRepository.save(new Laudo(segunda, "Alterado", responsavel, List.of(exame)));
        gravarELimpar();

        for (Amostra amostra : List.of(primeira, segunda)) {
            Laudo lido = laudoRepository.findByAmostraId(amostra.getId()).orElseThrow();
            assertEquals(List.of(exame), lido.getExames());
        }
    }
}
