package br.com.ifba.usuario.dao;

// Entidade com a qual este contrato trabalha
import br.com.ifba.usuario.entity.Usuario;
// Tipo da lista que as buscas devolvem
import java.util.List;

// Contrato do acesso a dados de Usuario: é só o que o Service precisa, sete métodos.
// Quem cumpre: o UsuarioRepositoryAdapter (produção) e o FakeUsuarioDao (testes).
public interface UsuarioIDao {

    Usuario save(Usuario usuario);
    Usuario update(Usuario usuario);
    void delete(Usuario usuario);
    Usuario findById(Long id);
    List<Usuario> findAll();

    // Busca pelo login; devolve null se não existir
    Usuario findByLogin(String login);

    // Busca os usuários cujo nome CONTÉM o texto (sem diferenciar maiúsculas)
    List<Usuario> findByNome(String texto);

    // "default" = método com corpo dentro da interface: quem implementa só precisa
    // reescrever se quiser. O FakeDao usa estas versões (via findByLogin, sem banco);
    // o adapter reescreve com uma consulta EXISTS, que não traz o usuário inteiro.
    default boolean existsByLogin(String login) {
        return findByLogin(login) != null;
    }

    // Mesmo teste ignorando um id: na edição, manter o próprio login não é repetição
    default boolean existsByLoginAndIdNot(String login, Long id) {
        Usuario existente = findByLogin(login);
        return existente != null && !existente.getId().equals(id);
    }
}