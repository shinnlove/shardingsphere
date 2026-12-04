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

package org.apache.shardingsphere.driver.jdbc.adapter;

import org.apache.shardingsphere.driver.jdbc.unsupported.AbstractUnsupportedOperationConnection;

import java.sql.ResultSet;
import java.sql.SQLWarning;

/**
 * 扩展 {@link AbstractUnsupportedOperationConnection}，提供 {@code AbstractConnectionAdapter} 的专用实现。
 * Adapter for {@code Connection}.
 */
public abstract class AbstractConnectionAdapter extends AbstractUnsupportedOperationConnection {
    
    /**
     * 此实现直接返回 null.
     */
    @Override
    public final SQLWarning getWarnings() {
        return null;
    }
    
    @Override
    public void clearWarnings() {
    }
    
    /**
     * 从 {@code ResultSet.CLOSE_CURSORS_AT_COMMIT} 取得结果.
     */
    @Override
    public final int getHoldability() {
        return ResultSet.CLOSE_CURSORS_AT_COMMIT;
    }
    
    @Override
    public final void setHoldability(final int holdability) {
    }
    
    /**
     * 此实现直接返回 null.
     */
    @Override
    public final String getCatalog() {
        return null;
    }
    
    @Override
    public final void setCatalog(final String catalog) {
    }
    
    /**
     * 本适配器的 setSchema 为空操作，调用后不会切换模式.
     */
    @Override
    public final void setSchema(final String schema) {
    }
}
