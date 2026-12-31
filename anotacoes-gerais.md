# Anotações Gerais
Este arquivo reúne anotações úteis para entendimento e consulta futura referente a diversos conceitos do Spring.

## Buildando a aplicação pela primeira vez ou quando forem feitas alterações no pom.xml
- No menu do Maven, localizado do quadro à direita, clicar em `clean` e segurando a tecla `ctrl` clicar em `install`. 
- Logo após, clicar no botão `Run Maven Build`. Isso é equivalente a fazer `mvn clean install` na linha de comando.
- Pode ocorrer erro no build se foi adicionada a dependência do Spring Data JPA, mas ainda não há conexão com um banco de dados configurada, ou não há banco de dados em memória (por exemplo, H2). Para resolver esse problema, basta configurar a conexão com o banco de dados, ou desativar a etapa `test`, usando o botão `Toggle Skip Tests Mode`. (Ou rodando o build pela linha de comando: `mvn clean install -DskipTests`).
- Obs.: Caso não apareça o símbolo do Maven no menu da direita da tela, basta acessar o menu `View > Tool Windows > Maven`.

------------------------------------------------------------------------------------------------------------------
## Docker
### Primeiros passos
- Para verificar se o Docker está instalado:
```docker --version```
- Para verificar quais containers do Docker estão rodando:
```docker ps```
- Caso o Docker não esteja rodando, basta abrir o Docker Desktop que o Docker é iniciado automaticamente.

### Criando containeres a partir de imagens
- Exemplo de linha de comando para o Postgres:
```
docker run --name librarydb -p 5433:5432 -e POSTGRES_PASSWORD=postgres -e POSTGRES_USER=postgres -e POSTGRES_DB=library postgres:19.0
```
  - A linha de comando acima é composta dos seguintes parâmetros:
    - `name`: nome do container que será criado
    - `p`: porta a ser exposta (mais detalhes abaixo)
    - `e`: variáveis de ambiente (um para cada variável a ser definida. Os nomes das variáveis e seus significados estão na documentação do postgres no Docker Hub)
    - O último parâmetro é o nome da imagem a partir da qual o container será criado (também disponível na documentação do postgres no Docker Hub)
  - Na linha de comando acima, o `5433:5432` significa que a porta 5432 do container (número da direita) será espelhada na porta 5433 da máquina host (a máquina local). O número da esquerda pode ser qualquer porta da máquina local que esteja livre, mas o número da direita sempre deve ser 5432, que é a porta oficial do Postgres.
- Exemplo de linha de comando para o Pgadmin (client oficial do Postgres):
```
docker run --name pgadmin4 -p 15432:80 -e PGADMIN_DEFAULT_EMAIL=admin@admin.com -e PGADMIN_DEFAULT_PASSWORD=admin dpage/pgadmin4:9.19.0
```

### Parando, iniciando e listando containers
- Parando um container:
```
docker stop <nome_do_container>
```
por exemplo: 
```
docker stop pgadmin4
```
- Iniciando um container:
```
docker start <nome_do_container>
```
por exemplo: 
```
docker start pgadmin4
```
- Listando todos os containers, inclusive os que estão parados:
```
docker ps -a
```

### Criando uma network para conectar os containers
- Motivação: fazer os containers se enxergarem para que possam se comunicar.
- É preciso fazer isso porque simplesmente expor as aplicações que estão dentro dos containers em portas no host não será suficiente para fazer os containers se comunicarem. 
  - Por exemplo, se temos um container que possui o Postgres que está rodando na porta 5432 do Host e temos um Pgadmin que está rodando na porta 15432 do mesmo Host, isso não significa que as duas aplicações irão se comunicar naturalmente. Um fato que comprova isso é quando configuramos no Pgadmin o endereço do banco ao qual queremos conectar como localhost:5432 ocorre erro ao tentar estabelecer conexão porque o Pgadmin assume que localhost é o próprio container do Pgadmin, ao invés de ser o Host.
- A network que será criada para permitir a comunicação dos containeres deve ser criada antes dos containeres em si serem criados. Se eles já foram criados, devem ser parados com o `docker stop` e depois removidos com `docker container rm <nome_do_container>`. Por exemplo:
```
docker stop pgadmin4
docker container rm pgadmin4
```
- Criando a network:
```
docker network create <nome_da_network>
```
Por exemplo:
```
docker network create library-network
```
Feito isso, basta criar o container normalmente, apenas adicionando o parâmetro `--network` com o nome da network criada logo antes do nome da imagem. Por exemplo:
```
docker run --name librarydb -p 5432:5432 -e POSTGRES_PASSWORD=postgres -e POSTGRES_USER=postgres -e POSTGRES_DB=library --network library-network postgres:19.0
```

- Agora que os containers estão se comunicando através da network criada dentro do Docker, é possível configurar o `Pgadmin` para se comunicar com o banco que está no container `librarydb`. Para isso, na aba `Connection`, o host deve ser o nome do container onde está o banco e a porta deve ser a porta de dentro do container onde está o banco (número da direita do comando `docker run` acima).

### Executando containers em modo background (não precisa manter o prompt aberto)
- Para executar os containers em modo background, basta adicionar `-d` na linha de comando logo antes do nome da imagem no comando `docker run`.

### Verificando se uma porta está livre
O comando abaixo vai informar detalhes de quem está ocupando a porta, caso esteja ocupada. Se não retornar nada, a porta está livre.
```
netstat -aof | findstr 5432
```
------------------------------------------------------------------------------------------------------------------
## Spring Data JPA
### Geração das tabelas de forma manual ou gerenciada pela aplicação
- Para que as tabelas do banco de dados sejam geradas pela própria aplicação, através da leitura das anotações `@Entity` e etc, fazer a seguinte configuração:
```yaml
spring:
  jpa:
    hibernate:
      ddl-auto: update
```

- Para que as tabelas do banco de dados sejam geradas manualmente a partir de scripts SQL, sem intervenção da aplicação, fazer a seguinte configuração:
```yaml
spring:
  jpa:
    hibernate:
      ddl-auto: none
```

### Anotações JPA nas classes
`@Entity`: Obrigatória para avisar que está sendo feito um mapeamento de entidade JPA. Se colocar só @Table não vai
funcionar.

`@Table`: É opcional, se colocar só @Entity vai funcionar. Através da anotação @Table é possível modificar algumas
propriedades da entidade (por exemplo, o nome da tabela a ser criada no banco de dados).

`@Column`: É opcional, sempre que anotamos uma classe com @Entity o Spring Data JPA já sabe que cada
atributo da classe será uma coluna na tabela. Essa anotação é usada para customizar algumas propriedades das
colunas. Por padrão, o nome do atributo será o nome da coluna correspondente no banco de dados, se quisermos alterar isso basta usar o campo `name` dentro de @Column.

### Construtores, Getters e Setters
Para que o Spring Data JPA consiga criar e manipular as entidades, as classes de entidade precisam possuir getters, setters e um construtor vazio. Os Getters e Setters podem ser criados manualmente ou gerados pelo Lombok. Para ter o construtor vazio, não é preciso fazer nada, pois quando não declaramos um construtor na classe o Java já sabe que deve existir um construtor vazio. Caso em algum momento seja necessário criar um construtor que não seja vazio, aí sim será preciso declarar explicitamente um construtor vazio.

### Declarando atributos monetários
É possível usar `Double` ou `BigDecimal` como tipo. O `BigDecimal` tem uma precisão maior, sendo mais indicado para campos monetários.

Exemplo de declaração na classe:
```java
@Column(nullable = false, precision = 18, scale = 2)
private BigDecimal preco;
```
É equivalente ao seguinte no banco de dados:
```sql
preco numeric(18,2) not null
```
Ou seja, o `preco` terá 18 posições, onde 2 serão decimais (16 casas antes da vírgula e 2 depois).

### Delegando ao Spring Data JPA a tarefa de inserir data de criação e atualização nos registros
- Para isso, basta criar atributos na entidade para armazenar essas datas e utilizar uma das anotações abaixo.
- Para inserir data de criação automaticamente, usar a anotação `@CreatedDate`:
```java
@CreatedDate
@Column(name = "data_cadastro")
private LocalDateTime dataCadastro;
```
- Para inserir data de atualização automaticamente, usar a anotação `@LastModifiedDate`:
```java
@LastModifiedDate
@Column(name = "data_atualizacao")
private LocalDateTime dataAtualizacao;
```
- Para ambos casos, o Spring Data JPA usará a data e hora atual para preencher o campo, quando for o caso de criação ou atualização do registro.
- Para que essas anotações funcionem, é preciso adicionar `@EntityListeners(AuditingEntityListener.class)` logo acima do nome da classe (onde colocamos as anotações do Lombok).
- E para que o EntityListener funcione, é preciso adicionar a anotação `@EnableJpaAuditing` na classe principal da aplicação:
```java
@SpringBootApplication
@EnableJpaAuditing
public class LibraryApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(LibraryApiApplication.class, args);
    }

}
```

### Relacionamentos entre entidades
- Como saber se uso @OneToMany ou @ManyToOne?
  - Levar em conta sempre a seguinte lógica:
    - Primeiro a situação da classe atual
    - Depois a situação do atributo com o qual estamos fazendo o relacionamento
  - Por exemplo: Autores x Livros
```java
public class Livro {

    //<... código da classe>

    @ManyToOne // Muitos livros (esta classe) para um autor (atributo da chave estrangeira)
    @JoinColumn(name = "id_autor") // O JoinColumn é a anotação que dá nome a colunas que fazem relacionamento entre entidades
    private Autor autor; // Como está sendo feito um mapeamento objeto relacional, devemos indicar um objeto aqui, ao invés do id do autor
}
```
Na outra classe:
```java
public class Autor {

    //<... código da classe>

    /**
     * Dentro do mappedBy vai o nome do atributo que referencia esta classe na outra classe do relacionamento.
     * O mappedBy indica que este atributo não é uma coluna na tabela que representa esta classe, ele apenas faz o
     * relacionamento entre as duas entidades.
     */
    @OneToMany(mappedBy = "autor") // Um autor (esta classe) pode ter muitos livros (atributo)
    private List<Livro> livros;
}
```

### Fetch type (trazer ou não imediatamente as entidades relacionadas)
#### Relações ManyToOne
- Para relações `ManyToOne` (por exemplo livro x autor, onde vários livros tem o mesmo autor), o fetch type padrão é o `FetchType.EAGER`, que significa por exemplo que quando um livro for carregado do banco de dados, o autor já vem junto (ou seja, será feito o `join` entre as tabelas).

#### Relações OneToMany
- Para relações `OneToMany` (por exemplo, um autor tem vários livros), o fetch type padrão é o `FetchType.LAZY`, que significa por exemplo que quando um autor for carregado do banco de dados, os seus livros são serão carregados junto de cara, eles serão carregados apenas quando necessário.
- Ou seja, nesse caso não será feito o `join` com as tabelas dos relacionamentos, o que evita que a consulta fique muito pesada.

#### Uso da anotação @Transactional nos casos de carregamento lazy de entidades relacionadas
- Quando o `FetchType.LAZY` é configurado, o código da consulta pode permanecer o mesmo do caso do `FetchType.EAGER`, mas nesse caso precisamos anotar o método onde estão as consultas com a anotação `@Transactional` do Spring, para que as consultas sejam feitas dentro da mesma transação, para não dar `LazyInitializationException`. Segue um exemplo:
```java
@Test
@Transactional
void buscarLivroTest(){
    UUID id = UUID.fromString("c080a0fd-24a9-4068-8164-44cff19ebbd5");
    Livro livro = repository.findById(id).orElse(null);

    System.out.println("Livro:");
    System.out.println(livro.getTitulo());

    System.out.println("Autor:");
    System.out.println(livro.getAutor().getNome());

}
```
- No caso acima, o autor do livro só vai ser buscado quando necessário, ou seja, nessa linha: `System.out.println(livro.getAutor().getNome());`
- Caso não seja desejado usar a anotação `@Transactional`, por exemplo para poder ter mais controle sobre a busca das informações, será necessário buscar manualmente os dados da entidade relacionada. Segue abaixo uma comparação usando e não usando a anotação `@Transactional`:
- Usando `@Transactional`:
```java
@Test
@Transactional
void listarLivrosAutorTransactional(){
    var id = UUID.fromString("ed27c00f-f796-46d7-974c-599411f9ea45");
    var autor = repository.findById(id).get();
    autor.getLivros().forEach(System.out::println);
}
```
- Carregando manualmente as entidades relacionadas (ou seja, chamando explicitamente o repository e inserindo os resultados no objeto da entidade relacionada criado anteriormente):
```java
@Test
void listarLivrosAutor(){
    var id = UUID.fromString("ed27c00f-f796-46d7-974c-599411f9ea45");
    var autor = repository.findById(id).get();

    List<Livro> livrosLista = livroRepository.findByAutor(autor);
    autor.setLivros(livrosLista);

    autor.getLivros().forEach(System.out::println);
}
```

### Query Methods (métodos que fazem buscas fora das já fornecidas pelo Spring Data JPA)
- Por padrão, o Spring Data JPA fornece alguns métodos de busca mais básicos, como o `findById` e o `findAll`. Caso seja necessário fazer busca por outros meios, é preciso criar Query Methods dentro do Repository.
- Por exemplo, digamos que existe uma entidade `Livro`, e que um de seus atributos seja o `autor`. Para possibilitar a busca de livros por autor, devemos fazer:
```java
public interface LivroRepository extends JpaRepository<Livro, UUID> {

    // Query Method
    List<Livro> findByAutor(Autor autor);

}
```
- A construção do Query Method segue a seguinte lógica:
```
findBy + nome do atributo com inicial maiúscula, para respeitar o padrão camelCase
```
- Também é possível criar Query Methods que fazem buscas por mais de um parâmetro. No exemplo abaixo, é feita a busca de livros por título e preço:
```java
List<Livro> findByTituloAndPreco(String titulo, BigDecimal preco);
```
- Importante observar que a ordem dos parâmetros do método deve ser a mesma do nome dos parâmetros no nome do método.
- A construção segue a mesma lógica anterior, apenas adiciona `And` entre os atributos, sempre respeitando o padrão camelCase.
- Além disso, é possível criar consultas com `Or` ao invés de `And` (ou seja, serão retornados resultados que correspondam a pelo menos um dos critérios mencionados). Por exemplo:
```java
List<Livro> findByTituloOrIsbn(String titulo, String isbn);
```
- Também é possível criar consultas que combinem `And` e `Or`, sempre respeitando o padrão camelCase.
- Nos exemplos acima, está sendo retornado `List<Livro>`, mas também existem outras opções de retorno, por exemplo:
  - `Optional<Livro>`, pois pode ser que a consulta não retore resultados;
  - `Livro`, caso se tenha certeza de que a busca vai retornar só um resultado.
- O Spring Data JPA aceita todos esses retornos acima, cabe ao desenvolvedor escolher o mais adequado.
- Na documentação do Spring Data JPA, na seção de Query Methods, há um detalhamento maior de todas as possibilidades de consultas que podem ser feitas.
- Além do `And` e do `Or`, há uma série de outras palavras chave que podem ser usadas para as consultas, por exemplo `Between`:
```java
// select * from livro where data_publicacao between ? and ?
List<Livro> findByDataPublicacaoBetween(LocalDate inicio, LocalDate fim);
```

### JPQL e anotação @Query
- A anotação `@Query` permite que a gente escreva a consulta utilizando JPQL, ao invés de usar Query Methods
  - O JPQL (Java Persistence Query Language) é uma espécie de SQL específico do JPA 
  - O JPQL é muito parecido com o SQL, mas tem algumas coisas diferentes
    - No JPQL, referenciamos as entidades e seus atributos, ao invés de tabelas e colunas do banco de dados (ver exemplo 1 abaixo)
    - No JPQL, não precisamos mencionar o nome da coluna que faz o Join, só mencionamos o atributo correspondente (ver exemplo 2 abaixo)
- Utilizar `@Query` é interessante para consultas grandes e complexas, pois o Query Method ficaria com um nome gigantesco, difícil de ler
- Em métodos que irão usar `@Query` não é preciso seguir a convenção de nome dos Query Methods (`findBy`+ ...), é possível usar o nome que quisermos
- Exemplo 1 (consulta simples sem Join):
```java
// select l.* from livro as l order by l.titulo, l.preco -> SQL equivalente
@Query("select l from Livro as l order by l.titulo, l.preco")
List<Livro> listarTodosOrdenadoTituloPreco();
```
- Exemplo 2 (consulta com Join):
```java
/**
 * SQL equivalente ao JPQL abaixo:
 * select distinct a.*
 * from livro l
 * join autor a on a.id = l.id_autor
 */
@Query("select distinct a from Livro l join l.autor a")
List<Autor> listarAutoresDosLivros();
```
- Também é possível utilizar `@Query` para fazer consultas que retornem apenas alguns atributos da entidade, ao invés da entidade toda, conforme mostrado no exemplo abaixo:
```java
@Query("select distinct l.titulo from Livro l")
List<String> listarNomesDiferentesLivros();
```

### JPQL e anotação @Query com parâmetros: Named e Positional Parameters
- Existem duas formas de utilizar parâmetros no `@Query`: Named e Positional Parameters. Ambas abordagens produzem o mesmo resultado, qual utilizar vai depender do tamanho e complexidade da query que será construída.

#### Named Parameters
- Para fazer consultas com named parameters, é preciso usar a anotação `@Param` e mencionar o parâmetro na query. Segue um exemplo:
```java
@Query("select l from Livro l where l.genero = :nomeDoParametro order by :paramOrdenacao")
List<Livro> buscarPorGenero(@Param("nomedoParametro") GeneroLivro generoLivro,
                            @Param("paramOrdenacao") String nomePropriedade);
```
- Esta abordagem é recomendada para queries grandes e complexas, pois facilita bastante a leitura

#### Positional Parameters
- É uma abordagem mais simples, adequada para queries menores, pois não precisa usar a anotação `@Param` nem dar um nome para cada parâmetro. Segue um exemplo:
```java
@Query("select l from Livro l where l.genero = ?1 order by ?2")
List<Livro> buscarPorGeneroPositionalParameters(GeneroLivro generoLivro, String nomePropriedade);
```

### Utilizando JPQL e anotação @Query para fazer update e delete no banco
- A sintaxe no caso de update e delete também é bastante similar ao SQL, porém além da anotação `@Query`, também é preciso usar as anotações `@Modifying` e `@Transactional` no caso de update e delete.
  - A anotação `@Modifying` é necessária para avisar ao JPA que se trata de uma instrução de alteração no banco de dados, porque senão ele encara como consulta e dá erro.
  - A anotação `@Transactional` é necessária porque para operações de alterações no banco de dados é preciso abrir uma transação, algo que nas consultas não é necessário.
- Assim como no caso de consultas, no update e delete também é possível escolher entre named e positional parameters. Segue um exemplo usando positional parameters:
```java
@Modifying
@Transactional
@Query("delete from Livro where genero = ?1")
void deleteByGenero(GeneroLivro genero);
```
- Segue mais um exemplo, agora de update:
```java
@Modifying
@Transactional
@Query("update Livro set dataPublicacao = ?2 where isbn = ?1")
void updateDataPublicacao(String isbn, LocalDate novaData);
```

### Declarando atributos que aceitam apenas valores específicos
- Neste caso, devemos usar enums e a anotação `@Enumarated`. Segue um exemplo:
```java
    @Enumerated(EnumType.STRING)
    @Column(length = 30, nullable = false)
    private GeneroLivro genero;
```
- Obs.: evitar usar `EnumType.ORDINAL`, porque ele guarda no banco de dados a posição do valor no Enum ao invés do valor em String. Isso é perigoso porque se um dia for alterada a ordem dos elementos no enum, o banco de dados ficará todo bagunçado. A boa prática é sempre usar `EnumType.STRING`.

### Fazendo o JPA atualizar o banco conforme vamos desenvolvendo, sem precisar executar SQL
- No `application.yaml`, adicionar a propriedade:
```yaml
  jpa:
    hibernate:
      ddl-auto: update
```
- Além do `update`, existem outras estratégias:
  - `none`: não faz nada no banco, atualizações nas tabelas nós mesmos temos que fazer via SQL
  - `create-drop`: quando a aplicação sobe, cria tudo do banco e quando derrubamos a aplicação, faz drop do banco (bom para uso em testes)
- Obs.: o `ddl-auto` não é recomendado usar em produção, inclusive há empresas que bloqueiam esse tipo de comando, permitindo apenas aos DBAs executarem DDLs. O `ddl-auto` é mais indicado para estudos.
  - DDL significa Data Definition Language, que é a linguagem que cria e altera as estruturas do banco de dados (bancos, tabelas, etc).

### Método save no Spring Data JPA
- Tanto para criar registros quanto para salvar, devemos usar o mesmo método: `save`. O Spring Data JPA sabe se é pra criar um novo registro ou atualizar um existente pela presença ou não do id no objeto passado como parâmetro.

### Anotação @Transient
A anotação `@Transient` no Spring Data JPA serve para indicar que um atributo de uma entidade não deve ser persistido no banco de dados.

Em outras palavras, o JPA ignora esse atributo durante as operações de persistência e recuperação da entidade.

### Operações em Cascade
- Quando duas entidades tem relacionamento, é possível habilitar o cascade para todas ou algumas operações, para evitar ter que fazer operações em uma entidade e depois fazer na outra separadamente (como por exemplo, criar uma e só depois criar a outra, ou deletar uma e só depois deletar a outra). Dessa forma, é possível fazer as operações necessárias em ambas entidades em uma única operação. O cascade é configurado na anotação que descreve a natureza do relacionamento. Por exemplo:

```java
@ManyToOne(cascade = CascadeType.ALL)
@JoinColumn(name = "id_autor")
private Autor autor;
```

- Feito isso, quando criarmos um livro e associarmos a um autor que também será criado, não precisaremos chamar explicitamente o repository do Autor para salvá-lo no banco e depois chamar o repository do Livro para salvá-lo no banco. Como o Autor está em cascata com o Livro, basta chamar o repository do livro que ele vai salvar o próprio Livro e o Autor em cascata.
- Apesar de simplificar um pouco o código, raramente se usa a opção cascade porque ela é perigosa: por exemplo, a exclusão de um livro pode causar a exclusão de um autor, o que pode não ser um comportamento desejado e levar a uma série de problemas em produção. Dessa forma, o mais comum é não usar o cascade e aplicar manualmente as operações em cada uma das entidades de um relacionamento.

### Anotação @Transactional
- Serve para abrir uma transação no banco de dados, o que significa que tudo será commitado só no final se tudo der certo. Caso qualquer coisa dê errado, ocorrerá rollback.
- Obs.: O método `saveAndFlush()` já envia para o banco de dados antes do final da transação, mas de qualquer forma o commit só será feito se der tudo certo no final. Caso algo dê errado, ocorrerá rollback do mesmo jeito.
  - O recomendado é usar esse método apenas quando necessário, o ideal é priorizar o uso do método `save`.
- A anotação `@Transactional` é útil em contextos onde é importante garantir consistência (ou tudo é salvo ou nada é salvo no banco de dados).
- Um método anotado com `@Transactional` deve sempre ser público.

#### Estado da entidade e a necessidade de chamar o save dentro de transações
- Quando a entidade já está no estado Managed e estamos dentro de um método anotado com `@Transactional`, não é preciso chamar o método `save` para salvar alterações no banco de dados, pois isso já é feito automaticamente pelo JPA ao fazer o commit no final da transação.
  - Por exemplo, quando buscamos uma entidade no banco ela é alterada para o estado Managed. A partir daí, quaisquer alterações que fizermos nela serão persistidas no banco ao final da transação (caso tudo dê certo), sem precisar chamar o método `save`. Por exemplo:
```java
@Transactional
public void atualizacaoSemChamarMetodoSave(){
    var livroParaAtualizar =
            livroRepository.findById(UUID.fromString("bdaec9de-432b-4082-a0cb-24b1ba4c829d")).orElse(null);

    livroParaAtualizar.setDataPublicacao(LocalDate.of(2025, 1, 2));
}
```
- Porém, caso a entidade tenha sido recém criada, ela estará no estado Transient, então será necessário chamar o `save`, mesmo estando dentro de métodos anotados com `@Transactional`, para que assim ela evolua para o estado Managed. A partir daí, mudanças que sejam feitas nela serão salvas automaticamente pelo JPA ao final da transação, quando for feito o commit. Dessa forma, não será necessário chamar o método `save` para salvar as alterações. Segue um exemplo:
```java
@Transactional
public void criaAlteraLivroTransacional(){
    Livro livro = new Livro();
    livro.setIsbn("90887-84893");
    livro.setPreco(BigDecimal.valueOf(202.87));
    livro.setGenero(GeneroLivro.CIENCIA);
    livro.setTitulo("Mistérios de Duna parte 2");
    livro.setDataPublicacao(LocalDate.of(2025, 12, 11));

    livroRepository.save(livro); // Aqui preciso chamar o save, pois a entidade está no estado Transient

    livro.setDataPublicacao(LocalDate.of(2025, 12, 12)); // Essa atualização já será salva automaticamente no
    // banco ao final da transação, não preciso chamar o save novamente aqui (lembrando que isso é válido porque
    // o método está anotado com @Transactional)
    }
```

### Estados das entidades no Spring Data JPA
- Entidade recém-criada: Transient
- Executado o método `save`: Managed (ou seja, a entidade só é salva de verdade no banco de dados quando é feito o commit)
- Feito o commit: Enviada para o banco de dados
- Executado o método `findBy`: Managed
- Executado o método `delete`: Removed
- Executado um `save` ou `update` de algo onde foi executado o `delete` anteriormente: volta para Managed
- Ou seja, as entidades podem estar em diferentes estados no Entity Manager antes de serem efetivamente salvas no banco de dados

------------------------------------------------------------------------------------------------------------------
## Lombok
### Anotação @Data do Lombok
- Essa anotação engloba várias outras:
  - @Getter
  - @Setter
  - @EqualsAndHashCode
  - @ToString
  - @RequiredArgsConstructor (gera construtor com todos os atributos `final`)

### Outras anotações do Lombok
- NoArgsConstructor (gera construtor sem argumentos)
- AllArgsConstructor (gera construtor com todos os atributos da classe)

------------------------------------------------------------------------------------------------------------------
## Spring Web (construção de APIs REST)
- `@PostMapping` é o mesmo que fazer `@RequestMapping(method = RequestMethod.POST)`

### Uso de DTOs
- DTOs são muito usados para transferência de dados, e costumam residir na camada de controller apenas.
- Para criação de DTOs podemos usar tanto classes normais quanto records.
- Nos Records, os parâmetros do construtor vão direto ao lado do nome da classe, enquanto que nas classes normais há um construtor dedicado:
  - Record:
```java
public record AutorDTO(String nome, LocalDate dataNascimento, String nacionalidade) {
  //...
}
```
  - Classe normal:
```java
public class AutorDTO {
    public AutorDTO(String nome, LocalDate dataNascimento, String nacionalidade){
      //...
    }
}
```
- O Record é uma classe imutável, ou seja, após a criação do objeto os valores dos atributos não podem ser modificados.
  - Em outras palavras, os Records não possuem setters, apenas getters.
  - Porém, no mais são classes como quaisquer outras, podemos incluir métodos dentro de Records normalmente.
  - Inclusive um uso interessante de métodos dentro de Records são métodos estáticos que constroem variações do DTO para facilitar usos recorrentes. Por exemplo:
```java
public record ErroResposta(int status, String mensagem, List<ErroCampo> erros) {

    public static ErroResposta respostaPadrao(String mensagem){
        return new ErroResposta((HttpStatus.BAD_REQUEST.value()), mensagem, List.of());
    }
    
    public static ErroResposta conflito(String mensagem){
        return new ErroResposta(HttpStatus.CONFLICT.value(), mensagem, List.of());
    }

}
```

### Montando a URI do recurso recém criado
```java
// Montando a URI do recurso recém criado, pegando a URI da request feita e acrescentando o id no final
URI location =
        ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(autor.getId()).toUri();
```

------------------------------------------------------------------------------------------------------------------
## Testes no Spring
- A anotação `@SpringBootTest` faz o Spring subir o contexto para executar os testes e poder injetar as dependências (a mesma coisa que a classe que tem o método `main` faz). Ela deve ser colocada em cada classe de testes.
- Em cada método que será um teste devemos adicionar a anotação `@Test`.
- Nem classes nem métodos de teste precisam ter o modificador `public`, pois as classes não serão instanciadas, apenas iremos executar testes com elas.
- Uma forma fácil de criar as classes de testes correspondentes às classes que queremos testar é usar a opção `Create test` que tem no menu com lâmpada quando colocamos o mouse sobre o nome da classe