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

package org.apache.shardingsphere.infra.datasource.pool;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.infra.util.close.QuietlyCloser;

import javax.sql.DataSource;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.util.logging.Logger;

/**
 * {@code CatalogSwitchableDataSource}，保存数据源、{@code catalog}、连接地址。
 * Catalog switchable data source.
 */
@RequiredArgsConstructor
public final class CatalogSwitchableDataSource implements DataSource, AutoCloseable {
    
    @Getter
    private final DataSource dataSource;
    
    private final String catalog;
    
    @Getter
    private final String url;
    
    /**
     * 取得连接.
     */
    @Override
    public Connection getConnection() throws SQLException {
        Connection result = dataSource.getConnection();
        boolean switched = false;
        try {
            if (null != catalog && !catalog.equals(result.getCatalog())) {
                result.setCatalog(catalog);
            }
            switched = true;
        } finally {
            if (!switched) {
                QuietlyCloser.close(result);
            }
        }
        return result;
    }
    
    /**
     * 取 {@code getConnection} 的返回值作为本次调用结果.
     */
    @Override
    public Connection getConnection(final String username, final String password) throws SQLException {
        return getConnection();
    }
    
    /**
     * 取 {@code dataSource.getLogWriter} 的返回值作为本次调用结果.
     */
    @Override
    public PrintWriter getLogWriter() throws SQLException {
        return dataSource.getLogWriter();
    }
    
    /**
     * 将调用交给 {@code dataSource.setLogWriter}.
     */
    @Override
    public void setLogWriter(final PrintWriter out) throws SQLException {
        dataSource.setLogWriter(out);
    }
    
    /**
     * 将调用交给 {@code dataSource.setLoginTimeout}.
     */
    @Override
    public void setLoginTimeout(final int seconds) throws SQLException {
        dataSource.setLoginTimeout(seconds);
    }
    
    /**
     * 取 {@code dataSource.getLoginTimeout} 的返回值作为本次调用结果.
     */
    @Override
    public int getLoginTimeout() throws SQLException {
        return dataSource.getLoginTimeout();
    }
    
    /**
     * 取 {@code dataSource.getParentLogger} 的返回值作为本次调用结果.
     */
    @Override
    public Logger getParentLogger() throws SQLFeatureNotSupportedException {
        return dataSource.getParentLogger();
    }
    
    /**
     * 取 {@code dataSource.unwrap} 的返回值作为本次调用结果.
     */
    @Override
    public <T> T unwrap(final Class<T> iface) throws SQLException {
        return dataSource.unwrap(iface);
    }
    
    /**
     * 取 {@code dataSource.isWrapperFor} 的返回值作为本次调用结果.
     */
    @Override
    public boolean isWrapperFor(final Class<?> iface) throws SQLException {
        return dataSource.isWrapperFor(iface);
    }
    
    /**
     * 关闭底层委托持有的资源.
     */
    @Override
    public void close() throws Exception {
        if (dataSource instanceof AutoCloseable) {
            ((AutoCloseable) dataSource).close();
        }
    }
}
