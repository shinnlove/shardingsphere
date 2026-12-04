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

package org.apache.shardingsphere.data.pipeline.cdc.core.importer;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 从 {@link #putImporter} 可进入数据管道的处理逻辑。
 * CDC importer manager.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class CDCImporterManager {
    
    private static final Map<String, CDCImporter> IMPORTER_MAP = new ConcurrentHashMap<>();
    
    /**
     * 将调用交给 {@code IMPORTER_MAP.put}。
     * Put importer.
     *
     * @param importer importer
     */
    public static void putImporter(final CDCImporter importer) {
        IMPORTER_MAP.put(importer.getImporterId(), importer);
    }
    
    /**
     * 取 {@code IMPORTER_MAP.get} 的返回值作为本次调用结果。
     * Get importer.
     *
     * @param id 标识 (importer id)
     * @return importer
     */
    public static CDCImporter getImporter(final String id) {
        return IMPORTER_MAP.get(id);
    }
    
    /**
     * 将调用交给 {@code IMPORTER_MAP.remove}。
     * Remove importer.
     *
     * @param id 标识 (importer id)
     */
    public static void removeImporter(final String id) {
        IMPORTER_MAP.remove(id);
    }
}
