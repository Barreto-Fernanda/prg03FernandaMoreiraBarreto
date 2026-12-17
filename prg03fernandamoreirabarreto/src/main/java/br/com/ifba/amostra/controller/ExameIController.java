package br.com.ifba.amostra.controller;

// Entidade tratada aqui
import br.com.ifba.amostra.entity.Exame;
// Tipo da lista que a busca devolve
import java.util.List;

// Contrato do Controller de Exame: é a única coisa que a tela conhece
public interface ExameIController {

    // Cadastra um exame novo
    Exame cadastrar(String nome);

    // Muda os dados de um exame que já existe
    Exame editar(Long id, String nome);

    // Remove o exame, se ele ainda não foi usado
    void remover(Long id);

    // Busca pelo nome; com o texto vazio, devolve todos
    List<Exame> listar(String texto);
}
