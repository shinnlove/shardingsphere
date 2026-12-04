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
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

/**
 * 通过 {@link XAConnectionWrapper} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "H2"}。
 * XA connection wrapper for H2.
 */
public final class H2XAConnectionWrapper implements XAConnectionWrapper {
    
    private static final int XA_DATA_SOURCE_TRACE_TYPE_ID = 13;
    
    private Class<Connection> jdbcConnectionClass;
    
    private Constructor<?> xaConnectionConstructor;
    
    private Method nextIdMethod;
    
    private Object dataSourceFactory;
    
    /**
     * 此方法实现 {@link XAConnectionWrapper#wrap} 定义的契约.
     */
    @Override
    public XAConnection wrap(final XADataSource xaDataSource, final Connection connection) throws SQLException {
        return createXAConnection(connection.unwrap(jdbcConnectionClass));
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
        xaConnectionConstructor = getXAConnectionConstructor();
        nextIdMethod = getNextIdMethod();
        dataSourceFactory = createDataSourceFactory();
    }
    
    /**
     * 取得JDBC连接类型.
     *
     * @return JDBC连接类型
     */
    @SuppressWarnings("unchecked")
    @SneakyThrows(ReflectiveOperationException.class)
    private Class<Connection> getJDBCConnectionClass() {
        return (Class<Connection>) Class.forName("org.h2.jdbc.JdbcConnection");
    }
    
    /**
     * 上层入口见 {@link #loadReflection}.
     *
     * @return 结果
     */
    @SneakyThrows(ReflectiveOperationException.class)
    private Constructor<?> getXAConnectionConstructor() {
        Constructor<?> result = Class.forName("org.h2.jdbcx.JdbcXAConnection").getDeclaredConstructor(
                Class.forName("org.h2.jdbcx.JdbcDataSourceFactory"), Integer.TYPE, Class.forName("org.h2.jdbc.JdbcConnection"));
        result.setAccessible(true);
        return result;
    }
    
    /**
     * 上层入口见 {@link #loadReflection}.
     *
     * @return 结果
     */
    @SneakyThrows(ReflectiveOperationException.class)
    private Method getNextIdMethod() {
        Method result = Class.forName("org.h2.message.TraceObject").getDeclaredMethod("getNextId", Integer.TYPE);
        result.setAccessible(true);
        return result;
    }
    
    @SneakyThrows(ReflectiveOperationException.class)
    private Object createDataSourceFactory() {
        return Class.forName("org.h2.jdbcx.JdbcDataSourceFactory").getDeclaredConstructor().newInstance();
    }
    
    /**
     * 创建XA连接.
     *
     * @param connection 数据库连接
     * @return {@code XAConnection} 类型的结果
     */
    @SneakyThrows(ReflectiveOperationException.class)
    private XAConnection createXAConnection(final Connection connection) {
        return (XAConnection) xaConnectionConstructor.newInstance(dataSourceFactory, nextIdMethod.invoke(null, XA_DATA_SOURCE_TRACE_TYPE_ID), connection);
    }
    
    /**
     * 适用的数据库方言为 {@code "H2"}.
     *
     * @see org.apache.shardingsphere.database.connector.core.spi.DatabaseTypedSPI#getDatabaseType
     */
    @Override
    public String getDatabaseType() {
        return "H2";
    }
}
