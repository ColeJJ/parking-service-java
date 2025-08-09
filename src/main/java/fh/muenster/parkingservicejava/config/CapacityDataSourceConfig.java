package fh.muenster.parkingservicejava.config;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import com.zaxxer.hikari.HikariDataSource;

import jakarta.persistence.EntityManagerFactory;
import liquibase.integration.spring.SpringLiquibase;

@Configuration
@EnableTransactionManagement
@EnableJpaRepositories(basePackages = "fh.muenster.parkingservicejava.repository.capacity", entityManagerFactoryRef = "capacityEntityManagerFactory", transactionManagerRef = "capacityTransactionManager")
public class CapacityDataSourceConfig {

    @Value("${CAPACITY_DB_HOST:localhost}")
    private String dbHost;

    @Value("${CAPACITY_DB_PORT:5454}")
    private String dbPort;

    @Value("${CAPACITY_DB_NAME:capacity_db_java}")
    private String dbName;

    @Value("${CAPACITY_DB_USERNAME:admin}")
    private String dbUsername;

    @Value("${CAPACITY_DB_PASSWORD:db_pw}")
    private String dbPassword;

    @Bean
    public DataSource capacityDataSource() {
        final String url = String.format("jdbc:postgresql://%s:%s/%s", dbHost, dbPort, dbName);

        final HikariDataSource dataSource = new HikariDataSource();
        dataSource.setJdbcUrl(url);
        dataSource.setUsername(dbUsername);
        dataSource.setPassword(dbPassword);
        dataSource.setDriverClassName("org.postgresql.Driver");

        // Connection Pool Konfiguration
        dataSource.setMaximumPoolSize(20);
        dataSource.setMinimumIdle(5);
        dataSource.setConnectionTimeout(30000);
        dataSource.setIdleTimeout(600000);
        dataSource.setMaxLifetime(1800000);
        dataSource.setLeakDetectionThreshold(60000);

        return dataSource;
    }

    @Bean
    public SpringLiquibase capacityLiquibase(@Qualifier("capacityDataSource") final DataSource dataSource) {
        final SpringLiquibase liquibase = new SpringLiquibase();
        liquibase.setDataSource(dataSource);
        liquibase.setChangeLog("classpath:changelog/capacity-db.changelog-master.xml");
        return liquibase;
    }

    @Bean
    public LocalContainerEntityManagerFactoryBean capacityEntityManagerFactory(final EntityManagerFactoryBuilder builder, @Qualifier("capacityDataSource") final DataSource dataSource) {
        return builder.dataSource(dataSource).packages("fh.muenster.parkingservicejava.entity.capacity").persistenceUnit("capacity").build();
    }

    @Bean
    public PlatformTransactionManager capacityTransactionManager(@Qualifier("capacityEntityManagerFactory") final EntityManagerFactory entityManagerFactory) {
        return new JpaTransactionManager(entityManagerFactory);
    }

    @Bean
    public JdbcTemplate capacityJdbcTemplate(@Qualifier("capacityDataSource") final DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }
}