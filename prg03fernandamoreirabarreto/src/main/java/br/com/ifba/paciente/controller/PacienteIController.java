package br.com.ifba.paciente.controller;

// Entidade tratada aqui
import br.com.ifba.paciente.entity.Paciente;
// Tipo da lista que a busca devolve
import java.util.List;

// Contrato do Controller de Paciente: é a única coisa que a tela conhece
public interface PacienteIController {

    // Cadastra um paciente novo
    Paciente cadastrar(String nome, String cpf);

    // Muda os dados de um paciente que já existe
    Paciente editar(Long id, String nome, String cpf);

    // Remove o paciente, se ele ainda não foi usado
    void remover(Long id);

    // Busca pelo nome; com o texto vazio, devolve todos
    List<Paciente> listar(String texto);
}
