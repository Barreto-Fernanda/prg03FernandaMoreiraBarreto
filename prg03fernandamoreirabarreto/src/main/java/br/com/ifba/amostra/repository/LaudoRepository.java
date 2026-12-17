package br.com.ifba.amostra.repository;

// Entidade que este repositório grava e busca
import br.com.ifba.amostra.entity.Laudo;
// "Caixa" que pode vir vazia: evita devolver null quando não há laudo
import java.util.Optional;
// Diz quais relações devem vir carregadas junto com a consulta
import org.springframework.data.jpa.repository.EntityGraph;
// Interface do Spring Data que já traz save, findById, findAll...
import org.springframework.data.jpa.repository.JpaRepository;

// O Spring Data cria a implementação sozinho; Long é o tipo do id
public interface LaudoRepository extends JpaRepository<Laudo, Long> {

    // O laudo de uma amostra; vem vazio se ela ainda não tem laudo.
    // O Spring Data monta a consulta a partir do nome do método.
    // @EntityGraph: traz os exames e o responsável na mesma busca. Sem isso, a tela daria
    // erro ao ler os dois, porque a conexão com o banco já estaria fechada
    @EntityGraph(attributePaths = {"exames", "responsavel"})
    Optional<Laudo> findByAmostraId(Long amostraId);

    // O exame aparece em algum laudo? Se aparecer, o nome dele não pode mudar
    boolean existsByExamesId(Long exameId);
}
