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
