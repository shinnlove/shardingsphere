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

package org.apache.shardingsphere.shadow.algorithm.shadow.column;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;
import org.apache.shardingsphere.shadow.exception.data.UnsupportedShadowColumnTypeException;

import java.util.Date;
import java.util.HashSet;
import java.util.Set;

/**
 * 从 {@link #validate} 可进入影子库的处理逻辑。
 * Column shadow value validator.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ColumnShadowValueValidator {
    
    private static final Set<Class<?>> UNSUPPORTED_TYPES = new HashSet<>();
    
    static {
        UNSUPPORTED_TYPES.add(Date.class);
        UNSUPPORTED_TYPES.add(Enum.class);
    }
    
    /**
     * 将调用交给 {@code UNSUPPORTED_TYPES.forEach}。
     * Validate shadow value.
     *
     * @param table 表 (table name)
     * @param column 列 (column name)
     * @param shadowValue shadow value
     * @throws UnsupportedShadowColumnTypeException unsupported shadow column type exception
     */
    public static void validate(final String table, final String column, final Comparable<?> shadowValue) {
        UNSUPPORTED_TYPES.forEach(each -> ShardingSpherePreconditions.checkState(!each.isAssignableFrom(shadowValue.getClass()), () -> new UnsupportedShadowColumnTypeException(table, column, each)));
    }
}
