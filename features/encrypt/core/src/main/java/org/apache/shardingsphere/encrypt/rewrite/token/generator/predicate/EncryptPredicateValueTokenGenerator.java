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

package org.apache.shardingsphere.encrypt.rewrite.token.generator.predicate;

import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.apache.shardingsphere.encrypt.constant.EncryptConstants;
import org.apache.shardingsphere.encrypt.exception.metadata.MissingMatchedEncryptQueryAlgorithmException;
import org.apache.shardingsphere.encrypt.rewrite.condition.EncryptCondition;
import org.apache.shardingsphere.encrypt.rewrite.condition.EncryptConditionValues;
import org.apache.shardingsphere.encrypt.rewrite.condition.impl.EncryptBinaryCondition;
import org.apache.shardingsphere.encrypt.rewrite.condition.impl.EncryptInCondition;
import org.apache.shardingsphere.encrypt.rewrite.token.pojo.EncryptPredicateEqualRightValueToken;
import org.apache.shardingsphere.encrypt.rewrite.token.pojo.EncryptPredicateFunctionRightValueToken;
import org.apache.shardingsphere.encrypt.rewrite.token.pojo.EncryptPredicateInRightValueToken;
import org.apache.shardingsphere.encrypt.rule.EncryptRule;
import org.apache.shardingsphere.encrypt.rule.column.EncryptColumn;
import org.apache.shardingsphere.encrypt.rule.table.EncryptTable;
import org.apache.shardingsphere.infra.annotation.HighFrequencyInvocation;
import org.apache.shardingsphere.infra.binder.context.available.WhereContextAvailable;
import org.apache.shardingsphere.infra.binder.context.statement.SQLStatementContext;
import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;
import org.apache.shardingsphere.infra.metadata.database.ShardingSphereDatabase;
import org.apache.shardingsphere.infra.rewrite.sql.token.common.generator.CollectionSQLTokenGenerator;
import org.apache.shardingsphere.infra.rewrite.sql.token.common.generator.aware.ParametersAware;
import org.apache.shardingsphere.infra.rewrite.sql.token.common.pojo.SQLToken;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.FunctionSegment;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 识别 {@code EncryptPredicateValue} 对应的改写位置，向 SQL 改写上下文提供替换或插入所需的标记。可在 {@link org.apache.shardingsphere.encrypt.rewrite.token.EncryptTokenGenerateBuilder#getSQLTokenGenerators}
 * 查看构造位置。
 * Predicate value token generator for encrypt.
 */
@HighFrequencyInvocation
@RequiredArgsConstructor
@Setter
public final class EncryptPredicateValueTokenGenerator implements CollectionSQLTokenGenerator<SQLStatementContext>, ParametersAware {
    
    private final EncryptRule rule;
    
    private final ShardingSphereDatabase database;
    
    private final Collection<EncryptCondition> encryptConditions;
    
    /** 参数列表.  */
    private List<Object> parameters;
    
    /**
     * 判定当前语句片段是否需要生成本类负责的改写标记.
     *
     * @see org.apache.shardingsphere.infra.rewrite.sql.token.common.generator.SQLTokenGenerator#isGenerateSQLToken
     */
    @Override
    public boolean isGenerateSQLToken(final SQLStatementContext sqlStatementContext) {
        return sqlStatementContext instanceof WhereContextAvailable && !encryptConditions.isEmpty();
    }
    
    /**
     * 此方法实现 {@link CollectionSQLTokenGenerator#generateSQLTokens} 定义的契约.
     */
    @Override
    public Collection<SQLToken> generateSQLTokens(final SQLStatementContext sqlStatementContext) {
        Collection<SQLToken> result = new LinkedHashSet<>(encryptConditions.size(), 1F);
        String schemaName = sqlStatementContext.getTablesContext().getSchemaName()
                .orElseGet(database::getDefaultSchemaName);
        for (EncryptCondition each : encryptConditions) {
            Optional<EncryptTable> encryptTable = rule.findEncryptTable(each.getTableName());
            encryptTable.flatMap(optional -> generateSQLToken(schemaName, optional, each)).ifPresent(result::add);
        }
        return result;
    }
    
    /**
     * 生成改写标记.
     *
     * @param schemaName Schema 名称
     * @param encryptTable 加密表
     * @param encryptCondition 加密条件
     * @return 按加密条件生成的谓词标记，二元、IN 或其余分支均返回含标记的 Optional
     */
    private Optional<SQLToken> generateSQLToken(final String schemaName, final EncryptTable encryptTable, final EncryptCondition encryptCondition) {
        int startIndex = encryptCondition.getStartIndex();
        int stopIndex = encryptCondition.getStopIndex();
        Map<Integer, Object> indexValues = getPositionValues(
                encryptCondition.getPositionValueMap().keySet(), getEncryptedValues(schemaName, encryptTable, encryptCondition, new EncryptConditionValues(encryptCondition).get(parameters)));
        Collection<Integer> parameterMarkerIndexes = encryptCondition.getPositionIndexMap().keySet();
        if (encryptCondition instanceof EncryptBinaryCondition) {
            return Optional.of(generateBinarySQLTokens((EncryptBinaryCondition) encryptCondition, startIndex, stopIndex, indexValues, parameterMarkerIndexes));
        }
        if (encryptCondition instanceof EncryptInCondition) {
            return Optional.of(new EncryptPredicateInRightValueToken(startIndex, stopIndex, indexValues, parameterMarkerIndexes));
        }
        return Optional.of(new EncryptPredicateEqualRightValueToken(startIndex, stopIndex, indexValues, parameterMarkerIndexes));
    }
    
    /**
     * 处理 {@code generateBinarySQLTokens} 时使用 {@link EncryptPredicateFunctionRightValueToken}、{@link EncryptPredicateEqualRightValueToken}.
     *
     * @param encryptCondition 加密条件
     * @param startIndex 片段起始位置
     * @param stopIndex 片段结束位置
     * @param indexValues 索引值集合
     * @param parameterMarkerIndexes parameter marker indexes
     * @return {@code SQLToken} 类型的结果
     */
    private SQLToken generateBinarySQLTokens(final EncryptBinaryCondition encryptCondition, final int startIndex, final int stopIndex,
                                             final Map<Integer, Object> indexValues, final Collection<Integer> parameterMarkerIndexes) {
        if (encryptCondition.getExpressionSegment() instanceof FunctionSegment) {
            FunctionSegment functionSegment = (FunctionSegment) encryptCondition.getExpressionSegment();
            return new EncryptPredicateFunctionRightValueToken(startIndex, stopIndex,
                    functionSegment.getFunctionName(), functionSegment.getParameters(), indexValues, parameterMarkerIndexes);
        }
        return new EncryptPredicateEqualRightValueToken(startIndex, stopIndex, indexValues, parameterMarkerIndexes);
    }
    
    /**
     * 上层入口见 {@link #generateSQLToken}.
     *
     * @param schemaName Schema 名称
     * @param encryptTable 加密表
     * @param encryptCondition 加密条件
     * @param originalValues 原始值集合
     * @return 结果集合，元素类型为 {@code Object}
     */
    private List<Object> getEncryptedValues(final String schemaName, final EncryptTable encryptTable, final EncryptCondition encryptCondition, final List<Object> originalValues) {
        String columnName = encryptCondition.getColumnSegment().getColumnBoundInfo().getOriginalColumn().getValue();
        EncryptColumn encryptColumn = encryptTable.getEncryptColumn(columnName);
        String tableName = encryptCondition.getColumnSegment().getColumnBoundInfo().getOriginalTable().getValue();
        if (encryptCondition instanceof EncryptBinaryCondition && EncryptConstants.LIKE_OPERATORS.contains(((EncryptBinaryCondition) encryptCondition).getOperator())) {
            return getLikeQueryEncryptedValues(schemaName, encryptCondition, originalValues, encryptColumn, tableName, columnName);
        }
        return encryptColumn.getAssistedQuery()
                .map(optional -> optional.encrypt(database.getName(), schemaName, tableName, encryptCondition.getColumnSegment().getIdentifier().getValue(), originalValues))
                .orElseGet(() -> encryptColumn.getCipher().encrypt(database.getName(), schemaName, tableName, encryptCondition.getColumnSegment().getIdentifier().getValue(), originalValues));
    }
    
    /**
     * 校验失败的分支使用 {@code MissingMatchedEncryptQueryAlgorithmException} 说明失败原因.
     *
     * @param schemaName Schema 名称
     * @param encryptCondition 加密条件
     * @param originalValues 原始值集合
     * @param encryptColumn 加密列
     * @param tableName 表名
     * @param columnName 列名
     * @return 结果集合，元素类型为 {@code Object}
     */
    private List<Object> getLikeQueryEncryptedValues(final String schemaName, final EncryptCondition encryptCondition,
                                                     final List<Object> originalValues, final EncryptColumn encryptColumn, final String tableName, final String columnName) {
        ShardingSpherePreconditions.checkState(encryptColumn.getLikeQuery().isPresent() || encryptColumn.getCipher().getEncryptor().getMetaData().isSupportLike(),
                () -> new MissingMatchedEncryptQueryAlgorithmException(tableName, columnName, "LIKE"));
        if (encryptColumn.getLikeQuery().isPresent()) {
            return encryptColumn.getLikeQuery().get().encrypt(database.getName(), schemaName, encryptCondition.getTableName(), columnName, originalValues);
        }
        return encryptColumn.getCipher().encrypt(database.getName(), schemaName, tableName, columnName, originalValues);
    }
    
    /**
     * 取得位置值集合.
     *
     * @param valuePositions value positions
     * @param encryptValues 加密值集合
     * @return 位置值集合
     */
    private Map<Integer, Object> getPositionValues(final Collection<Integer> valuePositions, final List<Object> encryptValues) {
        Map<Integer, Object> result = new LinkedHashMap<>(valuePositions.size(), 1F);
        for (int each : valuePositions) {
            result.put(each, encryptValues.get(each));
        }
        return result;
    }
}
