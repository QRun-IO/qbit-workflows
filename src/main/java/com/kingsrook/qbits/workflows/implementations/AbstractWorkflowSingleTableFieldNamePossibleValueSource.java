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

package com.kingsrook.qbits.workflows.implementations;


import com.kingsrook.qbits.workflows.implementations.recordworkflows.RecordWorkflowFieldNamePossibleValueSource;
import com.kingsrook.qqq.backend.core.exceptions.QException;
import com.kingsrook.qqq.backend.core.model.actions.values.SearchPossibleValueSourceInput;
import com.kingsrook.qqq.backend.core.model.metadata.QInstance;
import com.kingsrook.qqq.backend.core.model.metadata.possiblevalues.QPossibleValueSource;


/*******************************************************************************
 * specialization of RecordWorkflowFieldNamePossibleValueSource that works for
 * only a single table - as specified in the abstract getTableName method.
 *******************************************************************************/
public abstract class AbstractWorkflowSingleTableFieldNamePossibleValueSource extends RecordWorkflowFieldNamePossibleValueSource
{

   /***************************************************************************
    * specify the name for the possible value source produced by the implementation
    ***************************************************************************/
   public abstract String getName();


   /***************************************************************************
    * specify the tableName used in for the PVS produced by the implementation
    ***************************************************************************/
   public abstract String getTableName();



   /***************************************************************************
    *
    ***************************************************************************/
   @Override
   public QPossibleValueSource produce(QInstance qInstance) throws QException
   {
      QPossibleValueSource possibleValueSource = super.produce(qInstance);
      possibleValueSource.setName(getName());

      return (possibleValueSource);
   }



   /***************************************************************************
    *
    ***************************************************************************/
   @Override
   protected final String getTableName(SearchPossibleValueSourceInput input)
   {
      return getTableName();
   }
}
