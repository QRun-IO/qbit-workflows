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


/*******************************************************************************
 ** Detects whether the legacy qqq-frontend-material-dashboard module is on the
 ** classpath.  It is an optional dependency of this qbit (Next UI hosts don't
 ** ship it), so all code that touches its classes lives in
 ** {@link WorkflowsMaterialDashboardMetaData}, and is only reached when this
 ** check passes.
 **
 ** This class must not reference any material-dashboard type.
 *******************************************************************************/
public final class MaterialDashboardSupport
{
   private static final String PROBE_CLASS_NAME = "com.kingsrook.qqq.frontend.materialdashboard.model.metadata.MaterialDashboardFieldMetaData";

   private static final boolean AVAILABLE = probe();



   /*******************************************************************************
    ** Utility class.
    *******************************************************************************/
   private MaterialDashboardSupport()
   {
   }



   /*******************************************************************************
    ** True if the material-dashboard module's classes can be loaded.
    *******************************************************************************/
   public static boolean isAvailable()
   {
      return (AVAILABLE);
   }



   /*******************************************************************************
    **
    *******************************************************************************/
   private static boolean probe()
   {
      try
      {
         Class.forName(PROBE_CLASS_NAME, false, MaterialDashboardSupport.class.getClassLoader());
         return (true);
      }
      catch(ClassNotFoundException | LinkageError e)
      {
         return (false);
      }
   }
}
