/*
 * SORMAS® - Surveillance Outbreak Response Management & Analysis System
 * Copyright © 2016-2021 Helmholtz-Zentrum für Infektionsforschung GmbH (HZI)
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

package de.symeda.sormas.ui.symptoms;

import static de.symeda.sormas.api.symptoms.SymptomsDto.*;
import static de.symeda.sormas.ui.utils.CssStyles.H3;
import static de.symeda.sormas.ui.utils.CssStyles.VSPACE_3;
import static de.symeda.sormas.ui.utils.CssStyles.*;
import static de.symeda.sormas.ui.utils.LayoutUtil.*;

import java.lang.reflect.Member;
import java.util.*;

import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.vaadin.v7.ui.*;
import de.symeda.sormas.api.caze.CaseOutcome;

import com.google.common.collect.ImmutableList;
import com.vaadin.server.ErrorMessage;
import com.vaadin.server.ThemeResource;
import com.vaadin.shared.ui.ContentMode;
import com.vaadin.shared.ui.ErrorLevel;
import com.vaadin.shared.ui.MarginInfo;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.Component;
import com.vaadin.ui.CustomLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Image;
import com.vaadin.ui.Label;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.themes.ValoTheme;
import com.vaadin.v7.data.fieldgroup.FieldGroup;
import com.vaadin.v7.data.util.converter.Converter.ConversionException;
import com.vaadin.v7.data.util.converter.StringToFloatConverter;
import com.vaadin.v7.ui.AbstractField;
import com.vaadin.v7.ui.AbstractSelect;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.DateField;
import com.vaadin.v7.ui.Field;
import com.vaadin.v7.ui.OptionGroup;
import com.vaadin.v7.ui.TextField;


import de.symeda.sormas.api.CountryHelper;
import de.symeda.sormas.api.Disease;
import de.symeda.sormas.api.FacadeProvider;
import de.symeda.sormas.api.caze.CaseDataDto;
import de.symeda.sormas.api.caze.PlagueType;
import de.symeda.sormas.api.hospitalization.HospitalizationDto;
import de.symeda.sormas.api.hospitalization.SymptomsList;
import de.symeda.sormas.api.i18n.Captions;
import de.symeda.sormas.api.i18n.Descriptions;
import de.symeda.sormas.api.i18n.I18nProperties;
import de.symeda.sormas.api.i18n.Strings;
import de.symeda.sormas.api.i18n.Validations;
import de.symeda.sormas.api.person.ApproximateAgeType;
import de.symeda.sormas.api.person.PersonDto;
import de.symeda.sormas.api.riskfactor.RiskFactorDto;
import de.symeda.sormas.api.sample.IpSampleTestType;
import de.symeda.sormas.api.sample.PathogenTestType;

import de.symeda.sormas.api.symptoms.ClinicalPresentationStatus;

import de.symeda.sormas.api.symptoms.CongenitalHeartDiseaseType;
import de.symeda.sormas.api.symptoms.DiagnosisType;
import de.symeda.sormas.api.symptoms.InfectionSite;
import de.symeda.sormas.api.symptoms.SymptomState;
import de.symeda.sormas.api.symptoms.SymptomsContext;
import de.symeda.sormas.api.symptoms.SymptomsDto;
import de.symeda.sormas.api.symptoms.SymptomsHelper;
import de.symeda.sormas.api.utils.*;
import de.symeda.sormas.api.symptoms.*;
import de.symeda.sormas.api.utils.DateComparator;
import de.symeda.sormas.api.utils.InjectionSite;
import de.symeda.sormas.api.utils.SymptomGroup;
import de.symeda.sormas.api.utils.SymptomGrouping;
import de.symeda.sormas.api.utils.YesNoUnknown;
import de.symeda.sormas.api.utils.fieldaccess.UiFieldAccessCheckers;
import de.symeda.sormas.api.utils.fieldvisibility.FieldVisibilityCheckers;
import de.symeda.sormas.api.visit.VisitStatus;
import de.symeda.sormas.ui.clinicalcourse.HealthConditionsForm;
import de.symeda.sormas.ui.utils.*;
import de.symeda.sormas.ui.ControllerProvider;
import de.symeda.sormas.ui.caze.CaseSymptomSideViewComponent;
import de.symeda.sormas.ui.hospitalization.HospitalizationView;
import de.symeda.sormas.ui.utils.AbstractEditForm;
import de.symeda.sormas.ui.utils.ButtonHelper;
import de.symeda.sormas.ui.utils.CssStyles;
import de.symeda.sormas.ui.utils.DateComparisonValidator;
import de.symeda.sormas.ui.utils.FieldHelper;
import de.symeda.sormas.ui.utils.NullableOptionGroup;
import de.symeda.sormas.ui.utils.OutbreakFieldVisibilityChecker;
import de.symeda.sormas.ui.utils.ViewMode;

public class SymptomsForm extends AbstractEditForm<SymptomsDto> {

    private static final long serialVersionUID = 1L;

	private static final String LOCALISATION_HEADING_LOC = "localisationHeadingLoc";
	private static final String CLINICAL_MEASUREMENTS_HEADING_LOC = "clinicalMeasurementsHeadingLoc";
	private static final String FOOD_HISTORY_HEADING_LOC = "foodHistoryHeadingLoc";
	private static final String CLINICAL_HISTORY_HEADING_LOC = "clinicalHistoryHeadingLoc";
	private static final String SIGNS_AND_SYMPTOMS_HEADING_LOC = "signsAndSymptomsHeadingLoc";
	private static final String GENERAL_SIGNS_AND_SYMPTOMS_HEADING_LOC = "generalSignsAndSymptomsHeadingLoc";
	private static final String RESPIRATORY_SIGNS_AND_SYMPTOMS_HEADING_LOC = "respiratorySignsAndSymptomsHeadingLoc";
	private static final String CARDIOVASCULAR_SIGNS_AND_SYMPTOMS_HEADING_LOC = "cardiovascularSignsAndSymptomsHeadingLoc";
	private static final String GASTROINTESTINAL_SIGNS_AND_SYMPTOMS_HEADING_LOC = "gastrointestinalSignsAndSymptomsHeadingLoc";
	private static final String URINARY_SIGNS_AND_SYMPTOMS_HEADING_LOC = "urinarySignsAndSymptomsHeadingLoc";
	private static final String NERVOUS_SYSTEM_SIGNS_AND_SYMPTOMS_HEADING_LOC = "nervousSystemSignsAndSymptomsHeadingLoc";
	private static final String RASH_AND_SYMPTOMS_HEADING_LOC = "rashAndSymptomsHeadingLoc";
	private static final String RASH_CHARACTERISTICS_AND_SYMPTOMS_HEADING_LOC = "rashCharacteristicsAndSymptomsHeadingLoc";
	private static final String RASH_TYPE_AND_SYMPTOMS_HEADING_LOC = "rashTypeAndSymptomsHeadingLoc";
	private static final String SKIN_SIGNS_AND_SYMPTOMS_HEADING_LOC = "skinSignsAndSymptomsHeadingLoc";
	private static final String OTHER_SIGNS_AND_SYMPTOMS_HEADING_LOC = "otherSignsAndSymptomsHeadingLoc";
	private static final String BUTTONS_LOC = "buttonsLoc";
	private static final String LESIONS_LOCATIONS_LOC = "lesionsLocationsLoc";
	private static final String MONKEYPOX_LESIONS_IMG1 = "monkeypoxLesionsImg1";
	private static final String MONKEYPOX_LESIONS_IMG2 = "monkeypoxLesionsImg2";
	private static final String MONKEYPOX_LESIONS_IMG3 = "monkeypoxLesionsImg3";
	private static final String MONKEYPOX_LESIONS_IMG4 = "monkeypoxLesionsImg4";
	private static final String SYMPTOMS_HINT_LOC = "symptomsHintLoc";
	private static final String COMPLICATIONS_HEADING = "complicationsHeading";
	private static final String MPOX_SYMPTOMS_HEADING_LOC = " symptomsHeading";
	private static final String MPOX_RASH_HEADING_LOC = " mpozRash";
	private static final String PLACE_DEATH_HEADING_LOC = " placeDeathsHeading";
    private static Map<String, List<String>> symptomGroupMap = new HashMap<>();
	private static final String PATIENT_STATUS = "patientStatusLoc";
	private static final String CLINICAL_PRESENTATION_HEADING = "clinicalPresentationHeading";
	private static final String TUBERCULOSIS_ONSET_DATE_LOC = "tuberculosisOnsetDateLoc";
	private static final String TUBERCULOSIS_CLINICAL_PRESENTATION_DETAILS_LOC = "tuberculosisClinicalPresentationDetailsLoc";

	private static final List<String> YES_NO_UNKNOWN_SYMPTOM_FIELD_IDS = Collections
		.unmodifiableList(Arrays.asList(PARENT_TIME_OFF_WORK, JAUNDICE_WITHIN_24_HOURS_OF_BIRTH, DATE_OF_ONSET_KNOWN, OTHER_NEUROLOGICAL_SYMPTOMS));
	private static final List<String> COMBO_BOX_FIELDS = Collections.unmodifiableList(Arrays.asList(CLINICAL_MANIFESTATION));

	public static final String SKIN_RASH_ONSET_DATE_LAYOUT = fluidRowLocs(6, "LBL_SKIN_RASH_ONSET_DATE", 1, "", 5, SKIN_RASH_ONSET_DATE);
	private static final List<Disease> CLINICAL_SIGNS_AND_SYMPTOMS_HIDE_DISEASES = Arrays.asList(
		Disease.MALARIA,
		Disease.INVASIVE_MENINGOCOCCAL_INFECTION,
		Disease.INVASIVE_PNEUMOCOCCAL_INFECTION,
		Disease.PERTUSSIS,
		Disease.SHIGELLOSIS);
	final boolean isLuxDengue;
	final boolean isParasiticInfectiousDiseases;
	final boolean isFoodborneGastrointestinal;

    //@formatter:off
	private static final String HTML_LAYOUT =
			loc(LOCALISATION_HEADING_LOC) +
					fluidRowLocs(DIAGNOSIS, MAJOR_SITE, MINOR_SITE) +
					fluidRowLocs("", OTHER_MAJOR_SITE_DETAILS, OTHER_MINOR_SITE_DETAILS) +
					loc(CLINICAL_MEASUREMENTS_HEADING_LOC) +
					fluidRowLocs(6, FEVER_BODY_TEMP_GREATER) +

					fluidRowLocs(TEMPERATURE, TEMPERATURE_SOURCE) +
					fluidRowLocs(BLOOD_PRESSURE_SYSTOLIC, BLOOD_PRESSURE_DIASTOLIC, HEART_RATE, RESPIRATORY_RATE) +
					fluidRowLocs(GLASGOW_COMA_SCALE, WEIGHT, HEIGHT, MID_UPPER_ARM_CIRCUMFERENCE) +
					loc(SIGNS_AND_SYMPTOMS_HEADING_LOC) +
					fluidRowCss(VSPACE_3,
							//XXX #1620 fluidColumnLoc?
							fluidColumn(8, 0, loc(SYMPTOMS_HINT_LOC))) +
					loc(MPOX_SYMPTOMS_HEADING_LOC) +
					fluidRowLocs(SymptomsDto.SYMPTOMS_SELECTED)+
					fluidRowLocs(6,SymptomsDto.SYMPTOMS_SELECTED_OTHER)+
					loc(MPOX_RASH_HEADING_LOC) +
					fluidRowLocs(6, DATE_OF_ONSET_RASH)+
					fluidRowLocs(RASH_SYMPTOMS)+
					fluidRowLocs(6, RASH_SYMPTOMS_OTHER_AREAS)+
					fluidRowLocs(ARE_LESIONS_IN_SAME_STATE)+
					fluidRowLocs(ARE_LESIONS_SAME_SIZE)+
					fluidRowLocs(ARE_LESIONS_DEEP)+
					fluidRowLocs(ARE_ULCERS_AMONG_LESIONS)+
					fluidRowLocs(6, TYPE_OF_RASH)+
					fluidRowLocs(PATIENT_HAVE_FEVER, DATE_OF_ONSET) +
					fluidRowLocs(BUTTONS_LOC)+

					createSymptomGroupLayout(SymptomGroup.GENERAL, GENERAL_SIGNS_AND_SYMPTOMS_HEADING_LOC) +
					fluidRowLocs(FEVER_ONSET_PARALYSIS, PROGRESSIVE_PARALYSIS) +
					fluidRowLocs(PROGRESSIVE_FLACID_ACUTE, ASSYMETRIC) +
					fluidRowLocs(6,SITE_OF_PARALYSIS) +
					fluidRowLocs(6,PARALYSED_LIMB_SENSITIVE_TO_PAIN) +
					fluidRowLocs(6,INJECTION_SITE_BEFORE_ONSET_PARALYSIS) +
					fluidRowLocs(6,DATE_ONSET_PARALYSIS) +

					fluidRowLocs(6,ALTERED_CONSCIOUSNESS) +
					fluidRowLocs(6,CONFUSED_DISORIENTED) +
					fluidRowLocs(6,HEMORRHAGIC_SYNDROME) +
					fluidRowLocs(HYPERGLYCEMIA, HYPOGLYCEMIA) +
					fluidRowLocs(6,MENINGEAL_SIGNS) +
					fluidRowLocs(6,SEIZURES) +
					fluidRowLocs(6,SEPSIS) +
					fluidRowLocs(6,SHOCK) +
					fluidRowLocs(AGE_AT_DEATH_DAYS, AGE_AT_ONSET_DAYS) +
					fluidRowLocs(6,OTHER_COMPLICATIONS) +
					fluidRowLocs(6,OTHER_COMPLICATIONS_TEXT) +
					createSymptomGroupLayout(SymptomGroup.RESPIRATORY, RESPIRATORY_SIGNS_AND_SYMPTOMS_HEADING_LOC) +
//					createSymptomGroupLayout(SymptomGroup.CARDIOVASCULAR, CARDIOVASCULAR_SIGNS_AND_SYMPTOMS_HEADING_LOC) +
					createSymptomGroupLayout(SymptomGroup.GASTROINTESTINAL, GASTROINTESTINAL_SIGNS_AND_SYMPTOMS_HEADING_LOC) +
//					createSymptomGroupLayout(SymptomGroup.URINARY, URINARY_SIGNS_AND_SYMPTOMS_HEADING_LOC) +
//					createSymptomGroupLayout(SymptomGroup.NERVOUS_SYSTEM, NERVOUS_SYSTEM_SIGNS_AND_SYMPTOMS_HEADING_LOC) +
					//createSymptomGroupLayout(SymptomGroup.RASH, RASH_AND_SYMPTOMS_HEADING_LOC) +
					//createSymptomGroupLayout(SymptomGroup.RASH_CHARACTERISTICS, RASH_CHARACTERISTICS_AND_SYMPTOMS_HEADING_LOC) +
					//createSymptomGroupLayout(SymptomGroup.RASH_TYPE, RASH_TYPE_AND_SYMPTOMS_HEADING_LOC) +
//					createSymptomGroupLayout(SymptomGroup.SKIN, SKIN_SIGNS_AND_SYMPTOMS_HEADING_LOC) +
					createSymptomGroupLayout(SymptomGroup.OTHER, OTHER_SIGNS_AND_SYMPTOMS_HEADING_LOC) +
					loc(HEALTH_CONDITIONS_HEADINGS_LOC) +
					fluidRow(
							fluidColumn(6, 0, locs(
									TUBERCULOSIS, ASPLENIA, HEPATITIS, DIABETES, IMMUNODEFICIENCY_OTHER_THAN_HIV,
									IMMUNODEFICIENCY_INCLUDING_HIV, HIV, HIV_ART, CONGENITAL_SYPHILIS, DOWN_SYNDROME,
									CHRONIC_LIVER_DISEASE, MALIGNANCY_CHEMOTHERAPY, LUNG_DISEASE, STROKE, CANCER)),
							fluidColumn(6, 0, locs(
									CHRONIC_HEART_FAILURE, CHRONIC_PULMONARY_DISEASE, CHRONIC_KIDNEY_DISEASE,
									CHRONIC_NEUROLOGIC_CONDITION, CARDIOVASCULAR_DISEASE_INCLUDING_HYPERTENSION,
									OBESITY, CURRENT_SMOKER, FORMER_SMOKER, ASTHMA, SICKLE_CELL_DISEASE))
					) +
					loc(OTHER_CONDITIONS) +
					fluidRowLocs(PREGNANT, TRIMESTER, POSTPARTUM) +
					fluidRowLocs(FEVER_ONSET_PARALYSIS, PROGRESSIVE_PARALYSIS) +
					fluidRowLocs(DATE_ONSET_PARALYSIS, PROGRESSIVE_FLACID_ACUTE, ASSYMETRIC) +
					fluidRowLocs(6,SITE_OF_PARALYSIS) +
					fluidRowLocs(PARALYSED_LIMB_SENSITIVE_TO_PAIN, INJECTION_SITE_BEFORE_ONSET_PARALYSIS) +
					fluidRowLocs(INJECTION_SITE) +
					fluidRowLocs(6, PATIENT_ILL_LOCATION) +
					fluidRowLocs(6, SYMPTOMS_COMMENTS) +
					fluidRowLocs(6, ONSET_SYMPTOM) +
					fluidRowLocs(6, ONSET_DATE) +
					fluidRowLocsCss(FIRST_WORM_THIS_YEAR, FIRST_SIGN_OR_SYMPTOMS_BEFORE_WORM_OTHERS, NUMBER_OF_WORMS, DATE_FIRST_WORM_EMERGENCE) +
					//loc(CLINICAL_HISTORY_HEADING_LOC) +
					fluidRowLocs(OUTCOME, OUTCOME_OTHER)+
                    fluidRowLocs(OUTCOME_DATE, "")+
					loc(PLACE_DEATH_HEADING_LOC) +
					fluidRowLocs(6, OUTCOME_PLACE_COMM_VILLAGE)+
					fluidRowLocs(6, HOSPITAL_NAME_SERVICE)+
					fluidRowLocs(6, PLACE_OF_FUNERAL_NAME_VILLAGE)+
					fluidRowLocs(SYMPTOMS_ONGOING, DURATION_HOURS, YES_NAME_OF_HEALTH_FACILITY)+
					fluidRowLocs(PROVISONAL_DIAGNOSIS)+
					fluidRowLocs(6, TRUEAFP)+
										loc(CLINICAL_PRESENTATION_HEADING) +
					fluidRowLocs(DATE_OF_ONSET_KNOWN, TUBERCULOSIS_ONSET_DATE_LOC, "") +
					fluidRowLocs(CLINICAL_PRESENTATION_STATUS, TUBERCULOSIS_CLINICAL_PRESENTATION_DETAILS_LOC) +
					fluidRowLocs(ASYMPTOMATIC, HEMORRHAGIC_RASH, ARTHRITIS, MENINGITIS) +
					fluidRowLocs(SEPTICAEMIA, OTHER_CLINICAL_PRESENTATION, OTHER_CLINICAL_PRESENTATION_TEXT) +
					fluidRowLocsCss(VSPACE_3, SYMPTOM_CURRENT_STATUS, DURATION_OF_SYMPTOMS) +
					fluidRow(fluidColumn(6, 0, loc("LAYOUT_SKIN_RASH_ONSET_DATE"))) +
					loc(COMPLICATIONS_HEADING) +
					fluidRowLocs(OVERNIGHT_STAY_REQUIRED, REOCCURRENCE) +
					fluidRowLocs(PARENT_TIME_OFF_WORK, TIME_OFF_WORK_DAYS) +
					fluidRowLocs(CLAMMY_SKIN, COLD_SKIN, ENCEPHALITIS) +
					fluidRowLocs(GUILLAIN_BARRE_SYNDROME, LETHARGY, CONFUSION) +
					fluidRowLocs(PERSISTENT_VOMITING, RESTLESSNESS, ACUTE_BLEEDING) +
					fluidRowLocs(SEVERE_ORGAN_IMPAIRMENT, PLASMA_LEAKAGE_SIGN, POLYDIPSIA) +
					fluidRowLocs(SYNDROMIC_FLU, ANEMIA, ALTERED_LEVEL_OF_CONSCIOUSNESS) +
					fluidRowLocs(SEVERE_ANEMIA, ACUTE_KIDNEY_FAILURE, METABOLIC_ACIDOSIS) +
					fluidRowLocs(DISSEMINATED_INTRA_VASCULAR_COAGULATION, CEREBRAL_MALARIA, SCANT_HEMORRHAGE) +
					fluidRowLocs(FATAL_RISK, TENESMUS, BLOODY_DIARRHEA) +
					fluidRowLocs(HAEMOLYTIC_UREMIC_SYNDROME, OTHER_NEUROLOGICAL_SYMPTOMS, OTHER_NEUROLOGICAL_SYMPTOMS_TEXT) +
					fluidRowLocs(OFFSET_DATE, CLINICAL_MANIFESTATION, CLINICAL_MANIFESTATION_TEXT) +
					loc(FOOD_HISTORY_HEADING_LOC);

			private static final String CHOLERA_LAYOUT =
				loc(SIGNS_AND_SYMPTOMS_HEADING_LOC)
				+ fluidRowLocs(5, DIARRHOEA, 5, VOMITING)
				+ fluidRowLocs(5, DEHYDRATION, 5, ABDOMINAL_PAIN)
				+ fluidRowLocs(5, ABDOMINAL_CRAMPS, 5, FEVER)
				+ fluidRowLocs(5, HEADACHES, 5, FATIGUE)
				+ fluidRowLocsCss(VSPACE_3, ONSET_SYMPTOM, ONSET_DATE)
				+ fluidRowLocs(6,OUTCOME);


	//@formatter:on
	public static final String MEASLES_LAYOUT =
			fluidRowLocs(4, FEVER, 4, GENERALIZED_RASH ) +
			fluidRowLocs(4, COUGH, 4, RUNNY_NOSE) +
			fluidRowLocs(4, RED_EYES, 4, SWOLLEN_LYMPH_NODES_BEHIND_EARS) +
			fluidRowLocs(4, JOINT_PAIN, 4, LESIONS_ONSET_DATE) +
			fluidRowLocs(6,OTHER_COMPLICATIONS) +
			fluidRowLocs(6,OTHER_COMPLICATIONS_TEXT) +
//			fluidRowLocsCss(VSPACE_3) +
//			fluidRowLocsCss(VSPACE_3, ONSET_SYMPTOM, ONSET_DATE) +
			fluidRowLocs(6,OUTCOME);


	public static final String GUINEA_WORM_LAYOUT =
			loc(SIGNS_AND_SYMPTOMS_HEADING_LOC) +
			fluidRowLocs(FIRST_SIGN_OR_SYMPTOMS_BEFORE_WORM, FIRST_SIGN_OR_SYMPTOMS_BEFORE_WORM_OTHERS) +
			fluidRowLocs(6, EMERGENCE_OF_GUINEA_WORM) +
			fluidRowLocs(6, NUMBER_OF_WORMS) +
			fluidRowLocs(6, FIRST_WORM_THIS_YEAR) +
			fluidRowLocs(6, DATE_FIRST_WORM_EMERGENCE) +
			fluidRowLocs(6, CASE_DETECTED_BEFORE_WORM_EMERGENCE);

	public static final String NNT_LAYOUT = loc(SIGNS_AND_SYMPTOMS_HEADING_LOC) +
			fluidRowLocs(SEIZURES, OTHER_COMPLICATIONS) +
			fluidRowLocs(6, BABY_DIED, 6, OTHER_COMPLICATIONS_TEXT) +
			fluidRowLocs(AGE_AT_DEATH_DAYS, AGE_AT_ONSET_DAYS) +
			fluidRowLocs(BABY_NORMAL_AT_BIRTH, NORMAL_CRY_AND_SUCK) +
			fluidRowLocs(STOPPED_SUCKING_AFTER_TWO_DAYS, BACKACHE) +
			fluidRowLocs("", STIFFNESS) +
			locsCss(VSPACE_3) +
			fluidRowLocs(SYMPTOMS_COMMENTS) +
			fluidRowLocsCss( ONSET_SYMPTOM, ONSET_DATE) +
			fluidRowLocs(6, OUTCOME);

	public static final String AFP_LAYOUT = fluidRowLocs(FEVER_ONSET_PARALYSIS, PROGRESSIVE_PARALYSIS) +
			fluidRowLocs(PROGRESSIVE_FLACID_ACUTE, ASSYMETRIC, DATE_ONSET_PARALYSIS) +
			fluidRowLocs(6,SITE_OF_PARALYSIS) +
			fluidRowLocs(PARALYSED_LIMB_SENSITIVE_TO_PAIN, INJECTION_SITE_BEFORE_ONSET_PARALYSIS) +
			fluidRowLocs(INJECTION_SITE) +
			fluidRowLocs(PROVISONAL_DIAGNOSIS)+
			fluidRowLocs(6, TRUEAFP);

	public static final String MPOX_LAYOUT = loc(MPOX_SYMPTOMS_HEADING_LOC) +
			fluidRowLocs(SymptomsDto.SYMPTOMS_SELECTED)+
			fluidRowLocs(6,SymptomsDto.SYMPTOMS_SELECTED_OTHER)+
			loc(MPOX_RASH_HEADING_LOC) +
			fluidRowLocs(ONSET_DATE, DATE_OF_ONSET_RASH)+
			fluidRowLocs(RASH_SYMPTOMS)+
			fluidRowLocs(6, RASH_SYMPTOMS_OTHER_AREAS)+
			fluidRowLocs(ARE_LESIONS_IN_SAME_STATE)+
			fluidRowLocs(ARE_LESIONS_SAME_SIZE)+
			fluidRowLocs(ARE_LESIONS_DEEP)+
			fluidRowLocs(ARE_ULCERS_AMONG_LESIONS)+
			fluidRowLocs(6, TYPE_OF_RASH) +
			loc(PATIENT_STATUS) +
			fluidRowLocs(6, OUTCOME) +
			fluidRowLocs(DATE_OF_DEATH, PLACE_OF_DEATH);

    private static String createSymptomGroupLayout(SymptomGroup symptomGroup, String loc) {

        final Predicate<java.lang.reflect.Field> groupSymptoms =
                field -> field.isAnnotationPresent(SymptomGrouping.class) && field.getAnnotation(SymptomGrouping.class).value() == symptomGroup;
        final List<String> symptomLocations = Arrays.stream(SymptomsDto.class.getDeclaredFields())
                .filter(groupSymptoms)
                .map(Member::getName)
                .sorted(Comparator.comparing(fieldName -> I18nProperties.getPrefixCaption(I18N_PREFIX, fieldName)))
                .collect(Collectors.toList());

        if (symptomGroup == SymptomGroup.SKIN) {
            symptomLocations.add(symptomLocations.indexOf(LESIONS_RESEMBLE_IMG1) + 1, MONKEYPOX_LESIONS_IMG1);
            symptomLocations.add(symptomLocations.indexOf(LESIONS_RESEMBLE_IMG2) + 1, MONKEYPOX_LESIONS_IMG2);
            symptomLocations.add(symptomLocations.indexOf(LESIONS_RESEMBLE_IMG3) + 1, MONKEYPOX_LESIONS_IMG3);
            symptomLocations.add(symptomLocations.indexOf(LESIONS_RESEMBLE_IMG4) + 1, MONKEYPOX_LESIONS_IMG4);
        }

        symptomGroupMap.put(loc, symptomLocations);

        return loc(loc)
                + fluidRow(
                fluidColumn(6, -1, locsCss(VSPACE_3, new ArrayList<>(symptomLocations.subList(0, symptomLocations.size() / 2)))),
                fluidColumn(
                        6,
                        0,
                        locsCss(VSPACE_3, new ArrayList<>(symptomLocations.subList(symptomLocations.size() / 2, symptomLocations.size())))));
    }

	private final CaseDataDto caze;
	private final Disease disease;
	private final PersonDto person;
	private final SymptomsContext symptomsContext;
	private final ViewMode viewMode;

	private transient List<String> unconditionalSymptomFieldIds;
	private List<String> conditionalBleedingSymptomFieldIds;
	private List<String> lesionsFieldIds;
	private List<String> lesionsTypeIds;
	private List<String> lesionsLocationFieldIds;
	private List<String> monkeypoxImageFieldIds;
	private Button clearAllButton;
	private Button setEmptyToNoButton;
	OptionGroup tickSymptomField;
	OptionGroup tickRashCharacteristicsField;
	NullableOptionGroup patientHaveFever;
	DateField dateOfOnset;
	public ComboBox outcome;
	private boolean isListenerAction = false;
	private CaseSymptomSideViewComponent caseSymptomSideViewComponent;

    public SymptomsForm(
            CaseDataDto caze,
            Disease disease,
            PersonDto person,
            SymptomsContext symptomsContext,
            ViewMode viewMode,
            UiFieldAccessCheckers fieldAccessCheckers) {

		// TODO add user right parameter
		super(
			SymptomsDto.class,
			I18N_PREFIX,
			false,
			FieldVisibilityCheckers.withDisease(disease)
				.andWithCountry(FacadeProvider.getConfigFacade().getCountryLocale())
				.add(new OutbreakFieldVisibilityChecker(viewMode)),
			fieldAccessCheckers,
				disease);

        this.caze = caze;
        this.disease = disease;
        this.person = person;
        this.symptomsContext = symptomsContext;
        this.viewMode = viewMode;
        if (disease == null || symptomsContext == null) {
            throw new IllegalArgumentException("disease and symptoms context cannot be null");
        }
        if (symptomsContext == SymptomsContext.CASE && caze == null) {
            throw new IllegalArgumentException("case cannot be null when symptoms context is case");
        }
		isLuxDengue = FacadeProvider.getConfigFacade().isConfiguredCountry(CountryHelper.COUNTRY_CODE_LUXEMBOURG) && disease == Disease.DENGUE;
		isParasiticInfectiousDiseases = ImmutableList.of(Disease.GIARDIASIS, Disease.CRYPTOSPORIDIOSIS).contains(disease);
		isFoodborneGastrointestinal = disease == Disease.SALMONELLOSIS;
        addFields();
        hideValidationUntilNextCommit();
    }

    @Override
    protected void addFields() {
        if (disease == null || symptomsContext == null) {
            // workaround to stop initialization until disease is set
            return;
        }

		HealthConditionsForm healthConditionsForm = addField(HEALTH_CONDITIONS, HealthConditionsForm.class);
		healthConditionsForm.setCaption("");
		healthConditionsForm.setVisible(false);

		addField(TRIMESTER, NullableOptionGroup.class);
		addField(PREGNANT, NullableOptionGroup.class);
		addField(POSTPARTUM, NullableOptionGroup.class);
		setVisible(false, PREGNANT, POSTPARTUM);
		FieldHelper.setVisibleWhen(getFieldGroup(), TRIMESTER, PREGNANT, Collections.singletonList(YesNo.YES), true);

		// Add fields
        Label clinicalMeasurementsHeadingLabel =
                createLabel(I18nProperties.getString(Strings.headingClinicalMeasurements), H3, CLINICAL_MEASUREMENTS_HEADING_LOC);

		createLabel(I18nProperties.getString(Strings.headingClinicalHistory), H3, CLINICAL_HISTORY_HEADING_LOC);
		Label signsAndSymptomsHeadingLabel =
			createLabel(I18nProperties.getString(Strings.headingSignsAndSymptoms), H3, SIGNS_AND_SYMPTOMS_HEADING_LOC);
		signsAndSymptomsHeadingLabel.setVisible(false);
		final Label generalSymptomsHeadingLabel = createLabel(SymptomGroup.GENERAL.toString(), H4, GENERAL_SIGNS_AND_SYMPTOMS_HEADING_LOC);
		generalSymptomsHeadingLabel.setVisible(false);

		final Label respiratorySymptomsHeadingLabel =
			createLabel(SymptomGroup.RESPIRATORY.toString(), H4, RESPIRATORY_SIGNS_AND_SYMPTOMS_HEADING_LOC);
		respiratorySymptomsHeadingLabel.setVisible(false);
		final Label cardiovascularSymptomsHeadingLabel =
			createLabel(SymptomGroup.CARDIOVASCULAR.toString(), H4, CARDIOVASCULAR_SIGNS_AND_SYMPTOMS_HEADING_LOC);
		cardiovascularSymptomsHeadingLabel.setVisible(false);
		final Label gastrointestinalSymptomsHeadingLabel =
			createLabel(SymptomGroup.GASTROINTESTINAL.toString(), H4, GASTROINTESTINAL_SIGNS_AND_SYMPTOMS_HEADING_LOC);
		gastrointestinalSymptomsHeadingLabel.setVisible(false);
		final Label urinarySymptomsHeadingLabel = createLabel(SymptomGroup.URINARY.toString(), H4, URINARY_SIGNS_AND_SYMPTOMS_HEADING_LOC);
		urinarySymptomsHeadingLabel.setVisible(false);
		final Label nervousSystemSymptomsHeadingLabel =
			createLabel(SymptomGroup.NERVOUS_SYSTEM.toString(), H4, NERVOUS_SYSTEM_SIGNS_AND_SYMPTOMS_HEADING_LOC);
		nervousSystemSymptomsHeadingLabel.setVisible(false);
		final Label rashSymptomsHeadingLabel = createLabel(SymptomGroup.RASH.toString(), H4, RASH_AND_SYMPTOMS_HEADING_LOC);
		rashSymptomsHeadingLabel.setVisible(false);
		createLabel(SymptomGroup.RASH_CHARACTERISTICS.toString(), H4, RASH_CHARACTERISTICS_AND_SYMPTOMS_HEADING_LOC);
		final Label rashTypeSymptomsHeadingLabel = createLabel(SymptomGroup.RASH_TYPE.toString(), H4, RASH_TYPE_AND_SYMPTOMS_HEADING_LOC);
		rashTypeSymptomsHeadingLabel.setVisible(false);
		final Label skinSymptomsHeadingLabel = createLabel(SymptomGroup.SKIN.toString(), H4, SKIN_SIGNS_AND_SYMPTOMS_HEADING_LOC);
		skinSymptomsHeadingLabel.setVisible(false);
		final Label otherSymptomsHeadingLabel = createLabel(SymptomGroup.OTHER.toString(), H4, OTHER_SIGNS_AND_SYMPTOMS_HEADING_LOC);
		otherSymptomsHeadingLabel.setVisible(false);
		Label clinicalPresentationHeadingLabel =
			createLabel(I18nProperties.getString(Strings.headingClinicalPresentation), H3, CLINICAL_PRESENTATION_HEADING);


        Label foodHistoryHeadingLabel =
                createLabel(I18nProperties.getString(Strings.headingFoodHistory), H3, FOOD_HISTORY_HEADING_LOC);
        foodHistoryHeadingLabel.setVisible(false);

        DateField onsetDateField = addField(ONSET_DATE, DateField.class);
		if (symptomsContext != SymptomsContext.VISIT && DISEASES_REQUIRING_ONSET_DATE.contains(disease)) {
			onsetDateField.setRequired(true);
		}
		ComboBox onsetSymptom = addField(ONSET_SYMPTOM, ComboBox.class);
        if (symptomsContext == SymptomsContext.CASE) {
            // If the symptom onset date is after the hospital admission date, show a warning but don't prevent the user from saving
            onsetDateField.addValueChangeListener(event -> {
                if (caze.getHospitalization().getAdmissionDate() != null
                        && DateComparator.getDateInstance().compare(caze.getHospitalization().getAdmissionDate(), onsetDateField.getValue()) < 0) {
                    onsetDateField.setComponentError(new ErrorMessage() {

                        @Override
                        public ErrorLevel getErrorLevel() {
                            return ErrorLevel.INFO;
                        }

                        @Override
                        public String getFormattedHtmlMessage() {
                            return I18nProperties.getValidationError(
                                    Validations.beforeDateSoft,
                                    onsetDateField.getCaption(),
                                    I18nProperties.getPrefixCaption(HospitalizationDto.I18N_PREFIX, HospitalizationDto.ADMISSION_DATE));
                        }
                    });
                } else if (onsetDateField.isValid()) {
                    onsetDateField.setComponentError(null);
                }
            });
        }

        ComboBox temperature = addField(TEMPERATURE, ComboBox.class);
        temperature.setImmediate(true);
        for (Float temperatureValue : SymptomsHelper.getTemperatureValues()) {
            temperature.addItem(temperatureValue);
            temperature.setItemCaption(temperatureValue, SymptomsHelper.getTemperatureString(temperatureValue));
        }
        if (symptomsContext == SymptomsContext.CASE) {
            if (disease != Disease.NEW_INFLUENZA) {
                temperature.setCaption(I18nProperties.getCaption(Captions.symptomsMaxTemperature));
            } else {
                temperature.setCaption(I18nProperties.getCaption(Captions.bodyTemperature));
            }
        }
        ComboBox temperatureSource = addField(TEMPERATURE_SOURCE, ComboBox.class);

		outcome = addField(CaseDataDto.OUTCOME);
		outcome.removeItem(CaseOutcome.UNKNOWN);

        if (disease == Disease.YELLOW_FEVER) {
			List<CaseOutcome> outcomes = Arrays.asList(CaseOutcome.ALIVE, CaseOutcome.DECEASED);
			FieldHelper.updateEnumData(outcome, outcomes);
        }
		if (disease == Disease.NEW_INFLUENZA) {
			List<CaseOutcome> outcomes = Arrays.asList(CaseOutcome.ALIVE, CaseOutcome.DECEASED, CaseOutcome.OTHER);
			FieldHelper.updateEnumData(outcome, outcomes);
		}
        TextField outcomeOther = addField(OUTCOME_OTHER, TextField.class);
        outcomeOther.setVisible(false);

        FieldHelper.setVisibleWhen(outcome, Arrays.asList(outcomeOther), Arrays.asList(CaseOutcome.OTHER), true);

        ComboBox bloodPressureSystolic = addField(BLOOD_PRESSURE_SYSTOLIC, ComboBox.class);
        bloodPressureSystolic.addItems(SymptomsHelper.getBloodPressureValues());
        ComboBox bloodPressureDiastolic = addField(BLOOD_PRESSURE_DIASTOLIC, ComboBox.class);
        bloodPressureDiastolic.addItems(SymptomsHelper.getBloodPressureValues());
        ComboBox heartRate = addField(HEART_RATE, ComboBox.class);
        heartRate.addItems(SymptomsHelper.getHeartRateValues());
        ComboBox respiratoryRate = addField(RESPIRATORY_RATE, ComboBox.class);
        respiratoryRate.addItems(SymptomsHelper.getRespiratoryRateValues());
        ComboBox weight = addField(WEIGHT, ComboBox.class);
        for (Integer weightValue : SymptomsHelper.getWeightValues()) {
            weight.addItem(weightValue);
            weight.setItemCaption(weightValue, SymptomsHelper.getDecimalString(weightValue));
        }
        ComboBox height = addField(HEIGHT, ComboBox.class);
        height.addItems(SymptomsHelper.getHeightValues());
        ComboBox midUpperArmCircumference = addField(MID_UPPER_ARM_CIRCUMFERENCE, ComboBox.class);
        for (Integer circumferenceValue : SymptomsHelper.getMidUpperArmCircumferenceValues()) {
            midUpperArmCircumference.addItem(circumferenceValue);
            midUpperArmCircumference.setItemCaption(circumferenceValue, SymptomsHelper.getDecimalString(circumferenceValue));
        }
        ComboBox glasgowComaScale = addField(GLASGOW_COMA_SCALE, ComboBox.class);
        glasgowComaScale.addItems(SymptomsHelper.getGlasgowComaScaleValues());

        NullableOptionGroup symptomsOngoing = addField(SYMPTOMS_ONGOING, NullableOptionGroup.class);
        ComboBox durationHours = addField(DURATION_HOURS, ComboBox.class);
        TextField nameOfHealthFacility = addField(YES_NAME_OF_HEALTH_FACILITY, TextField.class);

        symptomsOngoing.setVisible(false);
        durationHours.setVisible(false);
        nameOfHealthFacility.setVisible(false);

		NullableOptionGroup unexpectedBleeding = addField(UNEXPLAINED_BLEEDING);

		addFields(
			VOMITING,
			DIARRHEA,
			WATERY_DIARRHEA,
			BLOOD_IN_STOOL,
			NAUSEA,
			ABDOMINAL_PAIN,
			CONSTIPATION,
			DYSURIA,
			EYE_IRRITATION,
			HEADACHE,
			MUSCLE_PAIN,
			CHILLS_SWEATS,
			FATIGUE_WEAKNESS,
			SKIN_RASH,
			NECK_STIFFNESS,
			COUGH,
			SORE_THROAT,
			COUGH_WITH_SPUTUM,
			COUGH_WITH_HEAMOPTYSIS,
			RUNNY_NOSE,
			DIFFICULTY_BREATHING,
			DIFFICULTY_SWALLOWING,
			SKIN_RASH_NEW,
			RED_EYES,
			CHEST_PAIN,
			CONJUNCTIVITIS,
			EYE_PAIN_LIGHT_SENSITIVE,
			KOPLIKS_SPOTS,
			THROBOCYTOPENIA,
			OTITIS_MEDIA,
			HEARINGLOSS,
			DEHYDRATION,
			ANOREXIA_APPETITE_LOSS,
			REFUSAL_FEEDOR_DRINK,
			JOINT_PAIN,
			HICCUPS,
			BACKACHE,
			EYES_BLEEDING,
			JAUNDICE,
			DARK_URINE,
			STOMACH_BLEEDING,
			RAPID_BREATHING,
			SWOLLEN_GLANDS,

			GUMS_BLEEDING,
			INJECTION_SITE_BLEEDING,
			NOSE_BLEEDING,
			BLOODY_BLACK_STOOL,
			RED_BLOOD_VOMIT,
			DIGESTED_BLOOD_VOMIT,
			COUGHING_BLOOD,
			COUGHING_BOUTS,
			COUGHS_PROVOKE_VOMITING,
			BLEEDING_VAGINA,
			SKIN_BRUISING,
			BLOOD_URINE,
			OTHER_HEMORRHAGIC_SYMPTOMS,
			OTHER_HEMORRHAGIC_SYMPTOMS_TEXT,
			OTHER_NON_HEMORRHAGIC_SYMPTOMS,
			OTHER_NON_HEMORRHAGIC_SYMPTOMS_TEXT,
			LESIONS,
			RASHES,
			LESIONS_THAT_ITCH,
			LESIONS_SAME_STATE,
			LESIONS_SAME_SIZE,
			LESIONS_DEEP_PROFOUND,
			LESIONS_FACE,
			LESIONS_LEGS,
			LESIONS_SOLES_FEET,
			LESIONS_PALMS_HANDS,
			LESIONS_THORAX,
			LESIONS_ARMS,
			LESIONS_GENITALS,
			LESIONS_ALL_OVER_BODY,
			LYMPHADENOPATHY,
			LYMPHADENOPATHY_AXILLARY,
			LYMPHADENOPATHY_CERVICAL,
			LYMPHADENOPATHY_INGUINAL,
			BEDRIDDEN,
			ORAL_ULCERS,
			PAINFUL_LYMPHADENITIS,
			BLACKENING_DEATH_OF_TISSUE,
			BUBOES_GROIN_ARMPIT_NECK,
			BULGING_FONTANELLE,
			PHARYNGEAL_ERYTHEMA,
			PHARYNGEAL_EXUDATE,
			OEDEMA_FACE_NECK,
			OEDEMA_LOWER_EXTREMITY,
			LOSS_SKIN_TURGOR,
			PALPABLE_LIVER,
			PALPABLE_SPLEEN,
			MALAISE,
			SUNKEN_EYES_FONTANELLE,
			SIDE_PAIN,
			FLUID_IN_LUNG_CAVITY,
			TREMOR,
			BILATERAL_CATARACTS,
			UNILATERAL_CATARACTS,
			CONGENITAL_GLAUCOMA,
			CONGENITAL_HEART_DISEASE,
			PIGMENTARY_RETINOPATHY,
			RADIOLUCENT_BONE_DISEASE,
			SPLENOMEGALY,
			MICROCEPHALY,
			MENINGOENCEPHALITIS,
			PURPURIC_RASH,
			DEVELOPMENTAL_DELAY,
			CONGENITAL_HEART_DISEASE_TYPE,
			CONGENITAL_HEART_DISEASE_DETAILS,
			JAUNDICE_WITHIN_24_HOURS_OF_BIRTH,
			PATIENT_ILL_LOCATION,
			HYDROPHOBIA,
			OPISTHOTONUS,
			ANXIETY_STATES,
			APNOEA,
			DELIRIUM,
			UPROARIOUSNESS,
			PARASTHESIA_AROUND_WOUND,
			EXCESS_SALIVATION,
			INSOMNIA,
			PARALYSIS,
			EXCITATION,
			DYSPHAGIA,
			AEROPHOBIA,
			HYPERACTIVITY,
			PARESIS,
			AGITATION,
			ASCENDING_FLACCID_PARALYSIS,
			ERRATIC_BEHAVIOUR,
			COMA,
			CONVULSION,
			FLUID_IN_LUNG_CAVITY_AUSCULTATION,
			DYSPNEA,
			TACHYPNEA,
			FLUID_IN_LUNG_CAVITY_XRAY,
			ABNORMAL_LUNG_XRAY_FINDINGS,
			CONJUNCTIVAL_INJECTION,
			ACUTE_RESPIRATORY_DISTRESS_SYNDROME,
			PNEUMONIA_CLINICAL_OR_RADIOLOGIC,
			LOSS_OF_TASTE,
			LOSS_OF_SMELL,
			WHEEZING,
			WHOOP_SOUND,
			NOCTURNAL_COUGH,
			SKIN_ULCERS,
			INABILITY_TO_WALK,
			IN_DRAWING_OF_CHEST_WALL,
			FEELING_ILL,
			SHIVERING,
			RESPIRATORY_DISEASE_VENTILATION,
			FAST_HEART_RATE,
			OXYGEN_SATURATION_LOWER_94,
			FEVERISHFEELING,
			WEAKNESS,
			FATIGUE,
			COUGH_WITHOUT_SPUTUM,
			BREATHLESSNESS,
			CHEST_PRESSURE,
			BLUE_LIPS,
			BLOOD_CIRCULATION_PROBLEMS,
			PALPITATIONS,
			DIZZINESS_STANDING_UP,
			HIGH_OR_LOW_BLOOD_PRESSURE,
			URINARY_RETENTION,
			FEVER,
			GENERAL_BODILY_PAINS,
			LESIONS_NECK,
			LESIONS_TRUNK,
			PAPULAR_RASH,
			MACULAR_RASH,
			VESICULAR_RASH,
			OTHER_LESION_AREAS,
			NON_VASCULAR,
			BODY_ACHE,
			BABY_DIED,
			BABY_NORMAL_AT_BIRTH,
			NORMAL_CRY_AND_SUCK,
			STOPPED_SUCKING_AFTER_TWO_DAYS,
			STIFFNESS,
			DIZZINESS,
			EXCESSIVE_SWEATING,
			NUMBNESS,
			EMERGENCE_OF_GUINEA_WORM,
			FIRST_WORM_THIS_YEAR,
			CASE_DETECTED_BEFORE_WORM_EMERGENCE,
			DIARRHOEA,
			ABDOMINAL_CRAMPS,
			HEADACHES,
			GENERALIZED_RASH,
			SWOLLEN_LYMPH_NODES_BEHIND_EARS,
			ABNORMAL_LUNG_AUSCULTATION,
				TUBERCULOSIS,
				ASPLENIA,
				HEPATITIS,
				DIABETES,
				HIV,
				HIV_ART,
				CHRONIC_LIVER_DISEASE,
				MALIGNANCY_CHEMOTHERAPY,
				CHRONIC_HEART_FAILURE,
				CHRONIC_PULMONARY_DISEASE,
				CHRONIC_KIDNEY_DISEASE,
				CHRONIC_NEUROLOGIC_CONDITION,
				DOWN_SYNDROME,
				CONGENITAL_SYPHILIS,
				IMMUNODEFICIENCY_OTHER_THAN_HIV,
				CARDIOVASCULAR_DISEASE_INCLUDING_HYPERTENSION,
				OBESITY,
				CURRENT_SMOKER,
				FORMER_SMOKER,
				ASTHMA,
				SICKLE_CELL_DISEASE,
				IMMUNODEFICIENCY_INCLUDING_HIV,
				LUNG_DISEASE,
				STROKE,
				CANCER);
		TextArea otherConditions = addField(OTHER_CONDITIONS, TextArea.class);
		otherConditions.setRows(6);
		otherConditions.setDescription(
				I18nProperties.getPrefixDescription(SymptomsDto.I18N_PREFIX, OTHER_CONDITIONS, "") + "\n"
						+ I18nProperties.getDescription(Descriptions.descGdpr));
		otherConditions.setVisible(false);
		Label healthConditionsHeadingLabel = new Label(I18nProperties.getString(Strings.headingHealthConditions));
		healthConditionsHeadingLabel.addStyleName(H3);
		healthConditionsHeadingLabel.setVisible(false);
		getContent().addComponent(healthConditionsHeadingLabel, HEALTH_CONDITIONS_HEADINGS_LOC);
		addFields(BLOATING, REOCCURRENCE, WEIGHT_LOSS, WEIGHT_LOSS_AMOUNT, EGGY_BURPS,
			SYMPTOM_CURRENT_STATUS, DIFFICULTY_BREATHING_DURING_MEALS, PARADOXICAL_BREATHING, RESPIRATORY_FATIGUE,
			CLAMMY_SKIN, COLD_SKIN, ENCEPHALITIS, GUILLAIN_BARRE_SYNDROME, LETHARGY, CONFUSION, PERSISTENT_VOMITING, RESTLESSNESS, ACUTE_BLEEDING, SEVERE_ORGAN_IMPAIRMENT, PLASMA_LEAKAGE_SIGN, POLYDIPSIA, SYNDROMIC_FLU, ANEMIA, ALTERED_LEVEL_OF_CONSCIOUSNESS, SEVERE_ANEMIA, ACUTE_KIDNEY_FAILURE, METABOLIC_ACIDOSIS, DISSEMINATED_INTRA_VASCULAR_COAGULATION, OFFSET_DATE, CLINICAL_MANIFESTATION_TEXT, CEREBRAL_MALARIA, SCANT_HEMORRHAGE, OTHER_NEUROLOGICAL_SYMPTOMS, OTHER_NEUROLOGICAL_SYMPTOMS_TEXT, FATAL_RISK, TENESMUS, BLOODY_DIARRHEA, HAEMOLYTIC_UREMIC_SYNDROME);


		addField(AGE_AT_DEATH_DAYS, TextField.class);
		addField(AGE_AT_ONSET_DAYS, TextField.class);
		FieldHelper.setVisibleWhen(getFieldGroup(), Arrays.asList(AGE_AT_DEATH_DAYS, AGE_AT_ONSET_DAYS), BABY_DIED, Arrays.asList(SymptomState.YES), true);
//		setVisible(false, AGE_AT_DEATH_DAYS, AGE_AT_ONSET_DAYS,
//				VOMITING, DIARRHEA, BLOOD_IN_STOOL, NAUSEA, ABDOMINAL_PAIN, HEADACHE, MUSCLE_PAIN, CHILLS_SWEATS, FATIGUE_WEAKNESS, SKIN_RASH, NECK_STIFFNESS, SORE_THROAT, COUGH, COUGH_WITH_SPUTUM, COUGH_WITH_HEAMOPTYSIS, RUNNY_NOSE, DIFFICULTY_BREATHING, CHEST_PAIN, CONJUNCTIVITIS, EYE_PAIN_LIGHT_SENSITIVE, KOPLIKS_SPOTS, THROBOCYTOPENIA, OTITIS_MEDIA, HEARINGLOSS, DEHYDRATION, ANOREXIA_APPETITE_LOSS, REFUSAL_FEEDOR_DRINK, JOINT_PAIN, HICCUPS, BACKACHE, EYES_BLEEDING, JAUNDICE, DARK_URINE, STOMACH_BLEEDING, RAPID_BREATHING, SWOLLEN_GLANDS, UNEXPLAINED_BLEEDING, GUMS_BLEEDING, INJECTION_SITE_BLEEDING, NOSE_BLEEDING, BLOODY_BLACK_STOOL, RED_BLOOD_VOMIT, DIGESTED_BLOOD_VOMIT, COUGHING_BLOOD, BLEEDING_VAGINA, SKIN_BRUISING, BLOOD_URINE, OTHER_HEMORRHAGIC_SYMPTOMS, OTHER_HEMORRHAGIC_SYMPTOMS_TEXT, OTHER_NON_HEMORRHAGIC_SYMPTOMS, OTHER_NON_HEMORRHAGIC_SYMPTOMS_TEXT, LESIONS, LESIONS_THAT_ITCH, LESIONS_SAME_STATE, LESIONS_SAME_SIZE, LESIONS_DEEP_PROFOUND, LESIONS_FACE, LESIONS_LEGS, LESIONS_SOLES_FEET, LESIONS_PALMS_HANDS, LESIONS_THORAX, LESIONS_ARMS, LESIONS_GENITALS, LESIONS_ALL_OVER_BODY, LYMPHADENOPATHY, LYMPHADENOPATHY_AXILLARY, LYMPHADENOPATHY_CERVICAL, LYMPHADENOPATHY_INGUINAL, BEDRIDDEN, ORAL_ULCERS, PAINFUL_LYMPHADENITIS, BLACKENING_DEATH_OF_TISSUE, BUBOES_GROIN_ARMPIT_NECK, BULGING_FONTANELLE, PHARYNGEAL_ERYTHEMA, PHARYNGEAL_EXUDATE, OEDEMA_FACE_NECK, OEDEMA_LOWER_EXTREMITY, LOSS_SKIN_TURGOR, PALPABLE_LIVER, PALPABLE_SPLEEN, MALAISE, SUNKEN_EYES_FONTANELLE, SIDE_PAIN, FLUID_IN_LUNG_CAVITY, TREMOR, BILATERAL_CATARACTS, UNILATERAL_CATARACTS, CONGENITAL_GLAUCOMA, CONGENITAL_HEART_DISEASE, PIGMENTARY_RETINOPATHY, RADIOLUCENT_BONE_DISEASE, SPLENOMEGALY, MICROCEPHALY, MENINGOENCEPHALITIS, PURPURIC_RASH, DEVELOPMENTAL_DELAY, CONGENITAL_HEART_DISEASE_TYPE, CONGENITAL_HEART_DISEASE_DETAILS, JAUNDICE_WITHIN_24_HOURS_OF_BIRTH, PATIENT_ILL_LOCATION, HYDROPHOBIA, OPISTHOTONUS, ANXIETY_STATES, DELIRIUM, UPROARIOUSNESS, PARASTHESIA_AROUND_WOUND, EXCESS_SALIVATION, INSOMNIA, PARALYSIS, EXCITATION, DYSPHAGIA, AEROPHOBIA, HYPERACTIVITY, PARESIS, AGITATION, ASCENDING_FLACCID_PARALYSIS, ERRATIC_BEHAVIOUR, COMA, CONVULSION, FLUID_IN_LUNG_CAVITY_AUSCULTATION, FLUID_IN_LUNG_CAVITY_XRAY, ABNORMAL_LUNG_XRAY_FINDINGS, CONJUNCTIVAL_INJECTION, ACUTE_RESPIRATORY_DISTRESS_SYNDROME, PNEUMONIA_CLINICAL_OR_RADIOLOGIC, LOSS_OF_TASTE, LOSS_OF_SMELL, WHEEZING, SKIN_ULCERS, INABILITY_TO_WALK, IN_DRAWING_OF_CHEST_WALL, FEELING_ILL, SHIVERING, RESPIRATORY_DISEASE_VENTILATION, FAST_HEART_RATE, OXYGEN_SATURATION_LOWER_94, FEVERISHFEELING, WEAKNESS, FATIGUE, COUGH_WITHOUT_SPUTUM, BREATHLESSNESS, CHEST_PRESSURE, BLUE_LIPS, BLOOD_CIRCULATION_PROBLEMS, PALPITATIONS, DIZZINESS_STANDING_UP, HIGH_OR_LOW_BLOOD_PRESSURE, URINARY_RETENTION, FEVER, BODY_ACHE, DIZZINESS, EXCESSIVE_SWEATING, NUMBNESS);

        addField(SYMPTOMS_COMMENTS, TextField.class).setDescription(
                I18nProperties.getPrefixDescription(I18N_PREFIX, SYMPTOMS_COMMENTS, "") + "\n" + I18nProperties.getDescription(Descriptions.descGdpr));

        addField(LESIONS_ONSET_DATE, DateField.class);

        // complications
        String[] complicationsFieldIds = {
                ALTERED_CONSCIOUSNESS,
                CONFUSED_DISORIENTED,
                OTHER_COMPLICATIONS,
                OTHER_COMPLICATIONS_TEXT,
                HEMORRHAGIC_SYNDROME,
                HYPERGLYCEMIA,
                HYPOGLYCEMIA,
                MENINGEAL_SIGNS,
                SEIZURES,
                SEPSIS,
                SHOCK};

        addFields(complicationsFieldIds);
		// Clinical presentation
		String[] clinicalPresentationFieldIds = {
			HEMORRHAGIC_RASH,
			ARTHRITIS,
			MENINGITIS,
			SEPTICAEMIA,
			UNKNOWN_SYMPTOM,
			ACUTE_ENCEPHALITIS,
			OTHER_CLINICAL_PRESENTATION,
			OTHER_CLINICAL_PRESENTATION_TEXT };
		addFields(clinicalPresentationFieldIds);

		NullableOptionGroup asymptomaticNOG = addField(ASYMPTOMATIC);
		addField(CLINICAL_MANIFESTATION);

		// toggling the onset Symptom and date based on asymptomatic
		asymptomaticNOG.addValueChangeListener(e -> {
			boolean isSymptomatic = !SymptomState.YES.equals(asymptomaticNOG.getNullableValue());
			editableAllowedFields().stream().filter(field -> !field.getId().equals(ASYMPTOMATIC)).forEach(field -> {
				if (!isSymptomatic) {
					field.clear();
				}
				field.setEnabled(isSymptomatic);
				onsetSymptom.setEnabled(isSymptomatic);
				onsetDateField.setEnabled(isSymptomatic);
			});
		});

		monkeypoxImageFieldIds = Arrays.asList(LESIONS_RESEMBLE_IMG1, LESIONS_RESEMBLE_IMG2, LESIONS_RESEMBLE_IMG3, LESIONS_RESEMBLE_IMG4);
		for (String propertyId : monkeypoxImageFieldIds) {
			@SuppressWarnings("rawtypes")
			Field monkeypoxImageField = addField(propertyId);
			CssStyles.style(monkeypoxImageField, VSPACE_NONE);
		}

		CustomLayout skinRashDateLayout = new CustomLayout();
		skinRashDateLayout.setTemplateContents(SKIN_RASH_ONSET_DATE_LAYOUT);
		skinRashDateLayout.setStyleName("compliance-padding");
		skinRashDateLayout.setVisible(true);

		Label skinRashDateLabel = new Label(I18nProperties.getCaption(Captions.Symptoms_skinRashOnsetDate));
		skinRashDateLabel.setVisible(false);
		skinRashDateLayout.addComponent(skinRashDateLabel, "LBL_SKIN_RASH_ONSET_DATE");

		skinRashDateLabel.setVisible(
			isConfiguredServer(CountryHelper.COUNTRY_CODE_LUXEMBOURG)
				&& FieldHelper.getNullableSourceFieldValue(getField(SKIN_RASH)) == YesNoUnknown.YES
				&& isVisibleAllowed(SKIN_RASH_ONSET_DATE));
		DateField skinRashOnsetDate = addField(skinRashDateLayout, SKIN_RASH_ONSET_DATE, DateField.class);
		skinRashOnsetDate.setId(SKIN_RASH_ONSET_DATE);
		skinRashOnsetDate.addStyleNames(ValoTheme.DATEFIELD_BORDERLESS, CssStyles.VIEW_SECTION_WIDTH_AUTO, VSPACE_3);
		skinRashOnsetDate.setCaption(null);
		skinRashDateLayout.addComponent(skinRashOnsetDate, SKIN_RASH_ONSET_DATE);
		getContent().addComponent(skinRashDateLayout, "LAYOUT_SKIN_RASH_ONSET_DATE");

		getField(SKIN_RASH).addValueChangeListener(e -> {
			// Show skin rash onset date field only if skin rash is set to YES
			if (isConfiguredServer(CountryHelper.COUNTRY_CODE_LUXEMBOURG) && isVisibleAllowed(SKIN_RASH_ONSET_DATE)) {
				Object v = FieldHelper.getNullableSourceFieldValue((Field) e.getProperty());
				boolean isVisible = v == SymptomState.YES || (v instanceof java.util.Set && ((java.util.Set<?>) v).contains(SymptomState.YES));
				skinRashDateLabel.setVisible(isVisible);
			}
		});

		Field<?> parentTimeOffWorkField = addField(PARENT_TIME_OFF_WORK);
		TextField timeOffWorkDaysField = addField(TIME_OFF_WORK_DAYS, TextField.class);
		timeOffWorkDaysField.setConverter(new StringToFloatConverter());
		timeOffWorkDaysField
			.setConversionError(I18nProperties.getValidationError(Validations.onlyDecimalNumbersAllowed, timeOffWorkDaysField.getCaption()));
		Field<?> overNightStayRequiredField = addField(OVERNIGHT_STAY_REQUIRED);
		addField(DURATION_OF_SYMPTOMS, TextField.class);

		// Set initial visibilities

        // Set initial visibilities

        initializeVisibilitiesAndAllowedVisibilities();
        initializeAccessAndAllowedAccesses();

        if (symptomsContext != SymptomsContext.CLINICAL_VISIT) {
            setVisible(
                    false,
                    BLOOD_PRESSURE_SYSTOLIC,
                    BLOOD_PRESSURE_DIASTOLIC,
                    HEART_RATE,
                    RESPIRATORY_RATE,
                    WEIGHT,
                    HEIGHT,
                    MID_UPPER_ARM_CIRCUMFERENCE,
                    GLASGOW_COMA_SCALE);
        }
		// Hide clinical measurements heading if no clinical measurements are visible
		clinicalMeasurementsHeadingLabel.setVisible(
			(Set.of(TEMPERATURE_SOURCE, BLOOD_PRESSURE_SYSTOLIC, BLOOD_PRESSURE_DIASTOLIC, HEART_RATE, RESPIRATORY_RATE, WEIGHT, GLASGOW_COMA_SCALE)
				.stream()
				.anyMatch(e -> getFieldGroup().getField(e).isVisible()))
				|| !(isParasiticInfectiousDiseases || isLuxDengue || isFoodborneGastrointestinal));
		// clinical Measurements HeadingLabel should be hidden for LUX Dengue, Crypto & Giardiasis, and Salmonellosis
		if ((isParasiticInfectiousDiseases || isLuxDengue || isFoodborneGastrointestinal)) {
			clinicalMeasurementsHeadingLabel.setVisible(false);
		}


        // Initialize lists


        conditionalBleedingSymptomFieldIds = Arrays.asList(
                BLOODY_BLACK_STOOL,
                DIGESTED_BLOOD_VOMIT,
                COUGHING_BLOOD,
                SKIN_BRUISING,
                STOMACH_BLEEDING,
                BLOOD_URINE,
                OTHER_HEMORRHAGIC_SYMPTOMS);

        lesionsFieldIds = Arrays.asList(LESIONS_SAME_STATE, LESIONS_SAME_SIZE, LESIONS_DEEP_PROFOUND, LESIONS_THAT_ITCH);

        lesionsTypeIds = Arrays.asList(PURPURIC_RASH, LESIONS, SKIN_RASH);

		lesionsLocationFieldIds = Arrays.asList(
			LESIONS_FACE,
			LESIONS_LEGS,
			LESIONS_SOLES_FEET,
			LESIONS_PALMS_HANDS,
			LESIONS_THORAX,
			LESIONS_ARMS,
			LESIONS_TRUNK,
			LESIONS_GENITALS,
			LESIONS_ALL_OVER_BODY,
			LESIONS_NECK,
			PAPULAR_RASH,
			MACULAR_RASH,
			VESICULAR_RASH,
			OTHER_LESION_AREAS);

		unconditionalSymptomFieldIds = Arrays.asList(
			FEVER, ABNORMAL_LUNG_XRAY_FINDINGS, CONJUNCTIVAL_INJECTION, ACUTE_RESPIRATORY_DISTRESS_SYNDROME, PNEUMONIA_CLINICAL_OR_RADIOLOGIC, VOMITING, DIARRHEA, BLOOD_IN_STOOL, NAUSEA, ABDOMINAL_PAIN, HEADACHE, MUSCLE_PAIN, FATIGUE_WEAKNESS, SKIN_RASH, NECK_STIFFNESS, SORE_THROAT, COUGH, COUGH_WITH_SPUTUM, COUGH_WITH_HEAMOPTYSIS, RUNNY_NOSE, DIFFICULTY_BREATHING, DIFFICULTY_SWALLOWING, SKIN_RASH_NEW, CHEST_PAIN, CONJUNCTIVITIS, EYE_PAIN_LIGHT_SENSITIVE, KOPLIKS_SPOTS, THROBOCYTOPENIA, OTITIS_MEDIA, HEARINGLOSS, DEHYDRATION, ANOREXIA_APPETITE_LOSS, REFUSAL_FEEDOR_DRINK, JOINT_PAIN, HICCUPS, BACKACHE, JAUNDICE, DARK_URINE, RAPID_BREATHING, SWOLLEN_GLANDS, UNEXPLAINED_BLEEDING, OTHER_NON_HEMORRHAGIC_SYMPTOMS, LESIONS, LYMPHADENOPATHY, LYMPHADENOPATHY_AXILLARY, LYMPHADENOPATHY_CERVICAL, LYMPHADENOPATHY_INGUINAL, CHILLS_SWEATS, BEDRIDDEN, ORAL_ULCERS, PAINFUL_LYMPHADENITIS, BLACKENING_DEATH_OF_TISSUE, BUBOES_GROIN_ARMPIT_NECK, BULGING_FONTANELLE, PHARYNGEAL_ERYTHEMA, PHARYNGEAL_EXUDATE, OEDEMA_FACE_NECK, OEDEMA_LOWER_EXTREMITY, LOSS_SKIN_TURGOR, PALPABLE_LIVER, PALPABLE_SPLEEN, MALAISE, SUNKEN_EYES_FONTANELLE, SIDE_PAIN, FLUID_IN_LUNG_CAVITY, FLUID_IN_LUNG_CAVITY_AUSCULTATION, FLUID_IN_LUNG_CAVITY_XRAY, TREMOR, BILATERAL_CATARACTS, UNILATERAL_CATARACTS, CONGENITAL_GLAUCOMA, CONGENITAL_HEART_DISEASE, RADIOLUCENT_BONE_DISEASE, SPLENOMEGALY, MICROCEPHALY, MENINGOENCEPHALITIS, DEVELOPMENTAL_DELAY, PURPURIC_RASH, PIGMENTARY_RETINOPATHY, CONVULSION, AEROPHOBIA, AGITATION, ANXIETY_STATES, ASCENDING_FLACCID_PARALYSIS, COMA, DELIRIUM, DYSPHAGIA, ERRATIC_BEHAVIOUR, EXCESS_SALIVATION, EXCITATION, HYDROPHOBIA, HYPERACTIVITY, INSOMNIA, OPISTHOTONUS, PARALYSIS, PARASTHESIA_AROUND_WOUND, PARESIS, UPROARIOUSNESS, LOSS_OF_TASTE, LOSS_OF_SMELL, WHEEZING, SKIN_ULCERS, INABILITY_TO_WALK, IN_DRAWING_OF_CHEST_WALL, OTHER_COMPLICATIONS, FEELING_ILL, SHIVERING, RESPIRATORY_DISEASE_VENTILATION, FAST_HEART_RATE, FEVERISHFEELING, WEAKNESS, FATIGUE, COUGH_WITHOUT_SPUTUM, BREATHLESSNESS, CHEST_PRESSURE, BLUE_LIPS, BLOOD_CIRCULATION_PROBLEMS, PALPITATIONS, DIZZINESS_STANDING_UP, HIGH_OR_LOW_BLOOD_PRESSURE, URINARY_RETENTION, ALTERED_CONSCIOUSNESS, CONFUSED_DISORIENTED, HEMORRHAGIC_SYNDROME, HYPERGLYCEMIA, HYPOGLYCEMIA, MENINGEAL_SIGNS, SEIZURES, SEPSIS, SHOCK, BODY_ACHE, DIARRHOEA, ABDOMINAL_CRAMPS, HEADACHES, APNOEA, WHOOP_SOUND, NOCTURNAL_COUGH, COUGHING_BOUTS, COUGHS_PROVOKE_VOMITING, ASYMPTOMATIC, HEMORRHAGIC_RASH, ARTHRITIS, MENINGITIS, SEPTICAEMIA, OTHER_CLINICAL_PRESENTATION
		, ACUTE_ENCEPHALITIS, BLOATING, DIFFICULTY_BREATHING_DURING_MEALS, DURATION_OF_SYMPTOMS, EGGY_BURPS, OVERNIGHT_STAY_REQUIRED, OXYGEN_SATURATION_LOWER_94, PARADOXICAL_BREATHING, REOCCURRENCE, RESPIRATORY_FATIGUE, SYMPTOM_CURRENT_STATUS, UNKNOWN_SYMPTOM, WEIGHT_LOSS, WEIGHT_LOSS_AMOUNT, WATERY_DIARRHEA, CONSTIPATION, DYSURIA, EYE_IRRITATION,
			CLAMMY_SKIN, COLD_SKIN, ENCEPHALITIS, GUILLAIN_BARRE_SYNDROME, LETHARGY, CONFUSION, PERSISTENT_VOMITING, RESTLESSNESS, SEVERE_ORGAN_IMPAIRMENT, PLASMA_LEAKAGE_SIGN, POLYDIPSIA, SYNDROMIC_FLU, ANEMIA, ALTERED_LEVEL_OF_CONSCIOUSNESS, SEVERE_ANEMIA, ACUTE_KIDNEY_FAILURE, METABOLIC_ACIDOSIS, DISSEMINATED_INTRA_VASCULAR_COAGULATION, CEREBRAL_MALARIA, SCANT_HEMORRHAGE, OTHER_NEUROLOGICAL_SYMPTOMS, OTHER_NEUROLOGICAL_SYMPTOMS_TEXT, FATAL_RISK, TENESMUS, BLOODY_DIARRHEA, HAEMOLYTIC_UREMIC_SYNDROME);



        Label placeDeathHeadingLabel = new Label(I18nProperties.getString(Strings.headingPlaceOfDeath));
        placeDeathHeadingLabel.addStyleName(H3);
        getContent().addComponent(placeDeathHeadingLabel, PLACE_DEATH_HEADING_LOC);
        placeDeathHeadingLabel.setVisible(false);

		Label rashHeadingLabel = new Label(I18nProperties.getString(Strings.headingRash));
		rashHeadingLabel.addStyleName(H3);
		getContent().addComponent(rashHeadingLabel, MPOX_RASH_HEADING_LOC);
		rashHeadingLabel.setVisible(false);

        Label symptomsHeadingLabel = new Label(I18nProperties.getString(Strings.headingSymptoms));
        symptomsHeadingLabel.addStyleName(H3);
        getContent().addComponent(symptomsHeadingLabel, MPOX_SYMPTOMS_HEADING_LOC);
        symptomsHeadingLabel.setVisible(false);


        tickSymptomField = addField(SymptomsDto.SYMPTOMS_SELECTED, OptionGroup.class);
        CssStyles.style(tickSymptomField, CssStyles.OPTIONGROUP_CHECKBOXES_HORIZONTAL);
        tickSymptomField.setMultiSelect(true);

        tickSymptomField.addItems(
                Arrays.stream(SymptomsList.MpoxList())
                        .filter(c -> fieldVisibilityCheckers.isVisible(SymptomsList.class, c.name()))
                        .collect(Collectors.toList()));

        tickSymptomField.setVisible(false);

        tickRashCharacteristicsField = addField(SymptomsDto.RASH_SYMPTOMS, OptionGroup.class);
        CssStyles.style(tickRashCharacteristicsField, CssStyles.OPTIONGROUP_CHECKBOXES_HORIZONTAL);
        tickRashCharacteristicsField.setMultiSelect(true);

        tickRashCharacteristicsField.addItems(
                Arrays.stream(BodyPart.values())
                        .filter(c -> fieldVisibilityCheckers.isVisible(BodyPart.class, c.name()))
                        .collect(Collectors.toList()));

        tickRashCharacteristicsField.setVisible(false);


        NullableOptionGroup feverField = (NullableOptionGroup) getFieldGroup().getField(FEVER);
        feverField.setImmediate(true);

        FieldHelper.setVisibleWhen(getFieldGroup(), conditionalBleedingSymptomFieldIds, UNEXPLAINED_BLEEDING, Arrays.asList(SymptomState.YES), true);

		FieldHelper.setVisibleWhen(getFieldGroup(), lesionsFieldIds, LESIONS_ALL_OVER_BODY, Arrays.asList(Boolean.TRUE), true);

		FieldHelper.setVisibleWhen(getFieldGroup(), lesionsTypeIds, RASHES, Arrays.asList(SymptomState.YES), true);

		if (disease != Disease.MEASLES) {
			FieldHelper.setVisibleWhen(getFieldGroup(), lesionsLocationFieldIds, RASHES, Arrays.asList(SymptomState.YES), true);
//			FieldHelper.setVisibleWhen(getFieldGroup(), LESIONS_ONSET_DATE, LESIONS, Arrays.asList(SymptomState.YES), true);
		} else {
//			FieldHelper.setVisibleWhen(getFieldGroup(), LESIONS_ONSET_DATE, GENERALIZED_RASH, Arrays.asList(SymptomState.YES), true);
			setVisible(true, LESIONS_ONSET_DATE);
		}
        FieldHelper
                .setVisibleWhen(getFieldGroup(), OTHER_HEMORRHAGIC_SYMPTOMS_TEXT, OTHER_HEMORRHAGIC_SYMPTOMS, Arrays.asList(SymptomState.YES), true);

        FieldHelper.setVisibleWhen(
                getFieldGroup(),
                OTHER_NON_HEMORRHAGIC_SYMPTOMS_TEXT,
                OTHER_NON_HEMORRHAGIC_SYMPTOMS,
                Arrays.asList(SymptomState.YES),
                true);

        FieldHelper.setVisibleWhen(getFieldGroup(), OTHER_COMPLICATIONS_TEXT, OTHER_COMPLICATIONS, Arrays.asList(SymptomState.YES), true);

        FieldHelper.setVisibleWhen(getFieldGroup(), lesionsFieldIds, LESIONS, Arrays.asList(SymptomState.YES), true);

        FieldHelper.setVisibleWhen(getFieldGroup(), lesionsLocationFieldIds, LESIONS, Arrays.asList(SymptomState.YES), true);


        FieldHelper.setVisibleWhen(getFieldGroup(), CONGENITAL_HEART_DISEASE_TYPE, CONGENITAL_HEART_DISEASE, Arrays.asList(SymptomState.YES), true);
        FieldHelper.setVisibleWhen(
                getFieldGroup(),
                CONGENITAL_HEART_DISEASE_DETAILS,
                CONGENITAL_HEART_DISEASE_TYPE,
                Arrays.asList(CongenitalHeartDiseaseType.OTHER),
                true);
        if (isVisibleAllowed(getFieldGroup().getField(JAUNDICE_WITHIN_24_HOURS_OF_BIRTH))) {
            FieldHelper.setVisibleWhen(getFieldGroup(), JAUNDICE_WITHIN_24_HOURS_OF_BIRTH, JAUNDICE, Arrays.asList(SymptomState.YES), true);
        }

        FieldHelper.addSoftRequiredStyle(getField(LESIONS_ONSET_DATE));

        boolean isInfant = person != null
                && person.getApproximateAge() != null
                && ((person.getApproximateAge() <= 12 && person.getApproximateAgeType() == ApproximateAgeType.MONTHS) || person.getApproximateAge() <= 1);
        if (!isInfant) {
//            getFieldGroup().getField(BULGING_FONTANELLE).setVisible(false);
        }

        // Handle visibility of lesions locations caption
        Label lesionsLocationsCaption = new Label(I18nProperties.getCaption(Captions.symptomsLesionsLocations));
        CssStyles.style(lesionsLocationsCaption, VSPACE_3);
        getContent().addComponent(lesionsLocationsCaption, LESIONS_LOCATIONS_LOC);
        getContent().getComponent(LESIONS_LOCATIONS_LOC)
                .setVisible(FieldHelper.getNullableSourceFieldValue(getFieldGroup().getField(LESIONS)) == SymptomState.YES);
        getFieldGroup().getField(LESIONS).addValueChangeListener(e -> {
            getContent().getComponent(LESIONS_LOCATIONS_LOC)
                    .setVisible(FieldHelper.getNullableSourceFieldValue((Field) e.getProperty()) == SymptomState.YES);
        });

        // Symptoms hint text
        Label symptomsHint = new Label(
                I18nProperties.getString(symptomsContext == SymptomsContext.CASE ? Strings.messageSymptomsHint : Strings.messageSymptomsVisitHint),
                ContentMode.HTML);
        symptomsHint.setWidth(100, Unit.PERCENTAGE);
        getContent().addComponent(symptomsHint, SYMPTOMS_HINT_LOC);
        //turn off for IDSR
        symptomsHint.setVisible(false);


        setVisible(false, TEMPERATURE, TEMPERATURE_SOURCE);
        clinicalMeasurementsHeadingLabel.setVisible(false);
        dateOfOnset = addField(DATE_OF_ONSET, DateField.class);
        patientHaveFever = addField(PATIENT_HAVE_FEVER, NullableOptionGroup.class);
        DateField outcomeDate = addField(OUTCOME_DATE, DateField.class);
        TextField outcomePlaceComm = addField(OUTCOME_PLACE_COMM_VILLAGE, TextField.class);
        TextField hospitalNameService = addField(HOSPITAL_NAME_SERVICE, TextField.class);
        TextField placeOfFuneral = addField(PLACE_OF_FUNERAL_NAME_VILLAGE, TextField.class);

        setVisible(false, DATE_OF_ONSET, PATIENT_HAVE_FEVER, OUTCOME_DATE, OUTCOME_PLACE_COMM_VILLAGE, HOSPITAL_NAME_SERVICE, PLACE_OF_FUNERAL_NAME_VILLAGE);

        if (disease == Disease.MONKEYPOX) {
            setUpMonkeypoxVisibilities();
        }
        if (disease == Disease.AFP) {

            addField(FEVER_ONSET_PARALYSIS, NullableOptionGroup.class);
            addField(PROGRESSIVE_PARALYSIS, NullableOptionGroup.class);
            addField(DATE_ONSET_PARALYSIS, DateField.class);
            addField(PROGRESSIVE_FLACID_ACUTE, NullableOptionGroup.class);
            addField(ASSYMETRIC, NullableOptionGroup.class);

            OptionGroup siteOfParalysis = addField(SITE_OF_PARALYSIS, OptionGroup.class);
            CssStyles.style(siteOfParalysis, CssStyles.OPTIONGROUP_CHECKBOXES_HORIZONTAL);
            siteOfParalysis.setMultiSelect(true);

            siteOfParalysis.addItems(
                    Arrays.stream(InjectionSite.ParalysisSite())
                            .filter(c -> fieldVisibilityCheckers.isVisible(InjectionSite.class, c.name()))
                            .collect(Collectors.toList()));

            addField(PARALYSED_LIMB_SENSITIVE_TO_PAIN, OptionGroup.class);
            OptionGroup injectionSiteBeforeOnsetParalysis = addField(INJECTION_SITE_BEFORE_ONSET_PARALYSIS, OptionGroup.class);

			OptionGroup leftRightInjectionSite = addField(INJECTION_SITE, OptionGroup.class);
			CssStyles.style(leftRightInjectionSite, CssStyles.OPTIONGROUP_CHECKBOXES_HORIZONTAL);
			leftRightInjectionSite.setMultiSelect(true);

			List<InjectionSite> sortedInjectionSites = Arrays.stream(InjectionSite.values())
					.filter(x -> fieldVisibilityCheckers.isVisible(InjectionSite.class, x.name()))
					.sorted(Comparator.comparing(Enum::name))
					.collect(Collectors.toList());

			leftRightInjectionSite.addItems(new LinkedHashSet<>(sortedInjectionSites));



			leftRightInjectionSite.setVisible(false);
			FieldHelper.setVisibleWhen(injectionSiteBeforeOnsetParalysis, Arrays.asList(leftRightInjectionSite), Arrays.asList(YesNo.YES), true);

            addField(TRUEAFP, OptionGroup.class);
            TextArea provisionalDiagnosis = addField(PROVISONAL_DIAGNOSIS, TextArea.class);
            provisionalDiagnosis.setRows(4);

            clinicalMeasurementsHeadingLabel.setVisible(false);
		}
		if(disease == Disease.NEW_INFLUENZA){
			OptionGroup feverBodytemp = addField(FEVER_BODY_TEMP_GREATER, OptionGroup.class);
            dateOfOnset.setVisible(true);
            clinicalMeasurementsHeadingLabel.setVisible(false);
			setVisible(false, ONSET_DATE);
            FieldHelper.setVisibleWhen(feverBodytemp, Arrays.asList(temperature, temperatureSource), Arrays.asList(YesNo.YES), true);
        }

		FieldHelper.setVisibleWhen(getFieldGroup(), CONGENITAL_HEART_DISEASE_TYPE, CONGENITAL_HEART_DISEASE, Arrays.asList(SymptomState.YES), true);
		FieldHelper.setVisibleWhen(
			getFieldGroup(),
			CONGENITAL_HEART_DISEASE_DETAILS,
			CONGENITAL_HEART_DISEASE_TYPE,
			Arrays.asList(CongenitalHeartDiseaseType.OTHER),
			true);

		if (disease != Disease.TUBERCULOSIS) {
			FieldHelper.setVisibleWhen(
				getFieldGroup(),
				OTHER_CLINICAL_PRESENTATION_TEXT,
				OTHER_CLINICAL_PRESENTATION,
				Arrays.asList(SymptomState.YES),
				true);
		}

		if (isVisibleAllowed(getFieldGroup().getField(JAUNDICE_WITHIN_24_HOURS_OF_BIRTH))) {
			FieldHelper.setVisibleWhen(getFieldGroup(), JAUNDICE_WITHIN_24_HOURS_OF_BIRTH, JAUNDICE, Arrays.asList(SymptomState.YES), true);

		}

		if(disease == Disease.YELLOW_FEVER){
            setVisible(true, TEMPERATURE, TEMPERATURE_SOURCE);

		}

		if(disease == Disease.CSM){
			clinicalMeasurementsHeadingLabel.setVisible(false);

		}

		if (disease == Disease.UNSPECIFIED_VHF || disease == Disease.DENGUE) {


            clinicalMeasurementsHeadingLabel.setVisible(false);
            patientHaveFever.setVisible(true);
			dateOfOnset.setCaption("Date of onset for the fever");


			//Clean this code in branch and re-push
			outcome.removeItem(CaseOutcome.UNKNOWN);
			outcome.removeItem(CaseOutcome.NO_OUTCOME);
			outcome.removeItem(CaseOutcome.ON_TREATMENT);
			outcome.removeItem(CaseOutcome.RECOVERED);
			outcome.removeItem(CaseOutcome.REFERRED);
			outcome.removeItem(CaseOutcome.OTHER);

            outcome.addValueChangeListener(event -> {
                placeDeathHeadingLabel.setVisible(event.getProperty().getValue() == CaseOutcome.DECEASED);
            });
            FieldHelper.setVisibleWhen(outcome, Arrays.asList(outcomeDate, outcomePlaceComm, hospitalNameService, placeOfFuneral), Arrays.asList(CaseOutcome.DECEASED), true);
            FieldHelper.setVisibleWhen(patientHaveFever, Arrays.asList(dateOfOnset), Arrays.asList(YesNo.YES), true);

		}

		if(disease == Disease.FOODBORNE_ILLNESS){

			setFieldsVisible(true, symptomsOngoing, durationHours, nameOfHealthFacility);

            FieldHelper
                    .setVisibleWhen(symptomsOngoing, Arrays.asList(nameOfHealthFacility), Arrays.asList(YesNo.YES), true);
            FieldHelper
                    .setVisibleWhen(symptomsOngoing, Arrays.asList(durationHours), Arrays.asList(YesNo.NO), true);

            foodHistoryHeadingLabel.setVisible(true);
		}


        if (disease == Disease.MONKEYPOX) {
			createLabel(I18nProperties.getString(Strings.headingPatientStatus), H3, PATIENT_STATUS);
//            setVisible(false, OUTCOME);
            symptomsHeadingLabel.setVisible(true);
			setVisible(true, ONSET_DATE);
            tickSymptomField.setVisible(true);

			TextField symptomsSelectedOther = addField(SYMPTOMS_SELECTED_OTHER, TextField.class);
			symptomsSelectedOther.setVisible(false);

			tickSymptomField.addValueChangeListener(event -> {
				Set<SymptomsList> values = (Set<SymptomsList>) event.getProperty().getValue();

				boolean otherSelected = values != null && values.contains(SymptomsList.OTHER);
				symptomsSelectedOther.setVisible(otherSelected);
			});

            addField(DATE_OF_ONSET_RASH, DateField.class);
            tickRashCharacteristicsField.setVisible(true);

			TextField rashSymptomsOtherAreas = addField(RASH_SYMPTOMS_OTHER_AREAS, TextField.class);
			rashSymptomsOtherAreas.setVisible(false);

			tickRashCharacteristicsField.addValueChangeListener(event ->{
				Set<BodyPart> items = (Set<BodyPart>) event.getProperty().getValue();

				boolean otherSelected = items != null && items.contains(BodyPart.OTHER);
				rashSymptomsOtherAreas.setVisible(otherSelected);
			});

            addField(ARE_LESIONS_IN_SAME_STATE, NullableOptionGroup.class);
            addField(ARE_LESIONS_SAME_SIZE, NullableOptionGroup.class);
            addField(ARE_LESIONS_DEEP, NullableOptionGroup.class);
            addField(ARE_ULCERS_AMONG_LESIONS, NullableOptionGroup.class);

			ComboBox typeOfRash = addField(TYPE_OF_RASH, ComboBox.class);
			List<SymptomsList> validValues = Arrays.asList(SymptomsList.MACULAR, SymptomsList.MACULOPAPULAR, SymptomsList.VESICULAR, SymptomsList.PAPULAR, SymptomsList.PETECHIAL);
			FieldHelper.updateEnumData(typeOfRash, validValues);

			List<CaseOutcome> outcomes = Arrays.asList(CaseOutcome.ALIVE, CaseOutcome.DECEASED);
			FieldHelper.updateEnumData(outcome, outcomes);

			DateField dateOfDeath = addField(DATE_OF_DEATH, DateField.class);
			TextField placeOfField = addField(PLACE_OF_DEATH, TextField.class);

			setVisible(false, dateOfDeath, placeOfField);
			outcome.setCaption("Status of the Patient");

			FieldHelper.setVisibleWhen(
					getFieldGroup(),
					Arrays.asList(DATE_OF_DEATH, PLACE_OF_DEATH),
					OUTCOME,
					Arrays.asList(CaseOutcome.DECEASED),
					true
			);

		}

		setVisible(false,
				TUBERCULOSIS,
				ASPLENIA,
				HEPATITIS,
				DIABETES,
				HIV,
				HIV_ART,
				CHRONIC_LIVER_DISEASE,
				MALIGNANCY_CHEMOTHERAPY,
				CHRONIC_HEART_FAILURE,
				CHRONIC_PULMONARY_DISEASE,
				CHRONIC_KIDNEY_DISEASE,
				CHRONIC_NEUROLOGIC_CONDITION,
				DOWN_SYNDROME,
				CONGENITAL_SYPHILIS,
				IMMUNODEFICIENCY_OTHER_THAN_HIV,
				CARDIOVASCULAR_DISEASE_INCLUDING_HYPERTENSION,
				OBESITY,
				CURRENT_SMOKER,
				FORMER_SMOKER,
				ASTHMA,
				SICKLE_CELL_DISEASE,
				IMMUNODEFICIENCY_INCLUDING_HIV,
				LUNG_DISEASE,
				STROKE,
				CANCER);


		if (disease == Disease.CORONAVIRUS) {
			generalSymptomsHeadingLabel.setVisible(true);
			respiratorySymptomsHeadingLabel.setVisible(true);
			gastrointestinalSymptomsHeadingLabel.setVisible(true);
			otherSymptomsHeadingLabel.setVisible(true);
			healthConditionsForm.setVisible(true);
			healthConditionsForm.hideAllFields();
			healthConditionsForm.showForCovid19();
			setVisible(true, PREGNANT, POSTPARTUM);
			setVisible(true, TEMPERATURE, TEMPERATURE_SOURCE );
			setVisible(true,
					DIABETES,
					HIV,
					HIV_ART,
					CHRONIC_LIVER_DISEASE,
					CHRONIC_KIDNEY_DISEASE,
					CARDIOVASCULAR_DISEASE_INCLUDING_HYPERTENSION,
					LUNG_DISEASE,
					STROKE,
					CANCER);
			otherConditions.setVisible(true);
			healthConditionsHeadingLabel.setVisible(true);

		}

		onsetSymptom.addValueChangeListener(f -> {
			if (f.getProperty().getValue() == null
				&& !(symptomsContext != SymptomsContext.VISIT && DISEASES_REQUIRING_ONSET_DATE.contains(disease))) {
				setRequired(false, ONSET_DATE);
			}
		});

		if(disease == Disease.MEASLES) {
			FieldHelper.updateEnumData(outcome, Arrays.asList(CaseOutcome.ALIVE, CaseOutcome.DECEASED));
			outcome.setRequired(true);
			setRequired(true, LESIONS_ONSET_DATE);
		} else if(disease == Disease.CHOLERA) {
			FieldHelper.updateEnumData(outcome, Arrays.asList(CaseOutcome.ALIVE, CaseOutcome.DECEASED));
		}else if (disease == Disease.GUINEA_WORM) {
			addField(FIRST_SIGN_OR_SYMPTOMS_BEFORE_WORM, NullableOptionGroup.class);
			addField(FIRST_SIGN_OR_SYMPTOMS_BEFORE_WORM_OTHERS, TextField.class);
			FieldHelper.setVisibleWhen(getFieldGroup(), FIRST_SIGN_OR_SYMPTOMS_BEFORE_WORM_OTHERS, FIRST_SIGN_OR_SYMPTOMS_BEFORE_WORM, Arrays.asList(GuineaWormFirstSymptom.OTHER), true);
			addField(NUMBER_OF_WORMS, TextField.class);
			addField(DATE_FIRST_WORM_EMERGENCE, DateField.class);
			FieldHelper.setVisibleWhen(getFieldGroup(), FIRST_WORM_THIS_YEAR, EMERGENCE_OF_GUINEA_WORM, Arrays.asList(SymptomState.YES), true);
			FieldHelper.setVisibleWhen(getFieldGroup(), CASE_DETECTED_BEFORE_WORM_EMERGENCE, EMERGENCE_OF_GUINEA_WORM, Arrays.asList(SymptomState.YES), true);
			FieldHelper.setVisibleWhen(getFieldGroup(), NUMBER_OF_WORMS, EMERGENCE_OF_GUINEA_WORM, Arrays.asList(SymptomState.YES), true);
			FieldHelper.setVisibleWhen(getFieldGroup(), DATE_FIRST_WORM_EMERGENCE, EMERGENCE_OF_GUINEA_WORM, Arrays.asList(SymptomState.YES), true);
			setRequired(false, ONSET_DATE);
		}

		if (symptomsContext != SymptomsContext.CASE) {
			getFieldGroup().getField(PATIENT_ILL_LOCATION).setVisible(false);
		}

		symptomGroupVisibility();

		unexpectedBleeding.addValueChangeListener(e -> {
			// check the group items' visibility
			// based on unexpectedBleeding selection; depended symptoms should display, according to their group.
			// To update their group this is required here.
			symptomGroupVisibility();
		});

		if (isEditableAllowed(OTHER_HEMORRHAGIC_SYMPTOMS_TEXT)) {
			FieldHelper.setRequiredWhen(
				getFieldGroup(),
				getFieldGroup().getField(OTHER_HEMORRHAGIC_SYMPTOMS),
				Arrays.asList(OTHER_HEMORRHAGIC_SYMPTOMS_TEXT),
				Arrays.asList(SymptomState.YES),
				disease);
		}
		if (isEditableAllowed(OTHER_NON_HEMORRHAGIC_SYMPTOMS_TEXT)) {
			FieldHelper.setRequiredWhen(
				getFieldGroup(),
				getFieldGroup().getField(OTHER_NON_HEMORRHAGIC_SYMPTOMS),
				Arrays.asList(OTHER_NON_HEMORRHAGIC_SYMPTOMS_TEXT),
				Arrays.asList(SymptomState.YES),
				disease);
		}
		if (isEditableAllowed(OTHER_COMPLICATIONS_TEXT)) {
			FieldHelper.setRequiredWhen(
				getFieldGroup(),
				getFieldGroup().getField(OTHER_COMPLICATIONS),
				Arrays.asList(OTHER_COMPLICATIONS_TEXT),
				Arrays.asList(SymptomState.YES),
				disease);
		}
		Set<Disease> includedDiseases = new HashSet<>(Arrays.asList(Disease.YELLOW_FEVER, Disease.UNSPECIFIED_VHF, Disease.CSM, Disease.NEW_INFLUENZA, Disease.CORONAVIRUS));

		if (disease != Disease.TUBERCULOSIS) {
			if (isEditableAllowed(OTHER_CLINICAL_PRESENTATION)) {
				FieldHelper.setRequiredWhen(
					getFieldGroup(),
					getFieldGroup().getField(OTHER_CLINICAL_PRESENTATION),
					Arrays.asList(OTHER_CLINICAL_PRESENTATION_TEXT),
					Arrays.asList(SymptomState.YES),
					disease);
			}
		}

		FieldHelper.setRequiredWhen(getFieldGroup(), getFieldGroup().getField(LESIONS), lesionsFieldIds, Arrays.asList(SymptomState.YES), disease);

		FieldHelper
			.setRequiredWhen(getFieldGroup(), getFieldGroup().getField(LESIONS_ALL_OVER_BODY), lesionsFieldIds, Arrays.asList(Boolean.TRUE), disease);

		addListenerForOnsetFields(onsetSymptom, onsetDateField);

		clearAllButton = ButtonHelper.createButton(Captions.actionClearAll, event -> {
			unconditionalSymptomFieldIds.forEach(this::safeClearField);
			conditionalBleedingSymptomFieldIds.forEach(this::safeClearField);
			lesionsFieldIds.forEach(this::safeClearField);
			lesionsLocationFieldIds.forEach(this::safeClearField);
			monkeypoxImageFieldIds.forEach(this::safeClearField);
			YES_NO_UNKNOWN_SYMPTOM_FIELD_IDS.forEach(this::safeClearField);
			COMBO_BOX_FIELDS.forEach(this::safeClearField);
		}, ValoTheme.BUTTON_LINK);

		setEmptyToNoButton = createButtonSetClearedToSymptomState(Captions.symptomsSetClearedToNo, SymptomState.NO);
		clearAllButton.setVisible(false);
		setEmptyToNoButton.setVisible(false);

		if (includedDiseases.contains(disease)) {
			clearAllButton.setVisible(true);
			setEmptyToNoButton.setVisible(true);
			symptomsHint.setVisible(true);
		}

		Label complicationsHeading = new Label(I18nProperties.getString(Strings.headingComplications));
		CssStyles.style(complicationsHeading, CssStyles.H3);

		if (disease != Disease.CONGENITAL_RUBELLA && disease != Disease.MONKEYPOX && !isConfiguredServer("de")) {
			getContent().addComponent(complicationsHeading, COMPLICATIONS_HEADING);
		}

		HorizontalLayout buttonsLayout = new HorizontalLayout();
		buttonsLayout.addStyleName("move-to-left");
		buttonsLayout.addComponent(clearAllButton);
		buttonsLayout.addComponent(setEmptyToNoButton);
		buttonsLayout.setDefaultComponentAlignment(Alignment.MIDDLE_LEFT);
		buttonsLayout.setMargin(new MarginInfo(true, true, true, false));

		getContent().addComponent(buttonsLayout, BUTTONS_LOC);

		if (feverField.isVisible()) {
			temperature.addValueChangeListener(e -> {
				toggleFeverComponentError(feverField, temperature);
			});
			feverField.addValueChangeListener(e -> {
				toggleFeverComponentError(feverField, temperature);
			});
		}

		boolean isComplicationsHeadingVisible = false;
		for (String complicationField : complicationsFieldIds) {
			if (getFieldGroup().getField(complicationField).isVisible()) {
				isComplicationsHeadingVisible = true;
			}
		}
		complicationsHeading.setVisible(isComplicationsHeadingVisible);

		// Set signs and symptoms heading visibility based on disease
		signsAndSymptomsHeadingLabel.setVisible(!CLINICAL_SIGNS_AND_SYMPTOMS_HIDE_DISEASES.contains(disease));

		if (Disease.INVASIVE_MENINGOCOCCAL_INFECTION == disease) {
			getField(SHOCK).setCaption(I18nProperties.getCaption(Captions.Symptoms_imi_shock));
			getField(PNEUMONIA_CLINICAL_OR_RADIOLOGIC).setCaption(I18nProperties.getCaption(Captions.Symptoms_imi_pneumoniaClinicalOrRadiologic));
		} else if (Disease.INVASIVE_PNEUMOCOCCAL_INFECTION == disease) {
			getField(PNEUMONIA_CLINICAL_OR_RADIOLOGIC).setCaption(I18nProperties.getCaption(Captions.Symptoms_ipi_pneumoniaClinicalOrRadiologic));
		}

		if (symptomsContext == SymptomsContext.CASE && caze != null && caze.getDisease() == Disease.PLAGUE) {
			getField(CHEST_PAIN).setVisible(PlagueType.PNEUMONIC == caze.getPlagueType());
		}

		if (isConfiguredServer(CountryHelper.COUNTRY_CODE_LUXEMBOURG) && isVisibleAllowed(SKIN_RASH_ONSET_DATE)) {
			FieldHelper.setVisibleWhen(getFieldGroup(), SKIN_RASH_ONSET_DATE, SKIN_RASH, Arrays.asList(SymptomState.YES), true);
		}
		if (FacadeProvider.getConfigFacade().isConfiguredCountry(CountryHelper.COUNTRY_CODE_LUXEMBOURG) && disease == Disease.TUBERCULOSIS) {
			Label localisationHeadingLabel = createLabel(I18nProperties.getString(Strings.headingLocalisation), H3, LOCALISATION_HEADING_LOC);

			clinicalPresentationHeadingLabel.setVisible(true);
			clinicalMeasurementsHeadingLabel.setVisible(false);
			signsAndSymptomsHeadingLabel.setVisible(false);
			respiratorySymptomsHeadingLabel.setVisible(false);
			symptomsHint.setVisible(false);
			clearAllButton.setVisible(false);
			setEmptyToNoButton.setVisible(false);
			onsetSymptom.setVisible(false);

			ComboBox diagnosisField = addField(DIAGNOSIS, ComboBox.class);

			ComboBox majorSiteField = new ComboBox();
			majorSiteField.addItems(InfectionSite.filter(disease, true, false));
			majorSiteField.setCaption(I18nProperties.getCaption(Captions.Symptoms_majorSite));
			addField(MAJOR_SITE, majorSiteField);

			ComboBox minorSiteField = new ComboBox();
			minorSiteField.addItems(InfectionSite.filter(disease, false, true));
			minorSiteField.setCaption(I18nProperties.getCaption(Captions.Symptoms_minorSite));
			addField(MINOR_SITE, minorSiteField);

			addField(OTHER_MAJOR_SITE_DETAILS, TextField.class);
			addField(OTHER_MINOR_SITE_DETAILS, TextField.class);

			FieldHelper.setVisibleWhen(getFieldGroup(), OTHER_MAJOR_SITE_DETAILS, MAJOR_SITE, Arrays.asList(InfectionSite.OTHER), true);
			FieldHelper.setVisibleWhen(getFieldGroup(), OTHER_MINOR_SITE_DETAILS, MINOR_SITE, Arrays.asList(InfectionSite.OTHER), true);

			FieldHelper.setVisibleWhen(getFieldGroup(), MAJOR_SITE, DIAGNOSIS, Arrays.asList(DiagnosisType.EXTRAPULMONARY), true);

			addField(DATE_OF_ONSET_KNOWN, OptionGroup.class);

			FieldHelper.setEnabledWhen(getFieldGroup(), DATE_OF_ONSET_KNOWN, YesNoUnknown.YES, ONSET_DATE, true);

			ComboBox clinicalPresentationStatusField = addField(CLINICAL_PRESENTATION_STATUS, ComboBox.class);
			clinicalPresentationStatusField.setItemCaptionMode(AbstractSelect.ItemCaptionMode.EXPLICIT_DEFAULTS_ID);
			clinicalPresentationStatusField
				.setItemCaption(ClinicalPresentationStatus.COMPATIBLE, ClinicalPresentationStatus.COMPATIBLE.buildCaption(disease.toShortString()));
			getFieldGroup().getField(OTHER_CLINICAL_PRESENTATION_TEXT).setVisible(true);

			// #14029: Complications is not relevant for TB
			complicationsHeading.setVisible(false);
		}

		parentTimeOffWorkField.addValueChangeListener(e -> {
			if (!parentTimeOffWorkField.isVisible()) {
				return;
			}
			final boolean isParentTimeOffWorkYes = YesNoUnknown.YES.equals(FieldHelper.getNullableSourceFieldValue(parentTimeOffWorkField));
			timeOffWorkDaysField.setVisible(isParentTimeOffWorkYes);
			timeOffWorkDaysField.setValue(isParentTimeOffWorkYes ? timeOffWorkDaysField.getValue() : null);
		});

		// Change captions for giardiasis and Cryptosporidiosis
		if (isParasiticInfectiousDiseases) {
			parentTimeOffWorkField.setCaption(I18nProperties.getCaption(Captions.Symptoms_timeOffWorkOrSchool));
			timeOffWorkDaysField.setCaption(I18nProperties.getCaption(Captions.Symptoms_timeOffWorkDays_giardiasis));
			getField(OTHER_COMPLICATIONS).setCaption(I18nProperties.getCaption(Captions.Symptoms_otherComplications_CryptoGiardia));
			getField(OTHER_COMPLICATIONS_TEXT).setCaption(I18nProperties.getCaption(Captions.Symptoms_otherComplicationsText_CryptoGiardia));
		}

		// temperature and its source hide for LUX's Dengue and for Tuberculosis (#14029)
		boolean hideTemperature = isLuxDengue || disease == Disease.TUBERCULOSIS;
		temperature.setVisible(!hideTemperature);
		getField(TEMPERATURE_SOURCE).setVisible(!hideTemperature);

		DateComparisonValidator.addStartEndValidators(onsetDateField, getField(OFFSET_DATE));

		// Navigate to hospitalization view when overnight stay required is set to yes
		overNightStayRequiredField.addValueChangeListener(e -> {
			if (isListenerAction) {
				final boolean isOvernightStayRequiredYes =
					SymptomState.YES.equals(FieldHelper.getNullableSourceFieldValue(overNightStayRequiredField));
				if (isOvernightStayRequiredYes) {
					ControllerProvider.getCaseController().navigateToView(HospitalizationView.VIEW_NAME, caze.getUuid(), null);
				}
			}
			isListenerAction = true;
		});

		FieldHelper.setVisibleWhen(getFieldGroup(), WEIGHT_LOSS_AMOUNT, WEIGHT_LOSS, Arrays.asList(SymptomState.YES), true);
		FieldHelper.setVisibleWhen(getFieldGroup(), DURATION_OF_SYMPTOMS, SYMPTOM_CURRENT_STATUS, Arrays.asList(SymptomState.YES), true);
		FieldHelper
			.setVisibleWhen(getFieldGroup(), OTHER_NEUROLOGICAL_SYMPTOMS_TEXT, OTHER_NEUROLOGICAL_SYMPTOMS, Arrays.asList(YesNoUnknown.YES), true);
		FieldHelper
			.setVisibleWhen(getFieldGroup(), CLINICAL_MANIFESTATION_TEXT, CLINICAL_MANIFESTATION, Arrays.asList(ClinicalManifestation.OTHER), true);
	}

	private void symptomGroupVisibility() {
		// #14029: The TB custom layout renders its @SymptomGrouping(OTHER) fields elsewhere
		// (glasgowComaScale under Clinical Measurements, otherClinicalPresentationText under Clinical
		// Presentation), so the OTHER section is always empty for TB - keep its heading hidden.
		boolean isLuxTuberculosis =
			FacadeProvider.getConfigFacade().isConfiguredCountry(CountryHelper.COUNTRY_CODE_LUXEMBOURG) && disease == Disease.TUBERCULOSIS;
		symptomGroupMap.forEach((location, strings) -> {
			final Component groupLabel = getContent().getComponent(location);
			if (isLuxTuberculosis && OTHER_SIGNS_AND_SYMPTOMS_HEADING_LOC.equals(location)) {
				groupLabel.setVisible(false);
				return;
			}
			final Optional<String> groupHasVisibleSymptom =
				strings.stream().filter(s -> getFieldGroup().getField(s) != null && getFieldGroup().getField(s).isVisible()).findAny();
			if (!groupHasVisibleSymptom.isPresent()) {
				groupLabel.setVisible(false);
			} else {
				groupLabel.setVisible(true);
			}
		});
	}


	private void toggleFeverComponentError(NullableOptionGroup feverField, ComboBox temperatureField) {
		Float temperatureValue = (Float) temperatureField.getValue();
		SymptomState feverValue = (SymptomState) feverField.getNullableValue();

		if (temperatureValue != null && temperatureValue >= 38.0f && feverValue != SymptomState.YES) {
			setFeverComponentError(feverField, true);
		} else if (temperatureValue != null && temperatureValue < 38.0f && feverValue != SymptomState.NO) {
			setFeverComponentError(feverField, false);
		} else {
			feverField.setComponentError(null);
		}
	}

	private void setFeverComponentError(NullableOptionGroup feverField, boolean feverSuggested) {
		feverField.setComponentError(new ErrorMessage() {

			@Override
			public ErrorLevel getErrorLevel() {
				return ErrorLevel.INFO;
			}

			@Override
			public String getFormattedHtmlMessage() {
				return I18nProperties.getValidationError(
					feverSuggested ? Validations.feverTemperatureAboveThreshold : Validations.feverTemperatureBelowThreshold,
					I18nProperties.getPrefixCaption(SymptomsDto.I18N_PREFIX, FEVER));
			}
		});
	}

	private Label createLabel(String text, String h4, String location) {
		final Label label = new Label(text);
		label.setId(text);
		label.addStyleName(h4);
		getContent().addComponent(label, location);
		return label;
	}

	public void setOnsetDateFieldValidation(boolean onsetDateFieldValidation) {
		if (symptomsContext == SymptomsContext.VISIT) {
			updateOnsetDateRequiredForVisit(onsetDateFieldValidation);
		} else if (DISEASES_REQUIRING_ONSET_DATE.contains(disease)) {
			// For case forms requiring onset date, always maintain required status
			setRequired(true, ONSET_DATE);
		} else {
			setRequired(onsetDateFieldValidation, ONSET_DATE);
		}
	}

	private void updateOnsetDateRequiredForVisit(boolean cooperative) {
		boolean anySymptomYes = isAnySymptomSetToYes(getFieldGroup(), unconditionalSymptomFieldIds, Arrays.asList(SymptomState.YES));
		setRequired(cooperative && anySymptomYes, ONSET_DATE);
	}

	@Override
	protected String createHtmlLayout() {
		String SELECTED_HTML_LAYOUT = "";

			if (caze == null) {
				return HTML_LAYOUT;
			}

			switch (caze.getDisease()) {
				case GUINEA_WORM:
					SELECTED_HTML_LAYOUT = GUINEA_WORM_LAYOUT;
					break;
				case MEASLES:
					SELECTED_HTML_LAYOUT = MEASLES_LAYOUT;
					break;
				case NEONATAL_TETANUS:
					SELECTED_HTML_LAYOUT = NNT_LAYOUT;
					break;
				case CHOLERA:
					SELECTED_HTML_LAYOUT = CHOLERA_LAYOUT;
					break;
				case AFP:
					SELECTED_HTML_LAYOUT = AFP_LAYOUT;
					break;
				case MONKEYPOX:
					SELECTED_HTML_LAYOUT = MPOX_LAYOUT;
					break;
				default:
					SELECTED_HTML_LAYOUT = HTML_LAYOUT;
					break;
			}

			if (FacadeProvider.getConfigFacade().isConfiguredCountry(CountryHelper.COUNTRY_CODE_LUXEMBOURG)
				&& disease == Disease.TUBERCULOSIS) {
				SELECTED_HTML_LAYOUT = SELECTED_HTML_LAYOUT
					.replace("location='" + ONSET_DATE + "'", "location=''")
					.replace("location='" + TUBERCULOSIS_ONSET_DATE_LOC + "'", "location='" + ONSET_DATE + "'")
					.replace("location='" + OTHER_CLINICAL_PRESENTATION_TEXT + "'", "location=''")
					.replace("location='" + TUBERCULOSIS_CLINICAL_PRESENTATION_DETAILS_LOC + "'", "location='" + OTHER_CLINICAL_PRESENTATION_TEXT + "'")
					.replace("class='vspace-3'", "");
			}
			return SELECTED_HTML_LAYOUT;

	}

	public void initializeSymptomRequirementsForVisit(NullableOptionGroup visitStatus) {
		addSoftRequiredStyleWhenSymptomaticAndCooperative(
			getFieldGroup(),
			ONSET_DATE,
			unconditionalSymptomFieldIds,
			Arrays.asList(SymptomState.YES),
			visitStatus);
		addSoftRequiredStyleWhenSymptomaticAndCooperative(
			getFieldGroup(),
			ONSET_SYMPTOM,
			unconditionalSymptomFieldIds,
			Arrays.asList(SymptomState.YES),
			visitStatus);
		boolean cooperative = visitStatus != null && FieldHelper.getNullableSourceFieldValue(visitStatus) == VisitStatus.COOPERATIVE;
		updateOnsetDateRequiredForVisit(cooperative);
	}

	@Override
	public void setValue(SymptomsDto newFieldValue) throws ReadOnlyException, ConversionException {
		super.setValue(newFieldValue);

		initializeSymptomRequirementsForCase();
	}

	private void initializeSymptomRequirementsForCase() {
		addSoftRequiredStyleWhenSymptomaticAndCooperative(
			getFieldGroup(),
			ONSET_DATE,
			unconditionalSymptomFieldIds,
			Arrays.asList(SymptomState.YES),
			null);
		addSoftRequiredStyleWhenSymptomaticAndCooperative(
			getFieldGroup(),
			ONSET_SYMPTOM,
			unconditionalSymptomFieldIds,
			Arrays.asList(SymptomState.YES),
			null);
		addSoftRequiredStyleWhenSymptomaticAndCooperative(
			getFieldGroup(),
			PATIENT_ILL_LOCATION,
			unconditionalSymptomFieldIds,
			Arrays.asList(SymptomState.YES),
			null);
	}

	/**
	 * Sets the fields defined by the ids contained in sourceValues to required when the person is symptomatic
	 * and - if a visit is processed - cooperative. When this method is called from within a case, it needs to
	 * be called with visitStatusField set to null in order to ignore the visit status requirement.
	 */
	@SuppressWarnings("rawtypes")
	private void addSoftRequiredStyleWhenSymptomaticAndCooperative(
		FieldGroup fieldGroup,
		Object targetPropertyId,
		List<String> sourcePropertyIds,
		List<Object> sourceValues,
		NullableOptionGroup visitStatusField) {

		for (Object sourcePropertyId : sourcePropertyIds) {
			Field sourceField = fieldGroup.getField(sourcePropertyId);
			if (sourceField instanceof AbstractField<?>) {
				((AbstractField) sourceField).setImmediate(true);
			}
		}

		// Initialize
		final Field targetField = fieldGroup.getField(targetPropertyId);
		if (!targetField.isVisible()) {
			return;
		}

		// For case forms requiring onset date, always maintain soft-required; visits follow symptom Yes + cooperative
		if (targetPropertyId.equals(ONSET_DATE)
			&& DISEASES_REQUIRING_ONSET_DATE.contains(disease)
			&& symptomsContext != SymptomsContext.VISIT) {
			FieldHelper.addSoftRequiredStyle(targetField);
			return;
		}

		if (visitStatusField != null) {
			if (isAnySymptomSetToYes(fieldGroup, sourcePropertyIds, sourceValues)
				&& FieldHelper.getNullableSourceFieldValue(visitStatusField) == VisitStatus.COOPERATIVE) {
				FieldHelper.addSoftRequiredStyle(targetField);
			} else {
				FieldHelper.removeSoftRequiredStyle(targetField);
			}
		} else {
			if (isAnySymptomSetToYes(fieldGroup, sourcePropertyIds, sourceValues)) {
				FieldHelper.addSoftRequiredStyle(targetField);
			} else {
				FieldHelper.removeSoftRequiredStyle(targetField);
			}
		}

		// Add listeners
		for (Object sourcePropertyId : sourcePropertyIds) {
			Field sourceField = fieldGroup.getField(sourcePropertyId);
			sourceField.addValueChangeListener(event -> {
				if (targetPropertyId.equals(ONSET_DATE)
					&& DISEASES_REQUIRING_ONSET_DATE.contains(disease)
					&& symptomsContext != SymptomsContext.VISIT) {
					FieldHelper.addSoftRequiredStyle(targetField);
					return;
				}

				if (visitStatusField != null) {
					boolean cooperative = FieldHelper.getNullableSourceFieldValue(visitStatusField) == VisitStatus.COOPERATIVE;
					boolean anyYes = isAnySymptomSetToYes(fieldGroup, sourcePropertyIds, sourceValues);
					if (anyYes && cooperative) {
						FieldHelper.addSoftRequiredStyle(targetField);
					} else {
						FieldHelper.removeSoftRequiredStyle(targetField);
					}
					if (targetPropertyId.equals(ONSET_DATE) && symptomsContext == SymptomsContext.VISIT) {
						setRequired(cooperative && anyYes, ONSET_DATE);
					}
				} else {
					if (isAnySymptomSetToYes(fieldGroup, sourcePropertyIds, sourceValues)) {
						FieldHelper.addSoftRequiredStyle(targetField);
					} else {
						FieldHelper.removeSoftRequiredStyle(targetField);
					}
				}
			});
		}

		if (visitStatusField != null) {
			visitStatusField.addValueChangeListener((ValueChangeListener) event -> {
				if (targetPropertyId.equals(ONSET_DATE)
					&& DISEASES_REQUIRING_ONSET_DATE.contains(disease)
					&& symptomsContext != SymptomsContext.VISIT) {
					FieldHelper.addSoftRequiredStyle(targetField);
					return;
				}

				boolean cooperative = FieldHelper.getNullableSourceFieldValue(visitStatusField) == VisitStatus.COOPERATIVE;
				boolean anyYes = isAnySymptomSetToYes(fieldGroup, sourcePropertyIds, sourceValues);
				if (anyYes && cooperative) {
					FieldHelper.addSoftRequiredStyle(targetField);
				} else {
					FieldHelper.removeSoftRequiredStyle(targetField);
				}
				if (targetPropertyId.equals(ONSET_DATE) && symptomsContext == SymptomsContext.VISIT) {
					setRequired(cooperative && anyYes, ONSET_DATE);
				}
			});
		}
	}

	/**
	 * Returns true if the value of any field associated with the sourcePropertyIds
	 * is set to one of the values contained in sourceValues.
	 *
	 * @param fieldGroup
	 * @param sourcePropertyIds
	 * @param sourceValues
	 * @return
	 */
	@SuppressWarnings("rawtypes")
	public boolean isAnySymptomSetToYes(FieldGroup fieldGroup, List<String> sourcePropertyIds, List<Object> sourceValues) {

		for (Object sourcePropertyId : sourcePropertyIds) {
			Field sourceField = fieldGroup.getField(sourcePropertyId);
			if (sourceValues.contains(FieldHelper.getNullableSourceFieldValue(sourceField))) {
				return true;
			}
		}

		return false;
	}

	public boolean isAnySymptomVisible(FieldGroup fieldGroup, List<String> sourcePropertyIds, List<Object> sourceValues) {
		return true;
	}

	@SuppressWarnings("rawtypes")
	private void addListenerForOnsetFields(ComboBox onsetSymptom, DateField onsetDateField) {
		List<String> allPropertyIds =
			Stream.concat(unconditionalSymptomFieldIds.stream(), conditionalBleedingSymptomFieldIds.stream()).collect(Collectors.toList());
		allPropertyIds.add(LESIONS_THAT_ITCH);
		allPropertyIds.add(OTHER_COMPLICATIONS_TEXT);
		allPropertyIds.add(OTHER_NEUROLOGICAL_SYMPTOMS_TEXT);
		for (Object sourcePropertyId : allPropertyIds) {
			Field sourceField = getFieldGroup().getField(sourcePropertyId);
			sourceField.addValueChangeListener(event -> {
				if (FieldHelper.getNullableSourceFieldValue(sourceField) == SymptomState.YES) {
					onsetSymptom.addItem(sourceField.getCaption());
					onsetDateField.setEnabled(true);
				} else {
					onsetSymptom.removeItem(sourceField.getCaption());
					final Date onsetDate = getValue().getOnsetDate();
					boolean isOnsetDateFieldEnabled = isAnySymptomSetToYes(getFieldGroup(), allPropertyIds, Arrays.asList(SymptomState.YES));
					onsetDateField.setEnabled(isOnsetDateFieldEnabled || !onsetSymptom.isVisible());
					if (onsetDate != null) {
						onsetDateField.setValue(onsetDate);
					} else if (!isOnsetDateFieldEnabled) {
						onsetDateField.setValue(null);
					}
				}
				boolean hasOnsetSymptoms = !onsetSymptom.getItemIds().isEmpty();
				onsetSymptom.setVisible(hasOnsetSymptoms);
				onsetSymptom.setEnabled(hasOnsetSymptoms);
				if (caseSymptomSideViewComponent != null) {
					caseSymptomSideViewComponent.toggleComplicationSymptom(sourceField);
					caseSymptomSideViewComponent.refreshLayout();
				}
				DateField offsetDate = getField(OFFSET_DATE);
				offsetDate.setEnabled(hasOnsetSymptoms);
				if (!hasOnsetSymptoms) {
					offsetDate.clear();
				} else {
					ComboBox clinicalManifestation = getField(CLINICAL_MANIFESTATION);
					if (clinicalManifestation.isVisible() && clinicalManifestation.getValue() == null) {
						clinicalManifestation.setValue(ClinicalManifestation.SIGN_OF_SEVERITY);
					}
				}

			});
		}
		if (disease == Disease.TUBERCULOSIS || disease == Disease.PERTUSSIS
			|| disease == Disease.INVASIVE_MENINGOCOCCAL_INFECTION
			|| disease == Disease.INVASIVE_PNEUMOCOCCAL_INFECTION) {
		onsetSymptom.setEnabled(false); // will be updated by listener if needed

		// make onsetDate editable for diseases that have no symptoms (a.k. no first symptom)
		onsetDateField.setEnabled(!onsetSymptom.isVisible());
		} else {
		onsetSymptom.setEnabled(true); // will be updated by listener if needed
		boolean anySymptomYes = isAnySymptomSetToYes(getFieldGroup(), allPropertyIds, Arrays.asList(SymptomState.YES));
		onsetDateField.setEnabled(anySymptomYes); // will be updated by listener if needed
		}

	}


	private void setUpMonkeypoxVisibilities() {
		// Monkeypox picture resemblance fields
		FieldHelper.setVisibleWhen(getFieldGroup(), monkeypoxImageFieldIds, RASHES, Arrays.asList(SymptomState.YES), true);

		// Set up images
		Image lesionsImg1 = new Image(null, new ThemeResource("img/monkeypox-lesions-1.png"));
		CssStyles.style(lesionsImg1, VSPACE_3);
		Image lesionsImg2 = new Image(null, new ThemeResource("img/monkeypox-lesions-2.png"));
		CssStyles.style(lesionsImg2, VSPACE_3);
		Image lesionsImg3 = new Image(null, new ThemeResource("img/monkeypox-lesions-3.png"));
		CssStyles.style(lesionsImg3, VSPACE_3);
		Image lesionsImg4 = new Image(null, new ThemeResource("img/monkeypox-lesions-4.png"));
		CssStyles.style(lesionsImg4, VSPACE_3);
		VerticalLayout hl = new VerticalLayout();

		hl.addComponents(getContent().getComponent(LESIONS_RESEMBLE_IMG1), lesionsImg1);
		getContent().addComponent(hl, LESIONS_RESEMBLE_IMG1);

		VerticalLayout hl1 = new VerticalLayout();

		hl1.addComponents(getContent().getComponent(LESIONS_RESEMBLE_IMG2), lesionsImg2);
		getContent().addComponent(hl1, LESIONS_RESEMBLE_IMG2);

		VerticalLayout hl3 = new VerticalLayout();

		hl3.addComponents(getContent().getComponent(LESIONS_RESEMBLE_IMG3), lesionsImg3);
		getContent().addComponent(hl3, LESIONS_RESEMBLE_IMG3);

		VerticalLayout hl4 = new VerticalLayout();

		hl4.addComponents(getContent().getComponent(LESIONS_RESEMBLE_IMG4), lesionsImg4);
		getContent().addComponent(hl4, LESIONS_RESEMBLE_IMG4);

		List<String> monkeypoxImages = Arrays.asList(LESIONS_RESEMBLE_IMG1, LESIONS_RESEMBLE_IMG2, LESIONS_RESEMBLE_IMG3, LESIONS_RESEMBLE_IMG4);

		// Set up initial visibility
		boolean lesionsSetToYes = FieldHelper.getNullableSourceFieldValue(getFieldGroup().getField(RASHES)) == SymptomState.YES;
		for (String monkeypoxImage : monkeypoxImages) {
			getContent().getComponent(monkeypoxImage).setVisible(lesionsSetToYes);
		}



		// Set up image visibility listener
		getFieldGroup().getField(RASHES).addValueChangeListener(e -> {
			for (String monkeypoxImage : monkeypoxImages) {
				getContent().getComponent(monkeypoxImage)
					.setVisible(FieldHelper.getNullableSourceFieldValue((Field) e.getProperty()) == SymptomState.YES);
			}
		});
	}

	public List<String> getUnconditionalSymptomFieldIds() {
		return unconditionalSymptomFieldIds;
	}

	public Button createButtonSetClearedToSymptomState(String caption, SymptomState symptomState) {

		return ButtonHelper.createButton(caption, event -> {
			for (Object symptomId : unconditionalSymptomFieldIds) {
				Field<Object> symptom = (Field<Object>) getFieldGroup().getField(symptomId);
				if (symptom.isVisible() && (Set.class.isAssignableFrom(symptom.getValue().getClass()) && ((Set) symptom.getValue()).isEmpty())) {
					Set<SymptomState> value = (Set<SymptomState>) symptom.getValue();
					value.add(symptomState);
					symptom.setValue(value);
				}
			}
			for (Object symptomId : conditionalBleedingSymptomFieldIds) {
				Field<Object> symptom = (Field<Object>) getFieldGroup().getField(symptomId);
				if (symptom.isVisible() && (Set.class.isAssignableFrom(symptom.getValue().getClass()) && ((Set) symptom.getValue()).isEmpty())) {
					Set<SymptomState> value = (Set<SymptomState>) symptom.getValue();
					value.add(symptomState);
					symptom.setValue(value);
				}
			}
			for (Object symptomId : lesionsFieldIds) {
				Field<Object> symptom = (Field<Object>) getFieldGroup().getField(symptomId);
				if (symptom.isVisible()) {
					if (symptom.isRequired() && symptom.getValue() == null) {
						symptom.setValue(symptomState);
					} else if (Set.class.isAssignableFrom(symptom.getValue().getClass()) && ((Set) symptom.getValue()).isEmpty()) {
						Set<SymptomState> value = (Set<SymptomState>) symptom.getValue();
						value.add(symptomState);
						symptom.setValue(value);
					}
				}
			}
			for (Object symptomId : monkeypoxImageFieldIds) {
				Field<Object> symptom = (Field<Object>) getFieldGroup().getField(symptomId);
				if (symptom.isVisible()) {
					if (symptom.isRequired() && symptom.getValue() == null) {
						symptom.setValue(symptomState);
					} else if (Set.class.isAssignableFrom(symptom.getValue().getClass()) && ((Set) symptom.getValue()).isEmpty()) {
						Set<SymptomState> value = (Set<SymptomState>) symptom.getValue();
						value.add(symptomState);
						symptom.setValue(value);
					}
				}
			}
			// Clear YesNoUnknown fields - map SymptomState to YesNoUnknown
			YesNoUnknown yesNoValue;
			switch (symptomState) {
				case YES:
					yesNoValue = YesNoUnknown.YES;
					break;
				case NO:
					yesNoValue = YesNoUnknown.NO;
					break;
				default:
					yesNoValue = YesNoUnknown.UNKNOWN;
					break;

			}
			YES_NO_UNKNOWN_SYMPTOM_FIELD_IDS.forEach(symptomId -> {
				final Field<Object> field = (Field<Object>) getFieldGroup().getField(symptomId);
				// quit early if the field is not supposed to be set
				if (field == null) {
					return;
				}
				if (!field.isVisible()) {
					return;
				}
				if (field.isReadOnly()) {
					return;
				}

				final Object value = field.getValue();
				final Set<?> valueSet = value instanceof Set ? (Set<?>) value : null;

				// non empty value within a set
				if (valueSet != null && !valueSet.isEmpty()) {
					return;
				}

				// non empty raw value
				if (valueSet == null && value != null) {
					return;
				}

				// if we have a set as value, add the new value
				if (valueSet != null) {
					safeSetFieldValue(field, Collections.singleton(yesNoValue));
					return;
				}

				// we have a raw value, set it
				safeSetFieldValue(field, yesNoValue);

			});
		}, ValoTheme.BUTTON_LINK);
	}

	// Diseases that require onset date validation
	private static final Set<Disease> DISEASES_REQUIRING_ONSET_DATE = new HashSet<>(Arrays.asList(
		Disease.YELLOW_FEVER,
		Disease.NEONATAL_TETANUS,
		Disease.IMMEDIATE_CASE_BASED_FORM_OTHER_CONDITIONS,
		Disease.CSM,
		Disease.CORONAVIRUS,
		Disease.CHOLERA,
		Disease.UNSPECIFIED_VHF,
        Disease.MONKEYPOX
	));


	public void setCaseSymptomSideViewComponent(CaseSymptomSideViewComponent caseSymptomSideViewComponent) {
		this.caseSymptomSideViewComponent = caseSymptomSideViewComponent;
	}

}
