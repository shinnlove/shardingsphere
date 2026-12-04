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

package org.apache.shardingsphere.readwritesplitting.route.qualified.type;

import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.infra.binder.context.statement.SQLStatementContext;
import org.apache.shardingsphere.infra.hint.HintValueContext;
import org.apache.shardingsphere.infra.session.connection.ConnectionContext;
import org.apache.shardingsphere.readwritesplitting.route.qualified.QualifiedReadwriteSplittingDataSourceRouter;
import org.apache.shardingsphere.readwritesplitting.route.standard.StandardReadwriteSplittingDataSourceRouter;
import org.apache.shardingsphere.readwritesplitting.rule.ReadwriteSplittingDataSourceGroupRule;

/**
 * 读写分离中的{@code QualifiedReadwriteSplittingTransactionalDataSourceRouter}，保存连接级上下文、{@code standardRouter}。
 * Qualified data source transactional router for readwrite-splitting.
 */
@RequiredArgsConstructor
public final class QualifiedReadwriteSplittingTransactionalDataSourceRouter implements QualifiedReadwriteSplittingDataSourceRouter {
    
    /** 连接级上下文.  */
    private final ConnectionContext connectionContext;
    
    private final StandardReadwriteSplittingDataSourceRouter standardRouter = new StandardReadwriteSplittingDataSourceRouter();
    
    /**
     * 此方法实现 {@link QualifiedReadwriteSplittingDataSourceRouter#isQualified} 定义的契约.
     */
    @Override
    public boolean isQualified(final SQLStatementContext sqlStatementContext, final ReadwriteSplittingDataSourceGroupRule rule, final HintValueContext hintValueContext) {
        return connectionContext.getTransactionContext().isInTransaction();
    }
    
    /**
     * 此方法实现 {@link QualifiedReadwriteSplittingDataSourceRouter#route} 定义的契约.
     */
    @Override
    public String route(final ReadwriteSplittingDataSourceGroupRule rule) {
        switch (rule.getTransactionalReadQueryStrategy()) {
            case FIXED:
                if (!connectionContext.getTransactionContext().getReadWriteSplitReplicaRoute().isPresent()) {
                    connectionContext.getTransactionContext().setReadWriteSplitReplicaRoute(standardRouter.route(rule));
                }
                return connectionContext.getTransactionContext().getReadWriteSplitReplicaRoute().get();
            case DYNAMIC:
                return standardRouter.route(rule);
            case PRIMARY:
            default:
                return rule.getWriteDataSource();
        }
    }
}
