<!--
  Licensed to the Apache Software Foundation (ASF) under one or more
  contributor license agreements.  See the NOTICE file distributed with
  this work for additional information regarding copyright ownership.
  The ASF licenses this file to You under the Apache License, Version 2.0
  (the "License"); you may not use this file except in compliance with
  the License.  You may obtain a copy of the License at

      http://www.apache.org/licenses/LICENSE-2.0

  Unless required by applicable law or agreed to in writing, software
  distributed under the License is distributed on an "AS IS" BASIS,
  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
  See the License for the specific language governing permissions and
  limitations under the License.
-->

# ShardingSphere 中文源码阅读索引

先从 `KernelProcessor.generateExecutionContext` 看一条已经绑定参数的语句如何变为物理 SQL，再往上读两个入口，往下读执行与归并。Word 导读有六幅图，涵盖部署架构、配置对象关系、启动分支、JDBC 时序、两级路由和排序游标状态。

[下载带图的 Word 导读](./ShardingSphere-源码导读.docx)

基线为 [bd5211ba](https://github.com/shinnlove/shardingsphere/commit/bd5211baee068a513a5bfd96ae86a18cb5bf4c5f)，根 POM 为 `5.5.4-SNAPSHOT`。下面的链接直接定位到本分支的类或方法说明。

## 按一次调用选择断点

| 阶段 | 类或方法 | 断点要看的数据 |
| --- | --- | --- |
| JDBC URL | [ShardingSphereDriver.connect](../../../jdbc/src/main/java/org/apache/shardingsphere/driver/ShardingSphereDriver.java#L56)、[DriverDataSourceCache.get](../../../jdbc/src/main/java/org/apache/shardingsphere/driver/jdbc/core/driver/DriverDataSourceCache.java#L42) | 同一 URL 复用逻辑数据源。观察取连接与初始化数据源这两个不同的生命周期。 |
| JDBC YAML 与规则配置 | [YamlShardingSphereDataSourceFactory](../../../jdbc/src/main/java/org/apache/shardingsphere/driver/api/yaml/YamlShardingSphereDataSourceFactory.java#L46)、[YamlRuleConfigurationShortcuts.getYamlShortcuts](../../../infra/common/src/main/java/org/apache/shardingsphere/infra/yaml/config/shortcut/YamlRuleConfigurationShortcuts.java#L36)、[YamlShardingRuleConfigurationSwapper.swapToObject](../../../features/sharding/core/src/main/java/org/apache/shardingsphere/sharding/yaml/swapper/YamlShardingRuleConfigurationSwapper.java#L122) | 对照 !SHARDING 标签、Java 配置、数据源属性。 |
| Proxy 启动 | [Bootstrap.main](../../../proxy/bootstrap/src/main/java/org/apache/shardingsphere/proxy/Bootstrap.java#L52)、[ProxyConfigurationLoader.load](../../../proxy/backend/core/src/main/java/org/apache/shardingsphere/proxy/backend/config/ProxyConfigurationLoader.java#L80)、[BootstrapInitializer.init](../../../proxy/bootstrap/src/main/java/org/apache/shardingsphere/proxy/initializer/BootstrapInitializer.java#L54) | 目录中的全局与每库文件分别进入何种对象，实例何时开始监听。 |
| SPI 发现 | [ShardingSphereServiceLoader.getServiceInstances](../../../infra/spi/src/main/java/org/apache/shardingsphere/infra/spi/ShardingSphereServiceLoader.java#L40)、[RegisteredShardingSphereSPI.load](../../../infra/spi/src/main/java/org/apache/shardingsphere/infra/spi/RegisteredShardingSphereSPI.java#L57)、[TypedSPILoader](../../../infra/spi/src/main/java/org/apache/shardingsphere/infra/spi/type/typed/TypedSPILoader.java#L28)、[OrderedSPILoader](../../../infra/spi/src/main/java/org/apache/shardingsphere/infra/spi/type/ordered/OrderedSPILoader.java#L41) | 服务接口、是否单例、算法 type、匹配的规则及顺序。 |
| 模式与元数据 | [ShardingSphereDataSource.createContextManager](../../../jdbc/src/main/java/org/apache/shardingsphere/driver/jdbc/core/datasource/ShardingSphereDataSource.java#L72)、[StandaloneContextManagerBuilder.build](../../../mode/type/standalone/core/src/main/java/org/apache/shardingsphere/mode/manager/standalone/StandaloneContextManagerBuilder.java#L45)、[ClusterContextManagerBuilder.build](../../../mode/type/cluster/core/src/main/java/org/apache/shardingsphere/mode/manager/cluster/ClusterContextManagerBuilder.java#L56)、[MetaDataContextsFactory.create](../../../mode/core/src/main/java/org/apache/shardingsphere/mode/metadata/factory/MetaDataContextsFactory.java#L69) | 本地配置初始化与仓库已有元数据恢复的分界点。 |
| 分片配置生效 | [DatabaseRulesBuilder](../../../infra/common/src/main/java/org/apache/shardingsphere/infra/rule/builder/database/DatabaseRulesBuilder.java#L49)、[ShardingRuleBuilder.build](../../../features/sharding/core/src/main/java/org/apache/shardingsphere/sharding/rule/builder/ShardingRuleBuilder.java#L39)、[ShardingRule](../../../features/sharding/core/src/main/java/org/apache/shardingsphere/sharding/rule/ShardingRule.java#L83)、[ShardingTable](../../../features/sharding/core/src/main/java/org/apache/shardingsphere/sharding/rule/ShardingTable.java#L53)、[BindingTableRule](../../../features/sharding/core/src/main/java/org/apache/shardingsphere/sharding/rule/BindingTableRule.java#L31) | 命名算法、每张表的候选节点、绑定表在同一拓扑中的对应位置。 |
| SQL 解析与绑定 | [ShardingSpherePreparedStatement](../../../jdbc/src/main/java/org/apache/shardingsphere/driver/jdbc/core/statement/ShardingSpherePreparedStatement.java#L71)、[ShardingSphereSQLParserEngine.parse](../../../infra/parser/src/main/java/org/apache/shardingsphere/infra/parser/ShardingSphereSQLParserEngine.java#L58)、[SQLBindEngine.bind](../../../infra/binder/core/src/main/java/org/apache/shardingsphere/infra/binder/engine/SQLBindEngine.java#L54) | 原始 SQL、解析树、绑定后的表与列、每次执行传入的参数。 |
| 内核入口 | [KernelProcessor.generateExecutionContext](../../../infra/context/src/main/java/org/apache/shardingsphere/infra/connection/kernel/KernelProcessor.java#L46)、[SQLRouteEngine.route](../../../infra/route/core/src/main/java/org/apache/shardingsphere/infra/route/engine/SQLRouteEngine.java#L91) | 依次观察 QueryContext、RouteContext、SQLRewriteResult 和 ExecutionContext；数据源 Hint 可直接返回目标。 |
| 提取分片条件 | [ShardingSQLRouter.createRouteContext](../../../features/sharding/core/src/main/java/org/apache/shardingsphere/sharding/route/engine/ShardingSQLRouter.java#L55)、[ShardingConditionEngine.createShardingConditions](../../../features/sharding/core/src/main/java/org/apache/shardingsphere/sharding/route/engine/condition/engine/ShardingConditionEngine.java#L47)、[WhereClauseShardingConditionEngine](../../../features/sharding/core/src/main/java/org/apache/shardingsphere/sharding/route/engine/condition/engine/WhereClauseShardingConditionEngine.java#L66)、[InsertClauseShardingConditionEngine](../../../features/sharding/core/src/main/java/org/apache/shardingsphere/sharding/route/engine/condition/engine/InsertClauseShardingConditionEngine.java#L55) | 分片列对应的值集合或范围，WHERE 与 INSERT 的入口不同。 |
| 选择实际目标 | [ShardingRouteEngineFactory.getDQLRouteEngineForShardingTable](../../../features/sharding/core/src/main/java/org/apache/shardingsphere/sharding/route/engine/type/ShardingRouteEngineFactory.java#L182)、[ShardingStandardRouteEngine.route0](../../../features/sharding/core/src/main/java/org/apache/shardingsphere/sharding/route/engine/type/standard/ShardingStandardRouteEngine.java#L388)、[ShardingComplexRouteEngine](../../../features/sharding/core/src/main/java/org/apache/shardingsphere/sharding/route/engine/type/complex/ShardingComplexRouteEngine.java#L37)、[StandardShardingStrategy](../../../features/sharding/core/src/main/java/org/apache/shardingsphere/sharding/route/strategy/type/standard/StandardShardingStrategy.java#L37) | 先看入选库，再看该库自己的候选表；多表时核对绑定关系与关联条件。 |
| 改写与合并同库 SQL | [SQLRewriteEntry.rewrite](../../../infra/rewrite/core/src/main/java/org/apache/shardingsphere/infra/rewrite/SQLRewriteEntry.java#L73)、[ShardingSQLRewriteContextDecorator](../../../features/sharding/core/src/main/java/org/apache/shardingsphere/sharding/rewrite/context/ShardingSQLRewriteContextDecorator.java#L40)、[RouteSQLRewriteEngine.isNeedAggregateRewrite](../../../infra/rewrite/core/src/main/java/org/apache/shardingsphere/infra/rewrite/engine/RouteSQLRewriteEngine.java#L123)、[ExecutionContextBuilder.build](../../../infra/executor/src/main/java/org/apache/shardingsphere/infra/executor/sql/context/ExecutionContextBuilder.java#L46) | RouteUnit 的数量可能大于物理 SQL 数。核对 UNION ALL 的条件与拼接后的参数。 |
| 物理 JDBC 执行 | [DriverJDBCPushDownExecuteQueryExecutor.getQueryResults](../../../jdbc/src/main/java/org/apache/shardingsphere/driver/executor/engine/pushdown/jdbc/DriverJDBCPushDownExecuteQueryExecutor.java#L114)、[AbstractExecutionPrepareEngine.prepare](../../../infra/executor/src/main/java/org/apache/shardingsphere/infra/executor/sql/prepare/AbstractExecutionPrepareEngine.java#L67)、[DriverExecutionPrepareEngine](../../../infra/executor/src/main/java/org/apache/shardingsphere/infra/executor/sql/prepare/driver/DriverExecutionPrepareEngine.java#L44)、[ExecutorEngine.parallelExecute](../../../infra/executor/src/main/java/org/apache/shardingsphere/infra/executor/kernel/ExecutorEngine.java#L111)、[ExecuteQueryCallback.executeSQL](../../../jdbc/src/main/java/org/apache/shardingsphere/driver/executor/callback/execute/ExecuteQueryCallback.java#L44) | 每数据源的连接上限、每组的 Statement 和改写参数、首组执行线程、流式或内存结果。 |
| Proxy 文本查询 | [MySQLComQueryPacketExecutor](../../../proxy/frontend/dialect/mysql/src/main/java/org/apache/shardingsphere/proxy/frontend/mysql/command/query/text/query/MySQLComQueryPacketExecutor.java#L49)、[MySQLComQueryBackendHandlerFactory](../../../proxy/frontend/dialect/mysql/src/main/java/org/apache/shardingsphere/proxy/frontend/mysql/command/query/text/query/MySQLComQueryBackendHandlerFactory.java#L52)、[StandardDatabaseProxyConnector.execute](../../../proxy/backend/core/src/main/java/org/apache/shardingsphere/proxy/backend/connector/StandardDatabaseProxyConnector.java#L213)、[ProxySQLExecutor.execute](../../../proxy/backend/core/src/main/java/org/apache/shardingsphere/proxy/backend/connector/ProxySQLExecutor.java#L246) | COM_QUERY 包、当前会话、联邦判断、普通下推与协议响应。 |
| 排序、分组与分页 | [ShardingSphereResultSetFactory.newInstance](../../../jdbc/src/main/java/org/apache/shardingsphere/driver/jdbc/core/resultset/ShardingSphereResultSetFactory.java#L59)、[MergeEngine.merge](../../../infra/merge/src/main/java/org/apache/shardingsphere/infra/merge/MergeEngine.java#L86)、[ShardingDQLResultMerger.build](../../../features/sharding/core/src/main/java/org/apache/shardingsphere/sharding/merge/dql/ShardingDQLResultMerger.java#L110)、[OrderByStreamMergedResult.next](../../../features/sharding/core/src/main/java/org/apache/shardingsphere/sharding/merge/dql/orderby/OrderByStreamMergedResult.java#L82)、[LimitDecoratorMergedResult](../../../features/sharding/core/src/main/java/org/apache/shardingsphere/sharding/merge/dql/pagination/LimitDecoratorMergedResult.java#L26) | 跨片先排序或聚合，再消费全局偏移和行数。 |

## 两库四表的实测记录

使用同一份分片拓扑，JDBC 走 YAML 数据源工厂，Proxy 走真实的本地 TCP 监听和 MySQL COM_QUERY，后端均为 H2 的 MySQL 兼容模式。JDBC 端第三、第四行分别验证同库合并和全局分页。

| 入口与查询 | 实参 | 实际下推 | 结果订单号 |
| --- | --- | --- | --- |
| JDBC，user_id 与 order_id 等值 | 7, 101 | ds_1.t_order_1 | 101 |
| JDBC，复用上一行的同一 PreparedStatement | 2, 10 | ds_0.t_order_0 | 10 |
| JDBC，只有 user_id 等值 | 7 | ds_1 内两张表拼成一条 UNION ALL，实际参数为 [7, 7] | 101 |
| JDBC，ORDER BY order_id LIMIT ?, ? | 1, 2 | 四条实际 SQL，每条参数为 [0, 3] | 11, 12 |
| Proxy，ORDER BY order_id LIMIT 1, 2 | 字面量 | 四条实际 SQL，每条 LIMIT 0, 3 | 11, 12 |

数据分布为 ds_0.t_order_0 的 10、14，ds_0.t_order_1 的 13，ds_1.t_order_0 的 12，以及 ds_1.t_order_1 的 11、101。全局有序序列从 10、11、12 开始，跳过 10 后返回 11、12。

### SQL Hint 会怎样影响线程里的 Hint

下表直接调用 `ShardingStandardRouteEngine.route`。实验采用仓库测试里的两库四表规则，分库和分表均配置为 Hint 策略。程序构造已解析的 `HintValueContext`，并在同一个 `HintManager` 中把当前表的分库值和分表值都设为 1。SQL 语句上下文包含 `t_hint_test` 和 `another` 两个表名，下表只观察 `t_hint_test` 的路由结果。

| 已解析的 SQL Hint | 实际命中的物理表 |
| --- | --- |
| 无 | `ds_1.t_hint_test_1` |
| 仅给 `t_hint_test` 分表值 0 | `ds_0.t_hint_test_0`、`ds_1.t_hint_test_0` |
| 仅给 `another` 分表值 0 | 两个库各命中 `t_hint_test_0`、`t_hint_test_1`，合计四个节点 |

在 `isRoutingBySQLHint` 处观察整条语句的表名集合。在此双 Hint 策略下，任一相关表命中 SQL 分片提示后，库值和表值均走 SQL 提示分支。当前表在某一维度没有值，就在该维保留全部候选。只有整条语句未命中 SQL 分片提示，才会读线程内的提示值。

<details><summary>展开可复制的 JDBC YAML 与复现实验入口</summary>

将以下 JDBC 配置保存为当前工作目录的 `smoke.yaml`。在 IDEA 使用 `jdbc` 模块的测试类路径运行下面的独立 main，包含 H2、分片规则、INLINE 和 Standalone Memory 扩展。示例准备两套进程内数据库并逐条断言结果。

```yaml
databaseName: orders
mode:
  type: Standalone
  repository:
    type: Memory
dataSources:
  ds_0:
    dataSourceClassName: com.zaxxer.hikari.HikariDataSource
    driverClassName: org.h2.Driver
    jdbcUrl: jdbc:h2:mem:orders_0;MODE=MySQL;DATABASE_TO_UPPER=false;DB_CLOSE_DELAY=-1
    username: sa
    password:
  ds_1:
    dataSourceClassName: com.zaxxer.hikari.HikariDataSource
    driverClassName: org.h2.Driver
    jdbcUrl: jdbc:h2:mem:orders_1;MODE=MySQL;DATABASE_TO_UPPER=false;DB_CLOSE_DELAY=-1
    username: sa
    password:
rules:
  - !SHARDING
    tables:
      t_order:
        actualDataNodes: ds_$->{0..1}.t_order_$->{0..1}
        databaseStrategy:
          standard:
            shardingColumn: user_id
            shardingAlgorithmName: by_user
        tableStrategy:
          standard:
            shardingColumn: order_id
            shardingAlgorithmName: by_order
    shardingAlgorithms:
      by_user:
        type: INLINE
        props:
          algorithm-expression: ds_$->{user_id % 2}
      by_order:
        type: INLINE
        props:
          algorithm-expression: t_order_$->{order_id % 2}
props:
  sql-show: true
```

```java
import org.apache.shardingsphere.driver.api.yaml.YamlShardingSphereDataSourceFactory;

import javax.sql.DataSource;
import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public final class RouteProbe {
    private static final int[][] ORDERS = {{10, 2}, {14, 4}, {13, 6}, {12, 3}, {11, 5}, {101, 7}};

    public static void main(String[] args) throws Exception {
        createPhysicalTables();
        DataSource dataSource = YamlShardingSphereDataSourceFactory.createDataSource(new File("smoke.yaml"));

        String byBothKeys = "SELECT order_id FROM t_order WHERE user_id = ? AND order_id = ?";
        String byUser = "SELECT order_id FROM t_order WHERE user_id = ?";
        String orderedPage = "SELECT order_id FROM t_order ORDER BY order_id LIMIT ?, ?";
        try (AutoCloseable pool = (AutoCloseable) dataSource;
             Connection connection = dataSource.getConnection();
             PreparedStatement exact = connection.prepareStatement(byBothKeys);
             PreparedStatement sameDatabase = connection.prepareStatement(byUser);
             PreparedStatement page = connection.prepareStatement(orderedPage)) {
            // 保留同一个预编译对象，第二次执行只替换分片键。
            check("exact", readIds(exact, 7, 101), Collections.singletonList(101));
            check("same-template", readIds(exact, 2, 10), Collections.singletonList(10));

            // 固定分库键时还要访问两张表。全局分页则覆盖四个节点。
            check("database-only", readIds(sameDatabase, 7), Collections.singletonList(101));
            check("page", readIds(page, 1, 2), Arrays.asList(11, 12));
        }
    }

    /** 通过物理连接建表、准备数据，随后所有待验证查询走逻辑数据源。 */
    private static void createPhysicalTables() throws SQLException {
        for (int database = 0; database < 2; database++) {
            String url = "jdbc:h2:mem:orders_" + database
                    + ";MODE=MySQL;DATABASE_TO_UPPER=false;DB_CLOSE_DELAY=-1";
            try (Connection connection = DriverManager.getConnection(url, "sa", "");
                 Statement ddl = connection.createStatement()) {
                for (int table = 0; table < 2; table++) {
                    ddl.execute("CREATE TABLE t_order_" + table + "(order_id INT PRIMARY KEY, user_id INT NOT NULL)");
                }
                for (int[] order : ORDERS) {
                    int orderId = order[0];
                    int userId = order[1];
                    if (userId % 2 == database) {
                        String insert = "INSERT INTO t_order_" + (orderId % 2) + " (order_id, user_id) VALUES (?, ?)";
                        try (PreparedStatement statement = connection.prepareStatement(insert)) {
                            statement.setInt(1, orderId);
                            statement.setInt(2, userId);
                            statement.executeUpdate();
                        }
                    }
                }
            }
        }
    }

    /** 返回调用方从逻辑 ResultSet 实际读到的顺序。 */
    private static List<Integer> readIds(PreparedStatement statement, int... parameters) throws SQLException {
        for (int index = 0; index < parameters.length; index++) {
            statement.setInt(index + 1, parameters[index]);
        }
        List<Integer> result = new ArrayList<>();
        try (ResultSet rows = statement.executeQuery()) {
            while (rows.next()) {
                result.add(rows.getInt(1));
            }
        }
        return result;
    }

    static void check(String label, List<Integer> actual, List<Integer> expected) {
        if (!expected.equals(actual)) {
            throw new AssertionError(label + " expected " + expected + " but got " + actual);
        }
        System.out.println("OBSERVED " + label + " " + actual);
    }
}
```

Proxy 使用独立的 global.yaml 与 database-orders.yaml。在 global.yaml 设置 mode、authority 和 props，将 proxy-frontend-database-protocol-type 设为 MySQL。在每库文件保留 databaseName、dataSources 和 rules，Proxy 每个数据源的连接地址键为 `url`。H2 内存库按 JVM 隔离，跨进程复现时应共享可访问的数据库，或在 Proxy 所在 JVM 内准备数据。

</details>

## 新旧实现对照

YunaiV 仓库的基线为 [46bd11d](https://github.com/YunaiV/sharding-jdbc/commit/46bd11d8cccb16d80816c7c1f25883cbaa79c6b5)，其根 POM 为 `1.5.1-SNAPSHOT`。导读沿用了两个观察角度：区分可复用的语句结构与每次传入的路由值；跟住分片查询中表名、分页参数和执行单元的变化。源码注释按本分支的实现独立编写。

## 注释覆盖与验证

统计对象为基线中已跟踪且位于产品模块 `src/main/java` 的 Java 文件。显式类型含具名嵌套类型，显式可调用声明含方法及构造器，Java AST 将中文 Javadoc 直接关联到具体声明后才计入。Lombok 生成方法、匿名类体中的方法、顶层 `test/` 和 `examples/` 均未进入方法分母。方法体行数取基线从左花括号到右花括号的物理行跨度，含该范围内空行和原注释，仅作结构说明。

| 模块 | 带中文注释的文件 / 全部 | 有中文 Javadoc 的类型 / 全部 | 有中文 Javadoc 的方法与构造器 / 全部 |
| --- | ---: | ---: | ---: |
| agent | 121 / 121 (100.00%) | 122 / 122 (100.00%) | 154 / 249 (61.85%) |
| data-pipeline | 501 / 502 (99.80%) | 525 / 527 (99.62%) | 1,175 / 1,586 (74.09%) |
| database | 560 / 563 (99.47%) | 570 / 575 (99.13%) | 1,450 / 1,776 (81.64%) |
| features | 751 / 752 (99.87%) | 754 / 755 (99.87%) | 2,266 / 2,724 (83.19%) |
| infra | 818 / 819 (99.88%) | 831 / 834 (99.64%) | 2,029 / 2,734 (74.21%) |
| jdbc | 87 / 87 (100.00%) | 91 / 91 (100.00%) | 1,222 / 1,457 (83.87%) |
| kernel | 390 / 393 (99.24%) | 394 / 397 (99.24%) | 1,166 / 1,432 (81.42%) |
| mcp | 431 / 445 (96.85%) | 454 / 485 (93.61%) | 1,613 / 2,417 (66.74%) |
| mode | 223 / 224 (99.55%) | 226 / 229 (98.69%) | 521 / 739 (70.50%) |
| parser | 1,023 / 1,023 (100.00%) | 1,042 / 1,042 (100.00%) | 4,470 / 4,806 (93.01%) |
| proxy | 335 / 336 (99.70%) | 354 / 355 (99.72%) | 939 / 1,265 (74.23%) |
| 合计 | 5,240 / 5,265 (99.53%) | 5,363 / 5,412 (99.09%) | 17,005 / 21,185 (80.27%) |

上方断点表链接到 52 个 Java 文件，其中 474 个显式方法和构造器有 408 个带中文 Javadoc（86.08%）。全体产品代码中，9,713 个显式字段有 852 个带中文字段注释（8.77%）。核心路径补充了分支选择、参数变化、执行时机和游标行为。外围同类实现按其源码中的语法节点、SPI 契约、输入输出或调用点提供定位说明。

验证使用 JDK 21 和 Maven Wrapper。覆盖 SPI、YAML 工厂、Proxy 配置与初始化、标准分片路由、MOD 算法、KernelProcessor 和 DQL 归并的 8 个原有测试类，共 97 个测试，96 个通过，1 个由上游测试标记跳过。所有纳入统计的 Java 文件均比较了源码基线与阅读分支的非注释词法 token。Cluster 注册中心、生产 MySQL、XA 事务与完整仓库测试套件未在订单实验中执行。
