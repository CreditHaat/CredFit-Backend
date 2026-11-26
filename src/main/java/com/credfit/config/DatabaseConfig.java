package com.credfit.config;
import java.util.Properties;
import javax.sql.DataSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@Configuration
@EnableTransactionManagement
@EnableJpaRepositories(basePackages = "com.credfit.repository")
public class DatabaseConfig {

    // MySQL database connection
    @Bean
    public DataSource dataSource() {

        DriverManagerDataSource dataSource =
                new DriverManagerDataSource();

        dataSource.setDriverClassName("com.mysql.cj.jdbc.Driver");

        dataSource.setUrl(
                "jdbc:mysql://localhost:3306/credfit_db");

        dataSource.setUsername("root");

        // Enter your actual MySQL password here
        dataSource.setPassword("root");

        return dataSource;
    }

    // Hibernate and JPA configuration
    @Bean
    public LocalContainerEntityManagerFactoryBean entityManagerFactory(
            DataSource dataSource) {

        LocalContainerEntityManagerFactoryBean factory =
                new LocalContainerEntityManagerFactoryBean();

        factory.setDataSource(dataSource);

        // Scan entity classes
        factory.setPackagesToScan("com.credfit.entity");

        // Hibernate configuration
        HibernateJpaVendorAdapter vendorAdapter =
                new HibernateJpaVendorAdapter();

        factory.setJpaVendorAdapter(vendorAdapter);

        Properties properties = new Properties();

        properties.put("hibernate.dialect",
                "org.hibernate.dialect.MySQL8Dialect");

        properties.put("hibernate.hbm2ddl.auto", "update");

        properties.put("hibernate.show_sql", "true");

        properties.put("hibernate.format_sql", "true");

        factory.setJpaProperties(properties);

        return factory;
    }

    // JPA transaction manager
    @Bean
    public PlatformTransactionManager transactionManager(
            LocalContainerEntityManagerFactoryBean entityManagerFactory) {

        JpaTransactionManager transactionManager =
                new JpaTransactionManager();

        transactionManager.setEntityManagerFactory(
                entityManagerFactory.getObject());

        return transactionManager;
    }

    // Keep JdbcTemplate temporarily for existing repositories
    @Bean
    public JdbcTemplate jdbcTemplate(DataSource dataSource) {

        return new JdbcTemplate(dataSource);
    }
}
