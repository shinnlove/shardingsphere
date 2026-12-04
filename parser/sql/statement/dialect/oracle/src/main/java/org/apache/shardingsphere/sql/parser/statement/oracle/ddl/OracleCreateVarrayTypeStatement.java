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

package org.apache.shardingsphere.sql.parser.statement.oracle.ddl;

import lombok.Getter;
import lombok.Setter;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.type.TypeSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.DataTypeSegment;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.type.CreateTypeStatement;

/**
 * 解析器通过 {@code OracleCreateVarrayTypeStatement} 表示该类语句。解析结果中的{@code isReplace}、{@code isEditionable}、{@code size} 由这个节点保存。
 * Create varray type statement for Oracle.
 */
@Getter
@Setter
public final class OracleCreateVarrayTypeStatement extends CreateTypeStatement {
    
    private final boolean isReplace;
    
    private final boolean isEditionable;
    
    /** default -1 means that the size is not specified. */
    private final int size;
    
    private final boolean isNotNull;
    
    private final boolean isPersistable;
    
    private final TypeSegment typeSegment;
    
    private final DataTypeSegment dataType;
    
    /**
     * 将数据库方言传给 {@code CreateTypeStatement}，使解析结果保留该语句所属的方言.
     *
     * @param databaseType 数据库方言类型
     * @param isReplace is replace
     * @param isEditionable is editionable
     * @param size 大小
     * @param isNotNull is not null
     * @param isPersistable is persistable
     * @param typeSegment 类型片段
     * @param dataType 数据类型
     */
    public OracleCreateVarrayTypeStatement(final DatabaseType databaseType,
                                           final boolean isReplace, final boolean isEditionable, final int size, final boolean isNotNull,
                                           final boolean isPersistable, final TypeSegment typeSegment, final DataTypeSegment dataType) {
        super(databaseType);
        this.isReplace = isReplace;
        this.isEditionable = isEditionable;
        this.size = size;
        this.isNotNull = isNotNull;
        this.isPersistable = isPersistable;
        this.typeSegment = typeSegment;
        this.dataType = dataType;
    }
}
