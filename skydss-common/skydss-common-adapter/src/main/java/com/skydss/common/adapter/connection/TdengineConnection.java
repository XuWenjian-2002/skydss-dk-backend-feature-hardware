package com.skydss.common.adapter.connection;

import com.skydss.common.adapter.config.AppConfig;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class TdengineConnection implements  AutoCloseable{
    private final Connection jdbcConnection;

    public TdengineConnection() throws SQLException {
        // 从配置读取连接信息
        String host = AppConfig.getTdengineHost();
        int port = AppConfig.getTdenginePort();
        String db = AppConfig.getTdengineDb();
        String username = AppConfig.getTdengineUsername();
        String password = AppConfig.getTdenginePassword();

        // 构造JDBC URL
        String jdbcUrl = String.format("jdbc:TAOS://%s:%d/%s?user=%s&password=%s",
                host, port, db, username, password);

        // 加载驱动并建立连接
        try {
            Class.forName("com.taosdata.jdbc.TSDBDriver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("TDengine JDBC驱动未找到", e);
        }
        this.jdbcConnection = DriverManager.getConnection(jdbcUrl);
    }

    /**
     * 执行插入SQL
     */
    public void executeInsert(String sql) throws SQLException {
        try (var statement = jdbcConnection.createStatement()) {
            statement.execute(sql);
        }
    }

    @Override
    public void close() throws SQLException {
        if (jdbcConnection != null && !jdbcConnection.isClosed()) {
            jdbcConnection.close();
        }
    }
}