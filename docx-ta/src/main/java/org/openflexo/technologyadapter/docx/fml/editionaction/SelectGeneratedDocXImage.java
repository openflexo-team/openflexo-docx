/**
 * 
 * Copyright (c) 2014-2015, Openflexo
 * 
 * This file is part of Excelconnector, a component of the software infrastructure 
 * developed at Openflexo.
 * 
 * 
 * Openflexo is dual-licensed under the European Union Public License (EUPL, either 
 * version 1.1 of the License, or any later version ), which is available at 
 * https://joinup.ec.europa.eu/software/page/eupl/licence-eupl
 * and the GNU General Public License (GPL, either version 3 of the License, or any 
 * later version), which is available at http://www.gnu.org/licenses/gpl.html .
 * 
 * You can redistribute it and/or modify under the terms of either of these licenses
 * 
 * If you choose to redistribute it and/or modify under the terms of the GNU GPL, you
 * must include the following additional permission.
 *
 *          Additional permission under GNU GPL version 3 section 7
 *
 *          If you modify this Program, or any covered work, by linking or 
 *          combining it with software containing parts covered by the terms 
 *          of EPL 1.0, the licensors of this Program grant you additional permission
 *          to convey the resulting work. * 
 * 
 * This software is distributed in the hope that it will be useful, but WITHOUT ANY 
 * WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A 
 * PARTICULAR PURPOSE. 
 *
 * See http://www.openflexo.org/license.html for details.
 * 
 * 
 * Please contact Openflexo (openflexo-contacts@openflexo.org)
 * or visit www.openflexo.org if you need additional information.
 * 
 */

package org.openflexo.technologyadapter.docx.fml.editionaction;

import java.util.List;
import java.util.logging.Logger;

import org.openflexo.connie.DataBinding;
import org.openflexo.connie.DataBinding.BindingDefinitionType;
import org.openflexo.foundation.doc.FlexoDocElement;
import org.openflexo.foundation.doc.FlexoDocRun;
import org.openflexo.foundation.fml.annotations.FML;
import org.openflexo.foundation.fml.annotations.FMLAttribute;
import org.openflexo.foundation.fml.editionaction.EditionAction;
import org.openflexo.foundation.fml.rt.error.FMLResolutionError;
import org.openflexo.foundation.fml.rt.error.FMLTechnologyError;
import org.openflexo.foundation.fml.rt.error.FMLNullReferenceError;
import org.openflexo.foundation.fml.rt.error.FMLEvaluation;
import org.openflexo.foundation.fml.rt.error.FMLExecutionException;
import org.openflexo.foundation.fml.rt.ModelSlotInstance;
import org.openflexo.foundation.fml.rt.RunTimeEvaluationContext;
import org.openflexo.pamela.annotations.Getter;
import org.openflexo.pamela.annotations.ImplementationClass;
import org.openflexo.pamela.annotations.ModelEntity;
import org.openflexo.pamela.annotations.PropertyIdentifier;
import org.openflexo.pamela.annotations.Setter;
import org.openflexo.technologyadapter.docx.DocXModelSlot;
import org.openflexo.technologyadapter.docx.DocXTechnologyAdapter;
import org.openflexo.technologyadapter.docx.fml.DocXImageRole;
import org.openflexo.technologyadapter.docx.model.DocXDocument;
import org.openflexo.technologyadapter.docx.model.DocXDrawingRun;
import org.openflexo.technologyadapter.docx.model.DocXFragment;
import org.openflexo.technologyadapter.docx.model.DocXParagraph;

/**
 * This {@link EditionAction} allows to lookup a drawing run in a generated document matching a template drawing run
 * 
 * @author sylvain
 *
 */
@ModelEntity
@ImplementationClass(SelectGeneratedDocXImage.SelectGeneratedDocXImageImpl.class)
@FML("SelectGeneratedDocXImage")
public interface SelectGeneratedDocXImage extends DocXImageAction {

	@PropertyIdentifier(type = String.class)
	public static final String PARAGRAPH_ID_KEY = "paragraphIdentifier";

	@PropertyIdentifier(type = Integer.class)
	public static final String RUN_INDEX_KEY = "runIndex";

	@PropertyIdentifier(type = DataBinding.class)
	public static final String DOCUMENT_FRAGMENT_KEY = "documentFragment";

	/**
	 * Return identifier of paragraph where is located the searched DrawingRun, in the template resource<br>
	 * Note that is not the identifier of paragraph that is to be managed at run-time
	 * 
	 * @return
	 */
	@Getter(PARAGRAPH_ID_KEY)
	@FMLAttribute(PARAGRAPH_ID_KEY)
	public String getParagraphIdentifier();

	/**
	 * Sets identifier of paragraph where is located the searched DrawingRun, in the template resource<br>
	 * 
	 * @param identifier
	 */
	@Setter(PARAGRAPH_ID_KEY)
	public void setParagraphIdentifier(String identifier);

	/**
	 * Return index of DrawingRun in its paragraph, in the template resource<br>
	 * 
	 * @return
	 */
	@Getter(value = RUN_INDEX_KEY, defaultValue = "-1")
	@FMLAttribute(RUN_INDEX_KEY)
	public int getRunIndex();

	/**
	 * Sets index of DrawingRun in its paragraph, in the template resource<br>
	 * 
	 * @param identifier
	 */
	@Setter(RUN_INDEX_KEY)
	public void setRunIndex(int index);

	/**
	 * Return the fragment in the document resource (not in the template) where to restrict search<br>
	 * Note that this fragment might be null, in this case, lookup fragment in the whole document
	 * 
	 * @return
	 */
	@Getter(value = DOCUMENT_FRAGMENT_KEY)
	@FMLAttribute(DOCUMENT_FRAGMENT_KEY)
	public DataBinding<DocXFragment> getDocumentFragment();

	/**
	 * Sets the fragment in the document resource (not in the template) where to restrict search<br>
	 * Note that if this fragment is null, the fragment will be searched in the whole document
	 * 
	 * @param fragment
	 */
	@Setter(DOCUMENT_FRAGMENT_KEY)
	public void setDocumentFragment(DataBinding<DocXFragment> fragment);

	public static abstract class SelectGeneratedDocXImageImpl extends DocXImageActionImpl implements SelectGeneratedDocXImage {

		private static final Logger logger = Logger.getLogger(SelectGeneratedDocXImage.class.getPackage().getName());

		private DataBinding<DocXFragment> documentFragment;

		@Override
		public String getParagraphIdentifier() {
			if (getAssignedFlexoProperty() instanceof DocXImageRole) {
				return ((DocXImageRole) getAssignedFlexoProperty()).getParagraphId();
			}
			return (String) performSuperGetter(PARAGRAPH_ID_KEY);
		}

		@Override
		public int getRunIndex() {
			if (getAssignedFlexoProperty() instanceof DocXImageRole) {
				return ((DocXImageRole) getAssignedFlexoProperty()).getRunIndex();
			}
			return (Integer) performSuperGetter(RUN_INDEX_KEY);
		}

		@Override
		public DataBinding<DocXFragment> getDocumentFragment() {
			if (documentFragment == null) {
				documentFragment = new DataBinding<>(this, DocXFragment.class, BindingDefinitionType.GET);
				documentFragment.setBindingName("documentFragment");
			}
			return documentFragment;
		}

		@Override
		public void setDocumentFragment(DataBinding<DocXFragment> documentFragment) {
			if (documentFragment != null) {
				documentFragment.setOwner(this);
				documentFragment.setBindingName("documentFragment");
				documentFragment.setDeclaredType(DocXFragment.class);
				documentFragment.setBindingDefinitionType(BindingDefinitionType.GET);
			}
			this.documentFragment = documentFragment;
			notifiedBindingChanged(this.documentFragment);
		}

		@Override
		public DocXDrawingRun execute(RunTimeEvaluationContext evaluationContext) throws FMLExecutionException {

			// The idea is to access the underying role, asserting this role was assigned to this EditionAction
			// Assigned to no role, or to a role without model slot: a mistake of the FML, not a missing generated part
			if (getAssignedFlexoRole() == null || getAssignedFlexoRole().getModelSlot() == null) {
				throw new FMLResolutionError(getImplementedInterface().getSimpleName() + " must be assigned to a role of a DocX model slot");
			}
			if (getAssignedFlexoRole() != null && getAssignedFlexoRole().getModelSlot() != null) {
				DocXModelSlot modelSlot = (DocXModelSlot) getAssignedFlexoRole().getModelSlot();
				// Try with the FlexoConceptInstance
				ModelSlotInstance<?, ?> fciMsi = evaluationContext.getFlexoConceptInstance().getModelSlotInstance(modelSlot);
				DocXDocument document = fciMsi != null ? (DocXDocument) fciMsi.getAccessedResourceData() : null;
				if (document == null) {
					// Try with the parent VirtualModelInstance
					ModelSlotInstance<?, ?> msi = evaluationContext.getVirtualModelInstance().getModelSlotInstance(modelSlot);
					document = msi != null ? (DocXDocument) msi.getAccessedResourceData() : null;
				}
				if (document == null) {
					throw new FMLNullReferenceError("No document of the model slot " + modelSlot.getName() + " to select from");
				}

				List<? extends FlexoDocElement<DocXDocument, DocXTechnologyAdapter>> searchArea = document.getElements();
				if (getDocumentFragment() != null && getDocumentFragment().isSet()) {
					DocXFragment searchAreaFragment = null;
					searchAreaFragment = FMLEvaluation.evaluate(getDocumentFragment(), evaluationContext, this);
					if (searchAreaFragment != null) {
						// System.out.println("Restrict search to " + searchAreaFragment);
						searchArea = searchAreaFragment.getElements();
					}
				}

				for (FlexoDocElement<DocXDocument, DocXTechnologyAdapter> e : searchArea) {
					if (e instanceof DocXParagraph && e.getBaseIdentifier() != null
							&& e.getBaseIdentifier().equals(getParagraphIdentifier())) {
						// Found paragraph !!!!!!!
						DocXParagraph paragraph = (DocXParagraph) e;
						if (getRunIndex() > -1 && getRunIndex() < paragraph.getRuns().size()) {
							FlexoDocRun<?, ?> run = paragraph.getRuns().get(getRunIndex());
							if (run instanceof DocXDrawingRun) {
								return (DocXDrawingRun) run;
							}
						}
					}
				}
			}

			// Nothing generated from the template in the document (CORE-F-11, decided with the user)
			throw new FMLTechnologyError("Could not find image matching template paragraph " + getParagraphIdentifier() + " in the generated document");
		}

	}
}
