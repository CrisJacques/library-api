# Anotações Gerais
Este arquivo reúne anotações úteis para entendimento e consulta futura referente a diversos conceitos do Spring.

## Buildando a aplicação pela primeira vez ou quando forem feitas alterações no pom.xml
- No menu do Maven, localizado do quadro à direita, clicar em `clean` e segurando a tecla `ctrl` clicar em `install`. 
- Logo após, clicar no botão `Run Maven Build`. Isso é equivalente a fazer `mvn clean install` na linha de comando.
- Pode ocorrer erro no build se foi adicionada a dependência do Spring Data JPA, mas ainda não há conexão com um banco de dados configurada, ou não há banco de dados em memória (por exemplo, H2). Para resolver esse problema, basta configurar a conexão com o banco de dados, ou desativar a etapa `test`, usando o botão `Toggle Skip Tests Mode`. (Ou rodando o build pela linha de comando: `mvn clean install -DskipTests`).
- Obs.: Caso não apareça o símbolo do Maven no menu da direita da tela, basta acessar o menu `View > Tool Windows > Maven`.
