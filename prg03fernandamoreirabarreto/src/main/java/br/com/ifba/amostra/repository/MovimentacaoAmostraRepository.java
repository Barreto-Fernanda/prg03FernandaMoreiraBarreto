package br.com.ifba.amostra.repository;

// Entidade que este repositório consulta
import br.com.ifba.amostra.entity.MovimentacaoAmostra;
// Tipo da lista que a consulta devolve
import java.util.List;
// Interface "vazia" do Spring Data: só existem os métodos que nós escrevermos
import org.springframework.data.repository.Repository;

// RF08: consulta do histórico.
// Estende Repository e não JpaRepository de propósito: assim não existem save nem delete
// aqui, e ninguém altera ou apaga o histórico por este caminho (RNF03)
public interface MovimentacaoAmostraRepository extends Repository<MovimentacaoAmostra, Long> {

    // Todas as movimentações de uma amostra, da mais antiga para a mais nova.
    // O id desempata se duas tiverem a mesma data/hora
    List<MovimentacaoAmostra> findByAmostraIdOrderByDataHoraAscIdAsc(Long amostraId);
}
