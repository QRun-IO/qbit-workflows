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


import java.net.URL;
import java.net.URLClassLoader;
import com.kingsrook.qbits.workflows.BaseTest;
import com.kingsrook.qbits.workflows.WorkflowsQBitConfig;
import com.kingsrook.qbits.workflows.WorkflowsQBitProducer;
import com.kingsrook.qbits.workflows.definition.WorkflowsRegistry;
import com.kingsrook.qbits.workflows.model.Workflow;
import com.kingsrook.qbits.workflows.model.WorkflowTestAssertion;
import com.kingsrook.qqq.backend.core.context.QContext;
import com.kingsrook.qqq.backend.core.model.metadata.MetaDataProducerMultiOutput;
import com.kingsrook.qqq.backend.core.model.metadata.QInstance;
import com.kingsrook.qqq.backend.core.model.metadata.fields.QFieldMetaData;
import com.kingsrook.qqq.backend.core.model.metadata.tables.QTableMetaData;
import com.kingsrook.qqq.frontend.materialdashboard.model.metadata.MaterialDashboardFieldMetaData;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;


/*******************************************************************************
 ** Unit test for MaterialDashboardSupport - the guard that lets this qbit run
 ** without the (optional) qqq-frontend-material-dashboard module.
 *******************************************************************************/
class MaterialDashboardSupportTest extends BaseTest
{

   /*******************************************************************************
    ** The module is on the test classpath (it's an optional dependency, which
    ** this project itself still gets), so the guard reports it available, and
    ** the form adjusters are applied to the workflowTestAssertion table.
    *******************************************************************************/
   @Test
   void testAvailableWhenModuleOnClasspath()
   {
      assertThat(MaterialDashboardSupport.isAvailable()).isTrue();

      QFieldMetaData variableName = QContext.getQInstance().getTable(WorkflowTestAssertion.TABLE_NAME).getField("variableName");
      assertThat(variableName.getSupplementalMetaData(MaterialDashboardFieldMetaData.TYPE)).isNotNull();
   }



   /*******************************************************************************
    ** Simulates a Next-UI-only runtime classpath where qqq-frontend-material-dashboard
    ** is absent: loading the FormAdjusterInterface implementations under
    ** com.kingsrook.qbits.workflows throws NoClassDefFoundError, and
    ** WorkflowsQBitProducer.produce() must skip them cleanly without failing.
    *******************************************************************************/
   @Test
   void testProduceSucceedsWhenMaterialDashboardFormAdjustersCannotLoad() throws Exception
   {
      URL classesDir = WorkflowsQBitProducer.class.getProtectionDomain().getCodeSource().getLocation();
      ClassLoader parent = Thread.currentThread().getContextClassLoader();
      try(URLClassLoader blockingLoader = new URLClassLoader(new URL[] {classesDir}, parent)
      {
         @Override
         protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException
         {
            if(name.startsWith("com.kingsrook.qqq.frontend.materialdashboard."))
            {
               throw new ClassNotFoundException(name);
            }
            if(name.endsWith("FieldMetaDataAdjuster"))
            {
               Class<?> c = findClass(name);
               if(resolve)
               {
                  resolveClass(c);
               }
               return (c);
            }
            return (super.loadClass(name, resolve));
         }
      })
      {
         Thread.currentThread().setContextClassLoader(blockingLoader);
         try
         {
            QInstance instance = new QInstance();
            MetaDataProducerMultiOutput output = new WorkflowsQBitProducer()
               .withQBitConfig(new WorkflowsQBitConfig().withTableMetaDataCustomizer((i, table) ->
               {
                  table.setBackendName(MEMORY_BACKEND_NAME);
                  return (table);
               }))
               .produce(instance);
            output.addSelfToInstance(instance);

            assertThat(instance.getTable(Workflow.TABLE_NAME)).isNotNull();
            assertThat(instance.getTable(WorkflowTestAssertion.TABLE_NAME)).isNotNull();
            assertThat(instance.getWidget(WorkflowEditorWidget.NAME)).isNotNull();
            assertThat(WorkflowsRegistry.of(instance)).isNotNull();
            assertThat(WorkflowsRegistry.of(instance).getWorkflowType("RecordWorkflow")).isNotNull();
            assertThat(output.get(QTableMetaData.class, Workflow.TABLE_NAME)).isNotNull();
         }
         finally
         {
            Thread.currentThread().setContextClassLoader(parent);
         }
      }
   }
}
