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

package org.apache.shardingsphere.distsql.handler.executor.configuration.imports;

import org.apache.commons.codec.binary.Base64;
import org.apache.commons.io.FileUtils;
import org.apache.shardingsphere.distsql.handler.executor.configuration.export.model.ExportedClusterInfo;
import org.apache.shardingsphere.distsql.handler.executor.configuration.export.model.ExportedMetaData;
import org.apache.shardingsphere.distsql.handler.executor.spi.update.DistSQLUpdateExecutor;
import org.apache.shardingsphere.distsql.statement.type.ral.updatable.ImportMetaDataStatement;
import org.apache.shardingsphere.infra.exception.generic.FileIOException;
import org.apache.shardingsphere.infra.util.json.JsonEngine;
import org.apache.shardingsphere.mode.manager.ContextManager;

import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;

/**
 * 执行与 {@link ImportMetaDataStatement} 对应的 DistSQL 管理操作。通过 {@link DistSQLUpdateExecutor} 的 SPI 描述文件注册。
 * Import meta data executor.
 */
public final class ImportMetaDataExecutor implements DistSQLUpdateExecutor<ImportMetaDataStatement> {
    
    /**
     * 可在本方法内定位到 {@link MetaDataImportExecutor} 的构造表达式.
     *
     * @see DistSQLUpdateExecutor#executeUpdate
     */
    @Override
    public void executeUpdate(final ImportMetaDataStatement sqlStatement, final ContextManager contextManager) {
        String jsonMetaDataConfig = sqlStatement.getFilePath().isPresent() ? getMetaDataFromFile(sqlStatement) : getMetaDataFromConsole(sqlStatement);
        ExportedClusterInfo exportedClusterInfo = JsonEngine.unmarshal(jsonMetaDataConfig, ExportedClusterInfo.class);
        ExportedMetaData exportedMetaData = exportedClusterInfo.getMetaData();
        new MetaDataImportExecutor(contextManager).importClusterConfigurations(exportedMetaData);
    }
    
    /**
     * 本方法的异常处理涉及 {@code FileIOException}，可从抛出位置向上查看原始失败原因.
     *
     * @param sqlStatement 语法解析得到的语句对象
     * @return 元数据来源于文件
     * @throws FileIOException 命中方法体中的异常分支
     */
    private String getMetaDataFromFile(final ImportMetaDataStatement sqlStatement) {
        if (!sqlStatement.getFilePath().isPresent()) {
            return "";
        }
        File file = new File(sqlStatement.getFilePath().get());
        try {
            return FileUtils.readFileToString(file, Charset.defaultCharset());
        } catch (final IOException ignore) {
            throw new FileIOException(file);
        }
    }
    
    private String getMetaDataFromConsole(final ImportMetaDataStatement sqlStatement) {
        return new String(Base64.decodeBase64(sqlStatement.getMetaDataValue()));
    }
    
    /**
     * 此实现的类型标识为 {@code ImportMetaDataStatement.class}.
     *
     * @see DistSQLUpdateExecutor#getType
     */
    @Override
    public Class<ImportMetaDataStatement> getType() {
        return ImportMetaDataStatement.class;
    }
}
