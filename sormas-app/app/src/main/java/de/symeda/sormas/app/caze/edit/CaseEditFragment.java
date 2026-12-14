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

package de.symeda.sormas.app.caze.edit;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static de.symeda.sormas.api.caze.CaseConfirmationBasis.CLINICAL_CONFIRMATION;
import static de.symeda.sormas.api.caze.CaseConfirmationBasis.EPIDEMIOLOGICAL_CONFIRMATION;
import static de.symeda.sormas.api.caze.CaseConfirmationBasis.LABORATORY_DIAGNOSTIC_CONFIRMATION;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import android.webkit.WebView;
import androidx.fragment.app.FragmentActivity;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.EnumSet;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import de.symeda.sormas.api.CountryHelper;
import de.symeda.sormas.api.Disease;
import de.symeda.sormas.api.FormType;
import de.symeda.sormas.api.caze.CaseClassification;
import de.symeda.sormas.api.caze.CaseConfirmationBasis;
import de.symeda.sormas.api.caze.CaseDataDto;
import de.symeda.sormas.api.caze.CaseOrigin;
import de.symeda.sormas.api.caze.CaseOutcome;
import de.symeda.sormas.api.caze.ContactTracingContactType;
import de.symeda.sormas.api.caze.DengueFeverType;
import de.symeda.sormas.api.caze.EndOfIsolationReason;
import de.symeda.sormas.api.caze.HospitalWardType;
import de.symeda.sormas.api.caze.IdsrType;
import de.symeda.sormas.api.caze.InfectionSetting;
import de.symeda.sormas.api.caze.InvestigationStatus;
import de.symeda.sormas.api.caze.NotifiedList;
import de.symeda.sormas.api.caze.PlagueType;
import de.symeda.sormas.api.caze.QuarantineReason;
import de.symeda.sormas.api.caze.RabiesType;
//import de.symeda.sormas.api.caze.ReportingType;
import de.symeda.sormas.api.caze.TransmissionClassification;
import de.symeda.sormas.api.caze.Trimester;
import de.symeda.sormas.api.caze.VaccinationInfoSource;
import de.symeda.sormas.api.caze.VaccinationRoutine;
import de.symeda.sormas.api.caze.Vaccine;
import de.symeda.sormas.api.caze.VaccineManufacturer;
import de.symeda.sormas.api.caze.caseimport.MotherVaccinationStatus;
import de.symeda.sormas.api.caze.surveillancereport.ReportingType;
import de.symeda.sormas.api.caze.VaccinationStatus;
import de.symeda.sormas.api.contact.QuarantineType;
import de.symeda.sormas.api.customizableenum.CustomizableEnum;
import de.symeda.sormas.api.customizableenum.CustomizableEnumType;
import de.symeda.sormas.api.disease.DiseaseVariant;
import de.symeda.sormas.api.event.TypeOfPlace;
import de.symeda.sormas.api.i18n.I18nProperties;
import de.symeda.sormas.api.infrastructure.facility.FacilityDto;
import de.symeda.sormas.api.infrastructure.facility.FacilityTypeGroup;
import de.symeda.sormas.api.person.ApproximateAgeType;
import de.symeda.sormas.api.person.Sex;
import de.symeda.sormas.api.user.DefaultUserRole;
import de.symeda.sormas.api.user.JurisdictionLevel;
import de.symeda.sormas.api.user.UserRight;
import de.symeda.sormas.api.utils.CardOrHistory;
import de.symeda.sormas.api.utils.DataHelper;
import de.symeda.sormas.api.utils.DateHelper;
import de.symeda.sormas.api.utils.VaccineTypes;
import de.symeda.sormas.api.utils.YesNoUnknown;
import de.symeda.sormas.api.utils.fieldaccess.UiFieldAccessCheckers;
import de.symeda.sormas.api.utils.fieldvisibility.FieldVisibilityCheckers;
import de.symeda.sormas.api.utils.fieldvisibility.checkers.CountryFieldVisibilityChecker;
import de.symeda.sormas.app.BaseActivity;
import de.symeda.sormas.app.BaseEditFragment;
import de.symeda.sormas.app.R;
import de.symeda.sormas.app.backend.caze.Case;
import de.symeda.sormas.app.backend.classification.DiseaseClassificationAppHelper;
import de.symeda.sormas.app.backend.classification.DiseaseClassificationCriteria;
import de.symeda.sormas.app.backend.common.DatabaseHelper;
import de.symeda.sormas.app.backend.config.ConfigProvider;
import de.symeda.sormas.app.backend.hospitalization.Hospitalization;
import de.symeda.sormas.app.backend.facility.Facility;
import de.symeda.sormas.app.backend.user.User;
import de.symeda.sormas.app.backend.user.UserRole;
import de.symeda.sormas.app.component.Item;
import de.symeda.sormas.app.component.controls.ControlPropertyField;
import de.symeda.sormas.app.component.controls.ValueChangeListener;
import de.symeda.sormas.app.component.dialog.ConfirmationDialog;
import de.symeda.sormas.app.component.dialog.InfoDialog;
import de.symeda.sormas.app.core.notification.NotificationHelper;
import de.symeda.sormas.app.core.notification.NotificationType;
import de.symeda.sormas.app.databinding.DialogClassificationRulesLayoutBinding;
import de.symeda.sormas.app.databinding.FragmentCaseEditLayoutBinding;
import de.symeda.sormas.app.person.edit.PersonValidator;
import de.symeda.sormas.app.util.DataUtils;
import de.symeda.sormas.app.util.DiseaseConfigurationCache;
//import de.symeda.sormas.app.util.InfrastructureHelper;
import de.symeda.sormas.app.util.FieldVisibilityAndAccessHelper;
import de.symeda.sormas.app.util.InfrastructureDaoHelper;
import de.symeda.sormas.app.util.InfrastructureFieldsDependencyHandler;
import de.symeda.sormas.app.util.LocationService;

public class CaseEditFragment extends BaseEditFragment<FragmentCaseEditLayoutBinding, Case, Case> {

	public static final String TAG = CaseEditFragment.class.getSimpleName();

	private Case record;
	private Hospitalization hospitalization;
	private CaseConfirmationBasis caseConfirmationBasis;

	// Enum lists

	private List<Item> caseClassificationList;
	private List<Item> caseOutcomeList;
	private List<Item> diseaseList;
	private List<Item> diseaseVariantList;
	private List<Item> plagueTypeList;
	private List<Item> dengueFeverTypeList;
	private List<Item> humanRabiesTypeList;
	private List<Item> hospitalWardTypeList;
	private List<Item> initialResponsibleDistricts;
	private List<Item> initialResponsibleCommunities;
	private List<Item> initialRegions;
	private List<Item> initialDistricts;
	private List<Item> initialCommunities;
	private List<Item> initialFacilities;
	private List<Item> quarantineList;
	private List<Item> reportingTypeList;
	private List<Item> facilityOrHomeList;
	private List<Item> facilityTypeGroupList;
	private List<Item> quarantineReasonList;
	private List<Item> endOfIsolationReasonList;
	private List<Item> contactTracingContactTypeList;
	private List<Item> infectionSettingList;
	private List<Item> caseTransmissionClassificationsList;
	private List<Item> caseConfirmationBasisList;
	private boolean differentPlaceOfStayJurisdiction;
	private List<Item> idsrTypeList;
	private List<Item> notifyByList;
	private List<Item> vaccineList;
	private List<Item> vaccinationList;
	private List<Item> surveillanceOfficerList;
	private List<Item> sexList;
	private List<Item> monthList;
	private List<Item> yearList;
	List<Item> approximateAgeTypeList;

	// Static methods

	public static CaseEditFragment newInstance(Case activityRootData) {
		CaseEditFragment caseEditFragment = newInstanceWithFieldCheckers(
			CaseEditFragment.class,
			null,
			activityRootData,
			FieldVisibilityCheckers.withDisease(activityRootData.getDisease())
				.add(new CountryFieldVisibilityChecker(ConfigProvider.getServerLocale())),
			UiFieldAccessCheckers.getDefault(activityRootData.isPseudonymized(), ConfigProvider.getServerCountryCode()));

		caseEditFragment.differentPlaceOfStayJurisdiction =
				activityRootData.getRegion() != null || activityRootData.getDistrict() != null || activityRootData.getCommunity() != null;

		return caseEditFragment;
	}

	// Instance methods

	private void setUpFieldVisibilities(final FragmentCaseEditLayoutBinding contentBinding) {
		setFieldVisibilitiesAndAccesses(CaseDataDto.class, contentBinding.mainContent);
		InfrastructureDaoHelper
				.initializeHealthFacilityDetailsFieldVisibility(contentBinding.caseDataHealthFacility, contentBinding.caseDataHealthFacilityDetails);
		InfrastructureDaoHelper
				.initializePointOfEntryDetailsFieldVisibility(contentBinding.caseDataPointOfEntry, contentBinding.caseDataPointOfEntryDetails);

		if (!isFieldAccessible(CaseDataDto.class, contentBinding.caseDataCommunity)) {
			contentBinding.caseDataRegion.setEnabled(false);
			contentBinding.caseDataDistrict.setEnabled(false);
		}

		// Vaccination date
//		if (isVisibleAllowed(CaseDataDto.class, contentBinding.caseDataVaccination)) {
//			setVisibleWhen(contentBinding.caseDataVaccinationDate, contentBinding.caseDataVaccination, Vaccination.VACCINATED);
//		}
//		if (isVisibleAllowed(CaseDataDto.class, contentBinding.caseDataSmallpoxVaccinationReceived)) {
//			setVisibleWhen(contentBinding.caseDataVaccinationDate, contentBinding.caseDataSmallpoxVaccinationReceived, YesNoUnknown.YES);
//		}

		// Pregnancy
		if (record.getPerson().getSex() != Sex.FEMALE) {
			contentBinding.caseDataPregnant.setVisibility(GONE);
			contentBinding.caseDataPostpartum.setVisibility(GONE);
			contentBinding.caseDataTrimester.setVisibility(GONE);
		}

		// Smallpox vaccination scar image
		contentBinding.caseDataSmallpoxVaccinationScar.getViewTreeObserver()
				.addOnGlobalLayoutListener(
						() -> contentBinding.smallpoxVaccinationScarImg.setVisibility(contentBinding.caseDataSmallpoxVaccinationScar.getVisibility()));

		// Port Health fields
		if (UserRole.isPortHealthUser(ConfigProvider.getUser().getUserRoles())) {
			contentBinding.caseDataCaseOrigin.setVisibility(GONE);
			contentBinding.facilityOrHome.setVisibility(GONE);
			contentBinding.caseDataCommunity.setVisibility(GONE);
			contentBinding.facilityTypeFieldsLayout.setVisibility(GONE);
			contentBinding.caseDataHealthFacility.setVisibility(GONE);
			contentBinding.caseDataHealthFacilityDetails.setVisibility(GONE);
		} else {
			if (record.getCaseOrigin() == CaseOrigin.POINT_OF_ENTRY) {
				if (record.getHealthFacility() == null) {
					contentBinding.facilityOrHome.setVisibility(GONE);
					contentBinding.caseDataCommunity.setVisibility(GONE);
					contentBinding.facilityTypeFieldsLayout.setVisibility(GONE);
					contentBinding.caseDataHealthFacility.setVisibility(GONE);
					contentBinding.caseDataHealthFacilityDetails.setVisibility(GONE);
				}
			} else {
				contentBinding.pointOfEntryFieldsLayout.setVisibility(GONE);
			}
		}

		// Button panel
		DiseaseClassificationCriteria classificationCriteria = DatabaseHelper.getDiseaseClassificationCriteriaDao().getByDisease(record.getDisease());
		if (classificationCriteria == null || !classificationCriteria.hasAnyCriteria()) {
			contentBinding.showClassificationRules.setVisibility(GONE);
		}
		if (!ConfigProvider.hasUserRight(UserRight.CASE_REFER_FROM_POE)
				|| record.getCaseOrigin() != CaseOrigin.POINT_OF_ENTRY
				|| record.getHealthFacility() != null) {
			contentBinding.referCaseFromPoe.setVisibility(GONE);
		}
		if (contentBinding.showClassificationRules.getVisibility() == GONE && contentBinding.referCaseFromPoe.getVisibility() == GONE) {
			contentBinding.caseButtonsPanel.setVisibility(GONE);
		}

		if (!ConfigProvider.isConfiguredServer(CountryHelper.COUNTRY_CODE_GERMANY)) {
			contentBinding.caseDataExternalID.setVisibility(GONE);
		} else {
			contentBinding.caseDataEpidNumber.setVisibility(GONE);
		}

		updateCaseConfirmationVisibility(contentBinding);
		updateCaseConfirmationBasis(contentBinding);

		contentBinding.caseDataQuarantineExtended.setVisibility(record.isQuarantineExtended() ? VISIBLE : GONE);
		contentBinding.caseDataQuarantineReduced.setVisibility(record.isQuarantineReduced() ? VISIBLE : GONE);

		User user = ConfigProvider.getUser();
		if (user.hasJurisdictionLevel(JurisdictionLevel.HEALTH_FACILITY) || getPrimaryData().getHealthFacility() == null) {
			// Hospital Informants are not allowed to change place of stay
			contentBinding.caseDataDifferentPlaceOfStayJurisdiction.setEnabled(false);
			contentBinding.caseDataDifferentPlaceOfStayJurisdiction.setVisibility(GONE);
		}

		contentBinding.caseDataDiseaseVariant.setVisibility(DataUtils.emptyOrWithOneNullItem(diseaseVariantList) ? GONE : VISIBLE);

		if (record.getPerson() != null && Sex.MALE.equals(record.getPerson().getSex())) {
			contentBinding.caseDataPregnant.setVisibility(GONE);
			contentBinding.caseDataPostpartum.setVisibility(GONE);
			contentBinding.caseDataTrimester.setVisibility(GONE);
		}
	}

	private void updateCaseConfirmationBasis(FragmentCaseEditLayoutBinding contentBinding) {

		boolean extendedClassification = DiseaseConfigurationCache.getInstance().usesExtendedClassification(record.getDisease());
		boolean extendedClassificationMulti = DiseaseConfigurationCache.getInstance().usesExtendedClassificationMulti(record.getDisease());

		if (extendedClassification) {
			if (extendedClassificationMulti) {
				if (contentBinding.caseDataClinicalConfirmation.getValue() == YesNoUnknown.YES) {
					contentBinding.caseDataCaseConfirmationBasis.setValue(CLINICAL_CONFIRMATION);
				} else if (contentBinding.caseDataEpidemiologicalConfirmation.getValue() == YesNoUnknown.YES) {
					contentBinding.caseDataCaseConfirmationBasis.setValue(EPIDEMIOLOGICAL_CONFIRMATION);
				} else if (contentBinding.caseDataLaboratoryDiagnosticConfirmation.getValue() == YesNoUnknown.YES) {
					contentBinding.caseDataCaseConfirmationBasis.setValue(LABORATORY_DIAGNOSTIC_CONFIRMATION);
				}
			} else {
				contentBinding.caseDataClinicalConfirmation.setValue(null);
				contentBinding.caseDataEpidemiologicalConfirmation.setValue(null);
				contentBinding.caseDataLaboratoryDiagnosticConfirmation.setValue(null);

				if (contentBinding.caseDataCaseConfirmationBasis.getValue() == CaseConfirmationBasis.CLINICAL_CONFIRMATION) {
					contentBinding.caseDataClinicalConfirmation.setValue(YesNoUnknown.YES);
				} else if (contentBinding.caseDataCaseConfirmationBasis.getValue() == CaseConfirmationBasis.EPIDEMIOLOGICAL_CONFIRMATION) {
					contentBinding.caseDataEpidemiologicalConfirmation.setValue(YesNoUnknown.YES);
				} else if (contentBinding.caseDataCaseConfirmationBasis.getValue() == CaseConfirmationBasis.LABORATORY_DIAGNOSTIC_CONFIRMATION) {
					contentBinding.caseDataLaboratoryDiagnosticConfirmation.setValue(YesNoUnknown.YES);
				}

				contentBinding.caseDataClinicalConfirmation.setValue(null);
				contentBinding.caseDataEpidemiologicalConfirmation.setValue(null);
				contentBinding.caseDataLaboratoryDiagnosticConfirmation.setValue(null);

				final CaseConfirmationBasis confirmedCaseClassification =
						(CaseConfirmationBasis) contentBinding.caseDataCaseConfirmationBasis.getValue();

				if (confirmedCaseClassification != null) {
					switch (confirmedCaseClassification) {
						case CLINICAL_CONFIRMATION:
							contentBinding.caseDataClinicalConfirmation.setValue(YesNoUnknown.YES);
							break;
						case EPIDEMIOLOGICAL_CONFIRMATION:
							contentBinding.caseDataEpidemiologicalConfirmation.setValue(YesNoUnknown.YES);
							break;
						case LABORATORY_DIAGNOSTIC_CONFIRMATION:
							contentBinding.caseDataLaboratoryDiagnosticConfirmation.setValue(YesNoUnknown.YES);
							break;
					}
				}
			}
		} else {
			contentBinding.caseDataClinicalConfirmation.setValue(null);
			contentBinding.caseDataEpidemiologicalConfirmation.setValue(null);
			contentBinding.caseDataLaboratoryDiagnosticConfirmation.setValue(null);
			contentBinding.caseDataCaseConfirmationBasis.setValue(null);
		}
	}

	private void updateCaseConfirmationVisibility(FragmentCaseEditLayoutBinding contentBinding) {

		Disease disease = record.getDisease();
		boolean extendedClassification = DiseaseConfigurationCache.getInstance().usesExtendedClassification(disease);
		if (extendedClassification) {
			boolean extendedClassificationMulti = DiseaseConfigurationCache.getInstance().usesExtendedClassificationMulti(disease);
			if (extendedClassificationMulti) {
				contentBinding.caseDataClinicalConfirmation.setVisibility(VISIBLE);
				contentBinding.caseDataEpidemiologicalConfirmation.setVisibility(VISIBLE);
				contentBinding.caseDataLaboratoryDiagnosticConfirmation.setVisibility(VISIBLE);
				contentBinding.caseDataCaseConfirmationBasis.setVisibility(GONE);
			} else {
				contentBinding.caseDataClinicalConfirmation.setVisibility(GONE);
				contentBinding.caseDataEpidemiologicalConfirmation.setVisibility(GONE);
				contentBinding.caseDataLaboratoryDiagnosticConfirmation.setVisibility(GONE);
				contentBinding.caseDataCaseConfirmationBasis
						.setVisibility(record.getCaseClassification() == CaseClassification.CONFIRMED ? VISIBLE : GONE);
			}
		} else {
			contentBinding.caseDataClinicalConfirmation.setVisibility(GONE);
			contentBinding.caseDataEpidemiologicalConfirmation.setVisibility(GONE);
			contentBinding.caseDataLaboratoryDiagnosticConfirmation.setVisibility(GONE);
			contentBinding.caseDataCaseConfirmationBasis.setVisibility(GONE);
		}
	}

	private void setUpButtonListeners(FragmentCaseEditLayoutBinding contentBinding) {

		contentBinding.referCaseFromPoe.setOnClickListener(e -> {
			final CaseEditActivity activity = (CaseEditActivity) CaseEditFragment.this.getActivity();
			activity.saveData(caze -> {
				final Case caseClone = (Case) caze.clone();
				final ReferCaseFromPoeDialog referCaseFromPoeDialog = new ReferCaseFromPoeDialog(BaseActivity.getActiveActivity(), caze);
				referCaseFromPoeDialog.setPositiveCallback(() -> {
					record = caseClone;
					requestLayoutRebind();
				});
				referCaseFromPoeDialog.show();
			});
		});

		contentBinding.showClassificationRules.setOnClickListener(v -> {
			final InfoDialog classificationDialog =
					new InfoDialog(CaseEditFragment.this.getContext(), R.layout.dialog_classification_rules_layout, null);
			WebView classificationView = ((DialogClassificationRulesLayoutBinding) classificationDialog.getBinding()).content;
			classificationView.loadData(DiseaseClassificationAppHelper.buildDiseaseClassificationHtml(record.getDisease()), "text/html", "utf-8");
			classificationDialog.show();
		});

		contentBinding.investigateIntoRiskFactorsBtn.setOnClickListener(v -> {
			CaseEditActivity activity = (CaseEditActivity) CaseEditFragment.this.getActivity();
			activity.saveData(caze -> {
				activity.replaceFragment(CaseEditRiskFactorFragment.newInstance(caze), true);
			});
		});
	}

	// Overrides

	@Override
	protected String getSubHeadingTitle() {
		return getResources().getString(R.string.caption_case_information);
	}

	@Override
	public Case getPrimaryData() {
		return record;
	}

	@Override
	protected void prepareFragmentData() {
		record = getActivityRootData();
		hospitalization = record.getHospitalization();

		List<Disease> diseases = DiseaseConfigurationCache.getInstance().getAllDiseases(true, true, true);
		diseaseList = DataUtils.toItems(diseases);
		if (record.getDisease() != null && !diseases.contains(record.getDisease())) {
			diseaseList.add(DataUtils.toItem(record.getDisease()));
		}
		List<DiseaseVariant> diseaseVariants = DatabaseHelper.getCustomizableEnumValueDao()
			.getEnumValues(
				CustomizableEnumType.DISEASE_VARIANT,
				Optional.ofNullable(record.getDiseaseVariant()).map(CustomizableEnum::getValue).orElse(null),
				record.getDisease());
		diseaseVariantList = DataUtils.toItems(diseaseVariants);
		if (record.getDiseaseVariant() != null && !diseaseVariants.contains(record.getDiseaseVariant())) {
			diseaseVariantList.add(DataUtils.toItem(record.getDiseaseVariant()));
		}

		caseClassificationList = DataUtils.getEnumItems(CaseClassification.class, true);
		if (!ConfigProvider.isConfiguredServer(CountryHelper.COUNTRY_CODE_GERMANY)) {
			caseClassificationList.remove(new Item<>(CaseClassification.CONFIRMED_NO_SYMPTOMS.toString(), CaseClassification.CONFIRMED_NO_SYMPTOMS));
			caseClassificationList
					.remove(new Item<>(CaseClassification.CONFIRMED_UNKNOWN_SYMPTOMS.toString(), CaseClassification.CONFIRMED_UNKNOWN_SYMPTOMS));
			caseClassificationList.remove(new Item<>(CaseClassification.NO_CASE.toString(), CaseClassification.NO_CASE));
			caseClassificationList.remove(new Item<>(CaseClassification.NOT_CLASSIFIED.toString(), CaseClassification.NOT_CLASSIFIED));
		}
		caseOutcomeList = DataUtils.getEnumItems(CaseOutcome.class, true);
		plagueTypeList = DataUtils.getEnumItems(PlagueType.class, true);
		dengueFeverTypeList = DataUtils.getEnumItems(DengueFeverType.class, true);
		humanRabiesTypeList = DataUtils.getEnumItems(RabiesType.class, true);
		hospitalWardTypeList = DataUtils.getEnumItems(HospitalWardType.class, true);
		quarantineList = DataUtils.getEnumItems(QuarantineType.class, true);
		reportingTypeList = DataUtils.getEnumItems(ReportingType.class, true);
		sexList = DataUtils.getEnumItems(Sex.class, true);
		sexList.remove(new Item<>(Sex.OTHER.toString(), Sex.OTHER));
		sexList.remove(new Item<>(Sex.UNKNOWN.toString(), Sex.UNKNOWN));

		// initialRegions = InfrastructureHelper.loadRegions();
		// initialDistricts = InfrastructureHelper.loadDistricts(record.getRegion());
		// initialCommunities = InfrastructureHelper.loadCommunities(record.getDistrict());
		// initialFacilities = InfrastructureHelper.loadFacilities(record.getDistrict(), record.getCommunity(), record.getFacilityType());
		// facilityOrHomeList = DataUtils.toItems(TypeOfPlace.getTypesOfPlaceForCases(), true);

		initialRegions = InfrastructureDaoHelper.loadRegionsByServerCountry();
		initialResponsibleDistricts = InfrastructureDaoHelper.loadDistricts(record.getResponsibleRegion());
		initialResponsibleCommunities = InfrastructureDaoHelper.loadCommunities(record.getResponsibleDistrict());
		initialDistricts = InfrastructureDaoHelper.loadDistricts(record.getRegion());
		initialCommunities = InfrastructureDaoHelper.loadCommunities(record.getDistrict());
		initialFacilities = InfrastructureDaoHelper.loadFacilities(record.getDistrict(), record.getCommunity(), record.getFacilityType());
		facilityOrHomeList = DataUtils.toItems(TypeOfPlace.FOR_CASES, true);
		facilityTypeGroupList = DataUtils.toItems(FacilityTypeGroup.getAccomodationGroups(), true);

		quarantineReasonList = DataUtils.getEnumItems(QuarantineReason.class, true);
		endOfIsolationReasonList = DataUtils.getEnumItems(EndOfIsolationReason.class, true);
		contactTracingContactTypeList = DataUtils.getEnumItems(ContactTracingContactType.class, true);
		caseTransmissionClassificationsList = DataUtils.getEnumItems(TransmissionClassification.class, true);

		infectionSettingList = DataUtils.getEnumItems(InfectionSetting.class, true);

		caseConfirmationBasisList = DataUtils.getEnumItems(CaseConfirmationBasis.class, true);
		idsrTypeList = DataUtils.getEnumItems(IdsrType.class, true);
		notifyByList = DataUtils.getEnumItems(NotifiedList.class, true);
		vaccineList = DataUtils.getEnumItems(VaccineTypes.class, true);
		List<User> surveillanceOfficersList = DatabaseHelper.getUserDao().getUsersByUserRoleCaption(I18nProperties.getEnumCaption(DefaultUserRole.SURVEILLANCE_OFFICER));
		surveillanceOfficerList = DataUtils.toItems(surveillanceOfficersList, true);
		monthList = DataUtils.getMonthItems(true);
		yearList = DataUtils.toItems(DateHelper.getYearsToNow(), true);
		approximateAgeTypeList = DataUtils.getEnumItems(ApproximateAgeType.class, true);
	}

	@Override
	public void onLayoutBinding(FragmentCaseEditLayoutBinding contentBinding) {
		setUpButtonListeners(contentBinding);

		fillConfirmedCaseClassificationCombo();

		// Case classification warning state
		if (ConfigProvider.hasUserRight(UserRight.CASE_CLASSIFY)) {
			contentBinding.caseDataCaseClassification.addValueChangedListener(field -> {

				final CaseClassification caseClassification = (CaseClassification) field.getValue();
				if (caseClassification == CaseClassification.NOT_CLASSIFIED) {
					getContentBinding().caseDataCaseClassification.enableWarningState(R.string.validation_soft_case_classification);
				} else {
					getContentBinding().caseDataCaseClassification.disableWarningState();
				}

				updateCaseConfirmationVisibility(getContentBinding());

				CaseValidator.initializeGermanCaseClassificationValidation(record, caseClassification, getContentBinding());
			});

			boolean extendedClassification = DiseaseConfigurationCache.getInstance().usesExtendedClassification(record.getDisease());
			boolean extendedClassificationMulti = DiseaseConfigurationCache.getInstance().usesExtendedClassificationMulti(record.getDisease());

			if (extendedClassification) {
				if (extendedClassificationMulti) {
					contentBinding.caseDataClinicalConfirmation.addValueChangedListener(field -> updateCaseConfirmationBasis(getContentBinding()));
					contentBinding.caseDataEpidemiologicalConfirmation
							.addValueChangedListener(field -> updateCaseConfirmationBasis(getContentBinding()));
					contentBinding.caseDataLaboratoryDiagnosticConfirmation
							.addValueChangedListener(field -> updateCaseConfirmationBasis(getContentBinding()));
				} else {
					contentBinding.caseDataCaseConfirmationBasis.addValueChangedListener(field -> updateCaseConfirmationBasis(getContentBinding()));
				}
			}
		}

		FragmentActivity thisActivity = this.getActivity();
		contentBinding.caseDataCaseTransmissionClassification.initializeSpinner(caseTransmissionClassificationsList);
		contentBinding.caseDataDisease.addValueChangedListener(new ValueChangeListener() {

			Disease currentDisease = record.getDisease();

			@Override
			public void onChange(ControlPropertyField field) {
				if (this.currentDisease != null && contentBinding.caseDataDisease.getValue() != currentDisease) {

					int headingResId = R.string.heading_change_case_disease;
					int subHeadingResId = R.string.message_change_case_disease;
					int positiveButtonTextResId = R.string.action_change_case_disease;
					int negativeButtonTextResId = R.string.action_cancel;

					ConfirmationDialog dlg =
							new ConfirmationDialog(thisActivity, headingResId, subHeadingResId, positiveButtonTextResId, negativeButtonTextResId);
					dlg.setCancelable(false);
					dlg.setNegativeCallback(() -> contentBinding.caseDataDisease.setValue(currentDisease));
					dlg.setPositiveCallback(() -> this.currentDisease = null);
					dlg.show();
				}
			}
		});

		contentBinding.setData(record);
		contentBinding.setHosp(hospitalization);
		contentBinding.setYesNoUnknownClass(YesNoUnknown.class);
		contentBinding.setVaccinationStatusClass(VaccinationStatus.class);
		contentBinding.setVaccinationTypeClass(CardOrHistory.class);
		contentBinding.setTrimesterClass(Trimester.class);
		contentBinding.setDifferentPlaceOfStayJurisdiction(differentPlaceOfStayJurisdiction);
		contentBinding.setInvestigationStatusClass(InvestigationStatus.class);
		contentBinding.setMotherVaccinationStatusClass(MotherVaccinationStatus.class);
		contentBinding.setVaccinationRoutineClass(VaccinationRoutine.class);
		contentBinding.caseDataCaseClassification.setValue(CaseClassification.SUSPECT);

		Facility initialHealthFacility = record.getHealthFacility();

		InfrastructureFieldsDependencyHandler.instance.initializeRegionFields(
				contentBinding.caseDataResponsibleRegion,
				initialRegions,
				record.getResponsibleRegion(),
				contentBinding.caseDataResponsibleDistrict,
				initialResponsibleDistricts,
				record.getResponsibleDistrict(),
				contentBinding.caseDataResponsibleCommunity,
				initialResponsibleCommunities,
				record.getResponsibleCommunity());

		InfrastructureFieldsDependencyHandler.instance.initializeRegionFieldListeners(
				contentBinding.caseDataResponsibleRegion,
				contentBinding.caseDataResponsibleDistrict,
				record.getResponsibleDistrict(),
				contentBinding.caseDataResponsibleCommunity,
				record.getResponsibleCommunity(),
				contentBinding.caseDataFacilityType,
				contentBinding.caseDataHealthFacility,
				initialHealthFacility,
				null,
				null,
				() -> Boolean.TRUE.equals(contentBinding.caseDataDifferentPlaceOfStayJurisdiction.getValue()));

		InfrastructureDaoHelper
				.initializeHealthFacilityDetailsFieldVisibility(contentBinding.caseDataHealthFacility, contentBinding.caseDataHealthFacilityDetails);

		InfrastructureFieldsDependencyHandler.instance.initializeFacilityFields(
				record,
				contentBinding.caseDataRegion,
				initialRegions,
				record.getRegion(),
				contentBinding.caseDataDistrict,
				initialDistricts,
				record.getDistrict(),
				contentBinding.caseDataCommunity,
				initialCommunities,
				record.getCommunity(),
				contentBinding.facilityOrHome,
				facilityOrHomeList,
				contentBinding.facilityTypeGroup,
				facilityTypeGroupList,
				contentBinding.caseDataFacilityType,
				null,
				contentBinding.caseDataHealthFacility,
				initialFacilities,
				initialHealthFacility,
				contentBinding.caseDataHealthFacilityDetails,
				null,
				null,
				null,
				false,
				() -> Boolean.FALSE.equals(contentBinding.caseDataDifferentPlaceOfStayJurisdiction.getValue()));

		InfrastructureFieldsDependencyHandler.instance.initializeRegionFields(
				contentBinding.caseDataRegionOfResidence,
				initialRegions,
				record.getRegion(),
				contentBinding.caseDataDistrictOfResidence,
				initialDistricts,
				record.getDistrict(),
				null,
				null,
				null
		);

		// trigger responsible jurisdiction change handlers removing place of stay region/district/community
		contentBinding.caseDataDifferentPlaceOfStayJurisdiction.addValueChangedListener(f -> {
			if (Boolean.FALSE.equals(f.getValue())) {
				InfrastructureFieldsDependencyHandler.instance.handleCommunityChange(
						contentBinding.caseDataResponsibleCommunity,
						contentBinding.caseDataResponsibleDistrict,
						contentBinding.caseDataHealthFacility,
						contentBinding.caseDataFacilityType,
						initialHealthFacility);
			}
		});

		if (record.getCaseOrigin() != CaseOrigin.POINT_OF_ENTRY && isFieldAccessible(CaseDataDto.class, contentBinding.caseDataHealthFacility)) {
			contentBinding.caseDataHealthFacility.setRequired(true);
		}

		contentBinding.caseDataQuarantine.addValueChangedListener(e -> {
			boolean visible = QuarantineType.HOME.equals(contentBinding.caseDataQuarantine.getValue())
					|| QuarantineType.INSTITUTIONELL.equals(contentBinding.caseDataQuarantine.getValue());
			if (visible) {
				if (ConfigProvider.isConfiguredServer(CountryHelper.COUNTRY_CODE_GERMANY)
						|| ConfigProvider.isConfiguredServer(CountryHelper.COUNTRY_CODE_SWITZERLAND)) {
					contentBinding.caseDataQuarantineOrderedVerbally.setVisibility(VISIBLE);
					contentBinding.caseDataQuarantineOrderedOfficialDocument.setVisibility(VISIBLE);
				}
			} else {
				contentBinding.caseDataQuarantineOrderedVerbally.setVisibility(GONE);
				contentBinding.caseDataQuarantineOrderedOfficialDocument.setVisibility(GONE);
				contentBinding.caseDataQuarantineExtended.setVisibility(GONE);
				contentBinding.caseDataQuarantineReduced.setVisibility(GONE);
			}
		});
		if (!ConfigProvider.isConfiguredServer(CountryHelper.COUNTRY_CODE_GERMANY)
				&& !ConfigProvider.isConfiguredServer(CountryHelper.COUNTRY_CODE_SWITZERLAND)) {
			contentBinding.caseDataQuarantineOrderedVerbally.setVisibility(GONE);
			contentBinding.caseDataQuarantineOrderedVerballyDate.setVisibility(GONE);
			contentBinding.caseDataQuarantineOrderedOfficialDocument.setVisibility(GONE);
			contentBinding.caseDataQuarantineOrderedOfficialDocumentDate.setVisibility(GONE);
			contentBinding.caseDataQuarantineOfficialOrderSent.setVisibility(GONE);
			contentBinding.caseDataQuarantineOfficialOrderSentDate.setVisibility(GONE);
		}

		contentBinding.caseDataQuarantineExtended.setEnabled(false);
		contentBinding.caseDataQuarantineReduced.setEnabled(false);
		contentBinding.caseDataDisease.setEnabled(false);
		contentBinding.facilityTypeGroup.setEnabled(false);
		contentBinding.caseDataFacilityType.setEnabled(false);

		contentBinding.caseDataQuarantineTo.addValueChangedListener(new ValueChangeListener() {

			private Date currentQuarantineTo = record.getQuarantineTo();
			private boolean currentQuarantineExtended = record.isQuarantineExtended();
			private boolean currentQuarantineReduced = record.isQuarantineReduced();

			@Override
			public void onChange(ControlPropertyField e) {
				Date newQuarantineTo = (Date) e.getValue();

				if (newQuarantineTo == null) {
					contentBinding.caseDataQuarantineExtended.setValue(false);
					contentBinding.caseDataQuarantineReduced.setValue(false);
				}
				if (currentQuarantineTo != null && newQuarantineTo != null && newQuarantineTo.after(currentQuarantineTo)) {
					extendQuarantine();
				} else if (!currentQuarantineExtended) {
					contentBinding.caseDataQuarantineExtended.setValue(false);
				}
				if (currentQuarantineTo != null && newQuarantineTo != null && newQuarantineTo.before(currentQuarantineTo)) {
					reduceQuarantine();
				} else if (!currentQuarantineReduced) {
					contentBinding.caseDataQuarantineReduced.setValue(false);
				}
			}

			private void extendQuarantine() {
				final ConfirmationDialog confirmationDialog = new ConfirmationDialog(
						getActivity(),
						R.string.heading_extend_quarantine,
						R.string.confirmation_extend_quarantine,
						R.string.yes,
						R.string.no);

				confirmationDialog.setPositiveCallback(() -> {
					contentBinding.caseDataQuarantineExtended.setValue(true);
					contentBinding.caseDataQuarantineReduced.setValue(false);
				});
				confirmationDialog.setNegativeCallback(() -> contentBinding.caseDataQuarantineTo.setValue(currentQuarantineTo));
				confirmationDialog.show();
			}

			private void reduceQuarantine() {
				final ConfirmationDialog confirmationDialog = new ConfirmationDialog(
						getActivity(),
						R.string.heading_reduce_quarantine,
						R.string.confirmation_reduce_quarantine,
						R.string.yes,
						R.string.no);

				confirmationDialog.setPositiveCallback(() -> {
					contentBinding.caseDataQuarantineExtended.setValue(false);
					contentBinding.caseDataQuarantineReduced.setValue(true);
				});
				confirmationDialog.setNegativeCallback(() -> contentBinding.caseDataQuarantineTo.setValue(currentQuarantineTo));
				confirmationDialog.show();
			}
		});

		contentBinding.caseDataQuarantineExtended
				.addValueChangedListener(e -> contentBinding.caseDataQuarantineExtended.setVisibility(record.isQuarantineExtended() ? VISIBLE : GONE));
		contentBinding.caseDataQuarantineReduced
				.addValueChangedListener(e -> contentBinding.caseDataQuarantineReduced.setVisibility(record.isQuarantineReduced() ? VISIBLE : GONE));

		if (Arrays.asList(Disease.MEASLES, Disease.CORONAVIRUS, Disease.CHOLERA).contains(record.getDisease())) {
			Set<VaccinationStatus> allowedVaccinations = EnumSet.of(
					VaccinationStatus.VACCINATED,
					VaccinationStatus.UNVACCINATED
			);

			vaccinationList = DataUtils.toItems(
					Arrays.stream(VaccinationStatus.values())
							.filter(Objects::nonNull)
							.filter(allowedVaccinations::contains)
							.collect(Collectors.toList())
			);

			vaccinationList = vaccinationList.stream()
					.filter(item -> item != null)
					.filter(item -> item.getKey() != null && !item.getKey().trim().isEmpty())
					.filter(item -> item.getValue() != null)
					.collect(Collectors.toList());

			contentBinding.caseDataVaccinationStatus.setEnumItems(vaccinationList);
		}


		/*contentBinding.caseDataVaccineName.addValueChangedListener(new ValueChangeListener() {

			private Vaccine currentVaccine = record.getVaccineName();

			@Override
			public void onChange(ControlPropertyField e) {
				Vaccine vaccine = (Vaccine) e.getValue();

				if (currentVaccine != vaccine) {
					contentBinding.caseDataVaccineManufacturer.setValue(vaccine != null ? vaccine.getManufacturer() : null);
					currentVaccine = vaccine;
				}
			}
		});*/

		/*contentBinding.caseDataVaccinationDoses.addValueChangedListener(new ValueChangeListener() {

			private boolean fieldChangeByListener = false;

			@Override
			public void onChange(ControlPropertyField field) {
				Object newValue = field.getValue();
				if (fieldChangeByListener) {
					fieldChangeByListener = false;
					return;
				} else if (newValue != null) {
					String newValueString = newValue.toString();
					String newValueStringTrimmed = newValueString.trim();
					if (!newValueString.equals(newValueStringTrimmed)) {
						fieldChangeByListener = true;
						field.setValue(newValueStringTrimmed);

					}

				}
			}
		});*/

		CaseValidator.initializeProhibitionToWorkIntervalValidator(contentBinding);
		/*ValidationHelper
				.initIntegerValidator(contentBinding.caseDataVaccinationDoses, I18nProperties.getValidationError(Validations.vaccineDosesFormat), 1, 10);
		ValidationHelper.initDateIntervalValidator(contentBinding.caseDataFirstVaccinationDate, contentBinding.caseDataLastVaccinationDate);*/
		CaseValidator.initializeProhibitionToWorkIntervalValidator(contentBinding);

		switch (record.getDisease()){
			case YELLOW_FEVER:
				handleYellowFever();
				break;
			case MONKEYPOX:
				handleMpox();
				break;
			case CSM:
				handleCSM();
				break;
			case IMMEDIATE_CASE_BASED_FORM_OTHER_CONDITIONS:
				contentBinding.caseDataVaccinationDate.setCaption("Date of last vaccination");
				contentBinding.caseDataNumberOfDoses.setCaption("Number of vaccine doses received in the past against the disease being Reported");
				contentBinding.caseDataVaccinationStatus.addValueChangedListener(f -> applyIdsrVaccinationVisibility(contentBinding));
				contentBinding.caseDataVaccinationType.addValueChangedListener(f -> applyIdsrVaccinationVisibility(contentBinding));
				applyIdsrVaccinationVisibility(contentBinding);
				break;
			default:
		}

		if (record.getDisease() != null) {
			super.hideFieldsForDisease(record.getDisease(), contentBinding.mainContent, FormType.CASE_EDIT);
		}

		// Re-apply vaccination visibility after disease field hiding (may affect control visibility).
		if (record.getDisease() == Disease.IMMEDIATE_CASE_BASED_FORM_OTHER_CONDITIONS) {
			applyIdsrVaccinationVisibility(contentBinding);
		} else if (record.getDisease() == Disease.YELLOW_FEVER) {
			applyYellowFeverVaccinationVisibility();
		} else if (record.getDisease() == Disease.CSM) {
			applyCSMVaccinationVisibility();
		}
	}

	private void fillConfirmedCaseClassificationCombo() {
		if (record.getClinicalConfirmation() == YesNoUnknown.YES) {
			getContentBinding().caseDataCaseConfirmationBasis.setValue(CLINICAL_CONFIRMATION);
		} else if (record.getEpidemiologicalConfirmation() == YesNoUnknown.YES) {
			getContentBinding().caseDataCaseConfirmationBasis.setValue(EPIDEMIOLOGICAL_CONFIRMATION);
		} else if (record.getLaboratoryDiagnosticConfirmation() == YesNoUnknown.YES) {
			getContentBinding().caseDataCaseConfirmationBasis.setValue(LABORATORY_DIAGNOSTIC_CONFIRMATION);
		}
	}

	@Override
	public void onAfterLayoutBinding(final FragmentCaseEditLayoutBinding contentBinding) {
		setUpFieldVisibilities(contentBinding);
		if (ConfigProvider.getUser().getHealthFacility() != null || ConfigProvider.getUser().getCommunity() != null) {
			contentBinding.caseDataDistrictLevelDate.setEnabled(false);
		}

		// Initialize ControlSpinnerFields
		contentBinding.caseDataDisease.initializeSpinner(diseaseList);
		contentBinding.caseDataCaseClassification.initializeSpinner(caseClassificationList);

		contentBinding.caseDataOutcome.initializeSpinner(caseOutcomeList);
		contentBinding.caseDataOutcome.setVisibility(GONE);
		if (hospitalization.getDischargeDate() != null){
			contentBinding.outcomeCaseLayout.setVisibility(VISIBLE);
			contentBinding.caseDataOutcome.setVisibility(VISIBLE);
		}
		contentBinding.caseDataPlagueType.initializeSpinner(plagueTypeList);
		contentBinding.caseDataDengueFeverType.initializeSpinner(dengueFeverTypeList);
		contentBinding.caseDataRabiesType.initializeSpinner(humanRabiesTypeList);
		contentBinding.caseDataNotifyingClinic.initializeSpinner(hospitalWardTypeList);
		contentBinding.caseDataQuarantine.initializeSpinner(quarantineList);
		contentBinding.caseDataCaseConfirmationBasis.initializeSpinner(caseConfirmationBasisList);
		contentBinding.caseDataIdsrDiagnosis.initializeSpinner(idsrTypeList);
		contentBinding.caseDataNotifiedByList.initializeSpinner(notifyByList);
		contentBinding.caseDataVaccineType.initializeSpinner(vaccineList);
		contentBinding.caseDataSurveillanceOfficer.initializeSpinner(surveillanceOfficerList);

		contentBinding.personBirthdateDD.initializeSpinner(new ArrayList<>());
		contentBinding.personBirthdateMM.initializeSpinner(
				monthList,
				field -> DataUtils.updateListOfDays(
						contentBinding.personBirthdateDD,
						(Integer) contentBinding.personBirthdateYYYY.getValue(),
						(Integer) field.getValue()));
		contentBinding.personBirthdateYYYY.initializeSpinner(
				yearList,
				field -> DataUtils.updateListOfDays(
						contentBinding.personBirthdateDD,
						(Integer) field.getValue(),
						(Integer) contentBinding.personBirthdateMM.getValue()));

		int year = Calendar.getInstance().get(Calendar.YEAR);
		contentBinding.personSex.initializeSpinner(sexList);
		contentBinding.personBirthdateYYYY.setSelectionOnOpen(year - 35);
		contentBinding.personBirthdateDD.initializeSpinner(new ArrayList<>(), field -> updateApproximateAgeField(contentBinding));
		contentBinding.personBirthdateMM.initializeSpinner(monthList, field -> {
			updateApproximateAgeField(contentBinding);
			DataUtils.updateListOfDays(
					contentBinding.personBirthdateDD,
					(Integer) contentBinding.personBirthdateYYYY.getValue(),
					(Integer) field.getValue());
		});
		contentBinding.personBirthdateYYYY.initializeSpinner(yearList, field -> {
			updateApproximateAgeField(contentBinding);
			DataUtils.updateListOfDays(
					contentBinding.personBirthdateDD,
					(Integer) field.getValue(),
					(Integer) contentBinding.personBirthdateMM.getValue());
		});
		contentBinding.personApproximateAgeType.initializeSpinner(approximateAgeTypeList);

		PersonValidator.initializeBirthDateOrApproximateAgeRequired(
			contentBinding.personBirthdateYYYY,
			contentBinding.personApproximateAge,
			contentBinding.personApproximateAgeType);

		// Initialize ControlDateFields
		contentBinding.caseDataReportDate.initializeDateField(getFragmentManager());
		contentBinding.caseDataOutcomeDate.initializeDateField(getFragmentManager());
		contentBinding.caseDataSmallpoxLastVaccinationDate.initializeDateField(getFragmentManager());
		contentBinding.caseDataDistrictLevelDate.initializeDateField(getFragmentManager());
		contentBinding.caseDataQuarantineFrom.initializeDateField(getFragmentManager());
		contentBinding.caseDataQuarantineTo.initializeDateField(getFragmentManager());
		contentBinding.caseDataQuarantineOrderedVerballyDate.initializeDateField(getChildFragmentManager());
		contentBinding.caseDataQuarantineOrderedOfficialDocumentDate.initializeDateField(getChildFragmentManager());
		contentBinding.caseDataQuarantineOfficialOrderSentDate.initializeDateField(getChildFragmentManager());
		contentBinding.caseDataMotherTTDateOne.initializeDateField(getFragmentManager());
		contentBinding.caseDataMotherTTDateTwo.initializeDateField(getFragmentManager());
		contentBinding.caseDataMotherTTDateThree.initializeDateField(getFragmentManager());
		contentBinding.caseDataMotherTTDateFour.initializeDateField(getFragmentManager());
		contentBinding.caseDataMotherTTDateFive.initializeDateField(getFragmentManager());
		contentBinding.caseDataMotherLastDoseDate.initializeDateField(getFragmentManager());
		contentBinding.caseDataMotherGivenProtectiveDoseTTDate.initializeDateField(getFragmentManager());
		contentBinding.caseDataDateLatestUpdateRecord.initializeDateField(getFragmentManager());
		contentBinding.caseDataInvestigatedDate.initializeDateField(getFragmentManager());
		contentBinding.caseDataVaccinationDate.initializeDateField(getFragmentManager());
		contentBinding.caseDataSecondVaccinationDate.initializeDateField(getFragmentManager());
		contentBinding.caseDataLastVaccinationDate.initializeDateField(getFragmentManager());
		contentBinding.caseDataDateOfInvestigation.initializeDateField(getFragmentManager());
		contentBinding.caseDataDateOfNotification.initializeDateField(getFragmentManager());
//		contentBinding.caseDataReportingType.initializeSpinner(reportingTypeList);

		// Replace classification user field with classified by field when case has been classified automatically
		if (contentBinding.getData().getClassificationDate() != null && contentBinding.getData().getClassificationUser() == null) {
			contentBinding.caseDataClassificationUser.setVisibility(GONE);
			contentBinding.caseDataClassifiedBy.setVisibility(VISIBLE);
			contentBinding.caseDataClassifiedBy.setValue(getResources().getString(R.string.system));
		}

		if (!isFieldAccessible(CaseDataDto.class, contentBinding.caseDataHealthFacility)) {
			FieldVisibilityAndAccessHelper.setFieldInaccessibleValue(contentBinding.facilityOrHome);
			FieldVisibilityAndAccessHelper.setFieldInaccessibleValue(contentBinding.facilityTypeGroup);
		} else if (record.getCaseOrigin() == CaseOrigin.POINT_OF_ENTRY && record.getHealthFacility() == null) {
			contentBinding.facilityTypeFieldsLayout.setVisibility(GONE);
			contentBinding.caseDataHealthFacility.setVisibility(GONE);
			contentBinding.caseDataHealthFacilityDetails.setVisibility(GONE);
		} else if (record.getHealthFacility() != null && FacilityDto.NONE_FACILITY_UUID.equals(record.getHealthFacility().getUuid())) {
			contentBinding.facilityOrHome.setValue(TypeOfPlace.HOME);
		} else {
			contentBinding.facilityOrHome.setValue(TypeOfPlace.FACILITY);
			if (record.getFacilityType() != null) {
				contentBinding.facilityTypeGroup.setValue(record.getFacilityType().getFacilityTypeGroup());
			}
		}

		// Swiss fields
		contentBinding.caseDataQuarantineReasonBeforeIsolation.initializeSpinner(quarantineReasonList);
		contentBinding.caseDataEndOfIsolationReason.initializeSpinner(endOfIsolationReasonList);

//		if(isVisibleAllowed(CaseDataDto.class, contentBinding.caseDataCovidTestReason)){
//			contentBinding.caseDataCovidTestReasonDivider.setVisibility(VISIBLE);
//			contentBinding.caseDataCovidTestReason.initializeSpinner(covidTestReasonList);
//		}
		if (isVisibleAllowed(CaseDataDto.class, contentBinding.caseDataContactTracingFirstContactType)
				|| isVisibleAllowed(CaseDataDto.class, contentBinding.caseDataContactTracingFirstContactDate)) {
			contentBinding.caseDataContactTracingDivider.setVisibility(VISIBLE);
			contentBinding.caseDataContactTracingFirstContactHeading.setVisibility(VISIBLE);

			contentBinding.caseDataContactTracingFirstContactType.initializeSpinner(contactTracingContactTypeList);
			contentBinding.caseDataContactTracingFirstContactDate.initializeDateField(getChildFragmentManager());
		}
		// end swiss fields

		contentBinding.caseDataInfectionSetting.initializeSpinner(infectionSettingList);
		contentBinding.caseDataProhibitionToWorkFrom.initializeDateField(getChildFragmentManager());
		contentBinding.caseDataProhibitionToWorkUntil.initializeDateField(getChildFragmentManager());

		// reinfection
		contentBinding.caseDataPreviousInfectionDate.initializeDateField(getChildFragmentManager());

		/*if (Arrays.asList(Disease.MEASLES, Disease.CORONAVIRUS, Disease.CHOLERA).contains(record.getDisease())) {
			Set<VaccinationStatus> allowedVaccinations = EnumSet.of(
					VaccinationStatus.VACCINATED,
					VaccinationStatus.UNVACCINATED
			);

			vaccinationList = DataUtils.toItems(
					Arrays.stream(VaccinationStatus.values())
							.filter(Objects::nonNull)
							.filter(allowedVaccinations::contains)
							.collect(Collectors.toList())
			);

			vaccinationList = vaccinationList.stream()
					.filter(item -> item != null)
					.filter(item -> item.getKey() != null && !item.getKey().trim().isEmpty())
					.filter(item -> item.getValue() != null)
					.collect(Collectors.toList());

			contentBinding.caseDataVaccinationStatus.setEnumItems(vaccinationList);
		}*/

		// "Pick GPS Coordinates" confirmation dialog
		contentBinding.pickGpsCoordinates.setOnClickListener(v -> {
			final ConfirmationDialog confirmationDialog = new ConfirmationDialog(
					getActivity(),
					R.string.heading_confirmation_dialog,
					R.string.confirmation_pick_gps,
					R.string.yes,
					R.string.no);

			confirmationDialog.setPositiveCallback(() -> {
				android.location.Location phoneLocation = LocationService.instance().getLocation(getActivity());
				if (phoneLocation != null) {
					contentBinding.caseDataReportLat.setDoubleValue(phoneLocation.getLatitude());
					contentBinding.caseDataReportLon.setDoubleValue(phoneLocation.getLongitude());
				} else {
					NotificationHelper.showDialogNotification(CaseEditActivity.getActiveActivity(), NotificationType.WARNING, R.string.message_gps_problem);
				}
			});
			confirmationDialog.show();
		});

		CaseOrigin caseOrigin = (CaseOrigin) contentBinding.caseDataCaseOrigin.getValue();
		if (caseOrigin == CaseOrigin.IN_COUNTRY) {
			contentBinding.caseDataPointOfEntry.setVisibility(GONE);
		} else if (caseOrigin == CaseOrigin.POINT_OF_ENTRY) {
			contentBinding.caseDataPointOfEntry.setVisibility(VISIBLE);
		}

		switch (record.getDisease()) {
			case MEASLES:
				handleMeasles();
				getContentBinding().caseDataVaccinationStatus.addValueChangedListener(field -> handleMeasles());
				getContentBinding().caseDataVaccinationType.addValueChangedListener(field -> handleMeasles());
				break;
			case NEONATAL_TETANUS:
				handleNNT();
				break;
			case CORONAVIRUS:
				handleCoronavirus();
				contentBinding.caseDataVaccinationStatus.addValueChangedListener(field -> handleCoronavirus());
				contentBinding.caseDataVaccinationType.addValueChangedListener(field -> handleCoronavirus());
				break;
			case CHOLERA:
				handleCholera();
				contentBinding.caseDataVaccinationStatus.addValueChangedListener(field -> handleCholera());
				contentBinding.caseDataVaccinationType.addValueChangedListener(field -> handleCholera());
				break;
			default:
				break;
		}

		registerGenericVaccinationRequiredListenersIfNeeded(contentBinding);
		updateVaccinationRequiredFlags(contentBinding);
		contentBinding.caseDataReportingUser.setPseudonymized(record.isPseudonymized());
		contentBinding.caseDataSurveillanceOfficer.setPseudonymized(record.isPseudonymized());
	}

	private void updateDiseaseVariantsField(FragmentCaseEditLayoutBinding contentBinding) {
		List<DiseaseVariant> diseaseVariants = DatabaseHelper.getCustomizableEnumValueDao()
			.getEnumValues(
				CustomizableEnumType.DISEASE_VARIANT,
				Optional.ofNullable(record.getDiseaseVariant()).map(CustomizableEnum::getValue).orElse(null),
				record.getDisease());
		diseaseVariantList.clear();
		diseaseVariantList.addAll(DataUtils.toItems(diseaseVariants));
		contentBinding.caseDataDiseaseVariant.setSpinnerData(diseaseVariantList);
		contentBinding.caseDataDiseaseVariant.setValue(null);
		contentBinding.caseDataDiseaseVariant.setVisibility(diseaseVariants.isEmpty() ? GONE : VISIBLE);
	}

	@Override
	public int getEditLayout() {
		return R.layout.fragment_case_edit_layout;
	}

	@Override
	public boolean isShowSaveAction() {
		return true;
	}

	@Override
	public boolean isShowNewAction() {
		return false;
	}

	public CaseConfirmationBasis getCaseConfirmationBasis() {
		return caseConfirmationBasis;
	}

	public void setCaseConfirmationBasis(CaseConfirmationBasis caseConfirmationBasis) {
		this.caseConfirmationBasis = caseConfirmationBasis;
	}

	private static void updateApproximateAgeField(FragmentCaseEditLayoutBinding contentBinding) {

		Date birthDate = calculateBirthDateValue(contentBinding);
		if (birthDate != null) {

			Date to = new Date();
			DataHelper.Pair<Integer, ApproximateAgeType> approximateAge = ApproximateAgeType.ApproximateAgeHelper.getApproximateAge(birthDate, to);
			ApproximateAgeType ageType = approximateAge.getElement1();
			contentBinding.personApproximateAge.setValue(String.valueOf(approximateAge.getElement0()));
			contentBinding.personApproximateAgeType.setValue(ageType);
		} else {
			if (contentBinding.personApproximateAge.isEnabled() == false && contentBinding.personApproximateAgeType.isEnabled() == false) {
				contentBinding.personApproximateAge.setValue(null);
				contentBinding.personApproximateAgeType.setValue(null);
			}
			contentBinding.personApproximateAge.setEnabled(true);
			contentBinding.personApproximateAgeType.setEnabled(true);
		}
	}

	public static Date calculateBirthDateValue(FragmentCaseEditLayoutBinding contentBinding) {
		Integer birthYear = (Integer) contentBinding.personBirthdateYYYY.getValue();

		if (birthYear != null) {
			contentBinding.personApproximateAge.setEnabled(false);
			contentBinding.personApproximateAgeType.setEnabled(false);

			Integer birthDay = (Integer) contentBinding.personBirthdateDD.getValue();
			Integer birthMonth = (Integer) contentBinding.personBirthdateMM.getValue();

			Calendar birthDate = new GregorianCalendar();
			birthDate.set(birthYear, birthMonth != null ? birthMonth - 1 : 0, birthDay != null ? birthDay : 1);
			return birthDate.getTime();
		}
		return null;
	}

	private void getFilteredVaccinationList() {
		Set<VaccinationStatus> allowedVaccinations = EnumSet.of(
				VaccinationStatus.VACCINATED,
				VaccinationStatus.UNVACCINATED
		);

		vaccinationList = DataUtils.toItems(
				Arrays.stream(VaccinationStatus.values())
						.filter(Objects::nonNull)
						.filter(allowedVaccinations::contains)
						.collect(Collectors.toList())
		);

		vaccinationList = vaccinationList.stream()
				.filter(item -> item != null)
				.filter(item -> item.getKey() != null && !item.getKey().trim().isEmpty())
				.filter(item -> item.getValue() != null)
				.collect(Collectors.toList());

		getContentBinding().caseDataVaccinationStatus.setEnumItems(vaccinationList);
	}

	private static final Set<Disease> DISEASES_WITH_EXPLICIT_VACCINATION_HANDLERS = EnumSet.of(
			Disease.MEASLES,
			Disease.CORONAVIRUS,
			Disease.CHOLERA,
			Disease.YELLOW_FEVER,
			Disease.CSM,
			Disease.NEONATAL_TETANUS,
			Disease.IMMEDIATE_CASE_BASED_FORM_OTHER_CONDITIONS);

	private void clearVaccinationRequiredFlags(FragmentCaseEditLayoutBinding b) {
		b.caseDataVaccinationType.setRequired(false);
		b.caseDataNumberOfDoses.setRequired(false);
		b.caseDataVaccinationDate.setRequired(false);
		b.caseDataSecondVaccinationDate.setRequired(false);
		b.caseDataLastVaccinationDate.setRequired(false);
		b.caseDataVaccineType.setRequired(false);
	}

	private void updateVaccinationRequiredFlags(FragmentCaseEditLayoutBinding b) {
		clearVaccinationRequiredFlags(b);
		if (b.caseDataVaccinationStatus.getVisibility() != VISIBLE) {
			return;
		}
		if (b.caseDataVaccinationStatus.getValue() != VaccinationStatus.VACCINATED) {
			return;
		}
		if (b.caseDataVaccinationType.getVisibility() == VISIBLE) {
			b.caseDataVaccinationType.setRequired(true);
		}
		if (b.caseDataNumberOfDoses.getVisibility() == VISIBLE) {
			b.caseDataNumberOfDoses.setRequired(true);
		}
		if (b.caseDataVaccineType.getVisibility() == VISIBLE) {
			b.caseDataVaccineType.setRequired(true);
		}
		if (b.caseDataVaccinationDate.getVisibility() == VISIBLE && b.caseDataVaccinationDate.isEnabled()) {
			b.caseDataVaccinationDate.setRequired(true);
		}
		if (b.caseDataSecondVaccinationDate.getVisibility() == VISIBLE && b.caseDataSecondVaccinationDate.isEnabled()) {
			b.caseDataSecondVaccinationDate.setRequired(true);
		}
		if (b.caseDataLastVaccinationDate.getVisibility() == VISIBLE && b.caseDataLastVaccinationDate.isEnabled()) {
			b.caseDataLastVaccinationDate.setRequired(true);
		}
	}

	private void registerGenericVaccinationRequiredListenersIfNeeded(FragmentCaseEditLayoutBinding contentBinding) {
		if (DISEASES_WITH_EXPLICIT_VACCINATION_HANDLERS.contains(record.getDisease())) {
			return;
		}
		if (contentBinding.caseDataVaccinationStatus.getVisibility() != VISIBLE) {
			return;
		}
		contentBinding.caseDataVaccinationStatus.addValueChangedListener(f -> updateVaccinationRequiredFlags(contentBinding));
		contentBinding.caseDataVaccinationType.addValueChangedListener(f -> updateVaccinationRequiredFlags(contentBinding));
	}

	private void applyIdsrVaccinationVisibility(FragmentCaseEditLayoutBinding b) {
		if (b.caseDataVaccinationStatus.getValue() == VaccinationStatus.VACCINATED) {
			b.caseDataVaccinationType.setVisibility(VISIBLE);
			b.caseDataVaccinationDate.setVisibility(VISIBLE);
			b.caseDataNumberOfDoses.setVisibility(VISIBLE);
		} else {
			b.caseDataVaccinationType.setVisibility(GONE);
			b.caseDataVaccinationDate.setVisibility(GONE);
			b.caseDataNumberOfDoses.setVisibility(GONE);
		}
		updateVaccinationRequiredFlags(b);
	}

	private void applyYellowFeverVaccinationVisibility() {
		FragmentCaseEditLayoutBinding b = getContentBinding();
		if (b.caseDataVaccinationStatus.getValue() == VaccinationStatus.VACCINATED) {
			b.caseDataNumberOfDoses.setVisibility(VISIBLE);
			b.caseDataVaccinationType.setVisibility(VISIBLE);
			CardOrHistory t = (CardOrHistory) b.caseDataVaccinationType.getValue();
			if (t == CardOrHistory.CARD) {
				b.caseDataVaccinationDate.setVisibility(VISIBLE);
				b.caseDataLastVaccinationDate.setVisibility(VISIBLE);
			} else if (t == CardOrHistory.HISTORY) {
				b.caseDataVaccinationDate.setVisibility(GONE);
				b.caseDataLastVaccinationDate.setVisibility(VISIBLE);
			} else {
				b.caseDataVaccinationDate.setVisibility(GONE);
				b.caseDataLastVaccinationDate.setVisibility(GONE);
			}
		} else {
			b.caseDataNumberOfDoses.setVisibility(GONE);
			b.caseDataVaccinationType.setVisibility(GONE);
			b.caseDataVaccinationDate.setVisibility(GONE);
			b.caseDataLastVaccinationDate.setVisibility(GONE);
		}
		updateVaccinationRequiredFlags(b);
	}

	private void handleYellowFever() {

		getFilteredVaccinationList();
		getContentBinding().caseDataNumberOfDoses.setVisibility(GONE);
		getContentBinding().caseDataLastVaccinationDate.setVisibility(GONE);
		getContentBinding().caseDataVaccinationDate.setVisibility(GONE);
		getContentBinding().caseDataVaccinationType.setVisibility(GONE);
		getContentBinding().caseDataVaccinationStatus.setRequired(true);

		getContentBinding().caseDataVaccinationStatus.addValueChangedListener(field -> applyYellowFeverVaccinationVisibility());
		getContentBinding().caseDataVaccinationType.addValueChangedListener(field -> applyYellowFeverVaccinationVisibility());
		applyYellowFeverVaccinationVisibility();
	}

	private void handleMpox(){
		getContentBinding().caseDataReportingOfficerName.setCaption("Name");
		getContentBinding().caseDataReportingOfficerTitle.setCaption("Job Title");
		getContentBinding().caseDataReportingOfficerEmail.setCaption("Email Address");
		getContentBinding().caseDataReportingOfficerContactPhone.setCaption("Contact Number");
	}

	private void applyCSMVaccinationVisibility() {
		FragmentCaseEditLayoutBinding b = getContentBinding();
		if (b.caseDataVaccinationStatus.getValue() == VaccinationStatus.VACCINATED) {
			b.caseDataNumberOfDoses.setVisibility(VISIBLE);
			b.caseDataVaccinationType.setVisibility(VISIBLE);
			b.caseDataVaccineType.setVisibility(VISIBLE);
			CardOrHistory t = (CardOrHistory) b.caseDataVaccinationType.getValue();
			if (t == CardOrHistory.CARD) {
				b.caseDataVaccinationDate.setVisibility(VISIBLE);
				b.caseDataVaccinationDate.setEnabled(true);
				b.caseDataLastVaccinationDate.setVisibility(GONE);
			} else if (t == CardOrHistory.HISTORY) {
				b.caseDataVaccinationDate.setVisibility(GONE);
				b.caseDataLastVaccinationDate.setVisibility(VISIBLE);
				b.caseDataLastVaccinationDate.setEnabled(true);
			} else {
				b.caseDataVaccinationDate.setVisibility(GONE);
				b.caseDataLastVaccinationDate.setVisibility(GONE);
			}
		} else {
			b.caseDataNumberOfDoses.setVisibility(GONE);
			b.caseDataVaccinationType.setVisibility(GONE);
			b.caseDataVaccineType.setVisibility(GONE);
			b.caseDataVaccinationDate.setVisibility(GONE);
			b.caseDataLastVaccinationDate.setVisibility(GONE);
		}
		updateVaccinationRequiredFlags(b);
	}

	private void handleCSM() {
		getFilteredVaccinationList();
		getContentBinding().caseDataLastVaccinationDate.setVisibility(GONE);
		getContentBinding().caseDataVaccinationStatus.addValueChangedListener(field -> applyCSMVaccinationVisibility());
		getContentBinding().caseDataVaccinationType.addValueChangedListener(field -> applyCSMVaccinationVisibility());
		applyCSMVaccinationVisibility();
	}

	private void handleMeasles() {
		FragmentCaseEditLayoutBinding b = getContentBinding();
		if (b.caseDataVaccinationStatus.getValue() == VaccinationStatus.VACCINATED) {
			b.caseDataVaccinationRoutine.setVisibility(VISIBLE);
			b.caseDataNumberOfDoses.setVisibility(VISIBLE);
			b.caseDataVaccinationType.setVisibility(VISIBLE);
			CardOrHistory t = (CardOrHistory) b.caseDataVaccinationType.getValue();
			if (t == CardOrHistory.CARD) {
				b.caseDataVaccinationDate.setVisibility(VISIBLE);
				b.caseDataLastVaccinationDate.setVisibility(GONE);
			} else if (t == CardOrHistory.HISTORY) {
				b.caseDataVaccinationDate.setVisibility(GONE);
				b.caseDataLastVaccinationDate.setVisibility(VISIBLE);
			} else {
				b.caseDataVaccinationDate.setVisibility(GONE);
				b.caseDataLastVaccinationDate.setVisibility(GONE);
			}
		} else {
			b.caseDataVaccinationRoutine.setVisibility(GONE);
			b.caseDataNumberOfDoses.setVisibility(GONE);
			b.caseDataVaccinationType.setVisibility(GONE);
			b.caseDataVaccinationDate.setVisibility(GONE);
			b.caseDataLastVaccinationDate.setVisibility(GONE);
		}
		updateVaccinationRequiredFlags(b);
	}

	private void handleNNT() {
		FragmentCaseEditLayoutBinding contentBinding = getContentBinding();
		YesNoUnknown caseDataMotherHaveCard = contentBinding.caseDataMotherHaveCard != null ? (YesNoUnknown) contentBinding.caseDataMotherHaveCard.getValue() : null;
		if (caseDataMotherHaveCard != null && caseDataMotherHaveCard == YesNoUnknown.YES) {
			contentBinding.caseDataMotherNumberOfDoses.setVisibility(VISIBLE);
		} else {
			contentBinding.caseDataMotherNumberOfDoses.setVisibility(GONE);
		}

		String caseDataMotherNumberOfDoses = contentBinding.caseDataMotherNumberOfDoses != null ? contentBinding.caseDataMotherNumberOfDoses.getValue().toString() : "0";
		if (caseDataMotherNumberOfDoses.isEmpty()) {
			caseDataMotherNumberOfDoses = "0";
		}

		int numberOfDoses;
		try {
			numberOfDoses = Integer.parseInt(caseDataMotherNumberOfDoses);
		} catch (NumberFormatException e) {
			// Handle invalid input if necessary
			return;
		}

		getContentBinding().caseDataMotherTTDateOne.setVisibility(numberOfDoses >= 1 ? VISIBLE : GONE);
		getContentBinding().caseDataMotherTTDateTwo.setVisibility(numberOfDoses >= 2 ? VISIBLE : GONE);
		getContentBinding().caseDataMotherTTDateThree.setVisibility(numberOfDoses >= 3 ? VISIBLE : GONE);
		getContentBinding().caseDataMotherTTDateFour.setVisibility(numberOfDoses >= 4 ? VISIBLE : GONE);
		getContentBinding().caseDataMotherTTDateFive.setVisibility(numberOfDoses >= 5 ? VISIBLE : GONE);
		getContentBinding().caseDataMotherLastDoseDate.setVisibility(numberOfDoses >= 6 ? VISIBLE : GONE);


	}

	private void handleCoronavirus() {
		FragmentCaseEditLayoutBinding b = getContentBinding();
		if (b.caseDataVaccinationStatus.getValue() == VaccinationStatus.VACCINATED) {
			b.caseDataVaccinationType.setVisibility(VISIBLE);
			b.caseDataNumberOfDoses.setVisibility(VISIBLE);
			CardOrHistory t = (CardOrHistory) b.caseDataVaccinationType.getValue();
			if (t == CardOrHistory.CARD) {
				b.caseDataVaccinationDate.setVisibility(VISIBLE);
				b.caseDataSecondVaccinationDate.setVisibility(VISIBLE);
				b.caseDataVaccinationDate.setEnabled(true);
				b.caseDataSecondVaccinationDate.setEnabled(true);
				b.caseDataLastVaccinationDate.setVisibility(GONE);
			} else if (t == CardOrHistory.HISTORY) {
				b.caseDataVaccinationDate.setVisibility(GONE);
				b.caseDataSecondVaccinationDate.setVisibility(GONE);
				b.caseDataLastVaccinationDate.setVisibility(VISIBLE);
				b.caseDataLastVaccinationDate.setEnabled(true);
			} else {
				b.caseDataVaccinationDate.setVisibility(GONE);
				b.caseDataSecondVaccinationDate.setVisibility(GONE);
				b.caseDataLastVaccinationDate.setVisibility(GONE);
			}
		} else {
			b.caseDataVaccinationType.setVisibility(GONE);
			b.caseDataNumberOfDoses.setVisibility(GONE);
			b.caseDataVaccinationDate.setVisibility(GONE);
			b.caseDataSecondVaccinationDate.setVisibility(GONE);
			b.caseDataLastVaccinationDate.setVisibility(GONE);
		}
		updateVaccinationRequiredFlags(b);
	}

	private void handleCholera() {
		FragmentCaseEditLayoutBinding b = getContentBinding();
		if (b.caseDataVaccinationStatus.getValue() == VaccinationStatus.VACCINATED) {
			b.caseDataVaccinationType.setVisibility(VISIBLE);
			b.caseDataNumberOfDoses.setVisibility(VISIBLE);
			CardOrHistory t = (CardOrHistory) b.caseDataVaccinationType.getValue();
			if (t == CardOrHistory.CARD) {
				b.caseDataVaccinationDate.setVisibility(VISIBLE);
				b.caseDataLastVaccinationDate.setVisibility(GONE);
			} else if (t == CardOrHistory.HISTORY) {
				b.caseDataVaccinationDate.setVisibility(GONE);
				b.caseDataLastVaccinationDate.setVisibility(VISIBLE);
			} else {
				b.caseDataVaccinationDate.setVisibility(GONE);
				b.caseDataLastVaccinationDate.setVisibility(GONE);
			}
		} else {
			b.caseDataVaccinationType.setVisibility(GONE);
			b.caseDataNumberOfDoses.setVisibility(GONE);
			b.caseDataVaccinationDate.setVisibility(GONE);
			b.caseDataLastVaccinationDate.setVisibility(GONE);
		}
		updateVaccinationRequiredFlags(b);
	}
}
