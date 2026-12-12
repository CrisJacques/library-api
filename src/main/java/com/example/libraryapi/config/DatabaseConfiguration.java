package com.example.libraryapi.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import javax.sql.DataSource;

/**
 * Fazendo as configurações de datasource no application.yml, não precisa criar essa classe de Datasource, pois o
 * próprio Spring Data JPA cria um Bean de Datasource padrão com as configurações fornecidas.
 *
 * Aqui a ideia é apenas mostrar como se cria manualmente um Bean de Datasource, pois pode ser útil caso a aplicação
 * precise se comunicar com mais de um Datasource, o que via configuração no application.yml não é possível.
 */
@Configuration
public class DatabaseConfiguration {

    @Value("${spring.datasource.url}")
    String url;

    @Value("${spring.datasource.username}")
    String username;

    @Value("${spring.datasource.password}")
    String password;

    @Value("${spring.datasource.driver-class-name}")
    String driver;

    /**
     * O DriverManagerDataSource é o datasource mais básico do Spring Framework, não
     * é recomendado usar em produção porque ele não é otimizado para uso em produção.
     */
//    @Bean
//    public DataSource dataSource(){
//        DriverManagerDataSource ds = new DriverManagerDataSource();
//        ds.setUrl(url);
//        ds.setUsername(username);
//        ds.setPassword(password);
//        ds.setDriverClassName(driver);
//        return ds;
//    }

    /**
     * O Hikari é o datasource mais recomendado para uso em produção, ele permite a
     * criação de um pool de conexões. O Hikari já vem junto com o Spring Data JPA,
     * não é preciso adicionar essa dependência. Por padrão o Spring já usa o Hikari,
     * se não criarmos manualmente um datasource o Spring Data JPA cria deste tipo.
     */
    @Bean
    public DataSource hikariDataSource(){
        HikariConfig config = new HikariConfig();
        config.setUsername(username);
        config.setPassword(password);
        config.setDriverClassName(driver);
        config.setJdbcUrl(url);

        config.setMaximumPoolSize(10); // máximo de conexões liberadas
        config.setMinimumIdle(1); // tamanho inicial do pool
        config.setPoolName("library-db-pool"); // nome do pool (opcional)
        config.setMaxLifetime(600000); // tempo máximo de duração de uma conexão em milissegundos (10 minutos)
        config.setConnectionTimeout(100000); // tempo máximo para obter uma conexão do pool, se estourar vai dar timeout
        config.setConnectionTestQuery("select 1"); // alguma query simples e rápida só para ver se o banco responde

        return new HikariDataSource(config);
    }

}
