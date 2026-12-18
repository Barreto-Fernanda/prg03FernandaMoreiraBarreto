package br.com.ifba.perfil.entity;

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

// Perfil do usuário: Atendente, Técnico de Laboratório ou Responsável Técnico.
// Os perfis entram pela migration V6. A relação com Usuario fica só do lado do
// Usuario (@ManyToOne): para saber os usuários de um perfil, usamos o UsuarioRepository
@Entity
@Table(name = "perfil")
@Getter
@Setter
@NoArgsConstructor
public class Perfil extends PersistenceEntity {

    // Nome do perfil, sem repetir
    @Column(nullable = false, unique = true, length = 50)
    private String nome;

    public Perfil(String nome) {
        this.nome = nome;
    }
}
