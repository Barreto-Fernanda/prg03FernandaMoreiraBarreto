package br.com.ifba.amostra.service;

// Entidade tratada aqui
import br.com.ifba.amostra.entity.Exame;
// Tipo da lista que a busca devolve
import java.util.List;

// Contrato do Service de Exame: diz o que pode ser feito, sem dizer como
public interface ExameIService {

    // Cadastra um exame novo
    Exame cadastrar(String nome);

    // Muda os dados de um exame que já existe
    Exame editar(Long id, String nome);

    // Remove o exame, se ele ainda não foi usado
    void remover(Long id);

    // Busca pelo nome; com o texto vazio, devolve todos
    List<Exame> listar(String texto);
}
