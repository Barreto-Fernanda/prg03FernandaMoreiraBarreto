package br.com.ifba.amostra.service;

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
// Quem está fazendo a ação
import br.com.ifba.usuario.entity.Usuario;
// Tipo mais geral de coleção: aceita tanto List quanto Set
import java.util.Collection;
// Tipo da lista que as consultas devolvem
import java.util.List;
// "Caixa" que pode vir vazia, usada na busca do laudo
import java.util.Optional;

// Contrato do Service de Amostra: é a única coisa que o Controller conhece desta camada.
// A interface diz O QUE o Service faz; a classe AmostraService diz COMO
public interface AmostraIService {

    // RF01, RF02 e RF03: cadastra a amostra com status "Recebida" e os exames pedidos
    Amostra cadastrar(String tipo, Paciente paciente, Collection<Exame> exames, Usuario atendente);

    // Corrige os dados de uma amostra que ainda está "Recebida"
    Amostra editar(Long amostraId, String tipo, Paciente paciente, Collection<Exame> exames,
            Usuario usuario);

    // RF04: leva a amostra para o próximo status da sequência
    Amostra avancarStatus(Long amostraId, Usuario usuario);

    // RF05: marca a amostra como "Rejeitada"
    Amostra rejeitar(Long amostraId, Usuario usuario);

    // RF06: muda para um status escolhido, recusando se a mudança não for permitida
    Amostra alterarStatus(Long amostraId, StatusAmostra novoStatus, Usuario usuario);

    // RF09: emite o laudo e muda a amostra para "Laudo Liberado"
    Laudo emitirLaudo(Long amostraId, String resultado, Collection<Exame> examesRealizados,
            Usuario responsavel);

    // RF08: histórico da amostra, em ordem cronológica
    List<MovimentacaoAmostra> consultarHistorico(Long amostraId);

    // RF10: amostras de um status; com null, devolve todas
    List<Amostra> listarPorStatus(StatusAmostra status);

    // Exames pedidos para uma amostra (a tela de laudo mostra esta lista)
    List<Exame> listarExamesDaAmostra(Long amostraId);

    // Laudo de uma amostra; vem vazio se ainda não foi emitido
    Optional<Laudo> buscarLaudo(Long amostraId);

    // Opções para a tela de cadastro
    List<Paciente> listarPacientes();

    List<Exame> listarExames();
}
