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

package de.symeda.sormas.app.sample.edit;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;

import com.google.android.gms.common.api.CommonStatusCodes;

import android.content.Intent;
import android.view.View;

import androidx.annotation.Nullable;

import de.symeda.sormas.api.Disease;
import de.symeda.sormas.api.FormType;
import de.symeda.sormas.api.feature.FeatureType;
import de.symeda.sormas.api.infrastructure.facility.FacilityDto;
import de.symeda.sormas.api.sample.AdditionalTestType;
import de.symeda.sormas.api.sample.IpSampleTestType;
import de.symeda.sormas.api.sample.FilterChangingFrequency;
import de.symeda.sormas.api.sample.PathogenTestResultType;
import de.symeda.sormas.api.sample.PathogenTestType;
import de.symeda.sormas.api.sample.PosNegEq;
import de.symeda.sormas.api.sample.SampleDto;
import de.symeda.sormas.api.sample.SampleMaterial;
import de.symeda.sormas.api.sample.SamplePurpose;
import de.symeda.sormas.api.sample.SampleSource;
import de.symeda.sormas.api.sample.SamplingReason;
import de.symeda.sormas.api.sample.SpecimenCondition;
import de.symeda.sormas.api.user.UserRight;
import de.symeda.sormas.api.utils.CsfAppearance;
import de.symeda.sormas.api.utils.CsfReason;
import de.symeda.sormas.api.utils.InjectionSite;
import de.symeda.sormas.api.utils.PosNeg;
import de.symeda.sormas.api.utils.SampleContainerUsed;
import de.symeda.sormas.api.utils.YesNo;
import de.symeda.sormas.api.utils.fieldaccess.UiFieldAccessCheckers;
import de.symeda.sormas.api.utils.fieldvisibility.FieldVisibilityCheckers;
import de.symeda.sormas.api.utils.pseudonymization.SampleDispatchMode;
import de.symeda.sormas.app.BaseEditFragment;
import de.symeda.sormas.app.R;
import de.symeda.sormas.app.backend.common.DatabaseHelper;
import de.symeda.sormas.app.backend.config.ConfigProvider;
import de.symeda.sormas.app.backend.facility.Facility;
import de.symeda.sormas.app.backend.sample.AdditionalTest;
import de.symeda.sormas.app.backend.sample.PathogenTest;
import de.symeda.sormas.app.backend.sample.Sample;
import de.symeda.sormas.app.barcode.BarcodeActivity;
import de.symeda.sormas.app.component.Item;
import de.symeda.sormas.app.databinding.FragmentSampleEditLayoutBinding;
import de.symeda.sormas.app.sample.read.SampleReadActivity;
import de.symeda.sormas.app.util.DataUtils;

import de.symeda.sormas.api.utils.ExamResult;
import de.symeda.sormas.api.utils.YesNoUnknown;
import de.symeda.sormas.api.sample.FinalClassification;
import de.symeda.sormas.app.util.DiseaseConfigurationCache;

public class SampleEditFragment extends BaseEditFragment<FragmentSampleEditLayoutBinding, Sample, Sample> {

	private Sample record;
	private Sample referredSample;
	private PathogenTest mostRecentTest;
	private AdditionalTest mostRecentAdditionalTests;

	// Enum lists

	private List<Item> sampleMaterialList;
	private List<Item> sampleSourceList;
	private List<Facility> labList;
	private List<Item> samplePurposeList;
	private List<Item> samplingReasonList;
	private List<Item> csfReasonList;
	private List<Item> appearanceOfCsfList;
	private List<String> requestedPathogenTests = new ArrayList<>();
	private List<String> requestedSampleMaterials = new ArrayList<>();
	private List<String> requestedAdditionalTests = new ArrayList<>();
	private List<Item> finalTestResults;
	private List<Item> suspectedList;
	private List<String> ipSampleTestResults = new ArrayList<>();
	private List<Item> posNegList;
	private List<Item> posNegEqList;
	private List<Item> frequencyOfChangingFiltersList;
	private List<Item> finalClassificationList;
	private  List<Item> finalExamResultList;
	private List<Item> injectionSiteList;
	private List<Item> finalLabResultsList;
	private List<Item> pathogenTestList = new ArrayList<>();

	public static SampleEditFragment newInstance(Sample activityRootData) {
		return newInstanceWithFieldCheckers(
			SampleEditFragment.class,
			null,
			activityRootData,
			FieldVisibilityCheckers.withDisease(getDiseaseOfAssociatedEntity(activityRootData)).andWithCountry(ConfigProvider.getServerCountryCode()),
			UiFieldAccessCheckers.forSensitiveData(activityRootData.isPseudonymized(), ConfigProvider.getServerCountryCode()),
			UserRight.SAMPLE_EDIT);
	}

	private void setUpControlListeners(FragmentSampleEditLayoutBinding contentBinding) {
		if (!StringUtils.isEmpty(record.getReferredToUuid())) {
			contentBinding.sampleReferredToUuid.setOnClickListener(new View.OnClickListener() {

				@Override
				public void onClick(View view) {
					if (referredSample != null) {
						// Activity needs to be destroyed because it is only resumed, not created otherwise
						// and therefore the record uuid is not changed
						if (getActivity() != null) {
							getActivity().finish();
						}
						SampleReadActivity.startActivity(getActivity(), record.getUuid());
					}
				}
			});
		}
	}

	private void setUpFieldVisibilities(final FragmentSampleEditLayoutBinding contentBinding) {
		// Most recent test layout
		if (!record.isReceived() || record.getSpecimenCondition() != SpecimenCondition.ADEQUATE) {
			contentBinding.mostRecentTestLayout.setVisibility(GONE);
		} else {
			if (mostRecentTest != null) {
				contentBinding.noRecentTest.setVisibility(GONE);
			}
		}

		// Most recent additional tests layout
		if (ConfigProvider.hasUserRight(UserRight.ADDITIONAL_TEST_VIEW)
				&& !DatabaseHelper.getFeatureConfigurationDao().isFeatureDisabled(FeatureType.ADDITIONAL_TESTS)) {
			if (!record.isReceived()
					|| record.getSpecimenCondition() != SpecimenCondition.ADEQUATE
					|| !record.getAdditionalTestingRequested()
					|| mostRecentAdditionalTests == null) {
				contentBinding.mostRecentAdditionalTestsLayout.setVisibility(GONE);
			} else {
				if (!mostRecentAdditionalTests.hasArterialVenousGasValue()) {
					contentBinding.mostRecentAdditionalTests.arterialVenousGasLayout.setVisibility(GONE);
				}
			}
		} else {
			contentBinding.mostRecentAdditionalTestsLayout.setVisibility(GONE);
		}

		/*if (record.getId() == null) {
			contentBinding.samplePathogenTestResult.setVisibility(GONE);
		}*/
	}

	// Overrides

	@Override
	protected String getSubHeadingTitle() {
		return getResources().getString(R.string.caption_sample_information);
	}

	@Override
	public Sample getPrimaryData() {
		return record;
	}

	@Override
	protected void prepareFragmentData() {
		record = getActivityRootData();
		if (record.getId() != null) {
			mostRecentTest = DatabaseHelper.getSampleTestDao().queryMostRecentBySample(record);
			if (ConfigProvider.hasUserRight(UserRight.ADDITIONAL_TEST_VIEW)
					&& !DatabaseHelper.getFeatureConfigurationDao().isFeatureDisabled(FeatureType.ADDITIONAL_TESTS)) {
				mostRecentAdditionalTests = DatabaseHelper.getAdditionalTestDao().queryMostRecentBySample(record);
			}
		}
		if (!StringUtils.isEmpty(record.getReferredToUuid())) {
			referredSample = DatabaseHelper.getSampleDao().queryUuid(record.getReferredToUuid());
		} else {
			referredSample = null;
		}

		sampleMaterialList = buildSampleMaterialList();
		sampleSourceList = DataUtils.getEnumItems(SampleSource.class, true);
		labList = DatabaseHelper.getFacilityDao().getActiveLaboratoriesByDisease(getDiseaseOfAssociatedEntity(record), true);
		samplePurposeList = DataUtils.getEnumItems(SamplePurpose.class, true);
		samplingReasonList = DataUtils.getEnumItems(SamplingReason.class, true, getFieldVisibilityCheckers());
		csfReasonList = DataUtils.getEnumItems(CsfReason.class, true, getFieldVisibilityCheckers());
		appearanceOfCsfList = DataUtils.getEnumItems(CsfAppearance.class, true, getFieldVisibilityCheckers());

		List<Disease> diseases = DiseaseConfigurationCache.getInstance().getAllDiseases(true, true, true);
		suspectedList = DataUtils.toItems(diseases);
		posNegList = DataUtils.getEnumItems(PosNegEq.class, true);
		posNegEqList = DataUtils.getEnumItems(PosNegEq.class, true);
		posNegList.remove(new Item<>(PosNegEq.EQU.toString(), PosNegEq.EQU));

		for (PathogenTestType pathogenTest : record.getRequestedPathogenTests()) {
			requestedPathogenTests.clear();
			if (pathogenTest != PathogenTestType.OTHER) {
				requestedPathogenTests.add(pathogenTest.toString());
			}
		}


		for (IpSampleTestType ipSampleTestType : record.getIpSampleTestResults()) {
			ipSampleTestResults.clear();
			ipSampleTestResults.add(ipSampleTestType.toString());
		}

		if (ConfigProvider.hasUserRight(UserRight.ADDITIONAL_TEST_VIEW)
				&& !DatabaseHelper.getFeatureConfigurationDao().isFeatureDisabled(FeatureType.ADDITIONAL_TESTS)) {
			requestedAdditionalTests.clear();
			for (AdditionalTestType additionalTest : record.getRequestedAdditionalTests()) {
				requestedAdditionalTests.add(additionalTest.toString());
			}
		}
		finalTestResults = DataUtils.toItems(Arrays.asList(PathogenTestResultType.values()));

		/*if (record.getId() != null) {
			if (DatabaseHelper.getSampleTestDao()
				.queryBySample(record)
				.stream()
				.allMatch(pathogenTest -> pathogenTest.getTestResult() == PathogenTestResultType.PENDING)) {
				finalTestResults = DataUtils.toItems(Arrays.asList(PathogenTestResultType.values()));
			} else {
				finalTestResults = DataUtils.toItems(
					Arrays.stream(PathogenTestResultType.values())
						.filter(type -> type != PathogenTestResultType.NOT_DONE)
						.collect(Collectors.toList()));
			}
		}*/
	}

	private List<Item> buildSampleMaterialList() {

		final SampleMaterial currentMaterial = record.getSampleMaterial();

		return DataUtils.getEnumItems(SampleMaterial.class, true, getFieldVisibilityCheckers())
			.stream()
			.filter(item -> {
				SampleMaterial material = (SampleMaterial) item.getValue();
				if (material == null || material == currentMaterial) {
					return true;
				}
				return !material.isDeprecated();
			})
			.sorted(Comparator.comparing(Item::getKey, String.CASE_INSENSITIVE_ORDER))
			.collect(Collectors.toList());
	}

	@Override
	public void onLayoutBinding(FragmentSampleEditLayoutBinding contentBinding) {
		setUpControlListeners(contentBinding);

		contentBinding.setData(record);
		contentBinding.setPathogenTest(mostRecentTest);
		contentBinding.setAdditionalTest(mostRecentAdditionalTests);
		contentBinding.setReferredSample(referredSample);

		SampleValidator.initializeSampleValidation(contentBinding);

		contentBinding.setPathogenTestTypeClass(PathogenTestType.class);
		contentBinding.setAdditionalTestTypeClass(AdditionalTestType.class);
		contentBinding.setSampleDispatchModeClass(SampleDispatchMode.class);
		contentBinding.setYesNoClass(YesNo.class);
		contentBinding.setIpSampleTestTypeClass(IpSampleTestType.class);
		contentBinding.setSampleMaterialClass(SampleMaterial.class);
		contentBinding.setCsfAppearanceClass(CsfAppearance.class);
		contentBinding.setSampleContainerUsedClass(SampleContainerUsed.class);

		contentBinding.sampleSelectedResultIGM.initializeSpinner(posNegEqList);
		contentBinding.sampleSelectedResultPcr.initializeSpinner(posNegList);
		contentBinding.sampleSelectedResultPrnt.initializeSpinner(posNegList);
		contentBinding.sampleAppearanceOfCsf.initializeSpinner(appearanceOfCsfList);
		contentBinding.sampleCsfReason.initializeSpinner(csfReasonList);

		// Initialize ControlDateFields and ControlDateTimeFields
		contentBinding.sampleSampleDateTime.initializeDateTimeField(getFragmentManager());
		contentBinding.sampleShipmentDate.initializeDateField(getFragmentManager());
		contentBinding.sampleReceivedDateTime.initializeDateTimeField(getFragmentManager());
		contentBinding.sampleSelectedResultIGMDate.initializeDateField(getFragmentManager());
		contentBinding.sampleSelectedResultPcrDate.initializeDateField(getFragmentManager());
		contentBinding.sampleSelectedResultPrntDate.initializeDateField(getFragmentManager());
		contentBinding.sampleDateSpecimenReceivedAtRegion.initializeDateField(getFragmentManager());
		contentBinding.sampleDateSpecimenReceivedAtRegion.initializeDateField(getFragmentManager());
		contentBinding.sampleDateSpecimenReceivedAtNational.initializeDateField(getFragmentManager());
		contentBinding.sampleDateSpecimenReceivedAtNational.initializeDateField(getFragmentManager());
		contentBinding.sampleSentForConfirmationNationalDate.initializeDateField(getFragmentManager());
		contentBinding.sampleDateResultReceivedNational.initializeDateField(getFragmentManager());
		contentBinding.sampleDateFormReceivedAtDistrict.initializeDateField(getFragmentManager());
		contentBinding.sampleDateFormSentToDistrict.initializeDateField(getFragmentManager());
		contentBinding.sampleDateFormSentToHigherLevel.initializeDateField(getFragmentManager());
		contentBinding.sampleInoculationTimeTransportMedia.initializeDateField(getFragmentManager());
		contentBinding.sampleDateSampleSentToLab.initializeDateField(getFragmentManager());
		contentBinding.sampleDistrictNotificationDate.initializeDateField(getFragmentManager());
		contentBinding.sampleDateFormSentToRegion.initializeDateField(getFragmentManager());
		contentBinding.sampleDateFormReceivedAtRegion.initializeDateField(getFragmentManager());
		contentBinding.sampleDateFormSentToNational.initializeDateField(getFragmentManager());
		contentBinding.sampleDateFormReceivedAtNational.initializeDateField(getFragmentManager());
		contentBinding.sampleDateFirstSpecimen.initializeDateField(getFragmentManager());
		contentBinding.sampleDateSecondSpecimen.initializeDateField(getFragmentManager());
		contentBinding.sampleDateSpecimenSentNationalLevel.initializeDateField(getFragmentManager());
		contentBinding.sampleDateSpecimenReceivedNationalLevel.initializeDateField(getFragmentManager());
		contentBinding.sampleDateSpecimenSentInter.initializeDateField(getFragmentManager());
		contentBinding.sampleDateSpecimenReceivedInter.initializeDateField(getFragmentManager());
		contentBinding.sampleDateCombinedCellCultureResults.initializeDateField(getFragmentManager());
		contentBinding.sampleDateSentToNationalRegLab.initializeDateField(getFragmentManager());
		contentBinding.sampleDateDifferentiationSentToEpi.initializeDateField(getFragmentManager());
		contentBinding.sampleDateDifferentiationReceivedFromEpi.initializeDateField(getFragmentManager());
		contentBinding.sampleDateIsolateSentForSequencing.initializeDateField(getFragmentManager());
		contentBinding.sampleDateSeqResultsSentToProgram.initializeDateField(getFragmentManager());
		contentBinding.sampleDateFollowUpExam.initializeDateField(getFragmentManager());
		contentBinding.sampleLaboratorySampleDateReceived.initializeDateField(getFragmentManager());
		contentBinding.setSpecimenConditionClass(SpecimenCondition.class);
		contentBinding.setExamResultClass(ExamResult.class);
		contentBinding.setYesNoUnknownClass(YesNoUnknown.class);
		contentBinding.setFinalClassificationClass(FinalClassification.class);
		contentBinding.setInjectionSiteClas(InjectionSite.class);
		contentBinding.sampleDateSpecimenSentToRegion.initializeDateField(getFragmentManager());
		contentBinding.sampleDateSpecimenSentToNational.initializeDateField(getFragmentManager());

		if(record.getAssociatedCase().getDisease() != null){
			super.hideFieldsForDisease(record.getAssociatedCase().getDisease(), contentBinding.mainContent, FormType.SAMPLE_EDIT);
		}
		contentBinding.setFilterChangingFrequencyClass(FilterChangingFrequency.class);
		finalLabResultsList = DataUtils.getEnumItems(PosNeg.class, true);
		contentBinding.sampleFinalLabResults.initializeSpinner(finalLabResultsList);
		contentBinding.samplePathogenTestResult.setEnabled(false);
		pathogenTestList = DataUtils.getEnumItems(PathogenTestType.class, true);
		contentBinding.sampleRequestedPathogenTests.initializeCheckBoxGroup(pathogenTestList);

	}

	@Override
	public void onAfterLayoutBinding(final FragmentSampleEditLayoutBinding contentBinding) {
		super.onAfterLayoutBinding(contentBinding);
		setFieldVisibilitiesAndAccesses(SampleDto.class, contentBinding.mainContent);
		setUpFieldVisibilities(contentBinding);

		// Initialize ControlSpinnerFields
		contentBinding.sampleSampleMaterial.initializeSpinner(sampleMaterialList);
		contentBinding.sampleSampleSource.initializeSpinner(sampleSourceList);
		contentBinding.samplePurpose.setEnabled(referredSample == null || record.getSamplePurpose() != SamplePurpose.EXTERNAL);
		contentBinding.sampleLab.initializeSpinner(DataUtils.toItems(labList), field -> {
			Facility laboratory = (Facility) field.getValue();
			if (laboratory != null && laboratory.getUuid().equals(FacilityDto.OTHER_FACILITY_UUID)) {
				contentBinding.sampleLabDetails.setVisibility(View.VISIBLE);
			} else {
				contentBinding.sampleLabDetails.hideField(true);
			}
		});

		/*if (finalTestResults != null) {
			contentBinding.samplePathogenTestResult.initializeSpinner(finalTestResults);
			if (contentBinding.samplePathogenTestResult.getValue() == null) {
				contentBinding.samplePathogenTestResult.setValue(PathogenTestResultType.PENDING);
			}
		}*/
		contentBinding.samplePathogenTestResult.initializeSpinner(finalTestResults);

		contentBinding.samplePurpose.initializeSpinner(samplePurposeList, field -> {
			SamplePurpose samplePurpose = (SamplePurpose) field.getValue();
			if (SamplePurpose.EXTERNAL == samplePurpose) {
				contentBinding.externalSampleFieldsLayout.setVisibility(VISIBLE);
				/*contentBinding.samplePathogenTestingRequested
					.setVisibility(ConfigProvider.getUser().equals(record.getReportingUser()) ? VISIBLE : GONE);*/
				contentBinding.sampleAdditionalTestingRequested
						.setVisibility(ConfigProvider.getUser().equals(record.getReportingUser()) ? VISIBLE : GONE);
			} else {
				contentBinding.sampleShipped.setValue(null);
				contentBinding.sampleShipmentDate.setValue(null);
				contentBinding.sampleShipmentDetails.setValue(null);
				contentBinding.sampleReceived.setValue(false);
				contentBinding.sampleReceivedDateTime.setValue(null);
				contentBinding.externalSampleFieldsLayout.setVisibility(GONE);
				contentBinding.samplePathogenTestingRequested.setVisibility(GONE);
				contentBinding.sampleAdditionalTestingRequested.setVisibility(GONE);
			}
			updateExternalSampleShipmentReceivedRequired(contentBinding);
		});

		contentBinding.sampleSuspectedDisease.initializeSpinner(suspectedList);
		contentBinding.sampleSamplingReason.initializeSpinner(samplingReasonList);


		// Initialize on clicks
		contentBinding.buttonScanFieldSampleId.setOnClickListener((View v) -> {
			Intent intent = new Intent(getContext(), BarcodeActivity.class);
			startActivityForResult(intent, BarcodeActivity.RC_BARCODE_CAPTURE);
		});

		// Disable fields the user doesn't have access to - this involves almost all fields when
		// the user is not the one that originally reported the sample
		if (!ConfigProvider.getUser().equals(record.getReportingUser())) {
			contentBinding.sampleSampleDateTime.setEnabled(false);
			contentBinding.sampleSampleMaterial.setEnabled(false);
			contentBinding.sampleSampleMaterialText.setEnabled(false);
			contentBinding.sampleSampleSource.setEnabled(false);
			contentBinding.sampleLab.setEnabled(false);
			contentBinding.sampleLabDetails.setEnabled(false);
			contentBinding.sampleShipped.setEnabled(false);
			contentBinding.sampleShipmentDate.setEnabled(false);
			contentBinding.sampleShipmentDetails.setEnabled(false);
			contentBinding.samplePurpose.setEnabled(false);
			contentBinding.sampleReceived.setEnabled(false);
			contentBinding.sampleReceivedDateTime.setEnabled(false);
			contentBinding.sampleLabSampleID.setEnabled(false);
			contentBinding.sampleSpecimenCondition.setEnabled(false);
			contentBinding.samplePathogenTestingRequested.setVisibility(GONE);
			contentBinding.sampleRequestedPathogenTests.setVisibility(GONE);
			contentBinding.sampleAdditionalTestingRequested.setVisibility(GONE);
			contentBinding.sampleRequestedAdditionalTests.setVisibility(GONE);

			if (!requestedPathogenTests.isEmpty()) {
				contentBinding.sampleRequestedPathogenTestsTags.setTags(requestedPathogenTests);
				if (StringUtils.isEmpty(record.getRequestedOtherPathogenTests())) {
					contentBinding.sampleRequestedOtherPathogenTests.setVisibility(GONE);
				}
			} else {
				contentBinding.sampleRequestedPathogenTestsTags.setVisibility(GONE);
				contentBinding.sampleRequestedOtherPathogenTests.setVisibility(GONE);
			}

			if (ConfigProvider.hasUserRight(UserRight.ADDITIONAL_TEST_VIEW)
					&& !DatabaseHelper.getFeatureConfigurationDao().isFeatureDisabled(FeatureType.ADDITIONAL_TESTS)) {
				if (!requestedAdditionalTests.isEmpty()) {
					contentBinding.sampleRequestedAdditionalTestsTags.setTags(requestedAdditionalTests);
					if (StringUtils.isEmpty(record.getRequestedOtherAdditionalTests())) {
						contentBinding.sampleRequestedOtherAdditionalTests.setVisibility(GONE);
					}
				} else {
					contentBinding.sampleRequestedAdditionalTestsTags.setVisibility(GONE);
					contentBinding.sampleRequestedOtherAdditionalTests.setVisibility(GONE);
				}
			}

			if (requestedPathogenTests.isEmpty() && requestedAdditionalTests.isEmpty()) {
				contentBinding.pathogenTestingDivider.setVisibility(GONE);
			}
		} else {
			contentBinding.sampleRequestedPathogenTestsTags.setVisibility(GONE);
			contentBinding.sampleRequestedPathogenTests.removeItem(PathogenTestType.OTHER);
			contentBinding.sampleRequestedAdditionalTestsTags.setVisibility(GONE);
		}

		if (!ConfigProvider.hasUserRight(UserRight.ADDITIONAL_TEST_VIEW)
				&& !DatabaseHelper.getFeatureConfigurationDao().isFeatureDisabled(FeatureType.ADDITIONAL_TESTS)) {
			contentBinding.additionalTestingLayout.setVisibility(GONE);
		}
//		contentBinding.sampleRequestedSampleMaterialsTags.setTags(requestedSampleMaterials);

		//Yellow Fever
		List<SampleMaterial> allowedMaterials = Arrays.asList(
				SampleMaterial.BLOOD,
				SampleMaterial.SERUM,
				SampleMaterial.POST_MORTEM_LIVER_SPECIMEN
		);

		List<Item> filteredSampleMaterialList = sampleMaterialList.stream()
				.filter(item -> allowedMaterials.contains(item.getValue()))
				.collect(Collectors.toList());

		contentBinding.sampleRequestedSampleMaterials.initializeCheckBoxGroup(filteredSampleMaterialList);

		if (record.getRequestedSampleMaterials() != null) {
			contentBinding.sampleRequestedSampleMaterials.setValue(
					record.getRequestedSampleMaterials().stream()
							.filter(allowedMaterials::contains)
							.collect(Collectors.toList())
			);
		}

		contentBinding.sampleSelectedResultIGM.setVisibility(View.GONE);
		contentBinding.sampleSelectedResultIGMDate.setVisibility(View.GONE);
		contentBinding.sampleSelectedResultPcr.setVisibility(View.GONE);
		contentBinding.sampleSelectedResultPcrDate.setVisibility(View.GONE);
		contentBinding.sampleSelectedResultPrnt.setVisibility(View.GONE);
		contentBinding.sampleSelectedResultPrntDate.setVisibility(View.GONE);

		contentBinding.sampleIpSampleTestResults.setOnValueChangeListener(selectedValues -> {
			List<String> selectedItems = contentBinding.sampleIpSampleTestResults.getSelectedValues();

			boolean elisa = selectedItems != null && selectedItems.contains("Elisa IgM");
			contentBinding.sampleSelectedResultIGM.setVisibility(elisa ? View.VISIBLE : View.GONE);
			contentBinding.sampleSelectedResultIGMDate.setVisibility(elisa ? View.VISIBLE : View.GONE);

			boolean pcr = selectedItems != null && selectedItems.contains(IpSampleTestType.PCR.name());
			contentBinding.sampleSelectedResultPcr.setVisibility(pcr ? View.VISIBLE : GONE);
			contentBinding.sampleSelectedResultPcrDate.setVisibility(pcr ? View.VISIBLE : GONE);

			boolean prnt = selectedItems != null && selectedItems.contains(IpSampleTestType.PRNT.name());
			contentBinding.sampleSelectedResultPrnt.setVisibility(prnt ? View.VISIBLE : GONE);
			contentBinding.sampleSelectedResultPrntDate.setVisibility(prnt ? View.VISIBLE : GONE);


		});


		switch (record.getAssociatedCase().getDisease()){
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
			case CHOLERA:
				handleCholera();
				break;
			case MONKEYPOX:
				handleMpox();
				break;
			case AFP:
				handleAFP();
				break;
			default:
		}

		updateExternalSampleShipmentReceivedRequired(contentBinding);
		contentBinding.sampleShipped.addValueChangedListener(f -> updateExternalSampleShipmentReceivedRequired(contentBinding));
		contentBinding.sampleReceived.addValueChangedListener(f -> updateExternalSampleShipmentReceivedRequired(contentBinding));

		frequencyOfChangingFiltersList = DataUtils.getEnumItems(FilterChangingFrequency.class, true);
		contentBinding.sampleFrequencyOfChangingFilters.initializeSpinner(frequencyOfChangingFiltersList);

		finalClassificationList = DataUtils.getEnumItems(FinalClassification.class, true);
		contentBinding.sampleAfpFinalClassification.initializeSpinner(finalClassificationList);
		finalExamResultList = DataUtils.getEnumItems(ExamResult.class,true);
		contentBinding.sampleResultExam.initializeSpinner(finalExamResultList);
	}

	@Override
	public int getEditLayout() {
		return R.layout.fragment_sample_edit_layout;
	}

	@Override
	public boolean isShowSaveAction() {
		return ConfigProvider.hasUserRight(UserRight.SAMPLE_EDIT);
	}

	@Override
	public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
		if (requestCode == BarcodeActivity.RC_BARCODE_CAPTURE) {
			if (resultCode == CommonStatusCodes.SUCCESS && data != null) {
				getContentBinding().sampleFieldSampleID.setValue(data.getStringExtra(BarcodeActivity.BARCODE_RESULT));
			}
		} else {
			super.onActivityResult(requestCode, resultCode, data);
		}
	}

	protected static Disease getDiseaseOfAssociatedEntity(Sample sample) {
		if (sample.getAssociatedCase() != null) {
			return sample.getAssociatedCase().getDisease();
		} else if (sample.getAssociatedContact() != null) {
			return sample.getAssociatedContact().getDisease();
		} else if (sample.getAssociatedEventParticipant() != null) {
			return sample.getAssociatedEventParticipant().getEvent().getDisease();
		} else {
			return null;
		}
	}

	private void handleYellowFever() {
		List<PathogenTestResultType> yellowFeverTestResults = Arrays.asList(
				PathogenTestResultType.PENDING,
				PathogenTestResultType.POSITIVE,
				PathogenTestResultType.NEGATIVE
		);
		getContentBinding().samplePathogenTestResult.initializeSpinner(DataUtils.toItems(yellowFeverTestResults));
		getContentBinding().samplePathogenTestingRequested.setVisibility(GONE);
	}

	private void handleIDSR() {
	/*	List<Disease> idsrSuspectedList = Arrays.asList(
				Disease.AHF,
				Disease.AFP,
				Disease.CORONAVIRUS,
				Disease.CHIKUNGUNYA,
				Disease.CHOLERA,
				Disease.CONGENITAL_RUBELLA,
				Disease.DENGUE,
				Disease.EVD,
				Disease.FOODBORNE_ILLNESS
		);
		getContentBinding().sampleSuspectedDisease.initializeSpinner(DataUtils.toItems(idsrSuspectedList));*/

		List<SampleMaterial> idsrSampleMaterialList = Arrays.asList(
				SampleMaterial.BLOOD,
				SampleMaterial.PLASMA,
				SampleMaterial.SERUM,
				SampleMaterial.ASPIRATE,
				SampleMaterial.CEREBROSPINAL_FLUID,
				SampleMaterial.PUS,
				SampleMaterial.SALIVA,
				SampleMaterial.BIOPSY,
				SampleMaterial.STOOL,
				SampleMaterial.URETHRAL,
				SampleMaterial.SPUTUM,
				SampleMaterial.FOOD_WATER
		);

		getContentBinding().sampleSampleMaterial.initializeSpinner(DataUtils.toItems(idsrSampleMaterialList));
	}

	private void handleCholera() {
		List<SampleMaterial> sampleMaterialList = Arrays.asList(
				SampleMaterial.STOOL,
				SampleMaterial.VOMITUS,
				SampleMaterial.WATER,
				SampleMaterial.FOOD_ITEM,
				SampleMaterial.OTHER
		);
		getContentBinding().sampleSampleMaterial.initializeSpinner(DataUtils.toItems(sampleMaterialList));

//		List<Item> compatibleItems = DataUtils.toItems(new ArrayList<>(PathogenTestType.getCholeraPathogenTests()));
//		compatibleItems.removeIf(item -> item == null || item.toString().isEmpty()); // Remove empty names
//		getContentBinding().sampleRequestedPathogenTests.initializeCheckBoxGroup(compatibleItems);
//		List<PathogenTestType> pathogenTestTypesAllowed = Arrays.asList(PathogenTestType.ANTIBODY_DETECTION);
//		List<Item> filteredPathogenTestTypesAllowed = injectionSiteList.stream()
//				.filter(item -> pathogenTestTypesAllowed.contains(item.getValue()))
//				.collect(Collectors.toList());


		List<PathogenTestType> requestedPathogenTestsAllowed = PathogenTestType.getCholeraPathogenTests();
		List<Item> filteredRequestedPathogenTestsAllowed = pathogenTestList.stream()
				.filter(item -> requestedPathogenTestsAllowed.contains(item.getValue()))
				.collect(Collectors.toList());
		getContentBinding().sampleRequestedPathogenTests.initializeCheckBoxGroup(filteredRequestedPathogenTestsAllowed);

		if (record.getRequestedPathogenTests() != null) {
			getContentBinding().sampleRequestedPathogenTests.setValue(
					record.getRequestedPathogenTests().stream()
							.filter(requestedPathogenTestsAllowed::contains)
							.collect(Collectors.toList())
			);
		}

	}

	private void handleMpox(){
		List<SampleMaterial> idsrSampleMaterialList = Arrays.asList(
				SampleMaterial.BLOOD,
				SampleMaterial.CRUST,
				SampleMaterial.SWAB
		);

		getContentBinding().sampleSampleMaterial.initializeSpinner(DataUtils.toItems(idsrSampleMaterialList));
	}

	private void updateExternalSampleShipmentReceivedRequired(FragmentSampleEditLayoutBinding b) {
		if (b.externalSampleFieldsLayout.getVisibility() != VISIBLE) {
			b.sampleShipmentDate.setRequired(false);
			b.sampleReceivedDateTime.setRequired(false);
			return;
		}
		b.sampleShipmentDate.setRequired(Boolean.TRUE.equals(b.sampleShipped.getValue()));
		b.sampleReceivedDateTime.setRequired(Boolean.TRUE.equals(b.sampleReceived.getValue()));
	}

	private void handleAHF() {
		if (getContentBinding().sampleHasSampleBeenCollected.getValue() == null) {
			getContentBinding().sampleSampleDateTime.setVisibility(View.GONE);
			getContentBinding().sampleSampleDateTime.setRequired(false);
		} else {
			int visibility = (getContentBinding().sampleHasSampleBeenCollected.getValue() == YesNo.YES ? View.VISIBLE : View.GONE);
			getContentBinding().sampleSampleDateTime.setVisibility(visibility);
			getContentBinding().sampleSampleDateTime.setRequired(visibility == View.VISIBLE);
		}

		getContentBinding().sampleHasSampleBeenCollected.addValueChangedListener(field -> {
			int visibility = (field.getValue() == YesNo.YES ? View.VISIBLE : View.GONE);
			getContentBinding().sampleSampleDateTime.setVisibility(visibility);
			getContentBinding().sampleSampleDateTime.setRequired(visibility == View.VISIBLE);
		});

		List<SampleMaterial> ahfSampleMaterialList = Arrays.asList(
				SampleMaterial.BLOOD, SampleMaterial.PLASMA_SERUM, SampleMaterial.SALIVA, SampleMaterial.URINE,	SampleMaterial.BIOPSY, SampleMaterial.CARDIAC,SampleMaterial.BLOOD_ANTI_COAGULANT,	SampleMaterial.OTHER
		);

		getContentBinding().sampleSampleMaterial.initializeSpinner(DataUtils.toItems(ahfSampleMaterialList));
	}
	private void handleILI() {
		List<SampleMaterial> iliSampleMaterialList = Arrays.asList(
				SampleMaterial.NASOPHARYNGEAL_SWAB, SampleMaterial.OROPHARYNGEAL_SWAB, SampleMaterial.ORO_NASO, SampleMaterial.SERA, SampleMaterial.PLASMA, SampleMaterial.OTHER
		);

		getContentBinding().sampleSampleMaterial.initializeSpinner(DataUtils.toItems(iliSampleMaterialList));
	}

	private void handleCSM() {

		if (getContentBinding().sampleCsfSampleCollected.getValue() == null) {
			getContentBinding().sampleSampleDateTime.setVisibility(View.GONE);
			getContentBinding().sampleSampleDateTime.setRequired(false);
		} else {
			int visibility = (getContentBinding().sampleCsfSampleCollected.getValue() == YesNo.YES ? View.VISIBLE : View.GONE);
			getContentBinding().sampleSampleDateTime.setVisibility(visibility);
			getContentBinding().sampleSampleDateTime.setRequired(visibility == View.VISIBLE);
		}

		getContentBinding().sampleCsfSampleCollected.addValueChangedListener(field -> {
			int visibility = (field.getValue() == YesNo.YES ? View.VISIBLE : View.GONE);
			getContentBinding().sampleSampleDateTime.setVisibility(visibility);
			getContentBinding().sampleSampleDateTime.setRequired(visibility == View.VISIBLE);
		});

	}

	private void handleAFP() {
		Set<InjectionSite> allowedInjections = EnumSet.of(
				InjectionSite.LEFT_ARM,
				InjectionSite.LEFT_LEG,
				InjectionSite.RIGHT_ARM,
				InjectionSite.RIGHT_LEG
		);
		injectionSiteList = DataUtils.toItems(
				Arrays.stream(InjectionSite.values())
						.filter(Objects::nonNull)
						.filter(allowedInjections::contains)
						.collect(Collectors.toList())
		);
		injectionSiteList = injectionSiteList.stream()
				.filter(item -> item != null)
				.filter(item -> item.getKey() != null && !item.getKey().trim().isEmpty())
				.filter(item -> item.getValue() != null)
				.collect(Collectors.toList());
		getContentBinding().sampleResidualAnalysis.setEnumItems(injectionSiteList);
	}

}
