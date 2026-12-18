# Sistema de Rastreabilidade de Amostras Laboratoriais

Sistema para computador que acompanha uma amostra de laboratório do recebimento até a liberação do laudo. Cada mudança de status fica registrada no histórico, com data, hora e o usuário que a fez.

- **Autora:** Fernanda Moreira Barreto
- **Disciplina:** PRG03 – Programação Orientada a Objetos (Prof. Jonatas Bastos)
- **Instituição:** IFBA – Campus Irecê

## O que o sistema faz

1. **Cadastra a amostra**, com tipo, paciente e exames. Ela começa como "Recebida".
2. **Avança o status** na ordem: Recebida → Em Análise → Análise Concluída → Laudo Liberado.
3. **Rejeita a amostra** em qualquer etapa antes da liberação do laudo.
4. **Mostra o histórico** de mudanças da amostra.
5. **Emite o laudo**, somente quando a análise está concluída.
6. **Mantém os cadastros** de pacientes, exames e usuários.

Os requisitos completos estão no [documento de requisitos](ATIVIDADES/ATIVIDADE%2001%20-%20DOCUMENTO%20REQUISITOS/documento-de-requisitos.pdf).

## Como rodar

### Antes de começar

- JDK 21 ou mais novo
- Apache NetBeans
- MySQL 8 instalado e ligado
- Internet na primeira vez, para o Maven baixar as bibliotecas

### Passo a passo

1. No NetBeans, abra o projeto `prg03fernandamoreirabarreto` (**File → Open Project**).
2. Na pasta `src/main/resources`, copie o arquivo `application.properties.exemplo` e dê à cópia o nome `application.properties`.
3. Abra o `application.properties` e troque `SUA SENHA AQUI` pela senha do seu MySQL. Se o seu usuário não for `root`, troque também o `spring.datasource.username`.
4. Clique com o botão direito no projeto e escolha **Clean and Build**.
5. Clique com o botão direito no projeto e escolha **Run**. A tela de login vai abrir.

Não é preciso criar o banco: na primeira execução, o sistema cria o banco `prg03_projeto`, as tabelas, 3 pacientes e 5 exames.

O arquivo `application.properties` tem a senha do banco e **não vai para o Git**.

### Primeiro acesso

O banco começa sem usuários. Na tela de login, clique em **Cadastra-se** e preencha todos os campos:

- o CPF deve ter 11 números, sem pontos nem traço;
- a senha deve ter pelo menos 6 caracteres;
- o login não pode conter `admin`, `teste`, `root` nem `senha123`;
- escolha o perfil: Atendente, Técnico de Laboratório ou Responsável Técnico.

Depois, feche o cadastro e entre com o login e a senha criados.

### Rodar os testes

Clique com o botão direito no projeto e escolha **Test**. Devem passar 86 testes. O MySQL precisa estar ligado. Os testes que usam o banco desfazem o que gravaram.

### Se algo der errado

| Mensagem | O que fazer |
|---|---|
| `application.properties nao encontrado` | Faça o passo 2. |
| `Access denied for user` | Confira o usuário e a senha no `application.properties`. |
| `Communications link failure` | O MySQL está desligado. Ligue o serviço e rode de novo. |

## Tecnologias

Java 21, Java Swing, Spring Boot 3.2, Spring Data JPA, Hibernate 6.4, MySQL 8, Flyway, Lombok, JUnit 5 e Maven.

## Estrutura do projeto

```
prg03FernandaMoreiraBarreto
├── ATIVIDADES                      entregas da disciplina
├── diagrama                        diagrama de classes (imagem e draw.io)
└── prg03fernandamoreirabarreto     projeto Maven
    └── src
        ├── main
        │   ├── java/br/com/ifba
        │   │   ├── ProjetoApplication.java    início do sistema
        │   │   ├── amostra                    amostra, status e histórico
        │   │   ├── paciente                   pacientes
        │   │   ├── exame                      exames
        │   │   ├── laudo                      laudo
        │   │   ├── usuario                    usuários do sistema
        │   │   ├── perfil                     perfis do usuário
        │   │   ├── login                      tela de login
        │   │   ├── principal                  tela principal (menu)
        │   │   └── infrastructure             id das entidades, exceções e configuração do banco
        │   └── resources
        │       ├── application.properties.exemplo
        │       ├── imagens                    logo das telas
        │       └── db/migration               criação das tabelas (V1 a V7)
        └── test                               testes automatizados, nos mesmos pacotes do código
```

Os pacotes seguem o padrão `br.com.ifba.[funcionalidade].[camada]`. Por exemplo, `br.com.ifba.paciente.service` guarda o Service de Paciente. As camadas são `entity`, `repository`, `service`, `controller` e `view`. No usuário há também o pacote `funcao`, com as classes `Atendente`, `TecnicoLaboratorio` e `ResponsavelTecnico` da atividade de herança e polimorfismo: elas não são tabelas do banco, por isso não ficam em `entity`.

Cada tela chama o **Controller**, que chama o **Service**, que usa o **Repository** para acessar o banco. As regras do ciclo de vida da amostra ficam no `AmostraService`; as dos cadastros, no `PacienteService`, no `ExameService` e no `UsuarioService` (que exige o perfil).

## O que dá para cadastrar, editar e remover

| | Cadastrar | Listar | Editar | Remover |
|---|---|---|---|---|
| Usuário | Sim | Sim | Sim | Sim |
| Paciente | Sim | Sim | Sim | Sim, se não tiver amostra |
| Exame | Sim | Sim | Sim, se não estiver em um laudo | Sim, se não foi pedido em uma amostra |
| Amostra | Sim | Sim | Sim, enquanto está "Recebida" | Não: a amostra é rejeitada |
| Laudo | Sim | Sim, pela amostra | Não | Não |
| Histórico | Automático | Sim | Não | Não |

Amostra, laudo e histórico não são apagados porque o sistema é de rastreabilidade: tudo o que aconteceu com a amostra precisa continuar registrado.

## Diagrama de classes

![Diagrama de classes](diagrama/diagrama-de-classes.drawio.png)

As 9 relações entre entidades (a herança não entra na conta):

| Nº | Relação | Tipo |
|---|---|---|
| 1 | Paciente e Amostra | 1—N |
| 2 | Amostra e Exame | N—N |
| 3 | Amostra e MovimentacaoAmostra | 1—N |
| 4 | Amostra e Laudo | 1—1 |
| 5 | Usuario e Amostra | 1—N |
| 6 | Usuario e MovimentacaoAmostra | 1—N |
| 7 | Usuario e Laudo | 1—N |
| 8 | Laudo e Exame | N—N |
| 9 | Perfil e Usuario | 1—N |

Cada usuário tem um **perfil**, gravado na tabela `perfil` (migration V6). As classes `Atendente`, `TecnicoLaboratorio` e `ResponsavelTecnico` (pacote `usuario.funcao`) são da atividade de herança e polimorfismo: elas mostram o `descricaoFuncao()`, mas não são gravadas no banco.

## Decisões do projeto

### Sobrecarga: construtores de Usuario

- `Usuario()`: cria um usuário "em branco", útil quando os dados vão ser preenchidos aos poucos (ex.: um formulário de cadastro passo a passo, ou testes que só precisam de alguns atributos).
- `Usuario(nome, cpf, login, senha)`: cria o usuário já com os dados principais, útil quando todos esses valores já estão disponíveis de uma vez (ex.: dados capturados da Tela de Cadastro).

### Busca por login: List vs Map

- Com `List` (for): percorre os usuários um a um até achar; com 10 usuários são poucas comparações (imperceptível), mas com 10 mil pode chegar a 10 mil comparações por busca, e o tempo cresce junto com a lista.
- Com `Map` (HashMap): o login é a chave e o Java vai direto ao usuário, sem percorrer nada; o tempo é praticamente o mesmo com 10 ou com 10 mil usuários.
