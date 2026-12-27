package com.flydeer.repository.config;

import com.flydeer.common.constants.BeanNames;
import com.flydeer.common.constants.ConfigPrefixes;
import com.flydeer.common.constants.PageHelperConstants;
import com.github.pagehelper.PageInterceptor;
import java.util.Properties;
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
import org.springframework.context.annotation.Primary;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;

@Configuration
@MapperScan(basePackages = BeanNames.MYSQL_MAPPER_PACKAGE, sqlSessionFactoryRef = BeanNames.MYSQL_SQL_SESSION_FACTORY)
public class MysqlDataSourceConfig {

    @Bean
    @Primary
    @ConfigurationProperties(ConfigPrefixes.MYSQL_DATASOURCE)
    public DataSourceProperties mysqlDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean
    @Primary
    public DataSource mysqlDataSource(
            @Qualifier(BeanNames.MYSQL_DATA_SOURCE_PROPERTIES) DataSourceProperties properties) {
        return properties.initializeDataSourceBuilder().build();
    }

    @Bean
    @Primary
    public SqlSessionFactory mysqlSqlSessionFactory(@Qualifier(BeanNames.MYSQL_DATA_SOURCE) DataSource dataSource)
            throws Exception {
        SqlSessionFactoryBean factory = new SqlSessionFactoryBean();
        factory.setDataSource(dataSource);
        factory.setMapperLocations(new PathMatchingResourcePatternResolver().getResources(BeanNames.MYSQL_MAPPER_XML));
        factory.setTypeAliasesPackage(BeanNames.MYSQL_ENTITY_PACKAGE);
        org.apache.ibatis.session.Configuration configuration = new org.apache.ibatis.session.Configuration();
        configuration.setMapUnderscoreToCamelCase(true);

        PageInterceptor pageInterceptor = new PageInterceptor();
        Properties pageProps = new Properties();
        pageProps.setProperty(PageHelperConstants.HELPER_DIALECT, PageHelperConstants.DIALECT_MYSQL);
        pageProps.setProperty(PageHelperConstants.REASONABLE, PageHelperConstants.TRUE);
        pageProps.setProperty(PageHelperConstants.SUPPORT_METHODS_ARGUMENTS, PageHelperConstants.TRUE);
        pageInterceptor.setProperties(pageProps);
        configuration.addInterceptor(pageInterceptor);

        factory.setConfiguration(configuration);
        return factory.getObject();
    }

    @Bean
    @Primary
    public SqlSessionTemplate mysqlSqlSessionTemplate(
            @Qualifier(BeanNames.MYSQL_SQL_SESSION_FACTORY) SqlSessionFactory sqlSessionFactory) {
        return new SqlSessionTemplate(sqlSessionFactory);
    }

    @Bean
    @Primary
    public DataSourceTransactionManager mysqlTransactionManager(
            @Qualifier(BeanNames.MYSQL_DATA_SOURCE) DataSource dataSource) {
        return new DataSourceTransactionManager(dataSource);
    }
}
