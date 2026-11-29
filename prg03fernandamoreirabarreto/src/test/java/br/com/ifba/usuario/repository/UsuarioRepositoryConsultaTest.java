package br.com.ifba.usuario.repository;

// Entidade usada nos testes
import br.com.ifba.usuario.entity.Usuario;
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

// Testa a consulta @Query buscarPorCargoENome contra o MySQL de verdade.
// ATENÇÃO: precisa do MySQL ligado e do application.properties real (com a senha).
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class UsuarioRepositoryConsultaTest {

    // Cargos inventados para o teste: assim os dados de verdade do seu banco não atrapalham
    private static final String CARGO = "TESTE-CARGO";
    private static final String OUTRO_CARGO = "TESTE-OUTRO";

    // Contador que ajuda a gerar CPFs e logins que nunca se repetem
    private static long contador = 0;

    @Autowired
    private UsuarioRepository repository;

    // Monta um usuário com CPF e login únicos (o banco exige que sejam únicos)
    private Usuario novo(String nome, String cargo) {
        long unico = System.nanoTime() + contador++;
        String cpf = String.format("%011d", Math.floorMod(unico, 100_000_000_000L));
        Usuario usuario = new Usuario(nome, cpf, "teste_" + unico, "Senha123");
        usuario.setCargo(cargo);
        return usuario;
    }

    // Grava quatro usuários: três do CARGO (um deles não tem "mar" no nome) e um de outro cargo
    private void prepararDados() {
        repository.save(novo("Marcos Lima", CARGO));
        repository.save(novo("Ana Marques", CARGO));
        repository.save(novo("Marta Souza", OUTRO_CARGO)); // nome combina, mas o cargo não
        repository.save(novo("Paulo Ramos", CARGO));       // cargo combina, mas o nome não
    }

    // As duas condições juntas, sem diferenciar maiúsculas, e em ordem alfabética
    @Test
    void buscaPorCargoENomeFiltraPelasDuasCondicoesEOrdenaPorNome() {
        prepararDados();

        // "MAR" em maiúsculas: prova que a comparação ignora maiúsculas e minúsculas
        List<Usuario> resultado = repository.buscarPorCargoENome(CARGO, "MAR");

        List<String> nomes = resultado.stream().map(Usuario::getNome).toList();
        // Marta fica de fora (outro cargo), Paulo fica de fora (nome sem "mar"),
        // e "Ana" vem antes de "Marcos": a ordenação por nome funcionou
        assertEquals(List.of("Ana Marques", "Marcos Lima"), nomes);
    }

    // Se nenhum usuário combina com as duas condições, a lista vem vazia (e não null)
    @Test
    void buscaSemCorrespondenciaDevolveListaVazia() {
        prepararDados();

        List<Usuario> resultado = repository.buscarPorCargoENome(CARGO, "zzzz");

        assertTrue(resultado.isEmpty());
    }

    // Com o trecho vazio vale só a condição do cargo, e continua ordenado por nome
    @Test
    void trechoVazioDevolveTodosDoCargoEmOrdemAlfabetica() {
        prepararDados();

        List<Usuario> resultado = repository.buscarPorCargoENome(CARGO, "");

        List<String> nomes = resultado.stream().map(Usuario::getNome).toList();
        assertEquals(List.of("Ana Marques", "Marcos Lima", "Paulo Ramos"), nomes);
    }
}