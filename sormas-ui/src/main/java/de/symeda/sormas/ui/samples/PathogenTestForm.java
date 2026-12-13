/*******************************************************************************
 * SORMAS® - Surveillance Outbreak Response Management & Analysis System
 * Copyright © 2016-2018 Helmholtz-Zentrum für Infektionsforschung GmbH (HZI)
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 *******************************************************************************/
package de.symeda.sormas.ui.samples;

import static de.symeda.sormas.ui.utils.CssStyles.H3;
import static de.symeda.sormas.ui.utils.CssStyles.VSPACE_3;
import static de.symeda.sormas.ui.utils.CssStyles.VSPACE_TOP_4;
import static de.symeda.sormas.ui.utils.LayoutUtil.fluidRowLocs;
import static de.symeda.sormas.ui.utils.LayoutUtil.loc;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import de.symeda.sormas.api.DiseaseHelper;
import org.apache.commons.collections4.CollectionUtils;

import com.vaadin.ui.Label;
import com.vaadin.v7.data.util.converter.Converter;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.v7.ui.*;
import de.symeda.sormas.api.CountryHelper;
import de.symeda.sormas.api.Disease;
import de.symeda.sormas.api.FacadeProvider;
import de.symeda.sormas.api.caze.CaseClassification;
import de.symeda.sormas.api.caze.CaseDataDto;
import de.symeda.sormas.api.caze.CaseReferenceDto;
import de.symeda.sormas.api.contact.ContactDto;
import de.symeda.sormas.api.contact.ContactReferenceDto;
import de.symeda.sormas.api.customizableenum.CustomizableEnumType;
import de.symeda.sormas.api.disease.DiseaseVariant;
import de.symeda.sormas.api.event.EventDto;
import de.symeda.sormas.api.event.EventParticipantDto;
import de.symeda.sormas.api.event.EventParticipantReferenceDto;
import de.symeda.sormas.api.event.EventReferenceDto;
import de.symeda.sormas.api.i18n.Descriptions;
import de.symeda.sormas.api.environment.environmentsample.EnvironmentSampleDto;
import de.symeda.sormas.api.environment.environmentsample.Pathogen;
import de.symeda.sormas.api.i18n.Captions;
import de.symeda.sormas.api.i18n.I18nProperties;
import de.symeda.sormas.api.i18n.Strings;
import de.symeda.sormas.api.i18n.Validations;
import de.symeda.sormas.api.infrastructure.facility.FacilityDto;
import de.symeda.sormas.api.infrastructure.facility.FacilityReferenceDto;
import de.symeda.sormas.api.sample.*;
import de.symeda.sormas.api.user.UserRight;
import de.symeda.sormas.api.utils.Gram;
import de.symeda.sormas.api.utils.LabType;
import de.symeda.sormas.api.utils.LatexCulture;
import de.symeda.sormas.api.utils.fieldaccess.UiFieldAccessCheckers;
import de.symeda.sormas.api.utils.fieldvisibility.FieldVisibilityCheckers;
import de.symeda.sormas.ui.UserProvider;
import de.symeda.sormas.ui.UiUtil;
import de.symeda.sormas.ui.utils.*;
import de.symeda.sormas.ui.therapy.DrugSusceptibilityForm;

import de.symeda.sormas.ui.utils.PhoneNumberValidator;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import de.symeda.sormas.api.user.DefaultUserRole;
import de.symeda.sormas.api.user.UserRoleReferenceDto;
import de.symeda.sormas.api.utils.YesNo;

import static de.symeda.sormas.ui.utils.CssStyles.*;
import static de.symeda.sormas.ui.utils.LayoutUtil.fluidRowLocs;
import static de.symeda.sormas.ui.utils.LayoutUtil.loc;

public class  PathogenTestForm extends AbstractEditForm<PathogenTestDto> {

	private static final long serialVersionUID = -1218707278398543154L;

	private static final String PATHOGEN_TEST_HEADING_LOC = "pathogenTestHeadingLoc";
	protected static final String LABORATORY_ANTIBIOGRAM_HEADLINE_LOC = "laboratoryAntibiogramHeadlineloc";
	protected static final String LABORATORY_PCR_HEADLINE_LOC = "laboratoryPcrHeadlineloc";
	protected static final String DISTRICT_LABORATORY_HEADLINE_LOC = "districtLaboratoryLoc";
	protected static final String REGIONAL_LABORATORY_HEADLINE_LOC = "regionalLaboratoryLoc";
	protected static final String REFERENCE_LABORATORY_HEADLINE_LOC = "referenceLaboratoryLoc";
	protected static final String CYTOLOGY_HEADING = "cytologyHeading";
	private List<FacilityReferenceDto> allActiveLabs;
	private Disease associatedDisease;

	private static final String PRESCRIBER_HEADING_LOC = "prescriberHeading";

	//@formatter:off
	private static final String HTML_LAYOUT =
			loc(PATHOGEN_TEST_HEADING_LOC) +
			fluidRowLocs(PathogenTestDto.REPORT_DATE, PathogenTestDto.VIA_LIMS) +
			fluidRowLocs(PathogenTestDto.EXTERNAL_ID, PathogenTestDto.EXTERNAL_ORDER_ID) +
			fluidRowLocs(PathogenTestDto.TESTED_DISEASE, PathogenTestDto.TESTED_DISEASE_DETAILS) +
			fluidRowLocs(PathogenTestDto.TEST_TYPE, PathogenTestDto.TEST_TYPE_TEXT) +
			fluidRowLocs(PathogenTestDto.PCR_TEST_SPECIFICATION, "") +
			fluidRowLocs(6, PathogenTestDto.VIRUS_DETECTION_GENOTYPE) +
			fluidRowLocs(PathogenTestDto.TESTED_DISEASE_VARIANT, PathogenTestDto.TESTED_DISEASE_VARIANT_DETAILS) +
			fluidRowLocs(PathogenTestDto.TESTED_PATHOGEN, PathogenTestDto.TESTED_PATHOGEN_DETAILS) +
			fluidRowLocs(PathogenTestDto.TYPING_ID, "") +
			fluidRowLocs(PathogenTestDto.TEST_DATE_TIME, "") +
			fluidRowLocs(PathogenTestDto.LAB, PathogenTestDto.LAB_DETAILS) +
			fluidRowLocs(PathogenTestDto.SAMPLE_TESTS) +
			fluidRowLocs(PathogenTestDto.SAMPLE_TEST_RESULT_PCR, PathogenTestDto.SAMPLE_TEST_RESULT_PCR_DATE) +
			fluidRowLocs(PathogenTestDto.SAMPLE_TEST_RESULT_ANTIGEN, PathogenTestDto.SAMPLE_TEST_RESULT_ANTIGEN_DATE) +
			fluidRowLocs(PathogenTestDto.SAMPLE_TEST_RESULT_IGM, PathogenTestDto.SAMPLE_TEST_RESULT_IGM_DATE) +
			fluidRowLocs(PathogenTestDto.SAMPLE_TEST_RESULT_IGG, PathogenTestDto.SAMPLE_TEST_RESULT_IGG_DATE) +
			fluidRowLocs(PathogenTestDto.SAMPLE_TEST_RESULT_IMMUNO, PathogenTestDto.SAMPLE_TEST_RESULT_IMMUNO_DATE) +
			fluidRowLocs(6,PathogenTestDto.LAB_LOCATION) +
			fluidRowLocs(PathogenTestDto.DATE_LAB_RECEIVED_SPECIMEN, PathogenTestDto.SPECIMEN_CONDITION) +
			fluidRowLocs(4, PathogenTestDto.VIBRIO_CHOLERAE_IDENTIFIED_IN_STOOLS, 4, PathogenTestDto.DRUGS_SENSITIVE_TO_VIBRIO_STRAIN, 4, PathogenTestDto.DRUGS_RESISTANT_TO_VIBRIO_STRAIN) +
			fluidRowLocs(PathogenTestDto.TEST_RESULT, PathogenTestDto.TEST_RESULT_VERIFIED) +
			fluidRowLocs(PathogenTestDto.TEST_RESULT_VARIANT, PathogenTestDto.VARIANT_OTHER_SPECIFY) +
			fluidRowLocs(PathogenTestDto.SECOND_TESTED_DISEASE, PathogenTestDto.TEST_RESULT_FOR_SECOND_DISEASE) +
			fluidRowLocs(PathogenTestDto.THIRD_PATHOGEN_TESTED, PathogenTestDto.TEST_RESULT_FOR_THIRD_PATHOGEN) +
			fluidRowLocs(6,PathogenTestDto.POSITIVE_SUBTYPES) +
			fluidRowLocs(PathogenTestDto.PRELIMINARY, "") +
			fluidRowLocs(PathogenTestDto.FOUR_FOLD_INCREASE_ANTIBODY_TITER, "") +
			fluidRowLocs(PathogenTestDto.SEROTYPE, "") + 
			fluidRowLocs(PathogenTestDto.CQ_VALUE, "") +
			fluidRowLocs(PathogenTestDto.DATE_SURVEILLANCE_SENT_RESULTS_TO_DISTRICT) +
			fluidRowLocs(PathogenTestDto.TEST_RESULT_TEXT) +
			fluidRowLocs(PathogenTestDto.DATE_LAB_RESULTS_SENT_DISTRICT, PathogenTestDto.DATE_LAB_RESULTS_SENT_CLINICIAN) +
			fluidRowLocs(6, PathogenTestDto.DATE_DISTRICT_RECEIVED_LAB_RESULTS) +
			fluidRowLocs(PathogenTestDto.RIFAMPICIN_RESISTANT, PathogenTestDto.ISONIAZID_RESISTANT, "", "") +
			fluidRowLocs(PathogenTestDto.TEST_SCALE, "") +
			fluidRowLocs(PathogenTestDto.STRAIN_CALL_STATUS, "") +
			fluidRowLocs(PathogenTestDto.SPECIE, "") +
			fluidRowLocs(PathogenTestDto.PATTERN_PROFILE, "") +
			fluidRowLocs(PathogenTestDto.DRUG_SUSCEPTIBILITY) +
			fluidRowLocs(PathogenTestDto.SEROTYPING_METHOD, PathogenTestDto.SERO_TYPING_METHOD_TEXT) +
			fluidRowLocs(PathogenTestDto.SERO_GROUP_SPECIFICATION, PathogenTestDto.SERO_GROUP_SPECIFICATION_TEXT) +

			fluidRowLocs(PathogenTestDto.CT_VALUE_E, PathogenTestDto.CT_VALUE_N) +
			fluidRowLocs(PathogenTestDto.CT_VALUE_RDRP, PathogenTestDto.CT_VALUE_S) +
			fluidRowLocs(PathogenTestDto.CT_VALUE_ORF_1, PathogenTestDto.CT_VALUE_RDRP_S) +
			fluidRowLocs(PRESCRIBER_HEADING_LOC) +
			fluidRowLocs(PathogenTestDto.PRESCRIBER_PHYSICIAN_CODE, "") +
			fluidRowLocs(PathogenTestDto.PRESCRIBER_FIRST_NAME, PathogenTestDto.PRESCRIBER_LAST_NAME) +
			fluidRowLocs(PathogenTestDto.PRESCRIBER_PHONE_NUMBER, "") +
			fluidRowLocs(PathogenTestDto.PRESCRIBER_ADDRESS, PathogenTestDto.PRESCRIBER_POSTAL_CODE) +
			fluidRowLocs(PathogenTestDto.PRESCRIBER_CITY, PathogenTestDto.PRESCRIBER_COUNTRY) +
			fluidRowLocs(PathogenTestDto.DELETION_REASON) +
			fluidRowLocs(PathogenTestDto.OTHER_DELETION_REASON)+

			fluidRowLocs(6,PathogenTestDto.LABORATORY_TYPE) +
			fluidRowLocs(DISTRICT_LABORATORY_HEADLINE_LOC) +
			fluidRowLocs(REGIONAL_LABORATORY_HEADLINE_LOC) +
			fluidRowLocs(REFERENCE_LABORATORY_HEADLINE_LOC) +
//			fluidRowLocs(6, PathogenTestDto.LABORATORY_NAME) +

			//CSM:GENERAL
//			fluidRowLocs(PathogenTestDto.LABORATORY_TEST_PERFORMED, PathogenTestDto.LABORATORY_TEST_PERFORMED_OTHER) +
			loc(CYTOLOGY_HEADING) +
			fluidRowLocs(PathogenTestDto.LABORATORY_CYTOLOGY_LEUCOCYTES, PathogenTestDto.LABORATORY_CYTOLOGY_PMN, PathogenTestDto.LABORATORY_CYTOLOGY_LYMPH) +
			fluidRowLocs(PathogenTestDto.LABORATORY_GRAM, PathogenTestDto.LABORATORY_GRAM_OTHER) +
			fluidRowLocs(PathogenTestDto.LABORATORY_RDT_PERFORMED, PathogenTestDto.LABORATORY_RDT_RESULTS) +
			fluidRowLocs(6,PathogenTestDto.LABORATORY_LATEX) +

			//DISTRICT
			fluidRowLocs(PathogenTestDto.OTHER_TEST) +

			//REGIONAL
			fluidRowLocs(PathogenTestDto.LABORATORY_CULTURE, PathogenTestDto.LABORATORY_CULTURE_OTHER) +
			fluidRowLocs(6,PathogenTestDto.LABORATORY_OTHER_TESTS) +
			loc(LABORATORY_ANTIBIOGRAM_HEADLINE_LOC) +
			fluidRowLocs(PathogenTestDto.LABORATORY_CEFTRIAXONE, PathogenTestDto.LABORATORY_PENICILLIN_G) +
			fluidRowLocs(PathogenTestDto.LABORATORY_AMOXYCILLIN, PathogenTestDto.LABORATORY_OXACILLIN) +
			fluidRowLocs(PathogenTestDto.LABORATORY_ANTIBIOGRAM_OTHER) +

			//REFERENCE
			loc(LABORATORY_PCR_HEADLINE_LOC) +
			fluidRowLocs(PathogenTestDto.LABORATORY_DATE_PCR_PERFORMED, PathogenTestDto.LABORATORY_PCR_TYPE) +
			fluidRowLocs(6,PathogenTestDto.LABORATORY_PCR_OPTIONS) +
			fluidRowLocs(6,PathogenTestDto.LABORATORY_SEROTYPE) +
			fluidRowLocs(6,PathogenTestDto.LABORATORY_FINAL_RESULTS) +
			fluidRowLocs(PathogenTestDto.LABORATORY_OBSERVATIONS) +
			fluidRowLocs(6,PathogenTestDto.DATE_SAMPLE_SENT_REF_LAB) +
			fluidRowLocs(PathogenTestDto.DATE_SENT_REPORTING_HEALTH_FACILITY, PathogenTestDto.DATE_SAMPLE_SENT_REGREF_LAB) +
			fluidRowLocs(6, PathogenTestDto.LABORATORY_FINAL_CLASSIFICATION) +
			fluidRowLocs(PathogenTestDto.OTHER_NOTES_AND_OBSERVATIONS) +
			fluidRowLocs(6,PathogenTestDto.LABORATORY_DATE_RESULTS_SENT_DSD) +
			fluidRowLocs(PathogenTestDto.FINAL_CLASSIFICATION, "");

	//@formatter:on

	private SampleDto sample;
	private EnvironmentSampleDto environmentSample;
	private AbstractSampleForm sampleForm;
	private final int caseSampleCount;
	private final boolean create;

	private Label pathogenTestHeadingLabel;

	private ComboBox testTypeField;
	private ComboBox diseaseField;
	private ComboBox testResultField;
	private DrugSusceptibilityForm drugSusceptibilityField;
	private TextField testTypeTextField;
	private ComboBox pcrTestSpecification;
	private Disease disease;
	private TextField typingIdField;
	private Disease caseDisease;
	private NullableOptionGroup laboratoryGram;
	private TextField laboratoryGramOther;
	private TextField laboratoryCultureOther;
	private TextField laboratoryOtherTests;
	private ComboBox laboratoryCeftriaxone;
	private ComboBox laboratoryPenicillinG;
	private ComboBox laboratoryAmoxycillin;
	private ComboBox laboratoryOxacillin;
	private OptionGroup laboratoryAntibiogramOther;
	private DateField laboratoryDatePcrPerformed;
	private TextField laboratoryPcrType;
	private TextField laboratorySerotype;
	private TextField laboratoryFinalResults;
	private ComboBox laboratoryLatex;
	private TextArea laboratoryObservations;
	private ComboBox labPcrOptions;
	private OptionGroup laboratoryFinalClassification;
	private ComboBox laboratoryCulture;
	Label districtLaboratory;
	Label regionalLaboratory;
	Label referenceLaboratory;
	private DateField labDateResultsSentDSD;
	private DateField refLabDate;
	private DateField regrefLabDate;
	private ComboBox testResultVariant;
	private ComboBox secondTestedDisease;
	private ComboBox TestResultForSecondDisease;
	private TextField thirdPathogenTested;
	private TextField variantOther;
	private ComboBox testResultForThirdPathogen;
	private ComboBox positiveSubtypes;
	OptionGroup tickTestField;
	private TextField virusDetectionGenotypeField;
	private ComboBox finalClassificationField;
	private TextArea otherNotesAndObservations;
	private DateTimeField sampleTestDateField;


		public PathogenTestForm(SampleDto sample, boolean create, int caseSampleCount, boolean isPseudonymized) {
		super(
				PathogenTestDto.class,
				PathogenTestDto.I18N_PREFIX,
				false,
				FieldVisibilityCheckers.withDisease(null).andWithCountry(FacadeProvider.getConfigFacade().getCountryLocale()),
				UiFieldAccessCheckers.forSensitiveData(!create && isPseudonymized));

		this.sample = sample;
		this.caseSampleCount = caseSampleCount;
		this.create = create;
		setWidth(900, Unit.PIXELS);


		addFields();
		if (create) {
			hideValidationUntilNextCommit();
		}
	}

	// List of tests that are used for serogrouping
	List<PathogenTestType> seroGrpTests = Arrays.asList(
		PathogenTestType.SEROGROUPING,
		PathogenTestType.MULTILOCUS_SEQUENCE_TYPING,
		PathogenTestType.SLIDE_AGGLUTINATION,
		PathogenTestType.WHOLE_GENOME_SEQUENCING,
		PathogenTestType.SEQUENCING);


	public PathogenTestForm(AbstractSampleForm sampleForm, boolean create, int caseSampleCount, boolean isPseudonymized, boolean inJurisdiction) {
		this(sampleForm, create, caseSampleCount, isPseudonymized, inJurisdiction, null);
	}

	public PathogenTestForm(
		AbstractSampleForm sampleForm,
		boolean create,
		int caseSampleCount,
		boolean isPseudonymized,
		boolean inJurisdiction,
		Disease disease) {
		this(create, caseSampleCount, isPseudonymized, inJurisdiction, disease);
		this.sampleForm = sampleForm;
		this.disease = disease;
		addFields();
		if (create) {
			hideValidationUntilNextCommit();
		}
	}

	public PathogenTestForm(SampleDto sample, boolean create, int caseSampleCount, boolean isPseudonymized, boolean inJurisdiction, Disease disease) {

		this(create, caseSampleCount, isPseudonymized, inJurisdiction, disease);
		this.sample = sample;
		this.disease = disease;
		addFields();
		if (create) {
			hideValidationUntilNextCommit();
		}
	}

	public PathogenTestForm(EnvironmentSampleDto sample, boolean create, boolean isPseudonymized, boolean inJurisdiction, Disease disease) {


		this(create, 0, isPseudonymized, inJurisdiction, disease);
		this.environmentSample = sample;
		addFields();
		if (create) {
			hideValidationUntilNextCommit();
		}
	}

	public PathogenTestForm(boolean create, int caseSampleCount, boolean isPseudonymized, boolean inJurisdiction, Disease disease) {
		super(
			PathogenTestDto.class,
			PathogenTestDto.I18N_PREFIX,
			false,
			FieldVisibilityCheckers.withDisease(disease).andWithCountry(FacadeProvider.getConfigFacade().getCountryLocale()),
			FieldAccessHelper.getFieldAccessCheckers(create || inJurisdiction, !create && isPseudonymized));// Jurisdiction doesn't matter for creation forms  // Pseudonymization doesn't matter for creation forms

		this.caseSampleCount = caseSampleCount;
		this.create = create;
		setWidth(900, Unit.PIXELS);
	}

	private static void setCqValueVisibility(TextField cqValueField, PathogenTestType testType, PathogenTestResultType testResultType) {
		if (((testType == PathogenTestType.PCR_RT_PCR && testResultType == PathogenTestResultType.POSITIVE))
			|| testType == PathogenTestType.CQ_VALUE_DETECTION) {
			cqValueField.setVisible(true);
		} else {
			cqValueField.setVisible(false);
			cqValueField.clear();
		}
	}

	@Override
	protected void addFields() {
		if (sample == null) {
			if (environmentSample != null) {
				addEnvironmentSampleFields();
			}
			return;
		}

		if (sample.getAssociatedCase() != null) {
			CaseDataDto caseDataDto = FacadeProvider.getCaseFacade()
					.getCaseDataByUuid(sample.getAssociatedCase().getUuid());
			caseDisease = caseDataDto.getDisease();

		} else if (sample.getAssociatedContact() != null) {
			ContactDto contactDto = FacadeProvider.getContactFacade().getContactByUuid(sample.getAssociatedContact().getUuid());
			caseDisease = contactDto.getDisease();

		} else if (sample.getAssociatedEventParticipant() != null) {
			EventParticipantDto eventParticipantDto = FacadeProvider.getEventParticipantFacade().getEventParticipantByUuid(sample.getAssociatedEventParticipant().getUuid());
			EventDto eventDto = FacadeProvider.getEventFacade().getEventByUuid(eventParticipantDto.getEvent().getUuid(), false);
			caseDisease = eventDto.getDisease();
		}

		pathogenTestHeadingLabel = new Label();
		pathogenTestHeadingLabel.addStyleName(H3);
		getContent().addComponent(pathogenTestHeadingLabel, PATHOGEN_TEST_HEADING_LOC);

		addDateField(PathogenTestDto.REPORT_DATE, DateField.class, 0);
		addField(PathogenTestDto.VIA_LIMS);
		addField(PathogenTestDto.EXTERNAL_ID);
		addField(PathogenTestDto.EXTERNAL_ORDER_ID);

		addField(PathogenTestDto.VIBRIO_CHOLERAE_IDENTIFIED_IN_STOOLS, NullableOptionGroup.class);
		addFields(PathogenTestDto.DRUGS_SENSITIVE_TO_VIBRIO_STRAIN, PathogenTestDto.DRUGS_RESISTANT_TO_VIBRIO_STRAIN);
		setVisible(false, PathogenTestDto.VIBRIO_CHOLERAE_IDENTIFIED_IN_STOOLS, PathogenTestDto.DRUGS_SENSITIVE_TO_VIBRIO_STRAIN, PathogenTestDto.DRUGS_RESISTANT_TO_VIBRIO_STRAIN);

		addDateField(PathogenTestDto.DATE_SURVEILLANCE_SENT_RESULTS_TO_DISTRICT, DateField.class, 0);
		setVisible(false, PathogenTestDto.DATE_SURVEILLANCE_SENT_RESULTS_TO_DISTRICT);

		labDateResultsSentDSD =  addField(PathogenTestDto.LABORATORY_DATE_RESULTS_SENT_DSD);
		labDateResultsSentDSD.setVisible(false);

		testTypeField = addField(PathogenTestDto.TEST_TYPE, ComboBox.class);
		testTypeField.setItemCaptionMode(ItemCaptionMode.ID_TOSTRING);
		testTypeField.setImmediate(true);

		pcrTestSpecification = addField(PathogenTestDto.PCR_TEST_SPECIFICATION, ComboBox.class);
		testTypeTextField = addField(PathogenTestDto.TEST_TYPE_TEXT, TextField.class);
		FieldHelper.addSoftRequiredStyle(testTypeTextField);
		sampleTestDateField = addField(PathogenTestDto.TEST_DATE_TIME, DateTimeField.class);
		sampleTestDateField.addValidator(
				new DateComparisonValidator(
						sampleTestDateField,
						sample.getSampleDateTime(),
						false,
						false,
						I18nProperties.getValidationError(
								Validations.afterDateWithDate,
								sampleTestDateField.getCaption(),
								I18nProperties.getPrefixCaption(SampleDto.I18N_PREFIX, SampleDto.SAMPLE_DATE_TIME),
								DateFormatHelper.formatDate(sample.getSampleDateTime()))));
		// new DateComparisonValidator(1.87.0
		// 	sampleTestDateField,
		// 	this::getSampleDate,
		// 	false,
		// 	false,
		// 	I18nProperties.getValidationError(
		// 		Validations.afterDateWithDate,
		// 		sampleTestDateField.getCaption(),
		// 		I18nProperties.getPrefixCaption(SampleDto.I18N_PREFIX, SampleDto.SAMPLE_DATE_TIME),
		// 		DateFormatHelper.formatDate(
		// 			sample != null ? sample.getSampleDateTime() : (Date) sampleForm.getField(SampleDto.SAMPLE_DATE_TIME).getValue()))));
		ComboBox lab = addInfrastructureField(PathogenTestDto.LAB);
		allActiveLabs = FacadeProvider.getFacilityFacade().getAllActiveLaboratories(true);
		TextField labDetails = addField(PathogenTestDto.LAB_DETAILS, TextField.class);
		labDetails.setVisible(false);
		typingIdField = addField(PathogenTestDto.TYPING_ID, TextField.class);
		typingIdField.setVisible(false);

		if (caseDisease == Disease.CHOLERA) {
			setVisible(true, PathogenTestDto.VIBRIO_CHOLERAE_IDENTIFIED_IN_STOOLS);
			List<PathogenTestType> choleraPathogenTests = PathogenTestType.getCholeraPathogenTests();
			Arrays.stream(PathogenTestType.values())
					.filter(pathogenTestType -> !choleraPathogenTests.contains(pathogenTestType))
					.forEach(pathogenTestType -> testTypeField.removeItem(pathogenTestType));

		}

		diseaseField = addDiseaseField(PathogenTestDto.TESTED_DISEASE, true, create);
		List<Disease> diseases = Disease.diseaseMap.get(caseDisease);

		if (Arrays.asList(Disease.MEASLES, Disease.CHOLERA, Disease.CORONAVIRUS, Disease.GUINEA_WORM).contains(caseDisease)) {

		}

		ComboBox diseaseVariantField = addField(PathogenTestDto.TESTED_DISEASE_VARIANT, ComboBox.class);
		diseaseVariantField.setNullSelectionAllowed(true);
		addField(PathogenTestDto.TESTED_DISEASE_DETAILS, TextField.class);
		TextField diseaseVariantDetailsField = addField(PathogenTestDto.TESTED_DISEASE_VARIANT_DETAILS, TextField.class);
		diseaseVariantDetailsField.setVisible(false);

		testResultField = addField(PathogenTestDto.TEST_RESULT, ComboBox.class);
		testResultField.removeItem(PathogenTestResultType.NOT_DONE);

		otherNotesAndObservations = addField(PathogenTestDto.OTHER_NOTES_AND_OBSERVATIONS, TextArea.class);
		otherNotesAndObservations.setRows(4);
		otherNotesAndObservations.setVisible(true);
		
		testResultVariant = addField(PathogenTestDto.TEST_RESULT_VARIANT, ComboBox.class);
		testResultVariant.setVisible(false);
		variantOther = addField(PathogenTestDto.VARIANT_OTHER_SPECIFY, TextField.class);
		secondTestedDisease = addField(PathogenTestDto.SECOND_TESTED_DISEASE, ComboBox.class);
		TestResultForSecondDisease = addField(PathogenTestDto.TEST_RESULT_FOR_SECOND_DISEASE, ComboBox.class);
		secondTestedDisease.setVisible(false);
		TestResultForSecondDisease.setVisible(false);
		variantOther.setVisible(false);

		thirdPathogenTested = addField(PathogenTestDto.THIRD_PATHOGEN_TESTED, TextField.class);
		testResultForThirdPathogen = addField(PathogenTestDto.TEST_RESULT_FOR_THIRD_PATHOGEN, ComboBox.class);
		positiveSubtypes = addField(PathogenTestDto.POSITIVE_SUBTYPES, ComboBox.class);

		setVisible(false, thirdPathogenTested, testResultForThirdPathogen, positiveSubtypes);

		virusDetectionGenotypeField = addField(PathogenTestDto.VIRUS_DETECTION_GENOTYPE, TextField.class);
		virusDetectionGenotypeField.setVisible(false);

		finalClassificationField = addField(PathogenTestDto.FINAL_CLASSIFICATION, ComboBox.class);
		finalClassificationField.setVisible(false);
		
		addField(PathogenTestDto.SEROTYPE, TextField.class);

		TextField cqValueField = addField(FieldConfiguration.withConversionError(PathogenTestDto.CQ_VALUE, Validations.onlyNumbersAllowed));
		if (!FacadeProvider.getConfigFacade().isConfiguredCountry(CountryHelper.COUNTRY_CODE_LUXEMBOURG)) {
			cqValueField.setVisible(false);
		}

		addFields(
			FieldConfiguration.withConversionError(PathogenTestDto.CT_VALUE_E, Validations.onlyNumbersAllowed),
			FieldConfiguration.withConversionError(PathogenTestDto.CT_VALUE_N, Validations.onlyNumbersAllowed),
			FieldConfiguration.withConversionError(PathogenTestDto.CT_VALUE_RDRP, Validations.onlyNumbersAllowed),
			FieldConfiguration.withConversionError(PathogenTestDto.CT_VALUE_S, Validations.onlyNumbersAllowed),
			FieldConfiguration.withConversionError(PathogenTestDto.CT_VALUE_ORF_1, Validations.onlyNumbersAllowed),
			FieldConfiguration.withConversionError(PathogenTestDto.CT_VALUE_RDRP_S, Validations.onlyNumbersAllowed));

		NullableOptionGroup testResultVerifiedField = addField(PathogenTestDto.TEST_RESULT_VERIFIED, NullableOptionGroup.class);
		testResultVerifiedField.setRequired(true);
		Set<UserRoleReferenceDto> userRoles = UserProvider.getCurrent().getUser().getUserRoles();

		String valLabUser = I18nProperties.getEnumCaption(DefaultUserRole.LAB_USER);
		UserRoleReferenceDto userRoleToFind = new UserRoleReferenceDto(null, valLabUser);

		if (userRoles.contains(userRoleToFind)) {
			testResultVerifiedField.setRequired(false);
			testResultVerifiedField.setEnabled(false);

			//PathogenTestDto.TEST_RESULT_VERIFIED defaultValue = PathogenTestDto.TEST_RESULT_VERIFIED; // Replace with the desired default value
			//testResultVerifiedField.setValue(defaultValue);
		}
		//if (UserProvider.getCurrent().hasLaboratoryOrExternalLaboratoryJurisdictionLevel()==true){//  hasUserRole(DefaultUserRole.LAB_USER)) {
//			testResultVerifiedField.setRequired(false);
//			testResultVerifiedField.setVisible(false);

		//}
		addField(PathogenTestDto.PRELIMINARY).addStyleName(CssStyles.VSPACE_4);
		CheckBox fourFoldIncrease = addField(PathogenTestDto.FOUR_FOLD_INCREASE_ANTIBODY_TITER, CheckBox.class);
		CssStyles.style(fourFoldIncrease, VSPACE_3, VSPACE_TOP_4);
		fourFoldIncrease.setVisible(false);
		fourFoldIncrease.setEnabled(false);
		addField(PathogenTestDto.TEST_RESULT_TEXT, TextArea.class).setRows(6);
		//addField(PathogenTestDto.PRELIMINARY).addStyleName(CssStyles.VSPACE_4);

		addFields(PathogenTestDto.PRESCRIBER_PHYSICIAN_CODE, PathogenTestDto.PRESCRIBER_FIRST_NAME, PathogenTestDto.PRESCRIBER_LAST_NAME);
		TextField proscriberPhoneField = addField(PathogenTestDto.PRESCRIBER_PHONE_NUMBER, TextField.class);
		proscriberPhoneField.addValidator(
			new PhoneNumberValidator(I18nProperties.getValidationError(Validations.validPhoneNumber, proscriberPhoneField.getCaption())));

		addFields(PathogenTestDto.PRESCRIBER_ADDRESS, PathogenTestDto.PRESCRIBER_POSTAL_CODE, PathogenTestDto.PRESCRIBER_CITY);
		ComboBox prescriberCountrField = addInfrastructureField(PathogenTestDto.PRESCRIBER_COUNTRY);
		FieldHelper.updateItems(prescriberCountrField, FacadeProvider.getCountryFacade().getAllActiveAsReference());

		addField(PathogenTestDto.DELETION_REASON);
		addField(PathogenTestDto.OTHER_DELETION_REASON, TextArea.class).setRows(3);
		setVisible(false, PathogenTestDto.DELETION_REASON, PathogenTestDto.OTHER_DELETION_REASON);

		initializeAccessAndAllowedAccesses();
		initializeVisibilitiesAndAllowedVisibilities();

		pcrTestSpecification.setVisible(false);

		if (isVisibleAllowed(PathogenTestDto.PRESCRIBER_PHYSICIAN_CODE)) {
			Label prescriberHeadingLabel = new Label(I18nProperties.getCaption(Captions.PathogenTest_prescriber));
			prescriberHeadingLabel.addStyleName(H3);
			getContent().addComponent(prescriberHeadingLabel, PRESCRIBER_HEADING_LOC);
		}

		/*Map<Object, List<Object>> pcrTestSpecificationVisibilityDependencies = new HashMap<Object, List<Object>>() {

			{
				put(PathogenTestDto.TESTED_DISEASE, Arrays.asList(Disease.CORONAVIRUS));
				put(PathogenTestDto.TEST_TYPE, Arrays.asList(PathogenTestType.PCR_RT_PCR));
			}
		};
		FieldHelper.setVisibleWhen(getFieldGroup(), PathogenTestDto.PCR_TEST_SPECIFICATION, pcrTestSpecificationVisibilityDependencies, true);*/
		FieldHelper.setVisibleWhen(
			getFieldGroup(),
			PathogenTestDto.TEST_TYPE_TEXT,
			PathogenTestDto.TEST_TYPE,
			Arrays.asList(PathogenTestType.OTHER),
			true);
		FieldHelper.setVisibleWhen(
				getFieldGroup(),
				PathogenTestDto.TESTED_DISEASE_DETAILS,
				PathogenTestDto.TESTED_DISEASE,
				Arrays.asList(Disease.OTHER),
				true);
		// FieldHelper.setVisibleWhen(
		// 		getFieldGroup(),
		// 		PathogenTestDto.TYPING_ID,
		// 		PathogenTestDto.TEST_TYPE,
		// 		Arrays.asList(PathogenTestType.PCR_RT_PCR, PathogenTestType.DNA_MICROARRAY, PathogenTestType.SEQUENCING),
		// 		true);
		Map<Object, List<Object>> serotypeVisibilityDependencies = new HashMap<Object, List<Object>>() {

			private static final long serialVersionUID = 1967952323596082247L;

			{
				put(PathogenTestDto.TESTED_DISEASE, Arrays.asList(Disease.CSM));
				put(PathogenTestDto.TEST_RESULT, Arrays.asList(PathogenTestResultType.POSITIVE));
			}
		};
		FieldHelper.setVisibleWhen(getFieldGroup(), PathogenTestDto.SEROTYPE, serotypeVisibilityDependencies, true);

		FieldHelper.setVisibleWhen(
				getFieldGroup(),
				PathogenTestDto.CQ_VALUE,
				PathogenTestDto.TEST_TYPE,
				Arrays.asList(PathogenTestType.CQ_VALUE_DETECTION),
				true);

		Consumer<Disease> updateDiseaseVariantField = disease -> {
			List<DiseaseVariant> diseaseVariants =
					FacadeProvider.getCustomizableEnumFacade().getEnumValues(CustomizableEnumType.DISEASE_VARIANT, disease);
			FieldHelper.updateItems(diseaseVariantField, diseaseVariants);
			diseaseVariantField.setVisible(
					disease != null && isVisibleAllowed(PathogenTestDto.TESTED_DISEASE_VARIANT) && CollectionUtils.isNotEmpty(diseaseVariants));
		};

		// trigger the update, as the disease may already be set
		updateDiseaseVariantField.accept((Disease) diseaseField.getValue());

		final CaseReferenceDto associatedCase = sample.getAssociatedCase();
		final ContactReferenceDto associatedContact = sample.getAssociatedContact();
		final EventParticipantReferenceDto associatedEventParticipant = sample.getAssociatedEventParticipant();

		if (associatedCase != null && UserProvider.getCurrent().hasAllUserRights(UserRight.CASE_VIEW)) {
			associatedDisease = getDiseaseFromCase(associatedCase.getUuid());
		} else if (associatedContact != null && UserProvider.getCurrent().hasAllUserRights(UserRight.CONTACT_VIEW)) {
			associatedDisease = getDiseaseFromContact(associatedContact.getUuid());
		} else if (associatedEventParticipant != null && UserProvider.getCurrent().hasAllUserRights(UserRight.EVENT_VIEW)) {
			EventReferenceDto eventReferenceDto = FacadeProvider.getEventParticipantFacade().getEventParticipantByUuid(associatedEventParticipant.getUuid()).getEvent();
			if (eventReferenceDto != null) {
				associatedDisease = getDiseaseFromEvent(eventReferenceDto.getUuid());
			}
		} else {
			associatedDisease = null;
		}

		diseaseField.addValueChangeListener((ValueChangeListener) valueChangeEvent -> {
			Disease disease = (Disease) valueChangeEvent.getProperty().getValue();

			if (disease == null && associatedDisease != null && create) {
				disease = associatedDisease;
				diseaseField.setValue(associatedDisease);
			}
			if (disease != null) {
				updateDiseaseVariantField.accept(disease);
				String diseaseName = disease.getName();
				FacilityReferenceDto selectedLab = (FacilityReferenceDto) lab.getValue();
				lab.removeAllItems();

				List<FacilityReferenceDto> facilities = FacadeProvider.getFacilityFacade().getAllActiveFacilityByDisease(diseaseName);
				if (facilities.isEmpty()) {
					facilities = allActiveLabs;
				}
				lab.addItems(facilities);
				if (selectedLab != null && facilities.contains(selectedLab)) {
					lab.setValue(selectedLab);
				} else {
					lab.setValue(facilities.size() > 0 ? facilities.get(0) : null);
				}

				if (disease.equals(associatedDisease) && create) {
					lab.setValue(sample.getLab());
				}
				FieldHelper.updateItems(
						testTypeField,
						Arrays.asList(PathogenTestType.values()),
						FieldVisibilityCheckers.withDisease(disease),
						PathogenTestType.class);
			}

			if (disease == Disease.CHOLERA) {
				FieldHelper.setVisibleWhen(
						getFieldGroup(),
						PathogenTestDto.DRUGS_SENSITIVE_TO_VIBRIO_STRAIN,
						PathogenTestDto.VIBRIO_CHOLERAE_IDENTIFIED_IN_STOOLS,
						Arrays.asList(YesNo.YES),
						true);

				FieldHelper.setVisibleWhen(
						getFieldGroup(),
						PathogenTestDto.DRUGS_RESISTANT_TO_VIBRIO_STRAIN,
						PathogenTestDto.VIBRIO_CHOLERAE_IDENTIFIED_IN_STOOLS,
						Arrays.asList(YesNo.YES),
						true);
			}

			if (disease == Disease.MEASLES) {
				List<PathogenTestType> measelesPathogenTests = PathogenTestType.getMeaslesTestTypes();
				Arrays.stream(PathogenTestType.values())
						.filter(pathogenTestType -> !measelesPathogenTests.contains(pathogenTestType))
						.forEach(pathogenTestType -> testTypeField.removeItem(pathogenTestType));
				virusDetectionGenotypeField.setVisible(true);
				labDateResultsSentDSD.setVisible(true);
				setVisible(true, PathogenTestDto.DATE_SURVEILLANCE_SENT_RESULTS_TO_DISTRICT);
			} else if (disease == Disease.CHOLERA) {
				List<PathogenTestType> choleraPathogenTests = PathogenTestType.getCholeraPathogenTests();
				Arrays.stream(PathogenTestType.values())
						.filter(pathogenTestType -> !choleraPathogenTests.contains(pathogenTestType))
						.forEach(pathogenTestType -> testTypeField.removeItem(pathogenTestType));
			}
			/*else if(disease == Disease.CSM) {
				List<FinalClassification> measlesClass = FinalClassification.measlesClass;
				FieldHelper.updateEnumData(finalClassificationField, measlesClass);}*/

			else if(disease == Disease.CSM) {
				List<PathogenTestType> csmPathogenTests = PathogenTestType.getCSMTestTypes();
				Arrays.stream(PathogenTestType.values())
						.filter(pathogenTestType -> !csmPathogenTests.contains(pathogenTestType))
						.forEach(pathogenTestType -> testTypeField.removeItem(pathogenTestType));
			} 	

			else {
				testTypeField.addItems(PathogenTestType.values());
			}

			if (Arrays.asList(Disease.MEASLES).contains(disease)) {
				finalClassificationField.setVisible(true);
				FieldHelper.updateEnumData(finalClassificationField, FinalClassification.DEFAULT);

			} else if (disease == Disease.YELLOW_FEVER) {
				finalClassificationField.setVisible(true);
				finalClassificationField.removeAllItems();
				FieldHelper.updateEnumData(finalClassificationField, FinalClassification.YF_CLASSIFICATION);

			} else if (disease == Disease.CHOLERA) {
				finalClassificationField.setVisible(true);
				FieldHelper.updateEnumData(finalClassificationField, FinalClassification.CHOLERA_CLASSIFICATION);
			} else {
				finalClassificationField.setVisible(false);
				virusDetectionGenotypeField.setVisible(false);
			}

			if (disease == Disease.NEW_INFLUENZA) {

				FieldHelper.updateItems(
						testTypeField,
						PathogenTestType.getILITestTypes(),
						FieldVisibilityCheckers.withDisease(disease),
						PathogenTestType.class);

			} else if (disease == Disease.MONKEYPOX) {
				List<PathogenTestType> testTypes = Arrays.stream(PathogenTestType.values())
						.filter(t -> t != PathogenTestType.PCR_RT_PCR)
						.collect(Collectors.toList());
				FieldHelper.updateItems(testTypeField, testTypes, FieldVisibilityCheckers.withDisease(disease), PathogenTestType.class);
			} else {
				FieldHelper.updateItems(
						testTypeField,
						Arrays.asList(PathogenTestType.values()),
						FieldVisibilityCheckers.withDisease(disease),
						PathogenTestType.class);
			}
		
		});

	/*	testTypeField.addValueChangeListener(e -> {
			PathogenTestType testType = (PathogenTestType) e.getProperty().getValue();
			if (testType == PathogenTestType.IGM_SERUM_ANTIBODY || testType == PathogenTestType.IGG_SERUM_ANTIBODY) {
				fourFoldIncrease.setVisible(true);
				fourFoldIncrease.setEnabled(caseSampleCount >= 2);
			} else {
				fourFoldIncrease.setVisible(false);
				fourFoldIncrease.setEnabled(false);
			}
		});*/

		lab.addValueChangeListener(event -> {
			if (event.getProperty().getValue() != null
					&& ((FacilityReferenceDto) event.getProperty().getValue()).getUuid().equals(FacilityDto.OTHER_FACILITY_UUID)) {
				labDetails.setVisible(true);
				labDetails.setRequired(isEditableAllowed(labDetails));
			} else {
				labDetails.setVisible(false);
				labDetails.setRequired(false);
				labDetails.clear();
			}
		});

		/*testTypeField.addValueChangeListener(e -> {
			PathogenTestType testType = (PathogenTestType) e.getProperty().getValue();
			if ((testType == PathogenTestType.PCR_RT_PCR && testResultField.getValue() == PathogenTestResultType.POSITIVE)
					|| testType == PathogenTestType.CQ_VALUE_DETECTION) {
				cqValueField.setVisible(true);
			} else {
				cqValueField.setVisible(false);
				cqValueField.clear();
			}
		});*/

		testTypeField.addValueChangeListener(e -> {
			PathogenTestType testType = (PathogenTestType) e.getProperty().getValue();
			setCqValueVisibility(cqValueField, testType, (PathogenTestResultType) testResultField.getValue());
		});

	/*	testResultField.addValueChangeListener(e -> {
			PathogenTestResultType testResult = (PathogenTestResultType) e.getProperty().getValue();
			if ((testTypeField.getValue() == PathogenTestType.PCR_RT_PCR && testResult == PathogenTestResultType.POSITIVE)
					|| testTypeField.getValue() == PathogenTestType.CQ_VALUE_DETECTION) {
				cqValueField.setVisible(true);
			} else {
				cqValueField.setVisible(false);
				cqValueField.clear();
			}
		});*/

		if (sample.getSamplePurpose() != SamplePurpose.INTERNAL) {
//			ComboBox lab = addField(PathogenTestDto.LAB, ComboBox.class);
			lab.addItems(FacadeProvider.getFacilityFacade().getAllActiveLaboratories(true));
//			TextField labDetails = addField(PathogenTestDto.LAB_DETAILS, TextField.class);
			labDetails.setVisible(false);

			lab.addValueChangeListener(event -> {
				if (event.getProperty().getValue() != null
						&& ((FacilityReferenceDto) event.getProperty().getValue()).getUuid().equals(FacilityDto.OTHER_LABORATORY_UUID)) {
					labDetails.setVisible(true);
					labDetails.setRequired(true);
				} else {
					labDetails.setVisible(false);
					labDetails.setRequired(false);
					labDetails.clear();
				}
			});

			setRequired(true, PathogenTestDto.LAB);
		}

		testResultField.addValueChangeListener(e -> {
			PathogenTestResultType testResult = (PathogenTestResultType) e.getProperty().getValue();
			setCqValueVisibility(cqValueField, (PathogenTestType) testTypeField.getValue(), testResult);
		});

		setRequired(true, PathogenTestDto.TEST_TYPE, PathogenTestDto.TESTED_DISEASE, PathogenTestDto.TEST_RESULT);

		DateField datelabResultsSentDistrict = addField(PathogenTestDto.DATE_LAB_RESULTS_SENT_DISTRICT, DateField.class);
		datelabResultsSentDistrict.setInvalidCommitted(false);
		DateField dateLabResultsSentClinician = addField(PathogenTestDto.DATE_LAB_RESULTS_SENT_CLINICIAN, DateField.class);
		dateLabResultsSentClinician.setInvalidCommitted(false);
		DateField dateDistrictReceivedLabResults = addField(PathogenTestDto.DATE_DISTRICT_RECEIVED_LAB_RESULTS, DateField.class);
		dateDistrictReceivedLabResults.setInvalidCommitted(false);

		datelabResultsSentDistrict.setVisible(false);
		dateLabResultsSentClinician.setVisible(false);
		dateDistrictReceivedLabResults.setVisible(false);

		// Step 1: Determine which diseases to show
		Collection<Disease> allowedDiseases;

		if (caseDisease == Disease.UNSPECIFIED_VHF) {
			allowedDiseases = Disease.AHF_DISEASES;
		}
		else if (caseDisease == Disease.IMMEDIATE_CASE_BASED_FORM_OTHER_CONDITIONS) {
			allowedDiseases = null;
			for (Disease disease1 : Disease.values()) {
				if (disease1.getName().equals(sample.getSuspectedDisease().getName())) {
					allowedDiseases = Collections.singleton(disease1);
					break;
				}
			}
		}
		else if (diseases != null) {
			allowedDiseases = diseases;
		}
		else {
			allowedDiseases = Arrays.asList(Disease.values());
		}

		// Step 2: Populate the field
		if (allowedDiseases != null) {
			diseaseField.removeAllItems();
			FieldHelper.updateEnumData(diseaseField, allowedDiseases);
		}

		// Step 3: Determine enabled state in one place
		diseaseField.setEnabled(!LOCKED_DISEASES.contains(caseDisease));

		if(caseDisease == Disease.CSM) {
			districtLaboratory = new Label(I18nProperties.getString(Strings.headingDistrictLaboratory));
			CssStyles.style(districtLaboratory, CssStyles.LABEL_BOLD, CssStyles.LABEL_SECONDARY, VSPACE_4);
			getContent().addComponent(districtLaboratory, DISTRICT_LABORATORY_HEADLINE_LOC);
			districtLaboratory.setVisible(false);

			regionalLaboratory = new Label(I18nProperties.getString(Strings.headingRegionalLaboratory));
			CssStyles.style(regionalLaboratory, CssStyles.LABEL_BOLD, CssStyles.LABEL_SECONDARY, VSPACE_4);
			getContent().addComponent(regionalLaboratory, REGIONAL_LABORATORY_HEADLINE_LOC);
			regionalLaboratory.setVisible(false);

			referenceLaboratory = new Label(I18nProperties.getString(Strings.headingReferenceLaboratory));
			CssStyles.style(referenceLaboratory, CssStyles.LABEL_BOLD, CssStyles.LABEL_SECONDARY, VSPACE_4);
			getContent().addComponent(referenceLaboratory, REFERENCE_LABORATORY_HEADLINE_LOC);
			referenceLaboratory.setVisible(false);

			ComboBox laboType = addField(PathogenTestDto.LABORATORY_TYPE, ComboBox.class);
			laboType.setRequired(true);
			//addField(PathogenTestDto.LABORATORY_NAME, TextField.class);

			// General fields
			createLabel(I18nProperties.getString(Strings.headingCytology), H3, CYTOLOGY_HEADING);
			addField(PathogenTestDto.LABORATORY_CYTOLOGY_LEUCOCYTES, TextField.class);
			addField(PathogenTestDto.LABORATORY_CYTOLOGY_PMN, TextField.class);
			addField(PathogenTestDto.LABORATORY_CYTOLOGY_LYMPH, TextField.class);
			laboratoryGram = addField(PathogenTestDto.LABORATORY_GRAM, NullableOptionGroup.class);
			laboratoryGramOther = addField(PathogenTestDto.LABORATORY_GRAM_OTHER, TextField.class);
			addField(PathogenTestDto.LABORATORY_RDT_PERFORMED, OptionGroup.class);
			addField(PathogenTestDto.LABORATORY_RDT_RESULTS, TextField.class);
			laboratoryGramOther.setVisible(false);

			laboratoryLatex = new ComboBox();
			for (LatexCulture latexCulture : LatexCulture.LATEX) {
				laboratoryLatex.addItem(latexCulture);
				laboratoryLatex.setItemCaption(latexCulture, latexCulture.toString());
			}
			addField(PathogenTestDto.LABORATORY_LATEX, laboratoryLatex);
			addField(PathogenTestDto.OTHER_TEST, TextArea.class);

			FieldHelper.setVisibleWhen(laboratoryGram, Arrays.asList(laboratoryGramOther), Arrays.asList(Gram.OTHER_PATHOGENS), true);

			// District Section
			addField(PathogenTestDto.DATE_SENT_REPORTING_HEALTH_FACILITY);
			regrefLabDate = addField(PathogenTestDto.DATE_SAMPLE_SENT_REGREF_LAB);

			// Regional Section
			laboratoryCulture = new ComboBox();
			for (LatexCulture latexCulture : LatexCulture.LAB_CULTURE) {
				laboratoryCulture.addItem(latexCulture);
				laboratoryCulture.setItemCaption(latexCulture, latexCulture.toString());
			}
			addField(PathogenTestDto.LABORATORY_CULTURE, laboratoryCulture);
			laboratoryCultureOther = addField(PathogenTestDto.LABORATORY_CULTURE_OTHER, TextField.class);
			laboratoryOtherTests = addField(PathogenTestDto.LABORATORY_OTHER_TESTS, TextField.class);
			laboratoryCeftriaxone = addField(PathogenTestDto.LABORATORY_CEFTRIAXONE, ComboBox.class);
			laboratoryPenicillinG = addField(PathogenTestDto.LABORATORY_PENICILLIN_G, ComboBox.class);
			laboratoryAmoxycillin = addField(PathogenTestDto.LABORATORY_AMOXYCILLIN, ComboBox.class);
			laboratoryOxacillin = addField(PathogenTestDto.LABORATORY_OXACILLIN, ComboBox.class);
			laboratoryAntibiogramOther = addField(PathogenTestDto.LABORATORY_ANTIBIOGRAM_OTHER, OptionGroup.class);
			refLabDate = addField(PathogenTestDto.DATE_SAMPLE_SENT_REF_LAB, DateField.class);

			// Reference Section
			laboratoryDatePcrPerformed = addField(PathogenTestDto.LABORATORY_DATE_PCR_PERFORMED, DateField.class);
			laboratoryPcrType = addField(PathogenTestDto.LABORATORY_PCR_TYPE, TextField.class);

			labPcrOptions = new ComboBox();
			for (LatexCulture latexCulture : LatexCulture.LAB_CULTURE) {
				labPcrOptions.addItem(latexCulture);
				labPcrOptions.setItemCaption(latexCulture, latexCulture.toString());
			}
			addField(PathogenTestDto.LABORATORY_PCR_OPTIONS, labPcrOptions);
			laboratorySerotype = addField(PathogenTestDto.LABORATORY_SEROTYPE, TextField.class);

			laboratoryObservations = addField(PathogenTestDto.LABORATORY_OBSERVATIONS, TextArea.class);
			laboratoryObservations.setRows(4);
			laboratoryObservations.setDescription(
					I18nProperties.getPrefixDescription(PathogenTestDto.I18N_PREFIX, PathogenTestDto.LABORATORY_OBSERVATIONS, "") + "\n"
							+ I18nProperties.getDescription(Descriptions.observation));

			labDateResultsSentDSD.setVisible(true);

			laboratoryFinalClassification = new OptionGroup();
			for (CaseClassification caseClassification : CaseClassification.CASE_CLASSIFY) {
				laboratoryFinalClassification.addItem(caseClassification);
				laboratoryFinalClassification.setItemCaption(caseClassification, caseClassification.toString());
			}
			addField(PathogenTestDto.LABORATORY_FINAL_CLASSIFICATION, laboratoryFinalClassification);
			laboratoryFinalResults = addField(PathogenTestDto.LABORATORY_FINAL_RESULTS, TextField.class);

			// Listener
			laboType.addValueChangeListener(e -> {
				LabType labType = (LabType) e.getProperty().getValue();

				// Hide all components initially
				hideAllComponents();

				// Show components based on the selected lab type
				switch (labType) {
					case DISTRICT_LAB:
						districtLaboratory.setVisible(true);
						showComponentsForDistrictLab();
						break;
					case REGIONAL_LAB:
						regionalLaboratory.setVisible(true);
						showComponentsForRegionalLab();
						break;
					case REFERENCE_LAB:
						referenceLaboratory.setVisible(true);
						showComponentsForReferenceLab();
						break;
					default:
						break;
				}
			});
			setVisible(false, PathogenTestDto.FOUR_FOLD_INCREASE_ANTIBODY_TITER, PathogenTestDto.SEROTYPE, PathogenTestDto.CQ_VALUE, PathogenTestDto.TEST_RESULT_TEXT);
		}

		if(caseDisease == Disease.IMMEDIATE_CASE_BASED_FORM_OTHER_CONDITIONS){
			sampleTestDateField.setVisible(false);
			addField(PathogenTestDto.LAB_LOCATION, TextField.class);

			datelabResultsSentDistrict.setVisible(true);
			dateLabResultsSentClinician.setVisible(true);
			dateDistrictReceivedLabResults.setVisible(true);

		}

		if(caseDisease == Disease.YELLOW_FEVER){
			datelabResultsSentDistrict.setVisible(true);
			dateDistrictReceivedLabResults.setVisible(true);
			virusDetectionGenotypeField.setVisible(true);

			List<FinalClassification> yellowFeverClass = FinalClassification.YF_CLASSIFICATION;
			FieldHelper.updateEnumData(finalClassificationField, yellowFeverClass);
			finalClassificationField.setCaption("Final Classification");

			List<PathogenTestType> ahfMeaselesPathogenTests = PathogenTestType.getMeaslesTestTypes();
			Arrays.stream(PathogenTestType.values())
					.filter(pathogenTestType -> !ahfMeaselesPathogenTests.contains(pathogenTestType))
					.forEach(pathogenTestType -> testTypeField.removeItem(pathogenTestType));
		}

		FieldHelper.setVisibleWhen(
				getFieldGroup(),
				PathogenTestDto.DATE_DISTRICT_RECEIVED_LAB_RESULTS,
				PathogenTestDto.TESTED_DISEASE,
				Arrays.asList(Disease.MEASLES),
				true);

		if(caseDisease == Disease.UNSPECIFIED_VHF){
			testTypeField.setVisible(false);
			testTypeField.setRequired(false);

			tickTestField = addField(PathogenTestDto.SAMPLE_TESTS, OptionGroup.class);
			CssStyles.style(tickTestField, CssStyles.OPTIONGROUP_CHECKBOXES_HORIZONTAL);
			tickTestField.setMultiSelect(true);

			tickTestField.addItems(
					Arrays.stream(PathogenTestType.getAHFTestTypes())
							.filter(c -> fieldVisibilityCheckers.isVisible(PathogenTestType.class, c.name()))
							.collect(Collectors.toList()));

			NullableOptionGroup sampleTestResultPCR = addField(PathogenTestDto.SAMPLE_TEST_RESULT_PCR, NullableOptionGroup.class);
			DateField sampleTestResultPCRDate = addField(PathogenTestDto.SAMPLE_TEST_RESULT_PCR_DATE, DateField.class);
			NullableOptionGroup sampleTestResultAntigen = addField(PathogenTestDto.SAMPLE_TEST_RESULT_ANTIGEN, NullableOptionGroup.class);
			DateField sampleTestResultAntigenDate = addField(PathogenTestDto.SAMPLE_TEST_RESULT_ANTIGEN_DATE, DateField.class);
			NullableOptionGroup sampleTestResultIGM = addField(PathogenTestDto.SAMPLE_TEST_RESULT_IGM, NullableOptionGroup.class);
			DateField sampleTestResultIGMDate = addField(PathogenTestDto.SAMPLE_TEST_RESULT_IGM_DATE, DateField.class);
			NullableOptionGroup sampleTestResultIGG = addField(PathogenTestDto.SAMPLE_TEST_RESULT_IGG, NullableOptionGroup.class);
			DateField sampleTestResultIGGDate = addField(PathogenTestDto.SAMPLE_TEST_RESULT_IGG_DATE, DateField.class);
			NullableOptionGroup sampleTestResultImmuno = addField(PathogenTestDto.SAMPLE_TEST_RESULT_IMMUNO, NullableOptionGroup.class);
			DateField sampleTestResultImmunoDate = addField(PathogenTestDto.SAMPLE_TEST_RESULT_IMMUNO_DATE, DateField.class);

			setVisible(false,
					PathogenTestDto.SAMPLE_TEST_RESULT_PCR, PathogenTestDto.SAMPLE_TEST_RESULT_PCR_DATE, PathogenTestDto.SAMPLE_TEST_RESULT_ANTIGEN, PathogenTestDto.SAMPLE_TEST_RESULT_ANTIGEN_DATE, PathogenTestDto.SAMPLE_TEST_RESULT_IGM, PathogenTestDto.SAMPLE_TEST_RESULT_IGM_DATE, PathogenTestDto.SAMPLE_TEST_RESULT_IGG, PathogenTestDto.SAMPLE_TEST_RESULT_IGG_DATE, PathogenTestDto.SAMPLE_TEST_RESULT_IMMUNO, PathogenTestDto.SAMPLE_TEST_RESULT_IMMUNO_DATE, PathogenTestDto.TEST_RESULT_TEXT);

			tickTestField.addValueChangeListener(event -> {
				Set<PathogenTestType> selectedTests = (Set<PathogenTestType>) event.getProperty().getValue();

				boolean isPCRSelected = selectedTests != null && selectedTests.contains(PathogenTestType.PCR);
				sampleTestResultPCR.setVisible(isPCRSelected);
				sampleTestResultPCRDate.setVisible(isPCRSelected);

				boolean isAntigenSelected = selectedTests != null && selectedTests.contains(PathogenTestType.ANTIGEN_DETECTION);
				sampleTestResultAntigen.setVisible(isAntigenSelected);
				sampleTestResultAntigenDate.setVisible(isAntigenSelected);

				boolean isIGMSelected = selectedTests != null && selectedTests.contains(PathogenTestType.IGM_SERUM_ANTIBODY);
				sampleTestResultIGM.setVisible(isIGMSelected);
				sampleTestResultIGMDate.setVisible(isIGMSelected);

				boolean isIGGSelected = selectedTests != null && selectedTests.contains(PathogenTestType.IGG_SERUM_ANTIBODY);
				sampleTestResultIGG.setVisible(isIGGSelected);
				sampleTestResultIGGDate.setVisible(isIGGSelected);

				boolean isImmunoSelected = selectedTests != null && selectedTests.contains(PathogenTestType.IMMUNO);
				sampleTestResultImmuno.setVisible(isImmunoSelected);
				sampleTestResultImmunoDate.setVisible(isImmunoSelected);

			});

		}
		if (caseDisease == Disease.NEW_INFLUENZA) {
			applyNewInfluenzaUI();
		}

		if (caseDisease == Disease.MONKEYPOX){
			sampleTestDateField.setRequired(true);
		}

	}

	private void applyNewInfluenzaUI() {

		sampleTestDateField.setRequired(true);

		testResultField.addValueChangeListener(e -> {
			PathogenTestResultType testResult =
					(PathogenTestResultType) e.getProperty().getValue();

			updateVariantVisibility(testResult);
		});

		FieldHelper.setVisibleWhen(testResultVariant, Arrays.asList(variantOther), Arrays.asList(PathogenTestResultVariant.OTHER), true);
		testResultField.removeItem(PathogenTestResultType.PENDING);

		secondTestedDisease.setVisible(true);
		secondTestedDisease.setEnabled(false);
		thirdPathogenTested.setVisible(true);
		thirdPathogenTested.setEnabled(false);
		testResultForThirdPathogen.setVisible(true);
		TestResultForSecondDisease.setVisible(true);

		removeTestResultTypes(TestResultForSecondDisease, PathogenTestResultType.PENDING, PathogenTestResultType.NOT_DONE);
		removeTestResultTypes(testResultForThirdPathogen, PathogenTestResultType.PENDING, PathogenTestResultType.NOT_DONE);

		testResultForThirdPathogen.addValueChangeListener(e -> {
			PathogenTestResultType testResultThird =
					(PathogenTestResultType) e.getProperty().getValue();

			updateThirdPathogenVisibility(testResultThird);
		});

	}

	private void updateVariantVisibility(PathogenTestResultType testResult) {
		if (caseDisease != Disease.NEW_INFLUENZA) return;
		if (testResult == PathogenTestResultType.POSITIVE) {
			testResultVariant.setVisible(true);
		} else {
			testResultVariant.setVisible(false);
			testResultVariant.clear();
		}
	}

	private void updateThirdPathogenVisibility(PathogenTestResultType result) {
		if (caseDisease != Disease.NEW_INFLUENZA) return;
		if (result == PathogenTestResultType.POSITIVE) {
			positiveSubtypes.setVisible(true);
		} else {
			positiveSubtypes.setVisible(false);
			positiveSubtypes.clear();
		}
	}


	private static final Set<Disease> LOCKED_DISEASES = EnumSet.of(
			Disease.CSM,
			Disease.NEW_INFLUENZA,
			Disease.YELLOW_FEVER
	);

	// Method to hide all components initially
	private void hideAllComponents() {
		districtLaboratory.setVisible(false);
		regionalLaboratory.setVisible(false);
		referenceLaboratory.setVisible(false);

		laboratoryObservations.setVisible(false);
		laboratoryDatePcrPerformed.setVisible(false);
		laboratoryPcrType.setVisible(false);
		labPcrOptions.setVisible(false);
		laboratorySerotype.setVisible(false);
		laboratoryFinalClassification.setVisible(false);
		laboratoryFinalResults.setVisible(false);
		laboratoryAntibiogramOther.setVisible(false);
		laboratoryCulture.setVisible(false);
		laboratoryCultureOther.setVisible(false);
		laboratoryOtherTests.setVisible(false);
		refLabDate.setVisible(false);
		regrefLabDate.setVisible(false);
		labDateResultsSentDSD.setVisible(false);

		setVisible(false, PathogenTestDto.LABORATORY_CEFTRIAXONE, PathogenTestDto.LABORATORY_AMOXYCILLIN, PathogenTestDto.LABORATORY_PENICILLIN_G, PathogenTestDto.LABORATORY_OXACILLIN);

	}

	// Method to show components for district lab
	private void showComponentsForDistrictLab() {
		setVisible(true, PathogenTestDto.OTHER_TEST, PathogenTestDto.DATE_SENT_REPORTING_HEALTH_FACILITY);
		regrefLabDate.setVisible(true);
	}

	// Method to show components for regional lab
	private void showComponentsForRegionalLab() {
		laboratoryCulture.setVisible(true);
		laboratoryCultureOther.setVisible(true);
		laboratoryOtherTests.setVisible(true);
		laboratoryCeftriaxone.setVisible(true);
		laboratoryPenicillinG.setVisible(true);
		laboratoryAmoxycillin.setVisible(true);
		laboratoryOxacillin.setVisible(true);
		laboratoryAntibiogramOther.setVisible(true);
		refLabDate.setVisible(true);
	}

	// Method to show components for reference lab
	private void showComponentsForReferenceLab() {
		laboratoryCulture.setVisible(true);
		laboratoryCultureOther.setVisible(true);
		laboratoryOtherTests.setVisible(true);
		laboratoryCeftriaxone.setVisible(true);
		laboratoryPenicillinG.setVisible(true);
		laboratoryAmoxycillin.setVisible(true);
		laboratoryOxacillin.setVisible(true);
		laboratoryAntibiogramOther.setVisible(true);
		laboratoryDatePcrPerformed.setVisible(true);
		laboratoryPcrType.setVisible(true);
		labPcrOptions.setVisible(true);
		laboratorySerotype.setVisible(true);
		laboratoryFinalResults.setVisible(true);
		laboratoryObservations.setVisible(true);
		labDateResultsSentDSD.setVisible(true);
	}

	private void updateDrugSusceptibilityFieldSpecifications(PathogenTestType testType, Disease disease) {
		if (disease != null) { // Drug susceptibility is applicable only diseass not for environment
			if ((FacadeProvider.getConfigFacade().isConfiguredCountry(CountryHelper.COUNTRY_CODE_LUXEMBOURG))) {
				boolean wasReadOnly = testResultField.isReadOnly();

				if (disease == Disease.TUBERCULOSIS && testType != null) {
					if (Arrays.asList(PathogenTestType.BEIJINGGENOTYPING, PathogenTestType.MIRU_PATTERN_CODE, PathogenTestType.ANTIBIOTIC_SUSCEPTIBILITY).contains(testType)) {
						if (wasReadOnly) {
							testResultField.setReadOnly(false);
						}
						testResultField.setValue(PathogenTestResultType.NOT_APPLICABLE);
						if (wasReadOnly) {
							testResultField.setReadOnly(true);
						}
					} else if (testType == PathogenTestType.SPOLIGOTYPING) {
						if (wasReadOnly) {
							testResultField.setReadOnly(false);
						}
						testResultField.setValue(PathogenTestResultType.POSITIVE);
						if (wasReadOnly) {
							testResultField.setReadOnly(true);
						}
					} else if (wasReadOnly) {
						// Field was read-only but no longer meets conditions for auto-set values
						testResultField.setReadOnly(false);
						testResultField.setValue(null);
					}
				} else if (wasReadOnly) {
					// Disease is not TB or testType is null, but field was read-only
					testResultField.setReadOnly(false);
					testResultField.setValue(null);
				}

				drugSusceptibilityField.updateFieldsVisibility(disease, testType);
			} else {
				if (disease != Disease.TUBERCULOSIS && (DiseaseHelper.checkDiseaseIsInvasiveBacterialDiseases(disease) && testType == PathogenTestType.ANTIBIOTIC_SUSCEPTIBILITY)) { // for non lux tb no drug susceptibility
					drugSusceptibilityField.updateFieldsVisibility(disease, testType);
					drugSusceptibilityField.setVisible(true);
				} else {
					if (drugSusceptibilityField != null) {
						drugSusceptibilityField.setVisible(false);
						drugSusceptibilityField.updateFieldsVisibility(disease, testType);
					}
				}
			}
		}

	}

	private Date getSampleDate() {
		if (sample != null) {
			return sample.getSampleDateTime();
		}
		if (sampleForm != null) {
			return (Date) sampleForm.getField(SampleDto.SAMPLE_DATE_TIME).getValue();
		}
		if (environmentSample != null) {
			return environmentSample.getSampleDateTime();
		}
		return null;
	}

	private SamplePurpose getSamplePurpose() {
		if (sample != null) {
			return sample.getSamplePurpose();
		}
		if (sampleForm != null) {
			return (SamplePurpose) sampleForm.getField(SampleDto.SAMPLE_PURPOSE).getValue();
		}
		return null;
	}

	@Override
	protected String createHtmlLayout() {
		return HTML_LAYOUT;
	}

	@Override
	public void setHeading(String heading) {
		pathogenTestHeadingLabel.setValue(heading);
	}

	@Override
	public void setValue(PathogenTestDto newFieldValue) throws ReadOnlyException, Converter.ConversionException {
		super.setValue(newFieldValue);
		pcrTestSpecification.setValue(newFieldValue.getPcrTestSpecification());
		testTypeTextField.setValue(newFieldValue.getTestTypeText());
		typingIdField.setValue(newFieldValue.getTypingId());

		if (caseDisease == Disease.NEW_INFLUENZA) {

			if (secondTestedDisease.getValue() == null) {
				secondTestedDisease.setValue(Disease.CORONAVIRUS);
			}

			if (thirdPathogenTested.getValue() == null) {
				thirdPathogenTested.setValue("HRSV");
			}

			updateVariantVisibility((PathogenTestResultType) testResultField.getValue());
			updateThirdPathogenVisibility((PathogenTestResultType) testResultForThirdPathogen.getValue());
		}

	}

	public void setValue(PathogenTestDto newFieldValue, Disease disease) throws ReadOnlyException, Converter.ConversionException {
		super.setValue(newFieldValue);
		pcrTestSpecification.setValue(newFieldValue.getPcrTestSpecification());
		testTypeTextField.setValue(newFieldValue.getTestTypeText());
		typingIdField.setValue(newFieldValue.getTypingId());
		diseaseField.setValue(disease);
	}

	private void addEnvironmentSampleFields() {

		pathogenTestHeadingLabel = new Label();
		pathogenTestHeadingLabel.addStyleName(H3);
		getContent().addComponent(pathogenTestHeadingLabel, PATHOGEN_TEST_HEADING_LOC);

		addDateField(PathogenTestDto.REPORT_DATE, DateField.class, 0);
		addField(PathogenTestDto.VIA_LIMS);
		addField(PathogenTestDto.EXTERNAL_ID);
		addField(PathogenTestDto.EXTERNAL_ORDER_ID);
		testTypeField = addField(PathogenTestDto.TEST_TYPE, ComboBox.class);
		testTypeField.setItemCaptionMode(ItemCaptionMode.ID_TOSTRING);
		testTypeField.setImmediate(true);
		TextField seroTypingMethodText = addField(PathogenTestDto.SERO_TYPING_METHOD_TEXT);
		seroTypingMethodText.setVisible(false);
		pcrTestSpecification = addField(PathogenTestDto.PCR_TEST_SPECIFICATION, ComboBox.class);
		testTypeTextField = addField(PathogenTestDto.TEST_TYPE_TEXT, TextField.class);
		FieldHelper.addSoftRequiredStyle(testTypeTextField);
		DateTimeField testDateField = addField(PathogenTestDto.TEST_DATE_TIME, DateTimeField.class);
		testDateField.addValidator(
			new DateComparisonValidator(
				testDateField,
				this::getSampleDate,
				false,
				false,
				I18nProperties.getValidationError(
					Validations.afterDateWithDate,
					testDateField.getCaption(),
					I18nProperties.getPrefixCaption(SampleDto.I18N_PREFIX, SampleDto.SAMPLE_DATE_TIME),
					DateFormatHelper.formatDate(getSampleDate()))));
		ComboBox lab = addInfrastructureField(PathogenTestDto.LAB);
		lab.addItems(FacadeProvider.getFacilityFacade().getAllActiveLaboratories(true));
		TextField labDetails = addField(PathogenTestDto.LAB_DETAILS, TextField.class);
		labDetails.setVisible(false);
		typingIdField = addField(PathogenTestDto.TYPING_ID, TextField.class);
		typingIdField.setVisible(false);

		// Tested Desease or Tested Pathogen, depending on sample type
		diseaseField = addDiseaseField(PathogenTestDto.TESTED_DISEASE, true, create, false);
		addField(PathogenTestDto.TESTED_DISEASE_DETAILS, TextField.class);
		ComboBox diseaseVariantField = addCustomizableEnumField(PathogenTestDto.TESTED_DISEASE_VARIANT);
		diseaseVariantField.setNullSelectionAllowed(true);
		TextField diseaseVariantDetailsField = addField(PathogenTestDto.TESTED_DISEASE_VARIANT_DETAILS, TextField.class);
		diseaseVariantDetailsField.setVisible(false);

		ComboBox testedPathogenField = addCustomizableEnumField(PathogenTestDto.TESTED_PATHOGEN);
		TextField testedPathogenDetailsField = addField(PathogenTestDto.TESTED_PATHOGEN_DETAILS, TextField.class);
		testedPathogenDetailsField.setVisible(false);
		FieldHelper.updateItems(testedPathogenField, FacadeProvider.getCustomizableEnumFacade().getEnumValues(CustomizableEnumType.PATHOGEN, null));
		testedPathogenField.addValueChangeListener(e -> {
			Pathogen pathogen = (Pathogen) e.getProperty().getValue();
			if (pathogen != null && pathogen.isHasDetails()) {
				testedPathogenDetailsField.setVisible(true);
			} else {
				testedPathogenDetailsField.clear();
				testedPathogenDetailsField.setVisible(false);
			}
		});

		if (environmentSample == null) {
			diseaseField.setVisible(true);
			diseaseField.setRequired(true);

			testedPathogenField.setVisible(false);
			testedPathogenField.setRequired(false);
		} else {
			diseaseField.setVisible(false);
			diseaseField.setRequired(false);

			testedPathogenField.setVisible(true);
			testedPathogenField.setRequired(true);
		}

		testResultField = addField(PathogenTestDto.TEST_RESULT, ComboBox.class);
		testResultField.removeItem(PathogenTestResultType.NOT_DONE);

		if (!FacadeProvider.getConfigFacade().isConfiguredCountry(CountryHelper.COUNTRY_CODE_LUXEMBOURG)) {
			testResultField.removeItem(PathogenTestResultType.NOT_APPLICABLE);
		}
		TextField seroTypeTF = addField(PathogenTestDto.SEROTYPE, TextField.class);

		NullableOptionGroup rifampicinResistantField = addField(PathogenTestDto.RIFAMPICIN_RESISTANT, NullableOptionGroup.class);
		rifampicinResistantField.setVisible(false);

		NullableOptionGroup isoniazidResistantField = addField(PathogenTestDto.ISONIAZID_RESISTANT, NullableOptionGroup.class);
		isoniazidResistantField.setVisible(false);

		ComboBox testScaleField = addField(PathogenTestDto.TEST_SCALE, ComboBox.class);
		testScaleField.setVisible(false);

		ComboBox strainCallStatusField = addField(PathogenTestDto.STRAIN_CALL_STATUS, ComboBox.class);
		strainCallStatusField.setItemCaptionMode(ItemCaptionMode.ID_TOSTRING);
		strainCallStatusField.setVisible(false);

		ComboBox specieField = addField(PathogenTestDto.SPECIE, ComboBox.class);
		specieField.setVisible(false);

		TextField patternProfileField = addField(PathogenTestDto.PATTERN_PROFILE, TextField.class);
		patternProfileField.setVisible(false);

			drugSusceptibilityField = (DrugSusceptibilityForm) addField(
					PathogenTestDto.DRUG_SUSCEPTIBILITY,
					new DrugSusceptibilityForm(
							FieldVisibilityCheckers.withCountry(FacadeProvider.getConfigFacade().getCountryLocale()),
							UiFieldAccessCheckers.getDefault(true, FacadeProvider.getConfigFacade().getCountryLocale())));
			drugSusceptibilityField.setCaption(null);
			drugSusceptibilityField.setVisible(false);

		if (FacadeProvider.getConfigFacade().isConfiguredCountry(CountryHelper.COUNTRY_CODE_LUXEMBOURG)) {
			//tuberculosis-pcr test specification
			Map<Object, List<Object>> tuberculosisPcrDependencies = new HashMap<>() {

				{
					put(PathogenTestDto.TESTED_DISEASE, Arrays.asList(Disease.TUBERCULOSIS));
					put(PathogenTestDto.TEST_TYPE, Arrays.asList(PathogenTestType.PCR_RT_PCR));
					put(PathogenTestDto.TEST_RESULT, Arrays.asList(PathogenTestResultType.POSITIVE));
				}
			};
			FieldHelper.setVisibleWhen(getFieldGroup(), PathogenTestDto.RIFAMPICIN_RESISTANT, tuberculosisPcrDependencies, true);
			//FieldHelper.setRequiredWhen(getFieldGroup(), PathogenTestDto.RIFAMPICIN_RESISTANT, tuberculosisPcrDependencies);
			FieldHelper.setVisibleWhen(getFieldGroup(), PathogenTestDto.ISONIAZID_RESISTANT, tuberculosisPcrDependencies, true);
			//FieldHelper.setRequiredWhen(getFieldGroup(), PathogenTestDto.ISONIAZID_RESISTANT, tuberculosisPcrDependencies);

			//tuberculosis-microscopy test specification
			Map<Object, List<Object>> tuberculosisMicroscopyDependencies = new HashMap<>() {

				{
					put(PathogenTestDto.TESTED_DISEASE, Arrays.asList(Disease.TUBERCULOSIS));
					put(PathogenTestDto.TEST_TYPE, Arrays.asList(PathogenTestType.MICROSCOPY));
				}
			};
			FieldHelper.setVisibleWhen(getFieldGroup(), PathogenTestDto.TEST_SCALE, tuberculosisMicroscopyDependencies, true);
			//FieldHelper.setRequiredWhen(getFieldGroup(), PathogenTestDto.TEST_SCALE, tuberculosisMicroscopyDependencies);

			//tuberculosis-beijinggenotyping test specification
			Map<Object, List<Object>> tuberculosisBeijingDependencies = new HashMap<>() {

				{
					put(PathogenTestDto.TESTED_DISEASE, Arrays.asList(Disease.TUBERCULOSIS));
					put(PathogenTestDto.TEST_TYPE, Arrays.asList(PathogenTestType.BEIJINGGENOTYPING));
				}
			};
			FieldHelper.setVisibleWhen(getFieldGroup(), PathogenTestDto.STRAIN_CALL_STATUS, tuberculosisBeijingDependencies, true);
			//FieldHelper.setRequiredWhen(getFieldGroup(), PathogenTestDto.STRAIN_CALL_STATUS, tuberculosisBeijingDependencies);

			//tuberculosis-spoligotyping test specification
			Map<Object, List<Object>> tuberculosisSpoligotypingDependencies = new HashMap<>() {

				{
					put(PathogenTestDto.TESTED_DISEASE, Arrays.asList(Disease.TUBERCULOSIS));
					put(PathogenTestDto.TEST_TYPE, Arrays.asList(PathogenTestType.SPOLIGOTYPING));
					put(PathogenTestDto.TEST_RESULT, Arrays.asList(PathogenTestResultType.POSITIVE));
				}
			};
			FieldHelper.setVisibleWhen(getFieldGroup(), PathogenTestDto.SPECIE, tuberculosisSpoligotypingDependencies, true);
			//FieldHelper.setRequiredWhen(getFieldGroup(), PathogenTestDto.SPECIE, tuberculosisSpoligotypingDependencies);

			//tuberculosis-miru-code test specification
			Map<Object, List<Object>> tuberculosisMiruCodeDependencies = new HashMap<>() {

				{
					put(PathogenTestDto.TESTED_DISEASE, Arrays.asList(Disease.TUBERCULOSIS));
					put(PathogenTestDto.TEST_TYPE, Arrays.asList(PathogenTestType.MIRU_PATTERN_CODE));
				}
			};
			FieldHelper.setVisibleWhen(getFieldGroup(), PathogenTestDto.PATTERN_PROFILE, tuberculosisMiruCodeDependencies, true);
			//FieldHelper.setRequiredWhen(getFieldGroup(), PathogenTestDto.PATTERN_PROFILE, tuberculosisMiruCodeDependencies);

			//tuberculosis-antibiotic test specification
			Map<Object, List<Object>> tuberculosisAntibioticDependencies = new HashMap<>() {

				{
					put(PathogenTestDto.TESTED_DISEASE, Arrays.asList(Disease.TUBERCULOSIS, Disease.INVASIVE_MENINGOCOCCAL_INFECTION, Disease.INVASIVE_PNEUMOCOCCAL_INFECTION));
					put(PathogenTestDto.TEST_TYPE, Arrays.asList(PathogenTestType.ANTIBIOTIC_SUSCEPTIBILITY));
				}
			};
			FieldHelper.setVisibleWhen(getFieldGroup(), PathogenTestDto.DRUG_SUSCEPTIBILITY, tuberculosisAntibioticDependencies, true);

			//test result - read only
			Map<Object, List<Object>> tuberculosisTestResultReadOnlyDependencies = new HashMap<>() {

				{
					put(PathogenTestDto.TESTED_DISEASE, Arrays.asList(Disease.TUBERCULOSIS, Disease.INVASIVE_MENINGOCOCCAL_INFECTION, Disease.INVASIVE_PNEUMOCOCCAL_INFECTION));
					put(
						PathogenTestDto.TEST_TYPE,
						Arrays.asList(
							PathogenTestType.BEIJINGGENOTYPING,
							PathogenTestType.SPOLIGOTYPING,
							PathogenTestType.MIRU_PATTERN_CODE,
							PathogenTestType.ANTIBIOTIC_SUSCEPTIBILITY));
				}
			};
			FieldHelper.setReadOnlyWhen(getFieldGroup(), PathogenTestDto.TEST_RESULT, tuberculosisTestResultReadOnlyDependencies, true, false);
		} else if (!FacadeProvider.getConfigFacade().isConfiguredCountry(CountryHelper.COUNTRY_CODE_LUXEMBOURG)
		&& DiseaseHelper.checkDiseaseIsInvasiveBacterialDiseases(disease)) {
			//invasive-antibiotic test specification
			Map<Object, List<Object>> invasiveAntibioticDependencies = new HashMap<>() {
				{
					put(PathogenTestDto.TESTED_DISEASE, Arrays.asList(Disease.INVASIVE_MENINGOCOCCAL_INFECTION, Disease.INVASIVE_PNEUMOCOCCAL_INFECTION));
					put(PathogenTestDto.TEST_TYPE, Arrays.asList(PathogenTestType.ANTIBIOTIC_SUSCEPTIBILITY));
				}
			};
			FieldHelper.setVisibleWhen(getFieldGroup(), PathogenTestDto.DRUG_SUSCEPTIBILITY, invasiveAntibioticDependencies, true);
		}

		seroTypeTF.setVisible(false);
		ComboBox seroTypeMetCB = addField(PathogenTestDto.SEROTYPING_METHOD, ComboBox.class);
		seroTypeMetCB.setVisible(false);
		ComboBox seroGrpSepcCB = addField(PathogenTestDto.SERO_GROUP_SPECIFICATION, ComboBox.class);
		seroGrpSepcCB.setVisible(false);
		TextField seroGrpSpecTxt = addField(PathogenTestDto.SERO_GROUP_SPECIFICATION_TEXT, TextField.class);
		TextField cqValueField = addField(FieldConfiguration.withConversionError(PathogenTestDto.CQ_VALUE, Validations.onlyNumbersAllowed));
		if (!FacadeProvider.getConfigFacade().isConfiguredCountry(CountryHelper.COUNTRY_CODE_LUXEMBOURG)) {
			cqValueField.setVisible(false);
		}

		addFields(
			FieldConfiguration.withConversionError(PathogenTestDto.CT_VALUE_E, Validations.onlyNumbersAllowed),
			FieldConfiguration.withConversionError(PathogenTestDto.CT_VALUE_N, Validations.onlyNumbersAllowed),
			FieldConfiguration.withConversionError(PathogenTestDto.CT_VALUE_RDRP, Validations.onlyNumbersAllowed),
			FieldConfiguration.withConversionError(PathogenTestDto.CT_VALUE_S, Validations.onlyNumbersAllowed),
			FieldConfiguration.withConversionError(PathogenTestDto.CT_VALUE_ORF_1, Validations.onlyNumbersAllowed),
			FieldConfiguration.withConversionError(PathogenTestDto.CT_VALUE_RDRP_S, Validations.onlyNumbersAllowed));

		setVisibleClear(
			false,
			PathogenTestDto.CQ_VALUE,
			PathogenTestDto.CT_VALUE_E,
			PathogenTestDto.CT_VALUE_N,
			PathogenTestDto.CT_VALUE_RDRP,
			PathogenTestDto.CT_VALUE_S,
			PathogenTestDto.CT_VALUE_ORF_1,
			PathogenTestDto.CT_VALUE_RDRP_S);
		NullableOptionGroup testResultVerifiedField = addField(PathogenTestDto.TEST_RESULT_VERIFIED, NullableOptionGroup.class);
		testResultVerifiedField.setRequired(true);
		addField(PathogenTestDto.PRELIMINARY).addStyleName(CssStyles.VSPACE_4);
		CheckBox fourFoldIncrease = addField(PathogenTestDto.FOUR_FOLD_INCREASE_ANTIBODY_TITER, CheckBox.class);
		CssStyles.style(fourFoldIncrease, VSPACE_3, VSPACE_TOP_4);
		fourFoldIncrease.setVisible(false);
		fourFoldIncrease.setEnabled(false);

		addField(PathogenTestDto.TEST_RESULT_TEXT, TextArea.class).setRows(6);

		addFields(PathogenTestDto.PRESCRIBER_PHYSICIAN_CODE, PathogenTestDto.PRESCRIBER_FIRST_NAME, PathogenTestDto.PRESCRIBER_LAST_NAME);
		TextField proscriberPhoneField = addField(PathogenTestDto.PRESCRIBER_PHONE_NUMBER, TextField.class);
		proscriberPhoneField.addValidator(
			new PhoneNumberValidator(I18nProperties.getValidationError(Validations.validPhoneNumber, proscriberPhoneField.getCaption())));

		addFields(PathogenTestDto.PRESCRIBER_ADDRESS, PathogenTestDto.PRESCRIBER_POSTAL_CODE, PathogenTestDto.PRESCRIBER_CITY);
		ComboBox prescriberCountrField = addInfrastructureField(PathogenTestDto.PRESCRIBER_COUNTRY);
		FieldHelper.updateItems(prescriberCountrField, FacadeProvider.getCountryFacade().getAllActiveAsReference());

		addField(PathogenTestDto.DELETION_REASON);
		addField(PathogenTestDto.OTHER_DELETION_REASON, TextArea.class).setRows(3);
		setVisible(false, PathogenTestDto.DELETION_REASON, PathogenTestDto.OTHER_DELETION_REASON);

		initializeAccessAndAllowedAccesses();
		initializeVisibilitiesAndAllowedVisibilities();

		pcrTestSpecification.setVisible(false);

		if (isVisibleAllowed(PathogenTestDto.PRESCRIBER_PHYSICIAN_CODE)) {
			Label prescriberHeadingLabel = new Label(I18nProperties.getCaption(Captions.PathogenTest_prescriber));
			prescriberHeadingLabel.addStyleName(H3);
			getContent().addComponent(prescriberHeadingLabel, PRESCRIBER_HEADING_LOC);
		}

		Map<Object, List<Object>> pcrTestSpecificationVisibilityDependencies = new HashMap<>() {

			{
				put(PathogenTestDto.TESTED_DISEASE, Arrays.asList(Disease.CORONAVIRUS));
				put(PathogenTestDto.TEST_TYPE, Arrays.asList(PathogenTestType.PCR_RT_PCR));
			}
		};
		FieldHelper.setVisibleWhen(getFieldGroup(), PathogenTestDto.PCR_TEST_SPECIFICATION, pcrTestSpecificationVisibilityDependencies, true);
		FieldHelper.setVisibleWhen(
			getFieldGroup(),
			PathogenTestDto.TEST_TYPE_TEXT,
			PathogenTestDto.TEST_TYPE,
			Arrays.asList(PathogenTestType.PCR_RT_PCR, PathogenTestType.OTHER),
			true);
		FieldHelper.setVisibleWhen(
			getFieldGroup(),
			PathogenTestDto.TESTED_DISEASE_DETAILS,
			PathogenTestDto.TESTED_DISEASE,
			Arrays.asList(Disease.OTHER),
			true);
		FieldHelper.setVisibleWhen(
			getFieldGroup(),
			PathogenTestDto.TYPING_ID,
			PathogenTestDto.TEST_TYPE,
			Arrays.asList(PathogenTestType.PCR_RT_PCR, PathogenTestType.DNA_MICROARRAY, PathogenTestType.SEQUENCING),
			true);

		Map<Object, List<Object>> serotypeVisibilityDependencies = new HashMap<Object, List<Object>>() {

			private static final long serialVersionUID = 1967952323596082247L;

			{
				put(PathogenTestDto.TESTED_DISEASE, Arrays.asList(Disease.CSM));
				put(PathogenTestDto.TEST_RESULT, Arrays.asList(PathogenTestResultType.POSITIVE));
			}
		};
		FieldHelper.setVisibleWhen(getFieldGroup(), PathogenTestDto.SEROTYPE, serotypeVisibilityDependencies, true);
		FieldHelper.setVisibleWhen(
			getFieldGroup(),
			PathogenTestDto.SERO_TYPING_METHOD_TEXT,
			PathogenTestDto.SEROTYPING_METHOD,
			SerotypingMethod.OTHER,
			true);
		FieldHelper.setVisibleWhen(
			getFieldGroup(),
			PathogenTestDto.SERO_GROUP_SPECIFICATION_TEXT,
			PathogenTestDto.SERO_GROUP_SPECIFICATION,
			SeroGroupSpecification.OTHER,
			true);

		Consumer<Disease> updateDiseaseVariantField = disease -> {
			List<DiseaseVariant> diseaseVariants =
				FacadeProvider.getCustomizableEnumFacade().getEnumValues(CustomizableEnumType.DISEASE_VARIANT, disease);
			FieldHelper.updateItems(diseaseVariantField, diseaseVariants);
			diseaseVariantField.setVisible(
				disease != null && isVisibleAllowed(PathogenTestDto.TESTED_DISEASE_VARIANT) && CollectionUtils.isNotEmpty(diseaseVariants));
		};

		updateDiseaseVariantField.accept((Disease) diseaseField.getValue());

		diseaseField.addValueChangeListener((ValueChangeListener) valueChangeEvent -> {
			Disease latestDisease = (Disease) valueChangeEvent.getProperty().getValue();
			// If the disease changed, test type field should be updated with its respective test types
			if (latestDisease != disease) {
				testTypeField.clear();
			}
			disease = latestDisease;
			updateDiseaseVariantField.accept(disease);

			FieldHelper.updateItems(
				testTypeField,
				Arrays.asList(PathogenTestType.values()),
				FieldVisibilityCheckers.withDisease(disease),
				PathogenTestType.class);

			if (FacadeProvider.getConfigFacade().isConfiguredCountry(CountryHelper.COUNTRY_CODE_LUXEMBOURG)) {
				FieldHelper.updateItems(
					strainCallStatusField,
					Arrays.asList(PathogenStrainCallStatus.values()),
					FieldVisibilityCheckers.withDisease(disease),
					PathogenStrainCallStatus.class);

				updateDrugSusceptibilityFieldSpecifications((PathogenTestType) testTypeField.getValue(), disease);
			}
		});
		diseaseVariantField.addValueChangeListener(e -> {
			DiseaseVariant diseaseVariant = (DiseaseVariant) e.getProperty().getValue();
			diseaseVariantDetailsField.setVisible(diseaseVariant != null && diseaseVariant.matchPropertyValue(DiseaseVariant.HAS_DETAILS, true));
		});

		testTypeField.addValueChangeListener(e -> {
			PathogenTestType testType = (PathogenTestType) e.getProperty().getValue();
			if (testType != null) {
				if (testType == PathogenTestType.IGM_SERUM_ANTIBODY || testType == PathogenTestType.IGG_SERUM_ANTIBODY) {
					fourFoldIncrease.setVisible(true);
					fourFoldIncrease.setEnabled(caseSampleCount >= 2);
				} else {
					fourFoldIncrease.setVisible(false);
					fourFoldIncrease.setEnabled(false);
				}
				// If disease is IMI or IPI and test type is serogrouping, then test result is set to positive and not editable
				if (seroGrpTests.contains(testType)) {
					testResultField.setValue(PathogenTestResultType.POSITIVE);
				} else {
					testResultField.clear();
				}

				updateDrugSusceptibilityFieldSpecifications(testType, (Disease) diseaseField.getValue());

				seroTypeMetCB.setVisible(disease == Disease.INVASIVE_PNEUMOCOCCAL_INFECTION && PathogenTestType.SEROGROUPING.equals(testType));
				seroTypeTF.setVisible(disease == Disease.INVASIVE_PNEUMOCOCCAL_INFECTION && seroGrpTests.contains(testType));
				seroGrpSepcCB.setVisible(disease == Disease.INVASIVE_MENINGOCOCCAL_INFECTION && seroGrpTests.contains(testType));
				// for enabling the test result, finding configured country and disease
				boolean isLuxTbAntiSus = FacadeProvider.getConfigFacade().isConfiguredCountry(CountryHelper.COUNTRY_CODE_LUXEMBOURG)
						&& Disease.TUBERCULOSIS.equals((Disease) diseaseField.getValue()) && PathogenTestType.ANTIBIOTIC_SUSCEPTIBILITY.equals(testType);
				if(isLuxTbAntiSus){
					seroGrpTests = new ArrayList<>(seroGrpTests);
					seroGrpTests.add(testType);
				}
				// for all serogrouping tests and isLuxTbAntiSus the test result field should be disabled
				testResultField.setEnabled(!seroGrpTests.contains(testType));
				setVisibleClear(
					PathogenTestType.PCR_RT_PCR == testType,
					PathogenTestDto.CQ_VALUE,
					PathogenTestDto.CT_VALUE_E,
					PathogenTestDto.CT_VALUE_N,
					PathogenTestDto.CT_VALUE_RDRP,
					PathogenTestDto.CT_VALUE_S,
					PathogenTestDto.CT_VALUE_ORF_1,
					PathogenTestDto.CT_VALUE_RDRP_S);
				// If the disease is IMI or IPI and the test type is antibiotic susceptibility,
				// then a test result is set to positive and disabled
				if (DiseaseHelper.checkDiseaseIsInvasiveBacterialDiseases((Disease) diseaseField.getValue()) && testType == PathogenTestType.ANTIBIOTIC_SUSCEPTIBILITY) {
					testResultField.setValue(PathogenTestResultType.POSITIVE);
					testResultField.setEnabled(false);
				}

			} else {
				setVisibleClear(
					testTypeField.getValue() != null,
					PathogenTestDto.SEROTYPE,
					PathogenTestDto.SEROTYPING_METHOD,
					PathogenTestDto.SERO_GROUP_SPECIFICATION);
				testResultField.clear();
				testResultField.setEnabled(true);
			}

				// If disease is IMI or IPI and test type is antibiotic susceptibility, then test result is set to positive
				if ((diseaseField.getValue() == Disease.INVASIVE_PNEUMOCOCCAL_INFECTION || diseaseField.getValue() == Disease.INVASIVE_MENINGOCOCCAL_INFECTION)
				&& testType == PathogenTestType.ANTIBIOTIC_SUSCEPTIBILITY) {
					testResultField.setValue(PathogenTestResultType.POSITIVE);
				}
		});
		lab.addValueChangeListener(event -> {
			if (event.getProperty().getValue() != null
				&& ((FacilityReferenceDto) event.getProperty().getValue()).getUuid().equals(FacilityDto.OTHER_FACILITY_UUID)) {
				labDetails.setVisible(true);
				labDetails.setRequired(isEditableAllowed(labDetails));
			} else {
				labDetails.setVisible(false);
				labDetails.setRequired(false);
				labDetails.clear();
			}
		});

		testTypeField.addValueChangeListener(e -> {
			PathogenTestType testType = (PathogenTestType) e.getProperty().getValue();
			setCqValueVisibility(cqValueField, testType, (PathogenTestResultType) testResultField.getValue());
		});

		testResultField.addValueChangeListener(e -> {
			PathogenTestResultType testResult = (PathogenTestResultType) e.getProperty().getValue();
			setCqValueVisibility(cqValueField, (PathogenTestType) testTypeField.getValue(), testResult);
		});

		if (SamplePurpose.INTERNAL.equals(getSamplePurpose())) { // this only works for already saved samples
			setRequired(true, PathogenTestDto.LAB);
		}
		setRequired(true, PathogenTestDto.TEST_TYPE, PathogenTestDto.TEST_RESULT);
	}

	private Disease getDiseaseFromCase(String caseUuid) {
		CaseDataDto caseDataDto = FacadeProvider.getCaseFacade().getCaseDataByUuid(caseUuid);
		if (caseDataDto != null) {
			return caseDataDto.getDisease();
		}
		return null;
	}

	private Disease getDiseaseFromContact(String contactUuid) {
		ContactDto contactDto = FacadeProvider.getContactFacade().getByUuid(contactUuid);
		if (contactDto != null) {
			return contactDto.getDisease();
		}
		return null;
	}

	private Disease getDiseaseFromEvent(String eventUuid) {
		EventDto eventDto = FacadeProvider.getEventFacade().getByUuid(eventUuid);
		if (eventDto != null) {
			return eventDto.getDisease();
		}
		return null;
	}

	private Label createLabel(String text, String h4, String location) {
		final Label label = new Label(text);
		label.setId(text);
		label.addStyleName(h4);
		getContent().addComponent(label, location);
		return label;
	}

	private void removeTestResultTypes(ComboBox comboBox, PathogenTestResultType... typesToRemove) {
		for (PathogenTestResultType type : typesToRemove) {
			comboBox.removeItem(type);
		}
	}

}
