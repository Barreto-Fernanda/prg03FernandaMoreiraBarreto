package br.com.ifba.usuario.repository;

// Contrato que o Service conhece: é ele que esta classe cumpre
import br.com.ifba.usuario.dao.UsuarioIDao;
// Entidade guardada e consultada
import br.com.ifba.usuario.entity.Usuario;
// Tipo da lista devolvida pelas buscas
import java.util.List;
// Permite pedir uma lista em uma ordem (aqui, por id)
import org.springframework.data.domain.Sort;
// Registra esta classe no Spring (camada de acesso a dados)
import org.springframework.stereotype.Repository;
// Lombok: gera o construtor com todos os atributos final, sem escrevermos à mão
import lombok.RequiredArgsConstructor;
// Lombok: cria o atributo "log" (um Logger do SLF4J)
import lombok.extern.slf4j.Slf4j;


// Ponte entre o contrato que o Service conhece (UsuarioIDao) e o repositório do Spring Data.
// Não tem regra nenhuma: só traduz cada chamada. O Service e o FakeDao continuam iguais.
@Slf4j
@Repository
@RequiredArgsConstructor
public class UsuarioRepositoryAdapter implements UsuarioIDao {

        // O repositório que o Spring Data implementou (vem pronto, injetado pelo construtor
    // que o Lombok gera, porque o atributo é final)
    private final UsuarioRepository repository;

    // O save do Spring Data grava se o id é null e atualiza se o objeto já tem id
        @Override
    public Usuario save(Usuario usuario) {
        try {
            return repository.save(usuario);
        } catch (RuntimeException e) {
            // Registra e relança: o comportamento não muda, a tela continua recebendo o erro.
            // Só o TIPO da exceção vai para o log: a mensagem do banco pode trazer o CPF completo
            log.error("Falha ao salvar usuário {}: {}", usuario.getLogin(), e.getClass().getSimpleName());
            throw e;
        }
    }

    // Não existe "update" no Spring Data: o mesmo save atualiza quando há id
        @Override
    public Usuario update(Usuario usuario) {
        try {
            return repository.save(usuario);
        } catch (RuntimeException e) {
            log.error("Falha ao atualizar usuário {}: {}", usuario.getLogin(), e.getClass().getSimpleName());
            throw e;
        }
    }

    @Override
    public void delete(Usuario usuario) {
        repository.delete(usuario);
    }

    // O Spring Data devolve Optional; o contrato do projeto devolve null quando não acha
    @Override
    public Usuario findById(Long id) {
        return repository.findById(id).orElse(null);
    }

    // Ordenado por id, como o DAO antigo fazia
    @Override
    public List<Usuario> findAll() {
        return repository.findAll(Sort.by("id"));
    }

    @Override
    public Usuario findByLogin(String login) {
        return repository.findByLogin(login);
    }

    // Texto nulo vira vazio (acha todos), igual ao comportamento antigo
    @Override
    public List<Usuario> findByNome(String texto) {
        String termo = (texto == null) ? "" : texto.trim();
        return repository.findByNomeContainingIgnoreCaseOrderByNomeAsc(termo);
    }

    // Sobrescreve os métodos "default" do contrato com a versão barata do banco (EXISTS)
    @Override
    public boolean existsByLogin(String login) {
        return repository.existsByLogin(login);
    }

    @Override
    public boolean existsByLoginAndIdNot(String login, Long id) {
        return repository.existsByLoginAndIdNot(login, id);
    }
}