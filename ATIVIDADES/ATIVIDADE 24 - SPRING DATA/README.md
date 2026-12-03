# Atividade 24: Lombok e Log no projeto

Branch: `feature/atividade-24-spring-data`

## Resumo

Lombok entrou no projeto para tirar código repetitivo (getters, setters, construtores) e o `@Slf4j` passou a registrar o que o sistema faz, sem imprimir nada no console com `println`. A suíte de testes não foi alterada em nenhuma linha.

## Task 1: dependência e IDE

- Lombok `1.18.46` no `pom.xml` com `<scope>provided</scope>`. A versão é explícita porque o `pom.xml` não usa o parent do Spring Boot, e a 1.18.46 é a que tem suporte ao JDK 26.
- Bloco `<build>` com `maven-compiler-plugin` 3.15.0 e `annotationProcessorPaths` apontando para o Lombok. No JDK 26 o `javac` não ativa processadores de anotação sozinho, então sem esse bloco o Maven não gera os métodos.
- Prova: uma classe temporária com `@Getter` chamando um getter que não foi escrito. O Clean and Build deu `BUILD SUCCESS` e a classe foi apagada depois.
- No NetBeans com JDK 26, o editor ainda marca em vermelho os métodos gerados, mesmo com o Maven compilando. A referência é o `BUILD SUCCESS`, não a cor do editor.

## Task 2: entidade enxuta

A única `@Entity` do projeto é a `Usuario`. As classes `Amostra`, `Exame` e `Paciente` não são entidades.

- `@Getter` e `@Setter` em **cada atributo**, não no topo da classe.
- O id (em `PersistenceEntity`) ficou só com `@Getter`, sem setter.
- `@NoArgsConstructor` e `@AllArgsConstructor`.
- `@ToString(exclude = "senha")`: a senha nunca aparece no `toString`.
- Nenhuma entidade usa `@Data`.

### Decisões que fogem do slide

1. **`equals` e `hashCode` só pelo login, e não `exclude = "senha"`.** Antes da mudança, dois usuários eram iguais se tivessem o mesmo login, e testes antigos dependem disso. Com `exclude = "senha"`, o Lombok passaria a comparar quase todos os campos (nome, CPF, e-mail...) e o comportamento mudaria. Usei `@EqualsAndHashCode(callSuper = false, onlyExplicitlyIncluded = true)` com `@EqualsAndHashCode.Include` no login. A senha continua fora da comparação, como o slide pretende, e o comportamento foi preservado.
2. **Construtor de 4 parâmetros mantido à mão.** O `@AllArgsConstructor` gera um construtor de 9 parâmetros e não substitui `Usuario(nome, cpf, login, senha)`, que os testes usam.
3. **Id sem setter e o `FakeUsuarioDao`.** Nenhum teste chamava `setId`; só o `FakeUsuarioDao` (que fica em `src/main`). Ele agora atribui o id por reflexão, direto no campo, que é o que o Hibernate faz com o banco real. Nenhum arquivo de teste precisou mudar.

## Task 3: a suíte não mudou

- 42 testes, todos verdes (`barra-verde.png`).
- Nenhum arquivo de `src/test` aparece no diff da branch:

```
git diff --name-only origin/main...HEAD | Select-String "src/test"
(sem resultado)
```

Saída de `git diff --stat origin/main...HEAD`:

```
 prg03fernandamoreirabarreto/pom.xml                | 31 +++++++
 .../infrastructure/entity/PersistenceEntity.java   | 21 ++---
 .../ifba/usuario/controller/UsuarioController.java | 11 ++-
 .../br/com/ifba/usuario/dao/FakeUsuarioDao.java    | 17 +++-
 .../java/br/com/ifba/usuario/entity/Usuario.java   | 97 +++++++++-------------
 .../repository/UsuarioRepositoryAdapter.java       | 34 ++++++--
 .../com/ifba/usuario/service/UsuarioService.java   | 43 ++++++----
 .../main/resources/application.properties.exemplo  | 18 +++-
 8 files changed, 169 insertions(+), 103 deletions(-)
```

![git diff --stat](git-diff-stat.png)

![Barra verde](barra-verde.png)

### Quantas linhas foram apagadas

O total da branch é **103 linhas apagadas** e 169 inseridas. O saldo é positivo porque a branch também acrescenta o bloco do Lombok no `pom.xml`, a configuração de log e as mensagens de log no Service e no Adapter. O código repetitivo da entidade foi o que encolheu: o commit só do Lombok nas entidades (`PersistenceEntity`, `Usuario` e `FakeUsuarioDao`) teve 64 inserções e 71 remoções, e a `Usuario` sozinha teve 97 linhas alteradas, quase todas removidas (getters, setters, `equals`, `hashCode` e construtor vazio escritos à mão).

## Task 4: `@RequiredArgsConstructor`

Os construtores escritos à mão saíram de `UsuarioService`, `UsuarioController` e `UsuarioRepositoryAdapter`. Em todos, o atributo injetado é `final`, que é o que faz o construtor gerado receber a dependência. A aplicação sobe normalmente e as telas abrem (`tela-abrindo.png`).

![Tela abrindo](tela-abrindo.png)

## Task 5: `@Slf4j`

- As buscas por `System.out`, `System.err` e `printStackTrace` não acharam nada: o projeto já não imprimia no console. Por isso os logs foram **acrescentados** onde fazem sentido, e não trocados.
- `UsuarioService`: `INFO` (salvar, atualizar, excluir), `DEBUG` (regras aprovadas) e `WARN` (CPF inválido, senha curta, palavra proibida, login já em uso).
- `UsuarioRepositoryAdapter`: `ERROR` quando a gravação falha no banco.
- Todas as mensagens usam `{}`, nunca concatenação.
- **Nada sensível vai para o log.** Aparece só o login. Nunca a senha nem o CPF. No `ERROR` vai só o tipo da exceção (por exemplo `DataIntegrityViolationException`), porque a mensagem do MySQL para CPF duplicado traz o CPF completo.
- Configuração em `application.properties` (e no `.exemplo`): `INFO` no geral, `DEBUG` para `br.com.ifba`, bibliotecas em `WARN`, banner desligado, `show_sql` e `format_sql` em `false` para o console mostrar só as mensagens do projeto.

![Console com os logs](console-logs.png)

## Segurança

O `application.properties` real (com a senha do banco) continua no `.gitignore` e não está no repositório. Só o `application.properties.exemplo` é versionado.
