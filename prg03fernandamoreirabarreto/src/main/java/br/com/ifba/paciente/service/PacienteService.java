package br.com.ifba.paciente.service;

// Entidade tratada aqui
import br.com.ifba.paciente.entity.Paciente;
// Usado para saber se o cadastro já está em alguma amostra
import br.com.ifba.amostra.repository.AmostraRepository;
// Grava e busca pacientes
import br.com.ifba.paciente.repository.PacienteRepository;
// Exceção de regra de negócio: a mensagem dela aparece na tela
import br.com.ifba.infrastructure.exception.NegocioException;
// Validação de CPF já pronta, reaproveitada do cadastro de usuário
import br.com.ifba.usuario.validar.ValidadorUsuario;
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

// Service de Paciente: confere as regras antes de gravar.
// Nos logs aparece só o id: nunca o nome nem o CPF do paciente
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PacienteService implements PacienteIService {

    // Tamanho máximo da coluna nome (migration V4)
    private static final int TAMANHO_NOME = 120;

    private final PacienteRepository pacienteRepository;
    private final AmostraRepository amostraRepository;

    @Override
    @Transactional
    public Paciente cadastrar(String nome, String cpf) {
        validar(nome, cpf);
        if (pacienteRepository.existsByCpf(cpf.trim())) {
            throw new NegocioException("Já existe um paciente com este CPF.");
        }
        Paciente salvo = pacienteRepository.save(new Paciente(nome.trim(), cpf.trim()));
        log.info("Paciente {} cadastrado", salvo.getId());
        return salvo;
    }

    @Override
    @Transactional
    public Paciente editar(Long id, String nome, String cpf) {
        Paciente paciente = buscar(id);
        validar(nome, cpf);
        // Manter o próprio CPF não é repetição: só conta se for de OUTRO paciente
        if (pacienteRepository.existsByCpfAndIdNot(cpf.trim(), id)) {
            throw new NegocioException("Já existe outro paciente com este CPF.");
        }
        // Não precisa de save: dentro da transação o Hibernate grava as mudanças sozinho
        paciente.setNome(nome.trim());
        paciente.setCpf(cpf.trim());
        log.info("Paciente {} editado", id);
        return paciente;
    }

    // Paciente com amostra não pode sumir: a amostra ficaria sem dono
    @Override
    @Transactional
    public void remover(Long id) {
        Paciente paciente = buscar(id);
        if (amostraRepository.existsByPacienteId(id)) {
            throw new NegocioException(
                    "Este paciente tem amostras registradas e não pode ser removido.");
        }
        pacienteRepository.delete(paciente);
        log.info("Paciente {} removido", id);
    }

    @Override
    public List<Paciente> listar(String texto) {
        // Texto vazio está contido em qualquer nome, então a busca devolve todos
        String filtro = texto == null ? "" : texto.trim();
        return pacienteRepository.findByNomeContainingIgnoreCaseOrderByNomeAsc(filtro);
    }

    // Busca o paciente ou avisa que ele não existe
    private Paciente buscar(Long id) {
        if (id == null) {
            throw new NegocioException("Selecione um paciente.");
        }
        return pacienteRepository.findById(id)
                .orElseThrow(() -> new NegocioException("Paciente não encontrado."));
    }

    // As mesmas exigências valem para cadastrar e para editar
    private void validar(String nome, String cpf) {
        if (nome == null || nome.isBlank()) {
            throw new NegocioException("Informe o nome do paciente.");
        }
        if (nome.trim().length() > TAMANHO_NOME) {
            throw new NegocioException("Nome muito longo. Use até " + TAMANHO_NOME
                    + " caracteres.");
        }
        if (cpf == null || !ValidadorUsuario.cpfValido(cpf.trim())) {
            throw new NegocioException("CPF inválido. Use apenas 11 números.");
        }
    }
}
