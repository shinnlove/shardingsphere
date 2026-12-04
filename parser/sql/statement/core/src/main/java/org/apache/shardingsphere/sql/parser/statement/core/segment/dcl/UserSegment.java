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

package org.apache.shardingsphere.sql.parser.statement.core.segment.dcl;

import lombok.Getter;
import lombok.Setter;
import org.apache.shardingsphere.sql.parser.statement.core.segment.SQLSegment;

/**
 * 用 {@code UserSegment} 表示该语法片段.原始 SQL 中的位置用于将该片段与绑定或改写阶段对应起来.
 */
@Getter
@Setter
public final class UserSegment implements SQLSegment {
    
    /** 片段起始位置.  */
    private int startIndex;
    
    /** 片段结束位置.  */
    private int stopIndex;
    
    private String user;
    
    private String host;
    
    private String plugin;
    
    private String auth;
    
    private String currentAuth;
    
    private boolean usesIdentifiedByClause;
    
    private boolean usesIdentifiedWithClause;
    
    private boolean usesAuthenticationStringClause;
    
    private boolean usesReplaceClause;
    
    private boolean retainCurrentPassword;
    
    private boolean discardOldPassword;
    
    private boolean hasPasswordGenerator;
    
    private PasswordOrLockOptionSegment alterStatus;
}
