package fh.muenster.parkingservicejava.config;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import jakarta.persistence.EntityManagerFactory;
import liquibase.integration.spring.SpringLiquibase;

@Configuration
@EnableTransactionManagement
@EnableJpaRepositories(basePackages = "fh.muenster.parkingservicejava.repository.capacity", entityManagerFactoryRef = "capacityEntityManagerFactory", transactionManagerRef = "capacityTransactionManager")
public class CapacityDataSourceConfig {

    @Bean
    public DataSource capacityDataSource() {
        return DataSourceBuilder.create().driverClassName("org.postgresql.Driver").url("jdbc:postgresql://localhost:5454/capacity_db_java").username("admin").password("db_pw").build();
    }

    @Bean
    public SpringLiquibase capacityLiquibase(@Qualifier("capacityDataSource") DataSource dataSource) {
        SpringLiquibase liquibase = new SpringLiquibase();
        liquibase.setDataSource(dataSource);
        liquibase.setChangeLog("classpath:changelog/capacity-db.changelog-master.xml");
        return liquibase;
    }

    @Bean
    public LocalContainerEntityManagerFactoryBean capacityEntityManagerFactory(EntityManagerFactoryBuilder builder, @Qualifier("capacityDataSource") DataSource dataSource) {
        return builder.dataSource(dataSource).packages("fh.muenster.parkingservicejava.entity.capacity").persistenceUnit("capacity").build();
    }

    @Bean
    public PlatformTransactionManager capacityTransactionManager(@Qualifier("capacityEntityManagerFactory") EntityManagerFactory entityManagerFactory) {
        return new JpaTransactionManager(entityManagerFactory);
    }
}