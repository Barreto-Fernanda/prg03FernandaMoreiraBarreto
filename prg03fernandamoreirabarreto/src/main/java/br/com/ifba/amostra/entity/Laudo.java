package br.com.ifba.amostra.entity;

// Superclasse que guarda o id (com @Id e @GeneratedValue) de todas as entidades
import br.com.ifba.infrastructure.entity.PersistenceEntity;
// Configura a coluna do banco (obrigatória, tamanho)
import jakarta.persistence.Column;
// Marca a classe como entidade: o Hibernate passa a tratá-la como uma tabela
import jakarta.persistence.Entity;
// Opções de quando carregar a relação: na hora (EAGER) ou só quando for usada (LAZY)
import jakarta.persistence.FetchType;
// Define o nome da coluna que guarda a chave estrangeira
import jakarta.persistence.JoinColumn;
// Relação um-para-um: um laudo para uma amostra
import jakarta.persistence.OneToOne;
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

    // A data de emissão é preenchida aqui, ninguém informa de fora.
    // O corte em microssegundos deixa o valor igual ao da coluna DATETIME(6)
    public Laudo(Amostra amostra, String resultado) {
        this.amostra = amostra;
        this.resultado = resultado;
        this.dataEmissao = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
    }
}
