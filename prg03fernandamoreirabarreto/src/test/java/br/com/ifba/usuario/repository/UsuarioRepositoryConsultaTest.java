package br.com.ifba.usuario.repository;

// Entidade usada nos testes
import br.com.ifba.usuario.entity.Usuario;
// Perfil usado como filtro da busca
import br.com.ifba.perfil.entity.Perfil;
// Grava os perfis inventados para o teste
import br.com.ifba.perfil.repository.PerfilRepository;
// Tipo da lista que a consulta devolve
import java.util.List;
// @Test marca cada método como um teste que o JUnit executa
import org.junit.jupiter.api.Test;
// Pede ao Spring que entregue o repositório pronto (injeção de dependência)
import org.springframework.beans.factory.annotation.Autowired;
// Impede o Spring de trocar o banco real por um banco falso em memória:
// com Replace.NONE o teste usa o MySQL configurado no application.properties
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
// Sobe SÓ a parte de persistência (entidades + repositórios), sem as telas.
// Cada teste roda dentro de uma transação que é DESFEITA no final: nada fica no banco.
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
// Verificações do JUnit
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Testa a consulta @Query buscarPorPerfilENome contra o MySQL de verdade.
// ATENÇÃO: precisa do MySQL ligado e do application.properties real (com a senha).
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class UsuarioRepositoryConsultaTest {

    // Perfis inventados para o teste: assim os dados de verdade do seu banco não atrapalham.
    // São gravados dentro do teste e desfeitos no final, junto com os usuários
    private Perfil perfil;
    private Perfil outroPerfil;

    // Contador que ajuda a gerar CPFs e logins que nunca se repetem
    private static long contador = 0;

    @Autowired
    private UsuarioRepository repository;

    @Autowired
    private PerfilRepository perfilRepository;

    // Monta um usuário com CPF e login únicos (o banco exige que sejam únicos)
    private Usuario novo(String nome, Perfil perfil) {
        long unico = System.nanoTime() + contador++;
        String cpf = String.format("%011d", Math.floorMod(unico, 100_000_000_000L));
        Usuario usuario = new Usuario(nome, cpf, "teste_" + unico, "Senha123");
        usuario.setPerfil(perfil);
        return usuario;
    }

    // Grava quatro usuários: três do perfil (um deles não tem "mar" no nome) e um de outro perfil
    private void prepararDados() {
        perfil = perfilRepository.save(new Perfil("TESTE-PERFIL-" + System.nanoTime()));
        outroPerfil = perfilRepository.save(new Perfil("TESTE-OUTRO-" + System.nanoTime()));
        repository.save(novo("Marcos Lima", perfil));
        repository.save(novo("Ana Marques", perfil));
        repository.save(novo("Marta Souza", outroPerfil)); // nome combina, mas o perfil não
        repository.save(novo("Paulo Ramos", perfil));       // perfil combina, mas o nome não
    }

    // As duas condições juntas, sem diferenciar maiúsculas, e em ordem alfabética
    @Test
    void buscaPorPerfilENomeFiltraPelasDuasCondicoesEOrdenaPorNome() {
        prepararDados();

        // "MAR" em maiúsculas: prova que a comparação ignora maiúsculas e minúsculas
        List<Usuario> resultado = repository.buscarPorPerfilENome(perfil, "MAR");

        List<String> nomes = resultado.stream().map(Usuario::getNome).toList();
        // Marta fica de fora (outro perfil), Paulo fica de fora (nome sem "mar"),
        // e "Ana" vem antes de "Marcos": a ordenação por nome funcionou
        assertEquals(List.of("Ana Marques", "Marcos Lima"), nomes);
    }

    // Se nenhum usuário combina com as duas condições, a lista vem vazia (e não null)
    @Test
    void buscaSemCorrespondenciaDevolveListaVazia() {
        prepararDados();

        List<Usuario> resultado = repository.buscarPorPerfilENome(perfil, "zzzz");

        assertTrue(resultado.isEmpty());
    }

    // Com o trecho vazio vale só a condição do perfil, e continua ordenado por nome
    @Test
    void trechoVazioDevolveTodosDoPerfilEmOrdemAlfabetica() {
        prepararDados();

        List<Usuario> resultado = repository.buscarPorPerfilENome(perfil, "");

        List<String> nomes = resultado.stream().map(Usuario::getNome).toList();
        assertEquals(List.of("Ana Marques", "Marcos Lima", "Paulo Ramos"), nomes);
    }
}