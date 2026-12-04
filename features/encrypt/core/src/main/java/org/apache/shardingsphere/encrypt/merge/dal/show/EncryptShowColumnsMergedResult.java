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

package org.apache.shardingsphere.encrypt.merge.dal.show;

import org.apache.shardingsphere.encrypt.exception.syntax.UnsupportedEncryptSQLException;
import org.apache.shardingsphere.encrypt.rule.EncryptRule;
import org.apache.shardingsphere.encrypt.rule.table.EncryptTable;
import org.apache.shardingsphere.infra.binder.context.statement.SQLStatementContext;
import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;
import org.apache.shardingsphere.infra.merge.result.MergedResult;
import org.apache.shardingsphere.infra.merge.result.impl.decorator.DecoratorMergedResult;
import org.apache.shardingsphere.sql.parser.statement.core.statement.attribute.type.ColumnInResultSetSQLStatementAttribute;

import java.sql.SQLException;
import java.util.Optional;

/**
 * 由 {@link org.apache.shardingsphere.encrypt.merge.dal.EncryptDALResultDecorator#decorate} 构造。调用方可通过 {@link DecoratorMergedResult} 的契约使用该实现。
 * Encrypt show columns merged result.
 */
public final class EncryptShowColumnsMergedResult extends DecoratorMergedResult {
    
    private final EncryptRule rule;
    
    private final String tableName;
    
    private final int columnNameResultSetIndex;
    
    /**
     * 由 {@code attribute.getNameResultSetIndex()} 初始化 {@code columnNameResultSetIndex}.
     *
     * @param mergedResult 归并后的结果游标
     * @param sqlStatementContext 已绑定的语句上下文
     * @param rule 当前规则
     */
    public EncryptShowColumnsMergedResult(final MergedResult mergedResult, final SQLStatementContext sqlStatementContext, final EncryptRule rule) {
        super(mergedResult);
        ShardingSpherePreconditions.checkState(1 == sqlStatementContext.getTablesContext().getSimpleTables().size(),
                () -> new UnsupportedEncryptSQLException("SHOW COLUMNS FOR MULTI TABLES"));
        this.rule = rule;
        tableName = sqlStatementContext.getTablesContext().getSimpleTables().iterator().next().getTableName().getIdentifier().getValue();
        ColumnInResultSetSQLStatementAttribute attribute = sqlStatementContext.getSqlStatement().getAttributes().getAttribute(ColumnInResultSetSQLStatementAttribute.class);
        columnNameResultSetIndex = attribute.getNameResultSetIndex();
    }
    
    /**
     * 满足 {@code hasNext && !encryptTable.isPresent()}时返回 {@code true}.
     *
     * @see DecoratorMergedResult#next
     */
    @Override
    public boolean next() throws SQLException {
        boolean hasNext = getMergedResult().next();
        Optional<EncryptTable> encryptTable = rule.findEncryptTable(tableName);
        if (hasNext && !encryptTable.isPresent()) {
            return true;
        }
        if (!hasNext) {
            return false;
        }
        return next(encryptTable.get());
    }
    
    /**
     * 推进结果游标，返回是否存在下一行.
     *
     * @param encryptTable 加密表
     * @return 条件满足时返回 true
     * @throws SQLException 处理过程中抛出此异常
     */
    private boolean next(final EncryptTable encryptTable) throws SQLException {
        while (encryptTable.isDerivedColumn(getMergedResult().getValue(columnNameResultSetIndex, String.class).toString())) {
            boolean isFinished = !getMergedResult().next();
            if (isFinished) {
                return false;
            }
        }
        return true;
    }
    
    /**
     * 取得值.
     *
     * @see DecoratorMergedResult#getValue
     */
    @Override
    public Object getValue(final int columnIndex, final Class<?> type) throws SQLException {
        if (columnNameResultSetIndex == columnIndex) {
            return getColumnNameValue(type);
        }
        return getMergedResult().getValue(columnIndex, type);
    }
    
    /**
     * 取得列名值.
     *
     * @param type 类型
     * @return 列名值
     * @throws SQLException 处理过程中抛出此异常
     */
    private String getColumnNameValue(final Class<?> type) throws SQLException {
        String columnName = getMergedResult().getValue(columnNameResultSetIndex, type).toString();
        Optional<EncryptTable> encryptTable = rule.findEncryptTable(tableName);
        return encryptTable.isPresent() && encryptTable.get().isCipherColumn(columnName) ? encryptTable.get().getLogicColumnByCipherColumn(columnName) : columnName;
    }
}
