/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.apache.shardingsphere.transaction.xa.jta.connection.dialect;

import lombok.SneakyThrows;
import org.apache.shardingsphere.transaction.xa.jta.connection.XAConnectionWrapper;

import javax.sql.XAConnection;
import javax.sql.XADataSource;
import java.lang.reflect.Method;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

/**
 * 通过 {@link XAConnectionWrapper} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "MySQL"}。
 * XA connection wrapper for MySQL.
 */
public final class MySQLXAConnectionWrapper implements XAConnectionWrapper {
    
    private Class<Connection> jdbcConnectionClass;
    
    private Method xaConnectionCreatorMethod;
    
    /**
     * 此方法实现 {@link XAConnectionWrapper#wrap} 定义的契约.
     */
    @Override
    public XAConnection wrap(final XADataSource xaDataSource, final Connection connection) throws SQLException {
        return createXAConnection(xaDataSource, connection.unwrap(jdbcConnectionClass));
    }
    
    /**
     * 调用 {@link #loadReflection} 为 XA 连接包装适配底层驱动。此路径不读取 props.
     *
     * @see org.apache.shardingsphere.infra.spi.type.typed.TypedSPI#init
     */
    @Override
    public void init(final Properties props) {
        loadReflection();
    }
    
    /**
     * 上层入口见 {@link #init}.
     */
    private void loadReflection() {
        jdbcConnectionClass = getJDBCConnectionClass();
        xaConnectionCreatorMethod = getXAConnectionCreatorMethod();
    }
    
    /**
     * 取得JDBC连接类型.
     *
     * @return JDBC连接类型
     */
    @SuppressWarnings("unchecked")
    @SneakyThrows(ReflectiveOperationException.class)
    private Class<Connection> getJDBCConnectionClass() {
        try {
            return (Class<Connection>) Class.forName("com.mysql.jdbc.Connection");
        } catch (final ClassNotFoundException ignored) {
            return (Class<Connection>) Class.forName("com.mysql.cj.jdbc.JdbcConnection");
        }
    }
    
    /**
     * 上层入口见 {@link #loadReflection}.
     *
     * @return 结果
     */
    @SneakyThrows(ReflectiveOperationException.class)
    private Method getXAConnectionCreatorMethod() {
        Method result = getXADataSourceClass().getDeclaredMethod("wrapConnection", Connection.class);
        result.setAccessible(true);
        return result;
    }
    
    /**
     * 取得XA数据源类型.
     *
     * @return XA数据源类型
     */
    @SuppressWarnings("unchecked")
    @SneakyThrows(ReflectiveOperationException.class)
    private Class<XADataSource> getXADataSourceClass() {
        try {
            return (Class<XADataSource>) Class.forName("com.mysql.jdbc.jdbc2.optional.MysqlXADataSource");
        } catch (final ClassNotFoundException ignored) {
            return (Class<XADataSource>) Class.forName("com.mysql.cj.jdbc.MysqlXADataSource");
        }
    }
    
    /**
     * 创建XA连接.
     *
     * @param xaDataSource xa data source
     * @param connection 数据库连接
     * @return {@code XAConnection} 类型的结果
     */
    @SneakyThrows(ReflectiveOperationException.class)
    private XAConnection createXAConnection(final XADataSource xaDataSource, final Connection connection) {
        return (XAConnection) xaConnectionCreatorMethod.invoke(xaDataSource, connection);
    }
    
    /**
     * 适用的数据库方言为 {@code "MySQL"}.
     *
     * @see org.apache.shardingsphere.database.connector.core.spi.DatabaseTypedSPI#getDatabaseType
     */
    @Override
    public String getDatabaseType() {
        return "MySQL";
    }
}
