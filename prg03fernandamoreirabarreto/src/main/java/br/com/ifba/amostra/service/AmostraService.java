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
// Status possíveis da amostra e a sequência entre eles
import br.com.ifba.amostra.enums.StatusAmostra;
// Grava e busca amostras
import br.com.ifba.amostra.repository.AmostraRepository;
// Busca os exames disponíveis
import br.com.ifba.amostra.repository.ExameRepository;
// Grava e busca laudos
import br.com.ifba.amostra.repository.LaudoRepository;
// Consulta o histórico
import br.com.ifba.amostra.repository.MovimentacaoAmostraRepository;
// Busca os pacientes cadastrados
import br.com.ifba.amostra.repository.PacienteRepository;
// Exceção de regra de negócio: a mensagem dela aparece na tela
import br.com.ifba.infrastructure.exception.NegocioException;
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
// Lombok: cria o atributo "log" sem escrevermos a declaração
import lombok.extern.slf4j.Slf4j;
// Define a ordem das listas (por nome, por id)
import org.springframework.data.domain.Sort;
// Registra esta classe no Spring como a camada de REGRAS DE NEGÓCIO
import org.springframework.stereotype.Service;
// Faz o método inteiro valer como uma operação só no banco: ou grava tudo, ou nada
import org.springframework.transaction.annotation.Transactional;

// Service de Amostra: decide se cada operação do ciclo de vida pode acontecer.
// Toda regra que falha lança NegocioException ANTES de mudar qualquer coisa.
// Nos logs aparece só o id da amostra: nunca dados do paciente nem o resultado do laudo.
// @Transactional(readOnly = true) vale para as consultas; os métodos que gravam
// têm o seu próprio @Transactional
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AmostraService implements AmostraIService {

    // Tamanhos máximos das colunas no banco (migration V4)
    private static final int TAMANHO_TIPO = 50;
    private static final int TAMANHO_RESULTADO = 2000;

    // Repositórios do Spring Data, entregues pelo Spring no construtor
    private final AmostraRepository amostraRepository;
    private final PacienteRepository pacienteRepository;
    private final ExameRepository exameRepository;
    private final MovimentacaoAmostraRepository movimentacaoRepository;
    private final LaudoRepository laudoRepository;

    // RF01, RF02 e RF03
    @Override
    @Transactional
    public Amostra cadastrar(String tipo, Paciente paciente, Collection<Exame> exames,
            Usuario atendente) {
        exigirUsuario(atendente);
        exigirDadosDaAmostra(tipo, paciente, exames);

        // O status "Recebida" e a primeira movimentação são criados pela própria Amostra
        Amostra amostra = new Amostra(tipo.trim(), paciente, atendente);
        exames.forEach(amostra::adicionarExame);
        Amostra salva = amostraRepository.save(amostra);
        log.info("Amostra {} cadastrada", salva.getId());
        return salva;
    }

    // Só dá para corrigir enquanto a amostra está "Recebida": depois que a análise começa,
    // mudar o paciente ou os exames quebraria a rastreabilidade
    @Override
    @Transactional
    public Amostra editar(Long amostraId, String tipo, Paciente paciente,
            Collection<Exame> exames, Usuario usuario) {
        exigirUsuario(usuario);
        Amostra amostra = buscarAmostra(amostraId);
        if (amostra.getStatus() != StatusAmostra.RECEBIDA) {
            throw new NegocioException("Só é possível editar uma amostra \"Recebida\". "
                    + "Status atual: " + amostra.getStatus().getDescricao() + ".");
        }
        exigirDadosDaAmostra(tipo, paciente, exames);

        // Não precisa de save: dentro da transação o Hibernate grava as mudanças sozinho
        amostra.setTipo(tipo.trim());
        amostra.setPaciente(paciente);
        amostra.trocarExames(exames);
        log.info("Amostra {} editada pelo usuário {}", amostraId, usuario.getId());
        return amostra;
    }

    // RF04
    @Override
    @Transactional
    public Amostra avancarStatus(Long amostraId, Usuario usuario) {
        Amostra amostra = buscarAmostra(amostraId);
        // Num status final não há próximo: avisa com a mensagem certa
        exigirNaoFinalizada(amostra);
        return alterarStatus(amostraId, amostra.getStatus().proximo(), usuario);
    }

    // RF05
    @Override
    @Transactional
    public Amostra rejeitar(Long amostraId, Usuario usuario) {
        return alterarStatus(amostraId, StatusAmostra.REJEITADA, usuario);
    }

    // RF06: ponto único por onde passa o avanço e a rejeição
    @Override
    @Transactional
    public Amostra alterarStatus(Long amostraId, StatusAmostra novoStatus, Usuario usuario) {
        exigirUsuario(usuario);
        Amostra amostra = buscarAmostra(amostraId);
        validarTransicao(amostra, novoStatus);
        // "Laudo Liberado" só acontece junto com a emissão do laudo (RF09):
        // senão existiria amostra liberada sem laudo
        if (novoStatus == StatusAmostra.LAUDO_LIBERADO) {
            throw new NegocioException("A análise já foi concluída. Para liberar, emita o laudo.");
        }
        mudarStatus(amostra, novoStatus, usuario);
        return amostra;
    }

    // RF09: grava o laudo e muda o status na mesma transação
    @Override
    @Transactional
    public Laudo emitirLaudo(Long amostraId, String resultado, Collection<Exame> examesRealizados,
            Usuario responsavel) {
        exigirUsuario(responsavel);
        Amostra amostra = buscarAmostra(amostraId);
        if (amostra.getStatus() != StatusAmostra.ANALISE_CONCLUIDA) {
            throw new NegocioException("O laudo só pode ser emitido com a análise concluída. "
                    + "Status atual: " + amostra.getStatus().getDescricao() + ".");
        }
        exigirTexto(resultado, TAMANHO_RESULTADO, "o resultado do laudo");
        if (examesRealizados == null || examesRealizados.isEmpty()) {
            throw new NegocioException("Selecione pelo menos um exame realizado.");
        }
        // Só entra no laudo exame que foi pedido para esta amostra
        if (!amostra.getExames().containsAll(examesRealizados)) {
            throw new NegocioException("O laudo só pode ter exames pedidos para esta amostra.");
        }

        Laudo laudo = laudoRepository.save(
                new Laudo(amostra, resultado.trim(), responsavel, examesRealizados));
        mudarStatus(amostra, StatusAmostra.LAUDO_LIBERADO, responsavel);
        log.info("Laudo da amostra {} emitido", amostraId);
        return laudo;
    }

    // RF08
    @Override
    public List<MovimentacaoAmostra> consultarHistorico(Long amostraId) {
        buscarAmostra(amostraId); // avisa se a amostra não existir, em vez de devolver vazio
        return movimentacaoRepository.findByAmostraIdOrderByDataHoraAscIdAsc(amostraId);
    }

    // RF10
    @Override
    public List<Amostra> listarPorStatus(StatusAmostra status) {
        if (status == null) {
            return amostraRepository.findAll(Sort.by("id"));
        }
        return amostraRepository.findByStatusOrderByIdAsc(status);
    }

    @Override
    public List<Exame> listarExamesDaAmostra(Long amostraId) {
        return buscarAmostra(amostraId).getExames();
    }

    @Override
    public Optional<Laudo> buscarLaudo(Long amostraId) {
        return laudoRepository.findByAmostraId(amostraId);
    }

    @Override
    public List<Paciente> listarPacientes() {
        return pacienteRepository.findAll(Sort.by("nome"));
    }

    @Override
    public List<Exame> listarExames() {
        return exameRepository.findAll(Sort.by("nome"));
    }

    // ---- Métodos internos ----

    // Busca a amostra ou avisa que ela não existe
    private Amostra buscarAmostra(Long amostraId) {
        if (amostraId == null) {
            throw new NegocioException("Selecione uma amostra.");
        }
        return amostraRepository.findById(amostraId)
                .orElseThrow(() -> new NegocioException(
                        "Amostra " + amostraId + " não encontrada."));
    }

    // RF06: confere se a mudança é permitida e, se não for, explica o motivo
    private void validarTransicao(Amostra amostra, StatusAmostra novoStatus) {
        if (novoStatus == null) {
            throw new NegocioException("Selecione o novo status.");
        }
        exigirNaoFinalizada(amostra);
        // RF05: de qualquer status não final é possível rejeitar
        if (novoStatus == StatusAmostra.REJEITADA) {
            return;
        }
        // RF04: fora a rejeição, só vale o próximo da sequência
        StatusAmostra atual = amostra.getStatus();
        if (novoStatus != atual.proximo()) {
            log.warn("Transição recusada na amostra {}: {} para {}",
                    amostra.getId(), atual, novoStatus);
            throw new NegocioException("Não é possível mudar de \"" + atual.getDescricao()
                    + "\" para \"" + novoStatus.getDescricao() + "\". O próximo status é \""
                    + atual.proximo().getDescricao() + "\".");
        }
    }

    // Amostra rejeitada ou com laudo liberado não muda mais
    private void exigirNaoFinalizada(Amostra amostra) {
        if (amostra.getStatus().isFinal()) {
            throw new NegocioException("A amostra está com o status \""
                    + amostra.getStatus().getDescricao() + "\" e não pode mais mudar.");
        }
    }

    // Muda o status; a própria Amostra registra a movimentação (RF07).
    // Não precisa de save: dentro da transação o Hibernate grava as mudanças sozinho
    private void mudarStatus(Amostra amostra, StatusAmostra novoStatus, Usuario usuario) {
        StatusAmostra anterior = amostra.getStatus();
        amostra.alterarStatus(novoStatus, usuario);
        log.info("Amostra {}: {} para {}", amostra.getId(), anterior, novoStatus);
    }

    // As mesmas exigências valem para cadastrar e para editar
    private void exigirDadosDaAmostra(String tipo, Paciente paciente, Collection<Exame> exames) {
        exigirTexto(tipo, TAMANHO_TIPO, "o tipo da amostra");
        if (paciente == null) {
            throw new NegocioException("Selecione o paciente.");
        }
        if (exames == null || exames.isEmpty()) {
            throw new NegocioException("Selecione pelo menos um exame.");
        }
    }

    // Toda ação precisa de um usuário já gravado no banco (quem fez login)
    private void exigirUsuario(Usuario usuario) {
        if (usuario == null || usuario.getId() == null) {
            throw new NegocioException("É preciso estar logado para fazer esta operação.");
        }
    }

    // Confere se o texto foi preenchido e cabe na coluna do banco
    private void exigirTexto(String texto, int tamanhoMaximo, String campo) {
        if (texto == null || texto.isBlank()) {
            throw new NegocioException("Informe " + campo + ".");
        }
        if (texto.trim().length() > tamanhoMaximo) {
            throw new NegocioException("Texto muito longo para " + campo
                    + ". Use até " + tamanhoMaximo + " caracteres.");
        }
    }
}
