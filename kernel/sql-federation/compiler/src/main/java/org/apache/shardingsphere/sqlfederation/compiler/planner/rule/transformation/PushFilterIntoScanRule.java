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

package org.apache.shardingsphere.sqlfederation.compiler.planner.rule.transformation;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.apache.calcite.plan.RelOptRuleCall;
import org.apache.calcite.plan.RelRule;
import org.apache.calcite.rel.logical.LogicalFilter;
import org.apache.calcite.rel.logical.LogicalValues;
import org.apache.calcite.rel.rules.TransformationRule;
import org.apache.calcite.rex.RexCall;
import org.apache.calcite.rex.RexNode;
import org.apache.calcite.rex.RexSubQuery;
import org.apache.shardingsphere.sqlfederation.compiler.rel.operator.logical.LogicalScan;
import org.immutables.value.Value;

import java.util.Arrays;
import java.util.Collection;

/**
 * 由 {@link org.apache.shardingsphere.sqlfederation.compiler.planner.rule.transformation.PushFilterIntoScanRule.Config#toRule} 构造。
 * Push filter into scan rule.
 */
@Value.Enclosing
public final class PushFilterIntoScanRule extends RelRule<PushFilterIntoScanRule.Config> implements TransformationRule {
    
    private static final Collection<String> SYSTEM_SCHEMAS = new CaseInsensitiveSet<>(Arrays.asList("information_schema", "performance_schema", "mysql", "sys", "shardingsphere", "pg_catalog"));
    
    private static final String CORRELATE_REFERENCE = "$cor";
    
    private PushFilterIntoScanRule(final Config config) {
        super(config);
    }
    
    /**
     * 满足 {@code isConditionContainsRexSubQuery(condition)}时返回 {@code false}.
     */
    @Override
    public boolean matches(final RelOptRuleCall call) {
        LogicalScan logicalScan = call.rel(1);
        for (String each : logicalScan.getTable().getQualifiedName()) {
            if (SYSTEM_SCHEMAS.contains(each)) {
                return false;
            }
        }
        LogicalFilter logicalFilter = call.rel(0);
        RexNode condition = logicalFilter.getCondition();
        if (isConditionContainsRexSubQuery(condition)) {
            return false;
        }
        return !(condition instanceof RexCall) || !containsCorrelate(((RexCall) condition).getOperands());
    }
    
    /**
     * 满足 {@code isNonConstantRexSubQuery(condition)}时返回 {@code true}.
     *
     * @param condition 条件
     * @return 条件满足时返回 true
     */
    private boolean isConditionContainsRexSubQuery(final RexNode condition) {
        if (isNonConstantRexSubQuery(condition)) {
            return true;
        }
        if (!(condition instanceof RexCall)) {
            return false;
        }
        for (RexNode each : ((RexCall) condition).getOperands()) {
            if (isNonConstantRexSubQuery(each)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * 以 {@code condition instanceof RexSubQuery && !(((RexSubQuery) condition).rel instanceof LogicalValues)} 的结果判断当前条件.
     *
     * @param condition 条件
     * @return 条件满足时返回 true
     */
    private boolean isNonConstantRexSubQuery(final RexNode condition) {
        return condition instanceof RexSubQuery && !(((RexSubQuery) condition).rel instanceof LogicalValues);
    }
    
    /**
     * 上层入口见 {@link #matches}.
     *
     * @param operands operands
     * @return 条件满足时返回 true
     */
    private boolean containsCorrelate(final Collection<RexNode> operands) {
        for (RexNode each : operands) {
            if (each.toString().contains(CORRELATE_REFERENCE)) {
                return true;
            }
        }
        return false;
    }
    
    @Override
    public void onMatch(final RelOptRuleCall call) {
        LogicalFilter logicalFilter = call.rel(0);
        LogicalScan logicalScan = call.rel(1);
        logicalScan.pushDown(logicalFilter);
        call.transformTo(logicalScan);
    }
    
    /**
     * 定义 联邦查询中的{@code Config} 契约.
     */
    @Value.Immutable
    public interface Config extends RelRule.Config {
        
        Config DEFAULT = ImmutablePushFilterIntoScanRule.Config.builder().description(PushFilterIntoScanRule.class.getSimpleName())
                .operandSupplier(b0 -> b0.operand(LogicalFilter.class).inputs(b1 -> b1.operand(LogicalScan.class).anyInputs())).build();
        
        /**
         * 创建 {@link PushFilterIntoScanRule} 作为返回值.
         */
        @Override
        default PushFilterIntoScanRule toRule() {
            return new PushFilterIntoScanRule(this);
        }
    }
}
