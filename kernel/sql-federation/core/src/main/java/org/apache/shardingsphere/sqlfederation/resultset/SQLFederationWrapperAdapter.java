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

package org.apache.shardingsphere.sqlfederation.resultset;

import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;

import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.sql.Wrapper;

/**
 * 从 {@link #unwrap} 可进入联邦查询的处理逻辑。
 * SQL federation wrapper adapter.
 */
public abstract class SQLFederationWrapperAdapter implements Wrapper {
    
    /**
     * 校验失败的分支使用 {@code SQLFeatureNotSupportedException} 说明失败原因.
     */
    @SuppressWarnings("unchecked")
    @Override
    public final <T> T unwrap(final Class<T> iface) throws SQLException {
        ShardingSpherePreconditions.checkState(isWrapperFor(iface),
                () -> new SQLFeatureNotSupportedException(String.format("`%s` cannot be unwrapped as `%s`", getClass().getName(), iface.getName())));
        return (T) this;
    }
    
    /**
     * 取 {@code iface.isInstance} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean isWrapperFor(final Class<?> iface) {
        return iface.isInstance(this);
    }
}
