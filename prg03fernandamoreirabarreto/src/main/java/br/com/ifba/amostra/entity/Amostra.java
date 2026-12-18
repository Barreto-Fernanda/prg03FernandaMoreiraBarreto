package br.com.ifba.amostra.entity;

// Enum com os status possíveis da amostra
import br.com.ifba.amostra.enums.StatusAmostra;
// Superclasse que guarda o id (com @Id e @GeneratedValue) de todas as entidades
import br.com.ifba.infrastructure.entity.PersistenceEntity;
// Usuário do sistema (atendente, técnico ou responsável técnico, conforme o perfil)
import br.com.ifba.usuario.entity.Usuario;
// Diz quais operações na amostra se repetem nos objetos ligados a ela
import jakarta.persistence.CascadeType;
// Configura a coluna do banco (obrigatória, tamanho)
import jakarta.persistence.Column;
// Marca a classe como entidade: o Hibernate passa a tratá-la como uma tabela
import jakarta.persistence.Entity;
// Opções de gravação de um enum: pelo nome (STRING) ou pela posição (ORDINAL)
import jakarta.persistence.EnumType;
// Diz ao Hibernate como gravar um enum no banco
import jakarta.persistence.Enumerated;
// Define o nome da coluna que guarda a chave estrangeira
import jakarta.persistence.JoinColumn;
// Define a tabela do meio de uma relação N—N
import jakarta.persistence.JoinTable;
// Relação muitos-para-muitos: muitas amostras para muitos exames
import jakarta.persistence.ManyToMany;
// Relação muitos-para-um: muitas amostras para um paciente
import jakarta.persistence.ManyToOne;
// Relação um-para-muitos: uma amostra para muitas movimentações
import jakarta.persistence.OneToMany;
// Define a ordem em que a lista vem do banco
import jakarta.persistence.OrderBy;
// Define o nome da tabela no banco
import jakarta.persistence.Table;
// Implementação de lista usada no histórico e na cópia que o getExames() devolve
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
// Lombok: gera os setters em tempo de compilação
import lombok.Setter;
// Permite fixar o tipo exato da coluna no banco
import org.hibernate.annotations.JdbcTypeCode;
// Lista dos tipos de coluna (VARCHAR, INTEGER...)
import org.hibernate.type.SqlTypes;
// Paciente: dono da amostra
import br.com.ifba.paciente.entity.Paciente;
// Exame que pode ser pedido para a amostra
import br.com.ifba.exame.entity.Exame;

// Material biológico acompanhado pelo sistema (tabela criada pela migration V4).
// O construtor vazio é protected: só a JPA usa. No código, a amostra sempre nasce
// com tipo e paciente, pelo construtor de baixo
@Entity
@Table(name = "amostra")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Amostra extends PersistenceEntity {

    @Getter @Setter
    @Column(nullable = false, length = 50)
    private String tipo;

    // RELAÇÃO 1 (Paciente 1—N Amostra): muitas amostras podem ser do mesmo paciente.
    // optional = false: não existe amostra sem paciente.
    // @JoinColumn: a coluna paciente_id da tabela amostra guarda o id do paciente
    @Getter @Setter
    @ManyToOne(optional = false)
    @JoinColumn(name = "paciente_id", nullable = false)
    private Paciente paciente;

    // RELAÇÃO 5 (Usuario 1—N Amostra): o atendente que registrou a amostra.
    // Sem @Setter: quem registrou não muda depois
    @Getter
    @ManyToOne
    @JoinColumn(name = "atendente_id", updatable = false)
    private Usuario atendente;

    // RELAÇÃO 2 (Amostra N—N Exame): uma amostra tem vários exames e o mesmo exame
    // aparece em várias amostras. Quem guarda os pares é a tabela amostra_exame:
    // joinColumns aponta para a amostra e inverseJoinColumns aponta para o exame.
    // Set e não List: a mesma amostra não pode ter o exame repetido (chave dupla da V4).
    // Sem cascade: os exames já existem no banco, a amostra só aponta para eles.
    // Sem @Getter: o getExames() é escrito à mão porque devolve uma cópia
    @ManyToMany
    @JoinTable(name = "amostra_exame",
            joinColumns = @JoinColumn(name = "amostra_id"),
            inverseJoinColumns = @JoinColumn(name = "exame_id"))
    private Set<Exame> exames = new LinkedHashSet<>();

    // RF02: toda amostra nasce com o status RECEBIDA.
    // EnumType.STRING grava o nome ("RECEBIDA") e não a posição, que mudaria se o enum mudasse.
    // @JdbcTypeCode(VARCHAR): a coluna da V4 é VARCHAR; sem isto o Hibernate 6 pode esperar
    // o tipo ENUM do MySQL e o ddl-auto=validate recusaria subir a aplicação
    // Sem @Setter: o status só muda pelo alterarStatus(), que também registra o histórico
    @Getter
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 30)
    private StatusAmostra status = StatusAmostra.RECEBIDA;

    // RELAÇÃO 3 (Amostra 1—N MovimentacaoAmostra): o histórico da amostra.
    // mappedBy: quem guarda a chave estrangeira é o atributo "amostra" da MovimentacaoAmostra.
    // cascade PERSIST: gravar a amostra grava junto as movimentações novas (e nunca apaga).
    // Sem @Getter: o getMovimentacoes() é escrito à mão porque devolve uma lista só de leitura
    @OneToMany(mappedBy = "amostra", cascade = CascadeType.PERSIST)
    @OrderBy("dataHora ASC, id ASC")
    private List<MovimentacaoAmostra> movimentacoes = new ArrayList<>();

    // Versão sem atendente, usada nos testes de domínio: chama o construtor completo
    public Amostra(String tipo, Paciente paciente) {
        this(tipo, paciente, null);
    }

    // Construtor completo: é o que o sistema usa para cadastrar
    public Amostra(String tipo, Paciente paciente, Usuario atendente) {
        this.tipo = tipo;
        this.paciente = paciente;
        this.atendente = atendente;
        // CU01: a chegada da amostra é a primeira movimentação (não existe status anterior)
        movimentacoes.add(new MovimentacaoAmostra(this, null, status, atendente));
    }

    // RF07: muda o status e registra a movimentação no mesmo lugar,
    // assim é impossível mudar um sem registrar o outro.
    // Aqui não se confere se a mudança é permitida: essa regra fica no Service
    // usuario é quem fez a mudança (relação 6)
    public void alterarStatus(StatusAmostra novoStatus, Usuario usuario) {
        movimentacoes.add(new MovimentacaoAmostra(this, status, novoStatus, usuario));
        this.status = novoStatus;
    }

    // Versão sem usuário, usada nos testes de domínio: chama a versão completa
    public void alterarStatus(StatusAmostra novoStatus) {
        alterarStatus(novoStatus, null);
    }

    // Devolve o histórico só para leitura: tentar adicionar ou remover dá erro
    public List<MovimentacaoAmostra> getMovimentacoes() {
        return List.copyOf(movimentacoes);
    }

    // Devolve uma cópia da lista: quem chama não consegue mexer na lista original
    public List<Exame> getExames() {
        return new ArrayList<>(exames);
    }

    // Único jeito de colocar um exame na amostra; se ele já estiver nela, nada muda
    public void adicionarExame(Exame exame) {
        exames.add(exame);
    }

    // Troca os exames pedidos pelos novos (usado na edição da amostra)
    public void trocarExames(Collection<Exame> novosExames) {
        exames.clear();
        exames.addAll(novosExames);
    }
}
