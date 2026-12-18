package br.com.ifba.paciente.entity;

// Superclasse que guarda o id (com @Id e @GeneratedValue) de todas as entidades
import br.com.ifba.infrastructure.entity.PersistenceEntity;
// Configura a coluna do banco (obrigatória, única, tamanho)
import jakarta.persistence.Column;
// Marca a classe como entidade: o Hibernate passa a tratá-la como uma tabela
import jakarta.persistence.Entity;
// Define o nome da tabela no banco
import jakarta.persistence.Table;
// Lombok: gera os getters em tempo de compilação
import lombok.Getter;
// Lombok: gera o construtor vazio, que a JPA exige
import lombok.NoArgsConstructor;
// Lombok: gera os setters em tempo de compilação
import lombok.Setter;

// Pessoa a quem a amostra pertence (tabela criada pela migration V4).
// A relação com Amostra fica só do lado da Amostra (@ManyToOne): para saber as amostras
// de um paciente, usamos o AmostraRepository
@Entity
@Table(name = "paciente")
@Getter
@Setter
@NoArgsConstructor
public class Paciente extends PersistenceEntity {

    // nullable = false: todo paciente precisa ter nome
    @Column(nullable = false, length = 120)
    private String nome;

    // unique = true: o banco impede dois pacientes com o mesmo CPF
    @Column(nullable = false, unique = true, length = 11)
    private String cpf;

    public Paciente(String nome, String cpf) {
        this.nome = nome;
        this.cpf = cpf;
    }
}
