package br.com.ifba.amostra.repository;

// Entidade que este repositório grava e busca
import br.com.ifba.amostra.entity.Exame;
// Tipo da lista que a consulta devolve
import java.util.List;
// Interface do Spring Data que já traz save, findById, findAll...
import org.springframework.data.jpa.repository.JpaRepository;

// O Spring Data cria a implementação sozinho; Long é o tipo do id
public interface ExameRepository extends JpaRepository<Exame, Long> {

    // O Spring Data monta as consultas a partir do nome dos métodos

    // Exames cujo nome contém o texto, em ordem alfabética
    List<Exame> findByNomeContainingIgnoreCaseOrderByNomeAsc(String texto);

    // Já existe um exame com este nome? (usado no cadastro)
    boolean existsByNomeIgnoreCase(String nome);

    // Já existe OUTRO exame com este nome? (usado na edição)
    boolean existsByNomeIgnoreCaseAndIdNot(String nome, Long id);
}
