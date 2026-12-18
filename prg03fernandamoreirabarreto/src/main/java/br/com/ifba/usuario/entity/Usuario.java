package br.com.ifba.usuario.entity;

// Contrato implementado pela Usuario (método autenticar)
import br.com.ifba.usuario.interfaces.Autenticavel;
// Superclasse que guarda o id (com @Id e @GeneratedValue) de todas as entidades
import br.com.ifba.infrastructure.entity.PersistenceEntity;
// Perfil do usuário (Atendente, Técnico de Laboratório ou Responsável Técnico)
import br.com.ifba.perfil.entity.Perfil;
// Anotações da JPA (pacote jakarta, e não javax)
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
// Nome da coluna da chave estrangeira (perfil_id)
import jakarta.persistence.JoinColumn;
// Relação: vários usuários para um perfil
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
// Lombok: cada anotação gera código em tempo de compilação
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

// Classe de domínio: representa um usuário do sistema.
// @Entity: o Hibernate passa a tratar esta classe como uma tabela do banco.
// @Table: nome da tabela (sem isso seria "Usuario", o nome da classe).
// @NoArgsConstructor: construtor vazio, que a JPA EXIGE (ela cria o objeto vazio e preenche).
// @AllArgsConstructor: construtor com os 10 atributos, na ordem em que estão declarados.
// @ToString(exclude = "senha"): o toString mostra os campos, mas NUNCA a senha,
// assim ela não vaza se o objeto for escrito num log.
// @EqualsAndHashCode: só o login entra na comparação (onlyExplicitlyIncluded).
// Não usamos exclude = "senha" porque isso compararia quase todos os campos e mudaria
// o comportamento atual: dois usuários com o mesmo login continuam sendo iguais.
@Entity
@Table(name = "usuario")
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = "senha")
@EqualsAndHashCode(callSuper = false, onlyExplicitlyIncluded = true)
public class Usuario extends PersistenceEntity implements Autenticavel {

    // O id vem da PersistenceEntity

    // nullable = false: a coluna não aceita valor vazio (NULL)
    @Getter @Setter
    @Column(nullable = false, length = 120)
    private String nome;

    // unique = true: o banco impede dois usuários com o mesmo CPF
    @Getter @Setter
    @Column(nullable = false, unique = true, length = 11)
    private String cpf;

    @Getter @Setter
    private String genero;

    // name: nome da coluna no banco (sem isso seria "dataNascimento")
    @Getter @Setter
    @Column(name = "data_nascimento")
    private String dataNascimento;

    @Getter @Setter
    private String telefone;

    @Getter @Setter
    private String email;

    // O login identifica o usuário no sistema, então também é único.
    // @EqualsAndHashCode.Include: é o único campo usado no equals e no hashCode
    @Getter @Setter
    @EqualsAndHashCode.Include
    @Column(nullable = false, unique = true, length = 50)
    private String login;

    @Getter @Setter
    @Column(nullable = false)
    private String senha;

    // O cargo é a função do usuário (coluna criada pela migration V2)
    @Getter @Setter
    @Column(length = 30)
    private String cargo;

    // Relação 9: vários usuários para um perfil (coluna perfil_id, criada pela migration V6).
    // EAGER, o padrão do @ManyToOne: o perfil vem junto com o usuário,
    // então as telas conseguem mostrá-lo mesmo depois de fechada a conexão
    @Getter @Setter
    @ManyToOne
    @JoinColumn(name = "perfil_id")
    private Perfil perfil;

    // Este construtor continua escrito à mão: o @AllArgsConstructor gera um de 9 parâmetros
    // e não o substitui, e os testes usam esta versão curta
    public Usuario(String nome, String cpf, String login, String senha) {
        this.nome = nome;
        this.cpf = cpf;
        this.login = login;
        this.senha = senha;
    }

    @Override
    public boolean autenticar(String login, String senha) {
        return this.login.equals(login) && this.senha.equals(senha);
    }

    // Descreve a função do usuário no sistema; cada tipo de usuário sobrescreve (polimorfismo)
    public String descricaoFuncao() {
        return "Usuário do sistema";
    }
}