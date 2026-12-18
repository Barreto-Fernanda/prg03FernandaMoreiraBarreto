package br.com.ifba.perfil.controller;

// Entidade devolvida pelo Controller
import br.com.ifba.perfil.entity.Perfil;
// Tipo da lista que a consulta devolve
import java.util.List;

// Contrato do Controller de Perfil: as telas conhecem só esta interface
public interface PerfilIController {

    // Perfis que podem ser escolhidos no cadastro de usuário
    List<Perfil> listar();
}
