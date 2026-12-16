package br.com.ifba.amostra.repository;

// Entidade que este repositório grava e busca
import br.com.ifba.amostra.entity.Paciente;
// Interface do Spring Data que já traz save, findById, findAll...
import org.springframework.data.jpa.repository.JpaRepository;

// O Spring Data cria a implementação sozinho; Long é o tipo do id
public interface PacienteRepository extends JpaRepository<Paciente, Long> {
}
