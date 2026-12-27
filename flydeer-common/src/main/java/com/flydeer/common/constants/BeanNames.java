package com.flydeer.common.constants;

public final class BeanNames {

    public static final String OAUTH_REST_CLIENT = "oauthRestClient";
    public static final String POSTGRES_TRANSACTION_MANAGER = "postgresTransactionManager";
    public static final String MYSQL_DATA_SOURCE = "mysqlDataSource";
    public static final String MYSQL_DATA_SOURCE_PROPERTIES = "mysqlDataSourceProperties";
    public static final String MYSQL_SQL_SESSION_FACTORY = "mysqlSqlSessionFactory";
    public static final String POSTGRES_DATA_SOURCE = "postgresDataSource";
    public static final String POSTGRES_DATA_SOURCE_PROPERTIES = "postgresDataSourceProperties";
    public static final String POSTGRES_SQL_SESSION_FACTORY = "postgresSqlSessionFactory";

    public static final String MYSQL_MAPPER_PACKAGE = "com.flydeer.repository.mysql.mapper";
    public static final String MYSQL_ENTITY_PACKAGE = "com.flydeer.repository.mysql.entity";
    public static final String POSTGRES_MAPPER_PACKAGE = "com.flydeer.repository.postgres.mapper";
    public static final String POSTGRES_ENTITY_PACKAGE = "com.flydeer.repository.postgres.entity";
    public static final String MYSQL_MAPPER_XML = "classpath*:mapper/mysql/**/*.xml";
    public static final String POSTGRES_MAPPER_XML = "classpath*:mapper/postgres/**/*.xml";

    private BeanNames() {}
}
