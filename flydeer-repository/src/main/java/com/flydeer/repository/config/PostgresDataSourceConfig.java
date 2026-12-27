package com.flydeer.repository.config;

import com.flydeer.common.constants.BeanNames;
import com.flydeer.common.constants.ConfigPrefixes;
import javax.sql.DataSource;
import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.mybatis.spring.SqlSessionTemplate;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;

@Configuration
@MapperScan(
        basePackages = BeanNames.POSTGRES_MAPPER_PACKAGE,
        sqlSessionFactoryRef = BeanNames.POSTGRES_SQL_SESSION_FACTORY)
public class PostgresDataSourceConfig {

    @Bean
    @ConfigurationProperties(ConfigPrefixes.POSTGRES_DATASOURCE)
    public DataSourceProperties postgresDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean
    public DataSource postgresDataSource(
            @Qualifier(BeanNames.POSTGRES_DATA_SOURCE_PROPERTIES) DataSourceProperties properties) {
        return properties.initializeDataSourceBuilder().build();
    }

    @Bean
    public SqlSessionFactory postgresSqlSessionFactory(@Qualifier(BeanNames.POSTGRES_DATA_SOURCE) DataSource dataSource)
            throws Exception {
        SqlSessionFactoryBean factory = new SqlSessionFactoryBean();
        factory.setDataSource(dataSource);
        factory.setMapperLocations(
                new PathMatchingResourcePatternResolver().getResources(BeanNames.POSTGRES_MAPPER_XML));
        factory.setTypeAliasesPackage(BeanNames.POSTGRES_ENTITY_PACKAGE);
        org.apache.ibatis.session.Configuration configuration = new org.apache.ibatis.session.Configuration();
        configuration.setMapUnderscoreToCamelCase(true);
        factory.setConfiguration(configuration);
        return factory.getObject();
    }

    @Bean
    public SqlSessionTemplate postgresSqlSessionTemplate(
            @Qualifier(BeanNames.POSTGRES_SQL_SESSION_FACTORY) SqlSessionFactory sqlSessionFactory) {
        return new SqlSessionTemplate(sqlSessionFactory);
    }

    @Bean
    public DataSourceTransactionManager postgresTransactionManager(
            @Qualifier(BeanNames.POSTGRES_DATA_SOURCE) DataSource dataSource) {
        return new DataSourceTransactionManager(dataSource);
    }
}
