# Library API

API REST construída com Spring Boot para cadastro e consulta de autores e livros. O projeto reúne exemplos práticos de Spring Web, Spring Data JPA, Hibernate, PostgreSQL, relacionamentos, auditoria, validações de domínio e testes.

Também há um caderno de anotações em [`anotacoes-gerais.md`](anotacoes-gerais.md), usado como material de estudo e consulta sobre Spring, JPA, Docker, Maven e configurações do projeto.

## Funcionalidades da API

- Cadastro, consulta, atualização e exclusão de autores.
- Pesquisa de autores por nome e/ou nacionalidade.
- Cadastro de livros associados a autores existentes.
- Auditoria automática das entidades com data de cadastro e atualização.
- Validação de autores duplicados.
- Impedimento da exclusão de autores que possuem livros cadastrados.
- Respostas HTTP com códigos e cabeçalhos apropriados para cada operação.

## Recursos da API

### Autores

| Método | Rota | Descrição |
| --- | --- | --- |
| `POST` | `/autores` | Cadastra um autor |
| `GET` | `/autores/{id}` | Obtém os detalhes de um autor |
| `GET` | `/autores?nome=...&nacionalidade=...` | Pesquisa autores por nome e/ou nacionalidade |
| `PUT` | `/autores/{id}` | Atualiza os dados de um autor |
| `DELETE` | `/autores/{id}` | Exclui um autor sem livros cadastrados |

Exemplo de cadastro:

```json
POST /autores
Content-Type: application/json

{
  "nome": "Machado de Assis",
  "dataNascimento": "1839-06-21",
  "nacionalidade": "Brasileira"
}
```

Uma criação bem-sucedida retorna `201 Created`, com o endereço do novo autor no cabeçalho `Location`.

A pesquisa aceita os parâmetros opcionais `nome` e `nacionalidade`. Quando ambos são informados, a consulta filtra pelos dois valores.

### Livros

| Método | Rota | Descrição |
| --- | --- | --- |
| `POST` | `/livros` | Cadastra um livro associado a um autor |

Exemplo de cadastro:

```json
POST /livros
Content-Type: application/json

{
  "isbn": "9788535914849",
  "titulo": "Dom Casmurro",
  "dataPublicacao": "1899-01-01",
  "genero": "ROMANCE",
  "preco": 39.90,
  "autorId": "550e8400-e29b-41d4-a716-446655440000"
}
```

Uma criação bem-sucedida retorna `201 Created`, com o endereço do novo livro no cabeçalho `Location`.

Os gêneros aceitos são: `FICCAO`, `FANTASIA`, `MISTERIO`, `ROMANCE`, `BIOGRAFIA` e `CIENCIA`.

## Regras e respostas

- Não é permitido cadastrar dois autores com o mesmo nome, data de nascimento e nacionalidade; a API retorna `409 Conflict`.
- Não é permitido excluir um autor que possui livros associados; a API retorna `409 Conflict`.
- Ao cadastrar um livro com um `autorId` inexistente, a API retorna `404 Not Found`.
- Ao consultar ou excluir um autor inexistente, a API retorna `404 Not Found`.
- Atualização bem-sucedida de um autor retorna `204 No Content`.
- Exclusão bem-sucedida de um autor retorna `204 No Content`.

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

### API REST e validações

- Controllers REST com `@RestController` e mapeamento por verbos HTTP.
- Criação de recursos com `201 Created` e cabeçalho `Location`.
- Pesquisa de autores com parâmetros opcionais.
- DTOs para entrada e saída dos dados.
- Uso de exceções de domínio para conflito e recursos não encontrados.
- Validação de autores duplicados antes do cadastro e da atualização.
- Impedimento de exclusão de autores associados a livros.
- Auditoria automática das entidades com `@CreatedDate`, `@LastModifiedDate` e `@EntityListeners`.

### Banco de dados e infraestrutura

- PostgreSQL como banco de dados.
- Pool de conexões Hikari configurado manualmente como `DataSource`.
- Configuração didática do Hibernate para geração automática com `ddl-auto: update` e criação manual com `ddl-auto: none`.
- Exemplos de configuração Docker para PostgreSQL e pgAdmin.
- Scripts SQL de apoio para criação das tabelas `autor` e `livro`.

## Tecnologias

| Tecnologia | Uso no projeto |
| --- | --- |
| Java 25 | Linguagem da aplicação |
| Spring Boot 4.2 | Inicialização e configuração da aplicação |
| Spring Web | Construção da API REST |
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
├── controller/             # Controllers REST, DTOs e tratamento de exceções
├── model/                  # Entidades, enums e mapeamentos JPA
├── repository/             # JpaRepository e consultas JPQL/Query Methods
├── service/                # Casos de uso, mapeamentos e operações transacionais
├── validator/              # Validações de regras de domínio
└── exceptions/             # Exceções de negócio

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

Como `spring.jpa.hibernate.ddl-auto` está configurado como `none`, execute o script [`data.sql`](data.sql) manualmente para criar as tabelas `autor` e `livro` no banco `library`.

No pgAdmin, abra o banco `library`, execute o conteúdo de `data.sql` e confirme que as tabelas foram criadas.

## Executando

Na raiz do projeto:

```powershell
.\mvnw.cmd spring-boot:run
```

Por padrão, a API ficará disponível em `http://localhost:8080`. Os recursos ficam sob `/autores` e `/livros`.

Exemplo de teste rápido no PowerShell:

```powershell
Invoke-RestMethod -Method Post -Uri "http://localhost:8080/autores" `
  -ContentType "application/json" `
  -Body '{"nome":"Machado de Assis","dataNascimento":"1839-06-21","nacionalidade":"Brasileira"}'

Invoke-RestMethod -Method Get -Uri "http://localhost:8080/autores"
```

Para compilar e executar os testes:

```powershell
.\mvnw.cmd clean test
```

## Observação

Este é um projeto didático: há vários testes independentes que criam, atualizam ou removem dados. Execute-os com uma base de estudo descartável ou ajuste os IDs antes de reutilizar os exemplos.
