/*
 * SORMAS® - Surveillance Outbreak Response Management & Analysis System
 * Copyright © 2016-2018 Helmholtz-Zentrum für Infektionsforschung GmbH (HZI)
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */

package de.symeda.sormas.app.pathogentest.edit;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.Optional;
import java.util.stream.Collectors;

import android.view.View;

import de.symeda.sormas.api.Disease;
import de.symeda.sormas.api.FormType;
import de.symeda.sormas.api.caze.CaseClassification;
import de.symeda.sormas.api.customizableenum.CustomizableEnum;
import de.symeda.sormas.api.customizableenum.CustomizableEnumType;
import de.symeda.sormas.api.disease.DiseaseVariant;
import de.symeda.sormas.api.environment.environmentsample.Pathogen;
import de.symeda.sormas.api.infrastructure.facility.FacilityDto;
import de.symeda.sormas.api.sample.FinalClassification;
import de.symeda.sormas.api.sample.PCRTestSpecification;
import de.symeda.sormas.api.sample.PathogenTestDto;
import de.symeda.sormas.api.sample.PathogenTestResultType;
import de.symeda.sormas.api.sample.PathogenTestResultVariant;
import de.symeda.sormas.api.sample.PathogenTestType;
import de.symeda.sormas.api.sample.SamplePurpose;
import de.symeda.sormas.api.utils.Antibiogram;
import de.symeda.sormas.api.utils.Gram;
import de.symeda.sormas.api.utils.LabType;
import de.symeda.sormas.api.utils.LatexCulture;
import de.symeda.sormas.api.utils.PosNeg;
import de.symeda.sormas.api.utils.YesNo;
import de.symeda.sormas.api.utils.fieldaccess.UiFieldAccessCheckers;
import de.symeda.sormas.api.utils.fieldvisibility.FieldVisibilityCheckers;
import de.symeda.sormas.app.BaseEditFragment;
import de.symeda.sormas.app.R;
import de.symeda.sormas.app.backend.common.DatabaseHelper;
import de.symeda.sormas.app.backend.config.ConfigProvider;
import de.symeda.sormas.app.backend.facility.Facility;
import de.symeda.sormas.app.backend.sample.PathogenTest;
import de.symeda.sormas.app.backend.sample.Sample;
import de.symeda.sormas.app.component.Item;
import de.symeda.sormas.app.component.controls.ControlPropertyField;
import de.symeda.sormas.app.component.controls.ValueChangeListener;
import de.symeda.sormas.app.databinding.FragmentPathogenTestEditLayoutBinding;
import de.symeda.sormas.app.util.DataUtils;
import de.symeda.sormas.app.util.DiseaseConfigurationCache;

public class PathogenTestEditFragment extends BaseEditFragment<FragmentPathogenTestEditLayoutBinding, PathogenTest, PathogenTest> {

	private PathogenTest record;
	private Sample sample;
	private Disease caseDisease;
	private Disease caseTestedDisease;

	// Enum lists

	private List<Facility> labList;
	private List<Item> testTypeList;
	private List<Item> pcrTestSpecificationList;
	private List<Item> diseaseList;
	private List<Item> diseaseVariantList;
	private List<Item> pathogenList;
	private List<Item> testResultList;
	private List<Item> finalClassificationList;
	private List<Item> caseClassificationList;
	private List<Item> testResultVariationList;

	// Instance methods

	public static PathogenTestEditFragment newInstance(PathogenTest activityRootData) {
		return newInstanceWithFieldCheckers(
			PathogenTestEditFragment.class,
			null,
			activityRootData,
			FieldVisibilityCheckers.withDisease(activityRootData.getTestedDisease()).andWithCountry(ConfigProvider.getServerCountryCode()),
			UiFieldAccessCheckers.forSensitiveData(activityRootData.isPseudonymized(), ConfigProvider.getServerCountryCode()));
	}

	// Overrides

	@Override
	protected String getSubHeadingTitle() {
		return getResources().getString(R.string.heading_pathogen_test_edit);
	}

	@Override
	public PathogenTest getPrimaryData() {
		return record;
	}

	@Override
	protected void prepareFragmentData() {
		record = getActivityRootData();
		sample = record.getSample();
		testTypeList = DataUtils.getEnumItems(PathogenTestType.class, true, getFieldVisibilityCheckers());
		pcrTestSpecificationList = DataUtils.getEnumItems(PCRTestSpecification.class, true);
		labList = DatabaseHelper.getFacilityDao().getActiveLaboratories(true);
		Disease incomingDisease = record.getSample().getAssociatedCase().getDisease();
		Disease incomingTestedDisease = record.getTestedDisease();
		testResultVariationList = DataUtils.getEnumItems(PathogenTestResultVariant.class, true);

		if(incomingTestedDisease != null){
			caseTestedDisease = incomingTestedDisease;
		}

		if(incomingDisease != null){
			caseDisease = incomingDisease;
		}

		List<Disease> diseases = DiseaseConfigurationCache.getInstance().getAllDiseases(true, true, true);
		diseaseList = DataUtils.toItems(diseases);
		if (record.getTestedDisease() != null && !diseases.contains(record.getTestedDisease())) {
			diseaseList.add(DataUtils.toItem(record.getTestedDisease()));
		}

		List<DiseaseVariant> diseaseVariants = DatabaseHelper.getCustomizableEnumValueDao()
			.getEnumValues(
				CustomizableEnumType.DISEASE_VARIANT,
				Optional.ofNullable(record.getTestedDiseaseVariant()).map(CustomizableEnum::getValue).orElse(null),
				record.getTestedDisease());
		diseaseVariantList = DataUtils.toItems(diseaseVariants);
		if (record.getTestedDiseaseVariant() != null && !diseaseVariants.contains(record.getTestedDiseaseVariant())) {
			diseaseVariantList.add(DataUtils.toItem(record.getTestedDiseaseVariant()));
		}

		List<DiseaseVariant> pathogens = DatabaseHelper.getCustomizableEnumValueDao()
			.getEnumValues(
				CustomizableEnumType.PATHOGEN,
				Optional.ofNullable(record.getTestedPathogen()).map(CustomizableEnum::getValue).orElse(null),
				null);
		pathogenList = DataUtils.toItems(pathogens);
		if (record.getTestedPathogen() != null && !diseaseVariants.contains(record.getTestedPathogen())) {
			pathogenList.add(DataUtils.toItem(record.getTestedPathogen()));
		}

		testResultList = DataUtils.toItems(
			Arrays.stream(PathogenTestResultType.values()).filter(type -> type != PathogenTestResultType.NOT_DONE).collect(Collectors.toList()),
			true);

		finalClassificationList = DataUtils.toItems(Arrays.asList(FinalClassification.values()));
	}

	@Override
	public void onLayoutBinding(FragmentPathogenTestEditLayoutBinding contentBinding) {
		contentBinding.setData(record);
		contentBinding.pathogenTestDateSurveillanceSentResultsToDistrict.initializeDateTimeField(getFragmentManager());
		contentBinding.pathogenTestDateDistrictReceivedLabResults.initializeDateTimeField(getFragmentManager());
		contentBinding.pathogenTestLaboratoryDateResultsSentDSD.initializeDateTimeField(getFragmentManager());
		finalClassificationList = DataUtils.toItems(getDiseaseFinalClassifications(record.getTestedDisease()));
		contentBinding.pathogenTestFinalClassification.initializeSpinner(finalClassificationList);
		contentBinding.pathogenTestTestResultVariant.initializeSpinner(testResultVariationList);

		if(record.getSample().getAssociatedCase().getDisease() != null){
			super.hideFieldsForDisease(record.getSample().getAssociatedCase().getDisease(), contentBinding.mainContent, FormType.PATHOGEN_TEST_EDIT);
		}
		contentBinding.setSampleTestsClass(PathogenTestType.class);
		contentBinding.setPosNegClass(PosNeg.class);
		contentBinding.setGramClass(Gram.class);
		contentBinding.setYesNoClass(YesNo.class);
		contentBinding.setAntibiogramClass(Antibiogram.class);

		Set<PathogenTestType> ahfTestTypes = Arrays.stream(PathogenTestType.getAHFTestTypes())
				.filter(c -> c != null)
				.filter(c -> fieldVisibilityCheckers.isVisible(PathogenTestType.class, c.name()))
				.collect(Collectors.toSet());

		List<Item> compatibleItems = DataUtils.toItems(new ArrayList<>(ahfTestTypes));
		compatibleItems.removeIf(item -> item == null || item.toString().isEmpty()); // Remove empty names

		contentBinding.pathogenTestSampleTests.initializeCheckBoxGroup(compatibleItems);
		contentBinding.pathogenTestDateSentReportingHealthFac.initializeDateField(getFragmentManager());
		contentBinding.pathogenTestDateSampleSentRegRefLab.initializeDateField(getFragmentManager());
		contentBinding.pathogenTestLaboratoryDatePcrPerformed.initializeDateField(getFragmentManager());
		contentBinding.pathogenTestLaboratoryDateResultsSentDSD.initializeDateTimeField(getFragmentManager());
		contentBinding.pathogenTestDateSampleSentRegLab.initializeDateField(getFragmentManager());
		if (contentBinding.pathogenTestTestedDisease.getValue() != null) {
			labList = DatabaseHelper.getFacilityDao().getActiveLaboratoriesByDisease((Disease) contentBinding.pathogenTestTestedDisease.getValue(), true);
			contentBinding.pathogenTestLab.setSpinnerData(DataUtils.toItems(labList));
		}
		PathogenTestValidator.initializePathogenTestValidation(contentBinding);

	}

	@Override
	public void onAfterLayoutBinding(FragmentPathogenTestEditLayoutBinding contentBinding) {
		setFieldVisibilitiesAndAccesses(PathogenTestDto.class, contentBinding.mainContent);

		// Initialize ControlSpinnerFields
		contentBinding.pathogenTestTestType.initializeSpinner(testTypeList, new ValueChangeListener() {

			@Override
			public void onChange(ControlPropertyField field) {
				PathogenTestType currentTestType = (PathogenTestType) field.getValue();
				if ((PathogenTestType.PCR_RT_PCR == currentTestType
					&& PathogenTestResultType.POSITIVE == contentBinding.pathogenTestTestResult.getValue())
					|| PathogenTestType.CQ_VALUE_DETECTION == currentTestType) {
					contentBinding.pathogenTestCqValue.setVisibility(View.VISIBLE);
				} else {
					contentBinding.pathogenTestCqValue.hideField(true);
				}

				if (PathogenTestType.PCR_RT_PCR == currentTestType && Disease.CORONAVIRUS == record.getTestedDisease()) {
					getContentBinding().pathogenTestPcrTestSpecification.setVisibility(View.VISIBLE);
				} else {
					getContentBinding().pathogenTestPcrTestSpecification.hideField(false);
				}
			}
		});

		contentBinding.pathogenTestPcrTestSpecification.initializeSpinner(pcrTestSpecificationList);
		contentBinding.pathogenTestTestedDisease.setValue(caseDisease);
		contentBinding.pathogenTestTestedDisease.initializeSpinner(diseaseList, new ValueChangeListener() {

			final Disease currentDisease = record.getTestedDisease();

			@Override
			public void onChange(ControlPropertyField field) {

				if (PathogenTestType.PCR_RT_PCR == record.getTestType() && Disease.CORONAVIRUS == field.getValue()) {
					getContentBinding().pathogenTestPcrTestSpecification.setVisibility(View.VISIBLE);
				} else {
					getContentBinding().pathogenTestPcrTestSpecification.hideField(false);
				}

				updateDiseaseVariantsField(contentBinding);
				if (contentBinding.pathogenTestTestedDisease.getValue() != null) {
					labList = DatabaseHelper.getFacilityDao().getActiveLaboratoriesByDisease((Disease) contentBinding.pathogenTestTestedDisease.getValue(), true);
					contentBinding.pathogenTestLab.setSpinnerData(DataUtils.toItems(labList));
				}
				if (this.currentDisease == null || contentBinding.pathogenTestTestedDisease.getValue() != currentDisease) {
					updateDiseaseVariantsField(contentBinding);
				}
			if(caseDisease != Disease.NEW_INFLUENZA){
				testTypeList = DataUtils.toItems(
						Arrays.asList(PathogenTestType.values()),
						true,
						FieldVisibilityCheckers.withDisease((Disease) field.getValue()),
						PathogenTestType.class);
				contentBinding.pathogenTestTestType.setSpinnerData(testTypeList);
			}}
		});
		contentBinding.pathogenTestTestedDiseaseVariant.initializeSpinner(diseaseVariantList);

		contentBinding.pathogenTestTestedPathogenDetails.setVisibility(GONE);
		contentBinding.pathogenTestTestedPathogen.initializeSpinner(pathogenList, e -> {
			Pathogen pathogen = (Pathogen) e.getValue();
			if (pathogen != null && pathogen.isHasDetails()) {
				contentBinding.pathogenTestTestedPathogenDetails.setVisibility(VISIBLE);
			} else {
				contentBinding.pathogenTestTestedPathogenDetails.setVisibility(GONE);
				contentBinding.pathogenTestTestedPathogenDetails.setValue(null);
			}
		});

		if (sample != null) {
			contentBinding.pathogenTestTestedDiseaseLayout.setVisibility(VISIBLE);
			contentBinding.pathogenTestTestedDisease.setRequired(true);
			contentBinding.pathogenTestTestedPathogen.setVisibility(GONE);
			contentBinding.pathogenTestTestedPathogen.setRequired(false);
		} else {
			contentBinding.pathogenTestTestedDiseaseLayout.setVisibility(GONE);
			contentBinding.pathogenTestTestedDisease.setRequired(false);
			contentBinding.pathogenTestTestedPathogen.setVisibility(VISIBLE);
			contentBinding.pathogenTestTestedPathogen.setRequired(true);
		}

		contentBinding.pathogenTestTestResult.initializeSpinner(testResultList, new ValueChangeListener() {

			@Override
			public void onChange(ControlPropertyField field) {
				PathogenTestResultType currentPathogenTestResult = (PathogenTestResultType) field.getValue();
				if ((PathogenTestType.PCR_RT_PCR == contentBinding.pathogenTestTestType.getValue()
					&& PathogenTestResultType.POSITIVE == currentPathogenTestResult)
					|| PathogenTestType.CQ_VALUE_DETECTION == contentBinding.pathogenTestTestType.getValue()) {
					contentBinding.pathogenTestCqValue.setVisibility(View.VISIBLE);
				} else {
					contentBinding.pathogenTestCqValue.hideField(true);
				}
			}
		});
		contentBinding.pathogenTestFinalClassification.initializeSpinner(finalClassificationList);

		contentBinding.pathogenTestLab.initializeSpinner(DataUtils.toItems(labList), new ValueChangeListener() {

			@Override
			public void onChange(ControlPropertyField field) {
				Facility laboratory = (Facility) field.getValue();
				if (laboratory != null && laboratory.getUuid().equals(FacilityDto.OTHER_FACILITY_UUID)) {
					contentBinding.pathogenTestLabDetails.setVisibility(View.VISIBLE);
				} else {
					contentBinding.pathogenTestLabDetails.hideField(true);
				}
			}
		});

//        // Initialize ControlDateFields
		contentBinding.pathogenTestReportDate.initializeDateField(getFragmentManager());
		contentBinding.pathogenTestTestDateTime.initializeDateTimeField(getFragmentManager());
		contentBinding.pathogenTestDateLabResultsSentDistrict.initializeDateField(getFragmentManager());
		contentBinding.pathogenTestDateLabResultsSentClinician.initializeDateField(getFragmentManager());
		contentBinding.pathogenTestSampleTestResultPCRDate.initializeDateField(getFragmentManager());
		contentBinding.pathogenTestSampleTestResultAntigenDate.initializeDateField(getFragmentManager());
		contentBinding.pathogenTestSampleTestResultIGMDate.initializeDateField(getFragmentManager());
		contentBinding.pathogenTestSampleTestResultIGGDate.initializeDateField(getFragmentManager());
		contentBinding.pathogenTestSampleTestResultImmunoDate.initializeDateField(getFragmentManager());

		contentBinding.pathogenTestSampleTestResultPCR.setVisibility(GONE);
		contentBinding.pathogenTestSampleTestResultPCRDate.setVisibility(GONE);

		contentBinding.pathogenTestSampleTestResultAntigen.setVisibility(GONE);
		contentBinding.pathogenTestSampleTestResultAntigenDate.setVisibility(GONE);

		contentBinding.pathogenTestSampleTestResultIGM.setVisibility(GONE);
		contentBinding.pathogenTestSampleTestResultIGMDate.setVisibility(GONE);

		contentBinding.pathogenTestSampleTestResultIGG.setVisibility(GONE);
		contentBinding.pathogenTestSampleTestResultIGGDate.setVisibility(GONE);

		contentBinding.pathogenTestSampleTestResultImmuno.setVisibility(GONE);
		contentBinding.pathogenTestSampleTestResultImmunoDate.setVisibility(GONE);


		if (sample != null && sample.getSamplePurpose() == SamplePurpose.INTERNAL) {
			contentBinding.pathogenTestLab.setRequired(false);
		}


		switch (record.getSample().getAssociatedCase().getDisease()){
			case YELLOW_FEVER:
				handleYellowFever();
				break;
			case IMMEDIATE_CASE_BASED_FORM_OTHER_CONDITIONS:
				handleIDSR();
				break;
			case UNSPECIFIED_VHF:
				handleAHF();
				break;
			case NEW_INFLUENZA:
				handleILI();
				break;
			case CSM:
				handleCSM();
				break;
			case MONKEYPOX:
				handleMPox();
				break;
			default:
		}


		contentBinding.pathogenTestTestedDisease.addValueChangedListener(new ValueChangeListener() {
			@Override
			public void onChange(ControlPropertyField field) {
				Disease disease = (Disease) field.getValue();
				if (disease == null) {
					return;
				}

				finalClassificationList = DataUtils.toItems(getDiseaseFinalClassifications(disease));
				contentBinding.pathogenTestFinalClassification.setSpinnerData(finalClassificationList);
			}
		});
	}

	private void updateDiseaseVariantsField(FragmentPathogenTestEditLayoutBinding contentBinding) {
		DiseaseVariant selectedVariant = (DiseaseVariant) contentBinding.pathogenTestTestedDiseaseVariant.getValue();
		List<DiseaseVariant> diseaseVariants = DatabaseHelper.getCustomizableEnumValueDao()
			.getEnumValues(
				CustomizableEnumType.DISEASE_VARIANT,
				Optional.ofNullable(record.getTestedDiseaseVariant()).map(CustomizableEnum::getValue).orElse(null),
				record.getTestedDisease());
		diseaseVariantList.clear();
		diseaseVariantList.addAll(DataUtils.toItems(diseaseVariants));
		contentBinding.pathogenTestTestedDiseaseVariant.setSpinnerData(diseaseVariantList);
		if (diseaseVariants.contains(selectedVariant)) {
			contentBinding.pathogenTestTestedDiseaseVariant.setValue(selectedVariant);
		} else {
			contentBinding.pathogenTestTestedDiseaseVariant.setValue(null);
		}
		contentBinding.pathogenTestTestedDiseaseVariant.setVisibility(DataUtils.emptyOrWithOneNullItem(diseaseVariantList) ? GONE : VISIBLE);
	}

	@Override
	public int getEditLayout() {
		return R.layout.fragment_pathogen_test_edit_layout;
	}

	private void handleYellowFever() {
		getContentBinding().pathogenTestTestedDisease.setEnabled(false);
	}

	private void handleIDSR() {
		// Disable the field
		getContentBinding().pathogenTestTestedDisease.setEnabled(false);

		Disease suspectedDisease = record.getSample().getSuspectedDisease();

		if (suspectedDisease != null) {
			List<Item> filteredDiseaseList = Collections.singletonList(DataUtils.toItem(suspectedDisease));

			getContentBinding().pathogenTestTestedDisease.initializeSpinner(filteredDiseaseList);
			getContentBinding().pathogenTestTestedDisease.setValue(suspectedDisease);
		}
	}


	public List<FinalClassification> getDiseaseFinalClassifications(Disease disease) {
		if (disease == null) {
			return FinalClassification.DEFAULT;
		}
		switch (disease) {
			case MEASLES:
				return FinalClassification.measlesClass;
			case YELLOW_FEVER:
				return FinalClassification.YF_CLASSIFICATION;
			default:
				return FinalClassification.DEFAULT;
		}
	}


	private void handleAHF() {
		List<Disease> testedDiseases = Arrays.stream(Disease.AHF_DISEASES.toArray(new Disease[0]))
				.filter(c -> fieldVisibilityCheckers.isVisible(Disease.class, c.name()))
				.collect(Collectors.toList());

		List<Item> itemList = DataUtils.toItems(testedDiseases);

		Disease currentTestedDisease = record.getTestedDisease();

		//TODO: FIX THIS TO GET TESTED DISEASE
		if (currentTestedDisease != null) {
			if (testedDiseases.contains(currentTestedDisease)) {
				getContentBinding().pathogenTestTestedDisease.initializeSpinner(itemList);
				getContentBinding().pathogenTestTestedDisease.setValue(DataUtils.toItem(currentTestedDisease));
			} else {
				itemList.add(DataUtils.toItem(currentTestedDisease));
				getContentBinding().pathogenTestTestedDisease.initializeSpinner(itemList);
				getContentBinding().pathogenTestTestedDisease.setValue(DataUtils.toItem(currentTestedDisease));
			}
		} else {
			getContentBinding().pathogenTestTestedDisease.initializeSpinner(itemList);
		}

		applySampleTestsVisibility(getContentBinding().pathogenTestSampleTests.getSelectedValues());

		getContentBinding().pathogenTestSampleTests.setOnValueChangeListener(selectedValues -> {
			applySampleTestsVisibility(getContentBinding().pathogenTestSampleTests.getSelectedValues());
		});
	}

	private void applySampleTestsVisibility(List<String> selectedItems) {
		if (selectedItems == null) {
			selectedItems = Collections.emptyList();
		}

		boolean pcr = selectedItems.contains(PathogenTestType.PCR.toString());
		getContentBinding().pathogenTestSampleTestResultPCR.setVisibility(pcr ? View.VISIBLE : View.GONE);
		getContentBinding().pathogenTestSampleTestResultPCRDate.setVisibility(pcr ? View.VISIBLE : View.GONE);

		boolean antigen = selectedItems.contains(PathogenTestType.ANTIGEN_DETECTION.toString());
		getContentBinding().pathogenTestSampleTestResultAntigen.setVisibility(antigen ? View.VISIBLE : View.GONE);
		getContentBinding().pathogenTestSampleTestResultAntigenDate.setVisibility(antigen ? View.VISIBLE : View.GONE);

		boolean isIGMSelected = selectedItems.contains(PathogenTestType.IGM_SERUM_ANTIBODY.toString());
		getContentBinding().pathogenTestSampleTestResultIGM.setVisibility(isIGMSelected ? View.VISIBLE : View.GONE);
		getContentBinding().pathogenTestSampleTestResultIGMDate.setVisibility(isIGMSelected ? View.VISIBLE : View.GONE);

		boolean isIGGSelected = selectedItems.contains(PathogenTestType.IGG_SERUM_ANTIBODY.toString());
		getContentBinding().pathogenTestSampleTestResultIGG.setVisibility(isIGGSelected ? View.VISIBLE : View.GONE);
		getContentBinding().pathogenTestSampleTestResultIGGDate.setVisibility(isIGGSelected ? View.VISIBLE : View.GONE);

		boolean isImmunoSelected = selectedItems.contains(PathogenTestType.IMMUNO.toString());
		getContentBinding().pathogenTestSampleTestResultImmuno.setVisibility(isImmunoSelected ? View.VISIBLE : View.GONE);
		getContentBinding().pathogenTestSampleTestResultImmunoDate.setVisibility(isImmunoSelected ? View.VISIBLE : View.GONE);
	}

	private void handleMPox() {
		getContentBinding().pathogenTestTestDateTime.setEnabled(false);
	}



	private void handleILI(){
		List<PathogenTestType> iliTestTypeList = Arrays.asList(PathogenTestType.PCR_RT_PCR, PathogenTestType.OTHER);
		getContentBinding().pathogenTestTestType.initializeSpinner(DataUtils.toItems(iliTestTypeList));

		List<PathogenTestResultType> iliTestResultType = Arrays.asList(PathogenTestResultType.INDETERMINATE,PathogenTestResultType.POSITIVE, PathogenTestResultType.NEGATIVE);
		getContentBinding().pathogenTestTestResult.initializeSpinner(DataUtils.toItems(iliTestResultType));
		getContentBinding().pathogenTestTestResultForSecondDisease.initializeSpinner(DataUtils.toItems(iliTestResultType));

		// Get the coronavirus disease
		Disease coronaDisease = null;
		for (Disease disease : DiseaseConfigurationCache.getInstance().getAllDiseases(true, true, true)) {
			if (Disease.CORONAVIRUS.equals(disease)) {
				coronaDisease = disease;
				break;
			}
		}

		if (coronaDisease != null) {
			List<Item> coronaDiseaseItemList = Collections.singletonList(DataUtils.toItem(coronaDisease));
			getContentBinding().pathogenTestSecondTestedDisease.initializeSpinner(coronaDiseaseItemList);
			getContentBinding().pathogenTestSecondTestedDisease.setValue(DataUtils.toItem(coronaDisease));
			getContentBinding().pathogenTestSecondTestedDisease.setEnabled(false);
		}
	}

	private void handleCSM(){
		//latex
		List<LatexCulture> latexList = Arrays.stream(LatexCulture.LATEX.toArray(new LatexCulture[0]))
				.filter(c -> fieldVisibilityCheckers.isVisible(LatexCulture.class, c.name()))
				.collect(Collectors.toList());

		List<Item> itemList = DataUtils.toItems(latexList);
		getContentBinding().pathogenTestLaboratoryLatex.initializeSpinner(itemList);

		//culture
		List<LatexCulture> cultureList = Arrays.stream(LatexCulture.LAB_CULTURE.toArray(new LatexCulture[0]))
				.filter(c -> fieldVisibilityCheckers.isVisible(LatexCulture.class, c.name()))
				.collect(Collectors.toList());

		List<Item> itemCultureList = DataUtils.toItems(cultureList);
		getContentBinding().pathogenTestLaboratoryCulture.initializeSpinner(itemCultureList);

		List<Item> antibiogramList = DataUtils.getEnumItems(Antibiogram.class);

		getContentBinding().pathogenTestLaboratoryCeftriaxone.initializeSpinner(antibiogramList);
		getContentBinding().pathogenTestLaboratoryPenicillinG.initializeSpinner(antibiogramList);
		getContentBinding().pathogenTestLaboratoryAmoxycillin.initializeSpinner(antibiogramList);
		getContentBinding().pathogenTestLaboratoryOxacillin.initializeSpinner(antibiogramList);
		getContentBinding().pathogenTestLaboratoryPcrOptions.initializeSpinner(itemCultureList);

		Set<CaseClassification> allowedClassifications = EnumSet.of(
				CaseClassification.CONFIRMED,
				CaseClassification.PROBABLE,
				CaseClassification.SUSPECT
		);

		caseClassificationList = DataUtils.toItems(
				Arrays.stream(CaseClassification.values())
						.filter(Objects::nonNull)
						.filter(allowedClassifications::contains)
						.collect(Collectors.toList())
		);

		caseClassificationList = caseClassificationList.stream()
				.filter(item -> item != null)
				.filter(item -> item.getKey() != null && !item.getKey().trim().isEmpty())
				.filter(item -> item.getValue() != null)
				.collect(Collectors.toList());

		getContentBinding().pathogenTestLaboratoryFinalClassification.setEnumItems(caseClassificationList);

		List<Item> labTypeList = DataUtils.getEnumItems(LabType.class);
		getContentBinding().pathogenTestLaboratoryType.initializeSpinner(labTypeList);
		getContentBinding().pathogenTestLaboratoryType.setValue(labTypeList.get(0));
		getContentBinding().pathogenTestLaboratoryType.setRequired(true);

		getContentBinding().pathogenTestLaboratoryType.addValueChangedListener(field -> {
			LabType selectedItem = (LabType) getContentBinding().pathogenTestLaboratoryType.getValue();

			hideAllComponents();

			if (selectedItem == LabType.DISTRICT_LAB){
				getContentBinding().pathogenTestHeadingDistrictLaboratory.setVisibility(VISIBLE);
				showComponentsForDistrictLab();
			}
			else if (selectedItem == LabType.REGIONAL_LAB){
				getContentBinding().pathogenTestHeadingRegionalLaboratory.setVisibility(VISIBLE);
				showComponentsForRegionalLab();
			}
			else if(selectedItem == LabType.REFERENCE_LAB){
				getContentBinding().pathogenTestHeadingReferenceLaboratory.setVisibility(VISIBLE);
				showComponentsForReferenceLab();
			}

		});

	}

	private void showComponentsForDistrictLab() {
		getContentBinding().pathogenTestLaboratoryLatexOtherResults.setVisibility(VISIBLE);
		getContentBinding().pathogenTestDateSentReportingHealthFac.setVisibility(VISIBLE);
		getContentBinding().pathogenTestDateSampleSentRegRefLab.setVisibility(VISIBLE);
	}

	private void showComponentsForRegionalLab() {
		getContentBinding().pathogenTestLaboratoryCulture.setVisibility(VISIBLE);
		getContentBinding().pathogenTestLaboratoryCultureOther.setVisibility(VISIBLE);
		getContentBinding().pathogenTestLaboratoryLatexOtherResults.setVisibility(VISIBLE);
		getContentBinding().pathogenTestLaboratoryCeftriaxone.setVisibility(VISIBLE);
		getContentBinding().pathogenTestLaboratoryAmoxycillin.setVisibility(VISIBLE);
		getContentBinding().pathogenTestLaboratoryPenicillinG.setVisibility(VISIBLE);
		getContentBinding().pathogenTestLaboratoryOxacillin.setVisibility(VISIBLE);
		getContentBinding().pathogenTestLaboratoryAntibiogramOther.setVisibility(VISIBLE);
		getContentBinding().pathogenTestDateSampleSentRegLab.setVisibility(VISIBLE);

	}

	private void showComponentsForReferenceLab() {
		getContentBinding().pathogenTestLaboratoryCulture.setVisibility(VISIBLE);
		getContentBinding().pathogenTestLaboratoryCultureOther.setVisibility(VISIBLE);
		getContentBinding().pathogenTestLaboratoryOtherTests.setVisibility(VISIBLE);
		getContentBinding().pathogenTestLaboratoryCeftriaxone.setVisibility(VISIBLE);
		getContentBinding().pathogenTestLaboratoryAmoxycillin.setVisibility(VISIBLE);
		getContentBinding().pathogenTestLaboratoryPenicillinG.setVisibility(VISIBLE);
		getContentBinding().pathogenTestLaboratoryOxacillin.setVisibility(VISIBLE);
		getContentBinding().pathogenTestLaboratoryAntibiogramOther.setVisibility(VISIBLE);
		getContentBinding().pathogenTestLaboratoryDatePcrPerformed.setVisibility(VISIBLE);
		getContentBinding().pathogenTestLaboratoryPcrOptions.setVisibility(VISIBLE);
		getContentBinding().pathogenTestLaboratorySerotype.setVisibility(VISIBLE);
		getContentBinding().pathogenTestLaboratoryFinalResults.setVisibility(VISIBLE);
		getContentBinding().pathogenTestLaboratoryObservations.setVisibility(VISIBLE);
		getContentBinding().pathogenTestLaboratoryDateResultsSentDSD.setVisibility(VISIBLE);
		getContentBinding().pathogenTestLaboratoryFinalClassification.setVisibility(VISIBLE);
		getContentBinding().pathogenTestLaboratoryLatexOtherResults.setVisibility(VISIBLE);
	}


	private void hideAllComponents() {
		getContentBinding().pathogenTestHeadingDistrictLaboratory.setVisibility(GONE);
		getContentBinding().pathogenTestHeadingRegionalLaboratory.setVisibility(GONE);
		getContentBinding().pathogenTestHeadingReferenceLaboratory.setVisibility(GONE);
		getContentBinding().pathogenTestLaboratoryObservations.setVisibility(GONE);
		getContentBinding().pathogenTestLaboratoryDatePcrPerformed.setVisibility(GONE);
		getContentBinding().pathogenTestLaboratoryPcrOptions.setVisibility(GONE);
		getContentBinding().pathogenTestLaboratorySerotype.setVisibility(GONE);
		getContentBinding().pathogenTestLaboratoryFinalClassification.setVisibility(GONE);
		getContentBinding().pathogenTestLaboratoryFinalResults.setVisibility(GONE);
		getContentBinding().pathogenTestLaboratoryAntibiogramOther.setVisibility(GONE);
		getContentBinding().pathogenTestLaboratoryCulture.setVisibility(GONE);
		getContentBinding().pathogenTestLaboratoryCultureOther.setVisibility(GONE);
		getContentBinding().pathogenTestLaboratoryOtherTests.setVisibility(GONE);
		getContentBinding().pathogenTestDateSampleSentRegLab.setVisibility(GONE);
		getContentBinding().pathogenTestDateSampleSentRegRefLab.setVisibility(GONE);
		getContentBinding().pathogenTestLaboratoryCeftriaxone.setVisibility(GONE);
		getContentBinding().pathogenTestLaboratoryAmoxycillin.setVisibility(GONE);
		getContentBinding().pathogenTestLaboratoryPenicillinG.setVisibility(GONE);
		getContentBinding().pathogenTestLaboratoryOxacillin.setVisibility(GONE);
		getContentBinding().pathogenTestLaboratoryLatexOtherResults.setVisibility(GONE);
		getContentBinding().pathogenTestLaboratoryDateResultsSentDSD.setVisibility(GONE);

	}

}
