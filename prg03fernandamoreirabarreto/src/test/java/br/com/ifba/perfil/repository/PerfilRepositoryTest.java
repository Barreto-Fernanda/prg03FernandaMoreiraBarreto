package br.com.ifba.perfil.repository;

// Entidade testada
import br.com.ifba.perfil.entity.Perfil;
// Service de Perfil, montado à mão com o repositório do teste
import br.com.ifba.perfil.service.PerfilService;
// Usuário que recebe o perfil
import br.com.ifba.usuario.entity.Usuario;
// Repositório de Usuario, com a busca por perfil
import br.com.ifba.usuario.repository.UsuarioRepository;
// Tipo da lista que as consultas devolvem
import java.util.List;
// Marca um método como teste
import org.junit.jupiter.api.Test;
// Pede ao Spring os objetos que o teste usa
import org.springframework.beans.factory.annotation.Autowired;
// Usa o MySQL de verdade, e não um banco em memória
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
// Sobe só a parte de banco do Spring; cada teste é desfeito no final (rollback)
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
// Grava no banco e esquece os objetos, para a leitura vir mesmo do banco
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
// Confere se dois valores são iguais
import static org.junit.jupiter.api.Assertions.assertEquals;
// Confere se uma condição é verdadeira
import static org.junit.jupiter.api.Assertions.assertTrue;

// Relação 9: vários usuários para um perfil (migration V6)
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class PerfilRepositoryTest {

    @Autowired
    private PerfilRepository perfilRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private TestEntityManager em;

    // Usuário com CPF e login que não se repetem entre os testes
    private Usuario novoUsuario(String nome, Perfil perfil) {
        long unico = System.nanoTime();
        String cpf = String.format("%011d", Math.floorMod(unico, 100_000_000_000L));
        Usuario usuario = new Usuario(nome, cpf, "perfil_" + unico, "Senha123");
        usuario.setPerfil(perfil);
        return usuarioRepository.save(usuario);
    }

    @Test
    void migrationCriaOsTresPerfisNaOrdem() {
        List<String> nomes = new PerfilService(perfilRepository).listar().stream()
                .map(Perfil::getNome).toList();

        assertEquals(List.of("Atendente", "Técnico de Laboratório", "Responsável Técnico"),
                nomes.subList(0, 3));
    }

    @Test
    void usuarioGuardaOPerfilNoBanco() {
        Perfil tecnico = perfilRepository.findByNome("Técnico de Laboratório");
        Long id = novoUsuario("Téo Perfil", tecnico).getId();
        em.flush();
        em.clear(); // a próxima leitura vem do banco, e não da memória

        Usuario lido = usuarioRepository.findById(id).orElseThrow();

        assertEquals("Técnico de Laboratório", lido.getPerfil().getNome());
    }

    @Test
    void buscaPorPerfilTrazSoUsuariosDaquelePerfil() {
        Perfil responsavel = perfilRepository.findByNome("Responsável Técnico");
        Perfil atendente = perfilRepository.findByNome("Atendente");
        Usuario rita = novoUsuario("Rita Perfil", responsavel);
        Usuario ana = novoUsuario("Ana Perfil", atendente);
        em.flush();

        List<Usuario> resultado = usuarioRepository.findByPerfilOrderByNomeAsc(responsavel);

        assertTrue(resultado.contains(rita));
        assertTrue(!resultado.contains(ana));
        assertTrue(resultado.stream()
                .allMatch(u -> u.getPerfil().getId().equals(responsavel.getId())));
    }
}
