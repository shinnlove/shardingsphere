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

package org.apache.shardingsphere.sql.parser.engine.oracle.visitor.statement.type;

import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.misc.Interval;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.RuleNode;
import org.apache.shardingsphere.database.connector.core.metadata.database.enums.QuoteCharacter;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.infra.annotation.HighFrequencyInvocation;
import org.apache.shardingsphere.sql.parser.api.ASTNode;
import org.apache.shardingsphere.sql.parser.api.visitor.statement.type.DDLStatementVisitor;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementBaseVisitor;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.AddColumnSpecificationContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.AddConstraintSpecificationContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.AliasContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.AlterAnalyticViewContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.AlterAttributeDimensionContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.AlterAuditPolicyContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.AlterClusterContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.AlterDatabaseContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.AlterDatabaseDictionaryContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.AlterDatabaseLinkContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.AlterDefinitionClauseContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.AlterDimensionContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.AlterDiskgroupContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.AlterFlashbackArchiveContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.AlterFunctionContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.AlterHierarchyContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.AlterIndexContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.AlterIndexTypeContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.AlterInmemoryJoinGroupContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.AlterJavaContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.AlterLibraryContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.AlterLockdownProfileContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.AlterMaterializedViewContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.AlterMaterializedViewLogContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.AlterMaterializedZonemapContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.AlterOperatorContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.AlterOutlineContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.AlterPackageContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.AlterPluggableDatabaseContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.AlterProcedureContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.AlterProfileContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.AlterRollbackSegmentContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.AlterSequenceContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.AlterSessionContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.AlterSynonymContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.AlterSystemContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.AlterTableContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.AlterTablespaceContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.AlterTriggerContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.AlterTypeContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.AlterViewContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.AnalyzeContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.AssociateStatisticsContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.AuditContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.AuditTraditionalContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.AuditUnifiedContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.BodyContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.CallContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.CollectionVariableDeclContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.ColumnClausesContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.ColumnDefinitionContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.ColumnNameContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.ColumnOrVirtualDefinitionContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.CommentContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.CompoundDmlTriggerContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.ConstraintClausesContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.CreateClusterContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.CreateContextContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.CreateControlFileContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.CreateDatabaseContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.CreateDatabaseLinkContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.CreateDefinitionClauseContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.CreateDimensionContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.CreateDirectoryContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.CreateDiskgroupContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.CreateEditionContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.CreateFlashbackArchiveContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.CreateFunctionContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.CreateIndexContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.CreateIndexTypeContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.CreateInmemoryJoinGroupContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.CreateJavaContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.CreateLibraryContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.CreateLockdownProfileContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.CreateMaterializedViewContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.CreateMaterializedViewLogContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.CreateOperatorContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.CreateOutlineContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.CreatePFileContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.CreatePackageContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.CreateProcedureContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.CreateProfileContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.CreateRelationalTableClauseContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.CreateRestorePointContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.CreateRollbackSegmentContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.CreateSPFileContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.CreateSchemaContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.CreateSequenceContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.CreateSynonymContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.CreateTableContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.CreateTablespaceContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.CreateTriggerContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.CreateTypeBodyContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.CreateTypeContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.CreateViewContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.CursorDefinitionContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.CursorForLoopStatementContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.CursorParameterDecContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.CursorVariableDeclarationContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.CustomDataTypeContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.DataTypeContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.DataTypeDefinitionContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.DeclareItemContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.DisassociateStatisticsContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.DmlEventClauseContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.DmlStatementContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.DropClusterContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.DropColumnClauseContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.DropColumnSpecificationContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.DropConstraintClauseContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.DropContextContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.DropDatabaseContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.DropDatabaseLinkContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.DropDimensionContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.DropDirectoryContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.DropDiskgroupContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.DropEditionContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.DropFlashbackArchiveContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.DropFunctionContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.DropIndexContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.DropIndexTypeContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.DropInmemoryJoinGroupContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.DropJavaContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.DropLibraryContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.DropLockdownProfileContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.DropMaterializedViewContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.DropMaterializedViewLogContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.DropMaterializedZonemapContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.DropOperatorContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.DropOutlineContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.DropPackageContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.DropPluggableDatabaseContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.DropProcedureContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.DropProfileContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.DropRestorePointContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.DropRollbackSegmentContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.DropSequenceContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.DropSynonymContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.DropTableContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.DropTableSpaceContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.DropTriggerContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.DropTypeContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.DropViewContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.DynamicSqlStmtContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.ExceptionHandlerContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.ExchangePartitionTableContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.FlashbackDatabaseContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.FlashbackTableContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.ForLoopStatementContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.ForallStatementContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.FunctionContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.FunctionDeclarationContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.FunctionDefinitionContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.FunctionNameContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.IndexExpressionContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.IndexExpressionsContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.IndexNameContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.IndexTypeNameContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.InlineConstraintContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.ItemDeclarationContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.IterandDeclContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.ModifyColPropertiesContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.ModifyCollectionRetrievalContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.ModifyColumnSpecificationContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.ModifyConstraintClauseContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.NestedTableTypeSpecContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.NoAuditContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.ObjectBaseTypeDefContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.ObjectNameContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.ObjectSubTypeDefContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.ObjectTypeDefContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.OpenForStatementContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.OperateColumnClauseContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.OutOfLineConstraintContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.OutOfLineRefConstraintContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.OwnerContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.PackageNameContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.PackageSpecificationItemContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.ParameterDeclarationContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.PartitionExtendedNameContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.PlaceholderContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.PlsqlBlockContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.PlsqlFunctionSourceContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.PlsqlPackageBodySourceContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.PlsqlPackageSourceContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.PlsqlProcedureSourceContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.PlsqlStatementsContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.PlsqlTriggerSourceContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.ProcedureCallContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.ProcedureDeclarationContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.ProcedureDefinitionContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.ProcedureNameContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.PseudorecordContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.PurgeContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.RecordVariableDeclarationContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.RefCursorTypeDefinitionContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.RelationalPropertyContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.RenameContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.RowtypeAttributeContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.RowtypeContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.SchemaNameContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.SelectContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.SelectIntoStatementContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.SelectSubqueryContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.SimpleDmlTriggerContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.SqlStatementInPlsqlContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.StatementContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.SwitchContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.SystemActionContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.TableNameContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.TriggerBodyContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.TriggerNameContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.TriggerWhenClauseContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.TruncateTableContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.TypeAttributeContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.TypeNameContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.VariableNameContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.VarrayTypeSpecContext;
import org.apache.shardingsphere.sql.parser.autogen.OracleStatementParser.VirtualColumnDefinitionContext;
import org.apache.shardingsphere.sql.parser.engine.oracle.visitor.statement.OracleStatementVisitor;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dal.PartitionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dal.VariableSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.AlterDefinitionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.CreateDefinitionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.column.ColumnDefinitionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.column.alter.AddColumnDefinitionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.column.alter.DropColumnDefinitionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.column.alter.ModifyCollectionRetrievalSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.column.alter.ModifyColumnDefinitionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.constraint.ConstraintDefinitionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.constraint.ConstraintSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.constraint.alter.AddConstraintDefinitionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.constraint.alter.DropConstraintDefinitionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.constraint.alter.ModifyConstraintDefinitionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.index.IndexSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.index.IndexTypeSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.packages.PackageSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.partition.ExchangePartitionDefinitionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.routine.FunctionNameSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.routine.RoutineBodySegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.routine.ValidStatementSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.tablespace.TablespaceSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.type.TypeDefinitionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.type.TypeSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.view.ViewColumnSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.column.ColumnSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.ExpressionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.FunctionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.DataTypeSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.OwnerSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.table.SimpleTableSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.table.TableNameSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.procedure.CursorForLoopStatementSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.procedure.ProcedureBodyEndNameSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.procedure.ProcedureCallNameSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.procedure.SQLStatementSegment;
import org.apache.shardingsphere.sql.parser.statement.core.statement.SQLStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.attribute.type.PackageTypeNamesSQLStatementAttribute;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.CommentStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.TruncateStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.database.AlterDatabaseStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.database.CreateDatabaseStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.database.DropDatabaseStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.directory.CreateDirectoryStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.directory.DropDirectoryStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.function.AlterFunctionStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.function.DropFunctionStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.index.AlterIndexStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.index.CreateIndexStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.index.DropIndexStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.operator.AlterOperatorStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.operator.CreateOperatorStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.operator.DropOperatorStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.pkg.AlterPackageStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.pkg.DropPackageStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.procedure.AlterProcedureStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.procedure.DropProcedureStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.schema.CreateSchemaStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.sequence.AlterSequenceStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.sequence.CreateSequenceStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.sequence.DropSequenceStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.synonym.AlterSynonymStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.synonym.CreateSynonymStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.synonym.DropSynonymStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.table.AlterTableStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.table.CreateTableStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.table.DropTableStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.tablespace.AlterTablespaceStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.tablespace.CreateTablespaceStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.tablespace.DropTablespaceStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.trigger.AlterTriggerStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.trigger.CreateTriggerStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.trigger.DropTriggerStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.type.AlterTypeStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.view.AlterMaterializedViewStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.view.AlterViewStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.view.CreateMaterializedViewStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.view.CreateViewStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.view.DropMaterializedViewStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.view.DropViewStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dml.SelectStatement;
import org.apache.shardingsphere.sql.parser.statement.core.value.collection.CollectionValue;
import org.apache.shardingsphere.sql.parser.statement.core.value.identifier.IdentifierValue;
import org.apache.shardingsphere.sql.parser.statement.core.value.literal.impl.StringLiteralValue;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.OracleAlterAuditPolicyStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.OracleAlterHierarchyStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.OracleAlterSessionStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.OracleAlterSystemStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.OracleAnalyzeStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.OracleAuditStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.OracleCreateNestedTableTypeStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.OracleCreateObjectTypeStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.OracleCreateSubTypeStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.OracleCreateTypeBodyStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.OracleCreateVarrayTypeStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.OracleNoAuditStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.OraclePLSQLBlockStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.OraclePurgeStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.OracleRenameStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.OracleSwitchStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.OracleSystemActionStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.cluster.OracleAlterClusterStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.cluster.OracleCreateClusterStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.cluster.OracleDropClusterStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.context.OracleCreateContextStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.context.OracleDropContextStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.database.OracleAlterDatabaseDictionaryStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.database.OracleAlterDatabaseLinkStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.database.OracleAlterPluggableDatabaseStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.database.OracleCreateDatabaseLinkStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.database.OracleDropDatabaseLinkStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.database.OracleDropPluggableDatabaseStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.dimension.OracleAlterAttributeDimensionStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.dimension.OracleAlterDimensionStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.dimension.OracleCreateDimensionStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.dimension.OracleDropDimensionStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.diskgroup.OracleAlterDiskgroupStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.diskgroup.OracleCreateDiskgroupStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.diskgroup.OracleDropDiskgroupStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.edition.OracleCreateEditionStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.edition.OracleDropEditionStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.file.OracleCreateControlFileStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.file.OracleCreatePFileStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.file.OracleCreateSPFileStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.flashback.OracleAlterFlashbackArchiveStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.flashback.OracleCreateFlashbackArchiveStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.flashback.OracleDropFlashbackArchiveStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.flashback.OracleFlashbackDatabaseStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.flashback.OracleFlashbackTableStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.function.OracleCreateFunctionStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.index.OracleAlterIndexTypeStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.index.OracleCreateIndexTypeStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.index.OracleDropIndexTypeStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.java.OracleAlterJavaStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.java.OracleCreateJavaStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.java.OracleDropJavaStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.join.OracleAlterInMemoryJoinGroupStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.join.OracleCreateInMemoryJoinGroupStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.join.OracleDropInMemoryJoinGroupStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.library.OracleAlterLibraryStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.library.OracleCreateLibraryStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.library.OracleDropLibraryStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.lockdown.OracleAlterLockdownProfileStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.lockdown.OracleCreateLockdownProfileStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.lockdown.OracleDropLockdownProfileStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.outline.OracleAlterOutlineStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.outline.OracleCreateOutlineStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.outline.OracleDropOutlineStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.pkg.OracleCreatePackageStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.pkg.OracleCreatePackageStatement.Authorization;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.pkg.OracleCreatePackageStatement.Edition;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.procedure.OracleCreateProcedureStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.profile.OracleAlterProfileStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.profile.OracleCreateProfileStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.profile.OracleDropProfileStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.restore.OracleCreateRestorePointStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.restore.OracleDropRestorePointStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.rollback.OracleAlterRollbackSegmentStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.rollback.OracleCreateRollbackSegmentStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.rollback.OracleDropRollbackSegmentStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.statistics.OracleAssociateStatisticsStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.statistics.OracleDisassociateStatisticsStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.view.OracleAlterAnalyticViewStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.view.OracleAlterMaterializedViewLogStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.view.OracleCreateMaterializedViewLogStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.view.OracleDropMaterializedViewLogStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.zone.OracleAlterMaterializedZoneMapStatement;
import org.apache.shardingsphere.sql.parser.statement.oracle.ddl.zone.OracleDropMaterializedZoneMapStatement;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 将方言语法树上匹配的规则节点转换为框架可消费的解析结果。例如 {@link #visitCreateView} 处理 {@code CreateView} 语法分支。
 * DDL statement visitor for Oracle.
 */
public final class OracleDDLStatementVisitor extends OracleStatementVisitor implements DDLStatementVisitor {
    
    public OracleDDLStatementVisitor(final DatabaseType databaseType) {
        super(databaseType);
    }
    
    /**
     * 访问 {@code CreateView} 语法节点，构造 {@code CreateViewStatement}.
     */
    @Override
    public ASTNode visitCreateView(final CreateViewContext ctx) {
        CreateViewStatement result = new CreateViewStatement(getDatabaseType());
        result.setReplaceView(null != ctx.REPLACE());
        OracleDMLStatementVisitor visitor = new OracleDMLStatementVisitor(getDatabaseType());
        getGlobalParameterMarkerSegments().addAll(visitor.getGlobalParameterMarkerSegments());
        getStatementParameterMarkerSegments().addAll(visitor.getStatementParameterMarkerSegments());
        result.setView((SimpleTableSegment) visit(ctx.viewName()));
        result.getColumns().addAll(createViewColumns(ctx.alias()));
        result.setSelect((SelectStatement) visitor.visit(ctx.select()));
        result.setViewDefinition(getOriginalText(ctx.select()));
        result.addParameterMarkers(getGlobalParameterMarkerSegments());
        return result;
    }
    
    /**
     * 处理 {@code createViewColumns} 时使用 {@link IdentifierValue}、{@link ColumnSegment}.
     *
     * @param aliases aliases
     * @return 结果
     */
    private Collection<ViewColumnSegment> createViewColumns(final Collection<AliasContext> aliases) {
        Collection<ViewColumnSegment> result = new LinkedList<>();
        for (AliasContext each : aliases) {
            IdentifierValue identifier = null == each.identifier() ? new IdentifierValue(each.STRING_().getText()) : (IdentifierValue) visit(each.identifier());
            ColumnSegment column = new ColumnSegment(each.getStart().getStartIndex(), each.getStop().getStopIndex(), identifier);
            result.add(new ViewColumnSegment(each.getStart().getStartIndex(), each.getStop().getStopIndex(), column, null));
        }
        return result;
    }
    
    /**
     * 访问 {@code CreateTable} 语法节点，返回 {@code ASTNode} 供上层访问器组合.
     */
    @SuppressWarnings("unchecked")
    @Override
    public ASTNode visitCreateTable(final CreateTableContext ctx) {
        SelectStatement selectStatement = null == ctx.createDefinitionClause() ? null : getCreateTableSelectStatement(ctx.createDefinitionClause());
        Collection<CreateDefinitionSegment> createDefinitions = new LinkedList<>();
        Collection<ColumnDefinitionSegment> columnDefinitions = new LinkedList<>();
        Collection<ConstraintDefinitionSegment> constraintDefinitions = new LinkedList<>();
        if (null != ctx.createDefinitionClause()) {
            createDefinitions.addAll(((CollectionValue<CreateDefinitionSegment>) visit(ctx.createDefinitionClause())).getValue());
        }
        boolean createTableAsSelectWithColumnNames = null != selectStatement && isCreateTableAsSelectWithColumnNames(createDefinitions);
        List<ColumnSegment> columns = new LinkedList<>();
        for (CreateDefinitionSegment each : createDefinitions) {
            if (each instanceof ColumnDefinitionSegment) {
                if (createTableAsSelectWithColumnNames) {
                    columns.add(((ColumnDefinitionSegment) each).getColumnName());
                } else {
                    columnDefinitions.add((ColumnDefinitionSegment) each);
                }
            } else if (each instanceof ConstraintDefinitionSegment) {
                constraintDefinitions.add((ConstraintDefinitionSegment) each);
            }
        }
        CreateTableStatement result = CreateTableStatement.builder()
                .databaseType(getDatabaseType())
                .table((SimpleTableSegment) visit(ctx.tableName()))
                .selectStatement(selectStatement)
                .columns(columns)
                .columnDefinitions(columnDefinitions)
                .constraintDefinitions(constraintDefinitions)
                .build();
        if (null != selectStatement) {
            result.addParameterMarkers(getGlobalParameterMarkerSegments());
        }
        return result;
    }
    
    /**
     * 当前语法规则的解析上下文为空时返回 {@code null}.
     *
     * @param ctx 当前语法规则的解析上下文
     * @return 创建表查询语句
     */
    private SelectStatement getCreateTableSelectStatement(final CreateDefinitionClauseContext ctx) {
        if (null == ctx) {
            return null;
        }
        SelectSubqueryContext selectSubquery = findCreateTableSelectSubquery(ctx);
        if (null == selectSubquery) {
            return null;
        }
        OracleDMLStatementVisitor visitor = new OracleDMLStatementVisitor(getDatabaseType());
        SelectStatement result = (SelectStatement) visitor.visit(selectSubquery);
        getGlobalParameterMarkerSegments().addAll(visitor.getGlobalParameterMarkerSegments());
        getStatementParameterMarkerSegments().addAll(visitor.getStatementParameterMarkerSegments());
        return result;
    }
    
    /**
     * 查找创建表查询子查询.
     *
     * @param ctx 当前语法规则的解析上下文
     * @return {@code SelectSubqueryContext} 类型的结果
     */
    private SelectSubqueryContext findCreateTableSelectSubquery(final ParserRuleContext ctx) {
        if (ctx instanceof SelectSubqueryContext) {
            return (SelectSubqueryContext) ctx;
        }
        for (int i = 0; i < ctx.getChildCount(); i++) {
            ParseTree each = ctx.getChild(i);
            if (each instanceof ParserRuleContext) {
                SelectSubqueryContext result = findCreateTableSelectSubquery((ParserRuleContext) each);
                if (null != result) {
                    return result;
                }
            }
        }
        return null;
    }
    
    private boolean isCreateTableAsSelectWithColumnNames(final Collection<CreateDefinitionSegment> createDefinitions) {
        return !createDefinitions.isEmpty()
                && createDefinitions.stream().allMatch(each -> each instanceof ColumnDefinitionSegment && isColumnName((ColumnDefinitionSegment) each));
    }
    
    private boolean isColumnName(final ColumnDefinitionSegment columnDefinition) {
        return null == columnDefinition.getDataType() && !columnDefinition.isPrimaryKey() && !columnDefinition.isNotNull()
                && columnDefinition.getReferencedTables().isEmpty() && !columnDefinition.isRef();
    }
    
    /**
     * 访问 {@code CreateType} 语法节点。本方法内可定位到 {@code OracleCreateSubTypeStatement} 的构造表达式.
     */
    @Override
    public ASTNode visitCreateType(final CreateTypeContext ctx) {
        boolean isReplace = null != ctx.REPLACE();
        boolean isEditionable = null == ctx.NONEDITIONABLE();
        TypeSegment typeSegment = (TypeSegment) visit(ctx.plsqlTypeSource().typeName());
        if (null != ctx.plsqlTypeSource().objectSubTypeDef()) {
            ObjectSubTypeDefContext objectSubTypeDefContext = ctx.plsqlTypeSource().objectSubTypeDef();
            return new OracleCreateSubTypeStatement(getDatabaseType(), isReplace, isEditionable,
                    null == objectSubTypeDefContext.finalClause() || null == objectSubTypeDefContext.finalClause().NOT(),
                    null == objectSubTypeDefContext.instantiableClause() || null == objectSubTypeDefContext.instantiableClause().NOT(),
                    typeSegment,
                    objectSubTypeDefContext.dataTypeDefinition().stream().map(definition -> (TypeDefinitionSegment) visit(definition)).collect(Collectors.toList()));
        } else {
            return visitCreateTypeObjectBaseTypeDef(ctx.plsqlTypeSource().objectBaseTypeDef(), isReplace, isEditionable, typeSegment);
        }
    }
    
    /**
     * 访问 {@code CreateTypeObjectBaseTypeDef} 语法节点。本方法内可定位到 {@code OracleCreateObjectTypeStatement}、{@code OracleCreateVarrayTypeStatement} 的构造表达式.
     *
     * @param ctx 当前语法规则的解析上下文
     * @param isReplace is replace
     * @param isEditionable is editionable
     * @param typeSegment 类型片段
     * @return {@code ASTNode} 类型的结果
     */
    private ASTNode visitCreateTypeObjectBaseTypeDef(final ObjectBaseTypeDefContext ctx, final boolean isReplace, final boolean isEditionable, final TypeSegment typeSegment) {
        if (null != ctx.objectTypeDef()) {
            ObjectTypeDefContext objectTypeDefContext = ctx.objectTypeDef();
            return new OracleCreateObjectTypeStatement(getDatabaseType(), isReplace, isEditionable, null == objectTypeDefContext.finalClause() || null == objectTypeDefContext.finalClause().NOT(),
                    null == objectTypeDefContext.instantiableClause() || null == objectTypeDefContext.instantiableClause().NOT(),
                    null == objectTypeDefContext.persistableClause() || null == objectTypeDefContext.persistableClause().NOT(),
                    typeSegment, objectTypeDefContext.dataTypeDefinition().stream().map(definition -> (TypeDefinitionSegment) visit(definition)).collect(Collectors.toList()));
        } else if (null != ctx.varrayTypeSpec()) {
            VarrayTypeSpecContext varrayTypeSpecContext = ctx.varrayTypeSpec();
            return new OracleCreateVarrayTypeStatement(getDatabaseType(), isReplace, isEditionable,
                    null == varrayTypeSpecContext.INTEGER_() ? -1 : Integer.parseInt(varrayTypeSpecContext.INTEGER_().getText().trim()),
                    null != varrayTypeSpecContext.typeSpec().NULL(),
                    null == varrayTypeSpecContext.typeSpec().persistableClause() || null == varrayTypeSpecContext.typeSpec().persistableClause().NOT(),
                    typeSegment,
                    (DataTypeSegment) visit(varrayTypeSpecContext.typeSpec().dataType()));
        } else {
            NestedTableTypeSpecContext nestedTableTypeSpecContext = ctx.nestedTableTypeSpec();
            return new OracleCreateNestedTableTypeStatement(getDatabaseType(), isReplace, isEditionable,
                    null != nestedTableTypeSpecContext.typeSpec().NULL(),
                    null == nestedTableTypeSpecContext.typeSpec().persistableClause() || null == nestedTableTypeSpecContext.typeSpec().persistableClause().NOT(),
                    typeSegment,
                    (DataTypeSegment) visit(nestedTableTypeSpecContext.typeSpec().dataType()));
        }
    }
    
    /**
     * 访问 {@code DataTypeDefinition} 语法节点，构造 {@code TypeDefinitionSegment}.
     */
    @Override
    public ASTNode visitDataTypeDefinition(final DataTypeDefinitionContext ctx) {
        return new TypeDefinitionSegment(ctx.getStart().getStartIndex(), ctx.getStop().getStopIndex(), ctx.name().getText(), (DataTypeSegment) visit(ctx.dataType()));
    }
    
    /**
     * 访问 {@code CreateDefinitionClause} 语法节点。本方法内可定位到 {@code CollectionValue} 的构造表达式.
     */
    @SuppressWarnings("unchecked")
    @Override
    public ASTNode visitCreateDefinitionClause(final CreateDefinitionClauseContext ctx) {
        CollectionValue<CreateDefinitionSegment> result = new CollectionValue<>();
        if (null != ctx.createRelationalTableClause()) {
            result.combine((CollectionValue<CreateDefinitionSegment>) visit(ctx.createRelationalTableClause()));
        }
        return result;
    }
    
    /**
     * 访问 {@code CreateRelationalTableClause} 语法节点。本方法内可定位到 {@code CollectionValue} 的构造表达式.
     */
    @Override
    public ASTNode visitCreateRelationalTableClause(final CreateRelationalTableClauseContext ctx) {
        CollectionValue<CreateDefinitionSegment> result = new CollectionValue<>();
        if (null == ctx.relationalProperties()) {
            return result;
        }
        for (RelationalPropertyContext each : ctx.relationalProperties().relationalProperty()) {
            if (null != each.columnDefinition()) {
                result.getValue().add((ColumnDefinitionSegment) visit(each.columnDefinition()));
            }
            if (null != each.virtualColumnDefinition()) {
                result.getValue().add((ColumnDefinitionSegment) visit(each.virtualColumnDefinition()));
            }
            if (null != each.outOfLineConstraint()) {
                result.getValue().add((ConstraintDefinitionSegment) visit(each.outOfLineConstraint()));
            }
            if (null != each.outOfLineRefConstraint()) {
                result.getValue().add((ConstraintDefinitionSegment) visit(each.outOfLineRefConstraint()));
            }
        }
        return result;
    }
    
    /**
     * 访问 {@code ColumnDefinition} 语法节点。本方法内可定位到 {@code ColumnDefinitionSegment} 的构造表达式.
     */
    @Override
    public ASTNode visitColumnDefinition(final ColumnDefinitionContext ctx) {
        ColumnSegment column = (ColumnSegment) visit(ctx.columnName());
        DataTypeSegment dataType = null == ctx.dataType() ? null : (DataTypeSegment) visit(ctx.dataType());
        boolean isPrimaryKey = ctx.inlineConstraint().stream().anyMatch(each -> null != each.primaryKey());
        boolean isNotNull = ctx.inlineConstraint().stream().anyMatch(each -> null != each.NOT() && null != each.NULL());
        ColumnDefinitionSegment result = new ColumnDefinitionSegment(ctx.getStart().getStartIndex(), ctx.getStop().getStopIndex(), column, dataType, isPrimaryKey, isNotNull, getText(ctx));
        result.setAutoIncrement(null != ctx.identityClause());
        if (null != ctx.REF() && null != ctx.dataType()) {
            result.setRef(true);
        }
        for (InlineConstraintContext each : ctx.inlineConstraint()) {
            if (null != each.referencesClause()) {
                result.getReferencedTables().add((SimpleTableSegment) visit(each.referencesClause().tableName()));
            }
        }
        if (null != ctx.inlineRefConstraint()) {
            result.getReferencedTables().add((SimpleTableSegment) visit(ctx.inlineRefConstraint().tableName()));
        }
        return result;
    }
    
    /**
     * 取得文本.
     *
     * @param ctx 当前语法规则的解析上下文
     * @return 文本
     */
    private String getText(final ParserRuleContext ctx) {
        return ctx.start.getInputStream().getText(new Interval(ctx.start.getStartIndex(), ctx.stop.getStopIndex()));
    }
    
    /**
     * 访问 {@code VirtualColumnDefinition} 语法节点。本方法内可定位到 {@code ColumnDefinitionSegment} 的构造表达式.
     */
    @Override
    public ASTNode visitVirtualColumnDefinition(final VirtualColumnDefinitionContext ctx) {
        ColumnSegment column = (ColumnSegment) visit(ctx.columnName());
        DataTypeSegment dataType = null == ctx.dataType() ? null : (DataTypeSegment) visit(ctx.dataType());
        boolean isPrimaryKey = ctx.inlineConstraint().stream().anyMatch(each -> null != each.primaryKey());
        boolean isNotNull = ctx.inlineConstraint().stream().anyMatch(each -> null != each.NOT() && null != each.NULL());
        return new ColumnDefinitionSegment(ctx.getStart().getStartIndex(), ctx.getStop().getStopIndex(), column, dataType, isPrimaryKey, isNotNull, getText(ctx));
    }
    
    /**
     * 访问 {@code OutOfLineConstraint} 语法节点。本方法内可定位到 {@code ConstraintDefinitionSegment} 的构造表达式.
     */
    @SuppressWarnings("unchecked")
    @Override
    public ASTNode visitOutOfLineConstraint(final OutOfLineConstraintContext ctx) {
        ConstraintDefinitionSegment result = new ConstraintDefinitionSegment(ctx.getStart().getStartIndex(), ctx.getStop().getStopIndex());
        if (null != ctx.constraintName()) {
            result.setConstraintName((ConstraintSegment) visit(ctx.constraintName()));
        }
        if (null != ctx.primaryKey()) {
            result.getPrimaryKeyColumns().addAll(((CollectionValue<ColumnSegment>) visit(ctx.columnNames())).getValue());
        }
        if (null != ctx.UNIQUE()) {
            result.getIndexColumns().addAll(((CollectionValue<ColumnSegment>) visit(ctx.columnNames())).getValue());
        }
        if (null != ctx.referencesClause()) {
            result.setReferencedTable((SimpleTableSegment) visit(ctx.referencesClause().tableName()));
        }
        return result;
    }
    
    /**
     * 访问 {@code OutOfLineRefConstraint} 语法节点。本方法内可定位到 {@code ConstraintDefinitionSegment} 的构造表达式.
     */
    @Override
    public ASTNode visitOutOfLineRefConstraint(final OutOfLineRefConstraintContext ctx) {
        ConstraintDefinitionSegment result = new ConstraintDefinitionSegment(ctx.getStart().getStartIndex(), ctx.getStop().getStopIndex());
        if (null != ctx.constraintName()) {
            result.setConstraintName((ConstraintSegment) visit(ctx.constraintName()));
        }
        if (null != ctx.referencesClause()) {
            result.setReferencedTable((SimpleTableSegment) visit(ctx.referencesClause().tableName()));
        }
        return result;
    }
    
    /**
     * 访问 {@code AlterTable} 语法节点，返回 {@code ASTNode} 供上层访问器组合.
     */
    @SuppressWarnings("unchecked")
    @Override
    public ASTNode visitAlterTable(final AlterTableContext ctx) {
        AlterTableStatement.AlterTableStatementBuilder result = AlterTableStatement.builder().databaseType(getDatabaseType()).table((SimpleTableSegment) visit(ctx.tableName()));
        if (null != ctx.alterDefinitionClause()) {
            for (AlterDefinitionSegment each : ((CollectionValue<AlterDefinitionSegment>) visit(ctx.alterDefinitionClause())).getValue()) {
                if (each instanceof AddColumnDefinitionSegment) {
                    result.addColumnDefinition((AddColumnDefinitionSegment) each);
                } else if (each instanceof ModifyColumnDefinitionSegment) {
                    result.modifyColumnDefinition((ModifyColumnDefinitionSegment) each);
                } else if (each instanceof DropColumnDefinitionSegment) {
                    result.dropColumnDefinition((DropColumnDefinitionSegment) each);
                } else if (each instanceof AddConstraintDefinitionSegment) {
                    result.addConstraintDefinition((AddConstraintDefinitionSegment) each);
                } else if (each instanceof ModifyConstraintDefinitionSegment) {
                    result.modifyConstraintDefinition((ModifyConstraintDefinitionSegment) each);
                } else if (each instanceof DropConstraintDefinitionSegment) {
                    result.dropConstraintDefinition((DropConstraintDefinitionSegment) each);
                } else if (each instanceof ModifyCollectionRetrievalSegment) {
                    result.modifyCollectionRetrieval((ModifyCollectionRetrievalSegment) each);
                } else if (each instanceof ExchangePartitionDefinitionSegment) {
                    result.exchangePartitionDefinition((ExchangePartitionDefinitionSegment) each);
                }
            }
        }
        return result.build();
    }
    
    /**
     * 访问 {@code AlterTablespace} 语法节点。本方法内可定位到 {@code AlterTablespaceStatement}、{@code TablespaceSegment} 的构造表达式.
     */
    @Override
    public ASTNode visitAlterTablespace(final AlterTablespaceContext ctx) {
        return new AlterTablespaceStatement(getDatabaseType(),
                null == ctx.tablespaceName() ? null
                        : new TablespaceSegment(
                                ctx.tablespaceName().getStart().getStartIndex(), ctx.tablespaceName().getStop().getStopIndex(), (IdentifierValue) visit(ctx.tablespaceName())),
                null == ctx.newTablespaceName() ? null
                        : new TablespaceSegment(
                                ctx.newTablespaceName().getStart().getStartIndex(), ctx.newTablespaceName().getStop().getStopIndex(), (IdentifierValue) visit(ctx.newTablespaceName())));
    }
    
    /**
     * 访问 {@code AlterDefinitionClause} 语法节点。本方法内可定位到 {@code CollectionValue} 的构造表达式.
     */
    @SuppressWarnings("unchecked")
    @Override
    public ASTNode visitAlterDefinitionClause(final AlterDefinitionClauseContext ctx) {
        CollectionValue<AlterDefinitionSegment> result = new CollectionValue<>();
        if (null != ctx.columnClauses()) {
            result.getValue().addAll(((CollectionValue<AddColumnDefinitionSegment>) visit(ctx.columnClauses())).getValue());
        }
        if (null != ctx.constraintClauses()) {
            result.getValue().addAll(((CollectionValue<AddColumnDefinitionSegment>) visit(ctx.constraintClauses())).getValue());
        }
        if (null != ctx.alterTablePartitioning() && null != ctx.alterTablePartitioning().exchangePartitionTable()) {
            result.getValue().add((AlterDefinitionSegment) visit(ctx.alterTablePartitioning().exchangePartitionTable()));
        }
        // TODO More alter definition parse
        return result;
    }
    
    /**
     * 访问 {@code ExchangePartitionTable} 语法节点。本方法内可定位到 {@code ExchangePartitionDefinitionSegment} 的构造表达式.
     */
    @Override
    public ASTNode visitExchangePartitionTable(final ExchangePartitionTableContext ctx) {
        PartitionSegment partition = null;
        if (null != ctx.partitionExtendedName() && null != ctx.partitionExtendedName().partitionName()) {
            partition = (PartitionSegment) visit(ctx.partitionExtendedName());
        }
        return new ExchangePartitionDefinitionSegment(ctx.getStart().getStartIndex(), ctx.getStop().getStopIndex(), partition, (SimpleTableSegment) visit(ctx.tableName()));
    }
    
    /**
     * 访问 {@code PartitionExtendedName} 语法节点，构造 {@code PartitionSegment}.
     */
    @Override
    public ASTNode visitPartitionExtendedName(final PartitionExtendedNameContext ctx) {
        return new PartitionSegment(ctx.partitionName().getStart().getStartIndex(), ctx.partitionName().getStop().getStopIndex(), (IdentifierValue) visit(ctx.partitionName()));
    }
    
    /**
     * 访问 {@code ColumnClauses} 语法节点。本方法内可定位到 {@code CollectionValue} 的构造表达式.
     */
    @SuppressWarnings("unchecked")
    @Override
    public ASTNode visitColumnClauses(final ColumnClausesContext ctx) {
        CollectionValue<AlterDefinitionSegment> result = new CollectionValue<>();
        for (OperateColumnClauseContext each : ctx.operateColumnClause()) {
            if (null != each.addColumnSpecification()) {
                result.getValue().addAll(((CollectionValue<AddColumnDefinitionSegment>) visit(each.addColumnSpecification())).getValue());
            }
            if (null != each.modifyColumnSpecification()) {
                result.getValue().add((ModifyColumnDefinitionSegment) visit(each.modifyColumnSpecification()));
            }
            if (null != each.dropColumnClause() && null == each.dropColumnClause().dropUnusedColumnsClause()) {
                result.getValue().add((DropColumnDefinitionSegment) visit(each.dropColumnClause()));
            }
        }
        if (null != ctx.modifyCollectionRetrieval()) {
            result.getValue().add((ModifyCollectionRetrievalSegment) visit(ctx.modifyCollectionRetrieval()));
        }
        return result;
    }
    
    /**
     * 访问 {@code ConstraintClauses} 语法节点。本方法内可定位到 {@code CollectionValue} 的构造表达式.
     */
    @SuppressWarnings("unchecked")
    @Override
    public ASTNode visitConstraintClauses(final ConstraintClausesContext ctx) {
        // TODO Support rename constraint
        CollectionValue<AlterDefinitionSegment> result = new CollectionValue<>();
        if (null != ctx.addConstraintSpecification()) {
            result.combine((CollectionValue<AlterDefinitionSegment>) visit(ctx.addConstraintSpecification()));
        }
        if (null != ctx.modifyConstraintClause()) {
            result.getValue().add((AlterDefinitionSegment) visit(ctx.modifyConstraintClause()));
        }
        for (DropConstraintClauseContext each : ctx.dropConstraintClause()) {
            if (null != each.constraintName()) {
                result.getValue().add((AlterDefinitionSegment) visit(each));
            }
        }
        return result;
    }
    
    /**
     * 访问 {@code ModifyCollectionRetrieval} 语法节点，构造 {@code ModifyCollectionRetrievalSegment}.
     */
    @Override
    public ASTNode visitModifyCollectionRetrieval(final ModifyCollectionRetrievalContext ctx) {
        return new ModifyCollectionRetrievalSegment(ctx.getStart().getStartIndex(), ctx.getStop().getStopIndex(), (SimpleTableSegment) visit(ctx.tableName()));
    }
    
    /**
     * 访问 {@code AddColumnSpecification} 语法节点。本方法内可定位到 {@code CollectionValue}、{@code AddColumnDefinitionSegment} 的构造表达式.
     */
    @Override
    public ASTNode visitAddColumnSpecification(final AddColumnSpecificationContext ctx) {
        CollectionValue<AddColumnDefinitionSegment> result = new CollectionValue<>();
        for (ColumnOrVirtualDefinitionContext each : ctx.columnOrVirtualDefinitions().columnOrVirtualDefinition()) {
            if (null != each.columnDefinition()) {
                AddColumnDefinitionSegment addColumnDefinition = new AddColumnDefinitionSegment(
                        each.columnDefinition().getStart().getStartIndex(), each.columnDefinition().getStop().getStopIndex(),
                        Collections.singletonList((ColumnDefinitionSegment) visit(each.columnDefinition())));
                result.getValue().add(addColumnDefinition);
            }
        }
        return result;
    }
    
    /**
     * 访问 {@code ModifyColumnSpecification} 语法节点。本方法内可定位到 {@code ModifyColumnDefinitionSegment} 的构造表达式.
     */
    @Override
    public ASTNode visitModifyColumnSpecification(final ModifyColumnSpecificationContext ctx) {
        // TODO handle no columnDefinition and multiple columnDefinitions
        ColumnDefinitionSegment columnDefinition = null;
        for (ModifyColPropertiesContext each : ctx.modifyColProperties()) {
            columnDefinition = (ColumnDefinitionSegment) visit(each);
        }
        return new ModifyColumnDefinitionSegment(ctx.getStart().getStartIndex(), ctx.getStop().getStopIndex(), columnDefinition);
    }
    
    /**
     * 访问 {@code DropColumnClause} 语法节点。本方法内可定位到 {@code DropColumnDefinitionSegment} 的构造表达式.
     */
    @Override
    public ASTNode visitDropColumnClause(final DropColumnClauseContext ctx) {
        if (null != ctx.dropColumnSpecification()) {
            return visit(ctx.dropColumnSpecification());
        }
        Collection<ColumnSegment> columns = new LinkedList<>();
        if (null != ctx.columnOrColumnList().columnName()) {
            columns.add((ColumnSegment) visit(ctx.columnOrColumnList().columnName()));
        } else {
            for (ColumnNameContext each : ctx.columnOrColumnList().columnNames().columnName()) {
                columns.add((ColumnSegment) visit(each));
            }
        }
        return new DropColumnDefinitionSegment(ctx.getStart().getStartIndex(), ctx.getStop().getStopIndex(), columns);
    }
    
    /**
     * 访问 {@code ModifyColProperties} 语法节点。本方法内可定位到 {@code ColumnDefinitionSegment} 的构造表达式.
     */
    @Override
    public ASTNode visitModifyColProperties(final ModifyColPropertiesContext ctx) {
        ColumnSegment column = (ColumnSegment) visit(ctx.columnName());
        DataTypeSegment dataType = null == ctx.dataType() ? null : (DataTypeSegment) visit(ctx.dataType());
        // TODO visit pk and reference table
        return new ColumnDefinitionSegment(ctx.getStart().getStartIndex(), ctx.getStop().getStopIndex(), column, dataType, false, false, getText(ctx));
    }
    
    /**
     * 访问 {@code DropColumnSpecification} 语法节点。本方法内可定位到 {@code DropColumnDefinitionSegment} 的构造表达式.
     */
    @Override
    public ASTNode visitDropColumnSpecification(final DropColumnSpecificationContext ctx) {
        Collection<ColumnSegment> columns = new LinkedList<>();
        if (null != ctx.columnOrColumnList().columnName()) {
            columns.add((ColumnSegment) visit(ctx.columnOrColumnList().columnName()));
        } else {
            for (ColumnNameContext each : ctx.columnOrColumnList().columnNames().columnName()) {
                columns.add((ColumnSegment) visit(each));
            }
        }
        return new DropColumnDefinitionSegment(ctx.getStart().getStartIndex(), ctx.getStop().getStopIndex(), columns);
    }
    
    /**
     * 访问 {@code AddConstraintSpecification} 语法节点。本方法内可定位到 {@code CollectionValue}、{@code AddConstraintDefinitionSegment} 的构造表达式.
     */
    @Override
    public ASTNode visitAddConstraintSpecification(final AddConstraintSpecificationContext ctx) {
        CollectionValue<AddConstraintDefinitionSegment> result = new CollectionValue<>();
        for (OutOfLineConstraintContext each : ctx.outOfLineConstraint()) {
            result.getValue().add(new AddConstraintDefinitionSegment(each.getStart().getStartIndex(), each.getStop().getStopIndex(), (ConstraintDefinitionSegment) visit(each)));
        }
        if (null != ctx.outOfLineRefConstraint()) {
            result.getValue().add(new AddConstraintDefinitionSegment(ctx.outOfLineRefConstraint().getStart().getStartIndex(), ctx.outOfLineRefConstraint().getStop().getStopIndex(),
                    (ConstraintDefinitionSegment) visit(ctx.outOfLineRefConstraint())));
        }
        return result;
    }
    
    /**
     * 访问 {@code ModifyConstraintClause} 语法节点。本方法内可定位到 {@code ModifyConstraintDefinitionSegment} 的构造表达式.
     */
    @Override
    public ASTNode visitModifyConstraintClause(final ModifyConstraintClauseContext ctx) {
        if (null != ctx.constraintOption().constraintWithName()) {
            return new ModifyConstraintDefinitionSegment(ctx.getStart().getStartIndex(), ctx.getStop().getStopIndex(),
                    (ConstraintSegment) visit(ctx.constraintOption().constraintWithName().constraintName()));
        } else {
            return new ModifyConstraintDefinitionSegment(ctx.getStart().getStartIndex(), ctx.getStop().getStopIndex(), null);
        }
    }
    
    /**
     * 访问 {@code DropConstraintClause} 语法节点，构造 {@code DropConstraintDefinitionSegment}.
     */
    @Override
    public ASTNode visitDropConstraintClause(final DropConstraintClauseContext ctx) {
        return new DropConstraintDefinitionSegment(ctx.getStart().getStartIndex(), ctx.getStop().getStopIndex(), (ConstraintSegment) visit(ctx.constraintName()));
    }
    
    /**
     * 访问 {@code DropContext} 语法节点，构造 {@code OracleDropContextStatement}.
     */
    @Override
    public ASTNode visitDropContext(final DropContextContext ctx) {
        return new OracleDropContextStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code DropTable} 语法节点，构造 {@code DropTableStatement}.
     */
    @Override
    public ASTNode visitDropTable(final DropTableContext ctx) {
        return new DropTableStatement(getDatabaseType(), Collections.singleton((SimpleTableSegment) visit(ctx.tableName())), false, false);
    }
    
    /**
     * 访问 {@code DropDatabaseLink} 语法节点，构造 {@code OracleDropDatabaseLinkStatement}.
     */
    @Override
    public ASTNode visitDropDatabaseLink(final DropDatabaseLinkContext ctx) {
        return new OracleDropDatabaseLinkStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code AlterDatabaseLink} 语法节点，构造 {@code OracleAlterDatabaseLinkStatement}.
     */
    @Override
    public ASTNode visitAlterDatabaseLink(final AlterDatabaseLinkContext ctx) {
        return new OracleAlterDatabaseLinkStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code AlterDatabaseDictionary} 语法节点，构造 {@code OracleAlterDatabaseDictionaryStatement}.
     */
    @Override
    public ASTNode visitAlterDatabaseDictionary(final AlterDatabaseDictionaryContext ctx) {
        return new OracleAlterDatabaseDictionaryStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code AlterView} 语法节点，构造 {@code AlterViewStatement}.
     */
    @Override
    public ASTNode visitAlterView(final AlterViewContext ctx) {
        AlterViewStatement result = new AlterViewStatement(getDatabaseType());
        result.setView((SimpleTableSegment) visit(ctx.viewName()));
        result.setConstraintDefinition((ConstraintDefinitionSegment) getAlterViewConstraintDefinition(ctx));
        return result;
    }
    
    /**
     * 处理 {@code getAlterViewConstraintDefinition} 时使用 {@link ConstraintDefinitionSegment}.
     *
     * @param ctx 当前语法规则的解析上下文
     * @return 结果
     */
    private ASTNode getAlterViewConstraintDefinition(final AlterViewContext ctx) {
        ConstraintDefinitionSegment result = null;
        if (null != ctx.outOfLineConstraint()) {
            result = (ConstraintDefinitionSegment) visit(ctx.outOfLineConstraint());
        } else if (null != ctx.constraintName()) {
            result = new ConstraintDefinitionSegment(ctx.getStart().getStartIndex(), ctx.getStop().getStopIndex());
            result.setConstraintName((ConstraintSegment) visit(ctx.constraintName()));
        }
        return result;
    }
    
    /**
     * 访问 {@code DropPackage} 语法节点，构造 {@code DropPackageStatement}.
     */
    @Override
    public ASTNode visitDropPackage(final DropPackageContext ctx) {
        DropPackageStatement result = new DropPackageStatement(getDatabaseType());
        result.setPackageName(createPackageNameSegment(ctx.packageName()));
        result.setBody(null != ctx.BODY());
        return result;
    }
    
    /**
     * 访问 {@code CreatePackage} 语法节点。本方法内可定位到 {@code RoutineBodySegment}、{@code OracleCreatePackageStatement} 的构造表达式.
     */
    @Override
    public ASTNode visitCreatePackage(final CreatePackageContext ctx) {
        PlsqlPackageBodySourceContext body = ctx.plsqlPackageBodySource();
        if (null != body) {
            body.declareItem().forEach(this::visit);
        }
        RoutineBodySegment initialization = null;
        if (null != body && null != body.packageInitialization()) {
            OracleStatementParser.PackageInitializationContext packageInitialization = body.packageInitialization();
            visitPlsqlStatementList(packageInitialization.plsqlStatements());
            for (ExceptionHandlerContext each : packageInitialization.exceptionHandler()) {
                visitPlsqlStatementList(each.plsqlStatements());
            }
            initialization = new RoutineBodySegment(packageInitialization.start.getStartIndex(), packageInitialization.stop.getStopIndex());
        }
        getSqlStatementsInPlsql().sort(Comparator.comparingInt(SQLStatementSegment::getStartIndex));
        getProcedureCallNames().sort(Comparator.comparingInt(ProcedureCallNameSegment::getStartIndex));
        getDynamicSqlStatementExpressions().sort(Comparator.comparingInt(ExpressionSegment::getStartIndex));
        getSqlStatementsInPlsql().forEach(each -> each.getSqlStatement().getVariableNames().addAll(getVariableNames()));
        PlsqlPackageSourceContext specification = ctx.plsqlPackageSource();
        PackageSegment packageName = null == specification
                ? createPackageNameSegment(body.schemaName(), body.packageName(0))
                : createPackageNameSegment(specification.schemaName(), specification.packageName(0));
        PackageSegment packageEndName = null == specification ? createPackageEndNameSegment(body.packageName()) : createPackageEndNameSegment(specification.packageName());
        TypeAttributeSegments typeAttributeSegments = extractTypeAttributeSegments(specification);
        if (null != body) {
            typeAttributeSegments.addAll(extractTypeAttributeSegments(body.declareItem()));
        }
        OracleCreatePackageStatement result = new OracleCreatePackageStatement(
                getDatabaseType(), packageName, packageEndName, null != body, null != ctx.REPLACE(),
                null == specification ? null != body.packageIfNotExists() : null != specification.packageIfNotExists(),
                getEdition(ctx), getAuthorization(specification), initialization, typeAttributeSegments.getTables());
        result.getColumns().addAll(typeAttributeSegments.getColumns());
        result.getAttributes().getAttribute(PackageTypeNamesSQLStatementAttribute.class).getPackageTypeNames().addAll(typeAttributeSegments.getPackageTypeNames());
        result.getSqlStatements().addAll(getSqlStatementsInPlsql());
        result.getProcedureCallNames().addAll(getProcedureCallNames());
        result.getPackageRoutineNames().addAll(extractPackageRoutineNames(specification, body));
        result.getDynamicSqlStatementExpressions().addAll(getDynamicSqlStatementExpressions());
        result.getCursorForLoopStatements().addAll(getCursorForLoopStatementSegments());
        return result;
    }
    
    /**
     * 上层入口见 {@link #visitCreatePackage}.
     *
     * @param specification specification
     * @param body body
     * @return 结果
     */
    private Collection<FunctionNameSegment> extractPackageRoutineNames(final PlsqlPackageSourceContext specification, final PlsqlPackageBodySourceContext body) {
        Collection<FunctionNameSegment> result = new LinkedList<>();
        if (null != specification) {
            for (PackageSpecificationItemContext each : specification.packageSpecificationItem()) {
                addPackageRoutineName(result, each.functionDeclaration());
                addPackageRoutineName(result, each.procedureDeclaration());
            }
        }
        if (null != body) {
            for (DeclareItemContext each : body.declareItem()) {
                addPackageRoutineName(result, each.functionDeclaration());
                addPackageRoutineName(result, each.procedureDeclaration());
                addPackageRoutineName(result, each.functionDefinition());
                addPackageRoutineName(result, each.procedureDefinition());
            }
        }
        return result;
    }
    
    private void addPackageRoutineName(final Collection<FunctionNameSegment> routineNames, final FunctionDeclarationContext declaration) {
        if (null != declaration) {
            routineNames.add(createFunctionNameSegment(declaration.functionHeading().functionName()));
        }
    }
    
    private void addPackageRoutineName(final Collection<FunctionNameSegment> routineNames, final ProcedureDeclarationContext declaration) {
        if (null != declaration) {
            routineNames.add(createProcedureNameSegment(null, declaration.procedureHeading().procedureName()));
        }
    }
    
    private void addPackageRoutineName(final Collection<FunctionNameSegment> routineNames, final FunctionDefinitionContext definition) {
        if (null != definition) {
            routineNames.add(createFunctionNameSegment(definition.functionHeading().functionName()));
        }
    }
    
    private void addPackageRoutineName(final Collection<FunctionNameSegment> routineNames, final ProcedureDefinitionContext definition) {
        if (null != definition) {
            addPackageRoutineName(routineNames, definition.procedureDeclaration());
        }
    }
    
    /**
     * 访问 {@code CreateTypeBody} 语法节点，构造 {@code OracleCreateTypeBodyStatement}.
     */
    @Override
    public ASTNode visitCreateTypeBody(final CreateTypeBodyContext ctx) {
        return new OracleCreateTypeBodyStatement(getDatabaseType(), ctx.plsqlTypeBodySource().typeName(0).getText());
    }
    
    private PackageSegment createPackageEndNameSegment(final List<PackageNameContext> packageNames) {
        return packageNames.size() < 2 ? null : (PackageSegment) visit(packageNames.get(packageNames.size() - 1));
    }
    
    /**
     * 处理 {@code createPackageNameSegment} 时使用 {@link OwnerSegment}.
     *
     * @param schemaName Schema 名称
     * @param packageName package name
     * @return 结果
     */
    private PackageSegment createPackageNameSegment(final SchemaNameContext schemaName, final PackageNameContext packageName) {
        PackageSegment result = (PackageSegment) visit(packageName);
        if (null != schemaName) {
            result.setOwner(new OwnerSegment(schemaName.start.getStartIndex(), schemaName.stop.getStopIndex(), (IdentifierValue) visit(schemaName.identifier())));
        }
        return result;
    }
    
    /**
     * 处理 {@code createPackageNameSegment} 时使用 {@link OwnerSegment}.
     *
     * @param packageName package name
     * @return 结果
     */
    private PackageSegment createPackageNameSegment(final PackageNameContext packageName) {
        PackageSegment result = (PackageSegment) visit(packageName);
        if (null != packageName.owner()) {
            result.setOwner(new OwnerSegment(packageName.owner().start.getStartIndex(), packageName.owner().stop.getStopIndex(),
                    (IdentifierValue) visit(packageName.owner().identifier())));
        }
        return result;
    }
    
    /**
     * 提取类型属性片段集合.
     *
     * @param ctx 待访问的语法树节点
     * @return {@code TypeAttributeSegments} 类型的结果
     */
    private TypeAttributeSegments extractTypeAttributeSegments(final ParseTree ctx) {
        if (null == ctx) {
            return new TypeAttributeSegments();
        }
        TypeAttributeExtractor extractor = new TypeAttributeExtractor();
        extractor.visit(ctx);
        return extractor.getResult();
    }
    
    /**
     * 提取类型属性片段集合.
     *
     * @param contexts 上下文集合
     * @return {@code TypeAttributeSegments} 类型的结果
     */
    private TypeAttributeSegments extractTypeAttributeSegments(final Collection<? extends ParseTree> contexts) {
        TypeAttributeExtractor extractor = new TypeAttributeExtractor();
        for (ParseTree each : contexts) {
            extractor.visit(each);
        }
        return extractor.getResult();
    }
    
    /**
     * 创建类型属性表.构造过程使用 {@link SimpleTableSegment}.
     *
     * @param ctx 当前语法规则的解析上下文
     * @return 结果
     */
    private SimpleTableSegment createTypeAttributeTable(final TypeNameContext ctx) {
        OwnerContext tableName = ctx.owner();
        SimpleTableSegment result = new SimpleTableSegment(new TableNameSegment(tableName.start.getStartIndex(), tableName.stop.getStopIndex(), (IdentifierValue) visit(tableName.identifier())));
        if (null != ctx.schemaName()) {
            result.setOwner(new OwnerSegment(ctx.schemaName().start.getStartIndex(), ctx.schemaName().stop.getStopIndex(), (IdentifierValue) visit(ctx.schemaName().identifier())));
        }
        return result;
    }
    
    /**
     * 创建类型属性列.构造过程使用 {@link ColumnSegment}.
     *
     * @param ctx 当前语法规则的解析上下文
     * @return 结果
     */
    private ColumnSegment createTypeAttributeColumn(final TypeNameContext ctx) {
        ColumnSegment result = new ColumnSegment(ctx.name().start.getStartIndex(), ctx.name().stop.getStopIndex(), (IdentifierValue) visit(ctx.name()));
        result.setOwner(createOwner(ctx.owner()));
        return result;
    }
    
    /**
     * 处理 {@code createRowtypeTable} 时使用 {@link SimpleTableSegment}、{@link TableNameSegment}.
     *
     * @param ctx 当前语法规则的解析上下文
     * @return 结果
     */
    private SimpleTableSegment createRowtypeTable(final ObjectNameContext ctx) {
        SimpleTableSegment result = new SimpleTableSegment(new TableNameSegment(ctx.name().start.getStartIndex(), ctx.name().stop.getStopIndex(), (IdentifierValue) visit(ctx.name())));
        if (null != ctx.owner()) {
            result.setOwner(createOwner(ctx.owner()));
        }
        return result;
    }
    
    /**
     * 处理 {@code createRowtypeTable} 时使用 {@link SimpleTableSegment}、{@link TableNameSegment}.
     *
     * @param ctx 当前语法规则的解析上下文
     * @return 结果
     */
    private SimpleTableSegment createRowtypeTable(final TypeNameContext ctx) {
        SimpleTableSegment result = new SimpleTableSegment(new TableNameSegment(ctx.name().start.getStartIndex(), ctx.name().stop.getStopIndex(), (IdentifierValue) visit(ctx.name())));
        if (null != ctx.owner()) {
            result.setOwner(createOwner(ctx.owner()));
        }
        return result;
    }
    
    /**
     * 创建 {@link OwnerSegment} 作为返回值.
     *
     * @param ctx 当前语法规则的解析上下文
     * @return {@code OwnerSegment} 类型的结果
     */
    private OwnerSegment createOwner(final OwnerContext ctx) {
        return new OwnerSegment(ctx.start.getStartIndex(), ctx.stop.getStopIndex(), (IdentifierValue) visit(ctx.identifier()));
    }
    
    /**
     * 满足 {@code null != ctx.EDITIONABLE()}时返回 {@code Edition.EDITIONABLE}.
     *
     * @param ctx 当前语法规则的解析上下文
     * @return {@code Edition} 类型的结果
     */
    private Edition getEdition(final CreatePackageContext ctx) {
        if (null != ctx.EDITIONABLE()) {
            return Edition.EDITIONABLE;
        }
        return null == ctx.NONEDITIONABLE() ? null : Edition.NONEDITIONABLE;
    }
    
    /**
     * 满足 {@code null == ctx || ctx.invokerRightsClause().isEmpty()}时返回 {@code null}.
     *
     * @param ctx 当前语法规则的解析上下文
     * @return {@code Authorization} 类型的结果
     */
    private Authorization getAuthorization(final PlsqlPackageSourceContext ctx) {
        if (null == ctx || ctx.invokerRightsClause().isEmpty()) {
            return null;
        }
        return null == ctx.invokerRightsClause(0).CURRENT_USER() ? Authorization.DEFINER : Authorization.CURRENT_USER;
    }
    
    /**
     * 访问 {@code AlterPackage} 语法节点，构造 {@code AlterPackageStatement}.
     */
    @Override
    public ASTNode visitAlterPackage(final AlterPackageContext ctx) {
        AlterPackageStatement result = new AlterPackageStatement(getDatabaseType());
        result.setPackageName(createPackageNameSegment(ctx.packageName()));
        return result;
    }
    
    /**
     * 访问 {@code CreateSynonym} 语法节点，构造 {@code CreateSynonymStatement}.
     */
    @Override
    public ASTNode visitCreateSynonym(final CreateSynonymContext ctx) {
        return new CreateSynonymStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code CreateSchema} 语法节点，构造 {@code CreateSchemaStatement}、{@code IdentifierValue}.
     */
    @Override
    public ASTNode visitCreateSchema(final CreateSchemaContext ctx) {
        CreateSchemaStatement result = new CreateSchemaStatement(getDatabaseType());
        result.setUsername(new IdentifierValue(ctx.schemaName().getText()));
        return result;
    }
    
    /**
     * 访问 {@code DropSynonym} 语法节点，构造 {@code DropSynonymStatement}.
     */
    @Override
    public ASTNode visitDropSynonym(final DropSynonymContext ctx) {
        return new DropSynonymStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code CreateDirectory} 语法节点，构造 {@code CreateDirectoryStatement}.
     */
    @Override
    public ASTNode visitCreateDirectory(final CreateDirectoryContext ctx) {
        return new CreateDirectoryStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code DropView} 语法节点，构造 {@code DropViewStatement}.
     */
    @Override
    public ASTNode visitDropView(final DropViewContext ctx) {
        return new DropViewStatement(getDatabaseType(), Collections.singleton((SimpleTableSegment) visit(ctx.viewName())), false);
    }
    
    /**
     * 访问 {@code CreateEdition} 语法节点，构造 {@code OracleCreateEditionStatement}.
     */
    @Override
    public ASTNode visitCreateEdition(final CreateEditionContext ctx) {
        return new OracleCreateEditionStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code DropTrigger} 语法节点，构造 {@code DropTriggerStatement}.
     */
    @Override
    public ASTNode visitDropTrigger(final DropTriggerContext ctx) {
        DropTriggerStatement result = new DropTriggerStatement(getDatabaseType());
        result.setTriggerName(createTriggerNameSegment(ctx.triggerName()));
        return result;
    }
    
    /**
     * 访问 {@code CreateTrigger} 语法节点。本方法内可定位到 {@code CreateTriggerStatement} 的构造表达式.
     */
    @Override
    public ASTNode visitCreateTrigger(final CreateTriggerContext ctx) {
        visit(ctx.plsqlTriggerSource());
        addTriggerBodyEndName(ctx.plsqlTriggerSource());
        getSqlStatementsInPlsql().sort(Comparator.comparingInt(SQLStatementSegment::getStartIndex));
        getProcedureCallNames().sort(Comparator.comparingInt(ProcedureCallNameSegment::getStartIndex));
        getDynamicSqlStatementExpressions().sort(Comparator.comparingInt(ExpressionSegment::getStartIndex));
        getSqlStatementsInPlsql().forEach(each -> each.getSqlStatement().getVariableNames().addAll(getVariableNames()));
        CreateTriggerStatement result = new CreateTriggerStatement(getDatabaseType());
        result.setTriggerName(visitTriggerName(ctx.plsqlTriggerSource()));
        setTriggerTarget(result, ctx.plsqlTriggerSource());
        TypeAttributeSegments typeAttributeSegments = extractTypeAttributeSegments(ctx.plsqlTriggerSource());
        result.getTables().addAll(typeAttributeSegments.getTables());
        result.getColumns().addAll(typeAttributeSegments.getColumns());
        result.getAttributes().getAttribute(PackageTypeNamesSQLStatementAttribute.class).getPackageTypeNames().addAll(typeAttributeSegments.getPackageTypeNames());
        result.getTriggerPseudoColumns().addAll(extractTriggerPseudoColumns(ctx.plsqlTriggerSource()));
        result.setDisableClauseStartIndex(findDisableClauseStartIndex(ctx.plsqlTriggerSource()));
        result.getSqlStatements().addAll(getSqlStatementsInPlsql());
        result.getProcedureCallNames().addAll(getProcedureCallNames());
        result.getTriggerBodyEndNameSegments().addAll(getProcedureBodyEndNameSegments());
        result.getDynamicSqlStatementExpressions().addAll(getDynamicSqlStatementExpressions());
        result.getCursorForLoopStatements().addAll(getCursorForLoopStatementSegments());
        return result;
    }
    
    /**
     * 上层入口见 {@link #visitCreateTrigger}.
     *
     * @param statement 语句
     * @param ctx 当前语法规则的解析上下文
     */
    private void setTriggerTarget(final CreateTriggerStatement statement, final PlsqlTriggerSourceContext ctx) {
        if (null != ctx.systemTrigger()) {
            if (null != ctx.systemTrigger().tableName()) {
                statement.setTable((SimpleTableSegment) visit(ctx.systemTrigger().tableName()));
            }
            return;
        }
        DmlEventClauseContext event = null == ctx.simpleDmlTrigger() ? ctx.compoundDmlTrigger().dmlEventClause() : ctx.simpleDmlTrigger().dmlEventClause();
        statement.setTable((SimpleTableSegment) visit(event.viewName()));
        event.dmlEventElement().stream().filter(each -> null != each.UPDATE()).flatMap(each -> each.columnName().stream())
                .forEach(each -> statement.getUpdateColumns().add((ColumnSegment) visit(each)));
    }
    
    /**
     * 为 {@link #visitCreateTrigger} 计算所需结果，返回路径使用 {@code extractor.getResult()}.
     *
     * @param ctx 当前语法规则的解析上下文
     * @return 结果集合，元素类型为 {@code ColumnSegment}
     */
    private Collection<ColumnSegment> extractTriggerPseudoColumns(final PlsqlTriggerSourceContext ctx) {
        TriggerPseudoColumnExtractor extractor = new TriggerPseudoColumnExtractor();
        extractor.visit(ctx);
        return extractor.getResult();
    }
    
    /**
     * 处理 {@code findDisableClauseStartIndex}，将结果作为 {@code int} 交还调用方.
     *
     * @param ctx 当前语法规则的解析上下文
     * @return {@code int} 类型的结果
     */
    private int findDisableClauseStartIndex(final PlsqlTriggerSourceContext ctx) {
        if (null != ctx.simpleDmlTrigger()) {
            return findDisableClauseStartIndex(ctx.simpleDmlTrigger());
        }
        return null == ctx.compoundDmlTrigger() ? -1 : findDisableClauseStartIndex(ctx.compoundDmlTrigger());
    }
    
    /**
     * 处理 {@code findDisableClauseStartIndex}，将结果作为 {@code int} 交还调用方.
     *
     * @param ctx 当前语法规则的解析上下文
     * @return {@code int} 类型的结果
     */
    private int findDisableClauseStartIndex(final SimpleDmlTriggerContext ctx) {
        if (null != ctx.ENABLE() || null != ctx.DISABLE()) {
            return -1;
        }
        TriggerWhenClauseContext triggerWhenClause = ctx.triggerWhenClause();
        return null == triggerWhenClause ? ctx.triggerBody().start.getStartIndex() : triggerWhenClause.start.getStartIndex();
    }
    
    /**
     * 处理 {@code findDisableClauseStartIndex}，将结果作为 {@code int} 交还调用方.
     *
     * @param ctx 当前语法规则的解析上下文
     * @return {@code int} 类型的结果
     */
    private int findDisableClauseStartIndex(final CompoundDmlTriggerContext ctx) {
        if (null != ctx.ENABLE() || null != ctx.DISABLE()) {
            return -1;
        }
        TriggerWhenClauseContext triggerWhenClause = ctx.triggerWhenClause();
        return null == triggerWhenClause ? ctx.compoundTriggerBlock().start.getStartIndex() : triggerWhenClause.start.getStartIndex();
    }
    
    /**
     * 满足 {@code null == triggerBody.plsqlBlock()}时提前结束本次处理.
     *
     * @param ctx 当前语法规则的解析上下文
     */
    private void addTriggerBodyEndName(final PlsqlTriggerSourceContext ctx) {
        if (null != ctx.compoundDmlTrigger()) {
            TriggerNameContext triggerName = ctx.compoundDmlTrigger().compoundTriggerBlock().triggerName();
            if (null != triggerName) {
                getProcedureBodyEndNameSegments().add(new ProcedureBodyEndNameSegment(triggerName.name().start.getStartIndex(), triggerName.name().stop.getStopIndex(),
                        new IdentifierValue(triggerName.name().getText())));
            }
            return;
        }
        TriggerBodyContext triggerBody = null == ctx.simpleDmlTrigger() ? ctx.systemTrigger().triggerBody() : ctx.simpleDmlTrigger().triggerBody();
        if (null == triggerBody.plsqlBlock()) {
            return;
        }
        BodyContext body = triggerBody.plsqlBlock().body();
        if (null != body.identifier()) {
            getProcedureBodyEndNameSegments().add(new ProcedureBodyEndNameSegment(body.identifier().getStart().getStartIndex(), body.identifier().getStop().getStopIndex(),
                    new IdentifierValue(body.identifier().getText())));
        }
    }
    
    /**
     * 访问 {@code TriggerName} 语法节点。本方法内可定位到 {@code FunctionNameSegment} 的构造表达式.
     *
     * @param ctx 当前语法规则的解析上下文
     * @return 结果
     */
    private FunctionNameSegment visitTriggerName(final PlsqlTriggerSourceContext ctx) {
        TriggerNameContext triggerNameContext = ctx.triggerName();
        IdentifierValue triggerName = (IdentifierValue) visit(triggerNameContext.name().identifier());
        OwnerSegment owner = getTriggerOwner(ctx, triggerNameContext);
        if (null == owner) {
            return new FunctionNameSegment(triggerNameContext.start.getStartIndex(), triggerNameContext.stop.getStopIndex(), triggerName);
        }
        FunctionNameSegment result = new FunctionNameSegment(owner.getStartIndex(), triggerNameContext.stop.getStopIndex(), triggerName);
        result.setOwner(owner);
        return result;
    }
    
    /**
     * 处理 {@code createTriggerNameSegment} 时使用 {@link FunctionNameSegment}、{@link OwnerSegment}.
     *
     * @param ctx 当前语法规则的解析上下文
     * @return 结果
     */
    private FunctionNameSegment createTriggerNameSegment(final TriggerNameContext ctx) {
        IdentifierValue triggerName = (IdentifierValue) visit(ctx.name().identifier());
        if (null == ctx.owner()) {
            return new FunctionNameSegment(ctx.name().start.getStartIndex(), ctx.name().stop.getStopIndex(), triggerName);
        }
        OwnerSegment owner = new OwnerSegment(ctx.owner().start.getStartIndex(), ctx.owner().stop.getStopIndex(), (IdentifierValue) visit(ctx.owner().identifier()));
        FunctionNameSegment result = new FunctionNameSegment(ctx.owner().start.getStartIndex(), ctx.name().stop.getStopIndex(), triggerName);
        result.setOwner(owner);
        return result;
    }
    
    /**
     * 处理 {@code getTriggerOwner} 时使用 {@link OwnerSegment}.
     *
     * @param ctx 当前语法规则的解析上下文
     * @param triggerNameContext trigger name context
     * @return {@code OwnerSegment} 类型的结果
     */
    private OwnerSegment getTriggerOwner(final PlsqlTriggerSourceContext ctx, final TriggerNameContext triggerNameContext) {
        if (null != ctx.schemaName()) {
            return new OwnerSegment(ctx.schemaName().start.getStartIndex(), ctx.schemaName().stop.getStopIndex(), (IdentifierValue) visit(ctx.schemaName().identifier()));
        }
        return null == triggerNameContext.owner()
                ? null
                : new OwnerSegment(triggerNameContext.owner().start.getStartIndex(), triggerNameContext.owner().stop.getStopIndex(),
                        (IdentifierValue) visit(triggerNameContext.owner().identifier()));
    }
    
    /**
     * 访问 {@code AlterTrigger} 语法节点，构造 {@code AlterTriggerStatement}.
     */
    @Override
    public ASTNode visitAlterTrigger(final AlterTriggerContext ctx) {
        AlterTriggerStatement result = new AlterTriggerStatement(getDatabaseType());
        result.setTriggerName(createTriggerNameSegment(ctx.triggerName()));
        return result;
    }
    
    /**
     * 访问 {@code TruncateTable} 语法节点，构造 {@code TruncateStatement}.
     */
    @Override
    public ASTNode visitTruncateTable(final TruncateTableContext ctx) {
        return new TruncateStatement(getDatabaseType(), Collections.singleton((SimpleTableSegment) visit(ctx.tableName())), Collections.emptyList());
    }
    
    /**
     * 访问 {@code CreateIndex} 语法节点，返回 {@code ASTNode} 供上层访问器组合.
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    @Override
    public ASTNode visitCreateIndex(final CreateIndexContext ctx) {
        SimpleTableSegment table = null;
        Collection<ColumnSegment> columns = Collections.emptyList();
        String indexType = null;
        if (null != ctx.createIndexDefinitionClause().tableIndexClause()) {
            table = (SimpleTableSegment) visit(ctx.createIndexDefinitionClause().tableIndexClause().tableName());
            columns = ((CollectionValue) visit(ctx.createIndexDefinitionClause().tableIndexClause().indexExpressions())).getValue();
            if (null != ctx.createIndexDefinitionClause().tableIndexClause().indexProperties()
                    && null != ctx.createIndexDefinitionClause().tableIndexClause().indexProperties().domainIndexClause()) {
                indexType = ctx.createIndexDefinitionClause().tableIndexClause().indexProperties().domainIndexClause().indexTypeName().getText();
            }
        }
        IndexSegment index = (IndexSegment) visit(ctx.indexName());
        if (null != ctx.createIndexSpecification() && null != ctx.createIndexSpecification().UNIQUE()) {
            index.setUniqueKey(true);
        }
        return CreateIndexStatement.builder().databaseType(getDatabaseType()).table(table).columns(columns).index(index).indexType(indexType).build();
    }
    
    /**
     * 访问 {@code IndexExpressions} 语法节点。本方法内可定位到 {@code CollectionValue} 的构造表达式.
     */
    @Override
    public ASTNode visitIndexExpressions(final IndexExpressionsContext ctx) {
        CollectionValue<ColumnSegment> result = new CollectionValue<>();
        for (IndexExpressionContext each : ctx.indexExpression()) {
            ASTNode astNode = visit(each);
            if (astNode instanceof ColumnSegment) {
                result.getValue().add((ColumnSegment) astNode);
            }
            if (astNode instanceof FunctionSegment) {
                ((FunctionSegment) astNode).getParameters().forEach(parameter -> {
                    if (parameter instanceof ColumnSegment) {
                        result.getValue().add((ColumnSegment) parameter);
                    }
                });
            }
        }
        return result;
    }
    
    /**
     * 访问 {@code IndexExpression} 语法节点，返回 {@code ASTNode} 供上层访问器组合.
     */
    @Override
    public ASTNode visitIndexExpression(final IndexExpressionContext ctx) {
        return null == ctx.expr() ? visit(ctx.columnName()) : visit(ctx.expr());
    }
    
    /**
     * 访问 {@code AlterIndex} 语法节点，构造 {@code AlterIndexStatement}.
     */
    @Override
    public ASTNode visitAlterIndex(final AlterIndexContext ctx) {
        return new AlterIndexStatement(getDatabaseType(), (IndexSegment) visit(ctx.indexName()), null, null);
    }
    
    /**
     * 访问 {@code DropIndex} 语法节点，返回 {@code ASTNode} 供上层访问器组合.
     */
    @Override
    public ASTNode visitDropIndex(final DropIndexContext ctx) {
        return DropIndexStatement.builder()
                .databaseType(getDatabaseType())
                .indexes(Collections.singleton((IndexSegment) visit(ctx.indexName())))
                .build();
    }
    
    /**
     * 访问 {@code AlterSynonym} 语法节点，构造 {@code AlterSynonymStatement}.
     */
    @Override
    public ASTNode visitAlterSynonym(final AlterSynonymContext ctx) {
        return new AlterSynonymStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code AlterSession} 语法节点，构造 {@code OracleAlterSessionStatement}.
     */
    @Override
    public ASTNode visitAlterSession(final AlterSessionContext ctx) {
        return new OracleAlterSessionStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code AlterDatabase} 语法节点，构造 {@code AlterDatabaseStatement}.
     */
    @Override
    public ASTNode visitAlterDatabase(final AlterDatabaseContext ctx) {
        return new AlterDatabaseStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code AlterSystem} 语法节点，构造 {@code OracleAlterSystemStatement}.
     */
    @Override
    public ASTNode visitAlterSystem(final AlterSystemContext ctx) {
        return new OracleAlterSystemStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code Analyze} 语法节点。本方法内可定位到 {@code OracleAnalyzeStatement} 的构造表达式.
     */
    @Override
    public ASTNode visitAnalyze(final AnalyzeContext ctx) {
        return new OracleAnalyzeStatement(getDatabaseType(), null == ctx.tableName() ? null : (SimpleTableSegment) visit(ctx.tableName()),
                null == ctx.indexName() ? null : (IndexSegment) visit(ctx.indexName()));
    }
    
    /**
     * 访问 {@code AssociateStatistics} 语法节点。本方法内可定位到 {@code OracleAssociateStatisticsStatement} 的构造表达式.
     */
    @Override
    public ASTNode visitAssociateStatistics(final AssociateStatisticsContext ctx) {
        OracleAssociateStatisticsStatement result = new OracleAssociateStatisticsStatement(getDatabaseType());
        if (null != ctx.columnAssociation()) {
            for (TableNameContext each : ctx.columnAssociation().tableName()) {
                result.getTables().add((SimpleTableSegment) visit(each));
            }
            for (ColumnNameContext each : ctx.columnAssociation().columnName()) {
                result.getColumns().add((ColumnSegment) visit(each));
            }
        }
        if (null != ctx.functionAssociation()) {
            for (IndexNameContext each : ctx.functionAssociation().indexName()) {
                result.getIndexes().add((IndexSegment) visit(each));
            }
            for (FunctionContext each : ctx.functionAssociation().function()) {
                result.getFunctions().add((FunctionSegment) visit(each));
            }
            for (PackageNameContext each : ctx.functionAssociation().packageName()) {
                result.getPackages().add((PackageSegment) visit(each));
            }
            for (TypeNameContext each : ctx.functionAssociation().typeName()) {
                result.getTypes().add((TypeSegment) visit(each));
            }
            for (IndexTypeNameContext each : ctx.functionAssociation().indexTypeName()) {
                result.getIndexTypes().add((IndexTypeSegment) visit(each));
            }
        }
        return result;
    }
    
    /**
     * 访问 {@code DisassociateStatistics} 语法节点。本方法内可定位到 {@code OracleDisassociateStatisticsStatement} 的构造表达式.
     */
    @Override
    public ASTNode visitDisassociateStatistics(final DisassociateStatisticsContext ctx) {
        OracleDisassociateStatisticsStatement result = new OracleDisassociateStatisticsStatement(getDatabaseType());
        if (null != ctx.tableName()) {
            for (TableNameContext each : ctx.tableName()) {
                result.getTables().add((SimpleTableSegment) visit(each));
            }
            for (ColumnNameContext each : ctx.columnName()) {
                result.getColumns().add((ColumnSegment) visit(each));
            }
        }
        if (null != ctx.indexName()) {
            for (IndexNameContext each : ctx.indexName()) {
                result.getIndexes().add((IndexSegment) visit(each));
            }
        }
        if (null != ctx.function()) {
            for (FunctionContext each : ctx.function()) {
                result.getFunctions().add((FunctionSegment) visit(each));
            }
        }
        if (null != ctx.packageName()) {
            for (PackageNameContext each : ctx.packageName()) {
                result.getPackages().add((PackageSegment) visit(each));
            }
        }
        if (null != ctx.typeName()) {
            for (TypeNameContext each : ctx.typeName()) {
                result.getTypes().add((TypeSegment) visit(each));
            }
        }
        if (null != ctx.indexTypeName()) {
            for (IndexTypeNameContext each : ctx.indexTypeName()) {
                result.getIndexTypes().add((IndexTypeSegment) visit(each));
            }
        }
        return result;
    }
    
    /**
     * 访问 {@code Audit} 语法节点，返回 {@code ASTNode} 供上层访问器组合.
     */
    @Override
    public ASTNode visitAudit(final AuditContext ctx) {
        return null == ctx.auditTraditional() ? visit(ctx.auditUnified()) : visit(ctx.auditTraditional());
    }
    
    /**
     * 访问 {@code AuditTraditional} 语法节点，构造 {@code OracleAuditStatement}.
     */
    @Override
    public ASTNode visitAuditTraditional(final AuditTraditionalContext ctx) {
        return new OracleAuditStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code AuditUnified} 语法节点，构造 {@code OracleAuditStatement}.
     */
    @Override
    public ASTNode visitAuditUnified(final AuditUnifiedContext ctx) {
        return new OracleAuditStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code NoAudit} 语法节点，构造 {@code OracleNoAuditStatement}.
     */
    @Override
    public ASTNode visitNoAudit(final NoAuditContext ctx) {
        return new OracleNoAuditStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code Comment} 语法节点。本方法内可定位到 {@code IdentifierValue} 的构造表达式.
     */
    @Override
    public ASTNode visitComment(final CommentContext ctx) {
        CommentStatement.CommentStatementBuilder result = CommentStatement.builder().databaseType(getDatabaseType()).comment(new IdentifierValue(ctx.STRING_().getText()));
        if (null != ctx.tableName()) {
            result.table((SimpleTableSegment) visit(ctx.tableName()));
        }
        if (null != ctx.columnName()) {
            result.column((ColumnSegment) visit(ctx.columnName()));
        }
        if (null != ctx.indexTypeName()) {
            result.indexType((IndexTypeSegment) visit(ctx.indexTypeName()));
        }
        return result.build();
    }
    
    /**
     * 访问 {@code FlashbackDatabase} 语法节点，构造 {@code OracleFlashbackDatabaseStatement}.
     */
    @Override
    public ASTNode visitFlashbackDatabase(final FlashbackDatabaseContext ctx) {
        return new OracleFlashbackDatabaseStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code FlashbackTable} 语法节点。本方法内可定位到 {@code OracleFlashbackTableStatement} 的构造表达式.
     */
    @Override
    public ASTNode visitFlashbackTable(final FlashbackTableContext ctx) {
        return new OracleFlashbackTableStatement(getDatabaseType(), (SimpleTableSegment) visit(ctx.tableName()),
                null == ctx.renameToTable() ? null : (SimpleTableSegment) visit(ctx.renameToTable().tableName()));
    }
    
    /**
     * 访问 {@code Purge} 语法节点。本方法内可定位到 {@code OraclePurgeStatement} 的构造表达式.
     */
    @Override
    public ASTNode visitPurge(final PurgeContext ctx) {
        return new OraclePurgeStatement(getDatabaseType(), null == ctx.tableName() ? null : (SimpleTableSegment) visit(ctx.tableName()),
                null == ctx.indexName() ? null : (IndexSegment) visit(ctx.indexName()));
    }
    
    /**
     * 访问 {@code Rename} 语法节点，构造 {@code OracleRenameStatement}.
     */
    @Override
    public ASTNode visitRename(final RenameContext ctx) {
        return new OracleRenameStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code CreateDatabase} 语法节点，构造 {@code CreateDatabaseStatement}.
     */
    @Override
    public ASTNode visitCreateDatabase(final CreateDatabaseContext ctx) {
        return new CreateDatabaseStatement(getDatabaseType(), null, false);
    }
    
    /**
     * 访问 {@code CreateDatabaseLink} 语法节点，构造 {@code OracleCreateDatabaseLinkStatement}.
     */
    @Override
    public ASTNode visitCreateDatabaseLink(final CreateDatabaseLinkContext ctx) {
        return new OracleCreateDatabaseLinkStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code CreateDimension} 语法节点，构造 {@code OracleCreateDimensionStatement}.
     */
    @Override
    public ASTNode visitCreateDimension(final CreateDimensionContext ctx) {
        return new OracleCreateDimensionStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code AlterDimension} 语法节点，构造 {@code OracleAlterDimensionStatement}.
     */
    @Override
    public ASTNode visitAlterDimension(final AlterDimensionContext ctx) {
        return new OracleAlterDimensionStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code DropDimension} 语法节点，构造 {@code OracleDropDimensionStatement}.
     */
    @Override
    public ASTNode visitDropDimension(final DropDimensionContext ctx) {
        return new OracleDropDimensionStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code DropDirectory} 语法节点，构造 {@code DropDirectoryStatement}.
     */
    @Override
    public ASTNode visitDropDirectory(final DropDirectoryContext ctx) {
        return new DropDirectoryStatement(getDatabaseType());
    }
    
    /**
     * 将 {@code CreateFunction} 分支交给 {@code visitCreateFunction0} 处理.
     */
    @Override
    public ASTNode visitCreateFunction(final CreateFunctionContext ctx) {
        return visitCreateFunction0(ctx);
    }
    
    /**
     * 访问 {@code CreateFunction0} 语法节点。本方法内可定位到 {@code OracleCreateFunctionStatement} 的构造表达式.
     *
     * @param ctx 当前语法规则的解析上下文
     * @return 结果
     */
    private ASTNode visitCreateFunction0(final CreateFunctionContext ctx) {
        if (null != ctx.plsqlFunctionSource().parameterDeclaration()) {
            for (ParameterDeclarationContext each : ctx.plsqlFunctionSource().parameterDeclaration()) {
                visit(each);
            }
        }
        if (null != ctx.plsqlFunctionSource().declareSection()) {
            visit(ctx.plsqlFunctionSource().declareSection());
        }
        if (null != ctx.plsqlFunctionSource().body()) {
            visit(ctx.plsqlFunctionSource().body());
        }
        getSqlStatementsInPlsql().sort(Comparator.comparingInt(SQLStatementSegment::getStartIndex));
        getProcedureCallNames().sort(Comparator.comparingInt(ProcedureCallNameSegment::getStartIndex));
        getProcedureBodyEndNameSegments().sort(Comparator.comparingInt(ProcedureBodyEndNameSegment::getStartIndex));
        getDynamicSqlStatementExpressions().sort(Comparator.comparingInt(ExpressionSegment::getStartIndex));
        getSqlStatementsInPlsql().forEach(each -> each.getSqlStatement().getVariableNames().addAll(getVariableNames()));
        TypeAttributeSegments typeAttributeSegments = extractTypeAttributeSegments(ctx.plsqlFunctionSource());
        OracleCreateFunctionStatement result = new OracleCreateFunctionStatement(
                getDatabaseType(), getSqlStatementsInPlsql(), getProcedureCallNames(), getProcedureBodyEndNameSegments(), visitFunctionName(ctx.plsqlFunctionSource()),
                typeAttributeSegments.getTables(), getDynamicSqlStatementExpressions());
        result.getColumns().addAll(typeAttributeSegments.getColumns());
        result.getAttributes().getAttribute(PackageTypeNamesSQLStatementAttribute.class).getPackageTypeNames().addAll(typeAttributeSegments.getPackageTypeNames());
        result.getCursorForLoopStatements().addAll(getCursorForLoopStatementSegments());
        return result;
    }
    
    /**
     * 访问 {@code FunctionName} 语法节点。本方法内可定位到 {@code FunctionNameSegment}、{@code OwnerSegment} 的构造表达式.
     *
     * @param ctx 当前语法规则的解析上下文
     * @return 结果
     */
    private FunctionNameSegment visitFunctionName(final PlsqlFunctionSourceContext ctx) {
        OwnerContext schema = ctx.function().owner();
        IdentifierValue functionName = (IdentifierValue) visit(ctx.function().name().identifier());
        if (null == schema) {
            return new FunctionNameSegment(ctx.function().name().start.getStartIndex(), ctx.function().name().stop.getStopIndex(), functionName);
        }
        OwnerSegment owner = new OwnerSegment(schema.start.getStartIndex(), schema.stop.getStopIndex(), (IdentifierValue) visit(schema.identifier()));
        FunctionNameSegment result = new FunctionNameSegment(ctx.function().start.getStartIndex(), ctx.function().stop.getStopIndex(), functionName);
        result.setOwner(owner);
        return result;
    }
    
    /**
     * 创建函数名称片段.
     *
     * @param ctx 当前语法规则的解析上下文
     * @return 结果
     */
    private FunctionNameSegment createFunctionNameSegment(final FunctionContext ctx) {
        IdentifierValue functionName = (IdentifierValue) visit(ctx.name().identifier());
        if (null == ctx.owner()) {
            return new FunctionNameSegment(ctx.name().start.getStartIndex(), ctx.name().stop.getStopIndex(), functionName);
        }
        OwnerSegment owner = new OwnerSegment(ctx.owner().start.getStartIndex(), ctx.owner().stop.getStopIndex(), (IdentifierValue) visit(ctx.owner().identifier()));
        FunctionNameSegment result = new FunctionNameSegment(ctx.owner().start.getStartIndex(), ctx.name().stop.getStopIndex(), functionName);
        result.setOwner(owner);
        return result;
    }
    
    /**
     * 创建 {@link FunctionNameSegment} 作为返回值.
     *
     * @param ctx 当前语法规则的解析上下文
     * @return {@code FunctionNameSegment} 类型的结果
     */
    private FunctionNameSegment createFunctionNameSegment(final FunctionNameContext ctx) {
        return new FunctionNameSegment(ctx.start.getStartIndex(), ctx.stop.getStopIndex(), (IdentifierValue) visit(ctx.identifier()));
    }
    
    /**
     * Schema 名称为空时返回 {@code result}.
     *
     * @param schemaName Schema 名称
     * @param function 函数
     * @return {@code FunctionNameSegment} 类型的结果
     */
    private FunctionNameSegment createFunctionNameSegment(final SchemaNameContext schemaName, final FunctionContext function) {
        FunctionNameSegment result = createFunctionNameSegment(function);
        if (null == schemaName) {
            return result;
        }
        OwnerSegment owner = new OwnerSegment(schemaName.start.getStartIndex(), schemaName.stop.getStopIndex(), (IdentifierValue) visit(schemaName.identifier()));
        FunctionNameSegment schemaQualifiedResult = new FunctionNameSegment(owner.getStartIndex(), result.getStopIndex(), result.getIdentifier());
        schemaQualifiedResult.setOwner(owner);
        return schemaQualifiedResult;
    }
    
    /**
     * 访问 {@code DropEdition} 语法节点，构造 {@code OracleDropEditionStatement}.
     */
    @Override
    public ASTNode visitDropEdition(final DropEditionContext ctx) {
        return new OracleDropEditionStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code DropOutline} 语法节点，构造 {@code OracleDropOutlineStatement}.
     */
    @Override
    public ASTNode visitDropOutline(final DropOutlineContext ctx) {
        return new OracleDropOutlineStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code AlterOutline} 语法节点，构造 {@code OracleAlterOutlineStatement}.
     */
    @Override
    public ASTNode visitAlterOutline(final AlterOutlineContext ctx) {
        return new OracleAlterOutlineStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code AlterAnalyticView} 语法节点，构造 {@code OracleAlterAnalyticViewStatement}.
     */
    @Override
    public ASTNode visitAlterAnalyticView(final AlterAnalyticViewContext ctx) {
        return new OracleAlterAnalyticViewStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code AlterAttributeDimension} 语法节点，构造 {@code OracleAlterAttributeDimensionStatement}.
     */
    @Override
    public ASTNode visitAlterAttributeDimension(final AlterAttributeDimensionContext ctx) {
        return new OracleAlterAttributeDimensionStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code CreateSequence} 语法节点，构造 {@code CreateSequenceStatement}.
     */
    @Override
    public ASTNode visitCreateSequence(final CreateSequenceContext ctx) {
        return new CreateSequenceStatement(getDatabaseType(), ctx.sequenceName().getText());
    }
    
    /**
     * 访问 {@code AlterSequence} 语法节点，构造 {@code AlterSequenceStatement}.
     */
    @Override
    public ASTNode visitAlterSequence(final AlterSequenceContext ctx) {
        return new AlterSequenceStatement(getDatabaseType(), null);
    }
    
    /**
     * 访问 {@code CreateContext} 语法节点，构造 {@code OracleCreateContextStatement}.
     */
    @Override
    public ASTNode visitCreateContext(final CreateContextContext ctx) {
        return new OracleCreateContextStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code CreateSPFile} 语法节点，构造 {@code OracleCreateSPFileStatement}.
     */
    @Override
    public ASTNode visitCreateSPFile(final CreateSPFileContext ctx) {
        return new OracleCreateSPFileStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code CreatePFile} 语法节点，构造 {@code OracleCreatePFileStatement}.
     */
    @Override
    public ASTNode visitCreatePFile(final CreatePFileContext ctx) {
        return new OracleCreatePFileStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code CreateControlFile} 语法节点，构造 {@code OracleCreateControlFileStatement}.
     */
    @Override
    public ASTNode visitCreateControlFile(final CreateControlFileContext ctx) {
        return new OracleCreateControlFileStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code CreateFlashbackArchive} 语法节点，构造 {@code OracleCreateFlashbackArchiveStatement}.
     */
    @Override
    public ASTNode visitCreateFlashbackArchive(final CreateFlashbackArchiveContext ctx) {
        return new OracleCreateFlashbackArchiveStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code AlterFlashbackArchive} 语法节点，构造 {@code OracleAlterFlashbackArchiveStatement}.
     */
    @Override
    public ASTNode visitAlterFlashbackArchive(final AlterFlashbackArchiveContext ctx) {
        return new OracleAlterFlashbackArchiveStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code DropFlashbackArchive} 语法节点，构造 {@code OracleDropFlashbackArchiveStatement}.
     */
    @Override
    public ASTNode visitDropFlashbackArchive(final DropFlashbackArchiveContext ctx) {
        return new OracleDropFlashbackArchiveStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code CreateDiskgroup} 语法节点，构造 {@code OracleCreateDiskgroupStatement}.
     */
    @Override
    public ASTNode visitCreateDiskgroup(final CreateDiskgroupContext ctx) {
        return new OracleCreateDiskgroupStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code DropDiskgroup} 语法节点，构造 {@code OracleDropDiskgroupStatement}.
     */
    @Override
    public ASTNode visitDropDiskgroup(final DropDiskgroupContext ctx) {
        return new OracleDropDiskgroupStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code CreateRollbackSegment} 语法节点，构造 {@code OracleCreateRollbackSegmentStatement}.
     */
    @Override
    public ASTNode visitCreateRollbackSegment(final CreateRollbackSegmentContext ctx) {
        return new OracleCreateRollbackSegmentStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code DropRollbackSegment} 语法节点，构造 {@code OracleDropRollbackSegmentStatement}.
     */
    @Override
    public ASTNode visitDropRollbackSegment(final DropRollbackSegmentContext ctx) {
        return new OracleDropRollbackSegmentStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code DropTableSpace} 语法节点，构造 {@code DropTablespaceStatement}.
     */
    @Override
    public ASTNode visitDropTableSpace(final DropTableSpaceContext ctx) {
        return new DropTablespaceStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code CreateLockdownProfile} 语法节点，构造 {@code OracleCreateLockdownProfileStatement}.
     */
    @Override
    public ASTNode visitCreateLockdownProfile(final CreateLockdownProfileContext ctx) {
        return new OracleCreateLockdownProfileStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code DropLockdownProfile} 语法节点，构造 {@code OracleDropLockdownProfileStatement}.
     */
    @Override
    public ASTNode visitDropLockdownProfile(final DropLockdownProfileContext ctx) {
        return new OracleDropLockdownProfileStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code CreateInmemoryJoinGroup} 语法节点，构造 {@code OracleCreateInMemoryJoinGroupStatement}.
     */
    @Override
    public ASTNode visitCreateInmemoryJoinGroup(final CreateInmemoryJoinGroupContext ctx) {
        return new OracleCreateInMemoryJoinGroupStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code AlterInmemoryJoinGroup} 语法节点，构造 {@code OracleAlterInMemoryJoinGroupStatement}.
     */
    @Override
    public ASTNode visitAlterInmemoryJoinGroup(final AlterInmemoryJoinGroupContext ctx) {
        return new OracleAlterInMemoryJoinGroupStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code DropInmemoryJoinGroup} 语法节点，构造 {@code OracleDropInMemoryJoinGroupStatement}.
     */
    @Override
    public ASTNode visitDropInmemoryJoinGroup(final DropInmemoryJoinGroupContext ctx) {
        return new OracleDropInMemoryJoinGroupStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code CreateRestorePoint} 语法节点，构造 {@code OracleCreateRestorePointStatement}.
     */
    @Override
    public ASTNode visitCreateRestorePoint(final CreateRestorePointContext ctx) {
        return new OracleCreateRestorePointStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code DropRestorePoint} 语法节点，构造 {@code OracleDropRestorePointStatement}.
     */
    @Override
    public ASTNode visitDropRestorePoint(final DropRestorePointContext ctx) {
        return new OracleDropRestorePointStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code AlterOperator} 语法节点，构造 {@code AlterOperatorStatement}.
     */
    @Override
    public ASTNode visitAlterOperator(final AlterOperatorContext ctx) {
        return new AlterOperatorStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code AlterProfile} 语法节点，构造 {@code OracleAlterProfileStatement}.
     */
    @Override
    public ASTNode visitAlterProfile(final AlterProfileContext ctx) {
        return new OracleAlterProfileStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code AlterRollbackSegment} 语法节点，构造 {@code OracleAlterRollbackSegmentStatement}.
     */
    @Override
    public ASTNode visitAlterRollbackSegment(final AlterRollbackSegmentContext ctx) {
        return new OracleAlterRollbackSegmentStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code DropOperator} 语法节点，构造 {@code DropOperatorStatement}.
     */
    @Override
    public ASTNode visitDropOperator(final DropOperatorContext ctx) {
        return new DropOperatorStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code DropSequence} 语法节点，构造 {@code DropSequenceStatement}.
     */
    @Override
    public ASTNode visitDropSequence(final DropSequenceContext ctx) {
        return new DropSequenceStatement(getDatabaseType(), Collections.emptyList());
    }
    
    /**
     * 访问 {@code AlterLibrary} 语法节点，构造 {@code OracleAlterLibraryStatement}.
     */
    @Override
    public ASTNode visitAlterLibrary(final AlterLibraryContext ctx) {
        return new OracleAlterLibraryStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code DropType} 语法节点，构造 {@code DropPackageStatement}.
     */
    @Override
    public ASTNode visitDropType(final DropTypeContext ctx) {
        return new DropPackageStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code AlterMaterializedZonemap} 语法节点，构造 {@code OracleAlterMaterializedZoneMapStatement}.
     */
    @Override
    public ASTNode visitAlterMaterializedZonemap(final AlterMaterializedZonemapContext ctx) {
        return new OracleAlterMaterializedZoneMapStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code AlterJava} 语法节点，构造 {@code OracleAlterJavaStatement}.
     */
    @Override
    public ASTNode visitAlterJava(final AlterJavaContext ctx) {
        return new OracleAlterJavaStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code AlterAuditPolicy} 语法节点，构造 {@code OracleAlterAuditPolicyStatement}.
     */
    @Override
    public ASTNode visitAlterAuditPolicy(final AlterAuditPolicyContext ctx) {
        return new OracleAlterAuditPolicyStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code AlterCluster} 语法节点，构造 {@code OracleAlterClusterStatement}.
     */
    @Override
    public ASTNode visitAlterCluster(final AlterClusterContext ctx) {
        return new OracleAlterClusterStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code AlterDiskgroup} 语法节点，构造 {@code OracleAlterDiskgroupStatement}.
     */
    @Override
    public ASTNode visitAlterDiskgroup(final AlterDiskgroupContext ctx) {
        return new OracleAlterDiskgroupStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code AlterIndexType} 语法节点，构造 {@code OracleAlterIndexTypeStatement}.
     */
    @Override
    public ASTNode visitAlterIndexType(final AlterIndexTypeContext ctx) {
        return new OracleAlterIndexTypeStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code CreateIndexType} 语法节点，构造 {@code OracleCreateIndexTypeStatement}.
     */
    @Override
    public ASTNode visitCreateIndexType(final CreateIndexTypeContext ctx) {
        return new OracleCreateIndexTypeStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code AlterMaterializedView} 语法节点，构造 {@code AlterMaterializedViewStatement}.
     */
    @Override
    public ASTNode visitAlterMaterializedView(final AlterMaterializedViewContext ctx) {
        return new AlterMaterializedViewStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code AlterMaterializedViewLog} 语法节点，构造 {@code OracleAlterMaterializedViewLogStatement}.
     */
    @Override
    public ASTNode visitAlterMaterializedViewLog(final AlterMaterializedViewLogContext ctx) {
        return new OracleAlterMaterializedViewLogStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code AlterFunction} 语法节点，构造 {@code AlterFunctionStatement}.
     */
    @Override
    public ASTNode visitAlterFunction(final AlterFunctionContext ctx) {
        AlterFunctionStatement result = new AlterFunctionStatement(getDatabaseType());
        result.setFunctionName(createFunctionNameSegment(ctx.function()));
        return result;
    }
    
    /**
     * 访问 {@code AlterHierarchy} 语法节点，构造 {@code OracleAlterHierarchyStatement}.
     */
    @Override
    public ASTNode visitAlterHierarchy(final AlterHierarchyContext ctx) {
        return new OracleAlterHierarchyStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code AlterLockdownProfile} 语法节点，构造 {@code OracleAlterLockdownProfileStatement}.
     */
    @Override
    public ASTNode visitAlterLockdownProfile(final AlterLockdownProfileContext ctx) {
        return new OracleAlterLockdownProfileStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code AlterPluggableDatabase} 语法节点，构造 {@code OracleAlterPluggableDatabaseStatement}.
     */
    @Override
    public ASTNode visitAlterPluggableDatabase(final AlterPluggableDatabaseContext ctx) {
        return new OracleAlterPluggableDatabaseStatement(getDatabaseType());
    }
    
    /**
     * 将 {@code CreateProcedure} 分支交给 {@code visitCreateProcedure0} 处理.
     */
    @Override
    public ASTNode visitCreateProcedure(final CreateProcedureContext ctx) {
        return visitCreateProcedure0(ctx);
    }
    
    /**
     * 访问 {@code CreateProcedure0} 语法节点。本方法内可定位到 {@code OracleCreateProcedureStatement} 的构造表达式.
     *
     * @param ctx 当前语法规则的解析上下文
     * @return 结果
     */
    private ASTNode visitCreateProcedure0(final CreateProcedureContext ctx) {
        if (null != ctx.plsqlProcedureSource().parameterDeclaration()) {
            for (ParameterDeclarationContext each : ctx.plsqlProcedureSource().parameterDeclaration()) {
                visit(each);
            }
        }
        if (null != ctx.plsqlProcedureSource().declareSection()) {
            visit(ctx.plsqlProcedureSource().declareSection());
        }
        if (null != ctx.plsqlProcedureSource().body()) {
            visit(ctx.plsqlProcedureSource().body());
        }
        getSqlStatementsInPlsql().sort(Comparator.comparingInt(SQLStatementSegment::getStartIndex));
        getProcedureCallNames().sort(Comparator.comparingInt(ProcedureCallNameSegment::getStartIndex));
        getDynamicSqlStatementExpressions().sort(Comparator.comparingInt(ExpressionSegment::getStartIndex));
        OracleCreateProcedureStatement result = new OracleCreateProcedureStatement(getDatabaseType());
        result.getProcedureCallNames().addAll(getProcedureCallNames());
        result.getProcedureBodyEndNameSegments().addAll(getProcedureBodyEndNameSegments());
        result.getDynamicSqlStatementExpressions().addAll(getDynamicSqlStatementExpressions());
        TypeAttributeSegments typeAttributeSegments = extractTypeAttributeSegments(ctx.plsqlProcedureSource());
        result.getTables().addAll(typeAttributeSegments.getTables());
        result.getColumns().addAll(typeAttributeSegments.getColumns());
        result.getAttributes().getAttribute(PackageTypeNamesSQLStatementAttribute.class).getPackageTypeNames().addAll(typeAttributeSegments.getPackageTypeNames());
        result.setProcedureName(visitProcedureName(ctx.plsqlProcedureSource()));
        result.setRoutineBody(createRoutineBodySegment(ctx.plsqlProcedureSource().body(), getSqlStatementsInPlsql()));
        result.getSqlStatements().addAll(getSqlStatementsInPlsql());
        result.getVariableNames().addAll(getVariableNames());
        getSqlStatementsInPlsql().forEach(each -> each.getSqlStatement().getVariableNames().addAll(getVariableNames()));
        result.getCursorForLoopStatements().addAll(getCursorForLoopStatementSegments());
        return result;
    }
    
    /**
     * {@code body}为空时返回 {@code null}.
     *
     * @param body body
     * @param sqlStatements SQL语句集合
     * @return 结果
     */
    private RoutineBodySegment createRoutineBodySegment(final BodyContext body, final Collection<SQLStatementSegment> sqlStatements) {
        if (null == body) {
            return null;
        }
        RoutineBodySegment result = new RoutineBodySegment(body.start.getStartIndex(), body.stop.getStopIndex());
        for (SQLStatementSegment each : sqlStatements) {
            ValidStatementSegment validStatement = new ValidStatementSegment(each.getStartIndex(), each.getStopIndex());
            validStatement.setSqlStatement(each.getSqlStatement());
            result.getValidStatements().add(validStatement);
        }
        return result;
    }
    
    /**
     * 访问 {@code ParameterDeclaration} 语法节点。本方法内可定位到 {@code VariableSegment} 的构造表达式.
     */
    @Override
    public ASTNode visitParameterDeclaration(final ParameterDeclarationContext ctx) {
        if (null != ctx.parameterName()) {
            IdentifierValue paramName = (IdentifierValue) visit(ctx.parameterName().identifier());
            getVariableNames().add(paramName.getValue().toLowerCase());
            return new VariableSegment(ctx.start.getStartIndex(), ctx.stop.getStopIndex(), paramName.getValue());
        }
        return super.visitParameterDeclaration(ctx);
    }
    
    /**
     * 访问 {@code ItemDeclaration} 语法节点。本方法内可定位到 {@code CollectionValue} 的构造表达式.
     */
    @Override
    public ASTNode visitItemDeclaration(final ItemDeclarationContext ctx) {
        CollectionValue<VariableSegment> result = new CollectionValue<>();
        if (null != ctx.collectionVariableDecl() && null != ctx.collectionVariableDecl().variableName()) {
            for (VariableNameContext each : ctx.collectionVariableDecl().variableName()) {
                getVariableSegment(each).ifPresent(optional -> result.getValue().add(optional));
            }
        }
        if (null != ctx.constantDeclaration() && null != ctx.constantDeclaration().variableName()) {
            getVariableSegment(ctx.constantDeclaration().variableName()).ifPresent(optional -> result.getValue().add(optional));
        }
        if (null != ctx.cursorVariableDeclaration() && null != ctx.cursorVariableDeclaration().variableName()) {
            getVariableSegment(ctx.cursorVariableDeclaration().variableName()).ifPresent(optional -> result.getValue().add(optional));
        }
        if (null != ctx.exceptionDeclaration() && null != ctx.exceptionDeclaration().variableName()) {
            getVariableSegment(ctx.exceptionDeclaration().variableName()).ifPresent(optional -> result.getValue().add(optional));
        }
        if (null != ctx.recordVariableDeclaration() && null != ctx.recordVariableDeclaration().variableName()) {
            getVariableSegment(ctx.recordVariableDeclaration().variableName()).ifPresent(optional -> result.getValue().add(optional));
        }
        if (null != ctx.variableDeclaration() && null != ctx.variableDeclaration().variableName()) {
            getVariableSegment(ctx.variableDeclaration().variableName()).ifPresent(optional -> result.getValue().add(optional));
        }
        return result;
    }
    
    /**
     * {@code variableNameContext}为空时返回 {@code Optional.empty()}.
     *
     * @param variableNameContext variable name context
     * @return 匹配到的值，无匹配时为 Optional.empty()
     */
    private Optional<VariableSegment> getVariableSegment(final VariableNameContext variableNameContext) {
        if (null == variableNameContext) {
            return Optional.empty();
        }
        if (null != variableNameContext.identifier()) {
            String variableName = ((IdentifierValue) visitIdentifier(variableNameContext.identifier())).getValue().toLowerCase();
            getVariableNames().add(variableName);
            return Optional.of(new VariableSegment(variableNameContext.start.getStartIndex(), variableNameContext.stop.getStopIndex(), variableName));
        }
        if (null != variableNameContext.stringLiterals()) {
            String variableName = variableNameContext.stringLiterals().STRING_().getText().toLowerCase();
            getVariableNames().add(variableName);
            return Optional.of(new VariableSegment(variableNameContext.start.getStartIndex(), variableNameContext.stop.getStopIndex(), variableName));
        }
        return Optional.empty();
    }
    
    /**
     * 访问 {@code CollectionVariableDecl} 语法节点。本方法内可定位到 {@code CollectionValue} 的构造表达式.
     */
    @Override
    public ASTNode visitCollectionVariableDecl(final CollectionVariableDeclContext ctx) {
        if (null == ctx.variableName()) {
            return super.visitCollectionVariableDecl(ctx);
        }
        CollectionValue<VariableSegment> result = new CollectionValue<>();
        for (VariableNameContext each : ctx.variableName()) {
            getVariableSegment(each).ifPresent(optional -> result.getValue().add(optional));
        }
        return result;
    }
    
    /**
     * 访问 {@code ProcedureName} 语法节点，返回 {@code FunctionNameSegment} 供上层访问器组合.
     *
     * @param ctx 当前语法规则的解析上下文
     * @return {@code FunctionNameSegment} 类型的结果
     */
    private FunctionNameSegment visitProcedureName(final PlsqlProcedureSourceContext ctx) {
        return createProcedureNameSegment(ctx.schemaName(), ctx.procedureName());
    }
    
    /**
     * 处理 {@code createProcedureNameSegment} 时使用 {@link FunctionNameSegment}、{@link OwnerSegment}.
     *
     * @param schemaName Schema 名称
     * @param procedureNameContext procedure name context
     * @return 结果
     */
    private FunctionNameSegment createProcedureNameSegment(final SchemaNameContext schemaName, final ProcedureNameContext procedureNameContext) {
        IdentifierValue procedureName = (IdentifierValue) visit(procedureNameContext.identifier());
        if (null == schemaName) {
            return new FunctionNameSegment(procedureNameContext.start.getStartIndex(), procedureNameContext.stop.getStopIndex(), procedureName);
        }
        OwnerSegment owner = new OwnerSegment(schemaName.start.getStartIndex(), schemaName.stop.getStopIndex(), (IdentifierValue) visit(schemaName.identifier()));
        FunctionNameSegment result = new FunctionNameSegment(schemaName.start.getStartIndex(), procedureNameContext.stop.getStopIndex(), procedureName);
        result.setOwner(owner);
        return result;
    }
    
    /**
     * 访问 {@code CursorDefinition} 语法节点。本方法内可定位到 {@code StringLiteralValue}、{@code IdentifierValue} 的构造表达式.
     */
    @Override
    public ASTNode visitCursorDefinition(final CursorDefinitionContext ctx) {
        for (CursorParameterDecContext each : ctx.cursorParameterDec()) {
            visit(each);
        }
        SQLStatement sqlStatement = visitSelect0(ctx.select());
        getCursorStatements().put(null == ctx.variableName().identifier()
                ? new StringLiteralValue(ctx.variableName().getText()).getValue()
                : new IdentifierValue(ctx.variableName().getText()).getValue(), sqlStatement);
        return defaultResult();
    }
    
    /**
     * 访问 {@code CursorParameterDec} 语法节点，返回 {@code ASTNode} 供上层访问器组合.
     */
    @Override
    public ASTNode visitCursorParameterDec(final CursorParameterDecContext ctx) {
        getVariableSegment(ctx.variableName());
        return defaultResult();
    }
    
    /**
     * 访问 {@code Body} 语法节点。本方法内可定位到 {@code ProcedureBodyEndNameSegment}、{@code IdentifierValue} 的构造表达式.
     */
    @Override
    public ASTNode visitBody(final BodyContext ctx) {
        visitPlsqlStatementList(ctx.plsqlStatements());
        for (ExceptionHandlerContext eachExceptionHandler : ctx.exceptionHandler()) {
            visitPlsqlStatementList(eachExceptionHandler.plsqlStatements());
        }
        if (null != ctx.identifier()) {
            getProcedureBodyEndNameSegments().add(
                    new ProcedureBodyEndNameSegment(ctx.identifier().getStart().getStartIndex(), ctx.identifier().getStop().getStopIndex(), new IdentifierValue(ctx.identifier().getText())));
        }
        return defaultResult();
    }
    
    private void visitPlsqlStatementList(final PlsqlStatementsContext ctx) {
        for (StatementContext each : ctx.statement()) {
            visit(each);
        }
    }
    
    /**
     * 访问 {@code ProcedureCall} 语法节点，返回 {@code ASTNode} 供上层访问器组合.
     */
    @Override
    public ASTNode visitProcedureCall(final ProcedureCallContext ctx) {
        PackageSegment packageSegment = null == ctx.packageName() ? null : (PackageSegment) visit(ctx.packageName());
        getProcedureCallNames().add(createProcedureCallNameSegment(ctx.procedureName(), packageSegment));
        return defaultResult();
    }
    
    /**
     * 访问 {@code Call} 语法节点。本方法内可定位到 {@code PackageSegment} 的构造表达式.
     */
    @Override
    public ASTNode visitCall(final CallContext ctx) {
        PackageSegment packageSegment = null == ctx.schemaName()
                ? null
                : new PackageSegment(ctx.schemaName().start.getStartIndex(), ctx.schemaName().stop.getStopIndex(), (IdentifierValue) visit(ctx.schemaName().identifier()));
        getProcedureCallNames().add(createProcedureCallNameSegment(ctx.procedureName(), packageSegment));
        return defaultResult();
    }
    
    /**
     * 处理 {@code createProcedureCallNameSegment} 时使用 {@link ProcedureCallNameSegment}.
     *
     * @param procedureName procedure name
     * @param packageSegment package segment
     * @return 结果
     */
    private ProcedureCallNameSegment createProcedureCallNameSegment(final ProcedureNameContext procedureName, final PackageSegment packageSegment) {
        int startIndex = null == packageSegment ? procedureName.start.getStartIndex() : packageSegment.getStartIndex();
        ProcedureCallNameSegment result = new ProcedureCallNameSegment(startIndex, procedureName.stop.getStopIndex(), (IdentifierValue) visit(procedureName.identifier()));
        result.setPackageSegment(packageSegment);
        return result;
    }
    
    /**
     * 访问 {@code CursorForLoopStatement} 语法节点。本方法内可定位到 {@code StringLiteralValue}、{@code IdentifierValue} 的构造表达式.
     */
    @Override
    public ASTNode visitCursorForLoopStatement(final CursorForLoopStatementContext ctx) {
        SQLStatement relatedCursorStatement;
        String cursorName = null;
        if (null != ctx.select()) {
            relatedCursorStatement = visitSelect0(ctx.select());
        } else {
            cursorName = null == ctx.cursor().variableName().identifier()
                    ? new StringLiteralValue(ctx.cursor().getText()).getValue()
                    : new IdentifierValue(ctx.cursor().getText()).getValue();
            relatedCursorStatement = getCursorStatements().get(cursorName);
        }
        String recordName = new IdentifierValue(ctx.record().getText()).getValue();
        getVariableNames().add(recordName.toLowerCase());
        increaseCursorForLoopLevel();
        visitPlsqlStatementList(ctx.plsqlStatements());
        Set<SQLStatement> sqlStatements = getTempCursorForLoopStatements().remove(getCursorForLoopLevel());
        CursorForLoopStatementSegment cursorForLoopStatementSegment = new CursorForLoopStatementSegment(ctx.getStart().getStartIndex(), ctx.getStop().getStopIndex(),
                recordName, cursorName, relatedCursorStatement, null == sqlStatements ? Collections.emptyList() : sqlStatements);
        getCursorForLoopStatementSegments().add(cursorForLoopStatementSegment);
        decreaseCursorForLoopLevel();
        return defaultResult();
    }
    
    /**
     * 访问 {@code ForLoopStatement} 语法节点，返回 {@code ASTNode} 供上层访问器组合.
     */
    @Override
    public ASTNode visitForLoopStatement(final ForLoopStatementContext ctx) {
        for (IterandDeclContext each : ctx.iterator().iterandDecl()) {
            IdentifierValue loopVariable = (IdentifierValue) visitIdentifier(each.identifier());
            getVariableNames().add(loopVariable.getValue().toLowerCase());
        }
        visitPlsqlStatementList(ctx.plsqlStatements());
        return defaultResult();
    }
    
    /**
     * 访问 {@code ForallStatement} 语法节点，构造 {@code IdentifierValue}.
     */
    @Override
    public ASTNode visitForallStatement(final ForallStatementContext ctx) {
        getVariableNames().add(new IdentifierValue(ctx.index.getText()).getValue().toLowerCase());
        visit(ctx.dmlStatement());
        return defaultResult();
    }
    
    /**
     * 访问 {@code OpenForStatement} 语法节点，返回 {@code ASTNode} 供上层访问器组合.
     */
    @Override
    public ASTNode visitOpenForStatement(final OpenForStatementContext ctx) {
        if (null != ctx.select()) {
            visitSelect0(ctx.select());
        }
        // TODO handle SQL in dynamicString
        return defaultResult();
    }
    
    /**
     * 处理 {@code visitSelect0} 时使用 {@link SQLStatementSegment}.
     *
     * @param select 选择
     * @return 已解析的 SQL 语句
     */
    private SQLStatement visitSelect0(final SelectContext select) {
        OracleStatementVisitor visitor = createOracleDMLStatementVisitor();
        SQLStatement result = (SQLStatement) visitor.visitSelect(select);
        getSqlStatementsInPlsql().add(new SQLStatementSegment(select.start.getStartIndex(), select.stop.getStopIndex(), result));
        addToTempCursorForLoopStatements(result);
        return result;
    }
    
    /**
     * 满足 {@code 0 == getCursorForLoopLevel()}时提前结束本次处理.
     *
     * @param sqlStatement 语法解析得到的语句对象
     */
    private void addToTempCursorForLoopStatements(final SQLStatement sqlStatement) {
        if (0 == getCursorForLoopLevel()) {
            return;
        }
        for (int i = 1; i <= getCursorForLoopLevel(); i++) {
            getTempCursorForLoopStatements().computeIfAbsent(i, key -> new LinkedHashSet<>()).add(sqlStatement);
        }
    }
    
    /**
     * 访问 {@code SqlStatementInPlsql} 语法节点。本方法内可定位到 {@code SQLStatementSegment} 的构造表达式.
     */
    @Override
    public ASTNode visitSqlStatementInPlsql(final SqlStatementInPlsqlContext ctx) {
        if (null != ctx.commit()) {
            OracleStatementVisitor visitor = createOracleTCLStatementVisitor();
            SQLStatement result = (SQLStatement) visitor.visitCommit(ctx.commit());
            getSqlStatementsInPlsql().add(new SQLStatementSegment(ctx.commit().start.getStartIndex(), ctx.commit().stop.getStopIndex(), result));
            addToTempCursorForLoopStatements(result);
        }
        // TODO visit collection_method_call
        if (null != ctx.delete()) {
            OracleStatementVisitor visitor = createOracleDMLStatementVisitor();
            SQLStatement result = (SQLStatement) visitor.visitDelete(ctx.delete());
            getSqlStatementsInPlsql().add(new SQLStatementSegment(ctx.delete().start.getStartIndex(), ctx.delete().stop.getStopIndex(), result));
            addToTempCursorForLoopStatements(result);
        }
        if (null != ctx.insert()) {
            OracleStatementVisitor visitor = createOracleDMLStatementVisitor();
            SQLStatement result = (SQLStatement) visitor.visitInsert(ctx.insert());
            getSqlStatementsInPlsql().add(new SQLStatementSegment(ctx.insert().start.getStartIndex(), ctx.insert().stop.getStopIndex(), result));
            addToTempCursorForLoopStatements(result);
        }
        if (null != ctx.lock()) {
            OracleStatementVisitor visitor = createOracleTCLStatementVisitor();
            SQLStatement result = (SQLStatement) visitor.visitLock(ctx.lock());
            getSqlStatementsInPlsql().add(new SQLStatementSegment(ctx.lock().start.getStartIndex(), ctx.lock().stop.getStopIndex(), result));
            addToTempCursorForLoopStatements(result);
        }
        if (null != ctx.merge()) {
            OracleStatementVisitor visitor = createOracleDMLStatementVisitor();
            SQLStatement result = (SQLStatement) visitor.visitMerge(ctx.merge());
            getSqlStatementsInPlsql().add(new SQLStatementSegment(ctx.merge().start.getStartIndex(), ctx.merge().stop.getStopIndex(), result));
            addToTempCursorForLoopStatements(result);
        }
        if (null != ctx.rollback()) {
            OracleStatementVisitor visitor = createOracleTCLStatementVisitor();
            SQLStatement result = (SQLStatement) visitor.visitRollback(ctx.rollback());
            getSqlStatementsInPlsql().add(new SQLStatementSegment(ctx.rollback().start.getStartIndex(), ctx.rollback().stop.getStopIndex(), result));
            addToTempCursorForLoopStatements(result);
        }
        if (null != ctx.savepoint()) {
            OracleStatementVisitor visitor = createOracleTCLStatementVisitor();
            SQLStatement result = (SQLStatement) visitor.visitSavepoint(ctx.savepoint());
            getSqlStatementsInPlsql().add(new SQLStatementSegment(ctx.savepoint().start.getStartIndex(), ctx.savepoint().stop.getStopIndex(), result));
            addToTempCursorForLoopStatements(result);
        }
        if (null != ctx.setTransaction()) {
            OracleStatementVisitor visitor = createOracleTCLStatementVisitor();
            SQLStatement result = (SQLStatement) visitor.visitSetTransaction(ctx.setTransaction());
            getSqlStatementsInPlsql().add(new SQLStatementSegment(ctx.setTransaction().start.getStartIndex(), ctx.setTransaction().stop.getStopIndex(), result));
            addToTempCursorForLoopStatements(result);
        }
        if (null != ctx.update()) {
            OracleStatementVisitor visitor = createOracleDMLStatementVisitor();
            SQLStatement result = (SQLStatement) visitor.visitUpdate(ctx.update());
            getSqlStatementsInPlsql().add(new SQLStatementSegment(ctx.update().start.getStartIndex(), ctx.update().stop.getStopIndex(), result));
            addToTempCursorForLoopStatements(result);
        }
        return defaultResult();
    }
    
    /**
     * 创建OracleTCL语句访问器.
     *
     * @return 结果
     */
    private OracleStatementVisitor createOracleTCLStatementVisitor() {
        OracleStatementVisitor result = new OracleTCLStatementVisitor(getDatabaseType());
        result.getVariableNames().addAll(getVariableNames());
        return result;
    }
    
    /**
     * 创建OracleDML语句访问器.
     *
     * @return 结果
     */
    private OracleStatementVisitor createOracleDMLStatementVisitor() {
        OracleStatementVisitor result = new OracleDMLStatementVisitor(getDatabaseType());
        result.getVariableNames().addAll(getVariableNames());
        return result;
    }
    
    /**
     * 访问 {@code DmlStatement} 语法节点。本方法内可定位到 {@code SQLStatementSegment} 的构造表达式.
     */
    @Override
    public ASTNode visitDmlStatement(final DmlStatementContext ctx) {
        if (null != ctx.insert()) {
            OracleStatementVisitor visitor = createOracleDMLStatementVisitor();
            SQLStatement result = (SQLStatement) visitor.visitInsert(ctx.insert());
            getSqlStatementsInPlsql().add(new SQLStatementSegment(ctx.insert().start.getStartIndex(), ctx.insert().stop.getStopIndex(), result));
            addToTempCursorForLoopStatements(result);
        }
        if (null != ctx.update()) {
            OracleStatementVisitor visitor = createOracleDMLStatementVisitor();
            SQLStatement result = (SQLStatement) visitor.visitUpdate(ctx.update());
            getSqlStatementsInPlsql().add(new SQLStatementSegment(ctx.update().start.getStartIndex(), ctx.update().stop.getStopIndex(), result));
            addToTempCursorForLoopStatements(result);
        }
        if (null != ctx.delete()) {
            OracleStatementVisitor visitor = createOracleDMLStatementVisitor();
            SQLStatement result = (SQLStatement) visitor.visitDelete(ctx.delete());
            getSqlStatementsInPlsql().add(new SQLStatementSegment(ctx.delete().start.getStartIndex(), ctx.delete().stop.getStopIndex(), result));
            addToTempCursorForLoopStatements(result);
        }
        if (null != ctx.merge()) {
            OracleStatementVisitor visitor = createOracleDMLStatementVisitor();
            SQLStatement result = (SQLStatement) visitor.visitMerge(ctx.merge());
            getSqlStatementsInPlsql().add(new SQLStatementSegment(ctx.merge().start.getStartIndex(), ctx.merge().stop.getStopIndex(), result));
            addToTempCursorForLoopStatements(result);
        }
        // TODO Handling dynamicSqlStmt if we can
        return defaultResult();
    }
    
    /**
     * 访问 {@code SelectIntoStatement} 语法节点，构造 {@code SQLStatementSegment}.
     */
    @Override
    public ASTNode visitSelectIntoStatement(final SelectIntoStatementContext ctx) {
        // TODO Visit intoClause
        OracleStatementVisitor visitor = createOracleDMLStatementVisitor();
        SelectStatement result = (SelectStatement) visitor.visitSelectIntoStatement(ctx);
        getSqlStatementsInPlsql().add(new SQLStatementSegment(ctx.start.getStartIndex(), ctx.stop.getStopIndex(), result));
        addToTempCursorForLoopStatements(result);
        return result;
    }
    
    /**
     * 访问 {@code DynamicSqlStmt} 语法节点，返回 {@code ASTNode} 供上层访问器组合.
     */
    @Override
    public ASTNode visitDynamicSqlStmt(final DynamicSqlStmtContext ctx) {
        ExpressionSegment result = (ExpressionSegment) visit(ctx.expression().expr());
        getDynamicSqlStatementExpressions().add(result);
        return result;
    }
    
    /**
     * 访问 {@code PlsqlBlock} 语法节点。本方法内可定位到 {@code OraclePLSQLBlockStatement} 的构造表达式.
     */
    @HighFrequencyInvocation
    @Override
    public ASTNode visitPlsqlBlock(final PlsqlBlockContext ctx) {
        if (null != ctx.declareSection()) {
            visit(ctx.declareSection());
        }
        if (null != ctx.body()) {
            visitPlsqlStatementList(ctx.body().plsqlStatements());
            for (ExceptionHandlerContext each : ctx.body().exceptionHandler()) {
                visitPlsqlStatementList(each.plsqlStatements());
            }
        }
        getSqlStatementsInPlsql().sort(Comparator.comparingInt(SQLStatementSegment::getStartIndex));
        getProcedureCallNames().sort(Comparator.comparingInt(ProcedureCallNameSegment::getStartIndex));
        OraclePLSQLBlockStatement result = new OraclePLSQLBlockStatement(getDatabaseType(), getProcedureCallNames());
        TypeAttributeSegments typeAttributeSegments = extractTypeAttributeSegments(ctx);
        result.getTables().addAll(typeAttributeSegments.getTables());
        result.getColumns().addAll(typeAttributeSegments.getColumns());
        result.getAttributes().getAttribute(PackageTypeNamesSQLStatementAttribute.class).getPackageTypeNames().addAll(typeAttributeSegments.getPackageTypeNames());
        result.getSqlStatements().addAll(getSqlStatementsInPlsql());
        result.getVariableNames().addAll(getVariableNames());
        getSqlStatementsInPlsql().forEach(each -> each.getSqlStatement().getVariableNames().addAll(getVariableNames()));
        result.getCursorForLoopStatements().addAll(getCursorForLoopStatementSegments());
        return result;
    }
    
    /**
     * 访问 {@code AlterProcedure} 语法节点，构造 {@code AlterProcedureStatement}.
     */
    @Override
    public ASTNode visitAlterProcedure(final AlterProcedureContext ctx) {
        AlterProcedureStatement result = new AlterProcedureStatement(getDatabaseType());
        result.setProcedureName(createProcedureNameSegment(ctx.schemaName(), ctx.procedureName()));
        return result;
    }
    
    /**
     * 访问 {@code DropProcedure} 语法节点，构造 {@code DropProcedureStatement}.
     */
    @Override
    public ASTNode visitDropProcedure(final DropProcedureContext ctx) {
        DropProcedureStatement result = new DropProcedureStatement(getDatabaseType());
        result.setProcedureName(createProcedureNameSegment(ctx.schemaName(), ctx.procedureName()));
        return result;
    }
    
    /**
     * 访问 {@code DropIndexType} 语法节点，构造 {@code OracleDropIndexTypeStatement}.
     */
    @Override
    public ASTNode visitDropIndexType(final DropIndexTypeContext ctx) {
        return new OracleDropIndexTypeStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code DropProfile} 语法节点，构造 {@code OracleDropProfileStatement}.
     */
    @Override
    public ASTNode visitDropProfile(final DropProfileContext ctx) {
        return new OracleDropProfileStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code DropPluggableDatabase} 语法节点，构造 {@code OracleDropPluggableDatabaseStatement}.
     */
    @Override
    public ASTNode visitDropPluggableDatabase(final DropPluggableDatabaseContext ctx) {
        return new OracleDropPluggableDatabaseStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code DropJava} 语法节点，构造 {@code OracleDropJavaStatement}.
     */
    @Override
    public ASTNode visitDropJava(final DropJavaContext ctx) {
        return new OracleDropJavaStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code DropFunction} 语法节点，构造 {@code DropFunctionStatement}.
     */
    @Override
    public ASTNode visitDropFunction(final DropFunctionContext ctx) {
        DropFunctionStatement result = new DropFunctionStatement(getDatabaseType());
        result.setFunctionName(createFunctionNameSegment(ctx.schemaName(), ctx.function()));
        return result;
    }
    
    /**
     * 访问 {@code DropLibrary} 语法节点，构造 {@code OracleDropLibraryStatement}.
     */
    @Override
    public ASTNode visitDropLibrary(final DropLibraryContext ctx) {
        return new OracleDropLibraryStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code DropCluster} 语法节点，构造 {@code OracleDropClusterStatement}.
     */
    @Override
    public ASTNode visitDropCluster(final DropClusterContext ctx) {
        return new OracleDropClusterStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code DropMaterializedView} 语法节点，构造 {@code DropMaterializedViewStatement}.
     */
    @Override
    public ASTNode visitDropMaterializedView(final DropMaterializedViewContext ctx) {
        return new DropMaterializedViewStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code DropMaterializedViewLog} 语法节点，构造 {@code OracleDropMaterializedViewLogStatement}.
     */
    @Override
    public ASTNode visitDropMaterializedViewLog(final DropMaterializedViewLogContext ctx) {
        return new OracleDropMaterializedViewLogStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code DropMaterializedZonemap} 语法节点，构造 {@code OracleDropMaterializedZoneMapStatement}.
     */
    @Override
    public ASTNode visitDropMaterializedZonemap(final DropMaterializedZonemapContext ctx) {
        return new OracleDropMaterializedZoneMapStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code CreateTablespace} 语法节点，构造 {@code CreateTablespaceStatement}.
     */
    @Override
    public ASTNode visitCreateTablespace(final CreateTablespaceContext ctx) {
        return new CreateTablespaceStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code CreateMaterializedView} 语法节点，构造 {@code CreateMaterializedViewStatement}.
     */
    @Override
    public ASTNode visitCreateMaterializedView(final CreateMaterializedViewContext ctx) {
        CreateMaterializedViewStatement result = new CreateMaterializedViewStatement(getDatabaseType());
        OracleDMLStatementVisitor visitor = new OracleDMLStatementVisitor(getDatabaseType());
        getGlobalParameterMarkerSegments().addAll(visitor.getGlobalParameterMarkerSegments());
        getStatementParameterMarkerSegments().addAll(visitor.getStatementParameterMarkerSegments());
        result.setView((SimpleTableSegment) visit(ctx.materializedViewName()));
        result.setSelect((SelectStatement) visitor.visit(ctx.selectSubquery()));
        result.setViewDefinition(getOriginalText(ctx.selectSubquery()));
        result.addParameterMarkers(getGlobalParameterMarkerSegments());
        return result;
    }
    
    /**
     * 访问 {@code CreateMaterializedViewLog} 语法节点，构造 {@code OracleCreateMaterializedViewLogStatement}.
     */
    @Override
    public ASTNode visitCreateMaterializedViewLog(final CreateMaterializedViewLogContext ctx) {
        return new OracleCreateMaterializedViewLogStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code CreateCluster} 语法节点，构造 {@code OracleCreateClusterStatement}.
     */
    @Override
    public ASTNode visitCreateCluster(final CreateClusterContext ctx) {
        return new OracleCreateClusterStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code SystemAction} 语法节点，构造 {@code OracleSystemActionStatement}.
     */
    @Override
    public ASTNode visitSystemAction(final SystemActionContext ctx) {
        return new OracleSystemActionStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code AlterType} 语法节点，构造 {@code AlterTypeStatement}.
     */
    @Override
    public ASTNode visitAlterType(final AlterTypeContext ctx) {
        return new AlterTypeStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code CreateJava} 语法节点，构造 {@code OracleCreateJavaStatement}.
     */
    @Override
    public ASTNode visitCreateJava(final CreateJavaContext ctx) {
        return new OracleCreateJavaStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code CreateLibrary} 语法节点，构造 {@code OracleCreateLibraryStatement}.
     */
    @Override
    public ASTNode visitCreateLibrary(final CreateLibraryContext ctx) {
        return new OracleCreateLibraryStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code Switch} 语法节点，构造 {@code OracleSwitchStatement}.
     */
    @Override
    public ASTNode visitSwitch(final SwitchContext ctx) {
        return new OracleSwitchStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code CreateProfile} 语法节点，构造 {@code OracleCreateProfileStatement}.
     */
    @Override
    public ASTNode visitCreateProfile(final CreateProfileContext ctx) {
        return new OracleCreateProfileStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code DropDatabase} 语法节点，构造 {@code DropDatabaseStatement}.
     */
    @Override
    public ASTNode visitDropDatabase(final DropDatabaseContext ctx) {
        return new DropDatabaseStatement(getDatabaseType(), null, false);
    }
    
    /**
     * 访问 {@code CreateOperator} 语法节点，构造 {@code CreateOperatorStatement}.
     */
    @Override
    public ASTNode visitCreateOperator(final CreateOperatorContext ctx) {
        return new CreateOperatorStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code CreateOutline} 语法节点，构造 {@code OracleCreateOutlineStatement}.
     */
    @Override
    public ASTNode visitCreateOutline(final CreateOutlineContext ctx) {
        return new OracleCreateOutlineStatement(getDatabaseType());
    }
    
    /**
     * SQL 解析中的{@code TypeAttributeExtractor}，保存结果、{@code variableScopes}、{@code variableNames}.
     */
    private final class TypeAttributeExtractor extends OracleStatementBaseVisitor<Void> {
        
        private final TypeAttributeSegments result = new TypeAttributeSegments();
        
        private final Deque<Collection<List<String>>> variableScopes = new ArrayDeque<>();
        
        private final Map<List<String>, Integer> variableNames = new HashMap<>();
        
        private TypeAttributeExtractor() {
            variableScopes.push(new LinkedList<>());
        }
        
        @Override
        public Void visitChildren(final RuleNode node) {
            boolean variableScope = isVariableScope(node);
            if (variableScope) {
                variableScopes.push(new LinkedList<>());
            }
            if (node instanceof CursorForLoopStatementContext) {
                registerVariable(((CursorForLoopStatementContext) node).record().getText(), node);
            }
            super.visitChildren(node);
            if (variableScope) {
                for (List<String> each : variableScopes.pop()) {
                    variableNames.compute(each, (key, value) -> 1 == value ? null : value - 1);
                }
            }
            return null;
        }
        
        /**
         * 由 {@link #visitChildren} 和 {@link #findVariableScope} 复用该处理步骤.
         *
         * @param node 节点
         * @return 条件满足时返回 true
         */
        private boolean isVariableScope(final RuleNode node) {
            return node instanceof PlsqlBlockContext || node instanceof PlsqlProcedureSourceContext || node instanceof PlsqlFunctionSourceContext || node instanceof PlsqlTriggerSourceContext
                    || node instanceof PlsqlPackageSourceContext || node instanceof PlsqlPackageBodySourceContext || node instanceof FunctionDefinitionContext
                    || node instanceof ProcedureDefinitionContext || node instanceof FunctionDeclarationContext || node instanceof CursorForLoopStatementContext
                    || node instanceof ProcedureDeclarationContext && !(node.getParent() instanceof ProcedureDefinitionContext);
        }
        
        private void registerVariable(final String identifier, final RuleNode declaration) {
            String variableName = normalizeVariableName(identifier);
            registerVariable(Collections.singletonList(variableName));
            RuleNode scope = findVariableScope(declaration);
            for (ParseTree each : getVariableScopeNames(scope)) {
                String scopeName = normalizeVariableName(each.getText());
                registerVariable(Arrays.asList(scopeName, variableName));
                registerQualifiedVariable(scope, scopeName, variableName);
            }
        }
        
        private void registerVariable(final List<String> variableName) {
            variableScopes.peek().add(variableName);
            variableNames.merge(variableName, 1, Integer::sum);
        }
        
        /**
         * 上层入口见 {@link #registerQualifiedVariable}.
         *
         * @param node 节点
         * @return 结果
         */
        private RuleNode findVariableScope(final RuleNode node) {
            RuleNode result = node;
            while (!isVariableScope(result) && null != result.getParent()) {
                result = (RuleNode) result.getParent();
            }
            return result;
        }
        
        private void registerQualifiedVariable(final RuleNode scope, final String scopeName, final String variableName) {
            ParseTree schemaName = scope instanceof PlsqlFunctionSourceContext ? ((PlsqlFunctionSourceContext) scope).function().owner()
                    : ((ParserRuleContext) scope).getRuleContext(SchemaNameContext.class, 0);
            if (null != schemaName) {
                registerVariable(Arrays.asList(normalizeVariableName(schemaName.getText()), scopeName, variableName));
            }
            if (null != scope.getParent()) {
                RuleNode outerScope = findVariableScope((RuleNode) scope.getParent());
                for (ParseTree each : getVariableScopeNames(outerScope)) {
                    registerVariable(Arrays.asList(normalizeVariableName(each.getText()), scopeName, variableName));
                }
            }
        }
        
        /**
         * 上层入口见 {@link #registerQualifiedVariable}.
         *
         * @param scope scope
         * @return 结果集合，元素类型为 {@code ? extends ParseTree}
         */
        private Collection<? extends ParseTree> getVariableScopeNames(final RuleNode scope) {
            if (scope instanceof PlsqlBlockContext) {
                Collection<ParseTree> result = new LinkedList<>(((PlsqlBlockContext) scope).label());
                if (scope.getParent() instanceof StatementContext) {
                    result.addAll(((StatementContext) scope.getParent()).label());
                }
                return result;
            }
            if (scope instanceof PlsqlProcedureSourceContext) {
                return Collections.singletonList(((PlsqlProcedureSourceContext) scope).procedureName());
            }
            if (scope instanceof PlsqlFunctionSourceContext) {
                return Collections.singletonList(((PlsqlFunctionSourceContext) scope).function().name());
            }
            if (scope instanceof PlsqlTriggerSourceContext) {
                return Collections.singletonList(((PlsqlTriggerSourceContext) scope).triggerName());
            }
            if (scope instanceof PlsqlPackageSourceContext) {
                return Collections.singletonList(((PlsqlPackageSourceContext) scope).packageName(0));
            }
            if (scope instanceof PlsqlPackageBodySourceContext) {
                return Collections.singletonList(((PlsqlPackageBodySourceContext) scope).packageName(0));
            }
            if (scope instanceof FunctionDefinitionContext) {
                return Collections.singletonList(((FunctionDefinitionContext) scope).functionHeading().functionName());
            }
            if (scope instanceof FunctionDeclarationContext) {
                return Collections.singletonList(((FunctionDeclarationContext) scope).functionHeading().functionName());
            }
            if (scope instanceof ProcedureDefinitionContext) {
                return Collections.singletonList(((ProcedureDefinitionContext) scope).procedureDeclaration().procedureHeading().procedureName());
            }
            if (scope instanceof ProcedureDeclarationContext) {
                return Collections.singletonList(((ProcedureDeclarationContext) scope).procedureHeading().procedureName());
            }
            return scope instanceof CursorForLoopStatementContext ? ((StatementContext) scope.getParent()).label() : Collections.emptyList();
        }
        
        /**
         * 处理 {@code normalizeVariableName} 时使用 {@link IdentifierValue}.
         *
         * @param identifier 标识符
         * @return {@code String} 类型的结果
         */
        private String normalizeVariableName(final String identifier) {
            IdentifierValue identifierValue = new IdentifierValue(identifier);
            return QuoteCharacter.NONE == identifierValue.getQuoteCharacter() ? identifierValue.getValue().toUpperCase(Locale.ENGLISH) : identifierValue.getValue();
        }
        
        /**
         * 访问 {@code DeclareItem} 语法节点，返回 {@code Void} 供上层访问器组合.
         */
        @Override
        public Void visitDeclareItem(final DeclareItemContext ctx) {
            super.visitDeclareItem(ctx);
            if (null == ctx.itemDeclaration()) {
                registerDeclaredVariable(ctx);
            }
            return null;
        }
        
        private void registerDeclaredVariable(final ParserRuleContext declaration) {
            VariableNameContext variableName = ((ParserRuleContext) declaration.getChild(0)).getRuleContext(VariableNameContext.class, 0);
            if (null != variableName) {
                registerVariable(variableName.getText(), declaration);
            }
        }
        
        /**
         * 访问 {@code ItemDeclaration} 语法节点，返回 {@code Void} 供上层访问器组合.
         */
        @Override
        public Void visitItemDeclaration(final ItemDeclarationContext ctx) {
            super.visitItemDeclaration(ctx);
            registerDeclaredVariable(ctx);
            return null;
        }
        
        /**
         * 访问 {@code PackageSpecificationItem} 语法节点，返回 {@code Void} 供上层访问器组合.
         */
        @Override
        public Void visitPackageSpecificationItem(final PackageSpecificationItemContext ctx) {
            super.visitPackageSpecificationItem(ctx);
            if (null == ctx.itemDeclaration()) {
                registerDeclaredVariable(ctx);
            }
            return null;
        }
        
        /**
         * 访问 {@code ParameterDeclaration} 语法节点，返回 {@code Void} 供上层访问器组合.
         */
        @Override
        public Void visitParameterDeclaration(final ParameterDeclarationContext ctx) {
            super.visitParameterDeclaration(ctx);
            registerVariable(ctx.parameterName().getText(), ctx);
            return null;
        }
        
        /**
         * 访问 {@code TypeAttribute} 语法节点，返回 {@code Void} 供上层访问器组合.
         */
        @Override
        public Void visitTypeAttribute(final TypeAttributeContext ctx) {
            if (null != ctx.typeName() && null != ctx.typeName().owner() && !isLocalTypeAttribute(ctx.typeName())) {
                result.getTables().add(createTypeAttributeTable(ctx.typeName()));
                result.getColumns().add(createTypeAttributeColumn(ctx.typeName()));
            }
            return null;
        }
        
        /**
         * 访问 {@code RowtypeAttribute} 语法节点，返回 {@code Void} 供上层访问器组合.
         */
        @Override
        public Void visitRowtypeAttribute(final RowtypeAttributeContext ctx) {
            if (null != ctx.objectName() && !isLocalRowtypeAttribute(ctx.objectName())) {
                result.getTables().add(createRowtypeTable(ctx.objectName()));
            }
            return null;
        }
        
        private boolean isLocalRowtypeAttribute(final ObjectNameContext ctx) {
            return null == ctx.owner() ? variableNames.containsKey(Collections.singletonList(normalizeVariableName(ctx.name().getText())))
                    : variableNames.containsKey(Arrays.asList(normalizeVariableName(ctx.owner().getText()), normalizeVariableName(ctx.name().getText())));
        }
        
        /**
         * 访问 {@code DataType} 语法节点。本方法内可定位到 {@code PackageSegment}、{@code IdentifierValue} 的构造表达式.
         */
        @Override
        public Void visitDataType(final DataTypeContext ctx) {
            CustomDataTypeContext customType = ctx.customDataType();
            if (null != customType) {
                ParserRuleContext packageIdentifier = null == customType.dataTypeName() ? customType.identifier(0) : customType.dataTypeName();
                PackageSegment packageName = new PackageSegment(packageIdentifier.start.getStartIndex(), packageIdentifier.stop.getStopIndex(), new IdentifierValue(packageIdentifier.getText()));
                if (null != customType.schemaName()) {
                    packageName.setOwner(new OwnerSegment(customType.schemaName().start.getStartIndex(), customType.schemaName().stop.getStopIndex(),
                            (IdentifierValue) OracleDDLStatementVisitor.this.visit(customType.schemaName().identifier())));
                }
                result.getPackageTypeNames().add(packageName);
            }
            return super.visitDataType(ctx);
        }
        
        /**
         * 访问 {@code CursorVariableDeclaration} 语法节点，返回 {@code Void} 供上层访问器组合.
         */
        @Override
        public Void visitCursorVariableDeclaration(final CursorVariableDeclarationContext ctx) {
            addPackageTypeName(ctx.typeName());
            return super.visitCursorVariableDeclaration(ctx);
        }
        
        /**
         * 满足 {@code null == ctx.owner()}时提前结束本次处理.
         *
         * @param ctx 当前语法规则的解析上下文
         */
        private void addPackageTypeName(final TypeNameContext ctx) {
            if (null == ctx.owner()) {
                return;
            }
            PackageSegment packageName = new PackageSegment(ctx.owner().start.getStartIndex(), ctx.owner().stop.getStopIndex(),
                    (IdentifierValue) OracleDDLStatementVisitor.this.visit(ctx.owner().identifier()));
            if (null != ctx.schemaName()) {
                packageName.setOwner(new OwnerSegment(ctx.schemaName().start.getStartIndex(), ctx.schemaName().stop.getStopIndex(),
                        (IdentifierValue) OracleDDLStatementVisitor.this.visit(ctx.schemaName().identifier())));
            }
            result.getPackageTypeNames().add(packageName);
        }
        
        /**
         * 访问 {@code Rowtype} 语法节点，返回 {@code Void} 供上层访问器组合.
         */
        @Override
        public Void visitRowtype(final RowtypeContext ctx) {
            if (null != ctx.ROWTYPE() && !isLocalVariable(ctx.typeName())) {
                result.getTables().add(createRowtypeTable(ctx.typeName()));
            } else if (null != ctx.TYPE() && null != ctx.MOD_() && null != ctx.typeName().owner() && !isLocalTypeAttribute(ctx.typeName())) {
                result.getTables().add(createTypeAttributeTable(ctx.typeName()));
                result.getColumns().add(createTypeAttributeColumn(ctx.typeName()));
            } else if (null == ctx.MOD_()) {
                addPackageTypeName(ctx.typeName());
            }
            return null;
        }
        
        /**
         * 由 {@link #visitRowtype} 和 {@link #visitRefCursorTypeDefinition} 复用该处理步骤.
         *
         * @param ctx 当前语法规则的解析上下文
         * @return 条件满足时返回 true
         */
        private boolean isLocalVariable(final TypeNameContext ctx) {
            if (null == ctx.owner()) {
                return variableNames.containsKey(Collections.singletonList(normalizeVariableName(ctx.name().getText())));
            }
            if (null == ctx.schemaName()) {
                return variableNames.containsKey(Arrays.asList(normalizeVariableName(ctx.owner().getText()), normalizeVariableName(ctx.name().getText())));
            }
            return variableNames.containsKey(Arrays.asList(normalizeVariableName(ctx.schemaName().getText()), normalizeVariableName(ctx.owner().getText()),
                    normalizeVariableName(ctx.name().getText())));
        }
        
        /**
         * 由 {@link #visitTypeAttribute} 和 {@link #visitRowtype} 复用该处理步骤.
         *
         * @param ctx 当前语法规则的解析上下文
         * @return 条件满足时返回 true
         */
        private boolean isLocalTypeAttribute(final TypeNameContext ctx) {
            return isLocalVariable(ctx) || (null == ctx.schemaName() ? isLocalTypeAttribute(ctx.owner().getText(), ctx.name().getText())
                    : isLocalTypeAttribute(ctx.schemaName().getText(), ctx.owner().getText()));
        }
        
        /**
         * 判断是否满足 {@code isLocalTypeAttribute} 的条件，具体匹配项见本方法的分支.
         *
         * @param owner 限定该名称的对象
         * @param name 名称
         * @return 条件满足时返回 true
         */
        private boolean isLocalTypeAttribute(final String owner, final String name) {
            String normalizedOwner = normalizeVariableName(owner);
            return variableNames.containsKey(Collections.singletonList(normalizedOwner)) || variableNames.containsKey(Arrays.asList(normalizedOwner, normalizeVariableName(name)));
        }
        
        /**
         * 访问 {@code CollectionVariableDecl} 语法节点，返回 {@code Void} 供上层访问器组合.
         */
        @Override
        public Void visitCollectionVariableDecl(final CollectionVariableDeclContext ctx) {
            TypeNameContext typeName = null == ctx.typeName() ? ctx.collectionTypeName().typeName() : ctx.typeName();
            if (null != ctx.TYPE() && null != ctx.MOD_() && null != typeName.owner() && !isLocalTypeAttribute(typeName)) {
                result.getTables().add(createTypeAttributeTable(typeName));
                result.getColumns().add(createTypeAttributeColumn(typeName));
            } else if (null == ctx.MOD_()) {
                addPackageTypeName(typeName);
            }
            return super.visitCollectionVariableDecl(ctx);
        }
        
        /**
         * 访问 {@code RecordVariableDeclaration} 语法节点，返回 {@code Void} 供上层访问器组合.
         */
        @Override
        public Void visitRecordVariableDeclaration(final RecordVariableDeclarationContext ctx) {
            if (null != ctx.TYPE() && null != ctx.MOD_() && null != ctx.typeName().owner() && !isLocalTypeAttribute(ctx.typeName())) {
                result.getTables().add(createTypeAttributeTable(ctx.typeName()));
                result.getColumns().add(createTypeAttributeColumn(ctx.typeName()));
            } else if (null == ctx.MOD_() && null != ctx.typeName()) {
                addPackageTypeName(ctx.typeName());
            }
            return super.visitRecordVariableDeclaration(ctx);
        }
        
        /**
         * 访问 {@code RefCursorTypeDefinition} 语法节点，返回 {@code Void} 供上层访问器组合.
         */
        @Override
        public Void visitRefCursorTypeDefinition(final RefCursorTypeDefinitionContext ctx) {
            if (null != ctx.RETURN() && ctx.typeName().size() > 1) {
                TypeNameContext returnTypeName = ctx.typeName(1);
                if (null != ctx.ROWTYPE() && !isLocalVariable(returnTypeName)) {
                    result.getTables().add(createRowtypeTable(returnTypeName));
                } else if (null != ctx.MOD_() && ctx.TYPE().size() > 1 && null != returnTypeName.owner() && !isLocalTypeAttribute(returnTypeName)) {
                    result.getTables().add(createTypeAttributeTable(returnTypeName));
                    result.getColumns().add(createTypeAttributeColumn(returnTypeName));
                } else if (null == ctx.MOD_()) {
                    addPackageTypeName(returnTypeName);
                }
            }
            return null;
        }
        
        /**
         * 返回结果.
         *
         * @return 结果
         */
        private TypeAttributeSegments getResult() {
            return result;
        }
    }
    
    /**
     * SQL 解析中的{@code TriggerPseudoColumnExtractor}，保存结果.
     */
    private final class TriggerPseudoColumnExtractor extends OracleStatementBaseVisitor<Void> {
        
        private final Collection<ColumnSegment> result = new LinkedList<>();
        
        /**
         * 访问 {@code Pseudorecord} 语法节点，返回 {@code Void} 供上层访问器组合.
         */
        @Override
        public Void visitPseudorecord(final PseudorecordContext ctx) {
            ASTNode astNode = OracleDDLStatementVisitor.this.visitPseudorecord(ctx);
            if (astNode instanceof ColumnSegment) {
                result.add((ColumnSegment) astNode);
            }
            return null;
        }
        
        /**
         * 访问 {@code Placeholder} 语法节点。本方法内可定位到 {@code ColumnSegment}、{@code OwnerSegment} 的构造表达式.
         */
        @Override
        public Void visitPlaceholder(final PlaceholderContext ctx) {
            if (isTriggerPseudoPlaceholder(ctx)) {
                ColumnSegment columnSegment =
                        new ColumnSegment(ctx.start.getStartIndex(), ctx.columnName().stop.getStopIndex(), (IdentifierValue) OracleDDLStatementVisitor.this.visit(ctx.columnName().name()));
                columnSegment.setOwner(new OwnerSegment(ctx.hostVariable.start.getStartIndex(), ctx.hostVariable.stop.getStopIndex(), new IdentifierValue(ctx.hostVariable.getText())));
                result.add(columnSegment);
            }
            return null;
        }
        
        /**
         * 满足 {@code null == ctx.columnName()}时返回 {@code false}.
         *
         * @param ctx 当前语法规则的解析上下文
         * @return 条件满足时返回 true
         */
        private boolean isTriggerPseudoPlaceholder(final PlaceholderContext ctx) {
            if (null == ctx.columnName()) {
                return false;
            }
            IdentifierValue hostVariable = new IdentifierValue(ctx.hostVariable.getText());
            return "NEW".equalsIgnoreCase(hostVariable.getValue()) || "OLD".equalsIgnoreCase(hostVariable.getValue());
        }
        
        /**
         * 返回结果.
         *
         * @return 结果
         */
        private Collection<ColumnSegment> getResult() {
            return result;
        }
    }
    
    /**
     * SQL 解析中的{@code TypeAttributeSegments}，保存{@code tables}、列集合、{@code packageTypeNames}.
     */
    private static final class TypeAttributeSegments {
        
        private final Collection<SimpleTableSegment> tables = new LinkedList<>();
        
        private final Collection<ColumnSegment> columns = new LinkedList<>();
        
        private final Collection<PackageSegment> packageTypeNames = new LinkedList<>();
        
        /**
         * 对 {@code tables} 执行追加一组条目操作.
         *
         * @param segments 片段集合
         */
        private void addAll(final TypeAttributeSegments segments) {
            tables.addAll(segments.tables);
            columns.addAll(segments.columns);
            packageTypeNames.addAll(segments.packageTypeNames);
        }
        
        /**
         * 返回表集合.
         *
         * @return 表集合
         */
        private Collection<SimpleTableSegment> getTables() {
            return tables;
        }
        
        /**
         * 返回列集合.
         *
         * @return 各列
         */
        private Collection<ColumnSegment> getColumns() {
            return columns;
        }
        
        /**
         * 返回当前保存的 {@code packageTypeNames}.
         *
         * @return 结果集合，元素类型为 {@code PackageSegment}
         */
        private Collection<PackageSegment> getPackageTypeNames() {
            return packageTypeNames;
        }
    }
}
