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

package org.apache.shardingsphere.proxy.backend.session;

import lombok.Getter;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;

/**
 * Proxy 后端执行中的{@code PreparedStatementCacheContext}，保存{@code maxSize}、{@code cachedPreparedStatements}。
 * Prepared statement cache context.
 */
public final class PreparedStatementCacheContext {
    
    private static final int DEFAULT_MAX_SIZE = 128;
    
    @Getter
    private final int maxSize;
    
    private final Map<CacheKey, PreparedStatement> cachedPreparedStatements = new LinkedHashMap<>(16, 0.75F, true);
    
    public PreparedStatementCacheContext() {
        this(DEFAULT_MAX_SIZE);
    }
    
    /**
     * 由 {@code Math.max(1, maxSize)} 初始化 {@code maxSize}.
     *
     * @param maxSize 最大大小
     */
    public PreparedStatementCacheContext(final int maxSize) {
        this.maxSize = Math.max(1, maxSize);
    }
    
    /**
     * 对 {@code cachedPreparedStatements} 执行写入键值映射操作。
     * Get or create prepared statement.
     *
     * @param connection 数据库连接 (connection)
     * @param sql SQL (SQL)
     * @param returnGeneratedKeys 是否返回生成的键 (return generated keys flag)
     * @param preparedStatementCacheKey 预编译语句缓存键 (prepared statement cache key)
     * @param supplier prepared statement supplier
     * @return prepared statement
     * @throws SQLException SQL exception
     */
    public synchronized PreparedStatement getOrCreate(final Connection connection, final String sql, final boolean returnGeneratedKeys,
                                                      final PreparedStatementCacheKey preparedStatementCacheKey, final PreparedStatementSupplier supplier) throws SQLException {
        CacheKey cacheKey = new CacheKey(connection, sql, returnGeneratedKeys, preparedStatementCacheKey);
        PreparedStatement cachedPreparedStatement = cachedPreparedStatements.get(cacheKey);
        if (null != cachedPreparedStatement && !isClosed(cachedPreparedStatement)) {
            return cachedPreparedStatement;
        }
        if (null != cachedPreparedStatement) {
            cachedPreparedStatements.remove(cacheKey);
            closeQuietly(cachedPreparedStatement);
        }
        PreparedStatement result = supplier.get();
        cachedPreparedStatements.put(cacheKey, result);
        evictIfNecessary();
        return result;
    }
    
    /**
     * 取 {@code cachedPreparedStatements.containsValue} 的返回值作为本次调用结果。
     * Check whether statement is cached.
     *
     * @param statement 语句 (statement)
     * @return cached or not
     */
    public synchronized boolean contains(final Statement statement) {
        return cachedPreparedStatements.containsValue(statement);
    }
    
    /**
     * Invalidate cached statement.
     *
     * @param statement statement
     */
    public synchronized void invalidate(final Statement statement) {
        Iterator<Entry<CacheKey, PreparedStatement>> iterator = cachedPreparedStatements.entrySet().iterator();
        while (iterator.hasNext()) {
            Entry<CacheKey, PreparedStatement> entry = iterator.next();
            if (entry.getValue() == statement) {
                iterator.remove();
                closeQuietly(entry.getValue());
                break;
            }
        }
    }
    
    /**
     * Invalidate cached statements by prepared statement cache key.
     *
     * @param preparedStatementCacheKey prepared statement cache key
     */
    public synchronized void invalidate(final PreparedStatementCacheKey preparedStatementCacheKey) {
        Iterator<Entry<CacheKey, PreparedStatement>> iterator = cachedPreparedStatements.entrySet().iterator();
        while (iterator.hasNext()) {
            Entry<CacheKey, PreparedStatement> entry = iterator.next();
            if (preparedStatementCacheKey.equals(entry.getKey().preparedStatementCacheKey)) {
                iterator.remove();
                closeQuietly(entry.getValue());
            }
        }
    }
    
    /**
     * 对 {@code cachedPreparedStatements} 执行清空已有条目操作。
     * Close all cached statements.
     */
    public synchronized void closeAll() {
        for (PreparedStatement each : cachedPreparedStatements.values()) {
            closeQuietly(each);
        }
        cachedPreparedStatements.clear();
    }
    
    /**
     * 取 {@code cachedPreparedStatements.size} 的返回值作为本次调用结果。
     * Get cache size.
     *
     * @return cache size
     */
    public synchronized int size() {
        return cachedPreparedStatements.size();
    }
    
    private void evictIfNecessary() {
        while (cachedPreparedStatements.size() > maxSize) {
            Iterator<Entry<CacheKey, PreparedStatement>> iterator = cachedPreparedStatements.entrySet().iterator();
            if (!iterator.hasNext()) {
                break;
            }
            Entry<CacheKey, PreparedStatement> eldest = iterator.next();
            iterator.remove();
            closeQuietly(eldest.getValue());
        }
    }
    
    private boolean isClosed(final PreparedStatement preparedStatement) {
        try {
            return preparedStatement.isClosed();
        } catch (final SQLException ignored) {
            return true;
        }
    }
    
    private void closeQuietly(final PreparedStatement preparedStatement) {
        try {
            preparedStatement.close();
        } catch (final SQLException ignored) {
        }
    }
    
    /**
     * 定义 Proxy 后端执行中的{@code PreparedStatementSupplier} 契约.
     */
    @FunctionalInterface
    public interface PreparedStatementSupplier {
        
        /**
         * Get prepared statement.
         *
         * @return prepared statement
         * @throws SQLException SQL exception
         */
        PreparedStatement get() throws SQLException;
    }
    
    /**
     * Proxy 后端执行中的{@code CacheKey}，保存数据库连接、SQL、是否返回生成的键.
     */
    private static final class CacheKey {
        
        private final Connection connection;
        
        private final String sql;
        
        private final boolean returnGeneratedKeys;
        
        private final PreparedStatementCacheKey preparedStatementCacheKey;
        
        private final int connectionIdentityHash;
        
        /**
         * 由 {@code System.identityHashCode(connection)} 初始化 {@code connectionIdentityHash}.
         *
         * @param connection 数据库连接
         * @param sql SQL
         * @param returnGeneratedKeys 是否返回生成的键
         * @param preparedStatementCacheKey 预编译语句缓存键
         */
        private CacheKey(final Connection connection, final String sql, final boolean returnGeneratedKeys, final PreparedStatementCacheKey preparedStatementCacheKey) {
            this.connection = connection;
            this.sql = sql;
            this.returnGeneratedKeys = returnGeneratedKeys;
            this.preparedStatementCacheKey = Objects.requireNonNull(preparedStatementCacheKey, "preparedStatementCacheKey cannot be null.");
            connectionIdentityHash = System.identityHashCode(connection);
        }
        
        /**
         * 满足 {@code !(obj instanceof CacheKey)}时返回 {@code false}.
         */
        @Override
        public boolean equals(final Object obj) {
            if (!(obj instanceof CacheKey)) {
                return false;
            }
            CacheKey other = (CacheKey) obj;
            return connection == other.connection && returnGeneratedKeys == other.returnGeneratedKeys && sql.equals(other.sql)
                    && preparedStatementCacheKey.equals(other.preparedStatementCacheKey);
        }
        
        @Override
        public int hashCode() {
            int result = connectionIdentityHash;
            result = 31 * result + sql.hashCode();
            result = 31 * result + Boolean.hashCode(returnGeneratedKeys);
            result = 31 * result + preparedStatementCacheKey.hashCode();
            return result;
        }
    }
}
