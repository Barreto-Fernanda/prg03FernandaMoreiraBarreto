package br.com.ifba.perfil.repository;

// Entidade que este repositório grava e busca
import br.com.ifba.perfil.entity.Perfil;
// Tipo da lista que a consulta devolve
import java.util.List;
// Interface do Spring Data que já traz save, findById, findAll...
import org.springframework.data.jpa.repository.JpaRepository;

// O Spring Data cria a implementação sozinho; Long é o tipo do id
public interface PerfilRepository extends JpaRepository<Perfil, Long> {

    // Todos os perfis, na ordem em que foram criados (é a ordem da caixa de escolha)
    List<Perfil> findAllByOrderByIdAsc();

    // Perfil pelo nome exato; devolve null se não existir
    Perfil findByNome(String nome);
}
