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

package org.apache.shardingsphere.data.pipeline.core.datasource;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.concurrent.ConcurrentException;
import org.apache.shardingsphere.data.pipeline.api.PipelineDataSourceConfiguration;
import org.apache.shardingsphere.data.pipeline.core.util.PipelineLazyInitializer;
import org.apache.shardingsphere.data.pipeline.spi.PipelineDataSourceCreator;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.driver.jdbc.core.datasource.ShardingSphereDataSource;
import org.apache.shardingsphere.infra.datasource.pool.destroyer.DataSourcePoolDestroyer;
import org.apache.shardingsphere.infra.metadata.identifier.DatabaseIdentifierContext;
import org.apache.shardingsphere.infra.metadata.identifier.DatabaseIdentifierContextFactory;
import org.apache.shardingsphere.infra.metadata.identifier.IdentifierCasePolicyResolver;
import org.apache.shardingsphere.infra.spi.type.typed.TypedSPILoader;

import javax.sql.DataSource;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Logger;

/**
 * 由 {@link org.apache.shardingsphere.data.pipeline.core.metadata.loader.PipelineSchemaUtils#getDefaultSchema} 构造。
 * Pipeline data source.
 */
@RequiredArgsConstructor
@Slf4j
public final class PipelineDataSource implements DataSource, AutoCloseable {
    
    private final DataSource dataSource;
    
    @Getter
    private final DatabaseType databaseType;
    
    private final AtomicBoolean closed = new AtomicBoolean(false);
    
    private final PipelineLazyInitializer<DatabaseIdentifierContext> identifierContext = new PipelineLazyInitializer<DatabaseIdentifierContext>() {
        
        @Override
        protected DatabaseIdentifierContext doInitialize() {
            return dataSource instanceof ShardingSphereDataSource
                    ? new DatabaseIdentifierContext(IdentifierCasePolicyResolver.resolveProtocol(databaseType))
                    : DatabaseIdentifierContextFactory.create(databaseType, dataSource);
        }
    };
    
    /**
     * 由 {@code pipelineDataSourceConfig.getDatabaseType()} 初始化 {@code databaseType}.
     *
     * @param pipelineDataSourceConfig pipeline data source config
     */
    @SneakyThrows(SQLException.class)
    public PipelineDataSource(final PipelineDataSourceConfiguration pipelineDataSourceConfig) {
        dataSource = TypedSPILoader.getService(PipelineDataSourceCreator.class, pipelineDataSourceConfig.getType()).create(pipelineDataSourceConfig.getDataSourceConfiguration());
        databaseType = pipelineDataSourceConfig.getDatabaseType();
    }
    
    /**
     * 取 {@code identifierContext.get} 的返回值作为本次调用结果。
     * Get the SQL endpoint's identifier context, resolved once for this data source.
     * ShardingSphere JDBC receives protocol identifiers; native data sources use their storage policy.
     *
     * @return identifier context
     */
    @SneakyThrows(ConcurrentException.class)
    public DatabaseIdentifierContext getIdentifierContext() {
        return identifierContext.get();
    }
    
    /**
     * 取 {@code closed.get} 的返回值作为本次调用结果。
     * Whether underlying data source is closed or not.
     *
     * @return true if closed
     */
    public boolean isClosed() {
        return closed.get();
    }
    
    /**
     * 取 {@code dataSource.getConnection} 的返回值作为本次调用结果.
     */
    @Override
    public Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }
    
    /**
     * 取 {@code dataSource.getConnection} 的返回值作为本次调用结果.
     */
    @Override
    public Connection getConnection(final String username, final String password) throws SQLException {
        return dataSource.getConnection(username, password);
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
     * 取 {@code dataSource.getLoginTimeout} 的返回值作为本次调用结果.
     */
    @Override
    public int getLoginTimeout() throws SQLException {
        return dataSource.getLoginTimeout();
    }
    
    /**
     * 将调用交给 {@code dataSource.setLoginTimeout}.
     */
    @Override
    public void setLoginTimeout(final int seconds) throws SQLException {
        dataSource.setLoginTimeout(seconds);
    }
    
    /**
     * 取 {@code dataSource.getParentLogger} 的返回值作为本次调用结果.
     */
    @Override
    public Logger getParentLogger() throws SQLFeatureNotSupportedException {
        return dataSource.getParentLogger();
    }
    
    /**
     * 满足 {@code closed.get()}时提前结束本次处理.
     */
    @Override
    public void close() {
        if (closed.get()) {
            return;
        }
        if (!(dataSource instanceof AutoCloseable)) {
            log.warn("Data source is not closed, it might cause connection leak, data source: {}", dataSource);
            return;
        }
        new DataSourcePoolDestroyer(dataSource).asyncDestroy();
        closed.set(true);
    }
}
