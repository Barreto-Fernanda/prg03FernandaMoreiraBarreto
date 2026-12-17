package br.com.ifba.amostra.service;

// Entidade tratada aqui
import br.com.ifba.amostra.entity.Exame;
// Usado para saber se o cadastro já está em alguma amostra
import br.com.ifba.amostra.repository.AmostraRepository;
// Grava e busca exames
import br.com.ifba.amostra.repository.ExameRepository;
// Usado para saber se o exame já está em algum laudo
import br.com.ifba.amostra.repository.LaudoRepository;
// Exceção de regra de negócio: a mensagem dela aparece na tela
import br.com.ifba.infrastructure.exception.NegocioException;
// Tipo da lista que a busca devolve
import java.util.List;
// Lombok: gera o construtor com todos os atributos final
import lombok.RequiredArgsConstructor;
// Lombok: cria o atributo "log" sem escrevermos a declaração
import lombok.extern.slf4j.Slf4j;
// Registra esta classe no Spring como a camada de REGRAS DE NEGÓCIO
import org.springframework.stereotype.Service;
// Faz o método inteiro valer como uma operação só no banco: ou grava tudo, ou nada
import org.springframework.transaction.annotation.Transactional;

// Service de Exame: confere as regras antes de gravar
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ExameService implements ExameIService {

    // Tamanho máximo da coluna nome (migration V4)
    private static final int TAMANHO_NOME = 100;

    private final ExameRepository exameRepository;
    private final AmostraRepository amostraRepository;
    private final LaudoRepository laudoRepository;

    @Override
    @Transactional
    public Exame cadastrar(String nome) {
        validar(nome);
        if (exameRepository.existsByNomeIgnoreCase(nome.trim())) {
            throw new NegocioException("Já existe um exame com este nome.");
        }
        Exame salvo = exameRepository.save(new Exame(nome.trim()));
        log.info("Exame {} cadastrado", salvo.getId());
        return salvo;
    }

    // Exame que já está em um laudo não muda de nome: senão o laudo emitido mudaria junto
    @Override
    @Transactional
    public Exame editar(Long id, String nome) {
        Exame exame = buscar(id);
        validar(nome);
        if (laudoRepository.existsByExamesId(id)) {
            throw new NegocioException(
                    "Este exame já está em um laudo emitido e não pode ser alterado.");
        }
        // Manter o próprio nome não é repetição: só conta se for de OUTRO exame
        if (exameRepository.existsByNomeIgnoreCaseAndIdNot(nome.trim(), id)) {
            throw new NegocioException("Já existe outro exame com este nome.");
        }
        // Não precisa de save: dentro da transação o Hibernate grava a mudança sozinho
        exame.setNome(nome.trim());
        log.info("Exame {} editado", id);
        return exame;
    }

    // Exame pedido em alguma amostra não pode sumir
    @Override
    @Transactional
    public void remover(Long id) {
        Exame exame = buscar(id);
        if (amostraRepository.existsByExamesId(id)) {
            throw new NegocioException(
                    "Este exame já foi pedido em uma amostra e não pode ser removido.");
        }
        exameRepository.delete(exame);
        log.info("Exame {} removido", id);
    }

    @Override
    public List<Exame> listar(String texto) {
        // Texto vazio está contido em qualquer nome, então a busca devolve todos
        String filtro = texto == null ? "" : texto.trim();
        return exameRepository.findByNomeContainingIgnoreCaseOrderByNomeAsc(filtro);
    }

    // Busca o exame ou avisa que ele não existe
    private Exame buscar(Long id) {
        if (id == null) {
            throw new NegocioException("Selecione um exame.");
        }
        return exameRepository.findById(id)
                .orElseThrow(() -> new NegocioException("Exame não encontrado."));
    }

    // A mesma exigência vale para cadastrar e para editar
    private void validar(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new NegocioException("Informe o nome do exame.");
        }
        if (nome.trim().length() > TAMANHO_NOME) {
            throw new NegocioException("Nome muito longo. Use até " + TAMANHO_NOME
                    + " caracteres.");
        }
    }
}
