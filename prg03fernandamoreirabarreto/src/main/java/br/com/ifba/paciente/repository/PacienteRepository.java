package br.com.ifba.paciente.repository;

// Entidade que este repositório grava e busca
import br.com.ifba.paciente.entity.Paciente;
// Tipo da lista que a consulta devolve
import java.util.List;
// Interface do Spring Data que já traz save, findById, findAll...
import org.springframework.data.jpa.repository.JpaRepository;

// O Spring Data cria a implementação sozinho; Long é o tipo do id
public interface PacienteRepository extends JpaRepository<Paciente, Long> {

    // O Spring Data monta as consultas a partir do nome dos métodos

    // Pacientes cujo nome contém o texto, em ordem alfabética
    List<Paciente> findByNomeContainingIgnoreCaseOrderByNomeAsc(String texto);

    // Já existe alguém com este CPF? (usado no cadastro)
    boolean existsByCpf(String cpf);

    // Já existe OUTRO paciente com este CPF? (usado na edição)
    boolean existsByCpfAndIdNot(String cpf, Long id);
}
