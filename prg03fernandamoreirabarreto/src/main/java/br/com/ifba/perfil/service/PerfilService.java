package br.com.ifba.perfil.service;

// Entidade devolvida pelo Service
import br.com.ifba.perfil.entity.Perfil;
// Repositório do Spring Data para Perfil
import br.com.ifba.perfil.repository.PerfilRepository;
// Tipo da lista que a consulta devolve
import java.util.List;
// Lombok: gera o construtor com todos os atributos final
import lombok.RequiredArgsConstructor;
// Registra esta classe no Spring como a camada de REGRAS DE NEGÓCIO
import org.springframework.stereotype.Service;
// Só leitura no banco: o Service de Perfil não grava nada
import org.springframework.transaction.annotation.Transactional;

// Service de Perfil: os perfis são fixos (vêm da migration V6), então aqui só se lista
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PerfilService implements PerfilIService {

    // Repositório entregue pelo Spring no construtor
    private final PerfilRepository perfilRepository;

    @Override
    public List<Perfil> listar() {
        return perfilRepository.findAllByOrderByIdAsc();
    }
}
