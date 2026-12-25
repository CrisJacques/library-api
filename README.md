# Library API - Estudos de Spring Data JPA

Repositório de códigos para estudo e experimentação do **Spring Data JPA**. A aplicação modela uma biblioteca com autores e livros e reúne exemplos práticos de mapeamento objeto-relacional, repositórios, consultas, relacionamentos, transações e integração com PostgreSQL.

Também há um caderno de anotações embutido em [`anotacoes-gerais.md`](anotacoes-gerais.md), usado como material de estudo e consulta sobre Spring, JPA, Docker, Maven e configurações do projeto.

## O que este projeto cobre

### Entidades e mapeamento JPA

- Mapeamento de classes como entidades com `@Entity`, `@Table` e `@Column`.
- Identificadores UUID com `@Id` e `@GeneratedValue(strategy = GenerationType.UUID)`.
- Mapeamento de enumerações persistidas como texto com `@Enumerated(EnumType.STRING)`.
- Definição de precisões para valores monetários com `BigDecimal`.
- Relacionamento bidirecional entre `Autor` e `Livro`:
  - `@OneToMany(mappedBy = "autor")`;
  - `@ManyToOne`;
  - `@JoinColumn(name = "id_autor")`.
- Uso de Lombok para gerar getters, setters e métodos auxiliares das entidades.

### Spring Data repositories

- Criação de repositórios com `JpaRepository<Entity, ID>`.
- Operações prontas, como `save`, `findById`, `findAll`, `count` e `deleteById`.
- **Query Methods** derivados dos nomes dos métodos, incluindo:
  - filtros por atributo;
  - combinações com `And` e `Or`;
  - consultas com `Between`.
- Exemplos de persistência, atualização e exclusão.

### JPQL e consultas personalizadas

- Consultas com `@Query` usando entidades e atributos em vez de tabelas e colunas.
- Ordenação de resultados.
- Consultas com `distinct`, projeções e `join`.
- Parâmetros nomeados com `@Param`.
- Parâmetros posicionais.
- Operações de atualização e exclusão com `@Modifying` e `@Transactional`.

### Relacionamentos e transações

- Controle de carregamento entre entidades e diferenças entre `EAGER` e `LAZY`.
- Uso de `@Transactional` para manter a sessão aberta durante o acesso a relações lazy.
- Exemplos de carregamento de entidades relacionadas por meio do repositório.
- Estados de entidades do JPA, como `Transient` e `Managed`.
- Alterações detectadas pelo contexto de persistência sem necessidade de chamar `save` novamente.
- Configuração de persistência em cascata como exemplo de estudo.

### Banco de dados e infraestrutura

- PostgreSQL como banco de dados.
- Pool de conexões Hikari configurado manualmente como `DataSource`.
- Geração de tabelas pelo Hibernate com `ddl-auto: update`.
- Exemplos de configuração Docker para PostgreSQL e pgAdmin.
- Scripts SQL de apoio para criação das tabelas `autor` e `livro`.

## Tecnologias

| Tecnologia | Uso no projeto |
| --- | --- |
| Java 25 | Linguagem da aplicação |
| Spring Boot 4.2 | Inicialização e configuração da aplicação |
| Spring Data JPA | Persistência e implementação dos repositórios |
| Hibernate | ORM e implementação da JPA |
| PostgreSQL | Banco de dados relacional |
| HikariCP | Gerenciamento do pool de conexões |
| Lombok | Redução de código repetitivo nas entidades |
| Maven | Build e gerenciamento de dependências |
| JUnit 5 / Spring Boot Test | Testes de integração dos repositórios e transações |
| Docker | Provisionamento do PostgreSQL e pgAdmin |

## Estrutura resumida

```text
src/main/java/com/example/libraryapi
├── config/                 # Configuração manual do DataSource/Hikari
├── model/                  # Entidades, enums e mapeamentos JPA
├── repository/             # JpaRepository e consultas JPQL/Query Methods
└── service/                # Exemplos de operações transacionais

src/test/java/              # Testes de persistência, consultas e transações
anotacoes-gerais.md         # Caderno pessoal de estudos e comandos
data.sql                    # Script de criação das tabelas
comandos-docker.txt         # Comandos para containers PostgreSQL e pgAdmin
```

## Pré-requisitos

- JDK 25
- Maven ou o Maven Wrapper incluído no projeto
- Docker Desktop, opcional para executar PostgreSQL e pgAdmin

## Configuração do PostgreSQL

O projeto espera um banco chamado `library` com o usuário e senha `postgres`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/library
    username: postgres
    password: postgres
```

Com os arquivos do repositório, os containers podem ser iniciados com:

```powershell
docker network create library-network
docker run --name librarydb -p 5433:5432 -e POSTGRES_PASSWORD=postgres -e POSTGRES_USER=postgres -e POSTGRES_DB=library --network library-network postgres:19.0
docker run --name pgadmin4 -p 15432:80 -e PGADMIN_DEFAULT_EMAIL=admin@admin.com -e PGADMIN_DEFAULT_PASSWORD=admin --network library-network dpage/pgadmin4:9.19.0
```

Como o PostgreSQL está publicado na porta `5433` pelo comando acima, ajuste `spring.datasource.url` para:

```yaml
url: jdbc:postgresql://localhost:5433/library
```

O pgAdmin ficará disponível em `http://localhost:15432`.

## Executando

Na raiz do projeto:

```powershell
.\mvnw.cmd spring-boot:run
```

Para compilar e executar os testes:

```powershell
.\mvnw.cmd clean test
```

## Observação

Este é um projeto didático: há vários testes independentes que criam, atualizam ou removem dados. Execute-os com uma base de estudo descartável ou ajuste os IDs antes de reutilizar os exemplos.
