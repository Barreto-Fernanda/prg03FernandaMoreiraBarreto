package br.com.ifba.amostra.controller;

// Entidade tratada aqui
import br.com.ifba.amostra.entity.Exame;
// Contrato do Service: o Controller só conhece a interface, nunca a classe ExameService
import br.com.ifba.amostra.service.ExameIService;
// Tipo da lista que a busca devolve
import java.util.List;
// Lombok: gera o construtor com todos os atributos final
import lombok.RequiredArgsConstructor;
// Registra esta classe no Spring como a camada de CONTROLE
import org.springframework.stereotype.Controller;

// Controller de Exame: recebe da tela e encaminha ao Service, sem regra nenhuma
@Controller
@RequiredArgsConstructor
public class ExameController implements ExameIController {

    private final ExameIService service;

    @Override
    public Exame cadastrar(String nome) {
        return service.cadastrar(nome);
    }

    @Override
    public Exame editar(Long id, String nome) {
        return service.editar(id, nome);
    }

    @Override
    public void remover(Long id) {
        service.remover(id);
    }

    @Override
    public List<Exame> listar(String texto) {
        return service.listar(texto);
    }
}
