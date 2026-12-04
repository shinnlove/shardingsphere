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

package org.apache.shardingsphere.infra.session.connection;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.apache.shardingsphere.infra.metadata.user.Grantee;
import org.apache.shardingsphere.infra.session.connection.cursor.CursorConnectionContext;
import org.apache.shardingsphere.infra.session.connection.datasource.UsedDataSourceProvider;
import org.apache.shardingsphere.infra.session.connection.transaction.TransactionConnectionContext;

import java.util.Collection;
import java.util.HashSet;
import java.util.Optional;

/**
 * {@code ConnectionContext}，保存{@code usedDataSourceProvider}、访问主体、{@code cursorContext}。
 * Connection context.
 */
@RequiredArgsConstructor
@Getter
@Setter
public final class ConnectionContext implements AutoCloseable {
    
    @Getter(AccessLevel.NONE)
    private final UsedDataSourceProvider usedDataSourceProvider;
    
    private final Grantee grantee;
    
    private final CursorConnectionContext cursorContext = new CursorConnectionContext();
    
    private final TransactionConnectionContext transactionContext = new TransactionConnectionContext();
    
    @Setter(AccessLevel.NONE)
    private String currentDatabaseName;
    
    public ConnectionContext(final UsedDataSourceProvider usedDataSourceProvider) {
        this(usedDataSourceProvider, null);
    }
    
    /**
     * Get used data source names.
     *
     * @return used data source names
     */
    public Collection<String> getUsedDataSourceNames() {
        Collection<String> result = new HashSet<>(usedDataSourceProvider.getNames().size(), 1F);
        for (String each : usedDataSourceProvider.getNames()) {
            result.add(each.contains(".") ? each.split("\\.")[1] : each);
        }
        return result;
    }
    
    /**
     * 将调用交给 {@code cursorContext.close}。
     * Clear cursor connection context.
     */
    public void clearCursorContext() {
        cursorContext.close();
    }
    
    /**
     * 将调用交给 {@code transactionContext.close}。
     * Clear transaction connection context.
     */
    public void clearTransactionContext() {
        transactionContext.close();
    }
    
    /**
     * 设置会话当前选用的数据库名。
     * Set current database name.
     *
     * @param currentDatabaseName 会话当前选用的数据库名 (current database name)
     */
    public void setCurrentDatabaseName(final String currentDatabaseName) {
        if (null != currentDatabaseName && !currentDatabaseName.equals(this.currentDatabaseName)) {
            this.currentDatabaseName = currentDatabaseName;
        }
    }
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get current database name.
     *
     * @return current database name
     */
    public Optional<String> getCurrentDatabaseName() {
        return Optional.ofNullable(currentDatabaseName);
    }
    
    @Override
    public void close() {
        clearCursorContext();
        clearTransactionContext();
    }
}
