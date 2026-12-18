package br.com.ifba.perfil.service;

// Entidade devolvida pelo Service
import br.com.ifba.perfil.entity.Perfil;
// Tipo da lista que a consulta devolve
import java.util.List;

// Contrato do Service de Perfil: o Controller conhece só esta interface
public interface PerfilIService {

    // Perfis que podem ser escolhidos no cadastro de usuário
    List<Perfil> listar();
}
