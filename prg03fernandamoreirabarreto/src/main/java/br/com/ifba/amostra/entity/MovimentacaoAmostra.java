package br.com.ifba.amostra.entity;

// Enum com os status possíveis da amostra
import br.com.ifba.amostra.enums.StatusAmostra;
// Superclasse que guarda o id (com @Id e @GeneratedValue) de todas as entidades
import br.com.ifba.infrastructure.entity.PersistenceEntity;
// Usuário do sistema (atendente, técnico ou responsável técnico, conforme o perfil)
import br.com.ifba.usuario.entity.Usuario;
// Configura a coluna do banco (obrigatória, tamanho, se pode ser alterada)
import jakarta.persistence.Column;
// Marca a classe como entidade: o Hibernate passa a tratá-la como uma tabela
import jakarta.persistence.Entity;
// Opções de gravação de um enum: pelo nome (STRING) ou pela posição (ORDINAL)
import jakarta.persistence.EnumType;
// Diz ao Hibernate como gravar um enum no banco
import jakarta.persistence.Enumerated;
// Opções de quando carregar a relação: na hora (EAGER) ou só quando for usada (LAZY)
import jakarta.persistence.FetchType;
// Define o nome da coluna que guarda a chave estrangeira
import jakarta.persistence.JoinColumn;
// Relação muitos-para-um: muitas movimentações para uma amostra
import jakarta.persistence.ManyToOne;
// Define o nome da tabela no banco
import jakarta.persistence.Table;
// Data e hora juntas
import java.time.LocalDateTime;
// Unidades de tempo, usada para cortar a hora nos microssegundos
import java.time.temporal.ChronoUnit;
// Lombok: controla a visibilidade do que ele gera (aqui, o construtor protected)
import lombok.AccessLevel;
// Lombok: gera os getters em tempo de compilação
import lombok.Getter;
// Lombok: gera o construtor vazio, que a JPA exige
import lombok.NoArgsConstructor;
// Avisa ao Hibernate que esta entidade nunca é atualizada depois de gravada
import org.hibernate.annotations.Immutable;
// Permite fixar o tipo exato da coluna no banco
import org.hibernate.annotations.JdbcTypeCode;
// Lista dos tipos de coluna (VARCHAR, INTEGER...)
import org.hibernate.type.SqlTypes;

// RF07: registro de UMA mudança de status da amostra (tabela criada pela migration V4).
// O histórico não pode ser alterado (RNF03), por isso:
// - só tem @Getter, nenhum @Setter;
// - @Immutable: o Hibernate nunca faz UPDATE nesta tabela
@Entity
@Immutable
@Table(name = "movimentacao_amostra")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MovimentacaoAmostra extends PersistenceEntity {

    // RELAÇÃO 3 (Amostra 1—N MovimentacaoAmostra), lado "N": é esta tabela que guarda
    // a chave estrangeira. LAZY: a amostra só é buscada no banco se alguém pedir
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "amostra_id", nullable = false, updatable = false)
    private Amostra amostra;

    // Fica vazio (null) só na primeira movimentação, quando a amostra é recebida
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "status_anterior", length = 30, updatable = false)
    private StatusAmostra statusAnterior;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "status_novo", nullable = false, length = 30, updatable = false)
    private StatusAmostra statusNovo;

    @Column(name = "data_hora", nullable = false, updatable = false)
    private LocalDateTime dataHora;

    // RELAÇÃO 6 (Usuario 1—N MovimentacaoAmostra): quem fez a mudança de status
    @ManyToOne
    @JoinColumn(name = "usuario_id", updatable = false)
    private Usuario usuario;

    // Sem "public": só classes deste pacote criam movimentações, e na prática só a Amostra.
    // A data/hora é preenchida aqui, ninguém informa de fora.
    // O corte em microssegundos deixa o valor igual ao da coluna DATETIME(6)
    MovimentacaoAmostra(Amostra amostra, StatusAmostra statusAnterior,
            StatusAmostra statusNovo, Usuario usuario) {
        this.amostra = amostra;
        this.statusAnterior = statusAnterior;
        this.statusNovo = statusNovo;
        this.usuario = usuario;
        this.dataHora = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
    }
}
