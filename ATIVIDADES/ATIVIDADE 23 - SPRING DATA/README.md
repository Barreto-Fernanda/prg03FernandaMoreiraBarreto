# Atividade 23 - Spring Data JPA

## O que mudou, por Task

### Task 1: dependência e configuração
- `pom.xml`: acrescentado o `spring-boot-starter-data-jpa` (3.2.0). Ele gera a implementação dos repositórios e traz o pool de conexões.
- `application.properties`: acrescentada a linha `spring.jpa.hibernate.ddl-auto=validate`. Quem cria e altera as tabelas é o Flyway (migrations); o Hibernate só confere se as entidades batem com o banco.
- O `application.properties` real (com a senha) continua fora do GitHub; só o `application.properties.exemplo` é versionado.

### Task 2: apagar o que ficou sem dono
Foram apagados: `GenericDao`, `GenericIDao`, `UsuarioDao`, `JPAUtil`, o `persistence.xml` (a configuração agora vem do `application.properties`) e o `UsuarioDaoTest` (explicado na Task 3). Em seu lugar entraram `UsuarioRepository` (uma interface do Spring Data) e `UsuarioRepositoryAdapter`.

Saída do `git diff --stat` desse commit:

```
 .../br/com/ifba/infrastructure/dao/GenericDao.java | 122 -----------------
 .../com/ifba/infrastructure/dao/GenericIDao.java   |  31 -----
 .../infrastructure/util/ConfiguracaoBanco.java     |   2 +-
 .../br/com/ifba/infrastructure/util/JPAUtil.java   |  64 ---------
 .../java/br/com/ifba/usuario/dao/UsuarioDao.java   |  65 ---------
 .../java/br/com/ifba/usuario/dao/UsuarioIDao.java  |  34 +++--
 .../ifba/usuario/repository/UsuarioRepository.java |  28 ++++
 .../repository/UsuarioRepositoryAdapter.java       |  77 +++++++++++
 .../com/ifba/usuario/service/UsuarioService.java   |   2 +-
 .../src/main/resources/META-INF/persistence.xml    |  12 --
 .../br/com/ifba/usuario/dao/UsuarioDaoTest.java    | 151 ---------------------
 11 files changed, 132 insertions(+), 456 deletions(-)
```

**Total removido: 456 linhas** (132 acrescentadas, saldo de 324 linhas a menos). Só os quatro arquivos apagados por inteiro do acesso a dados (`GenericDao`, `GenericIDao`, `JPAUtil` e `UsuarioDao`) somam 122 + 31 + 64 + 65 = 282 linhas que o Spring Data passou a gerar sozinho.

### Task 3: a suíte não muda
Nenhuma classe de teste foi **alterada**. A única mudança em testes foi **remover** o `UsuarioDaoTest`: ele existia para testar o `UsuarioDao`, que a Task 2 manda apagar, e deixaria de compilar. Esses eram os únicos testes que usavam o MySQL de verdade, e o que eles cobriam (a regra do login repetido) continua coberto pelo `UsuarioServiceTest`, que não foi editado.

Evolução da suíte: 40 testes antes; 35 depois de apagar o `UsuarioDaoTest` (5 testes); 39 com o `UsuarioServiceLoginTest` (Task 4, classe nova); **42** com o `UsuarioRepositoryConsultaTest` (Task 5, classe nova). Todos passam (print da barra verde abaixo).

Para conferir que nenhum teste existente foi editado:

```
git diff --name-status origin/main...HEAD -- prg03fernandamoreirabarreto/src/test
```

O resultado deve ter só `D` (o `UsuarioDaoTest`) e `A` (as duas classes novas), e nenhuma linha com `M`.

### Task 4: consulta derivada (`existsByLogin`)
- No `UsuarioRepository`: `boolean existsByLogin(String login)` e `boolean existsByLoginAndIdNot(String login, Long id)`.
- No `UsuarioService`, a regra do login repetido deixou de buscar o usuário inteiro no banco e testar se veio `null`. Agora faz a pergunta direta, "existe?", e o banco responde só sim ou não:
  - usuário novo (id nulo): `existsByLogin`;
  - usuário em edição: `existsByLoginAndIdNot`, para manter o próprio login não contar como repetição. Com id nulo não se usa `IdNot`, porque em SQL `id <> NULL` nunca é verdadeiro e um login repetido passaria despercebido.
- Teste: `UsuarioServiceLoginTest` (4 testes, sem banco, com um espião sobre o `FakeUsuarioDao` que conta qual consulta o Service usou). Os 8 testes do `UsuarioServiceTest` continuam passando sem alteração.

### Task 5: consulta com `@Query`
`buscarPorCargoENome(cargo, trecho)` no `UsuarioRepository`: usuários de um cargo cujo nome contém um trecho (sem diferenciar maiúsculas), em ordem alfabética. Como consulta derivada, o nome seria `findByCargoAndNomeContainingIgnoreCaseOrderByNomeAsc`, difícil de ler; com `@Query` e JPQL o nome do método diz o que é buscado e a consulta diz como.

Teste: `UsuarioRepositoryConsultaTest` (3 testes), com `@DataJpaTest` e `@AutoConfigureTestDatabase(replace = NONE)`, que usa o MySQL configurado. Cada teste roda numa transação desfeita no final, então não deixa dados no banco. Cobre o filtro pelas duas condições com ordenação, o resultado vazio e o trecho vazio.

## Decisões

- **O repositório não estende o `UsuarioIDao`.** O `JpaRepository` tem `findById` devolvendo `Optional<Usuario>`, e o contrato do projeto devolve `Usuario`: os tipos de retorno conflitam. Por isso o `UsuarioRepositoryAdapter` (`@Repository`) implementa o `UsuarioIDao` e delega ao `UsuarioRepository`. A vantagem: o `UsuarioService`, o `FakeUsuarioDao` e o `UsuarioServiceTest` ficaram sem nenhuma alteração, e o contrato continua só com o que o Service precisa (princípio I do SOLID).
- **`pom.xml`:** como o `spring-boot-starter-test` (necessário ao `@DataJpaTest`) traz o JUnit 5.10, foram removidas as dependências antigas `junit-jupiter-api`, `-params` e `-engine` na versão 5.6.0, que conviviam com o `junit-jupiter` 5.10.2. Duas versões da mesma biblioteca podem quebrar em tempo de execução.

## Prints

Tela abrindo (`ProjetoApplication`):

![Tela de login abrindo](tela-abrindo.png)

Barra verde, suíte completa (42 testes):

![Testes passando](testes-passando.png)
