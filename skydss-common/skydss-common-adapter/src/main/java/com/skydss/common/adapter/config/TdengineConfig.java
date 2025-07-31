package com.skydss.common.adapter.config;

import com.taosdata.jdbc.TSDBDriver;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import javax.sql.DataSource;

@Configuration
public class TdengineConfig {

    @Value("${tdengine.url}")
    private String url;  // 格式: jdbc:TAOS://localhost:6030/db_name?user=root&password=taosdata

    @Value("${tdengine.max-pool-size:20}")
    private int maxPoolSize;

    @Value("${tdengine.connection-timeout:30000}")
    private int connectionTimeout;

    /**
     * 配置Hikari连接池（TDengine支持JDBC）
     */
    @Bean
    public DataSource tdengineDataSource() {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(url);
        config.setDriverClassName(TSDBDriver.class.getName());
        config.setMaximumPoolSize(maxPoolSize);
        config.setConnectionTimeout(connectionTimeout);
        config.addDataSourceProperty("cachePrepStmts", "true");
        config.addDataSourceProperty("prepStmtCacheSize", "250");
        config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
        return new HikariDataSource(config);
    }
}
