package br.com.ifba.laudo.entity;

// Superclasse que guarda o id (com @Id e @GeneratedValue) de todas as entidades
import br.com.ifba.infrastructure.entity.PersistenceEntity;
// Usuário do sistema (atendente, técnico ou responsável técnico, conforme o perfil)
import br.com.ifba.usuario.entity.Usuario;
// Configura a coluna do banco (obrigatória, tamanho)
import jakarta.persistence.Column;
// Marca a classe como entidade: o Hibernate passa a tratá-la como uma tabela
import jakarta.persistence.Entity;
// Opções de quando carregar a relação: na hora (EAGER) ou só quando for usada (LAZY)
import jakarta.persistence.FetchType;
// Define o nome da coluna que guarda a chave estrangeira
import jakarta.persistence.JoinColumn;
// Define a tabela do meio de uma relação N—N
import jakarta.persistence.JoinTable;
// Relação muitos-para-muitos: muitos laudos para muitos exames
import jakarta.persistence.ManyToMany;
// Relação muitos-para-um: muitos laudos para um responsável técnico
import jakarta.persistence.ManyToOne;
// Relação um-para-um: um laudo para uma amostra
import jakarta.persistence.OneToOne;
// Define o nome da tabela no banco
import jakarta.persistence.Table;
// Data e hora juntas
import java.time.LocalDateTime;
// Unidades de tempo, usada para cortar a hora nos microssegundos
import java.time.temporal.ChronoUnit;
// Implementação de lista usada na cópia que o getExames() devolve
import java.util.ArrayList;
// Tipo mais geral de coleção: aceita tanto List quanto Set
import java.util.Collection;
// Conjunto que não aceita repetidos e mantém a ordem em que os itens entraram
import java.util.LinkedHashSet;
// Tipo lista
import java.util.List;
// Tipo conjunto (coleção sem repetidos)
import java.util.Set;
// Lombok: controla a visibilidade do que ele gera (aqui, o construtor protected)
import lombok.AccessLevel;
// Lombok: gera os getters em tempo de compilação
import lombok.Getter;
// Lombok: gera o construtor vazio, que a JPA exige
import lombok.NoArgsConstructor;
// Exame que pode ser pedido para a amostra
import br.com.ifba.exame.entity.Exame;
// Amostra de laboratório
import br.com.ifba.amostra.entity.Amostra;

// RF09: documento com o resultado final da análise (tabela criada pela migration V4).
// Sem @Setter: depois de emitido, o laudo não muda.
// A regra "só com a análise concluída" fica no Service
@Entity
@Table(name = "laudo")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Laudo extends PersistenceEntity {

    // RELAÇÃO 4 (Amostra 1—1 Laudo): a tabela laudo guarda o id da amostra.
    // unique = true é o que torna a relação 1—1: o banco recusa um segundo laudo
    // para a mesma amostra.
    // A relação fica só deste lado: para achar o laudo de uma amostra, usamos o LaudoRepository
    @OneToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "amostra_id", nullable = false, unique = true)
    private Amostra amostra;

    // Texto escrito pelo responsável técnico
    @Column(nullable = false, length = 2000)
    private String resultado;

    @Column(name = "data_emissao", nullable = false)
    private LocalDateTime dataEmissao;

    // RELAÇÃO 7 (Usuario 1—N Laudo): o responsável técnico que emitiu o laudo
    @ManyToOne
    @JoinColumn(name = "responsavel_id", updatable = false)
    private Usuario responsavel;

    // RELAÇÃO 8 (Laudo N—N Exame): os exames realizados, guardados na tabela laudo_exame.
    // Pode ser diferente dos exames da amostra: lá ficam os pedidos, aqui os realizados
    @ManyToMany
    @JoinTable(name = "laudo_exame",
            joinColumns = @JoinColumn(name = "laudo_id"),
            inverseJoinColumns = @JoinColumn(name = "exame_id"))
    private Set<Exame> exames = new LinkedHashSet<>();

    // Versão curta, usada nos testes de domínio: chama o construtor completo
    public Laudo(Amostra amostra, String resultado) {
        this(amostra, resultado, null, List.of());
    }

    // Construtor completo: é o que o sistema usa para emitir.
    // A data de emissão é preenchida aqui, ninguém informa de fora.
    // O corte em microssegundos deixa o valor igual ao da coluna DATETIME(6)
    public Laudo(Amostra amostra, String resultado, Usuario responsavel,
            Collection<Exame> examesRealizados) {
        this.amostra = amostra;
        this.resultado = resultado;
        this.responsavel = responsavel;
        this.exames.addAll(examesRealizados);
        this.dataEmissao = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
    }

    // Escrito à mão (o Lombok não gera se já existir): devolve uma cópia,
    // assim ninguém altera os exames de um laudo já emitido
    public List<Exame> getExames() {
        return new ArrayList<>(exames);
    }
}
