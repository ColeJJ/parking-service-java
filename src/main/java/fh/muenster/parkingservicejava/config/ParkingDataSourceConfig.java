package fh.muenster.parkingservicejava.config;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import jakarta.persistence.EntityManagerFactory;
import liquibase.integration.spring.SpringLiquibase;

@Configuration
@EnableTransactionManagement
@EnableJpaRepositories(basePackages = "fh.muenster.parkingservicejava.repository.parking", entityManagerFactoryRef = "parkingEntityManagerFactory", transactionManagerRef = "parkingTransactionManager")
public class ParkingDataSourceConfig {

    @Bean
    @Primary
    public DataSource parkingDataSource() {
        return DataSourceBuilder.create().driverClassName("org.postgresql.Driver").url("jdbc:postgresql://localhost:5453/parking_db_java").username("admin").password("db_pw").build();
    }

    @Bean
    @Primary
    public SpringLiquibase parkingLiquibase(@Qualifier("parkingDataSource") DataSource dataSource) {
        SpringLiquibase liquibase = new SpringLiquibase();
        liquibase.setDataSource(dataSource);
        liquibase.setChangeLog("classpath:changelog/parking-db.changelog-master.xml");
        return liquibase;
    }

    @Bean
    @Primary
    public LocalContainerEntityManagerFactoryBean parkingEntityManagerFactory(EntityManagerFactoryBuilder builder, @Qualifier("parkingDataSource") DataSource dataSource) {
        return builder.dataSource(dataSource).packages("fh.muenster.parkingservicejava.entity.parking").persistenceUnit("parking").build();
    }

    @Bean
    @Primary
    public PlatformTransactionManager parkingTransactionManager(@Qualifier("parkingEntityManagerFactory") EntityManagerFactory entityManagerFactory) {
        return new JpaTransactionManager(entityManagerFactory);
    }
}