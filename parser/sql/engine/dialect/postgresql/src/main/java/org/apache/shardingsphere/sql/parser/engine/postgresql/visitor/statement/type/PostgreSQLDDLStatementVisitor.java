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

package org.apache.shardingsphere.sql.parser.engine.postgresql.visitor.statement.type;

import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.misc.Interval;
import org.antlr.v4.runtime.tree.ParseTree;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.sql.parser.api.ASTNode;
import org.apache.shardingsphere.sql.parser.api.visitor.statement.type.DDLStatementVisitor;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.AbsoluteCountContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.AddColumnSpecificationContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.AddConstraintSpecificationContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.AllContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.AlterAggregateContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.AlterCollationContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.AlterConversionContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.AlterDatabaseContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.AlterDefaultPrivilegesContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.AlterDefinitionClauseContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.AlterDomainContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.AlterEventTriggerContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.AlterExtensionContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.AlterForeignDataWrapperContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.AlterForeignTableContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.AlterFunctionContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.AlterGroupContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.AlterIndexContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.AlterLanguageContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.AlterLargeObjectContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.AlterMaterializedViewContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.AlterOperatorClassContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.AlterOperatorContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.AlterOperatorFamilyContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.AlterPolicyContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.AlterProcedureContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.AlterPublicationContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.AlterRenameViewContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.AlterRoutineContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.AlterRuleContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.AlterSchemaContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.AlterSequenceContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.AlterServerContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.AlterStatisticsContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.AlterSubscriptionContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.AlterSystemContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.AlterTableActionContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.AlterTableContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.AlterTablespaceContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.AlterTextSearchConfigurationContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.AlterTextSearchDictionaryContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.AlterTextSearchParserContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.AlterTextSearchTemplateContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.AlterTriggerContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.AlterTypeContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.AlterUserMappingContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.AlterViewContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.AnyNameContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.BackwardAllContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.BackwardContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.BackwardCountContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.CloseContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.ClusterContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.ColumnConstraintContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.ColumnDefinitionContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.ColumnElemContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.ColumnNameContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.ColumnrefContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.CommentContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.ConstraintClauseContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.CountContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.CreateAccessMethodContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.CreateAggregateContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.CreateCastContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.CreateCollationContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.CreateConversionContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.CreateDatabaseContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.CreateDefinitionClauseContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.CreateDefinitionContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.CreateDomainContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.CreateEventTriggerContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.CreateExtensionContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.CreateForeignDataWrapperContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.CreateForeignTableContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.CreateFunctionContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.CreateIndexContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.CreateLanguageContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.CreateMaterializedViewContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.CreateOperatorClassContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.CreateOperatorContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.CreateOperatorFamilyContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.CreatePolicyContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.CreateProcedureContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.CreatePublicationContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.CreateRuleContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.CreateSchemaContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.CreateSequenceContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.CreateServerContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.CreateStatisticsContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.CreateSubscriptionContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.CreateTableConstraintContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.CreateTableContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.CreateTablespaceContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.CreateTextSearchContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.CreateTransformContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.CreateTriggerContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.CreateTypeContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.CreateUserMappingContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.CreateViewContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.CursorNameContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.DeallocateContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.DeclareContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.DiscardContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.DropAccessMethodContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.DropAggregateContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.DropCastContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.DropCollationContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.DropColumnSpecificationContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.DropConstraintSpecificationContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.DropConversionContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.DropDatabaseContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.DropDomainContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.DropEventTriggerContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.DropExtensionContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.DropForeignDataWrapperContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.DropForeignTableContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.DropFunctionContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.DropGroupContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.DropIndexContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.DropLanguageContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.DropMaterializedViewContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.DropOperatorClassContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.DropOperatorContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.DropOperatorFamilyContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.DropOwnedContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.DropPolicyContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.DropProcedureContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.DropPublicationContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.DropRoutineContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.DropRuleContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.DropSchemaContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.DropSequenceContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.DropServerContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.DropStatisticsContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.DropSubscriptionContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.DropTableContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.DropTablespaceContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.DropTextSearchContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.DropTriggerContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.DropTypeContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.DropUserMappingContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.DropViewContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.FetchContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.FirstContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.ForeignKeyColumnNamesContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.ForwardAllContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.ForwardContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.ForwardCountContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.FuncArgExprContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.FunctionExprWindowlessContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.ImportForeignSchemaContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.IndexElemContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.IndexNameContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.IndexNamesContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.IndexParamsContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.KeyColumnNamesContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.LastContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.ListenContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.ModifyColumnSpecificationContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.ModifyConstraintSpecificationContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.MoveContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.NameContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.NameListContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.NextContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.NotifyStmtContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.OpenContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.PartElemContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.PrepareContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.PriorContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.QualifiedNameContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.RefreshMatViewStmtContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.ReindexContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.RelationExprContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.RelativeCountContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.RenameColumnSpecificationContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.RenameTableSpecificationContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.RepackContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.RepackOptionContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.SecurityLabelStmtContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.TableConstraintContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.TableConstraintOptionContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.TableConstraintUsingIndexContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.TableNameClauseContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.TableNamesClauseContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.TruncateTableContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.UnlistenContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.ValidateConstraintSpecificationContext;
import org.apache.shardingsphere.sql.parser.engine.postgresql.visitor.statement.PostgreSQLStatementVisitor;
import org.apache.shardingsphere.sql.parser.statement.core.enums.DirectionType;
import org.apache.shardingsphere.sql.parser.statement.core.extractor.ColumnExtractor;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.AlterDefinitionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.CreateDefinitionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.column.ColumnDefinitionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.column.alter.AddColumnDefinitionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.column.alter.DropColumnDefinitionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.column.alter.ModifyColumnDefinitionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.column.alter.RenameColumnSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.constraint.ConstraintDefinitionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.constraint.ConstraintSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.constraint.alter.AddConstraintDefinitionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.constraint.alter.DropConstraintDefinitionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.constraint.alter.ModifyConstraintDefinitionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.constraint.alter.ValidateConstraintDefinitionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.cursor.CursorNameSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.cursor.DirectionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.index.IndexNameSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.index.IndexSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.property.PropertiesSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.property.PropertySegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.routine.FunctionNameSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.table.RenameTableDefinitionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.table.SetSchemaDefinitionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.column.ColumnSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.ExpressionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.FunctionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.DataTypeSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.NameSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.OwnerSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.table.SimpleTableSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.table.TableNameSegment;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.CloseStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.CommentStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.CursorStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.DeallocateStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.ExecuteStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.FetchStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.MoveStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.PrepareStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.TruncateStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.collation.AlterCollationStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.collation.CreateCollationStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.collation.DropCollationStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.database.AlterDatabaseStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.database.CreateDatabaseStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.database.DropDatabaseStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.domain.AlterDomainStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.domain.CreateDomainStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.domain.DropDomainStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.function.AlterFunctionStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.function.CreateFunctionStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.function.DropFunctionStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.index.AlterIndexStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.index.CreateIndexStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.index.DropIndexStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.operator.AlterOperatorStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.operator.CreateOperatorStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.operator.DropOperatorStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.procedure.AlterProcedureStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.procedure.CreateProcedureStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.procedure.DropProcedureStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.schema.AlterSchemaStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.schema.CreateSchemaStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.schema.DropSchemaStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.sequence.AlterSequenceStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.sequence.CreateSequenceStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.sequence.DropSequenceStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.server.AlterServerStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.server.CreateServerStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.server.DropServerStatement;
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
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.type.CreateTypeStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.type.DropTypeStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.view.AlterMaterializedViewStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.view.AlterViewStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.view.CreateMaterializedViewStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.view.CreateViewStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.view.DropMaterializedViewStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.view.DropViewStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.view.RefreshMatViewStmtStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dml.DeleteStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dml.InsertStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dml.MergeStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dml.SelectStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dml.UpdateStatement;
import org.apache.shardingsphere.sql.parser.statement.core.value.collection.CollectionValue;
import org.apache.shardingsphere.sql.parser.statement.core.value.identifier.IdentifierValue;
import org.apache.shardingsphere.sql.parser.statement.core.value.literal.impl.NumberLiteralValue;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.PostgreSQLAlterDefaultPrivilegesStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.PostgreSQLAlterLargeObjectStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.PostgreSQLAlterOperatorClassStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.PostgreSQLAlterOperatorFamilyStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.PostgreSQLAlterSystemStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.PostgreSQLAlterUserMappingStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.PostgreSQLClusterStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.PostgreSQLCreateOperatorClassStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.PostgreSQLCreateOperatorFamilyStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.PostgreSQLCreateTransformStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.PostgreSQLCreateUserMappingStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.PostgreSQLDiscardStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.PostgreSQLDropOperatorClassStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.PostgreSQLDropOperatorFamilyStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.PostgreSQLDropOwnedStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.PostgreSQLDropUserMappingStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.PostgreSQLImportForeignSchemaStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.PostgreSQLListenStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.PostgreSQLNotifyStmtStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.PostgreSQLOpenStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.PostgreSQLRepackStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.PostgreSQLSecurityLabelStmtStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.PostgreSQLUnlistenStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.accessmethod.PostgreSQLCreateAccessMethodStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.accessmethod.PostgreSQLDropAccessMethodStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.aggregate.PostgreSQLAlterAggregateStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.aggregate.PostgreSQLCreateAggregateStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.aggregate.PostgreSQLDropAggregateStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.cast.PostgreSQLCreateCastStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.cast.PostgreSQLDropCastStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.conversion.PostgreSQLAlterConversionStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.conversion.PostgreSQLCreateConversionStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.conversion.PostgreSQLDropConversionStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.event.PostgreSQLAlterEventTriggerStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.event.PostgreSQLCreateEventTriggerStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.event.PostgreSQLDropEventTriggerStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.extension.PostgreSQLAlterExtensionStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.extension.PostgreSQLCreateExtensionStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.extension.PostgreSQLDropExtensionStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.foreigndata.PostgreSQLAlterForeignDataWrapperStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.foreigndata.PostgreSQLCreateForeignDataWrapperStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.foreigndata.PostgreSQLDropForeignDataWrapperStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.foreigntable.PostgreSQLAlterForeignTableStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.foreigntable.PostgreSQLCreateForeignTableStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.foreigntable.PostgreSQLDropForeignTableStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.group.PostgreSQLAlterGroupStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.group.PostgreSQLDropGroupStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.index.PostgreSQLReindexStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.language.PostgreSQLAlterLanguageStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.language.PostgreSQLCreateLanguageStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.language.PostgreSQLDropLanguageStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.policy.PostgreSQLAlterPolicyStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.policy.PostgreSQLCreatePolicyStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.policy.PostgreSQLDropPolicyStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.publication.PostgreSQLAlterPublicationStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.publication.PostgreSQLCreatePublicationStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.publication.PostgreSQLDropPublicationStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.routine.PostgreSQLAlterRoutineStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.routine.PostgreSQLDropRoutineStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.rule.PostgreSQLAlterRuleStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.rule.PostgreSQLCreateRuleStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.rule.PostgreSQLDropRuleStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.statistics.PostgreSQLAlterStatisticsStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.statistics.PostgreSQLCreateStatisticsStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.statistics.PostgreSQLDropStatisticsStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.subscription.PostgreSQLAlterSubscriptionStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.subscription.PostgreSQLCreateSubscriptionStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.subscription.PostgreSQLDropSubscriptionStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.textsearch.PostgreSQLAlterTextSearchStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.textsearch.PostgreSQLCreateTextSearchStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.ddl.textsearch.PostgreSQLDropTextSearchStatement;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 将方言语法树上匹配的规则节点转换为框架可消费的解析结果。例如 {@link #visitCreateTable} 处理 {@code CreateTable} 语法分支。
 * DDL statement visitor for PostgreSQL.
 */
public final class PostgreSQLDDLStatementVisitor extends PostgreSQLStatementVisitor implements DDLStatementVisitor {
    
    public PostgreSQLDDLStatementVisitor(final DatabaseType databaseType) {
        super(databaseType);
    }
    
    /**
     * 访问 {@code CreateTable} 语法节点，返回 {@code ASTNode} 供上层访问器组合.
     */
    @SuppressWarnings("unchecked")
    @Override
    public ASTNode visitCreateTable(final CreateTableContext ctx) {
        Collection<ColumnDefinitionSegment> columnDefinitions = new LinkedList<>();
        Collection<ConstraintDefinitionSegment> constraintDefinitions = new LinkedList<>();
        if (null != ctx.createDefinitionClause()) {
            CollectionValue<CreateDefinitionSegment> createDefinitions = (CollectionValue<CreateDefinitionSegment>) visit(ctx.createDefinitionClause());
            for (CreateDefinitionSegment each : createDefinitions.getValue()) {
                if (each instanceof ColumnDefinitionSegment) {
                    columnDefinitions.add((ColumnDefinitionSegment) each);
                } else if (each instanceof ConstraintDefinitionSegment) {
                    constraintDefinitions.add((ConstraintDefinitionSegment) each);
                }
            }
        }
        List<ColumnSegment> columns = Collections.emptyList();
        if (null != ctx.columnNames()) {
            columns = new ArrayList<>(ctx.columnNames().columnName().size());
            for (ColumnNameContext each : ctx.columnNames().columnName()) {
                columns.add((ColumnSegment) visit(each));
            }
        }
        SelectStatement selectStatement = null == ctx.select() ? null : (SelectStatement) visit(ctx.select());
        CreateTableStatement result = CreateTableStatement.builder()
                .databaseType(getDatabaseType())
                .table((SimpleTableSegment) visit(ctx.tableName()))
                .ifNotExists(null != ctx.ifNotExists())
                .selectStatement(selectStatement)
                .executeStatement(null == ctx.executeStmt() ? null : (ExecuteStatement) visit(ctx.executeStmt()))
                .columns(columns)
                .columnDefinitions(columnDefinitions)
                .constraintDefinitions(constraintDefinitions)
                .build();
        if (null != selectStatement) {
            result.addParameterMarkers(selectStatement.getParameterMarkers());
        }
        if (result.getExecuteStatement().isPresent()) {
            result.addParameterMarkers(result.getExecuteStatement().get().getParameterMarkers());
        }
        appendExpressionColumns(ctx, result.getColumnReferences());
        return result;
    }
    
    /**
     * 满足 {@code isReferencedForeignKeyColumns(expression)}时提前结束本次处理.
     *
     * @param expression 表达式
     * @param columns 列集合
     */
    private void appendExpressionColumns(final ParseTree expression, final Collection<ColumnSegment> columns) {
        if (isReferencedForeignKeyColumns(expression)) {
            return;
        }
        if (expression instanceof ColumnNameContext) {
            columns.add((ColumnSegment) visit(expression));
            return;
        }
        if (expression instanceof IndexElemContext && null != ((IndexElemContext) expression).colId()) {
            IndexElemContext indexElement = (IndexElemContext) expression;
            columns.add(new ColumnSegment(indexElement.colId().start.getStartIndex(), indexElement.colId().stop.getStopIndex(), createIdentifierValue(indexElement.colId().getText())));
            return;
        }
        if (expression instanceof PartElemContext && null != ((PartElemContext) expression).colId()) {
            PartElemContext partitionElement = (PartElemContext) expression;
            columns.add(new ColumnSegment(partitionElement.colId().start.getStartIndex(), partitionElement.colId().stop.getStopIndex(), createIdentifierValue(partitionElement.colId().getText())));
            return;
        }
        if (expression instanceof ColumnrefContext) {
            columns.addAll(ColumnExtractor.extract((ExpressionSegment) visit(expression)));
            return;
        }
        for (int index = 0; index < expression.getChildCount(); index++) {
            appendExpressionColumns(expression.getChild(index), columns);
        }
    }
    
    private boolean isReferencedForeignKeyColumns(final ParseTree expression) {
        return expression instanceof ForeignKeyColumnNamesContext && (!(expression.getParent() instanceof TableConstraintOptionContext)
                || ((TableConstraintOptionContext) expression.getParent()).foreignKeyColumnNames().indexOf(expression) > 0);
    }
    
    /**
     * 访问 {@code CreateDefinitionClause} 语法节点。本方法内可定位到 {@code CollectionValue} 的构造表达式.
     */
    @Override
    public ASTNode visitCreateDefinitionClause(final CreateDefinitionClauseContext ctx) {
        CollectionValue<CreateDefinitionSegment> result = new CollectionValue<>();
        for (CreateDefinitionContext each : ctx.createDefinition()) {
            if (null != each.columnDefinition()) {
                result.getValue().add((ColumnDefinitionSegment) visit(each.columnDefinition()));
            }
            if (null != each.createTableConstraint()) {
                result.getValue().add((ConstraintDefinitionSegment) visit(each.createTableConstraint()));
            }
        }
        return result;
    }
    
    /**
     * 访问 {@code AlterTable} 语法节点，返回 {@code ASTNode} 供上层访问器组合.
     */
    @SuppressWarnings("unchecked")
    @Override
    public ASTNode visitAlterTable(final AlterTableContext ctx) {
        AlterTableStatement.AlterTableStatementBuilder result = AlterTableStatement.builder().databaseType(getDatabaseType()).table((SimpleTableSegment) visit(ctx.tableNameClause().tableName()));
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
                } else if (each instanceof ValidateConstraintDefinitionSegment) {
                    result.validateConstraintDefinition((ValidateConstraintDefinitionSegment) each);
                } else if (each instanceof ModifyConstraintDefinitionSegment) {
                    result.modifyConstraintDefinition((ModifyConstraintDefinitionSegment) each);
                } else if (each instanceof DropConstraintDefinitionSegment) {
                    result.dropConstraintDefinition((DropConstraintDefinitionSegment) each);
                } else if (each instanceof RenameTableDefinitionSegment) {
                    result.renameTable(((RenameTableDefinitionSegment) each).getRenameTable());
                } else if (each instanceof RenameColumnSegment) {
                    result.renameColumnDefinition((RenameColumnSegment) each);
                } else if (each instanceof SetSchemaDefinitionSegment) {
                    result.setSchemaDefinition((SetSchemaDefinitionSegment) each);
                }
            }
        }
        return result.build();
    }
    
    /**
     * 访问 {@code AlterAggregate} 语法节点，构造 {@code PostgreSQLAlterAggregateStatement}.
     */
    @Override
    public ASTNode visitAlterAggregate(final AlterAggregateContext ctx) {
        return new PostgreSQLAlterAggregateStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code AlterCollation} 语法节点，构造 {@code AlterCollationStatement}.
     */
    @Override
    public ASTNode visitAlterCollation(final AlterCollationContext ctx) {
        return new AlterCollationStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code AlterDefaultPrivileges} 语法节点，构造 {@code PostgreSQLAlterDefaultPrivilegesStatement}.
     */
    @Override
    public ASTNode visitAlterDefaultPrivileges(final AlterDefaultPrivilegesContext ctx) {
        return new PostgreSQLAlterDefaultPrivilegesStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code AlterForeignDataWrapper} 语法节点，构造 {@code PostgreSQLAlterForeignDataWrapperStatement}.
     */
    @Override
    public ASTNode visitAlterForeignDataWrapper(final AlterForeignDataWrapperContext ctx) {
        return new PostgreSQLAlterForeignDataWrapperStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code AlterDefinitionClause} 语法节点。本方法内可定位到 {@code CollectionValue}、{@code SetSchemaDefinitionSegment} 的构造表达式.
     */
    @Override
    public ASTNode visitAlterDefinitionClause(final AlterDefinitionClauseContext ctx) {
        CollectionValue<AlterDefinitionSegment> result = new CollectionValue<>();
        if (null != ctx.alterTableActions()) {
            result.getValue().addAll(ctx.alterTableActions().alterTableAction().stream().flatMap(each -> getAlterDefinitionSegments(each).stream()).collect(Collectors.toList()));
        }
        if (null != ctx.renameColumnSpecification()) {
            result.getValue().add((RenameColumnSegment) visit(ctx.renameColumnSpecification()));
        }
        if (null != ctx.renameTableSpecification()) {
            result.getValue().add((RenameTableDefinitionSegment) visit(ctx.renameTableSpecification()));
        }
        if (null != ctx.SCHEMA()) {
            SetSchemaDefinitionSegment setSchemaDefinition = new SetSchemaDefinitionSegment(ctx.start.getStartIndex(), ctx.stop.getStopIndex());
            setSchemaDefinition.setSchemaName((IdentifierValue) visit(ctx.name()));
            result.getValue().add(setSchemaDefinition);
        }
        return result;
    }
    
    /**
     * 取得变更定义片段集合.
     *
     * @param ctx 当前语法规则的解析上下文
     * @return 变更定义片段集合
     */
    @SuppressWarnings("unchecked")
    private Collection<AlterDefinitionSegment> getAlterDefinitionSegments(final AlterTableActionContext ctx) {
        Collection<AlterDefinitionSegment> result = new LinkedList<>();
        if (null != ctx.addColumnSpecification()) {
            result.addAll(((CollectionValue<AddColumnDefinitionSegment>) visit(ctx.addColumnSpecification())).getValue());
        }
        if (null != ctx.addConstraintSpecification() && null != ctx.addConstraintSpecification().tableConstraint()) {
            result.add((AddConstraintDefinitionSegment) visit(ctx.addConstraintSpecification()));
        }
        if (null != ctx.validateConstraintSpecification()) {
            result.add((ValidateConstraintDefinitionSegment) visit(ctx.validateConstraintSpecification()));
        }
        if (null != ctx.modifyColumnSpecification()) {
            result.add((ModifyColumnDefinitionSegment) visit(ctx.modifyColumnSpecification()));
        }
        if (null != ctx.modifyConstraintSpecification()) {
            result.add((ModifyConstraintDefinitionSegment) visit(ctx.modifyConstraintSpecification()));
        }
        if (null != ctx.dropColumnSpecification()) {
            result.add((DropColumnDefinitionSegment) visit(ctx.dropColumnSpecification()));
        }
        if (null != ctx.dropConstraintSpecification()) {
            result.add((DropConstraintDefinitionSegment) visit(ctx.dropConstraintSpecification()));
        }
        return result;
    }
    
    /**
     * 访问 {@code AlterForeignTable} 语法节点，构造 {@code PostgreSQLAlterForeignTableStatement}.
     */
    @Override
    public ASTNode visitAlterForeignTable(final AlterForeignTableContext ctx) {
        return new PostgreSQLAlterForeignTableStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code DropForeignTable} 语法节点，构造 {@code PostgreSQLDropForeignTableStatement}.
     */
    @Override
    public ASTNode visitDropForeignTable(final DropForeignTableContext ctx) {
        return new PostgreSQLDropForeignTableStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code AlterGroup} 语法节点，构造 {@code PostgreSQLAlterGroupStatement}.
     */
    @Override
    public ASTNode visitAlterGroup(final AlterGroupContext ctx) {
        return new PostgreSQLAlterGroupStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code AlterMaterializedView} 语法节点，构造 {@code AlterMaterializedViewStatement}.
     */
    @Override
    public ASTNode visitAlterMaterializedView(final AlterMaterializedViewContext ctx) {
        return new AlterMaterializedViewStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code AlterOperator} 语法节点，构造 {@code AlterOperatorStatement}.
     */
    @Override
    public ASTNode visitAlterOperator(final AlterOperatorContext ctx) {
        return new AlterOperatorStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code AddConstraintSpecification} 语法节点，构造 {@code AddConstraintDefinitionSegment}.
     */
    @Override
    public ASTNode visitAddConstraintSpecification(final AddConstraintSpecificationContext ctx) {
        return new AddConstraintDefinitionSegment(ctx.getStart().getStartIndex(), ctx.getStop().getStopIndex(), (ConstraintDefinitionSegment) visit(ctx.tableConstraint()));
    }
    
    /**
     * 访问 {@code ValidateConstraintSpecification} 语法节点，构造 {@code ValidateConstraintDefinitionSegment}.
     */
    @Override
    public ASTNode visitValidateConstraintSpecification(final ValidateConstraintSpecificationContext ctx) {
        return new ValidateConstraintDefinitionSegment(ctx.getStart().getStartIndex(), ctx.getStop().getStopIndex(), (ConstraintSegment) visit(ctx.constraintName()));
    }
    
    /**
     * 访问 {@code ModifyConstraintSpecification} 语法节点，构造 {@code ModifyConstraintDefinitionSegment}.
     */
    @Override
    public ASTNode visitModifyConstraintSpecification(final ModifyConstraintSpecificationContext ctx) {
        return new ModifyConstraintDefinitionSegment(ctx.getStart().getStartIndex(), ctx.getStop().getStopIndex(), (ConstraintSegment) visit(ctx.constraintName()));
    }
    
    /**
     * 访问 {@code DropConstraintSpecification} 语法节点，构造 {@code DropConstraintDefinitionSegment}.
     */
    @Override
    public ASTNode visitDropConstraintSpecification(final DropConstraintSpecificationContext ctx) {
        return new DropConstraintDefinitionSegment(ctx.getStart().getStartIndex(), ctx.getStop().getStopIndex(), (ConstraintSegment) visit(ctx.constraintName()));
    }
    
    /**
     * 访问 {@code AlterDomain} 语法节点，构造 {@code AlterDomainStatement}.
     */
    @Override
    public ASTNode visitAlterDomain(final AlterDomainContext ctx) {
        return new AlterDomainStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code AlterPolicy} 语法节点，构造 {@code PostgreSQLAlterPolicyStatement}.
     */
    @Override
    public ASTNode visitAlterPolicy(final AlterPolicyContext ctx) {
        return new PostgreSQLAlterPolicyStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code AlterPublication} 语法节点，构造 {@code PostgreSQLAlterPublicationStatement}.
     */
    @Override
    public ASTNode visitAlterPublication(final AlterPublicationContext ctx) {
        return new PostgreSQLAlterPublicationStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code AlterSubscription} 语法节点，构造 {@code PostgreSQLAlterSubscriptionStatement}.
     */
    @Override
    public ASTNode visitAlterSubscription(final AlterSubscriptionContext ctx) {
        return new PostgreSQLAlterSubscriptionStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code AlterTrigger} 语法节点，构造 {@code AlterTriggerStatement}.
     */
    @Override
    public ASTNode visitAlterTrigger(final AlterTriggerContext ctx) {
        return new AlterTriggerStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code AlterType} 语法节点，构造 {@code AlterTypeStatement}.
     */
    @Override
    public ASTNode visitAlterType(final AlterTypeContext ctx) {
        return new AlterTypeStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code RenameTableSpecification} 语法节点，构造 {@code RenameTableDefinitionSegment}、{@code TableNameSegment}.
     */
    @Override
    public ASTNode visitRenameTableSpecification(final RenameTableSpecificationContext ctx) {
        RenameTableDefinitionSegment result = new RenameTableDefinitionSegment(ctx.start.getStartIndex(), ctx.stop.getStopIndex());
        TableNameSegment tableName = new TableNameSegment(ctx.identifier().start.getStartIndex(), ctx.identifier().stop.getStopIndex(), (IdentifierValue) visit(ctx.identifier()));
        result.setRenameTable(new SimpleTableSegment(tableName));
        return result;
    }
    
    /**
     * 访问 {@code AddColumnSpecification} 语法节点。本方法内可定位到 {@code CollectionValue}、{@code AddColumnDefinitionSegment} 的构造表达式.
     */
    @Override
    public ASTNode visitAddColumnSpecification(final AddColumnSpecificationContext ctx) {
        CollectionValue<AddColumnDefinitionSegment> result = new CollectionValue<>();
        ColumnDefinitionContext columnDefinition = ctx.columnDefinition();
        if (null != columnDefinition) {
            AddColumnDefinitionSegment addColumnDefinition = new AddColumnDefinitionSegment(
                    ctx.columnDefinition().getStart().getStartIndex(), columnDefinition.getStop().getStopIndex(), Collections.singleton((ColumnDefinitionSegment) visit(columnDefinition)));
            addColumnDefinition.setIfNotExists(null != ctx.ifNotExists());
            result.getValue().add(addColumnDefinition);
        }
        return result;
    }
    
    /**
     * 访问 {@code ColumnDefinition} 语法节点。本方法内可定位到 {@code ColumnDefinitionSegment} 的构造表达式.
     */
    @Override
    public ASTNode visitColumnDefinition(final ColumnDefinitionContext ctx) {
        ColumnSegment column = (ColumnSegment) visit(ctx.columnName());
        DataTypeSegment dataType = (DataTypeSegment) visit(ctx.dataType());
        boolean isPrimaryKey = ctx.columnConstraint().stream().anyMatch(each -> null != each.columnConstraintOption() && null != each.columnConstraintOption().primaryKey());
        boolean isNotNull = ctx.columnConstraint().stream().anyMatch(each -> null != each.columnConstraintOption().NOT() && null != each.columnConstraintOption().NULL());
        ColumnDefinitionSegment result = new ColumnDefinitionSegment(ctx.getStart().getStartIndex(), ctx.getStop().getStopIndex(), column, dataType, isPrimaryKey, isNotNull, getText(ctx));
        for (ColumnConstraintContext each : ctx.columnConstraint()) {
            if (null != each.columnConstraintOption().tableName()) {
                result.getReferencedTables().add((SimpleTableSegment) visit(each.columnConstraintOption().tableName()));
            }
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
     * 访问 {@code TableConstraintUsingIndex} 语法节点。本方法内可定位到 {@code ConstraintDefinitionSegment} 的构造表达式.
     */
    @Override
    public ASTNode visitTableConstraintUsingIndex(final TableConstraintUsingIndexContext ctx) {
        ConstraintDefinitionSegment result = new ConstraintDefinitionSegment(ctx.getStart().getStartIndex(), ctx.getStop().getStopIndex());
        if (null != ctx.constraintName()) {
            result.setConstraintName((ConstraintSegment) visit(ctx.constraintName()));
        }
        if (null != ctx.indexName()) {
            result.setIndexName((IndexSegment) visit(ctx.indexName()));
        }
        return result;
    }
    
    /**
     * 访问 {@code CreateTableConstraint} 语法节点，返回 {@code ASTNode} 供上层访问器组合.
     */
    @Override
    public ASTNode visitCreateTableConstraint(final CreateTableConstraintContext ctx) {
        return createConstraintDefinitionSegment(ctx.getStart().getStartIndex(), ctx.getStop().getStopIndex(), ctx.constraintClause(), ctx.tableConstraintOption());
    }
    
    /**
     * 访问 {@code TableConstraint} 语法节点，返回 {@code ASTNode} 供上层访问器组合.
     */
    @Override
    public ASTNode visitTableConstraint(final TableConstraintContext ctx) {
        return createConstraintDefinitionSegment(ctx.getStart().getStartIndex(), ctx.getStop().getStopIndex(), ctx.constraintClause(), ctx.tableConstraintOption());
    }
    
    /**
     * 创建约束定义片段.
     *
     * @param startIndex 片段起始位置
     * @param stopIndex 片段结束位置
     * @param constraintClause constraint clause
     * @param option 选项
     * @return 结果
     */
    private ConstraintDefinitionSegment createConstraintDefinitionSegment(final int startIndex, final int stopIndex,
                                                                          final ConstraintClauseContext constraintClause, final TableConstraintOptionContext option) {
        ConstraintDefinitionSegment result = new ConstraintDefinitionSegment(startIndex, stopIndex);
        if (null != constraintClause) {
            result.setConstraintName((ConstraintSegment) visit(constraintClause.constraintName()));
        }
        if (null != option.primaryKey()) {
            for (ColumnNameContext each : option.keyColumnNames().columnName()) {
                result.getPrimaryKeyColumns().add((ColumnSegment) visit(each));
            }
        }
        if (null != option.FOREIGN()) {
            result.setReferencedTable((SimpleTableSegment) visit(option.tableName()));
            if (option.foreignKeyColumnNames().size() > 1) {
                for (ColumnNameContext each : option.foreignKeyColumnNames(1).columnName()) {
                    result.getReferencedColumns().add((ColumnSegment) visit(each));
                }
            }
        }
        appendExpressionColumns(option, result.getColumnReferences());
        return result;
    }
    
    /**
     * 访问 {@code KeyColumnNames} 语法节点。本方法内可定位到 {@code CollectionValue} 的构造表达式.
     */
    @Override
    public ASTNode visitKeyColumnNames(final KeyColumnNamesContext ctx) {
        CollectionValue<ColumnSegment> result = new CollectionValue<>();
        for (ColumnNameContext each : ctx.columnName()) {
            result.getValue().add((ColumnSegment) visit(each));
        }
        return result;
    }
    
    /**
     * 访问 {@code ModifyColumnSpecification} 语法节点。本方法内可定位到 {@code ColumnDefinitionSegment}、{@code ModifyColumnDefinitionSegment} 的构造表达式.
     */
    @Override
    public ASTNode visitModifyColumnSpecification(final ModifyColumnSpecificationContext ctx) {
        // TODO visit pk and table ref
        ColumnSegment column = (ColumnSegment) visit(ctx.modifyColumn().columnName());
        DataTypeSegment dataType = null == ctx.dataType() ? null : (DataTypeSegment) visit(ctx.dataType());
        boolean isNotNull = null != ctx.SET() && null != ctx.NOT() && null != ctx.NULL();
        ColumnDefinitionSegment columnDefinition = new ColumnDefinitionSegment(ctx.getStart().getStartIndex(), ctx.getStop().getStopIndex(), column, dataType, false, isNotNull, getText(ctx));
        return new ModifyColumnDefinitionSegment(ctx.getStart().getStartIndex(), ctx.getStop().getStopIndex(), columnDefinition);
    }
    
    /**
     * 访问 {@code DropColumnSpecification} 语法节点，构造 {@code DropColumnDefinitionSegment}.
     */
    @Override
    public ASTNode visitDropColumnSpecification(final DropColumnSpecificationContext ctx) {
        DropColumnDefinitionSegment result = new DropColumnDefinitionSegment(ctx.getStart().getStartIndex(), ctx.getStop().getStopIndex(),
                Collections.singleton((ColumnSegment) visit(ctx.columnName())));
        result.setIfExists(null != ctx.ifExists());
        return result;
    }
    
    /**
     * 访问 {@code RenameColumnSpecification} 语法节点，构造 {@code RenameColumnSegment}.
     */
    @Override
    public ASTNode visitRenameColumnSpecification(final RenameColumnSpecificationContext ctx) {
        return new RenameColumnSegment(ctx.getStart().getStartIndex(), ctx.getStop().getStopIndex(), (ColumnSegment) visit(ctx.columnName(0)), (ColumnSegment) visit(ctx.columnName(1)));
    }
    
    /**
     * 访问 {@code DropTable} 语法节点，构造 {@code DropTableStatement}.
     */
    @SuppressWarnings("unchecked")
    @Override
    public ASTNode visitDropTable(final DropTableContext ctx) {
        boolean containsCascade = null != ctx.dropTableOpt() && null != ctx.dropTableOpt().CASCADE();
        return new DropTableStatement(getDatabaseType(), ((CollectionValue<SimpleTableSegment>) visit(ctx.tableNames())).getValue(), null != ctx.ifExists(), containsCascade);
    }
    
    /**
     * 访问 {@code TruncateTable} 语法节点。本方法内可定位到 {@code TruncateStatement} 的构造表达式.
     */
    @Override
    public ASTNode visitTruncateTable(final TruncateTableContext ctx) {
        Collection<SimpleTableSegment> tables = new ArrayList<>(ctx.relationExprList().relationExpr().size());
        for (RelationExprContext each : ctx.relationExprList().relationExpr()) {
            tables.add((SimpleTableSegment) visit(each.qualifiedName()));
        }
        return new TruncateStatement(getDatabaseType(), tables, Collections.emptyList());
    }
    
    /**
     * 访问 {@code DropPolicy} 语法节点，构造 {@code PostgreSQLDropPolicyStatement}.
     */
    @Override
    public ASTNode visitDropPolicy(final DropPolicyContext ctx) {
        return new PostgreSQLDropPolicyStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code DropRule} 语法节点，构造 {@code PostgreSQLDropRuleStatement}.
     */
    @Override
    public ASTNode visitDropRule(final DropRuleContext ctx) {
        return new PostgreSQLDropRuleStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code DropStatistics} 语法节点，构造 {@code PostgreSQLDropStatisticsStatement}.
     */
    @Override
    public ASTNode visitDropStatistics(final DropStatisticsContext ctx) {
        return new PostgreSQLDropStatisticsStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code DropPublication} 语法节点，构造 {@code PostgreSQLDropPublicationStatement}.
     */
    @Override
    public ASTNode visitDropPublication(final DropPublicationContext ctx) {
        return new PostgreSQLDropPublicationStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code DropSubscription} 语法节点，构造 {@code PostgreSQLDropSubscriptionStatement}.
     */
    @Override
    public ASTNode visitDropSubscription(final DropSubscriptionContext ctx) {
        return new PostgreSQLDropSubscriptionStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code CreateIndex} 语法节点，返回 {@code ASTNode} 供上层访问器组合.
     */
    @SuppressWarnings("unchecked")
    @Override
    public ASTNode visitCreateIndex(final CreateIndexContext ctx) {
        CreateIndexStatement result = CreateIndexStatement.builder()
                .databaseType(getDatabaseType())
                .ifNotExists(null != ctx.ifNotExists())
                .table((SimpleTableSegment) visit(ctx.tableName()))
                .columns(((CollectionValue<ColumnSegment>) visit(ctx.indexParams())).getValue())
                .index(null == ctx.indexName() ? null : (IndexSegment) visit(ctx.indexName()))
                .anonymousIndexStartIndex(null == ctx.indexName() ? ctx.ON().getSymbol().getStartIndex() - 1 : null)
                .build();
        appendExpressionColumns(ctx, result.getColumnReferences());
        return result;
    }
    
    /**
     * 访问 {@code IndexParams} 语法节点。本方法内可定位到 {@code CollectionValue}、{@code ColumnSegment} 的构造表达式.
     */
    @Override
    public ASTNode visitIndexParams(final IndexParamsContext ctx) {
        CollectionValue<ColumnSegment> result = new CollectionValue<>();
        for (IndexElemContext each : ctx.indexElem()) {
            if (null != each.colId()) {
                result.getValue().add(new ColumnSegment(each.colId().start.getStartIndex(), each.colId().stop.getStopIndex(), createIdentifierValue(each.colId().getText())));
            }
            if (null != each.functionExprWindowless()) {
                appendExpressionColumns(each.functionExprWindowless(), result.getValue());
            }
        }
        return result;
    }
    
    /**
     * 访问 {@code FunctionExprWindowless} 语法节点。本方法内可定位到 {@code FunctionSegment} 的构造表达式.
     */
    @Override
    public ASTNode visitFunctionExprWindowless(final FunctionExprWindowlessContext ctx) {
        if (null != ctx.jsonAggregateFunction()) {
            return visit(ctx.jsonAggregateFunction());
        }
        if (null == ctx.funcApplication()) {
            return visit(ctx.functionExprCommonSubexpr());
        }
        FunctionSegment result = new FunctionSegment(ctx.getStart().getStartIndex(), ctx.getStop().getStopIndex(), ctx.funcApplication().funcName().getText(), getOriginalText(ctx));
        if (null != ctx.funcApplication().funcArgList()) {
            result.getParameters().addAll(getExpressions(ctx.funcApplication().funcArgList().funcArgExpr()));
        }
        return result;
    }
    
    /**
     * {@code aExprContexts}为空时返回 {@code Collections.emptyList()}.
     *
     * @param aExprContexts a expr contexts
     * @return 表达式集合
     */
    private Collection<ExpressionSegment> getExpressions(final Collection<FuncArgExprContext> aExprContexts) {
        if (null == aExprContexts) {
            return Collections.emptyList();
        }
        Collection<ExpressionSegment> result = new ArrayList<>(aExprContexts.size());
        for (FuncArgExprContext each : aExprContexts) {
            result.add((ExpressionSegment) visit(each.aExpr()));
        }
        return result;
    }
    
    /**
     * 访问 {@code AlterIndex} 语法节点。本方法内可定位到 {@code AlterIndexStatement} 的构造表达式.
     */
    @Override
    public ASTNode visitAlterIndex(final AlterIndexContext ctx) {
        IndexSegment renameIndex = null == ctx.alterIndexDefinitionClause().renameIndexSpecification()
                ? null
                : (IndexSegment) visit(ctx.alterIndexDefinitionClause().renameIndexSpecification().indexName());
        return new AlterIndexStatement(getDatabaseType(), createIndexSegment((SimpleTableSegment) visit(ctx.qualifiedName())), renameIndex, null);
    }
    
    /**
     * 创建索引片段.构造过程使用 {@link IndexNameSegment}.
     *
     * @param tableSegment 表片段
     * @return 结果
     */
    private IndexSegment createIndexSegment(final SimpleTableSegment tableSegment) {
        IndexNameSegment indexName = new IndexNameSegment(tableSegment.getTableName().getStartIndex(), tableSegment.getTableName().getStopIndex(), tableSegment.getTableName().getIdentifier());
        IndexSegment result = new IndexSegment(tableSegment.getStartIndex(), tableSegment.getStopIndex(), indexName);
        tableSegment.getOwner().ifPresent(result::setOwner);
        return result;
    }
    
    /**
     * 访问 {@code DropIndex} 语法节点，返回 {@code ASTNode} 供上层访问器组合.
     */
    @SuppressWarnings("unchecked")
    @Override
    public ASTNode visitDropIndex(final DropIndexContext ctx) {
        return DropIndexStatement.builder()
                .databaseType(getDatabaseType())
                .ifExists(null != ctx.ifExists())
                .indexes(createIndexSegments(((CollectionValue<SimpleTableSegment>) visit(ctx.qualifiedNameList())).getValue()))
                .build();
    }
    
    /**
     * 创建索引片段集合.
     *
     * @param tableSegments 表片段集合
     * @return 结果
     */
    private Collection<IndexSegment> createIndexSegments(final Collection<SimpleTableSegment> tableSegments) {
        Collection<IndexSegment> result = new LinkedList<>();
        for (SimpleTableSegment each : tableSegments) {
            result.add(createIndexSegment(each));
        }
        return result;
    }
    
    /**
     * 访问 {@code IndexNames} 语法节点。本方法内可定位到 {@code CollectionValue} 的构造表达式.
     */
    @Override
    public ASTNode visitIndexNames(final IndexNamesContext ctx) {
        CollectionValue<IndexSegment> result = new CollectionValue<>();
        for (IndexNameContext each : ctx.indexName()) {
            result.getValue().add((IndexSegment) visit(each));
        }
        return result;
    }
    
    /**
     * 将 {@code TableNameClause} 分支交给 {@code visit} 处理.
     */
    @Override
    public ASTNode visitTableNameClause(final TableNameClauseContext ctx) {
        return visit(ctx.tableName());
    }
    
    /**
     * 访问 {@code TableNamesClause} 语法节点。本方法内可定位到 {@code CollectionValue} 的构造表达式.
     */
    @Override
    public ASTNode visitTableNamesClause(final TableNamesClauseContext ctx) {
        Collection<SimpleTableSegment> tableSegments = new LinkedList<>();
        for (int i = 0; i < ctx.tableNameClause().size(); i++) {
            tableSegments.add((SimpleTableSegment) visit(ctx.tableNameClause(i)));
        }
        CollectionValue<SimpleTableSegment> result = new CollectionValue<>();
        result.getValue().addAll(tableSegments);
        return result;
    }
    
    /**
     * 访问 {@code AlterFunction} 语法节点，构造 {@code AlterFunctionStatement}.
     */
    @Override
    public ASTNode visitAlterFunction(final AlterFunctionContext ctx) {
        return new AlterFunctionStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code AlterProcedure} 语法节点，构造 {@code AlterProcedureStatement}.
     */
    @Override
    public ASTNode visitAlterProcedure(final AlterProcedureContext ctx) {
        return new AlterProcedureStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code CreateStatistics} 语法节点，构造 {@code PostgreSQLCreateStatisticsStatement}.
     */
    @Override
    public ASTNode visitCreateStatistics(final CreateStatisticsContext ctx) {
        return new PostgreSQLCreateStatisticsStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code CreateSubscription} 语法节点，构造 {@code PostgreSQLCreateSubscriptionStatement}.
     */
    @Override
    public ASTNode visitCreateSubscription(final CreateSubscriptionContext ctx) {
        return new PostgreSQLCreateSubscriptionStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code CreateOperatorClass} 语法节点，构造 {@code PostgreSQLCreateOperatorClassStatement}.
     */
    @Override
    public ASTNode visitCreateOperatorClass(final CreateOperatorClassContext ctx) {
        return new PostgreSQLCreateOperatorClassStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code AlterOperatorClass} 语法节点，构造 {@code PostgreSQLAlterOperatorClassStatement}.
     */
    @Override
    public ASTNode visitAlterOperatorClass(final AlterOperatorClassContext ctx) {
        return new PostgreSQLAlterOperatorClassStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code CreateOperatorFamily} 语法节点，构造 {@code PostgreSQLCreateOperatorFamilyStatement}.
     */
    @Override
    public ASTNode visitCreateOperatorFamily(final CreateOperatorFamilyContext ctx) {
        return new PostgreSQLCreateOperatorFamilyStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code AlterOperatorFamily} 语法节点，构造 {@code PostgreSQLAlterOperatorFamilyStatement}.
     */
    @Override
    public ASTNode visitAlterOperatorFamily(final AlterOperatorFamilyContext ctx) {
        return new PostgreSQLAlterOperatorFamilyStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code AlterEventTrigger} 语法节点，构造 {@code PostgreSQLAlterEventTriggerStatement}.
     */
    @Override
    public ASTNode visitAlterEventTrigger(final AlterEventTriggerContext ctx) {
        return new PostgreSQLAlterEventTriggerStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code ImportForeignSchema} 语法节点，构造 {@code PostgreSQLImportForeignSchemaStatement}.
     */
    @Override
    public ASTNode visitImportForeignSchema(final ImportForeignSchemaContext ctx) {
        return new PostgreSQLImportForeignSchemaStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code CreateServer} 语法节点，构造 {@code CreateServerStatement}.
     */
    @Override
    public ASTNode visitCreateServer(final CreateServerContext ctx) {
        return new CreateServerStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code CreateUserMapping} 语法节点，构造 {@code PostgreSQLCreateUserMappingStatement}.
     */
    @Override
    public ASTNode visitCreateUserMapping(final CreateUserMappingContext ctx) {
        return new PostgreSQLCreateUserMappingStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code AlterSystem} 语法节点，构造 {@code PostgreSQLAlterSystemStatement}.
     */
    @Override
    public ASTNode visitAlterSystem(final AlterSystemContext ctx) {
        return new PostgreSQLAlterSystemStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code AlterUserMapping} 语法节点，构造 {@code PostgreSQLAlterUserMappingStatement}.
     */
    @Override
    public ASTNode visitAlterUserMapping(final AlterUserMappingContext ctx) {
        return new PostgreSQLAlterUserMappingStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code DropUserMapping} 语法节点，构造 {@code PostgreSQLDropUserMappingStatement}.
     */
    @Override
    public ASTNode visitDropUserMapping(final DropUserMappingContext ctx) {
        return new PostgreSQLDropUserMappingStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code CreateTransform} 语法节点，构造 {@code PostgreSQLCreateTransformStatement}.
     */
    @Override
    public ASTNode visitCreateTransform(final CreateTransformContext ctx) {
        return new PostgreSQLCreateTransformStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code AlterLargeObject} 语法节点，构造 {@code PostgreSQLAlterLargeObjectStatement}.
     */
    @Override
    public ASTNode visitAlterLargeObject(final AlterLargeObjectContext ctx) {
        return new PostgreSQLAlterLargeObjectStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code CreateFunction} 语法节点，构造 {@code CreateFunctionStatement}.
     */
    @Override
    public ASTNode visitCreateFunction(final CreateFunctionContext ctx) {
        return new CreateFunctionStatement(getDatabaseType(), null, null, Collections.emptyList());
    }
    
    /**
     * 访问 {@code CreateProcedure} 语法节点，构造 {@code CreateProcedureStatement}.
     */
    @Override
    public ASTNode visitCreateProcedure(final CreateProcedureContext ctx) {
        return new CreateProcedureStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code CreateTrigger} 语法节点。本方法内可定位到 {@code CreateTriggerStatement}、{@code FunctionNameSegment} 的构造表达式.
     */
    @Override
    public ASTNode visitCreateTrigger(final CreateTriggerContext ctx) {
        CreateTriggerStatement result = new CreateTriggerStatement(getDatabaseType());
        result.setTriggerName(new FunctionNameSegment(ctx.name().start.getStartIndex(), ctx.name().stop.getStopIndex(), createIdentifierValue(ctx.name().getText())));
        for (QualifiedNameContext each : ctx.qualifiedName()) {
            result.getTables().add((SimpleTableSegment) visit(each));
        }
        return result;
    }
    
    /**
     * 访问 {@code DropFunction} 语法节点，构造 {@code DropFunctionStatement}.
     */
    @Override
    public ASTNode visitDropFunction(final DropFunctionContext ctx) {
        return new DropFunctionStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code DropGroup} 语法节点，构造 {@code PostgreSQLDropGroupStatement}.
     */
    @Override
    public ASTNode visitDropGroup(final DropGroupContext ctx) {
        return new PostgreSQLDropGroupStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code DropView} 语法节点，构造 {@code DropViewStatement}.
     */
    @SuppressWarnings("unchecked")
    @Override
    public ASTNode visitDropView(final DropViewContext ctx) {
        return new DropViewStatement(getDatabaseType(), ((CollectionValue<SimpleTableSegment>) visit(ctx.qualifiedNameList())).getValue(), null != ctx.ifExists());
    }
    
    /**
     * 访问 {@code CreateView} 语法节点，构造 {@code CreateViewStatement}.
     */
    @Override
    public ASTNode visitCreateView(final CreateViewContext ctx) {
        CreateViewStatement result = new CreateViewStatement(getDatabaseType());
        result.setReplaceView(null != ctx.REPLACE());
        result.setView((SimpleTableSegment) visit(ctx.qualifiedName()));
        result.setViewDefinition(getOriginalText(ctx.select()));
        result.setSelect((SelectStatement) visit(ctx.select()));
        return result;
    }
    
    /**
     * 访问 {@code AlterView} 语法节点。本方法内可定位到 {@code AlterViewStatement}、{@code SimpleTableSegment} 的构造表达式.
     */
    @Override
    public ASTNode visitAlterView(final AlterViewContext ctx) {
        AlterViewStatement result = new AlterViewStatement(getDatabaseType());
        result.setView((SimpleTableSegment) visit(ctx.qualifiedName()));
        if (ctx.alterViewClauses() instanceof AlterRenameViewContext) {
            NameContext nameContext = ((AlterRenameViewContext) ctx.alterViewClauses()).name();
            result.setRenameView(new SimpleTableSegment(new TableNameSegment(nameContext.getStart().getStartIndex(), nameContext.getStop().getStopIndex(), (IdentifierValue) visit(nameContext))));
        }
        return result;
    }
    
    /**
     * 访问 {@code DropDatabase} 语法节点，构造 {@code DropDatabaseStatement}.
     */
    @Override
    public ASTNode visitDropDatabase(final DropDatabaseContext ctx) {
        DropDatabaseStatement result = new DropDatabaseStatement(getDatabaseType(), ((IdentifierValue) visit(ctx.name())).getValue(), null != ctx.ifExists());
        result.setForce(null != ctx.LP_());
        return result;
    }
    
    /**
     * 访问 {@code AlterDatabase} 语法节点，构造 {@code AlterDatabaseStatement}.
     */
    @Override
    public ASTNode visitAlterDatabase(final AlterDatabaseContext ctx) {
        return new AlterDatabaseStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code AlterRoutine} 语法节点，构造 {@code PostgreSQLAlterRoutineStatement}.
     */
    @Override
    public ASTNode visitAlterRoutine(final AlterRoutineContext ctx) {
        return new PostgreSQLAlterRoutineStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code AlterRule} 语法节点，构造 {@code PostgreSQLAlterRuleStatement}.
     */
    @Override
    public ASTNode visitAlterRule(final AlterRuleContext ctx) {
        return new PostgreSQLAlterRuleStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code DropProcedure} 语法节点，构造 {@code DropProcedureStatement}.
     */
    @Override
    public ASTNode visitDropProcedure(final DropProcedureContext ctx) {
        return new DropProcedureStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code DropRoutine} 语法节点，构造 {@code PostgreSQLDropRoutineStatement}.
     */
    @Override
    public ASTNode visitDropRoutine(final DropRoutineContext ctx) {
        return new PostgreSQLDropRoutineStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code CreateDatabase} 语法节点，构造 {@code CreateDatabaseStatement}.
     */
    @Override
    public ASTNode visitCreateDatabase(final CreateDatabaseContext ctx) {
        return new CreateDatabaseStatement(getDatabaseType(), ((IdentifierValue) visit(ctx.name())).getValue(), false);
    }
    
    /**
     * 访问 {@code CreateSequence} 语法节点，构造 {@code CreateSequenceStatement}.
     */
    @Override
    public ASTNode visitCreateSequence(final CreateSequenceContext ctx) {
        return new CreateSequenceStatement(getDatabaseType(), ((SimpleTableSegment) visit(ctx.qualifiedName())).getTableName().getIdentifier().getValue());
    }
    
    /**
     * 访问 {@code AlterSequence} 语法节点，构造 {@code AlterSequenceStatement}.
     */
    @Override
    public ASTNode visitAlterSequence(final AlterSequenceContext ctx) {
        return new AlterSequenceStatement(getDatabaseType(), ((SimpleTableSegment) visit(ctx.qualifiedName())).getTableName().getIdentifier().getValue());
    }
    
    /**
     * 访问 {@code DropSequence} 语法节点，构造 {@code DropSequenceStatement}.
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    @Override
    public ASTNode visitDropSequence(final DropSequenceContext ctx) {
        return new DropSequenceStatement(getDatabaseType(), ((CollectionValue) visit(ctx.qualifiedNameList())).getValue());
    }
    
    /**
     * 访问 {@code Prepare} 语法节点，返回 {@code ASTNode} 供上层访问器组合.
     */
    @Override
    public ASTNode visitPrepare(final PrepareContext ctx) {
        return PrepareStatement.builder()
                .databaseType(getDatabaseType())
                .select(null == ctx.preparableStmt().select() ? null : (SelectStatement) visit(ctx.preparableStmt().select()))
                .insert(null == ctx.preparableStmt().insert() ? null : (InsertStatement) visit(ctx.preparableStmt().insert()))
                .update(null == ctx.preparableStmt().update() ? null : (UpdateStatement) visit(ctx.preparableStmt().update()))
                .delete(null == ctx.preparableStmt().delete() ? null : (DeleteStatement) visit(ctx.preparableStmt().delete()))
                .merge(null == ctx.preparableStmt().merge() ? null : (MergeStatement) visit(ctx.preparableStmt().merge()))
                .build();
    }
    
    /**
     * 访问 {@code Deallocate} 语法节点，构造 {@code DeallocateStatement}.
     */
    @Override
    public ASTNode visitDeallocate(final DeallocateContext ctx) {
        return new DeallocateStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code DropCast} 语法节点，构造 {@code PostgreSQLDropCastStatement}.
     */
    @Override
    public ASTNode visitDropCast(final DropCastContext ctx) {
        return new PostgreSQLDropCastStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code CreateTablespace} 语法节点，构造 {@code CreateTablespaceStatement}.
     */
    @Override
    public ASTNode visitCreateTablespace(final CreateTablespaceContext ctx) {
        return new CreateTablespaceStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code AlterTablespace} 语法节点，构造 {@code AlterTablespaceStatement}.
     */
    @Override
    public ASTNode visitAlterTablespace(final AlterTablespaceContext ctx) {
        return new AlterTablespaceStatement(getDatabaseType(), null, null);
    }
    
    /**
     * 访问 {@code DropTablespace} 语法节点，构造 {@code DropTablespaceStatement}.
     */
    @Override
    public ASTNode visitDropTablespace(final DropTablespaceContext ctx) {
        return new DropTablespaceStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code DropTextSearch} 语法节点，构造 {@code PostgreSQLDropTextSearchStatement}.
     */
    @Override
    public ASTNode visitDropTextSearch(final DropTextSearchContext ctx) {
        return new PostgreSQLDropTextSearchStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code DropDomain} 语法节点，构造 {@code DropDomainStatement}.
     */
    @Override
    public ASTNode visitDropDomain(final DropDomainContext ctx) {
        return new DropDomainStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code CreateDomain} 语法节点，构造 {@code CreateDomainStatement}.
     */
    @Override
    public ASTNode visitCreateDomain(final CreateDomainContext ctx) {
        return new CreateDomainStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code CreateRule} 语法节点，构造 {@code PostgreSQLCreateRuleStatement}.
     */
    @Override
    public ASTNode visitCreateRule(final CreateRuleContext ctx) {
        return new PostgreSQLCreateRuleStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code CreateLanguage} 语法节点，构造 {@code PostgreSQLCreateLanguageStatement}.
     */
    @Override
    public ASTNode visitCreateLanguage(final CreateLanguageContext ctx) {
        return new PostgreSQLCreateLanguageStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code CreateSchema} 语法节点。本方法内可定位到 {@code CreateSchemaStatement} 的构造表达式.
     */
    @Override
    public ASTNode visitCreateSchema(final CreateSchemaContext ctx) {
        CreateSchemaStatement result = new CreateSchemaStatement(getDatabaseType());
        if (null != ctx.createSchemaClauses().colId()) {
            result.setSchemaName(createIdentifierValue(ctx.createSchemaClauses().colId().getText()));
        }
        if (null != ctx.createSchemaClauses().roleSpec() && null != ctx.createSchemaClauses().roleSpec().identifier()) {
            result.setUsername((IdentifierValue) visit(ctx.createSchemaClauses().roleSpec().identifier()));
        }
        return result;
    }
    
    /**
     * 访问 {@code AlterSchema} 语法节点。本方法内可定位到 {@code AlterSchemaStatement} 的构造表达式.
     */
    @Override
    public ASTNode visitAlterSchema(final AlterSchemaContext ctx) {
        AlterSchemaStatement result = new AlterSchemaStatement(getDatabaseType());
        result.setSchemaName((IdentifierValue) visit(ctx.name().get(0)));
        if (ctx.name().size() > 1) {
            result.setRenameSchema((IdentifierValue) visit(ctx.name().get(1)));
        }
        return result;
    }
    
    /**
     * 访问 {@code DropSchema} 语法节点，构造 {@code DropSchemaStatement}.
     */
    @SuppressWarnings("unchecked")
    @Override
    public ASTNode visitDropSchema(final DropSchemaContext ctx) {
        DropSchemaStatement result = new DropSchemaStatement(getDatabaseType());
        result.getSchemaNames().addAll(((CollectionValue<IdentifierValue>) visit(ctx.nameList())).getValue());
        result.setContainsCascade(null != ctx.dropBehavior() && null != ctx.dropBehavior().CASCADE());
        return result;
    }
    
    /**
     * 访问 {@code NameList} 语法节点。本方法内可定位到 {@code CollectionValue} 的构造表达式.
     */
    @SuppressWarnings("unchecked")
    @Override
    public ASTNode visitNameList(final NameListContext ctx) {
        CollectionValue<IdentifierValue> result = new CollectionValue<>();
        if (null != ctx.nameList()) {
            result.combine((CollectionValue<IdentifierValue>) visit(ctx.nameList()));
        }
        if (null != ctx.name()) {
            result.getValue().add((IdentifierValue) visit(ctx.name()));
        }
        return result;
    }
    
    /**
     * 访问 {@code AlterLanguage} 语法节点，构造 {@code PostgreSQLAlterLanguageStatement}.
     */
    @Override
    public ASTNode visitAlterLanguage(final AlterLanguageContext ctx) {
        return new PostgreSQLAlterLanguageStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code AlterServer} 语法节点，构造 {@code AlterServerStatement}.
     */
    @Override
    public ASTNode visitAlterServer(final AlterServerContext ctx) {
        return new AlterServerStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code AlterStatistics} 语法节点，构造 {@code PostgreSQLAlterStatisticsStatement}.
     */
    @Override
    public ASTNode visitAlterStatistics(final AlterStatisticsContext ctx) {
        return new PostgreSQLAlterStatisticsStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code DropLanguage} 语法节点，构造 {@code PostgreSQLDropLanguageStatement}.
     */
    @Override
    public ASTNode visitDropLanguage(final DropLanguageContext ctx) {
        return new PostgreSQLDropLanguageStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code CreateConversion} 语法节点，构造 {@code PostgreSQLCreateConversionStatement}.
     */
    @Override
    public ASTNode visitCreateConversion(final CreateConversionContext ctx) {
        return new PostgreSQLCreateConversionStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code CreateType} 语法节点，构造 {@code CreateTypeStatement}.
     */
    @Override
    public ASTNode visitCreateType(final CreateTypeContext ctx) {
        return new CreateTypeStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code DropConversion} 语法节点，构造 {@code PostgreSQLDropConversionStatement}.
     */
    @Override
    public ASTNode visitDropConversion(final DropConversionContext ctx) {
        return new PostgreSQLDropConversionStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code AlterConversion} 语法节点，构造 {@code PostgreSQLAlterConversionStatement}.
     */
    @Override
    public ASTNode visitAlterConversion(final AlterConversionContext ctx) {
        return new PostgreSQLAlterConversionStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code CreateTextSearch} 语法节点，构造 {@code PostgreSQLCreateTextSearchStatement}.
     */
    @Override
    public ASTNode visitCreateTextSearch(final CreateTextSearchContext ctx) {
        return new PostgreSQLCreateTextSearchStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code AlterTextSearchConfiguration} 语法节点，构造 {@code PostgreSQLAlterTextSearchStatement}.
     */
    @Override
    public ASTNode visitAlterTextSearchConfiguration(final AlterTextSearchConfigurationContext ctx) {
        return new PostgreSQLAlterTextSearchStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code AlterTextSearchDictionary} 语法节点，构造 {@code PostgreSQLAlterTextSearchStatement}.
     */
    @Override
    public ASTNode visitAlterTextSearchDictionary(final AlterTextSearchDictionaryContext ctx) {
        return new PostgreSQLAlterTextSearchStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code AlterTextSearchTemplate} 语法节点，构造 {@code PostgreSQLAlterTextSearchStatement}.
     */
    @Override
    public ASTNode visitAlterTextSearchTemplate(final AlterTextSearchTemplateContext ctx) {
        return new PostgreSQLAlterTextSearchStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code AlterTextSearchParser} 语法节点，构造 {@code PostgreSQLAlterTextSearchStatement}.
     */
    @Override
    public ASTNode visitAlterTextSearchParser(final AlterTextSearchParserContext ctx) {
        return new PostgreSQLAlterTextSearchStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code CreateExtension} 语法节点，构造 {@code PostgreSQLCreateExtensionStatement}.
     */
    @Override
    public ASTNode visitCreateExtension(final CreateExtensionContext ctx) {
        return new PostgreSQLCreateExtensionStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code AlterExtension} 语法节点，构造 {@code PostgreSQLAlterExtensionStatement}.
     */
    @Override
    public ASTNode visitAlterExtension(final AlterExtensionContext ctx) {
        return new PostgreSQLAlterExtensionStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code DropExtension} 语法节点，构造 {@code PostgreSQLDropExtensionStatement}.
     */
    @Override
    public ASTNode visitDropExtension(final DropExtensionContext ctx) {
        return new PostgreSQLDropExtensionStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code Discard} 语法节点，构造 {@code PostgreSQLDiscardStatement}.
     */
    @Override
    public ASTNode visitDiscard(final DiscardContext ctx) {
        return new PostgreSQLDiscardStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code DropOwned} 语法节点，构造 {@code PostgreSQLDropOwnedStatement}.
     */
    @Override
    public ASTNode visitDropOwned(final DropOwnedContext ctx) {
        return new PostgreSQLDropOwnedStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code DropOperator} 语法节点，构造 {@code DropOperatorStatement}.
     */
    @Override
    public ASTNode visitDropOperator(final DropOperatorContext ctx) {
        return new DropOperatorStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code DropMaterializedView} 语法节点。本方法内可定位到 {@code DropMaterializedViewStatement} 的构造表达式.
     */
    @SuppressWarnings("unchecked")
    @Override
    public ASTNode visitDropMaterializedView(final DropMaterializedViewContext ctx) {
        Collection<SimpleTableSegment> views = new LinkedList<>();
        for (AnyNameContext each : ctx.anyNameList().anyName()) {
            views.add(createTableSegment(((CollectionValue<NameSegment>) visit(each)).getValue().iterator()));
        }
        return new DropMaterializedViewStatement(getDatabaseType(), views, null != ctx.ifExists());
    }
    
    /**
     * 访问 {@code DropEventTrigger} 语法节点，构造 {@code PostgreSQLDropEventTriggerStatement}.
     */
    @Override
    public ASTNode visitDropEventTrigger(final DropEventTriggerContext ctx) {
        return new PostgreSQLDropEventTriggerStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code DropAggregate} 语法节点，构造 {@code PostgreSQLDropAggregateStatement}.
     */
    @Override
    public ASTNode visitDropAggregate(final DropAggregateContext ctx) {
        return new PostgreSQLDropAggregateStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code DropCollation} 语法节点，构造 {@code DropCollationStatement}.
     */
    @Override
    public ASTNode visitDropCollation(final DropCollationContext ctx) {
        return new DropCollationStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code DropForeignDataWrapper} 语法节点，构造 {@code PostgreSQLDropForeignDataWrapperStatement}.
     */
    @Override
    public ASTNode visitDropForeignDataWrapper(final DropForeignDataWrapperContext ctx) {
        return new PostgreSQLDropForeignDataWrapperStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code DropTrigger} 语法节点，构造 {@code DropTriggerStatement}.
     */
    @Override
    public ASTNode visitDropTrigger(final DropTriggerContext ctx) {
        return new DropTriggerStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code DropType} 语法节点，构造 {@code DropTypeStatement}.
     */
    @Override
    public ASTNode visitDropType(final DropTypeContext ctx) {
        return new DropTypeStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code Comment} 语法节点，返回 {@code ASTNode} 供上层访问器组合.
     */
    @Override
    public ASTNode visitComment(final CommentContext ctx) {
        if (null != ctx.commentClauses().objectTypeAnyName() && null != ctx.commentClauses().objectTypeAnyName().TABLE()) {
            return commentOnTable(ctx);
        }
        if (null != ctx.commentClauses().COLUMN()) {
            return commentOnColumn(ctx);
        }
        if (null != ctx.commentClauses().objectTypeNameOnAnyName()) {
            return getTableFromComment(ctx);
        }
        return CommentStatement.builder().databaseType(getDatabaseType()).build();
    }
    
    /**
     * 处理 {@code commentOnColumn} 时使用 {@link IdentifierValue}、{@link ColumnSegment}.
     *
     * @param ctx 当前语法规则的解析上下文
     * @return {@code CommentStatement} 类型的结果
     */
    @SuppressWarnings("unchecked")
    private CommentStatement commentOnColumn(final CommentContext ctx) {
        Iterator<NameSegment> nameSegmentIterator = ((CollectionValue<NameSegment>) visit(ctx.commentClauses().anyName())).getValue().iterator();
        CommentStatement.CommentStatementBuilder result = CommentStatement.builder().databaseType(getDatabaseType())
                .comment(new IdentifierValue(ctx.commentClauses().commentText().getText()));
        Optional<NameSegment> columnName = nameSegmentIterator.hasNext() ? Optional.of(nameSegmentIterator.next()) : Optional.empty();
        columnName.ifPresent(optional -> result.column(new ColumnSegment(optional.getStartIndex(), optional.getStopIndex(), optional.getIdentifier())));
        return result.table(createTableSegment(nameSegmentIterator)).build();
    }
    
    /**
     * 处理 {@code commentOnTable} 时使用 {@link IdentifierValue}.
     *
     * @param ctx 当前语法规则的解析上下文
     * @return {@code CommentStatement} 类型的结果
     */
    @SuppressWarnings("unchecked")
    private CommentStatement commentOnTable(final CommentContext ctx) {
        Iterator<NameSegment> nameSegmentIterator = ((CollectionValue<NameSegment>) visit(ctx.commentClauses().anyName())).getValue().iterator();
        return CommentStatement.builder().databaseType(getDatabaseType()).comment(new IdentifierValue(ctx.commentClauses().commentText().getText()))
                .table(createTableSegment(nameSegmentIterator)).build();
    }
    
    /**
     * 满足 {@code !nameSegmentIterator.hasNext()}时返回 {@code null}.
     *
     * @param nameSegmentIterator 名称片段迭代器
     * @return 结果
     */
    private SimpleTableSegment createTableSegment(final Iterator<NameSegment> nameSegmentIterator) {
        if (!nameSegmentIterator.hasNext()) {
            return null;
        }
        NameSegment tableName = nameSegmentIterator.next();
        SimpleTableSegment result = new SimpleTableSegment(new TableNameSegment(tableName.getStartIndex(), tableName.getStopIndex(), tableName.getIdentifier()));
        OwnerSegment owner = null;
        if (nameSegmentIterator.hasNext()) {
            NameSegment schemaName = nameSegmentIterator.next();
            owner = new OwnerSegment(schemaName.getStartIndex(), schemaName.getStopIndex(), schemaName.getIdentifier());
            result.setOwner(owner);
        }
        if (nameSegmentIterator.hasNext()) {
            NameSegment databaseName = nameSegmentIterator.next();
            owner.setOwner(new OwnerSegment(databaseName.getStartIndex(), databaseName.getStopIndex(), databaseName.getIdentifier()));
        }
        return result;
    }
    
    private CommentStatement getTableFromComment(final CommentContext ctx) {
        return CommentStatement.builder().databaseType(getDatabaseType()).table((SimpleTableSegment) visit(ctx.commentClauses().tableName())).build();
    }
    
    /**
     * 访问 {@code DropOperatorClass} 语法节点，构造 {@code PostgreSQLDropOperatorClassStatement}.
     */
    @Override
    public ASTNode visitDropOperatorClass(final DropOperatorClassContext ctx) {
        return new PostgreSQLDropOperatorClassStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code DropOperatorFamily} 语法节点，构造 {@code PostgreSQLDropOperatorFamilyStatement}.
     */
    @Override
    public ASTNode visitDropOperatorFamily(final DropOperatorFamilyContext ctx) {
        return new PostgreSQLDropOperatorFamilyStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code DropAccessMethod} 语法节点，构造 {@code PostgreSQLDropAccessMethodStatement}.
     */
    @Override
    public ASTNode visitDropAccessMethod(final DropAccessMethodContext ctx) {
        return new PostgreSQLDropAccessMethodStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code DropServer} 语法节点，构造 {@code DropServerStatement}.
     */
    @Override
    public ASTNode visitDropServer(final DropServerContext ctx) {
        return new DropServerStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code Declare} 语法节点，构造 {@code CursorStatement}.
     */
    @Override
    public ASTNode visitDeclare(final DeclareContext ctx) {
        SelectStatement select = (SelectStatement) visit(ctx.select());
        CursorStatement result = new CursorStatement(getDatabaseType(), (CursorNameSegment) visit(ctx.cursorName()), select);
        result.addParameterMarkers(select.getParameterMarkers());
        return result;
    }
    
    /**
     * 访问 {@code Fetch} 语法节点。本方法内可定位到 {@code FetchStatement} 的构造表达式.
     */
    @Override
    public ASTNode visitFetch(final FetchContext ctx) {
        return new FetchStatement(getDatabaseType(), (CursorNameSegment) visit(ctx.cursorName()), null == ctx.direction() ? null : (DirectionSegment) visit(ctx.direction()));
    }
    
    /**
     * 访问 {@code Move} 语法节点。本方法内可定位到 {@code MoveStatement} 的构造表达式.
     */
    @Override
    public ASTNode visitMove(final MoveContext ctx) {
        return new MoveStatement(getDatabaseType(), (CursorNameSegment) visit(ctx.cursorName()), null == ctx.direction() ? null : (DirectionSegment) visit(ctx.direction()));
    }
    
    /**
     * 访问 {@code Close} 语法节点。本方法内可定位到 {@code CloseStatement} 的构造表达式.
     */
    @Override
    public ASTNode visitClose(final CloseContext ctx) {
        return new CloseStatement(getDatabaseType(), null == ctx.cursorName() ? null : (CursorNameSegment) visit(ctx.cursorName()), null != ctx.ALL());
    }
    
    /**
     * 访问 {@code CursorName} 语法节点。本方法内可定位到 {@code CursorNameSegment} 的构造表达式.
     */
    @Override
    public ASTNode visitCursorName(final CursorNameContext ctx) {
        return null == ctx.name() ? new CursorNameSegment(ctx.start.getStartIndex(), ctx.stop.getStopIndex(), (IdentifierValue) visit(ctx.hostVariable()))
                : new CursorNameSegment(ctx.start.getStartIndex(), ctx.stop.getStopIndex(), (IdentifierValue) visit(ctx.name()));
    }
    
    /**
     * 访问 {@code Repack} 语法节点。本方法内可定位到 {@code ColumnSegment}、{@code PropertiesSegment} 的构造表达式.
     */
    @Override
    public ASTNode visitRepack(final RepackContext ctx) {
        List<ColumnSegment> columns = new LinkedList<>();
        if (null != ctx.columnList()) {
            for (ColumnElemContext each : ctx.columnList().columnElem()) {
                columns.add(new ColumnSegment(each.start.getStartIndex(), each.stop.getStopIndex(), createIdentifierValue(each.colId().getText())));
            }
        }
        PropertiesSegment options = null;
        if (null != ctx.repackOptions()) {
            options = new PropertiesSegment(ctx.repackOptions().start.getStartIndex(), ctx.repackOptions().stop.getStopIndex());
            for (RepackOptionContext each : ctx.repackOptions().repackOption()) {
                String key = getRepackOptionKey(each);
                String value = getRepackOptionValue(each);
                options.getProperties().add(new PropertySegment(each.start.getStartIndex(), each.stop.getStopIndex(), key, value));
            }
        }
        return new PostgreSQLRepackStatement(getDatabaseType(), null == ctx.qualifiedName() ? null : (SimpleTableSegment) visit(ctx.qualifiedName()),
                null == ctx.indexName() ? null : (IndexSegment) visit(ctx.indexName()), null != ctx.INDEX(), columns, options);
    }
    
    /**
     * 上层入口见 {@link #visitRepack}.
     *
     * @param ctx 当前语法规则的解析上下文
     * @return {@code String} 类型的结果
     */
    private String getRepackOptionKey(final RepackOptionContext ctx) {
        if (null != ctx.analyzeKeyword()) {
            return "analyze";
        }
        IdentifierValue key = createIdentifierValue(ctx.nonReservedWord().getText());
        return key.getQuoteCharacter().getStartDelimiter().isEmpty() ? key.getValue().toLowerCase(Locale.ENGLISH) : key.getValue();
    }
    
    /**
     * 上层入口见 {@link #visitRepack}.
     *
     * @param ctx 当前语法规则的解析上下文
     * @return {@code String} 类型的结果
     */
    private String getRepackOptionValue(final RepackOptionContext ctx) {
        if (null != ctx.booleanOrString()) {
            return ctx.booleanOrString().getText();
        }
        return null == ctx.numericOnly() ? "true" : ctx.numericOnly().getText();
    }
    
    /**
     * 访问 {@code Cluster} 语法节点。本方法内可定位到 {@code PostgreSQLClusterStatement} 的构造表达式.
     */
    @Override
    public ASTNode visitCluster(final ClusterContext ctx) {
        IndexSegment index = null;
        if (null != ctx.indexName()) {
            index = (IndexSegment) visit(ctx.indexName());
        } else if (null != ctx.clusterIndexSpecification()) {
            index = (IndexSegment) visit(ctx.clusterIndexSpecification().indexName());
        }
        return new PostgreSQLClusterStatement(getDatabaseType(), null == ctx.tableName() ? null : (SimpleTableSegment) visit(ctx.tableName()), index);
    }
    
    /**
     * 访问 {@code CreateAccessMethod} 语法节点，构造 {@code PostgreSQLCreateAccessMethodStatement}.
     */
    @Override
    public ASTNode visitCreateAccessMethod(final CreateAccessMethodContext ctx) {
        return new PostgreSQLCreateAccessMethodStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code CreateAggregate} 语法节点，构造 {@code PostgreSQLCreateAggregateStatement}.
     */
    @Override
    public ASTNode visitCreateAggregate(final CreateAggregateContext ctx) {
        return new PostgreSQLCreateAggregateStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code Next} 语法节点，构造 {@code DirectionSegment}.
     */
    @Override
    public ASTNode visitNext(final NextContext ctx) {
        return new DirectionSegment(ctx.start.getStartIndex(), ctx.stop.getStopIndex(), DirectionType.NEXT);
    }
    
    /**
     * 访问 {@code Prior} 语法节点，构造 {@code DirectionSegment}.
     */
    @Override
    public ASTNode visitPrior(final PriorContext ctx) {
        return new DirectionSegment(ctx.start.getStartIndex(), ctx.stop.getStopIndex(), DirectionType.PRIOR);
    }
    
    /**
     * 访问 {@code First} 语法节点，构造 {@code DirectionSegment}.
     */
    @Override
    public ASTNode visitFirst(final FirstContext ctx) {
        return new DirectionSegment(ctx.start.getStartIndex(), ctx.stop.getStopIndex(), DirectionType.FIRST);
    }
    
    /**
     * 访问 {@code Last} 语法节点，构造 {@code DirectionSegment}.
     */
    @Override
    public ASTNode visitLast(final LastContext ctx) {
        return new DirectionSegment(ctx.start.getStartIndex(), ctx.stop.getStopIndex(), DirectionType.LAST);
    }
    
    /**
     * 访问 {@code AbsoluteCount} 语法节点，构造 {@code DirectionSegment}.
     */
    @Override
    public ASTNode visitAbsoluteCount(final AbsoluteCountContext ctx) {
        return new DirectionSegment(ctx.start.getStartIndex(), ctx.stop.getStopIndex(), DirectionType.ABSOLUTE_COUNT, ((NumberLiteralValue) visit(ctx.signedIconst())).getValue().longValue());
    }
    
    /**
     * 访问 {@code RelativeCount} 语法节点，构造 {@code DirectionSegment}.
     */
    @Override
    public ASTNode visitRelativeCount(final RelativeCountContext ctx) {
        return new DirectionSegment(ctx.start.getStartIndex(), ctx.stop.getStopIndex(), DirectionType.RELATIVE_COUNT, ((NumberLiteralValue) visit(ctx.signedIconst())).getValue().longValue());
    }
    
    /**
     * 访问 {@code Count} 语法节点，构造 {@code DirectionSegment}.
     */
    @Override
    public ASTNode visitCount(final CountContext ctx) {
        return new DirectionSegment(ctx.start.getStartIndex(), ctx.stop.getStopIndex(), DirectionType.COUNT, ((NumberLiteralValue) visit(ctx.signedIconst())).getValue().longValue());
    }
    
    /**
     * 访问 {@code All} 语法节点，构造 {@code DirectionSegment}.
     */
    @Override
    public ASTNode visitAll(final AllContext ctx) {
        return new DirectionSegment(ctx.start.getStartIndex(), ctx.stop.getStopIndex(), DirectionType.ALL);
    }
    
    /**
     * 访问 {@code Forward} 语法节点，构造 {@code DirectionSegment}.
     */
    @Override
    public ASTNode visitForward(final ForwardContext ctx) {
        return new DirectionSegment(ctx.start.getStartIndex(), ctx.stop.getStopIndex(), DirectionType.FORWARD);
    }
    
    /**
     * 访问 {@code ForwardCount} 语法节点，构造 {@code DirectionSegment}.
     */
    @Override
    public ASTNode visitForwardCount(final ForwardCountContext ctx) {
        return new DirectionSegment(ctx.start.getStartIndex(), ctx.stop.getStopIndex(), DirectionType.FORWARD_COUNT, ((NumberLiteralValue) visit(ctx.signedIconst())).getValue().longValue());
    }
    
    /**
     * 访问 {@code ForwardAll} 语法节点，构造 {@code DirectionSegment}.
     */
    @Override
    public ASTNode visitForwardAll(final ForwardAllContext ctx) {
        return new DirectionSegment(ctx.start.getStartIndex(), ctx.stop.getStopIndex(), DirectionType.FORWARD_ALL);
    }
    
    /**
     * 访问 {@code Backward} 语法节点，构造 {@code DirectionSegment}.
     */
    @Override
    public ASTNode visitBackward(final BackwardContext ctx) {
        return new DirectionSegment(ctx.start.getStartIndex(), ctx.stop.getStopIndex(), DirectionType.BACKWARD);
    }
    
    /**
     * 访问 {@code BackwardCount} 语法节点，构造 {@code DirectionSegment}.
     */
    @Override
    public ASTNode visitBackwardCount(final BackwardCountContext ctx) {
        return new DirectionSegment(ctx.start.getStartIndex(), ctx.stop.getStopIndex(), DirectionType.BACKWARD_COUNT, ((NumberLiteralValue) visit(ctx.signedIconst())).getValue().longValue());
    }
    
    /**
     * 访问 {@code BackwardAll} 语法节点，构造 {@code DirectionSegment}.
     */
    @Override
    public ASTNode visitBackwardAll(final BackwardAllContext ctx) {
        return new DirectionSegment(ctx.start.getStartIndex(), ctx.stop.getStopIndex(), DirectionType.BACKWARD_ALL);
    }
    
    /**
     * 访问 {@code CreateCast} 语法节点，构造 {@code PostgreSQLCreateCastStatement}.
     */
    @Override
    public ASTNode visitCreateCast(final CreateCastContext ctx) {
        return new PostgreSQLCreateCastStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code Listen} 语法节点，构造 {@code PostgreSQLListenStatement}.
     */
    @Override
    public ASTNode visitListen(final ListenContext ctx) {
        return new PostgreSQLListenStatement(getDatabaseType(), ctx.channelName().getText());
    }
    
    /**
     * 访问 {@code Unlisten} 语法节点，构造 {@code PostgreSQLUnlistenStatement}.
     */
    @Override
    public ASTNode visitUnlisten(final UnlistenContext ctx) {
        return new PostgreSQLUnlistenStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code NotifyStmt} 语法节点，构造 {@code PostgreSQLNotifyStmtStatement}.
     */
    @Override
    public ASTNode visitNotifyStmt(final NotifyStmtContext ctx) {
        return new PostgreSQLNotifyStmtStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code CreateCollation} 语法节点，构造 {@code CreateCollationStatement}.
     */
    @Override
    public ASTNode visitCreateCollation(final CreateCollationContext ctx) {
        return new CreateCollationStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code RefreshMatViewStmt} 语法节点，构造 {@code RefreshMatViewStmtStatement}.
     */
    @Override
    public ASTNode visitRefreshMatViewStmt(final RefreshMatViewStmtContext ctx) {
        return new RefreshMatViewStmtStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code Reindex} 语法节点，构造 {@code PostgreSQLReindexStatement}.
     */
    @Override
    public ASTNode visitReindex(final ReindexContext ctx) {
        return new PostgreSQLReindexStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code SecurityLabelStmt} 语法节点，构造 {@code PostgreSQLSecurityLabelStmtStatement}.
     */
    @Override
    public ASTNode visitSecurityLabelStmt(final SecurityLabelStmtContext ctx) {
        return new PostgreSQLSecurityLabelStmtStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code CreateEventTrigger} 语法节点，构造 {@code PostgreSQLCreateEventTriggerStatement}.
     */
    @Override
    public ASTNode visitCreateEventTrigger(final CreateEventTriggerContext ctx) {
        return new PostgreSQLCreateEventTriggerStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code CreateForeignDataWrapper} 语法节点，构造 {@code PostgreSQLCreateForeignDataWrapperStatement}.
     */
    @Override
    public ASTNode visitCreateForeignDataWrapper(final CreateForeignDataWrapperContext ctx) {
        return new PostgreSQLCreateForeignDataWrapperStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code CreateForeignTable} 语法节点，构造 {@code PostgreSQLCreateForeignTableStatement}.
     */
    @Override
    public ASTNode visitCreateForeignTable(final CreateForeignTableContext ctx) {
        return new PostgreSQLCreateForeignTableStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code CreateMaterializedView} 语法节点，构造 {@code CreateMaterializedViewStatement}.
     */
    @Override
    public ASTNode visitCreateMaterializedView(final CreateMaterializedViewContext ctx) {
        CreateMaterializedViewStatement result = new CreateMaterializedViewStatement(getDatabaseType());
        result.setView((SimpleTableSegment) visit(ctx.createMvTarget().qualifiedName()));
        result.setViewDefinition(getOriginalText(ctx.select()));
        SelectStatement selectStatement = (SelectStatement) visit(ctx.select());
        result.setSelect(selectStatement);
        result.addParameterMarkers(selectStatement.getParameterMarkers());
        return result;
    }
    
    /**
     * 访问 {@code CreateOperator} 语法节点，构造 {@code CreateOperatorStatement}.
     */
    @Override
    public ASTNode visitCreateOperator(final CreateOperatorContext ctx) {
        return new CreateOperatorStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code CreatePolicy} 语法节点，构造 {@code PostgreSQLCreatePolicyStatement}.
     */
    @Override
    public ASTNode visitCreatePolicy(final CreatePolicyContext ctx) {
        return new PostgreSQLCreatePolicyStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code CreatePublication} 语法节点，构造 {@code PostgreSQLCreatePublicationStatement}.
     */
    @Override
    public ASTNode visitCreatePublication(final CreatePublicationContext ctx) {
        return new PostgreSQLCreatePublicationStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code Open} 语法节点，构造 {@code PostgreSQLOpenStatement}.
     */
    @Override
    public ASTNode visitOpen(final OpenContext ctx) {
        return new PostgreSQLOpenStatement(getDatabaseType(), (CursorNameSegment) visit(ctx.cursorName()));
    }
}
