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

package org.apache.shardingsphere.encrypt.rewrite.token.pojo;

import lombok.Getter;
import org.apache.shardingsphere.infra.rewrite.sql.token.common.pojo.SQLToken;
import org.apache.shardingsphere.infra.rewrite.sql.token.common.pojo.Substitutable;

/**
 * 由 {@link org.apache.shardingsphere.encrypt.rewrite.token.generator.ddl.EncryptAlterTableTokenGenerator#createAddColumnClauseCloseToken} 构造。调用方可通过 {@link SQLToken} 的契约使用该实现。
 * Column token for encrypt.
 */
@Getter
public final class EncryptColumnToken extends SQLToken implements Substitutable {
    
    /** 片段结束位置.  */
    private final int stopIndex;
    
    private final String columnName;
    
    private final String dataType;
    
    private final boolean lastColumn;
    
    public EncryptColumnToken(final int startIndex, final int stopIndex, final String columnName, final String dataType) {
        this(startIndex, stopIndex, columnName, dataType, false);
    }
    
    /**
     * 构造时同时保存片段结束位置与列名.
     *
     * @param startIndex 片段起始位置
     * @param stopIndex 片段结束位置
     * @param columnName 列名
     * @param dataType 数据类型
     * @param lastColumn last column
     */
    public EncryptColumnToken(final int startIndex, final int stopIndex, final String columnName, final String dataType, final boolean lastColumn) {
        super(startIndex);
        this.stopIndex = stopIndex;
        this.columnName = columnName;
        this.dataType = dataType;
        this.lastColumn = lastColumn;
    }
    
    @Override
    public String toString() {
        return lastColumn ? String.format(", %s %s", columnName, dataType) : String.format("%s %s", columnName, dataType);
    }
}
