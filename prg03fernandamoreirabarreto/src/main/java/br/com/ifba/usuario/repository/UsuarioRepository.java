package br.com.ifba.usuario.repository;

// Entidade que este repositório guarda e consulta
import br.com.ifba.usuario.entity.Usuario;
// Perfil usado como filtro na busca por perfil
import br.com.ifba.perfil.entity.Perfil;
// Tipo da lista que as buscas devolvem
import java.util.List;
// Interface do Spring Data que já traz salvar, buscar, listar e remover prontos
import org.springframework.data.jpa.repository.JpaRepository;
// Anotação que permite escrever a consulta à mão, em JPQL, quando o nome derivado ficaria ilegível
import org.springframework.data.jpa.repository.Query;
// Anotação que liga um parâmetro do método (perfil, trecho) ao nome usado dentro da consulta (:perfil, :trecho)
import org.springframework.data.repository.query.Param;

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

    // Usuários de um perfil, em ordem alfabética: find + By + Perfil = "WHERE perfil_id = ?"
    List<Usuario> findByPerfilOrderByNomeAsc(Perfil perfil);

    // CONSULTA COM @Query: usuários de um perfil cujo nome contém um trecho, em ordem alfabética.
    // Duas condições + ordenação. Como consulta derivada o nome seria
    // findByPerfilAndNomeContainingIgnoreCaseOrderByNomeAsc: comprido e difícil de ler.
    // Com @Query o nome do método diz o QUE é buscado, e a consulta (JPQL) diz COMO.
    // JPQL usa o nome da CLASSE (Usuario) e dos ATRIBUTOS (perfil, nome), não os da tabela.
    // LOWER dos dois lados: compara sem diferenciar maiúsculas.
    // CONCAT('%', :trecho, '%'): o % significa "qualquer coisa", então acha o trecho em qualquer posição.
    @Query("SELECT u FROM Usuario u "
            + "WHERE u.perfil = :perfil "
            + "AND LOWER(u.nome) LIKE LOWER(CONCAT('%', :trecho, '%')) "
            + "ORDER BY u.nome ASC")
    List<Usuario> buscarPorPerfilENome(@Param("perfil") Perfil perfil, @Param("trecho") String trecho);
}