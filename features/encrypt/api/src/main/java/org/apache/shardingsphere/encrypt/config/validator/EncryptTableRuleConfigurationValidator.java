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

package org.apache.shardingsphere.encrypt.config.validator;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.apache.shardingsphere.encrypt.config.rule.EncryptColumnItemRuleConfiguration;
import org.apache.shardingsphere.encrypt.config.rule.EncryptColumnRuleConfiguration;
import org.apache.shardingsphere.encrypt.config.rule.EncryptTableRuleConfiguration;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
import java.util.Collection;
import java.util.Optional;

/**
 * 从 {@link #isValid} 可进入列加密的处理逻辑。
 * Encrypt table rule configuration validator.
 */
public final class EncryptTableRuleConfigurationValidator implements ConstraintValidator<ValidEncryptTableRuleConfiguration, EncryptTableRuleConfiguration> {
    
    @Override
    public boolean isValid(final EncryptTableRuleConfiguration value, final ConstraintValidatorContext context) {
        Collection<String> logicColumnNames = new CaseInsensitiveSet<>(value.getColumns().size());
        for (EncryptColumnRuleConfiguration each : value.getColumns()) {
            logicColumnNames.add(each.getName());
        }
        return value.getColumns().stream().allMatch(each -> isDerivedColumnValid(each, logicColumnNames, context));
    }
    
    /**
     * 上层入口见 {@link #isValid}.
     *
     * @param columnConfig 列配置
     * @param logicColumnNames 逻辑列名集合
     * @param context 上下文
     * @return 条件满足时返回 true
     */
    private boolean isDerivedColumnValid(final EncryptColumnRuleConfiguration columnConfig, final Collection<String> logicColumnNames, final ConstraintValidatorContext context) {
        Optional<EncryptColumnItemRuleConfiguration> assistedQuery = columnConfig.getAssistedQuery();
        if (assistedQuery.isPresent() && logicColumnNames.contains(assistedQuery.get().getName())) {
            return addConstraintViolation("assisted query column conflicts with a logic column", context);
        }
        Optional<EncryptColumnItemRuleConfiguration> likeQuery = columnConfig.getLikeQuery();
        if (likeQuery.isPresent() && logicColumnNames.contains(likeQuery.get().getName())) {
            return addConstraintViolation("like query column conflicts with a logic column", context);
        }
        return true;
    }
    
    /**
     * 上层入口见 {@link #isDerivedColumnValid}.
     *
     * @param message 消息
     * @param context 上下文
     * @return 条件满足时返回 true
     */
    private boolean addConstraintViolation(final String message, final ConstraintValidatorContext context) {
        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(message).addPropertyNode("columns").addConstraintViolation();
        return false;
    }
}
