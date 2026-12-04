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

package org.apache.shardingsphere.data.pipeline.core.registrycenter.repository.job;

import com.google.common.base.Strings;
import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.data.pipeline.core.consistencycheck.result.TableDataConsistencyCheckResult;
import org.apache.shardingsphere.data.pipeline.core.consistencycheck.result.yaml.YamlTableDataConsistencyCheckResult;
import org.apache.shardingsphere.data.pipeline.core.consistencycheck.result.yaml.YamlTableDataConsistencyCheckResultSwapper;
import org.apache.shardingsphere.data.pipeline.core.exception.job.ConsistencyCheckJobNotFoundException;
import org.apache.shardingsphere.data.pipeline.core.metadata.node.PipelineMetaDataNode;
import org.apache.shardingsphere.infra.util.yaml.YamlEngine;
import org.apache.shardingsphere.mode.repository.cluster.ClusterPersistRepository;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;

/**
 * 数据管道中的{@code PipelineJobCheckGovernanceRepository}，保存持久化仓库。
 * Pipeline job check governance repository.
 */
@RequiredArgsConstructor
public final class PipelineJobCheckGovernanceRepository {
    
    private final ClusterPersistRepository repository;
    
    /**
     * Find latest check job id.
     *
     * @param parentJobId parent job id
     * @return check job id
     */
    public Optional<String> findLatestCheckJobId(final String parentJobId) {
        return Optional.ofNullable(repository.query(PipelineMetaDataNode.getLatestCheckJobIdPath(parentJobId)));
    }
    
    /**
     * Get latest check job id.
     *
     * @param parentJobId parent job id
     * @return check job id
     */
    public String getLatestCheckJobId(final String parentJobId) {
        return findLatestCheckJobId(parentJobId).orElseThrow(() -> new ConsistencyCheckJobNotFoundException(parentJobId));
    }
    
    /**
     * 将调用交给 {@code repository.persist}。
     * Persist latest check job id.
     *
     * @param parentJobId 父级作业标识 (job id)
     * @param checkJobId 检查作业标识 (check job id)
     */
    public void persistLatestCheckJobId(final String parentJobId, final String checkJobId) {
        repository.persist(PipelineMetaDataNode.getLatestCheckJobIdPath(parentJobId), String.valueOf(checkJobId));
    }
    
    /**
     * 将调用交给 {@code repository.delete}。
     * Delete latest check job id.
     *
     * @param parentJobId 父级作业标识 (parent job id)
     */
    public void deleteLatestCheckJobId(final String parentJobId) {
        repository.delete(PipelineMetaDataNode.getLatestCheckJobIdPath(parentJobId));
    }
    
    /**
     * 满足 {@code Strings.isNullOrEmpty(yamlCheckResultMapText)}时返回 {@code Collections.emptyMap()}。
     * Get check job result.
     *
     * @param parentJobId 父级作业标识 (parent job id)
     * @param checkJobId 检查作业标识 (check job id)
     * @return check job result
     */
    @SuppressWarnings("unchecked")
    public Map<String, TableDataConsistencyCheckResult> getCheckJobResult(final String parentJobId, final String checkJobId) {
        String yamlCheckResultMapText = repository.query(PipelineMetaDataNode.getCheckJobResultPath(parentJobId, checkJobId));
        if (Strings.isNullOrEmpty(yamlCheckResultMapText)) {
            return Collections.emptyMap();
        }
        YamlTableDataConsistencyCheckResultSwapper swapper = new YamlTableDataConsistencyCheckResultSwapper();
        Map<String, String> yamlCheckResultMap = YamlEngine.unmarshal(yamlCheckResultMapText, Map.class, true);
        Map<String, TableDataConsistencyCheckResult> result = new HashMap<>(yamlCheckResultMap.size(), 1F);
        for (Entry<String, String> entry : yamlCheckResultMap.entrySet()) {
            result.put(entry.getKey(), swapper.swapToObject(entry.getValue()));
        }
        return result;
    }
    
    /**
     * 将调用交给 {@code repository.persist}。
     * Init check job result.
     *
     * @param parentJobId 父级作业标识 (parent job id)
     * @param checkJobId 检查作业标识 (check job id)
     */
    public void initCheckJobResult(final String parentJobId, final String checkJobId) {
        repository.persist(PipelineMetaDataNode.getCheckJobResultPath(parentJobId, checkJobId), "");
    }
    
    /**
     * {@code checkResultMap}为空时提前结束本次处理。
     * Persist check job result.
     *
     * @param parentJobId 父级作业标识 (parent job id)
     * @param checkJobId 检查作业标识 (check job id)
     * @param checkResultMap 检查结果映射 (check result map)
     */
    public void persistCheckJobResult(final String parentJobId, final String checkJobId, final Map<String, TableDataConsistencyCheckResult> checkResultMap) {
        if (null == checkResultMap) {
            return;
        }
        Map<String, String> yamlCheckResultMap = new LinkedHashMap<>(checkResultMap.size(), 1F);
        for (Entry<String, TableDataConsistencyCheckResult> entry : checkResultMap.entrySet()) {
            YamlTableDataConsistencyCheckResult yamlCheckResult = new YamlTableDataConsistencyCheckResultSwapper().swapToYamlConfiguration(entry.getValue());
            yamlCheckResultMap.put(entry.getKey(), YamlEngine.marshal(yamlCheckResult));
        }
        repository.persist(PipelineMetaDataNode.getCheckJobResultPath(parentJobId, checkJobId), YamlEngine.marshal(yamlCheckResultMap));
    }
    
    /**
     * 将调用交给 {@code repository.delete}。
     * Delete check job result.
     *
     * @param parentJobId 父级作业标识 (parent job id)
     * @param checkJobId 检查作业标识 (check job id)
     */
    public void deleteCheckJobResult(final String parentJobId, final String checkJobId) {
        repository.delete(PipelineMetaDataNode.getCheckJobResultPath(parentJobId, checkJobId));
    }
    
    /**
     * List check job ids.
     *
     * @param parentJobId parent job id
     * @return check job ids
     */
    public Collection<String> listCheckJobIds(final String parentJobId) {
        return repository.getChildrenKeys(PipelineMetaDataNode.getCheckJobIdsRootPath(parentJobId));
    }
}
