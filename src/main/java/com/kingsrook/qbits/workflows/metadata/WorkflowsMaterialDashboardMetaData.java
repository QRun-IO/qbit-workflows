/*
 * Copyright (c) 2021-2026 Kingsrook, LLC
 * SPDX-License-Identifier: Apache-2.0
 */

/*
 * QQQ - Low-code Application Framework for Engineers.
 * Copyright (C) 2021-2026.  Kingsrook, LLC
 * 651 N Broad St Ste 205 # 6917 | Middletown DE 19709 | United States
 * contact@kingsrook.com
 * https://github.com/Kingsrook/
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as
 * published by the Free Software Foundation, either version 3 of the
 * License, or (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.kingsrook.qbits.workflows.metadata;


import java.util.Set;
import com.kingsrook.qbits.workflows.implementations.recordworkflows.UpdateInputRecordFieldMetaDataAdjuster;
import com.kingsrook.qqq.backend.core.model.metadata.code.QCodeReference;
import com.kingsrook.qqq.backend.core.model.metadata.fields.QFieldMetaData;
import com.kingsrook.qqq.backend.core.model.metadata.tables.QTableMetaData;
import com.kingsrook.qqq.frontend.materialdashboard.model.metadata.MaterialDashboardFieldMetaData;
import com.kingsrook.qqq.frontend.materialdashboard.model.metadata.MaterialDashboardTableMetaData;
import com.kingsrook.qqq.frontend.materialdashboard.model.metadata.fieldrules.FieldRule;
import com.kingsrook.qqq.frontend.materialdashboard.model.metadata.fieldrules.FieldRuleAction;
import com.kingsrook.qqq.frontend.materialdashboard.model.metadata.fieldrules.FieldRuleTrigger;


/*******************************************************************************
 ** The material-dashboard-specific meta-data (form adjusters and field rules)
 ** this qbit applies.  The material-dashboard module is an optional dependency,
 ** so callers must only reach this class when
 ** {@link MaterialDashboardSupport#isAvailable()} is true - otherwise loading
 ** it would fail with a NoClassDefFoundError.
 *******************************************************************************/
public final class WorkflowsMaterialDashboardMetaData
{

   /*******************************************************************************
    ** Utility class.
    *******************************************************************************/
   private WorkflowsMaterialDashboardMetaData()
   {
   }



   /*******************************************************************************
    ** Add the field rule and form adjusters to the workflowTestAssertion table.
    *******************************************************************************/
   public static void customizeWorkflowTestAssertionTable(QTableMetaData table)
   {
      ///////////////////////////////////////////////////////////////////////////////
      // when user changes the test scenario, we need to re-load the filter widget //
      // as the scenario drives what table the filter could apply to               //
      ///////////////////////////////////////////////////////////////////////////////
      MaterialDashboardTableMetaData materialDashboardTableMetaData = MaterialDashboardTableMetaData.ofOrWithNew(table);
      materialDashboardTableMetaData.withFieldRule(new FieldRule()
         .withSourceField("workflowTestScenarioId")
         .withTrigger(FieldRuleTrigger.ON_CHANGE)
         .withAction(FieldRuleAction.RELOAD_WIDGET)
         .withTargetWidget(WorkflowTestAssertionFilterWidget.NAME));

      /////////////////////////////////////////////////////////////////////////////////////////
      // also if scenario changes, need to clear out variable name and expected value fields //
      /////////////////////////////////////////////////////////////////////////////////////////
      QCodeReference scenarioIdFormAdjuster = new QCodeReference(WorkflowTestAssertionScenarioIdFieldMetaDataAdjuster.class);
      table.getField("workflowTestScenarioId")
         .withSupplementalMetaData(new MaterialDashboardFieldMetaData()
            .withFormAdjusterIdentifier("WorkflowTestAssertion.workflowTestScenarioId")
            .withFieldsToDisableWhileRunningAdjusters(Set.of("variableName", "expectedValue"))
            .withOnChangeFormAdjuster(scenarioIdFormAdjuster));

      ////////////////////////////////////////////////////////////////////
      // when variable name changes, need to reset expected value field //
      ////////////////////////////////////////////////////////////////////
      QCodeReference variableNameFormAdjuster = new QCodeReference(WorkflowTestAssertionVariableNameFieldMetaDataAdjuster.class);
      table.getField("variableName")
         .withSupplementalMetaData(new MaterialDashboardFieldMetaData()
            .withFormAdjusterIdentifier("WorkflowTestAssertion.variableName")
            .withFieldsToDisableWhileRunningAdjusters(Set.of("expectedValue"))
            .withOnChangeFormAdjuster(variableNameFormAdjuster)
            .withOnLoadFormAdjuster(variableNameFormAdjuster));
   }



   /*******************************************************************************
    ** Add the form adjuster to the updateInputRecordField step's fieldName input,
    ** so the value field is adjusted when the field changes.
    *******************************************************************************/
   public static void customizeUpdateInputRecordFieldNameField(QFieldMetaData fieldNameField)
   {
      fieldNameField.withSupplementalMetaData(new MaterialDashboardFieldMetaData()
         .withFormAdjusterIdentifier("workflowStepType:updateInputRecordFieldStep:fieldName")
         .withFieldsToDisableWhileRunningAdjusters(Set.of("value"))
         .withOnChangeFormAdjuster(new QCodeReference(UpdateInputRecordFieldMetaDataAdjuster.class))
         .withOnLoadFormAdjuster(new QCodeReference(UpdateInputRecordFieldMetaDataAdjuster.class)));
   }
}
