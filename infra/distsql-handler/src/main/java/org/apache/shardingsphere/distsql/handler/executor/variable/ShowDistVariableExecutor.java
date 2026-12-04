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

package org.apache.shardingsphere.distsql.handler.executor.variable;

import lombok.Setter;
import org.apache.shardingsphere.distsql.handler.context.DistSQLConnectionContext;
import org.apache.shardingsphere.distsql.handler.executor.aware.DistSQLExecutorConnectionContextAware;
import org.apache.shardingsphere.distsql.handler.executor.spi.query.DistSQLQueryExecutor;
import org.apache.shardingsphere.distsql.statement.type.ral.queryable.show.ShowDistVariableStatement;
import org.apache.shardingsphere.infra.config.props.ConfigurationPropertyKey;
import org.apache.shardingsphere.infra.config.props.temporary.TemporaryConfigurationPropertyKey;
import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;
import org.apache.shardingsphere.infra.exception.kernel.syntax.UnsupportedVariableException;
import org.apache.shardingsphere.infra.merge.result.impl.local.LocalDataQueryResultRow;
import org.apache.shardingsphere.infra.metadata.ShardingSphereMetaData;
import org.apache.shardingsphere.infra.spi.type.typed.TypedSPI;
import org.apache.shardingsphere.mode.manager.ContextManager;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;

/**
 * 执行与 {@link ShowDistVariableStatement} 对应的 DistSQL 管理操作。通过 {@link DistSQLQueryExecutor} 的 SPI 描述文件注册。
 * Show dist variable executor.
 */
@Setter
public final class ShowDistVariableExecutor implements DistSQLQueryExecutor<ShowDistVariableStatement>, DistSQLExecutorConnectionContextAware {
    
    /** 连接级上下文.  */
    private DistSQLConnectionContext connectionContext;
    
    /**
     * 取得当前对象提供的列名集合.
     *
     * @see DistSQLQueryExecutor#getColumnNames
     */
    @Override
    public Collection<String> getColumnNames(final ShowDistVariableStatement sqlStatement) {
        return Arrays.asList("variable_name", "variable_value");
    }
    
    /**
     * 组装查询输出的数据行，供调用方按结果列读取.
     *
     * @see DistSQLQueryExecutor#getRows
     */
    @Override
    public Collection<LocalDataQueryResultRow> getRows(final ShowDistVariableStatement sqlStatement, final ContextManager contextManager) {
        ShardingSphereMetaData metaData = contextManager.getMetaDataContexts().getMetaData();
        String variableName = sqlStatement.getName();
        if (isConfigurationKey(variableName)) {
            return Collections.singleton(new LocalDataQueryResultRow(variableName.toLowerCase(), getConfigurationValue(metaData, variableName)));
        }
        if (isTemporaryConfigurationKey(variableName)) {
            return Collections.singleton(new LocalDataQueryResultRow(variableName.toLowerCase(), getTemporaryConfigurationValue(metaData, variableName)));
        }
        return Collections.singleton(new LocalDataQueryResultRow(variableName.toLowerCase(), getConnectionSize(variableName)));
    }
    
    /**
     * 最终按 {@code ConfigurationPropertyKey.getKeyNames().contains(variableName)} 判断.
     *
     * @param variableName variable name
     * @return 条件满足时返回 true
     */
    private boolean isConfigurationKey(final String variableName) {
        return ConfigurationPropertyKey.getKeyNames().contains(variableName);
    }
    
    /**
     * 取得配置值.
     *
     * @param metaData 元数据
     * @param variableName variable name
     * @return 配置值
     */
    private String getConfigurationValue(final ShardingSphereMetaData metaData, final String variableName) {
        return getStringResult(metaData.getProps().getValue(ConfigurationPropertyKey.valueOf(variableName)));
    }
    
    /**
     * 最终按 {@code TemporaryConfigurationPropertyKey.getKeyNames().contains(variableName)} 判断.
     *
     * @param variableName variable name
     * @return 条件满足时返回 true
     */
    private boolean isTemporaryConfigurationKey(final String variableName) {
        return TemporaryConfigurationPropertyKey.getKeyNames().contains(variableName);
    }
    
    private String getTemporaryConfigurationValue(final ShardingSphereMetaData metaData, final String variableName) {
        return getStringResult(metaData.getTemporaryProps().getValue(TemporaryConfigurationPropertyKey.valueOf(variableName)));
    }
    
    /**
     * 取得连接大小.
     *
     * @param variableName variable name
     * @return 连接大小
     */
    private String getConnectionSize(final String variableName) {
        checkVariableName(variableName);
        return String.valueOf(connectionContext.getConnectionSize());
    }
    
    /**
     * 本方法的异常处理涉及 {@code UnsupportedVariableException}，可从抛出位置向上查看原始失败原因.
     *
     * @param variableName variable name
     * @throws UnsupportedVariableException 命中方法体中的异常分支
     */
    private void checkVariableName(final String variableName) {
        DistSQLVariable distSQLVariable;
        try {
            distSQLVariable = DistSQLVariable.valueOf(variableName.toUpperCase());
        } catch (final IllegalArgumentException ignored) {
            throw new UnsupportedVariableException(variableName);
        }
        ShardingSpherePreconditions.checkState(DistSQLVariable.CACHED_CONNECTIONS == distSQLVariable, () -> new UnsupportedVariableException(variableName));
    }
    
    /**
     * 取得字符串结果.
     *
     * @param value 值
     * @return 字符串结果
     */
    private String getStringResult(final Object value) {
        if (null == value) {
            return "";
        }
        return value instanceof TypedSPI ? ((TypedSPI) value).getType().toString() : value.toString();
    }
    
    /**
     * 此实现的类型标识为 {@code ShowDistVariableStatement.class}.
     *
     * @see DistSQLQueryExecutor#getType
     */
    @Override
    public Class<ShowDistVariableStatement> getType() {
        return ShowDistVariableStatement.class;
    }
}
