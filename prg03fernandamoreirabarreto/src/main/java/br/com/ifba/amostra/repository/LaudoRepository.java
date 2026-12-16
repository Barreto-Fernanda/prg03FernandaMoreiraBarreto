package br.com.ifba.amostra.repository;

// Entidade que este repositório grava e busca
import br.com.ifba.amostra.entity.Laudo;
// "Caixa" que pode vir vazia: evita devolver null quando não há laudo
import java.util.Optional;
// Interface do Spring Data que já traz save, findById, findAll...
import org.springframework.data.jpa.repository.JpaRepository;

// O Spring Data cria a implementação sozinho; Long é o tipo do id
public interface LaudoRepository extends JpaRepository<Laudo, Long> {

    // O laudo de uma amostra; vem vazio se ela ainda não tem laudo.
    // O Spring Data monta a consulta a partir do nome do método
    Optional<Laudo> findByAmostraId(Long amostraId);
}
