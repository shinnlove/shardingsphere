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

package org.apache.shardingsphere.globalclock.distsql.parser.facade;

import org.apache.shardingsphere.distsql.parser.engine.spi.DistSQLParserFacade;
import org.apache.shardingsphere.globalclock.distsql.parser.core.GlobalClockDistSQLLexer;
import org.apache.shardingsphere.globalclock.distsql.parser.core.GlobalClockDistSQLParser;
import org.apache.shardingsphere.globalclock.distsql.parser.core.GlobalClockDistSQLStatementVisitor;
import org.apache.shardingsphere.sql.parser.api.ASTNode;
import org.apache.shardingsphere.sql.parser.api.parser.SQLLexer;
import org.apache.shardingsphere.sql.parser.api.parser.SQLParser;
import org.apache.shardingsphere.sql.parser.api.visitor.SQLVisitor;

/**
 * 通过 {@link DistSQLParserFacade} 服务描述文件注册的提供者。
 * Global clock DistSQL parser facade.
 */
public final class GlobalClockDistSQLParserFacade implements DistSQLParserFacade {
    
    /**
     * 使用的词法分析器为 {@code GlobalClockDistSQLLexer.class}.
     *
     * @see DistSQLParserFacade#getLexerClass
     */
    @Override
    public Class<? extends SQLLexer> getLexerClass() {
        return GlobalClockDistSQLLexer.class;
    }
    
    /**
     * 使用的语法分析器为 {@code GlobalClockDistSQLParser.class}.
     *
     * @see DistSQLParserFacade#getParserClass
     */
    @Override
    public Class<? extends SQLParser> getParserClass() {
        return GlobalClockDistSQLParser.class;
    }
    
    /**
     * 返回固定值 {@code GlobalClockDistSQLStatementVisitor.class}.
     *
     * @see DistSQLParserFacade#getVisitorClass
     */
    @Override
    public Class<? extends SQLVisitor<ASTNode>> getVisitorClass() {
        return GlobalClockDistSQLStatementVisitor.class;
    }
}
