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

package org.apache.shardingsphere.infra.executor.kernel;

import lombok.Getter;
import org.apache.shardingsphere.infra.annotation.HighFrequencyInvocation;
import org.apache.shardingsphere.infra.exception.generic.UnknownSQLException;
import org.apache.shardingsphere.infra.executor.kernel.model.ExecutionGroup;
import org.apache.shardingsphere.infra.executor.kernel.model.ExecutionGroupContext;
import org.apache.shardingsphere.infra.executor.kernel.model.ExecutorCallback;
import org.apache.shardingsphere.infra.executor.kernel.thread.ExecutorServiceManager;

import java.sql.SQLException;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

/**
 * 调度执行组。并行分支先提交后续组，首组在调用线程执行，最后依次收集 Future。串行分支依次在当前路径执行各组。
 * Executor engine.
 */
@Getter
public final class ExecutorEngine implements AutoCloseable {
    
    private final ExecutorServiceManager executorServiceManager;
    
    /**
     * 初始化 {@code executorServiceManager}，由 {@code ExecutorServiceManager} 承担该对象内的相应职责.
     *
     * @param executorSize 执行器大小
     */
    private ExecutorEngine(final int executorSize) {
        executorServiceManager = new ExecutorServiceManager(executorSize);
    }
    
    /**
     * 创建 {@link ExecutorEngine} 作为返回值。
     * Create executor engine with executor size.
     *
     * @param executorSize 执行器大小 (executor size)
     * @return created executor engine
     */
    public static ExecutorEngine createExecutorEngineWithSize(final int executorSize) {
        return new ExecutorEngine(executorSize);
    }
    
    /**
     * 满足 {@code executionGroupContext.getInputGroups().isEmpty()}时返回 {@code Collections.emptyList()}。
     * Execute.
     *
     * @param executionGroupContext 执行分组上下文 (execution group context)
     * @param firstCallback first executor callback
     * @param callback 执行回调 (other executor callback)
     * @param serial 为 true 时在调用线程串行执行全部分组，为 false 时使用并行分派
     * @param <I> type of input value
     * @param <O> type of return value
     * @return execute result
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求 (throw if execute failure)
     */
    @HighFrequencyInvocation
    public <I, O> List<O> execute(final ExecutionGroupContext<I> executionGroupContext,
                                  final ExecutorCallback<I, O> firstCallback, final ExecutorCallback<I, O> callback, final boolean serial) throws SQLException {
        if (executionGroupContext.getInputGroups().isEmpty()) {
            return Collections.emptyList();
        }
        return serial ? serialExecute(executionGroupContext.getInputGroups().iterator(), executionGroupContext.getReportContext().getProcessId(), firstCallback, callback)
                : parallelExecute(executionGroupContext.getInputGroups().iterator(), executionGroupContext.getReportContext().getProcessId(), firstCallback, callback);
    }
    
    /**
     * 在当前线程依次执行各组.首组可使用专用回调，其余组复用普通回调.
     *
     * @param executionGroups 执行分组集合
     * @param processId 本次执行的过程标识
     * @param firstCallback first callback
     * @param callback 执行回调
     * @param <I> 此调用使用的类型参数
     * @param <O> 此调用使用的类型参数
     * @return 结果
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    private <I, O> List<O> serialExecute(final Iterator<ExecutionGroup<I>> executionGroups, final String processId, final ExecutorCallback<I, O> firstCallback,
                                         final ExecutorCallback<I, O> callback) throws SQLException {
        ExecutionGroup<I> firstInputs = executionGroups.next();
        List<O> result = new LinkedList<>(syncExecute(firstInputs, processId, null == firstCallback ? callback : firstCallback));
        while (executionGroups.hasNext()) {
            result.addAll(syncExecute(executionGroups.next(), processId, callback));
        }
        return result;
    }
    
    /**
     * 先将首组以外的任务提交给线程池，再在调用线程处理首组，然后收集其余结果.
     *
     * @param executionGroups 执行分组集合
     * @param processId 本次执行的过程标识
     * @param firstCallback first callback
     * @param callback 执行回调
     * @param <I> 此调用使用的类型参数
     * @param <O> 此调用使用的类型参数
     * @return 结果集合，元素类型为 {@code O}
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    private <I, O> List<O> parallelExecute(final Iterator<ExecutionGroup<I>> executionGroups, final String processId, final ExecutorCallback<I, O> firstCallback,
                                           final ExecutorCallback<I, O> callback) throws SQLException {
        ExecutionGroup<I> firstInputs = executionGroups.next();
        // 先提交其他组，让它们与调用线程处理的首组重叠执行。
        Collection<Future<Collection<O>>> restResultFutures = asyncExecute(executionGroups, processId, callback);
        return getGroupResults(syncExecute(firstInputs, processId, null == firstCallback ? callback : firstCallback), restResultFutures);
    }
    
    /**
     * 在调用线程直接执行当前组，将 isTrunkThread 传为 true。串行模式的每组都走这里，并行模式只有首组走这里.
     *
     * @param <I> 执行组的输入类型
     * @param <O> 回调输出的元素类型
     * @param executionGroup 本次交给回调的一组输入
     * @param processId 本次执行的进程标识
     * @param callback 处理一组输入并返回结果的回调
     * @return 当前组的同步回调结果
     * @throws SQLException 执行回调报告数据库错误
     */
    private <I, O> Collection<O> syncExecute(final ExecutionGroup<I> executionGroup, final String processId, final ExecutorCallback<I, O> callback) throws SQLException {
        return callback.execute(executionGroup.getInputs(), true, processId);
    }
    
    /**
     * 逐组向执行器提交剩余任务，并按遍历顺序保存 Future。任务完成顺序由实际执行决定.
     *
     * @param <I> 执行组的输入类型
     * @param <O> 回调输出的元素类型
     * @param executionGroups 等待提交的执行组迭代器
     * @param processId 本次执行的进程标识
     * @param callback 处理一组输入并返回结果的回调
     * @return 可逐个取得各组结果的 Future 集合
     */
    private <I, O> Collection<Future<Collection<O>>> asyncExecute(final Iterator<ExecutionGroup<I>> executionGroups, final String processId, final ExecutorCallback<I, O> callback) {
        Collection<Future<Collection<O>>> result = new LinkedList<>();
        while (executionGroups.hasNext()) {
            result.add(asyncExecute(executionGroups.next(), processId, callback));
        }
        return result;
    }
    
    /**
     * 把单组任务提交给受管理的线程池。回调收到的 isTrunkThread 为 false，表示当前任务由工作线程运行.
     *
     * @param <I> 执行组的输入类型
     * @param <O> 回调输出的元素类型
     * @param executionGroup 本次交给回调的一组输入
     * @param processId 本次执行的进程标识
     * @param callback 处理一组输入并返回结果的回调
     * @return 当前组的异步结果
     */
    private <I, O> Future<Collection<O>> asyncExecute(final ExecutionGroup<I> executionGroup, final String processId, final ExecutorCallback<I, O> callback) {
        return executorServiceManager.getExecutorService().submit(() -> callback.execute(executionGroup.getInputs(), false, processId));
    }
    
    /**
     * 先加入首组结果，再按保存的 Future 顺序等待其他组，组成上层收到的结果集合.
     *
     * @param firstResults first results
     * @param restFutures rest futures
     * @param <O> 此调用使用的类型参数
     * @return 分组结果集
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    private <O> List<O> getGroupResults(final Collection<O> firstResults, final Collection<Future<Collection<O>>> restFutures) throws SQLException {
        List<O> result = new LinkedList<>(firstResults);
        for (Future<Collection<O>> each : restFutures) {
            try {
                result.addAll(each.get());
            } catch (final InterruptedException ex) {
                Thread.currentThread().interrupt();
                return throwException(ex);
            } catch (final ExecutionException ex) {
                return throwException(ex);
            }
        }
        return result;
    }
    
    /**
     * 检查工作线程传回的异常，按原始原因的类型决定重抛或包装.
     *
     * @param exception 异常
     * @param <O> 此调用使用的类型参数
     * @return 结果集合，元素类型为 {@code O}
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     * @throws UnknownSQLException 命中方法体中的异常分支
     */
    private <O> List<O> throwException(final Exception exception) throws SQLException {
        if (exception.getCause() instanceof SQLException) {
            throw (SQLException) exception.getCause();
        }
        throw new UnknownSQLException(exception);
    }
    
    /**
     * 将调用交给 {@code executorServiceManager.close}.
     */
    @Override
    public void close() {
        executorServiceManager.close();
    }
}
