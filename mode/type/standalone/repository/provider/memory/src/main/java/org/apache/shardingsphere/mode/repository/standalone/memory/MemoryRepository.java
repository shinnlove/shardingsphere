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

package org.apache.shardingsphere.mode.repository.standalone.memory;

import org.apache.shardingsphere.mode.repository.standalone.StandalonePersistRepository;

import java.util.Iterator;
import java.util.List;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * 通过 {@link StandalonePersistRepository} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "Memory"}。
 * Memory repository.
 */
public final class MemoryRepository implements StandalonePersistRepository {
    
    // CHECKSTYLE:OFF
    private final TreeMap<String, String> metaDataSortedMap = new TreeMap<>();
    // CHECKSTYLE:ON
    
    /**
     * 取 {@code metaDataSortedMap.get} 的返回值作为本次调用结果.
     *
     * @see org.apache.shardingsphere.mode.spi.repository.PersistRepository#query
     */
    @Override
    public synchronized String query(final String key) {
        return metaDataSortedMap.get(key);
    }
    
    /**
     * 取得子节点键集合.
     *
     * @see org.apache.shardingsphere.mode.spi.repository.PersistRepository#getChildrenKeys
     */
    @Override
    public synchronized List<String> getChildrenKeys(final String key) {
        String searchPrefix;
        if (key.endsWith("/")) {
            searchPrefix = key;
        } else {
            searchPrefix = key + "/";
        }
        String endBound = key + Character.MAX_VALUE;
        return metaDataSortedMap.subMap(searchPrefix, true, endBound, false).keySet().stream()
                .map(each -> {
                    String remainder = each.substring(searchPrefix.length());
                    int nextSlashIndex = remainder.indexOf('/');
                    if (nextSlashIndex == -1) {
                        return remainder;
                    } else {
                        return remainder.substring(0, nextSlashIndex);
                    }
                })
                .filter(node -> !node.isEmpty())
                .distinct()
                .collect(Collectors.toList());
    }
    
    /**
     * 取 {@code metaDataSortedMap.containsKey} 的返回值作为本次调用结果.
     *
     * @see org.apache.shardingsphere.mode.spi.repository.PersistRepository#isExisted
     */
    @Override
    public synchronized boolean isExisted(final String key) {
        return metaDataSortedMap.containsKey(key);
    }
    
    /**
     * 将调用交给 {@code metaDataSortedMap.put}.
     *
     * @see org.apache.shardingsphere.mode.spi.repository.PersistRepository#persist
     */
    @Override
    public synchronized void persist(final String key, final String value) {
        metaDataSortedMap.put(key, value);
    }
    
    /**
     * 在此实现中调用 {@code containsKey}.
     *
     * @see org.apache.shardingsphere.mode.spi.repository.PersistRepository#update
     */
    @Override
    public synchronized void update(final String key, final String value) {
        if (metaDataSortedMap.containsKey(key)) {
            metaDataSortedMap.put(key, value);
        }
    }
    
    /**
     * 对 {@code metaDataSortedMap} 执行移除对应条目操作.
     *
     * @see org.apache.shardingsphere.mode.spi.repository.PersistRepository#delete
     */
    @Override
    public synchronized void delete(final String key) {
        metaDataSortedMap.remove(key);
        String prefix = key.endsWith(PATH_SEPARATOR) ? key : key + PATH_SEPARATOR;
        Iterator<String> iterator = metaDataSortedMap.tailMap(prefix).keySet().iterator();
        while (iterator.hasNext()) {
            if (!iterator.next().startsWith(prefix)) {
                break;
            }
            iterator.remove();
        }
    }
    
    /**
     * 此实现的关闭钩子为空，调用时不释放其他资源.
     */
    @Override
    public void close() {
    }
    
    /**
     * 此实现的类型标识为 {@code "Memory"}.
     *
     * @see org.apache.shardingsphere.infra.spi.type.typed.TypedSPI#getType
     */
    @Override
    public Object getType() {
        return "Memory";
    }
    
    /**
     * 此实现对 {@code isDefault} 的判断固定为 {@code true}.
     *
     * @see org.apache.shardingsphere.infra.spi.type.typed.TypedSPI#isDefault
     */
    @Override
    public boolean isDefault() {
        return true;
    }
}
