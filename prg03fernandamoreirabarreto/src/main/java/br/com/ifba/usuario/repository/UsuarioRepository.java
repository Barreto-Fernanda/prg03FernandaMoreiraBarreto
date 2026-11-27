package br.com.ifba.usuario.repository;

// Entidade que este repositório guarda e consulta
import br.com.ifba.usuario.entity.Usuario;
// Tipo da lista que a busca por nome devolve
import java.util.List;
// Interface do Spring Data que já traz salvar, buscar, listar e remover prontos
import org.springframework.data.jpa.repository.JpaRepository;

// Repositório de Usuario: é só uma interface, sem nenhuma classe e nenhum corpo de método.
// O Spring Data escreve a implementação ao subir a aplicação.
// <Usuario, Long>: a entidade e o tipo da chave primária (o id)
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    // Consulta derivada do nome: find + By + Login = "WHERE login = ?"
    // Devolve null se não existir ninguém com esse login
    Usuario findByLogin(String login);

    // exists não traz o usuário do banco, só responde sim ou não (mais barato que buscar tudo)
    boolean existsByLogin(String login);

    // Mesmo teste, mas ignorando um id: serve para a EDIÇÃO, em que manter o próprio login não é repetição.
    // IdNot = "AND id <> ?"
    boolean existsByLoginAndIdNot(String login, Long id);

    // Nome que CONTÉM o texto (Containing), sem diferenciar maiúsculas (IgnoreCase), em ordem alfabética
    List<Usuario> findByNomeContainingIgnoreCaseOrderByNomeAsc(String texto);
}