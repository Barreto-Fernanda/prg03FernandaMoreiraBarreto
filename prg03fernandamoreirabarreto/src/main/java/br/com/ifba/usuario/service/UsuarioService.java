package br.com.ifba.usuario.service;

// Exceção de regra de negócio genérica (CPF inválido, senha curta, palavra proibida, sem perfil)
import br.com.ifba.infrastructure.exception.NegocioException;
// Entidade com a qual este Service trabalha
import br.com.ifba.usuario.entity.Usuario;
// Exceção lançada quando o login já pertence a outro usuário
import br.com.ifba.usuario.exception.LoginDuplicadoException;
// Repositório do Spring Data: é ele que grava e consulta os usuários no MySQL
import br.com.ifba.usuario.repository.UsuarioRepository;
// Validações já prontas (CPF, tamanho da senha, palavra proibida), reaproveitadas aqui
import br.com.ifba.usuario.validar.ValidadorUsuario;
// Tipo da lista que findAll e findByNome devolvem
import java.util.List;
// Permite pedir a lista em uma ordem (aqui, por id)
import org.springframework.data.domain.Sort;
// Lombok: gera o construtor com todos os atributos final
import lombok.RequiredArgsConstructor;
// Lombok: cria o atributo "log" (um Logger do SLF4J) sem escrevermos a declaração
import lombok.extern.slf4j.Slf4j;
// Anotação do Spring que registra esta classe no contêiner como a camada de REGRAS DE NEGÓCIO
import org.springframework.stereotype.Service;

// Service de Usuario: é o "juiz do domínio". Decide se a operação pode acontecer
// e só então entrega o usuário ao repositório. Se alguma regra falhar, ninguém chega ao banco.
// Nos logs aparece SÓ o login: nunca a senha nem o CPF.
@Slf4j
@Service
@RequiredArgsConstructor
public class UsuarioService implements UsuarioIService {

    // O repositório com quem o Service conversa, igual aos Services de paciente, exame e perfil.
    // Precisa ser final: o @RequiredArgsConstructor só põe no construtor os atributos final
    private final UsuarioRepository repository;

    // Grava um usuário novo: primeiro julga, depois persiste
    @Override
    public Usuario save(Usuario usuario) {
        log.info("Salvando usuário: {}", usuario.getLogin());
        validarRegras(usuario);
        Usuario salvo = repository.save(usuario);
        log.info("Usuário cadastrado: {}", usuario.getLogin());
        return salvo;
    }

    // Atualiza um usuário existente: as mesmas regras valem na edição.
    // O Spring Data não tem "update": o save atualiza quando o usuário já tem id
    @Override
    public Usuario update(Usuario usuario) {
        log.info("Atualizando usuário: {}", usuario.getLogin());
        validarRegras(usuario);
        Usuario atualizado = repository.save(usuario);
        log.info("Usuário atualizado: {}", usuario.getLogin());
        return atualizado;
    }

    // Os métodos abaixo não têm regra de negócio: só repassam ao repositório
    @Override
    public void delete(Usuario usuario) {
        log.info("Excluindo usuário: {}", usuario.getLogin());
        repository.delete(usuario);
    }

    // O Spring Data devolve Optional; aqui devolve null quando não acha
    @Override
    public Usuario findById(Long id) {
        return repository.findById(id).orElse(null);
    }

    // Em ordem de cadastro (por id)
    @Override
    public List<Usuario> findAll() {
        return repository.findAll(Sort.by("id"));
    }

    @Override
    public Usuario findByLogin(String login) {
        return repository.findByLogin(login);
    }

    // Texto nulo vira vazio, e texto vazio traz todos
    @Override
    public List<Usuario> findByNome(String texto) {
        String termo = (texto == null) ? "" : texto.trim();
        return repository.findByNomeContainingIgnoreCaseOrderByNomeAsc(termo);
    }

    // Reúne todas as regras de negócio do usuário. Cada regra que falha LANÇA
    // uma exceção, e o código para ali: nada chega ao banco.
    // Valem para qualquer tela (ou API) que use este Service
    private void validarRegras(Usuario usuario) {
        // Regra 1: CPF precisa ser válido (11 números). O CPF em si não vai para o log
        if (!ValidadorUsuario.cpfValido(usuario.getCpf())) {
            log.warn("CPF inválido para o login: {}", usuario.getLogin());
            throw new NegocioException("CPF inválido. Use apenas 11 números.");
        }

        // Regra 2: senha com no mínimo 6 caracteres. A senha em si não vai para o log
        if (!ValidadorUsuario.senhaForte(usuario.getSenha())) {
            log.warn("Senha muito curta para o login: {}", usuario.getLogin());
            throw new NegocioException("Senha muito curta. Use ao menos 6 caracteres.");
        }

        // Regra 3: o login não pode conter palavra proibida
        if (ValidadorUsuario.contemPalavraProibida(usuario.getLogin())) {
            log.warn("Login com palavra proibida: {}", usuario.getLogin());
            throw new NegocioException("Login contém palavra não permitida.");
        }

        // Regra 4: todo usuário precisa de um perfil (Atendente, Técnico ou Responsável Técnico)
        if (usuario.getPerfil() == null) {
            log.warn("Usuário sem perfil: {}", usuario.getLogin());
            throw new NegocioException("Escolha o perfil do usuário.");
        }

        // Regra 5: o login não pode pertencer a OUTRO usuário.
        // Faz a pergunta direta ("existe?"), e o banco responde só sim ou não,
        // sem trazer nenhum dado do usuário.
        boolean loginEmUso;
        if (usuario.getId() == null) {
            // Usuário novo (ainda sem id): qualquer usuário com este login já é "outro"
            loginEmUso = repository.existsByLogin(usuario.getLogin());
        } else {
            // Usuário em edição: só conta se o login pertencer a alguém com id DIFERENTE do dele,
            // porque manter o próprio login não é repetição.
            // Não usamos existsByLoginAndIdNot com id nulo: em SQL, "id <> NULL" nunca é
            // verdadeiro, e um login repetido passaria despercebido.
            loginEmUso = repository.existsByLoginAndIdNot(usuario.getLogin(), usuario.getId());
        }

        // Se o login já está em uso, a regra falha e nada chega ao banco
        if (loginEmUso) {
            log.warn("Login já em uso: {}", usuario.getLogin());
            throw new LoginDuplicadoException(usuario.getLogin());
        }

        // Chegou até aqui: todas as regras passaram
        log.debug("Regras de negócio aprovadas para o login: {}", usuario.getLogin());
    }
}