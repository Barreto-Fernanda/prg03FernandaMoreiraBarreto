package br.com.ifba.amostra.repository;

// Entidade que este repositório grava e busca
import br.com.ifba.amostra.entity.Amostra;
// Usado como filtro na busca por paciente
import br.com.ifba.paciente.entity.Paciente;
// Usado como filtro na busca por status
import br.com.ifba.amostra.enums.StatusAmostra;
// Tipo da lista que a consulta devolve
import java.util.List;
// Interface do Spring Data que já traz save, findById, findAll...
import org.springframework.data.jpa.repository.JpaRepository;

// O Spring Data cria a implementação sozinho; Long é o tipo do id
public interface AmostraRepository extends JpaRepository<Amostra, Long> {

    // Lado "N" da relação 1: todas as amostras de um paciente.
    // O Spring Data monta a consulta a partir do nome do método
    List<Amostra> findByPaciente(Paciente paciente);

    // RF10: amostras que estão em um status, da mais antiga para a mais nova
    List<Amostra> findByStatusOrderByIdAsc(StatusAmostra status);

    // O paciente tem alguma amostra? Se tiver, não pode ser removido
    boolean existsByPacienteId(Long pacienteId);

    // O exame foi pedido em alguma amostra? Se foi, não pode ser removido
    boolean existsByExamesId(Long exameId);
}
