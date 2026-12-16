package br.com.ifba.amostra.entity;

// Superclasse que guarda o id (com @Id e @GeneratedValue) de todas as entidades
import br.com.ifba.infrastructure.entity.PersistenceEntity;
// Configura a coluna do banco (obrigatória, única, tamanho)
import jakarta.persistence.Column;
// Marca a classe como entidade: o Hibernate passa a tratá-la como uma tabela
import jakarta.persistence.Entity;
// Define o nome da tabela no banco
import jakarta.persistence.Table;
// Lombok: gera o equals e o hashCode, que dizem quando dois exames são iguais
import lombok.EqualsAndHashCode;
// Lombok: gera os getters em tempo de compilação
import lombok.Getter;
// Lombok: gera o construtor vazio, que a JPA exige
import lombok.NoArgsConstructor;
// Lombok: gera os setters em tempo de compilação
import lombok.Setter;

// Procedimento feito sobre a amostra (tabela criada pela migration V4).
// Dois exames são iguais quando têm o mesmo nome, que é único no banco.
// É a mesma ideia do login em Usuario, e é o que impede repetir um exame na amostra
@Entity
@Table(name = "exame")
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false, onlyExplicitlyIncluded = true)
public class Exame extends PersistenceEntity {

    // unique = true: o banco impede dois exames com o mesmo nome
    @EqualsAndHashCode.Include
    @Column(nullable = false, unique = true, length = 100)
    private String nome;

    public Exame(String nome) {
        this.nome = nome;
    }
}
