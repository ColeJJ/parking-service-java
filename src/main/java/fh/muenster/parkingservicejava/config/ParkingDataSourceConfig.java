package fh.muenster.parkingservicejava.config;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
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
@EnableJpaRepositories(basePackages = "fh.muenster.parkingservicejava.repository.parking", entityManagerFactoryRef = "parkingEntityManagerFactory", transactionManagerRef = "parkingTransactionManager")
public class ParkingDataSourceConfig {

    @Value("${PARKING_DB_HOST:localhost}")
    private String dbHost;

    @Value("${PARKING_DB_PORT:5453}")
    private String dbPort;

    @Value("${PARKING_DB_NAME:parking_db_java}")
    private String dbName;

    @Value("${PARKING_DB_USERNAME:admin}")
    private String dbUsername;

    @Value("${PARKING_DB_PASSWORD:db_pw}")
    private String dbPassword;

    @Bean
    @Primary
    public DataSource parkingDataSource() {
        final String url = String.format("jdbc:postgresql://%s:%s/%s", dbHost, dbPort, dbName);

        final HikariDataSource dataSource = new HikariDataSource();
        dataSource.setJdbcUrl(url);
        dataSource.setUsername(dbUsername);
        dataSource.setPassword(dbPassword);
        dataSource.setDriverClassName("org.postgresql.Driver");

        // Connection Pool Konfiguration
        dataSource.setMaximumPoolSize(5);
        dataSource.setMinimumIdle(2);
        dataSource.setConnectionTimeout(30000);
        dataSource.setIdleTimeout(600000);
        dataSource.setMaxLifetime(1800000);
        dataSource.setLeakDetectionThreshold(60000);

        return dataSource;
    }

    @Bean
    @Primary
    public SpringLiquibase parkingLiquibase(@Qualifier("parkingDataSource") final DataSource dataSource) {
        final SpringLiquibase liquibase = new SpringLiquibase();
        liquibase.setDataSource(dataSource);
        liquibase.setChangeLog("classpath:changelog/parking-db.changelog-master.xml");
        return liquibase;
    }

    @Bean
    @Primary
    public LocalContainerEntityManagerFactoryBean parkingEntityManagerFactory(final EntityManagerFactoryBuilder builder, @Qualifier("parkingDataSource") final DataSource dataSource) {
        return builder.dataSource(dataSource).packages("fh.muenster.parkingservicejava.entity.parking").persistenceUnit("parking").build();
    }

    @Bean
    @Primary
    public PlatformTransactionManager parkingTransactionManager(@Qualifier("parkingEntityManagerFactory") final EntityManagerFactory entityManagerFactory) {
        return new JpaTransactionManager(entityManagerFactory);
    }

    @Bean
    @Primary
    public JdbcTemplate parkingJdbcTemplate(@Qualifier("parkingDataSource") final DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }
}