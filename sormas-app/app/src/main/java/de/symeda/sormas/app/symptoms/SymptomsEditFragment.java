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

package de.symeda.sormas.app.symptoms;

import android.content.res.Resources;
import android.view.View;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import de.symeda.sormas.api.Disease;
import de.symeda.sormas.api.FormType;
import de.symeda.sormas.api.caze.CaseOutcome;
import de.symeda.sormas.api.caze.Trimester;
import de.symeda.sormas.api.hospitalization.SymptomsList;
import de.symeda.sormas.api.person.ApproximateAgeType;
import de.symeda.sormas.api.symptoms.CongenitalHeartDiseaseType;
import de.symeda.sormas.api.symptoms.GuineaWormFirstSymptom;
import de.symeda.sormas.api.symptoms.SymptomState;
import de.symeda.sormas.api.symptoms.SymptomsContext;
import de.symeda.sormas.api.symptoms.SymptomsDto;
import de.symeda.sormas.api.symptoms.SymptomsHelper;
import de.symeda.sormas.api.symptoms.TemperatureSource;
import de.symeda.sormas.api.utils.BodyPart;
import de.symeda.sormas.api.utils.DependantOn;
import de.symeda.sormas.api.utils.InjectionSite;
import de.symeda.sormas.api.utils.YesNoUnknown;
import de.symeda.sormas.api.utils.fieldaccess.UiFieldAccessCheckers;
import de.symeda.sormas.api.utils.fieldvisibility.FieldVisibilityCheckers;
import de.symeda.sormas.api.utils.fieldvisibility.checkers.CountryFieldVisibilityChecker;
import de.symeda.sormas.api.visit.VisitStatus;
import de.symeda.sormas.app.BaseEditFragment;
import de.symeda.sormas.api.utils.YesNo;
import de.symeda.sormas.app.R;
import de.symeda.sormas.app.backend.caze.Case;
import de.symeda.sormas.app.backend.clinicalcourse.ClinicalVisit;
import de.symeda.sormas.app.backend.common.AbstractDomainObject;
import de.symeda.sormas.app.backend.common.DatabaseHelper;
import de.symeda.sormas.app.backend.config.ConfigProvider;
import de.symeda.sormas.app.backend.person.Person;
import de.symeda.sormas.app.backend.symptoms.Symptoms;
import de.symeda.sormas.app.backend.visit.Visit;
import de.symeda.sormas.app.clinicalcourse.edit.ClinicalVisitEditActivity;
import de.symeda.sormas.app.component.Item;
import de.symeda.sormas.app.component.controls.ControlDateField;
import de.symeda.sormas.app.component.controls.ControlPropertyField;
import de.symeda.sormas.app.component.controls.ControlSpinnerField;
import de.symeda.sormas.app.component.controls.ControlSwitchField;
import de.symeda.sormas.app.component.controls.ValueChangeListener;
import de.symeda.sormas.app.core.IEntryItemOnClickListener;
import de.symeda.sormas.app.databinding.FragmentSymptomsEditLayoutBinding;
import de.symeda.sormas.app.util.Bundler;
import de.symeda.sormas.app.util.DataUtils;
import static android.view.View.GONE;
import static android.view.View.VISIBLE;

public class SymptomsEditFragment extends BaseEditFragment<FragmentSymptomsEditLayoutBinding, Symptoms, AbstractDomainObject> {

	private Symptoms record;
	private Disease disease;
	private boolean isInfant;
	private AbstractDomainObject ado;
	private SymptomsContext symptomsContext;

	private List<Item> bodyTempList;
	private List<Item> tempSourceList;
	private List<Item> congenitalHeartDiseaseList;
	private IEntryItemOnClickListener clearAllCallback;
	private IEntryItemOnClickListener setClearedToNoCallback;
	private IEntryItemOnClickListener setClearedToUnknownCallback;

	private List<ControlSwitchField> symptomFields;
	List<Item> outcomeList;
	private List<Item> injectionSiteList = new ArrayList<>();
	private List<Item> symptomsSelectedList;

	public static SymptomsEditFragment newInstance(Case activityRootData) {
		return newInstanceWithFieldCheckers(
			SymptomsEditFragment.class,
			null,
			activityRootData,
			FieldVisibilityCheckers.withDisease(activityRootData.getDisease())
				.add(new CountryFieldVisibilityChecker(ConfigProvider.getServerLocale())),
			UiFieldAccessCheckers.forSensitiveData(activityRootData.isPseudonymized(), ConfigProvider.getServerCountryCode()));
	}

	public static SymptomsEditFragment newInstance(Visit activityRootData) {
		return newInstanceWithFieldCheckers(
			SymptomsEditFragment.class,
			null,
			activityRootData,
			FieldVisibilityCheckers.withDisease(activityRootData.getDisease())
				.add(new CountryFieldVisibilityChecker(ConfigProvider.getServerLocale())),
			UiFieldAccessCheckers.forSensitiveData(activityRootData.isPseudonymized(), ConfigProvider.getServerCountryCode()));
	}

	public static SymptomsEditFragment newInstance(ClinicalVisit activityRootData, String caseUuid) {
		return newInstanceWithFieldCheckers(
			SymptomsEditFragment.class,
			ClinicalVisitEditActivity.buildBundleWithCase(caseUuid).get(),
			activityRootData,
			FieldVisibilityCheckers.withDisease(activityRootData.getDisease())
				.add(new CountryFieldVisibilityChecker(ConfigProvider.getServerLocale())),
			null);
	}

	@Override
	protected String getSubHeadingTitle() {
		Resources r = getResources();
		return r.getString(R.string.caption_symptoms);
	}

	@Override
	public Symptoms getPrimaryData() {
		return record;
	}

	@Override
	protected void prepareFragmentData() {
		ado = getActivityRootData();
		Person person;
		if (ado instanceof Case) {
			symptomsContext = SymptomsContext.CASE;
			record = ((Case) ado).getSymptoms();
			disease = ((Case) ado).getDisease();
			person = ((Case) ado).getPerson();
		} else if (ado instanceof Visit) {
			symptomsContext = SymptomsContext.VISIT;
			record = ((Visit) ado).getSymptoms();
			disease = ((Visit) ado).getDisease();
			person = ((Visit) ado).getPerson();
		} else if (ado instanceof ClinicalVisit) {
			symptomsContext = SymptomsContext.CLINICAL_VISIT;
			record = ((ClinicalVisit) ado).getSymptoms();
			disease = ((ClinicalVisit) ado).getDisease();
			person = DatabaseHelper.getCaseDao().queryUuidBasic(new Bundler(getArguments()).getCaseUuid()).getPerson();
		} else {
			throw new UnsupportedOperationException(
				"ActivityRootData of class " + ado.getClass().getSimpleName() + " does not support PersonReadFragment");
		}
		isInfant = person.getApproximateAge() != null
			&& ((person.getApproximateAge() <= 12 && person.getApproximateAgeType() == ApproximateAgeType.MONTHS) || person.getApproximateAge() <= 1);
		bodyTempList = getTemperatures(true);
		tempSourceList = DataUtils.getEnumItems(TemperatureSource.class, true);
		congenitalHeartDiseaseList = DataUtils.getEnumItems(CongenitalHeartDiseaseType.class, true);
		outcomeList = DataUtils.getEnumItems(CaseOutcome.class, true);
		symptomsSelectedList = DataUtils.getEnumItems(SymptomsList.class, true, getFieldVisibilityCheckers());
	}

	@Override
	public void onLayoutBinding(final FragmentSymptomsEditLayoutBinding contentBinding) {
		setupCallback();

		contentBinding.setData(record);
		contentBinding.setGuineaWormFirstSymptomClass(GuineaWormFirstSymptom.class);
		contentBinding.setSymptomsContext(symptomsContext);
		contentBinding.setSymptomStateClass(SymptomState.class);
		contentBinding.setClearAllCallback(clearAllCallback);
		contentBinding.setSetClearedToNoCallback(setClearedToNoCallback);
		contentBinding.setSetClearedToUnknownCallback(setClearedToUnknownCallback);
		contentBinding.setYesNoUnknownClass(YesNoUnknown.class);
		contentBinding.symptomsDateOnsetParalysis.initializeDateField(getFragmentManager());
		contentBinding.symptomsDateOfDeath.initializeDateField(getFragmentManager());
		injectionSiteList = DataUtils.getEnumItems(InjectionSite.class, true);
		contentBinding.symptomsSiteOfParalysis.initializeCheckBoxGroup(injectionSiteList);
		contentBinding.setSymptomsListClass(SymptomsList.class);
		contentBinding.setRashSymptomsSiteClass(BodyPart.class);

//		for (InjectionSite injectionSite : record.getSiteOfParalysis()) {
//			injectionSiteList.clear();
//			injectionSiteList.add(injectionSite.toString());
//		}


		contentBinding.setYesNoClass(YesNo.class);
		contentBinding.setInjectionSiteClass(InjectionSite.class);
		contentBinding.setTrimesterClass(Trimester.class);

		SymptomsValidator.initializeSymptomsValidation(contentBinding, ado);

		if( disease != null){
			super.hideFieldsForDisease(disease, contentBinding.mainContent, FormType.SYMPTOMS_EDIT);
		}
	}

	@Override
	public void onAfterLayoutBinding(FragmentSymptomsEditLayoutBinding contentBinding) {

		if (SymptomsContext.VISIT.equals(symptomsContext)) {
			Visit visit = (Visit) getActivityRootData();
			boolean enabled = VisitStatus.COOPERATIVE.equals(visit.getVisitStatus());
			for (int i = 0; i < contentBinding.mainContent.getChildCount(); i++) {
				View child = contentBinding.mainContent.getChildAt(i);
				child.setEnabled(enabled);
			}
			contentBinding.symptomsTemperature.setEnabled(enabled);
			contentBinding.symptomsTemperatureSource.setEnabled(enabled);
			contentBinding.btnClearAll.setEnabled(enabled);
			contentBinding.btnClearedToNo.setEnabled(enabled);
		}

		setFieldVisibilitiesAndAccesses(SymptomsDto.class, contentBinding.mainContent);

		/*if (contentBinding.symptomsBulgingFontanelle.getVisibility() == VISIBLE && !isInfant) {
			contentBinding.symptomsBulgingFontanelle.setVisibility(GONE);
		}*/

		contentBinding.symptomsOnsetDate.initializeDateField(getFragmentManager());
		contentBinding.symptomsLesionsOnsetDate.initializeDateField(getFragmentManager());
		contentBinding.symptomsTemperature.initializeSpinner(bodyTempList);
		contentBinding.symptomsTemperatureSource.initializeSpinner(tempSourceList);
		contentBinding.symptomsCongenitalHeartDiseaseType.initializeSpinner(congenitalHeartDiseaseList);
		contentBinding.symptomsOnsetSymptom.initializeSpinner(DataUtils.toItems(null, true));
		contentBinding.symptomsDateFirstWormEmergence.initializeDateField(getFragmentManager());
		contentBinding.symptomsOutcome.initializeSpinner(outcomeList);
		contentBinding.symptomsDateOfOnset.initializeDateField(getFragmentManager());
		contentBinding.symptomsDateOfOnsetRash.initializeDateField(getFragmentManager());
		contentBinding.symptomsTemperature.setSelectionOnOpen(37.0f);


		initSymptomFields(contentBinding);
		initOnsetSymptomField(contentBinding);
		updateVisitOnsetDateRequired(contentBinding);

		//Symptoms selected for Mpox
		List<SymptomsList> allowedMaterials = Arrays.asList(
				SymptomsList.FEVER, SymptomsList.BODY_PAINS, SymptomsList.HEADACHE, SymptomsList.LYMPH_NODES, SymptomsList.WEAKNESS, SymptomsList.RASH, SymptomsList.MUSCLE_PAIN, SymptomsList.SORE_THROAT,
				SymptomsList.COUGH, SymptomsList.FATIGUE, SymptomsList.OTHER
		);

		List<Item> filteredSymptomsSelectedList = symptomsSelectedList.stream()
				.filter(item -> allowedMaterials.contains(item.getValue()))
				.collect(Collectors.toList());

		contentBinding.symptomsSymptomsSelected.initializeCheckBoxGroup(filteredSymptomsSelectedList);

		if (record.getSymptomsSelected() != null) {
			contentBinding.symptomsSymptomsSelected.setValue(
					record.getSymptomsSelected().stream()
							.filter(allowedMaterials::contains)
							.collect(Collectors.toList())
			);
		}

		contentBinding.symptomsSymptomsSelected.setOnValueChangeListener( field -> {
			List<String> selectedValues = contentBinding.symptomsSymptomsSelected.getSelectedValues();

			boolean other = selectedValues != null && selectedValues.contains("Other");
			contentBinding.symptomsSymptomsSelectedOther.setVisibility(other ? View.VISIBLE : View.GONE);

		});

		//Site of Rash for Mpox
		contentBinding.symptomsRashSymptoms.setOnValueChangeListener( field -> {
			List<String> selectedValues = contentBinding.symptomsRashSymptoms.getSelectedValues();

			boolean otherRash = selectedValues != null && selectedValues.contains("Other");
			contentBinding.symptomsRashSymptomsOtherAreas.setVisibility(otherRash ? View.VISIBLE : View.GONE);

		});

		// Remove the Complications heading for CRS; should be done automatically later
		if (disease == Disease.CONGENITAL_RUBELLA||disease == Disease.MONKEYPOX) {
			contentBinding.complicationsHeading.setVisibility(GONE);
		}
		//TODO: CHANGE FROM IF TO SWITCH AND REMOVE REDUNDANCY CODE

		if (Arrays.asList(Disease.YELLOW_FEVER, Disease.UNSPECIFIED_VHF, Disease.MONKEYPOX, Disease.MEASLES, Disease.CHOLERA).contains(disease)){

			HashSet<CaseOutcome> outcomesToRemove = new HashSet<>(Arrays.asList(
					CaseOutcome.NO_OUTCOME,
					CaseOutcome.ON_TREATMENT,
					CaseOutcome.REFERRED,
					CaseOutcome.OTHER,
					CaseOutcome.RECOVERED
			));

			outcomesToRemove.add(CaseOutcome.UNKNOWN);

			outcomeList.removeIf(item -> outcomesToRemove.contains(item.getValue()));

		}

		if (disease == Disease.MEASLES) {
			updateMeaslesOnsetOfRashRequired(contentBinding);
			contentBinding.symptomsGeneralizedRash.addValueChangedListener(f -> updateMeaslesOnsetOfRashRequired(contentBinding));
		}

		if (disease == Disease.MONKEYPOX) {
			contentBinding.symptomsOutcome.setCaption("Status of the Patient");

			List<SymptomsList> rashSymptomsList = Arrays.asList(
					SymptomsList.MACULAR,
					SymptomsList.MACULOPAPULAR,
					SymptomsList.VESICULAR,
					SymptomsList.PAPULAR,
					SymptomsList.PETECHIAL
			);

			contentBinding.symptomsTypeOfRash.initializeSpinner(DataUtils.toItems(rashSymptomsList));
			if (symptomsContext != SymptomsContext.VISIT) {
				contentBinding.symptomsOnsetDate.setEnabled(true);
			}

		}

		if (disease == Disease.YELLOW_FEVER || disease == Disease.UNSPECIFIED_VHF){
			contentBinding.symptomsDateOfOnset.setCaption("Date Of Onset For The Fever");
		}

		if (disease == Disease.IMMEDIATE_CASE_BASED_FORM_OTHER_CONDITIONS){
			contentBinding.btnClearAll.setVisibility(GONE);
			contentBinding.btnClearedToNo.setVisibility(GONE);
			contentBinding.btnClearedToUnknown.setVisibility(GONE);
			contentBinding.symptomsOnsetSymptom.setVisibility(GONE);
			contentBinding.symptomsDescription.setVisibility(GONE);
			contentBinding.symptomsSignsAndSymptons.setVisibility(GONE);

			List<Item<CaseOutcome>> itemsToRemove = List.of(
					new Item<>(CaseOutcome.UNKNOWN.toString(), CaseOutcome.UNKNOWN)
			);

			outcomeList.removeAll(itemsToRemove);
			getContentBinding().symptomsOutcome.initializeSpinner(outcomeList);

		}

		if (disease == Disease.NEW_INFLUENZA){
			contentBinding.symptomsTemperature.setCaption("BODY TEMPERATURE AT THE TIME OF INVESTIGATION");
			contentBinding.symptomsPatientHaveFever.setCaption("History of Fever/Body ≥ temperature 38℃");

			contentBinding.symptomsPatientHaveFever.addValueChangedListener(field -> {
				int visibility = field.getValue() == YesNo.YES ? VISIBLE : GONE;
				contentBinding.symptomsTemperature.setVisibility(visibility);
				contentBinding.symptomsTemperatureSource.setVisibility(visibility);

			});

			Set<CaseOutcome> outcomesToRemove = Set.of(
					CaseOutcome.NO_OUTCOME,
					CaseOutcome.ON_TREATMENT,
					CaseOutcome.REFERRED,
					CaseOutcome.UNKNOWN,
					CaseOutcome.RECOVERED
			);

			contentBinding.symptomsOutcome.initializeSpinner(outcomeList);
			outcomeList.removeIf(item -> outcomesToRemove.contains(item.getValue()));

		}

		if ( disease == Disease.YELLOW_FEVER){
			contentBinding.symptomsTemperature.setCaption("Maximum body temperature in ° C");
		}

		contentBinding.symptomsCongenitalHeartDisease.addValueChangedListener(e -> {
			if (e.getValue() != SymptomState.YES) {
				contentBinding.symptomsCongenitalHeartDiseaseDetails.setVisibility(GONE);
			}
		});

		contentBinding.symptomsSkinRashNew.setCaption("Skin Rash");

		List<InjectionSite> symptomsSiteOfParalysisAllowed = Arrays.asList(InjectionSite.LEFT_ARM,InjectionSite.RIGHT_ARM,InjectionSite.LEFT_LEG,InjectionSite.RIGHT_LEG);
		List<Item> filteredInjectionSitesAllowed = injectionSiteList.stream()
				.filter(item -> symptomsSiteOfParalysisAllowed.contains(item.getValue()))
				.collect(Collectors.toList());
		contentBinding.symptomsSiteOfParalysis.initializeCheckBoxGroup(filteredInjectionSitesAllowed);

		if (record.getSiteOfParalysis() != null) {
			contentBinding.symptomsSiteOfParalysis.setValue(
					record.getSiteOfParalysis().stream()
							.filter(symptomsSiteOfParalysisAllowed::contains)
							.collect(Collectors.toList())
			);
		}
	}

	private void updateMeaslesOnsetOfRashRequired(FragmentSymptomsEditLayoutBinding contentBinding) {
		boolean required = SymptomState.YES.equals(contentBinding.symptomsGeneralizedRash.getValue());
		contentBinding.symptomsDateOfOnsetRash.setRequired(required);
	}

	private void initSymptomFields(FragmentSymptomsEditLayoutBinding contentBinding) {

		symptomFields = new ArrayList<>();
		for (String symptomPropertyId : SymptomsHelper.getSymptomPropertyIds()) {

			ControlSwitchField symptomField = (ControlSwitchField) findFieldByPropertyId(symptomPropertyId, contentBinding.mainContent);
			if (symptomField == null)
				continue;

			symptomFields.add(symptomField);

			// set this field as parent of it's children
			for (String childSymptomPropertyId : DependantOn.DependencyConfiguration.getChildren(SymptomsDto.class, symptomPropertyId)) {

				ControlPropertyField childField = findFieldByPropertyId(childSymptomPropertyId, contentBinding.mainContent);
				if (symptomField != null && childField != null && childField.getVisibility() == VISIBLE) {
					// only do this for fields that are visible (based on visibility by disease)
					ControlPropertyField.setDependencyParentField(childField, symptomField, SymptomState.YES, null, null, null, null, null);
				}
			}
		}
	}

	private void initOnsetSymptomField(FragmentSymptomsEditLayoutBinding contentBinding) {

		final ControlSpinnerField onsetSymptomField = contentBinding.symptomsOnsetSymptom;
		final ControlDateField onsetDateField = contentBinding.symptomsOnsetDate;
		List<Item> initialSpinnerItems = new ArrayList<>();
		for (ControlSwitchField symptomField : symptomFields) {

			symptomField.addValueChangedListener(new ValueChangeListener() {

				@Override
				public void onChange(ControlPropertyField field) {
					Item item = new Item(field.getCaption(), field.getCaption());
					int position = onsetSymptomField.getPositionOf(item);
					if (SymptomState.YES.equals(field.getValue())) {
						if (position == -1) {
							onsetSymptomField.getAdapter().add(item);
						}

						onsetDateField.setEnabled(true);
					} else {
						if (position != -1) {
							onsetSymptomField.getAdapter().remove(onsetSymptomField.getAdapter().getItem(position));
						}

						onsetDateField.setEnabled(isAnySymptomSetToYes());
					}
					onsetSymptomField.setEnabled(onsetSymptomField.getAdapter().getCount() > 1); // first is "empty item"
					updateVisitOnsetDateRequired(contentBinding);
				}
			});

			if (SymptomState.YES.equals(symptomField.getValue())) {
				initialSpinnerItems.add(new Item(symptomField.getCaption(), symptomField.getCaption()));
			}
		}

		onsetSymptomField.initializeSpinner(DataUtils.addEmptyItem(initialSpinnerItems));

		if ( disease != Disease.IMMEDIATE_CASE_BASED_FORM_OTHER_CONDITIONS) {
			onsetSymptomField.setEnabled(onsetSymptomField.getAdapter().getCount() > 1); // first is "empty item"
			onsetDateField.setEnabled(isAnySymptomSetToYes());
		}

	}

	private boolean isAnySymptomSetToYes() {
		boolean anySymptomSetToYes = false;
		for (ControlSwitchField symptomField : symptomFields) {
			if (symptomField.getValue() == SymptomState.YES) {
				anySymptomSetToYes = true;
				break;
			}
		}

		return anySymptomSetToYes;
	}

	private void updateVisitOnsetDateRequired(FragmentSymptomsEditLayoutBinding contentBinding) {
		if (symptomsContext == SymptomsContext.VISIT) {
			contentBinding.symptomsOnsetDate.setRequired(isAnySymptomSetToYes());
		} else {
			contentBinding.symptomsOnsetDate.setRequired(true);
		}
	}

	@Override
	public int getEditLayout() {
		return R.layout.fragment_symptoms_edit_layout;
	}

	@Override
	public boolean isShowSaveAction() {
		return true;
	}

	@Override
	public boolean isShowNewAction() {
		return false;
	}

	private void setupCallback() {

		clearAllCallback = new IEntryItemOnClickListener() {

			@Override
			public void onClick(View v, Object item) {
				for (ControlSwitchField symptomField : symptomFields) {
					symptomField.setValue(null);
				}
			}
		};

		setClearedToNoCallback = new IEntryItemOnClickListener() {

			@Override
			public void onClick(View v, Object item) {
				for (ControlSwitchField symptomField : symptomFields) {
					if (symptomField.getVisibility() == VISIBLE && symptomField.getValue() == null) {
						symptomField.setValue(SymptomState.NO);
					}
				}
			}
		};

		setClearedToUnknownCallback = new IEntryItemOnClickListener() {

			@Override
			public void onClick(View v, Object item) {
				for (ControlSwitchField symptomField : symptomFields) {
					if (symptomField.getVisibility() == VISIBLE && symptomField.getValue() == null) {
//						symptomField.setValue(SymptomState.UNKNOWN);
					}
				}
			}
		};
	}

	private List<Item> getTemperatures(boolean withNull) {
		List<Item> temperature = new ArrayList<>();

		if (withNull)
			temperature.add(new Item("", null));

		for (Float temperatureValue : SymptomsHelper.getTemperatureValues()) {
			temperature.add(new Item(SymptomsHelper.getTemperatureString(temperatureValue), temperatureValue));
		}

		return temperature;
	}
}
