package br.com.ifba.paciente.controller;

// Entidade tratada aqui
import br.com.ifba.paciente.entity.Paciente;
// Contrato do Service: o Controller só conhece a interface, nunca a classe PacienteService
import br.com.ifba.paciente.service.PacienteIService;
// Tipo da lista que a busca devolve
import java.util.List;
// Lombok: gera o construtor com todos os atributos final
import lombok.RequiredArgsConstructor;
// Registra esta classe no Spring como a camada de CONTROLE
import org.springframework.stereotype.Controller;

// Controller de Paciente: recebe da tela e encaminha ao Service, sem regra nenhuma
@Controller
@RequiredArgsConstructor
public class PacienteController implements PacienteIController {

    private final PacienteIService service;

    @Override
    public Paciente cadastrar(String nome, String cpf) {
        return service.cadastrar(nome, cpf);
    }

    @Override
    public Paciente editar(Long id, String nome, String cpf) {
        return service.editar(id, nome, cpf);
    }

    @Override
    public void remover(Long id) {
        service.remover(id);
    }

    @Override
    public List<Paciente> listar(String texto) {
        return service.listar(texto);
    }
}
