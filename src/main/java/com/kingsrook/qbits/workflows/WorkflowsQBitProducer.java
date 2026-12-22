/*
 * Copyright (c) 2021-2025 Kingsrook, LLC
 * SPDX-License-Identifier: Apache-2.0
 */

/*
 * QQQ - Low-code Application Framework for Engineers.
 * Copyright (C) 2021-2025.  Kingsrook, LLC
 * 651 N Broad St Ste 205 # 6917 | Middletown DE 19709 | United States
 * contact@kingsrook.com
 * https://github.com/Kingsrook/
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.kingsrook.qbits.workflows;


import java.io.IOException;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;
import com.google.common.reflect.ClassPath;
import com.kingsrook.qbits.workflows.definition.WorkflowsRegistry;
import com.kingsrook.qbits.workflows.implementations.recordworkflows.RecordWorkflowsDefinition;
import com.kingsrook.qbits.workflows.model.Workflow;
import com.kingsrook.qbits.workflows.model.WorkflowLink;
import com.kingsrook.qbits.workflows.model.WorkflowRevision;
import com.kingsrook.qbits.workflows.model.WorkflowRunLog;
import com.kingsrook.qbits.workflows.model.WorkflowRunLogStep;
import com.kingsrook.qbits.workflows.model.WorkflowStep;
import com.kingsrook.qbits.workflows.model.WorkflowTestAssertion;
import com.kingsrook.qbits.workflows.model.WorkflowTestOutput;
import com.kingsrook.qbits.workflows.model.WorkflowTestRun;
import com.kingsrook.qbits.workflows.model.WorkflowTestRunScenario;
import com.kingsrook.qbits.workflows.model.WorkflowTestScenario;
import com.kingsrook.qbits.workflows.processes.StoreNewWorkflowRevisionProcess;
import com.kingsrook.qbits.workflows.triggers.TableTriggerCustomizerForWorkflows;
import com.kingsrook.qbits.workflows.triggers.WorkflowCustomTableTriggerRecordAutomationHandler;
import com.kingsrook.qqq.backend.core.actions.customizers.TableCustomizers;
import com.kingsrook.qqq.backend.core.exceptions.QException;
import com.kingsrook.qqq.backend.core.model.actions.tables.query.QCriteriaOperator;
import com.kingsrook.qqq.backend.core.model.actions.tables.query.QFilterCriteria;
import com.kingsrook.qqq.backend.core.model.actions.tables.query.QQueryFilter;
import com.kingsrook.qqq.backend.core.model.automation.TableTrigger;
import com.kingsrook.qqq.backend.core.model.metadata.MetaDataProducerHelper;
import com.kingsrook.qqq.backend.core.model.metadata.MetaDataProducerInterface;
import com.kingsrook.qqq.backend.core.model.metadata.MetaDataProducerMultiOutput;
import com.kingsrook.qqq.backend.core.model.metadata.MetaDataProducerOutput;
import com.kingsrook.qqq.backend.core.model.metadata.QInstance;
import com.kingsrook.qqq.backend.core.model.metadata.code.QCodeReference;
import com.kingsrook.qqq.backend.core.model.metadata.fields.QFieldMetaData;
import com.kingsrook.qqq.backend.core.model.metadata.fields.QFieldType;
import com.kingsrook.qqq.backend.core.model.metadata.layout.QAppSection;
import com.kingsrook.qqq.backend.core.model.metadata.processes.QProcessMetaData;
import com.kingsrook.qqq.backend.core.model.metadata.qbits.QBitComponentMetaDataProducerInterface;
import com.kingsrook.qqq.backend.core.model.metadata.qbits.QBitMetaData;
import com.kingsrook.qqq.backend.core.model.metadata.qbits.QBitMetaDataProducer;
import com.kingsrook.qqq.backend.core.model.metadata.qbits.QBitProductionContext;
import com.kingsrook.qqq.backend.core.model.metadata.qbits.SourceQBitAware;
import com.kingsrook.qqq.backend.core.model.metadata.tables.QFieldSection;
import com.kingsrook.qqq.backend.core.model.metadata.tables.QTableMetaData;
import com.kingsrook.qqq.backend.core.model.metadata.tables.SectionFactory;
import com.kingsrook.qqq.backend.core.utils.StringUtils;
import static com.kingsrook.qqq.backend.core.logging.LogUtils.logPair;


/*******************************************************************************
 **
 *******************************************************************************/
public class WorkflowsQBitProducer implements QBitMetaDataProducer<WorkflowsQBitConfig>
{
   private static final String VERSION = ResourceBundle.getBundle("com.kingsrook.qbits.workflows.artifact", Locale.ROOT).getString("version");

   private WorkflowsQBitConfig workflowsQBitConfig;



   /***************************************************************************
    **
    ***************************************************************************/
   @Override
   public QBitMetaData getQBitMetaData()
   {
      QBitMetaData qBitMetaData = new QBitMetaData()
         .withGroupId("com.kingsrook.qbits")
         .withArtifactId("workflows")
         .withVersion(VERSION)
         .withNamespace(getNamespace())
         .withConfig(getQBitConfig());

      return qBitMetaData;
   }



   /***************************************************************************
    ** Override default classpath-wide produce() so optional-dependency classes
    ** (e.g., FormAdjusterInterface implementations for the optional legacy
    ** qqq-frontend-material-dashboard module) do not throw NoClassDefFoundError
    ** when discovered during producer scanning on Next-UI-only classpaths.
    ***************************************************************************/
   @Override
   @SuppressWarnings({"rawtypes", "unchecked"})
   public MetaDataProducerMultiOutput produce(QInstance qInstance) throws QException
   {
      MetaDataProducerMultiOutput metaDataProducerMultiOutput = new MetaDataProducerMultiOutput();
      QBitMetaData                qBitMetaData                = getQBitMetaData();
      WorkflowsQBitConfig         qBitConfig                  = getQBitConfig();

      qInstance.addQBit(qBitMetaData);
      QBitProductionContext.pushQBitConfig(qBitConfig);
      QBitProductionContext.pushMetaDataProducerMultiOutput(metaDataProducerMultiOutput);

      try
      {
         qBitConfig.validate(qInstance);

         List<MetaDataProducerInterface<?>> metaDataProducers = findWorkflowProducers(qInstance);
         for(MetaDataProducerInterface<?> metaDataProducer : metaDataProducers)
         {
            if(metaDataProducer.getClass().equals(this.getClass()))
            {
               continue;
            }

            if(metaDataProducer instanceof QBitComponentMetaDataProducerInterface qBitComponentMetaDataProducer)
            {
               qBitComponentMetaDataProducer.setQBitConfig(qBitConfig);
            }

            if(!metaDataProducer.isEnabled())
            {
               LOG.debug("Not using producer which is not enabled", logPair("producer", metaDataProducer.getClass().getSimpleName()));
               continue;
            }

            MetaDataProducerOutput output = metaDataProducer.produce(qInstance);
            if(output instanceof QTableMetaData table)
            {
               if(qBitConfig.getTableMetaDataCustomizer() != null)
               {
                  output = qBitConfig.getTableMetaDataCustomizer().customizeMetaData(qInstance, table);
               }
               if(!StringUtils.hasContent(table.getBackendName()) && StringUtils.hasContent(qBitConfig.getDefaultBackendNameForTables()))
               {
                  table.setBackendName(qBitConfig.getDefaultBackendNameForTables());
               }
            }

            if(output instanceof SourceQBitAware sourceQBitAware)
            {
               sourceQBitAware.setSourceQBitName(qBitMetaData.getName());
            }

            metaDataProducerMultiOutput.add(output);
         }

         postProduceActions(metaDataProducerMultiOutput, qInstance);
         return (metaDataProducerMultiOutput);
      }
      finally
      {
         QBitProductionContext.popQBitConfig();
         QBitProductionContext.popMetaDataProducerMultiOutput();
      }
   }



   /***************************************************************************
    ** Discover workflow producers, falling back to LinkageError-tolerant
    ** subpackage scanning if optional-dependency classes (such as the legacy
    ** qqq-frontend-material-dashboard FormAdjusterInterface implementations)
    ** cannot be linked on a Next-UI-only classpath.
    ***************************************************************************/
   private List<MetaDataProducerInterface<?>> findWorkflowProducers(QInstance qInstance) throws QException
   {
      try
      {
         return (MetaDataProducerHelper.findProducers(qInstance, getPackageNameForFindingMetaDataProducers()));
      }
      catch(LinkageError e)
      {
         LOG.debug("Full package producer scan hit LinkageError (optional dependency absent); falling back to safe subpackage scan",
            logPair("error", e.toString()));
      }

      List<MetaDataProducerInterface<?>> producers = new ArrayList<>();
      producers.addAll(MetaDataProducerHelper.findProducers(qInstance, "com.kingsrook.qbits.workflows.model"));
      producers.addAll(MetaDataProducerHelper.findProducers(qInstance, "com.kingsrook.qbits.workflows.processes"));

      boolean     failOnProducerError = MetaDataProducerHelper.isFailOnProducerError(qInstance);
      ClassLoader loader              = Thread.currentThread().getContextClassLoader();

      try
      {
         ClassPath classPath = ClassPath.from(loader);
         for(String subpackage : List.of("com.kingsrook.qbits.workflows.metadata", "com.kingsrook.qbits.workflows.implementations"))
         {
            for(ClassPath.ClassInfo info : classPath.getTopLevelClassesRecursive(subpackage))
            {
               Class<?> clazz;
               try
               {
                  clazz = info.load();
               }
               catch(LinkageError e)
               {
                  LOG.debug("Skipping class whose optional dependency is unavailable during producer scan",
                     logPair("class", info.getName()), logPair("error", e.toString()));
                  continue;
               }

               if(Modifier.isAbstract(clazz.getModifiers()) || !MetaDataProducerInterface.class.isAssignableFrom(clazz))
               {
                  continue;
               }

               try
               {
                  producers.add((MetaDataProducerInterface<?>) clazz.getDeclaredConstructor().newInstance());
               }
               catch(Exception e)
               {
                  if(failOnProducerError)
                  {
                     throw (new QException("Error instantiating meta-data producer [" + clazz.getName() + "]", e));
                  }
                  LOG.warn("Error instantiating meta-data producer", e, logPair("class", clazz.getSimpleName()));
               }
            }
         }
      }
      catch(IOException e)
      {
         throw (new QException("Error scanning workflow meta-data producers", e));
      }

      MetaDataProducerHelper.sortMetaDataProducers(producers);
      return (producers);
   }



   /***************************************************************************
    **
    ***************************************************************************/
   @Override
   public void postProduceActions(MetaDataProducerMultiOutput metaDataProducerMultiOutput, QInstance qInstance) throws QException
   {
      ////////////////////////////////////////////////////////////////////////////////////////
      // add the registry to the QInstance now - it'll also be added when the multi-output  //
      // is eventually added to the instance, but we need it to be in the instance earlier, //
      // the RecordWorkflowsDefinition().register() call can access it.                     //
      ////////////////////////////////////////////////////////////////////////////////////////
      WorkflowsRegistry workflowsRegistry = metaDataProducerMultiOutput.get(WorkflowsRegistry.class, WorkflowsRegistry.NAME);
      qInstance.add(workflowsRegistry);

      if(workflowsQBitConfig.getIncludeRecordWorkflows())
      {
         new RecordWorkflowsDefinition().register(qInstance);
      }

      if(!workflowsQBitConfig.getIncludeApiVersions())
      {
         QTableMetaData workflowRevisionTable = metaDataProducerMultiOutput.get(QTableMetaData.class, WorkflowRevision.TABLE_NAME);
         workflowRevisionTable.getFields().remove("apiVersion");
         workflowRevisionTable.getFields().remove("apiName");
         workflowRevisionTable.getSections().removeIf(s -> "api".equals(s.getName()));
         workflowRevisionTable.getSections().stream()
            .filter(s -> SectionFactory.getDefaultT2name().equals(s.getName()))
            .forEach(s -> s.setGridColumns(12));

         QProcessMetaData storeRevisionProcess = metaDataProducerMultiOutput.get(QProcessMetaData.class, StoreNewWorkflowRevisionProcess.NAME);
         List<QFieldMetaData> storeProcessFieldList = storeRevisionProcess.getBackendStep("execute")
            .getInputMetaData()
            .getFieldList();
         storeProcessFieldList.removeIf(f -> f.getName().equals("apiVersion") || f.getName().equals("apiName"));
      }
   }



   /***************************************************************************
    *
    ***************************************************************************/
   public static QAppSection getAppSection(QInstance qInstance)
   {
      return (new QAppSection().withName("workflows")
         .withTable(Workflow.TABLE_NAME)
         .withTable(WorkflowRevision.TABLE_NAME)
         .withTable(WorkflowStep.TABLE_NAME)
         .withTable(WorkflowLink.TABLE_NAME)
         .withTable(WorkflowRunLog.TABLE_NAME)
         .withTable(WorkflowRunLogStep.TABLE_NAME)

         .withTable(WorkflowTestScenario.TABLE_NAME)
         .withTable(WorkflowTestAssertion.TABLE_NAME)
         .withTable(WorkflowTestRun.TABLE_NAME)
         .withTable(WorkflowTestRunScenario.TABLE_NAME)
         .withTable(WorkflowTestOutput.TABLE_NAME)

         );
   }



   /***************************************************************************
    **
    ***************************************************************************/
   public static void addWorkflowsToTableTriggers(QInstance qInstance) throws QException
   {
      QTableMetaData tableTriggerTable = qInstance.getTable(TableTrigger.TABLE_NAME);
      if(tableTriggerTable == null)
      {
         LOG.warn("Attempted to add workflows to the TableTriggers table, but that table is not defined in the QInstance (at least not at this point in time.");
         return;
      }

      ////////////////////////////////////////////////////////////////////////////////////
      // have the workflows custom-table-trigger handler register itself with the class //
      // that'll call it to run when an automation tries to run a workflow trigger      //
      ////////////////////////////////////////////////////////////////////////////////////
      WorkflowCustomTableTriggerRecordAutomationHandler.register();

      ////////////////////////////////////////////////
      // add workflowId field to tableTrigger table //
      ////////////////////////////////////////////////
      tableTriggerTable.withField(new QFieldMetaData("workflowId", QFieldType.INTEGER)
         .withBackendName("workflow_id")
         .withPossibleValueSourceName(Workflow.TABLE_NAME)
         .withPossibleValueSourceFilter(new QQueryFilter()
            .withCriteria(new QFilterCriteria("workflowTypeName", QCriteriaOperator.EQUALS, RecordWorkflowsDefinition.WORKFLOW_TYPE))
            .withCriteria(new QFilterCriteria("tableName", QCriteriaOperator.EQUALS, "${input.tableName}"))));

      //////////////////////////////////////////////////////////////////////////////
      // place workflowId field after scriptId in whatever section scriptId is in //
      //////////////////////////////////////////////////////////////////////////////
      for(QFieldSection section : tableTriggerTable.getSections())
      {
         int scriptIdIndex = section.getFieldNames().indexOf("scriptId");
         if(scriptIdIndex > -1)
         {
            section.getFieldNames().add(scriptIdIndex + 1, "workflowId");
         }
      }

      //////////////////////////////////////////////////////////////////////////
      // if you have workflows, then you don't necessarily need a script - so //
      // change this field to not be required                                 //
      //////////////////////////////////////////////////////////////////////////
      tableTriggerTable.getField("scriptId").setIsRequired(false);

      ////////////////////////////////////////////////////////////////////////////////////////////
      // but - do add a pre insert/updated validator, to make sure one or the other is selected //
      ////////////////////////////////////////////////////////////////////////////////////////////
      tableTriggerTable.withCustomizer(TableCustomizers.PRE_INSERT_RECORD, new QCodeReference(TableTriggerCustomizerForWorkflows.class));
      tableTriggerTable.withCustomizer(TableCustomizers.PRE_UPDATE_RECORD, new QCodeReference(TableTriggerCustomizerForWorkflows.class));
   }



   /*******************************************************************************
    ** Getter for qBitConfig
    *******************************************************************************/
   @Override
   public WorkflowsQBitConfig getQBitConfig()
   {
      return (this.workflowsQBitConfig);
   }



   /*******************************************************************************
    ** Setter for qBitConfig
    *******************************************************************************/
   public void setQBitConfig(WorkflowsQBitConfig workflowsQBitConfig)
   {
      this.workflowsQBitConfig = workflowsQBitConfig;
   }



   /*******************************************************************************
    ** Fluent setter for qBitConfig
    *******************************************************************************/
   public WorkflowsQBitProducer withQBitConfig(WorkflowsQBitConfig workflowsQBitConfig)
   {
      this.workflowsQBitConfig = workflowsQBitConfig;
      return (this);
   }

}
