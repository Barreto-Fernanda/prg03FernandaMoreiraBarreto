package br.com.ifba.amostra.controller;

// Entidade principal do ciclo de vida
import br.com.ifba.amostra.entity.Amostra;
// Exames pedidos e realizados
import br.com.ifba.amostra.entity.Exame;
// Documento final da análise
import br.com.ifba.amostra.entity.Laudo;
// Cada linha do histórico
import br.com.ifba.amostra.entity.MovimentacaoAmostra;
// Dono da amostra
import br.com.ifba.amostra.entity.Paciente;
// Status possíveis da amostra
import br.com.ifba.amostra.enums.StatusAmostra;
// Contrato do Service: o Controller só conhece a interface, nunca a classe AmostraService
import br.com.ifba.amostra.service.AmostraIService;
// Quem está fazendo a ação
import br.com.ifba.usuario.entity.Usuario;
// Tipo mais geral de coleção: aceita tanto List quanto Set
import java.util.Collection;
// Tipo da lista que as consultas devolvem
import java.util.List;
// "Caixa" que pode vir vazia, usada na busca do laudo
import java.util.Optional;
// Lombok: gera o construtor com todos os atributos final
import lombok.RequiredArgsConstructor;
// Registra esta classe no Spring como a camada de CONTROLE
import org.springframework.stereotype.Controller;

// Controller de Amostra: recebe da tela e encaminha ao Service.
// Não valida nem altera nada, igual ao UsuarioController
@Controller
@RequiredArgsConstructor
public class AmostraController implements AmostraIController {

    private final AmostraIService service;

    @Override
    public Amostra cadastrar(String tipo, Paciente paciente, Collection<Exame> exames,
            Usuario atendente) {
        return service.cadastrar(tipo, paciente, exames, atendente);
    }

    @Override
    public Amostra editar(Long amostraId, String tipo, Paciente paciente,
            Collection<Exame> exames, Usuario usuario) {
        return service.editar(amostraId, tipo, paciente, exames, usuario);
    }

    @Override
    public Amostra avancarStatus(Long amostraId, Usuario usuario) {
        return service.avancarStatus(amostraId, usuario);
    }

    @Override
    public Amostra rejeitar(Long amostraId, Usuario usuario) {
        return service.rejeitar(amostraId, usuario);
    }

    @Override
    public Amostra alterarStatus(Long amostraId, StatusAmostra novoStatus, Usuario usuario) {
        return service.alterarStatus(amostraId, novoStatus, usuario);
    }

    @Override
    public Laudo emitirLaudo(Long amostraId, String resultado, Collection<Exame> examesRealizados,
            Usuario responsavel) {
        return service.emitirLaudo(amostraId, resultado, examesRealizados, responsavel);
    }

    @Override
    public List<MovimentacaoAmostra> consultarHistorico(Long amostraId) {
        return service.consultarHistorico(amostraId);
    }

    @Override
    public List<Amostra> listarPorStatus(StatusAmostra status) {
        return service.listarPorStatus(status);
    }

    @Override
    public List<Exame> listarExamesDaAmostra(Long amostraId) {
        return service.listarExamesDaAmostra(amostraId);
    }

    @Override
    public Optional<Laudo> buscarLaudo(Long amostraId) {
        return service.buscarLaudo(amostraId);
    }

    @Override
    public List<Paciente> listarPacientes() {
        return service.listarPacientes();
    }

    @Override
    public List<Exame> listarExames() {
        return service.listarExames();
    }
}
