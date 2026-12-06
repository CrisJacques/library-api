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
  ```docker run --name librarydb -p 5432:5432 -e POSTGRES_PASSWORD=postgres -e POSTGRES_USER=postgres -e POSTGRES_DB=library postgres:19.0```
  - A linha de comando acima é composta dos seguintes parâmetros:
    - `name`: nome do container que será criado
    - `p`: porta a ser exposta (mais detalhes abaixo)
    - `e`: variáveis de ambiente (um para cada variável a ser definida. Os nomes das variáveis e seus significados estão na documentação do postgres no Docker Hub)
    - O último parâmetro é o nome da imagem a partir da qual o container será criado (também disponível na documentação do postgres no Docker Hub)
  - Na linha de comando acima, o `5432:5432` significa que a porta 5432 do container (número da direita) será espelhada na porta 5432 da máquina host (a máquina local). O número da esquerda pode ser qualquer porta da máquina local que esteja livre, mas o número da direita sempre deve ser 5432, que é a porta oficial do Postgres.
- Exemplo de linha de comando para o Pgadmin (client oficial do Postgres):
```docker run --name pgadmin4 -p 15432:80 -e PGADMIN_DEFAULT_EMAIL=admin@admin.com -e PGADMIN_DEFAULT_PASSWORD=admin dpage/pgadmin4:9.19.0```