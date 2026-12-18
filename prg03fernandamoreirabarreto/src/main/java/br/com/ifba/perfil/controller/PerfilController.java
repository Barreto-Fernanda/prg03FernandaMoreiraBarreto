package br.com.ifba.perfil.controller;

// Entidade devolvida pelo Controller
import br.com.ifba.perfil.entity.Perfil;
// Contrato do Service de Perfil
import br.com.ifba.perfil.service.PerfilIService;
// Tipo da lista que a consulta devolve
import java.util.List;
// Lombok: gera o construtor com todos os atributos final
import lombok.RequiredArgsConstructor;
// Registra esta classe no Spring como a camada CONTROLLER
import org.springframework.stereotype.Controller;

// Controller de Perfil: só repassa o pedido da tela para o Service
@Controller
@RequiredArgsConstructor
public class PerfilController implements PerfilIController {

    // Service entregue pelo Spring no construtor
    private final PerfilIService service;

    @Override
    public List<Perfil> listar() {
        return service.listar();
    }
}
