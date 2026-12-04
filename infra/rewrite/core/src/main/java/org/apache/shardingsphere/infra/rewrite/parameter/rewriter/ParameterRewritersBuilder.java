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

package org.apache.shardingsphere.infra.rewrite.parameter.rewriter;

import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.infra.annotation.HighFrequencyInvocation;
import org.apache.shardingsphere.infra.binder.context.statement.SQLStatementContext;

import java.util.Collection;
import java.util.LinkedList;

/**
 * SQL 改写中的{@code ParameterRewritersBuilder}，保存已绑定的语句上下文。
 * Parameter rewriters builder.
 */
@HighFrequencyInvocation
@RequiredArgsConstructor
public final class ParameterRewritersBuilder {
    
    /** 已绑定的语句上下文.  */
    private final SQLStatementContext sqlStatementContext;
    
    /**
     * Build parameter rewriters.
     *
     * @param registry parameter rewriters registry
     * @return built parameter rewriters
     */
    public Collection<ParameterRewriter> build(final ParameterRewritersRegistry registry) {
        Collection<ParameterRewriter> result = new LinkedList<>();
        for (ParameterRewriter each : registry.getParameterRewriters()) {
            if (each.isNeedRewrite(sqlStatementContext)) {
                result.add(each);
            }
        }
        return result;
    }
}
