//person editform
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
package de.symeda.sormas.ui.person;

import static de.symeda.sormas.ui.utils.CssStyles.*;
import static de.symeda.sormas.ui.utils.LayoutUtil.divsCss;
import static de.symeda.sormas.ui.utils.LayoutUtil.fluidColumnLocCss;
import static de.symeda.sormas.ui.utils.LayoutUtil.fluidRow;
import static de.symeda.sormas.ui.utils.LayoutUtil.fluidRowLocs;
import static de.symeda.sormas.ui.utils.LayoutUtil.loc;
import static de.symeda.sormas.ui.utils.LayoutUtil.oneOfFourCol;
import static de.symeda.sormas.ui.utils.LayoutUtil.oneOfTwoCol;
import static de.symeda.sormas.ui.utils.LayoutUtil.*;

import java.time.Month;
import java.util.*;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;


import java.util.stream.Collectors;
import java.util.concurrent.atomic.AtomicBoolean;

import com.vaadin.v7.ui.*;
import de.symeda.sormas.api.caze.CaseOrigin;
import de.symeda.sormas.api.customizableenum.CustomizableEnumType;
import de.symeda.sormas.api.hospitalization.SymptomsList;
import de.symeda.sormas.api.person.*;
import de.symeda.sormas.api.utils.*;
import de.symeda.sormas.ui.UserProvider;
import de.symeda.sormas.ui.utils.*;
import org.apache.commons.lang3.StringUtils;

import com.vaadin.shared.ui.ErrorLevel;
import com.vaadin.ui.CustomLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Window;
import com.vaadin.v7.data.Item;
import com.vaadin.v7.data.Property;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.v7.ui.CheckBox;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.DateField;
import com.vaadin.v7.ui.Field;
import com.vaadin.v7.ui.TextArea;
import com.vaadin.v7.ui.TextField;

import de.symeda.sormas.api.CountryHelper;
import de.symeda.sormas.api.Disease;
import de.symeda.sormas.api.FacadeProvider;
import de.symeda.sormas.api.caze.CaseDataDto;
import de.symeda.sormas.api.i18n.Captions;
import de.symeda.sormas.api.i18n.Descriptions;
import de.symeda.sormas.api.i18n.I18nProperties;
import de.symeda.sormas.api.i18n.Strings;
import de.symeda.sormas.api.i18n.Validations;
import de.symeda.sormas.api.infrastructure.community.CommunityReferenceDto;
import de.symeda.sormas.api.infrastructure.country.CountryReferenceDto;
import de.symeda.sormas.api.infrastructure.district.DistrictReferenceDto;
import de.symeda.sormas.api.infrastructure.facility.FacilityDto;
import de.symeda.sormas.api.infrastructure.facility.FacilityReferenceDto;
import de.symeda.sormas.api.infrastructure.facility.FacilityType;
import de.symeda.sormas.api.infrastructure.region.RegionReferenceDto;
import de.symeda.sormas.api.person.ApproximateAgeType.ApproximateAgeHelper;
import de.symeda.sormas.api.utils.DataHelper.Pair;
import de.symeda.sormas.api.utils.fieldaccess.UiFieldAccessCheckers;
import de.symeda.sormas.api.utils.DateHelper;
import de.symeda.sormas.api.utils.fieldvisibility.FieldVisibilityCheckers;
import de.symeda.sormas.api.utils.fieldvisibility.checkers.CountryFieldVisibilityChecker;
import de.symeda.sormas.api.utils.luxembourg.LuxembourgNationalHealthIdValidator;
import de.symeda.sormas.ui.ControllerProvider;
import de.symeda.sormas.ui.location.LocationEditForm;
import org.hl7.fhir.r4.model.Person;
import de.symeda.sormas.ui.utils.AbstractEditForm;
import de.symeda.sormas.ui.utils.ApproximateAgeValidator;
import de.symeda.sormas.ui.utils.CssStyles;
import de.symeda.sormas.ui.utils.DateComparisonValidator;
import de.symeda.sormas.ui.utils.FieldAccessHelper;
import de.symeda.sormas.ui.utils.FieldHelper;
import de.symeda.sormas.ui.utils.LayoutUtil;
import de.symeda.sormas.ui.utils.OutbreakFieldVisibilityChecker;
import de.symeda.sormas.ui.utils.ResizableTextAreaWrapper;
import de.symeda.sormas.ui.utils.SormasFieldGroupFieldFactory;
import de.symeda.sormas.ui.utils.ValidationUtils;
import de.symeda.sormas.ui.utils.ViewMode;
import de.symeda.sormas.ui.utils.components.SormasTextField;

public class PersonEditForm extends AbstractEditForm<PersonDto> {
	private static final long serialVersionUID = -1L;
	public static final String PERSON_INFORMATION_HEADING_LOC = "personInformationHeadingLoc";
	private static final String CADRE_HEADER = "headingPersonCadre";
	public static final String OCCUPATION_HEADER = "occupationHeader";
	public static final String OCCUPATION_TITLE = "occupationTitle";
	private static final String BIRTH_OF_INFANT_HEADING_LOC = "headingBirthOfInfant";
	private static final String PERINATAL_DETAILS_HEADER = "perinatalDetailsHeader";
	public static final String ADDRESS_HEADER = "addressHeader";
	private static final String ADDRESSES_HEADER = "addressesHeader";
	public static final String CONTACT_INFORMATION_HEADER = "contactInformationHeader";
	private static final String EXTERNAL_TOKEN_WARNING_LOC = "externalTokenWarningLoc";
	public static final String GENERAL_COMMENT_LOC = "generalCommentLoc";
	public static final String SEEK_HELP_HEADING_LOC = "seekHelpHeadingLoc";
	private static final String PLACE_STAYED_IN_LAST_10_14_MONTHS = "placeStayedInLast10-14Months";
	public static final String HEALTH_STAFF_DETAILS_LOC = "healthStaffDetailsLoc";
	private static final String NATIONAL_HEALTH_ID_WARNING_LABEL = "nationalHealthIdWarningLoc";
	public static final String HAS_GUARDIAN = "hasGuardian";
	public static final Set<Disease> PERINATAL_DISEASES =
		Collections.unmodifiableSet(new HashSet<>(Arrays.asList(Disease.CONGENITAL_RUBELLA, Disease.RESPIRATORY_SYNCYTIAL_VIRUS)));
	//@formatter:off
	private static final String HTML_LAYOUT =
			loc(PERSON_INFORMATION_HEADING_LOC) +
					fluidRowLocs(PersonDto.UUID, "")+
					fluidRowLocs(PersonDto.FIRST_NAME, PersonDto.LAST_NAME, PersonDto.OTHER_NAME) +
					fluidRowLocs(PersonDto.SALUTATION, PersonDto.OTHER_SALUTATION) +
					fluidRow(
							fluidRowLocs(PersonDto.BIRTH_DATE_YYYY, PersonDto.BIRTH_DATE_MM, PersonDto.BIRTH_DATE_DD),
							fluidRowLocs(PersonDto.APPROXIMATE_AGE, PersonDto.APPROXIMATE_AGE_TYPE, PersonDto.APPROXIMATE_AGE_REFERENCE_DATE)
					) +
					fluidRowLocs(2, PersonDto.SEX, 5, PersonDto.LOCATION_OF_BIRTH, 5, PersonDto.BIRTH_IN_INSTITUTION) +
					fluidRowLocs(PersonDto.PLACE_OF_BIRTH_REGION, PersonDto.PLACE_OF_BIRTH_DISTRICT, PersonDto.PLACE_OF_BIRTH_COMMUNITY) +
					fluidRowLocs(PersonDto.PLACE_OF_BIRTH_FACILITY_TYPE, PersonDto.PLACE_OF_BIRTH_FACILITY, PersonDto.PLACE_OF_BIRTH_FACILITY_DETAILS) +
					fluidRowLocs(PersonDto.GESTATION_AGE_AT_BIRTH, PersonDto.BIRTH_WEIGHT) +
					loc(BIRTH_OF_INFANT_HEADING_LOC) +
					fluidRowLocs(6, PersonDto.PRESENT_CONDITION) +
					fluidRowLocs(4, PersonDto.MARRIAGE_STATUS, 4, PersonDto.NATIONALITY) +
					fluidRowLocs(PersonDto.RECEIVED_ANTENATAL_CARE, PersonDto.PRENATAL_TOTAL_VISITS)+
					fluidRowLocs(PersonDto.ATTENDED_BY_TRAINED_TBA, PersonDto.ATTENDED_BY_TRAINED_TBA_MIDWIFE_NAME)+
					fluidRowLocs(PersonDto.ATTENDED_BY_DOCTOR_NURSE, PersonDto.CUT_CORD_WITH_STERILE_BLADE)+
					fluidRowLocs(PersonDto.CORD_TREATED_WITH_ANYTHING, PersonDto.CORD_TREATED_WITH_ANYTHING_WHERE)+
					fluidRowLocs(6, PersonDto.TEL_NUMBER) +
					fluidRowLocs(PersonDto.HEAD_HOUSEHOLD, PersonDto.ETHNICITY)+
					fluidRowLocs(PersonDto.PROFESSION_OF_PATIENT, PersonDto.PROFESSION_OF_PATIENT_OTHER)+
					loc(HEALTH_STAFF_DETAILS_LOC) +
					fluidRowLocs(PersonDto.NAME_HEALTH_FACILITY, PersonDto.SERVICE, PersonDto.QUALIFICATION)+

					fluidRow(
							oneOfFourCol(PersonDto.DEATH_DATE),
							oneOfFourCol(PersonDto.CAUSE_OF_DEATH),
							fluidColumnLocCss(CssStyles.LAYOUT_COL_HIDE_INVSIBLE, 3, 0, PersonDto.CAUSE_OF_DEATH_DISEASE),
							oneOfFourCol(PersonDto.CAUSE_OF_DEATH_DETAILS)
					) +
					fluidRow(
							oneOfFourCol(PersonDto.DEATH_PLACE_TYPE),
							oneOfFourCol(PersonDto.DEATH_PLACE_DESCRIPTION)
					) +
					fluidRow(
							oneOfFourCol(PersonDto.BURIAL_DATE),
							oneOfFourCol(PersonDto.BURIAL_CONDUCTOR),
							oneOfTwoCol(PersonDto.BURIAL_PLACE_DESCRIPTION)
					) +
					fluidRowLocs(PersonDto.NATIONAL_HEALTH_ID, PersonDto.GHANA_CARD) +
					fluidRowLocs("", NATIONAL_HEALTH_ID_WARNING_LABEL) +
					fluidRowLocs(PersonDto.PASSPORT_NUMBER, PersonDto.OTHER_ID) +
					fluidRowLocs(PersonDto.LIVING_STATUS, PersonDto.ENTRY_DATE) +
					fluidRowLocs(PersonDto.NUMBER_OF_PEOPLE, PersonDto.NUMBER_OF_OTHER_CONTACTS) +
					//fluidRowLocs(PersonDto.EXTERNAL_ID, PersonDto.EXTERNAL_TOKEN) +
					//fluidRowLocs(PersonDto.INTERNAL_TOKEN, EXTERNAL_TOKEN_WARNING_LOC) +

					fluidRowLocs(PersonDto.HAS_COVID_APP, PersonDto.COVID_CODE_DELIVERED) +
					loc(OCCUPATION_HEADER) +
					divsCss(VSPACE_3,
							loc(OCCUPATION_TITLE) +
							fluidRowLocs(PersonDto.OCCUPATION_DETAILS, PersonDto.OCCUPATION_TYPE) +
									fluidRow(oneOfTwoCol(PersonDto.ARMED_FORCES_RELATION_TYPE)),
							fluidRowLocs(PersonDto.EDUCATION_TYPE, PersonDto.EDUCATION_DETAILS)
					) +
					loc(ADDRESS_HEADER) +
					fluidRowLocs(6,PersonDto.HOME_ADDRESS_RECREATIONAL) +
					divsCss(VSPACE_3, fluidRowLocs(PersonDto.ADDRESS)) +
					loc(PLACE_STAYED_IN_LAST_10_14_MONTHS) +
					divsCss(VSPACE_3,
							fluidRowLocs(PersonDto.PLACE_STAYED_TEN_TO_FOURTEEN_MONTHS_REGION, PersonDto.PLACE_STAYED_TEN_TO_FOURTEEN_MONTHS_DISTRICT, PersonDto.PLACE_STAYED_TEN_TO_FOURTEEN_MONTHS_COMMUNITY),
							fluidRowLocs(PersonDto.PLACE_STAYED_TEN_TO_FOURTEEN_MONTHS_ZONE, PersonDto.PLACE_STAYED_TEN_TO_FOURTEEN_MONTHS_VILLAGE),
							loc(VSPACE_TOP_5)
					) +
//					line and space

					loc(PERINATAL_DETAILS_HEADER) +
					divsCss(VSPACE_3, fluidRowLocs(PersonDto.GESTATIONAL_AGE_CATEGORY, PersonDto.BIRTH_WEIGHT_CATEGORY) +
						fluidRowLocs(PersonDto.MULTIPLE_BIRTH, "")) +
					loc(CONTACT_INFORMATION_HEADER) +
					divsCss(
							VSPACE_3,
							fluidRowLocs(PersonDto.BIRTH_NAME, "") +
									fluidRowLocs(PersonDto.NICKNAME, PersonDto.MOTHERS_MAIDEN_NAME) +
									fluidRowLocs(6,PersonDto.APPLICABLE) +
									fluidRowLocs(PersonDto.MOTHERS_NAME, PersonDto.FATHERS_NAME) +
									LayoutUtil.fluidRowLocs(PersonDto.IS_EMANCIPATED) +
									LayoutUtil.fluidRowLocs(PersonDto.IS_INCAPACITATED) +
									LayoutUtil.fluidRowLocs(HAS_GUARDIAN) +
									LayoutUtil.fluidRow(
											LayoutUtil.fluidColumnLocCss(LAYOUT_COL_HIDE_INVSIBLE, 6, 0, PersonDto.NAMES_OF_GUARDIANS)) +
									fluidRowLocs(PersonDto.BIRTH_COUNTRY, PersonDto.CITIZENSHIP) +
									fluidRowLocs(PersonDto.PERSON_CONTACT_DETAILS)) +
					loc(GENERAL_COMMENT_LOC) + fluidRowLocs(CaseDataDto.ADDITIONAL_DETAILS) +
					fluidRowLocs(PersonDto.ADDITIONAL_PLACES_STAYED)+

					//AFP
					loc(SEEK_HELP_HEADING_LOC) +
					fluidRowLocs(PersonDto.PLACE, PersonDto.DURATION_MONTHS, PersonDto.DURATION_DAYS) +
					fluidRowLocs(PersonDto.PLACE2, PersonDto.DURATION_MONTHS2, PersonDto.DURATION_DAYS2) +
					fluidRowLocs(PersonDto.PLACE3, PersonDto.DURATION_MONTHS3, PersonDto.DURATION_DAYS3) +
					fluidRowLocs(PersonDto.PLACE4, PersonDto.DURATION_MONTHS4, PersonDto.DURATION_DAYS4) +
					fluidRowLocs(6, PersonDto.INVESTIGATOR_NAME) +
					fluidRowLocs(PersonDto.INVESTIGATOR_TITLE, PersonDto.INVESTIGATOR_UNIT) +
					fluidRowLocs(PersonDto.INVESTIGATOR_ADDRESS, PersonDto.INVESTIGATOR_TEL);

	private final String GUINEA_WORM_LAYOUT = loc(PERSON_INFORMATION_HEADING_LOC) +
			fluidRowLocs(PersonDto.UUID, "") +
			fluidRowLocs(PersonDto.FIRST_NAME, PersonDto.LAST_NAME, PersonDto.OTHER_NAME, PersonDto.FATHERS_NAME) +
			fluidRowLocs(PersonDto.APPROXIMATE_AGE, PersonDto.APPROXIMATE_AGE_TYPE, PersonDto.SEX)
			+ fluidRowLocs(PersonDto.PASSPORT_NUMBER, PersonDto.OCCUPATION_DETAILS, PersonDto.ETHNICITY)
			+ loc(ADDRESS_HEADER)
			+ fluidRowLocs(PersonDto.ADDRESS)
			+ fluidRowLocs(PersonDto.PLACE_OF_RESIDENCE_SAME_AS_REPORTING_VILLAGE, PersonDto.RESIDENCE_SINCE_WHEN_IN_MONTHS) +
			loc(PLACE_STAYED_IN_LAST_10_14_MONTHS) +
			divsCss(VSPACE_3,
					fluidRowLocs(PersonDto.PLACE_STAYED_TEN_TO_FOURTEEN_MONTHS_REGION, PersonDto.PLACE_STAYED_TEN_TO_FOURTEEN_MONTHS_DISTRICT, PersonDto.PLACE_STAYED_TEN_TO_FOURTEEN_MONTHS_COMMUNITY),
					fluidRowLocs(PersonDto.PLACE_STAYED_TEN_TO_FOURTEEN_MONTHS_ZONE, PersonDto.PLACE_STAYED_TEN_TO_FOURTEEN_MONTHS_VILLAGE));

	private final String IDSR_LAYOUT = loc(PERSON_INFORMATION_HEADING_LOC) +
			fluidRowLocs(PersonDto.UUID, "") +
			fluidRowLocs(PersonDto.FIRST_NAME, PersonDto.LAST_NAME, PersonDto.OTHER_NAME) +
			fluidRow(
					fluidRowLocs(PersonDto.BIRTH_DATE_YYYY, PersonDto.BIRTH_DATE_MM, PersonDto.BIRTH_DATE_DD),
					fluidRowLocs(PersonDto.APPROXIMATE_AGE, PersonDto.APPROXIMATE_AGE_TYPE, PersonDto.APPROXIMATE_AGE_REFERENCE_DATE))
			+ fluidRowLocs(PersonDto.SEX, PersonDto.TEL_NUMBER, PersonDto.PASSPORT_NUMBER)
			+ loc(ADDRESS_HEADER)
			+ fluidRowLocs(PersonDto.ADDRESS)
			+ fluidRowLocs(6,PersonDto.APPLICABLE) +
			fluidRowLocs(PersonDto.MOTHERS_NAME, PersonDto.FATHERS_NAME);

	private final String CSM_LAYOUT = loc(PERSON_INFORMATION_HEADING_LOC) +
			fluidRowLocs(PersonDto.UUID, "") +
			fluidRowLocs(PersonDto.FIRST_NAME, PersonDto.LAST_NAME, PersonDto.OTHER_NAME) +
			fluidRow(
					fluidRowLocs(PersonDto.BIRTH_DATE_YYYY, PersonDto.BIRTH_DATE_MM, PersonDto.BIRTH_DATE_DD),
					fluidRowLocs(PersonDto.APPROXIMATE_AGE, PersonDto.APPROXIMATE_AGE_TYPE, PersonDto.APPROXIMATE_AGE_REFERENCE_DATE))
			+ fluidRowLocs(PersonDto.SEX, PersonDto.MARRIAGE_STATUS, PersonDto.PRESENT_CONDITION)
			+ fluidRowLocs(6,PersonDto.OCCUPATION_DETAILS)
			+ loc(ADDRESS_HEADER)
			+ fluidRowLocs(PersonDto.ADDRESS)
			+ fluidRowLocs(PersonDto.MOTHERS_NAME, PersonDto.FATHERS_NAME)
			+ fluidRowLocs(PersonDto.PERSON_CONTACT_DETAILS);

	private final String YELLOW_FEVER_LAYOUT = loc(PERSON_INFORMATION_HEADING_LOC) +
			fluidRowLocs(PersonDto.UUID, "") +
			fluidRowLocs(PersonDto.FIRST_NAME, PersonDto.LAST_NAME, PersonDto.OTHER_NAME) +
			fluidRow(
					fluidRowLocs(PersonDto.BIRTH_DATE_YYYY, PersonDto.BIRTH_DATE_MM, PersonDto.BIRTH_DATE_DD),
					fluidRowLocs(PersonDto.APPROXIMATE_AGE, PersonDto.APPROXIMATE_AGE_TYPE, PersonDto.APPROXIMATE_AGE_REFERENCE_DATE))
			+ fluidRowLocs(PersonDto.SEX, PersonDto.MARRIAGE_STATUS)
			+ fluidRowLocs(PersonDto.NATIONAL_HEALTH_ID, PersonDto.GHANA_CARD)
			+ loc(OCCUPATION_HEADER)
			+ fluidRowLocs(PersonDto.EDUCATION_TYPE, PersonDto.EDUCATION_DETAILS, PersonDto.OCCUPATION_DETAILS)
			+ loc(ADDRESS_HEADER)
			+ fluidRowLocs(PersonDto.ADDRESS)
			+ fluidRowLocs(PersonDto.MOTHERS_NAME, PersonDto.FATHERS_NAME)
			+ fluidRowLocs(PersonDto.PERSON_CONTACT_DETAILS);

	private final String MPOX_LAYOUT = loc(PERSON_INFORMATION_HEADING_LOC) +
			fluidRowLocs(PersonDto.UUID, "") +
			fluidRowLocs(PersonDto.FIRST_NAME, PersonDto.LAST_NAME, PersonDto.OTHER_NAME) +
			fluidRow(
					fluidRowLocs(PersonDto.BIRTH_DATE_YYYY, PersonDto.BIRTH_DATE_MM, PersonDto.BIRTH_DATE_DD),
					fluidRowLocs(PersonDto.APPROXIMATE_AGE, PersonDto.APPROXIMATE_AGE_TYPE, PersonDto.APPROXIMATE_AGE_REFERENCE_DATE))
			+ fluidRowLocs(PersonDto.SEX, PersonDto.PASSPORT_NUMBER)
			+ fluidRowLocs(PersonDto.NATIONALITY, PersonDto.ETHNICITY, PersonDto.OCCUPATION_DETAILS)
			+ fluidRowLocs(PersonDto.ADDRESS);

	public final Label occupationHeader = new Label(I18nProperties.getString(Strings.headingPersonOccupation));
	final Label addressHeader = new Label(I18nProperties.getPrefixCaption(PersonDto.I18N_PREFIX, PersonDto.ADDRESS));
	public final Label addressesHeader = new Label(I18nProperties.getPrefixCaption(PersonDto.I18N_PREFIX, PersonDto.ADDRESSES));
	final Label contactInformationHeader = new Label(I18nProperties.getString(Strings.headingContactInformation));
	private Label headingBirthOfInfant = new Label(I18nProperties.getString(Strings.headingBirthOfInfant));
	private final Label perinatalDetailsHeader = new Label(I18nProperties.getString(Strings.headingPerinatalDetails));
	public Label personInformationHeadingLabel;
	public Label occupationTitleHeadingLabel;

	private TextField firstNameField;
	private TextField lastNameField;
	private TextField otherNameField;
	private Disease disease;
	private CaseOrigin caseOrigin;
	private String diseaseDetails;
	private ComboBox causeOfDeathField;
	private ComboBox causeOfDeathDiseaseField;
	private TextField causeOfDeathDetailsField;
	private ComboBox birthDateDay;
	private ComboBox cbPlaceOfBirthFacility;
	private ComboBox locationOfBirthField;
	private PersonContext personContext;
	private boolean isPseudonymized;
	private LocationEditForm addressForm;
	private PresentConditionChangeListener presentConditionChangeListener;
	private DateField burialDate;
	private TextField burialPlaceDesc;
	private Label placeStayedInLast10_14MonthsLabel;
	TextField fathername;
	TextField mothername;
	private NullableOptionGroup birthInInstitutionField;
	OptionGroup tickProfession;
	TextField professionOther;

	public TextField investigatorName;
	public TextField investigatorTitle;
	public TextField investigatorUnit;
	public TextField investigatorAddress;
	public TextField investigatorTel;
	public TextField ethnicityField;
	public TextField nationality;
	public PersonContactDetailsField  personContactDetailsField;
	public Label generalCommentLabel;
	public TextField homeaddrecreational;
	public TextField passport;
	public TextField nationalHealthId;
	public TextField occuDetails;

	private PersonDto person;
	private SormasTextField nationalHealthIdField;
	private Window warningSimilarPersons;
	private CheckBox isEmancipated;
	private CheckBox isIncapacitated;
	private CheckBox hasGuardian;
	private TextField nameOfGuardians;
	private long minimumAdultAge;
	private long minimumEmancipatedAge;
	private TextField approximateAgeField;
	private ComboBox approximateAgeTypeField;
	//@formatter:on
	public PersonEditForm(PersonContext personContext, Disease disease, String diseaseDetails, ViewMode viewMode, boolean isPseudonymized, CaseOrigin caseOrigin) {
		super(
				PersonDto.class,
				PersonDto.I18N_PREFIX,
				false,
				FieldVisibilityCheckers.withDisease(disease)
						.add(new OutbreakFieldVisibilityChecker(viewMode))
						.add(new CountryFieldVisibilityChecker(FacadeProvider.getConfigFacade().getCountryLocale())),
				UiFieldAccessCheckers.getDefault(isPseudonymized));
		this.personContext = personContext;
		this.disease = disease;
		this.diseaseDetails = diseaseDetails;
		this.isPseudonymized = isPseudonymized;
		this.caseOrigin = caseOrigin;
		CssStyles.style(CssStyles.H3, occupationHeader, perinatalDetailsHeader, addressHeader, addressesHeader, contactInformationHeader, headingBirthOfInfant);
		getContent().addComponent(occupationHeader, OCCUPATION_HEADER);
		getContent().addComponent(headingBirthOfInfant, BIRTH_OF_INFANT_HEADING_LOC);
		getContent().addComponent(perinatalDetailsHeader, PERINATAL_DETAILS_HEADER);
		getContent().addComponent(addressHeader, ADDRESS_HEADER);
		getContent().addComponent(addressesHeader, ADDRESSES_HEADER);
		getContent().addComponent(contactInformationHeader, CONTACT_INFORMATION_HEADER);
		addFields();
	}
	public PersonEditForm(
			PersonContext personContext,
			Disease disease,
			String diseaseDetails,
			ViewMode viewMode,
			boolean isPseudonymized,
			boolean inJurisdiction) {
		super(
				PersonDto.class,
				PersonDto.I18N_PREFIX,
				false,
				FieldVisibilityCheckers.withDisease(disease)
						.add(new OutbreakFieldVisibilityChecker(viewMode))
						.add(new CountryFieldVisibilityChecker(FacadeProvider.getConfigFacade().getCountryLocale())),
				FieldAccessHelper.getFieldAccessCheckers(inJurisdiction, isPseudonymized));
		this.personContext = personContext;
		this.disease = disease;
		this.diseaseDetails = diseaseDetails;
		this.isPseudonymized = isPseudonymized;
		this.caseOrigin = caseOrigin;
		CssStyles.style(CssStyles.H3, occupationHeader, perinatalDetailsHeader, addressHeader, addressesHeader, contactInformationHeader);
		getContent().addComponent(occupationHeader, OCCUPATION_HEADER);
		getContent().addComponent(perinatalDetailsHeader, PERINATAL_DETAILS_HEADER);
		getContent().addComponent(addressHeader, ADDRESS_HEADER);
		getContent().addComponent(addressesHeader, ADDRESSES_HEADER);
		getContent().addComponent(contactInformationHeader, CONTACT_INFORMATION_HEADER);
		addFields();
	}
	public PersonEditForm(boolean isEditAllowed, boolean isPseudonymized, boolean inJurisdiction) {
		super(
			PersonDto.class,
			PersonDto.I18N_PREFIX,
			false,
			new FieldVisibilityCheckers().add(new OutbreakFieldVisibilityChecker(ViewMode.NORMAL))
				.add(new CountryFieldVisibilityChecker(FacadeProvider.getConfigFacade().getCountryLocale())),
			FieldAccessHelper.getFieldAccessCheckers(inJurisdiction, isPseudonymized),
			isEditAllowed);

		CssStyles.style(CssStyles.H3, occupationHeader, perinatalDetailsHeader, addressHeader, addressesHeader, contactInformationHeader);
		getContent().addComponent(occupationHeader, OCCUPATION_HEADER);
		getContent().addComponent(perinatalDetailsHeader, PERINATAL_DETAILS_HEADER);
		getContent().addComponent(addressHeader, ADDRESS_HEADER);
		getContent().addComponent(addressesHeader, ADDRESSES_HEADER);
		getContent().addComponent(contactInformationHeader, CONTACT_INFORMATION_HEADER);
		addFields();
	}
	public PersonEditForm(
			PersonContext personContext,
			Disease disease,
			String diseaseDetails,
			ViewMode viewMode,
			boolean isPseudonymized,
			boolean inJurisdiction,
			boolean isEditAllowed) {
		super(
				PersonDto.class,
				PersonDto.I18N_PREFIX,
				false,
				FieldVisibilityCheckers.withDisease(disease)
						.add(new OutbreakFieldVisibilityChecker(viewMode))
						.add(new CountryFieldVisibilityChecker(FacadeProvider.getConfigFacade().getCountryLocale())),
				UiFieldAccessCheckers.forDataAccessLevel(UserProvider.getCurrent().getPseudonymizableDataAccessLevel(inJurisdiction), isPseudonymized),
				isEditAllowed);
		this.personContext = personContext;
		this.disease = disease;
		this.diseaseDetails = diseaseDetails;
		this.isPseudonymized = isPseudonymized;
		CssStyles.style(CssStyles.H3, occupationHeader, perinatalDetailsHeader, addressHeader, addressesHeader, contactInformationHeader);
		getContent().addComponent(occupationHeader, OCCUPATION_HEADER);
		getContent().addComponent(perinatalDetailsHeader, PERINATAL_DETAILS_HEADER);
		getContent().addComponent(addressHeader, ADDRESS_HEADER);
		getContent().addComponent(addressesHeader, ADDRESSES_HEADER);
		getContent().addComponent(contactInformationHeader, CONTACT_INFORMATION_HEADER);
		addFields();

	}

	@Override
	protected void addFields() {

		personInformationHeadingLabel = new Label(I18nProperties.getString(Strings.headingPersonInformation));
		personInformationHeadingLabel.addStyleName(H3);
		getContent().addComponent(personInformationHeadingLabel, PERSON_INFORMATION_HEADING_LOC);
		personInformationHeadingLabel.setVisible(false);

		occupationTitleHeadingLabel = new Label(I18nProperties.getString(Strings.headingOccupationTitle));
		occupationTitleHeadingLabel.addStyleName(H3);
		getContent().addComponent(occupationTitleHeadingLabel, OCCUPATION_TITLE);

		placeStayedInLast10_14MonthsLabel = new Label(I18nProperties.getString(Strings.headingPlaceStayedInLast10_14Months));
		placeStayedInLast10_14MonthsLabel.addStyleName(H3);
		getContent().addComponent(placeStayedInLast10_14MonthsLabel, PLACE_STAYED_IN_LAST_10_14_MONTHS);
		placeStayedInLast10_14MonthsLabel.setVisible(false);

		addField(PersonDto.UUID).setReadOnly(true);
		firstNameField = addField(PersonDto.FIRST_NAME, TextField.class);
		lastNameField = addField(PersonDto.LAST_NAME, TextField.class);
		otherNameField = addField(PersonDto.OTHER_NAME, TextField.class);
		ComboBox salutation = addField(PersonDto.SALUTATION, ComboBox.class);
		ComboBox otherSalutation = addField(PersonDto.OTHER_SALUTATION, ComboBox.class);
		FieldHelper.setVisibleWhen(getFieldGroup(), PersonDto.OTHER_SALUTATION, PersonDto.SALUTATION, Salutation.OTHER, true);
		ComboBox sexComboBox = addField(PersonDto.SEX, ComboBox.class);
		sexComboBox.removeItem(Sex.UNKNOWN);
		sexComboBox.removeItem(Sex.OTHER);

		addField(PersonDto.BIRTH_NAME, TextField.class);

		if (caseOrigin == CaseOrigin.IN_COUNTRY) {
			setVisible(false, PersonDto.PASSPORT_NUMBER);
		}

		addField(PersonDto.GHANA_CARD);
		TextField numberOfPeople = addField(PersonDto.NUMBER_OF_PEOPLE, TextField.class);
		TextField numberOfOtherContacts = addField(PersonDto.NUMBER_OF_OTHER_CONTACTS, TextField.class);

		TextField nickie = addField(PersonDto.NICKNAME, TextField.class);
		TextField maiden = addField(PersonDto.MOTHERS_MAIDEN_NAME, TextField.class);
		fathername = addField(PersonDto.FATHERS_NAME);
		mothername = addField(PersonDto.MOTHERS_NAME);
		nameOfGuardians = addField(PersonDto.NAMES_OF_GUARDIANS, TextField.class);
		ComboBox presentCondition = addField(PersonDto.PRESENT_CONDITION, ComboBox.class);
		ComboBox marriageStatus = addField(PersonDto.MARRIAGE_STATUS, ComboBox.class);
		nationality = addField(PersonDto.NATIONALITY, TextField.class);
		birthDateDay = addField(PersonDto.BIRTH_DATE_DD, ComboBox.class);
		// @TODO: Done for nullselection Bug, fixed in Vaadin 7.7.3
		birthDateDay.setNullSelectionAllowed(true);
		birthDateDay.setInputPrompt(I18nProperties.getString(Strings.day));
		birthDateDay.setCaption("");
		ComboBox birthDateMonth = addField(PersonDto.BIRTH_DATE_MM, ComboBox.class);
		// @TODO: Done for nullselection Bug, fixed in Vaadin 7.7.3
		birthDateMonth.setNullSelectionAllowed(true);
		birthDateMonth.setInputPrompt(I18nProperties.getString(Strings.month));
		birthDateMonth.setCaption("");
		DateHelper.getMonthsInYear()
				.forEach(month -> birthDateMonth.setItemCaption(month, de.symeda.sormas.api.Month.values()[month - 1].toString()));
		setItemCaptionsForMonths(birthDateMonth);
		ComboBox birthDateYear = addField(PersonDto.BIRTH_DATE_YYYY, ComboBox.class);
		birthDateYear.setCaption(I18nProperties.getPrefixCaption(PersonDto.I18N_PREFIX, PersonDto.BIRTH_DATE));
		// @TODO: Done for nullselection Bug, fixed in Vaadin 7.7.3
		birthDateYear.setNullSelectionAllowed(true);
		birthDateYear.addItems(DateHelper.getYearsToNow());
		birthDateYear.setItemCaptionMode(ItemCaptionMode.ID_TOSTRING);
		birthDateYear.setInputPrompt(I18nProperties.getString(Strings.year));
		birthDateDay.addValidator(
				e -> ControllerProvider.getPersonController()
						.validateBirthDate((Integer) birthDateYear.getValue(), (Integer) birthDateMonth.getValue(), (Integer) e));
		birthDateMonth.addValidator(
				e -> ControllerProvider.getPersonController()
						.validateBirthDate((Integer) birthDateYear.getValue(), (Integer) e, (Integer) birthDateDay.getValue()));
		birthDateYear.addValidator(
				e -> ControllerProvider.getPersonController()
						.validateBirthDate((Integer) e, (Integer) birthDateMonth.getValue(), (Integer) birthDateDay.getValue()));
		homeaddrecreational = addField(CaseDataDto.HOME_ADDRESS_RECREATIONAL, TextField.class);
		DateField deathDate = addField(PersonDto.DEATH_DATE, DateField.class);
		approximateAgeField = addField(PersonDto.APPROXIMATE_AGE, TextField.class);
		approximateAgeField
			.setConversionError(I18nProperties.getValidationError(Validations.onlyIntegerNumbersAllowed, approximateAgeField.getCaption()));
		approximateAgeTypeField = addField(PersonDto.APPROXIMATE_AGE_TYPE, ComboBox.class);
		addField(PersonDto.APPROXIMATE_AGE_REFERENCE_DATE, DateField.class);
		approximateAgeField.addValidator(
			new ApproximateAgeValidator(
				approximateAgeField,
				approximateAgeTypeField,
				I18nProperties.getValidationError(Validations.softApproximateAgeTooHigh)));

		addFieldListeners(PersonDto.APPROXIMATE_AGE, e -> {
			updateLegalGuardianSection(false);
		});

		addFieldListeners(PersonDto.APPROXIMATE_AGE_TYPE, e -> {
			updateLegalGuardianSection(false);
		});

		TextField tfGestationAgeAtBirth = addField(PersonDto.GESTATION_AGE_AT_BIRTH, TextField.class);
		tfGestationAgeAtBirth
				.setConversionError(I18nProperties.getValidationError(Validations.onlyIntegerNumbersAllowed, tfGestationAgeAtBirth.getCaption()));
		TextField tfBirthWeight = addField(PersonDto.BIRTH_WEIGHT, TextField.class);

		tfBirthWeight.setConversionError(I18nProperties.getValidationError(Validations.onlyIntegerNumbersAllowed, tfBirthWeight.getCaption()));
		// RSV Perinatal Details
		ComboBox gestationalAgeCategory = addField(PersonDto.GESTATIONAL_AGE_CATEGORY, ComboBox.class);
		ComboBox birthWeightCategory = addField(PersonDto.BIRTH_WEIGHT_CATEGORY, ComboBox.class);
		ComboBox multipleBirth = addField(PersonDto.MULTIPLE_BIRTH, ComboBox.class);

		AbstractSelect deathPlaceType = addField(PersonDto.DEATH_PLACE_TYPE, ComboBox.class);
		deathPlaceType.setNullSelectionAllowed(true);
		TextField deathPlaceDesc = addField(PersonDto.DEATH_PLACE_DESCRIPTION, TextField.class);
		burialDate = addField(PersonDto.BURIAL_DATE, DateField.class);
		burialPlaceDesc = addField(PersonDto.BURIAL_PLACE_DESCRIPTION, TextField.class);
		ComboBox burialConductor = addField(PersonDto.BURIAL_CONDUCTOR, ComboBox.class);

		TextField otherId = addField(PersonDto.OTHER_ID, TextField.class);
		otherId.setVisible(false);

		addressForm = addField(PersonDto.ADDRESS, new LocationEditForm(
				FieldVisibilityCheckers.withCountry(FacadeProvider.getConfigFacade().getCountryLocale()),
				UiFieldAccessCheckers.getNoop(), disease));

		birthInInstitutionField = addField(PersonDto.BIRTH_IN_INSTITUTION, NullableOptionGroup.class);
		birthInInstitutionField.setVisible(false);

		addressForm.getIncomingDisease(disease);

		if (disease != null) {
			switch (disease) {
				case CORONAVIRUS:
					addressForm.handleCoronavirus();
					break;
				case GUINEA_WORM:
					addressForm.setOnlyUnknownForGuineaWorm();
					break;
				case CHOLERA:
					addressForm.handleForCholera();
					break;
				case NEONATAL_TETANUS:
					addressForm.handleVisibilityForNNT();
					break;
				default:
					break;
			}
		}

		addressForm.setCaption(null);
		addField(PersonDto.ADDRESSES, LocationsField.class).setCaption(null);
		personContactDetailsField = addField(PersonDto.PERSON_CONTACT_DETAILS, PersonContactDetailsField.class);
		personContactDetailsField.setThisPerson(getValue());
		personContactDetailsField.setCaption(null);
		personContactDetailsField.setPseudonymized(isPseudonymized);
//		occupationTypeDetailsField.setVisible(false);
//		FieldHelper
//				.updateItems(occupationTypeField, FacadeProvider.getCustomizableEnumFacade().getEnumValues(CustomizableEnumType.OCCUPATION_TYPE, null));
//		occupationTypeField.addValueChangeListener(e -> {
//			OccupationType occupationType = (OccupationType) e.getProperty().getValue();
//			occupationTypeDetailsField.setVisible(occupationType != null && occupationType.matchPropertyValue(OccupationType.HAS_DETAILS, true));
//		});

		ComboBox educationType = addField(PersonDto.EDUCATION_TYPE, ComboBox.class);
		educationType.removeItem(EducationType.NURSERY);
		TextField educationDetails = addField(PersonDto.EDUCATION_DETAILS, TextField.class);
		ComboBox occupationTypeField = addCustomizableEnumField(PersonDto.OCCUPATION_TYPE);
		TextField occupationTypeDetailsField = addField(PersonDto.OCCUPATION_DETAILS, TextField.class);
		occupationTypeDetailsField.setVisible(false);
		FieldHelper.updateItems(
			occupationTypeField,
			FacadeProvider.getCustomizableEnumFacade().getEnumValues(CustomizableEnumType.OCCUPATION_TYPE, disease));
		occupationTypeField.addValueChangeListener(e -> {
			OccupationType occupationType = (OccupationType) e.getProperty().getValue();
			occupationTypeDetailsField.setVisible(occupationType != null && occupationType.matchPropertyValue(OccupationType.HAS_DETAILS, true));
		});

		addField(PersonDto.ARMED_FORCES_RELATION_TYPE);

		List<CountryReferenceDto> countries = FacadeProvider.getCountryFacade().getAllActiveAsReference();
		ComboBox birthCountryCB = addInfrastructureField(PersonDto.BIRTH_COUNTRY);
		addInfrastructureField(PersonDto.CITIZENSHIP).addItems(countries);
		passport = addField(PersonDto.PASSPORT_NUMBER, TextField.class);
		birthCountryCB.addItems(countries);

		addField(PersonDto.LIVING_STATUS, ComboBox.class);
		DateField entryDateDF = addField(PersonDto.ENTRY_DATE, DateField.class);
		entryDateDF.setVisible(false);
		// Entry date is only required for foreigners in Luxembourg with the TB+IMI+IPI diseases only.
		if (isConfiguredServer(CountryHelper.COUNTRY_CODE_LUXEMBOURG)) {
			boolean isEntryDateAllowedDisease =
				Arrays
					.asList(
						Disease.INVASIVE_PNEUMOCOCCAL_INFECTION,
						Disease.INVASIVE_MENINGOCOCCAL_INFECTION,
						Disease.TUBERCULOSIS,
						Disease.MEASLES,
						Disease.GIARDIASIS,
						Disease.CRYPTOSPORIDIOSIS)
					.contains(disease);
			birthCountryCB.addValueChangeListener(e -> {
				CountryReferenceDto countryRef = (CountryReferenceDto) e.getProperty().getValue();
				boolean isForeigner = false;
				if (countryRef != null) {
					isForeigner = FacadeProvider.getConfigFacade().isConfiguredCountry(CountryHelper.COUNTRY_CODE_LUXEMBOURG)
						&& Arrays.asList(CountryHelper.COUNTRY_CODE_LUXEMBOURG, "LUX")
							.stream()
							.filter(Objects::nonNull)
							.noneMatch(country -> StringUtils.equalsIgnoreCase(country, countryRef.getIsoCode()));
				}
				setVisibleClear(isEntryDateAllowedDisease && isForeigner, PersonDto.ENTRY_DATE);
				setRequired(isEntryDateAllowedDisease && isForeigner, PersonDto.ENTRY_DATE);
			});
		}

		nationalHealthIdField = addField(PersonDto.NATIONAL_HEALTH_ID, SormasTextField.class);
		nationalHealthIdField.setNullRepresentation("");
		nationalHealthId = nationalHealthIdField;
		Label nationalHealthIdWarningLabel = new Label(I18nProperties.getString(Strings.messagePersonNationalHealthIdInvalid));
		nationalHealthIdWarningLabel.addStyleNames(VSPACE_3, LABEL_WHITE_SPACE_NORMAL);
		nationalHealthIdWarningLabel.setVisible(false);
		getContent().addComponent(nationalHealthIdWarningLabel, NATIONAL_HEALTH_ID_WARNING_LABEL);

		Field externalId = addField(PersonDto.EXTERNAL_ID);
		if (FacadeProvider.getExternalSurveillanceToolFacade().isFeatureEnabled()) {
			externalId.setEnabled(false);
		}
		TextField externalTokenField = addField(PersonDto.EXTERNAL_TOKEN);
		Label externalTokenWarningLabel = new Label(I18nProperties.getString(Strings.messagePersonExternalTokenWarning));
		externalTokenWarningLabel.addStyleNames(VSPACE_3, LABEL_WHITE_SPACE_NORMAL);
		getContent().addComponent(externalTokenWarningLabel, EXTERNAL_TOKEN_WARNING_LOC);
		addField(PersonDto.INTERNAL_TOKEN);

		addField(PersonDto.WORK_PLACE);
		addField(PersonDto.WORK_PLACE_TEXT);

		AtomicBoolean nationalHealthIdFirstLoading = new AtomicBoolean(true);
		nationalHealthIdField.addTextFieldValueChangeListener(e -> {
			String currentPersonUuid = this.getValue().getUuid();
			if (nationalHealthIdFirstLoading.get()) {
				nationalHealthIdFirstLoading.set(false);
			} else {
				warningSimilarPersons =
					PersonFormHelper.warningSimilarPersons(nationalHealthIdField.getValue(), currentPersonUuid, () -> warningSimilarPersons = null);
			}
		});

		addField(PersonDto.HAS_COVID_APP).addStyleName(CssStyles.FORCE_CAPTION_CHECKBOX);
		addField(PersonDto.COVID_CODE_DELIVERED).addStyleName(CssStyles.FORCE_CAPTION_CHECKBOX);

		if (personContext != PersonContext.CASE) {
			setVisible(false, PersonDto.HAS_COVID_APP, PersonDto.COVID_CODE_DELIVERED);
		}

		ComboBox cbPlaceOfBirthRegion = addInfrastructureField(PersonDto.PLACE_OF_BIRTH_REGION);
		ComboBox cbPlaceOfBirthDistrict = addInfrastructureField(PersonDto.PLACE_OF_BIRTH_DISTRICT);
		ComboBox cbPlaceOfBirthCommunity = addInfrastructureField(PersonDto.PLACE_OF_BIRTH_COMMUNITY);
		ComboBox placeOfBirthFacilityType = addField(PersonDto.PLACE_OF_BIRTH_FACILITY_TYPE);
		FieldHelper.removeItems(placeOfBirthFacilityType);
		placeOfBirthFacilityType.setItemCaptionMode(AbstractSelect.ItemCaptionMode.ID);
		placeOfBirthFacilityType.addItems(FacilityType.getPlaceOfBirthTypes());

		cbPlaceOfBirthFacility = addInfrastructureField(PersonDto.PLACE_OF_BIRTH_FACILITY);
		TextField tfPlaceOfBirthFacilityDetails = addField(PersonDto.PLACE_OF_BIRTH_FACILITY_DETAILS, TextField.class);

		locationOfBirthField = addField(PersonDto.LOCATION_OF_BIRTH, ComboBox.class);
		locationOfBirthField.setVisible(false);

		causeOfDeathField = addField(PersonDto.CAUSE_OF_DEATH, ComboBox.class);
		causeOfDeathDiseaseField = addDiseaseField(PersonDto.CAUSE_OF_DEATH_DISEASE, true, false);
		causeOfDeathDetailsField = addField(PersonDto.CAUSE_OF_DEATH_DETAILS, TextField.class);
		// Set requirements that don't need visibility changes and read only status

		ComboBox placeStayedTenToFourteenRegion = addInfrastructureField(PersonDto.PLACE_STAYED_TEN_TO_FOURTEEN_MONTHS_REGION);
		ComboBox placeStayedTenToFourteenDistrict = addInfrastructureField(PersonDto.PLACE_STAYED_TEN_TO_FOURTEEN_MONTHS_DISTRICT);
		ComboBox placeStayedTenToFourteenCommunity = addInfrastructureField(PersonDto.PLACE_STAYED_TEN_TO_FOURTEEN_MONTHS_COMMUNITY);
		TextField placeStayedTenToFourteenVillage = addField(PersonDto.PLACE_STAYED_TEN_TO_FOURTEEN_MONTHS_VILLAGE, TextField.class);
		TextField placeStayedTenToFourteenMonthsZone = addField(PersonDto.PLACE_STAYED_TEN_TO_FOURTEEN_MONTHS_ZONE, TextField.class);
		setVisible(false, PersonDto.PLACE_STAYED_TEN_TO_FOURTEEN_MONTHS_ZONE, PersonDto.PLACE_STAYED_TEN_TO_FOURTEEN_MONTHS_VILLAGE, PersonDto.PLACE_STAYED_TEN_TO_FOURTEEN_MONTHS_COMMUNITY, PersonDto.PLACE_STAYED_TEN_TO_FOURTEEN_MONTHS_DISTRICT, PersonDto.PLACE_STAYED_TEN_TO_FOURTEEN_MONTHS_REGION);

		NullableOptionGroup placeOfResidenceSameAsReportingVillage = addField(PersonDto.PLACE_OF_RESIDENCE_SAME_AS_REPORTING_VILLAGE, NullableOptionGroup.class);
		TextField residenceSinceWhenInMonths = addField(PersonDto.RESIDENCE_SINCE_WHEN_IN_MONTHS, TextField.class);
		setVisible(false, PersonDto.RESIDENCE_SINCE_WHEN_IN_MONTHS, PersonDto.PLACE_OF_RESIDENCE_SAME_AS_REPORTING_VILLAGE);
		FieldHelper.setVisibleWhen(
				getFieldGroup(),
				PersonDto.RESIDENCE_SINCE_WHEN_IN_MONTHS,
				PersonDto.PLACE_OF_RESIDENCE_SAME_AS_REPORTING_VILLAGE,
				YesNo.NO,
				true);

		residenceSinceWhenInMonths.setConversionError(I18nProperties.getValidationError(Validations.onlyIntegerNumbersAllowed, residenceSinceWhenInMonths.getCaption()));
		residenceSinceWhenInMonths.addValueChangeListener(e -> {

			boolean isNUmber = DataHelper.isPositiveNumber(residenceSinceWhenInMonths.getValue());
			if (!isNUmber) {
				residenceSinceWhenInMonths.setValue(null);
			}


			if (e.getProperty().getValue() != null) {
				Integer months = Integer.valueOf(e.getProperty().getValue().toString());
				if (months >= 10 && months <= 14) {
					placeStayedInLast10_14MonthsLabel.setVisible(true);
					setVisible(true, PersonDto.PLACE_STAYED_TEN_TO_FOURTEEN_MONTHS_REGION, PersonDto.PLACE_STAYED_TEN_TO_FOURTEEN_MONTHS_DISTRICT, PersonDto.PLACE_STAYED_TEN_TO_FOURTEEN_MONTHS_COMMUNITY, PersonDto.PLACE_STAYED_TEN_TO_FOURTEEN_MONTHS_ZONE, PersonDto.PLACE_STAYED_TEN_TO_FOURTEEN_MONTHS_VILLAGE);
				} else {
					placeStayedInLast10_14MonthsLabel.setVisible(false);
					setVisible(false, PersonDto.PLACE_STAYED_TEN_TO_FOURTEEN_MONTHS_REGION, PersonDto.PLACE_STAYED_TEN_TO_FOURTEEN_MONTHS_DISTRICT, PersonDto.PLACE_STAYED_TEN_TO_FOURTEEN_MONTHS_COMMUNITY, PersonDto.PLACE_STAYED_TEN_TO_FOURTEEN_MONTHS_ZONE, PersonDto.PLACE_STAYED_TEN_TO_FOURTEEN_MONTHS_VILLAGE);
				}
			} else {
				placeStayedInLast10_14MonthsLabel.setVisible(false);
				setVisible(false, PersonDto.PLACE_STAYED_TEN_TO_FOURTEEN_MONTHS_REGION, PersonDto.PLACE_STAYED_TEN_TO_FOURTEEN_MONTHS_DISTRICT, PersonDto.PLACE_STAYED_TEN_TO_FOURTEEN_MONTHS_COMMUNITY, PersonDto.PLACE_STAYED_TEN_TO_FOURTEEN_MONTHS_ZONE, PersonDto.PLACE_STAYED_TEN_TO_FOURTEEN_MONTHS_VILLAGE);
			}
		});

		addListnersToPlaceStayed10TO14MonthsFields(
				placeStayedTenToFourteenRegion,
				placeStayedTenToFourteenDistrict,
				placeStayedTenToFourteenCommunity);
		placeStayedTenToFourteenRegion.addItems(FacadeProvider.getRegionFacade().getAllActiveByServerCountry());

		setReadOnly(true, PersonDto.APPROXIMATE_AGE_REFERENCE_DATE);
		setRequired(true, PersonDto.FIRST_NAME, PersonDto.LAST_NAME, PersonDto.SEX);
		setVisible(
				false,
				PersonDto.DEATH_DATE,
				PersonDto.DEATH_PLACE_TYPE,
				PersonDto.DEATH_PLACE_DESCRIPTION,
				PersonDto.BURIAL_DATE,
				PersonDto.BURIAL_PLACE_DESCRIPTION,
				PersonDto.BURIAL_CONDUCTOR,
				PersonDto.CAUSE_OF_DEATH,
				PersonDto.CAUSE_OF_DEATH_DETAILS,
				PersonDto.CAUSE_OF_DEATH_DISEASE,
				PersonDto.GHANA_CARD, PersonDto.NATIONAL_HEALTH_ID, PersonDto.PASSPORT_NUMBER);

		FieldHelper.setVisibleWhen(getFieldGroup(), PersonDto.EDUCATION_DETAILS, PersonDto.EDUCATION_TYPE, Arrays.asList(EducationType.OTHER), true);

		FieldHelper.addSoftRequiredStyle(
				presentCondition,
				sexComboBox,
				deathDate,
				deathPlaceDesc,
				deathPlaceType,
				causeOfDeathField,
				causeOfDeathDiseaseField,
				causeOfDeathDetailsField,
				burialDate,
				burialPlaceDesc,
				burialConductor);
		// Lu Salmonellosis renders the place-of-work text field unconditionally and hides the WorkPlace enum;
		// other diseases keep the existing dependent-visibility binding.
		boolean isLuxSalmonellosis = disease == Disease.SALMONELLOSIS && isConfiguredServer(CountryHelper.COUNTRY_CODE_LUXEMBOURG);
		if (isLuxSalmonellosis) {
			setVisibleClear(false, PersonDto.WORK_PLACE);
			getField(PersonDto.WORK_PLACE_TEXT).setVisible(true);
		} else {
			FieldHelper.setVisibleWhen(getFieldGroup(), PersonDto.WORK_PLACE_TEXT, PersonDto.WORK_PLACE, WorkPlace.OTHER, true);
		}

		// Set initial visibilities

		initializeVisibilitiesAndAllowedVisibilities();
		initializeAccessAndAllowedAccesses();

		if (!getField(PersonDto.ADDRESS).isVisible())
			addressHeader.setVisible(false);
		if (!getField(PersonDto.ADDRESSES).isVisible())
			addressesHeader.setVisible(false);
		contactInformationHeader.setVisible(false);


		FieldHelper.setRequiredWhenNotNull(getFieldGroup(), PersonDto.APPROXIMATE_AGE, PersonDto.APPROXIMATE_AGE_TYPE);
		addFieldListeners(PersonDto.APPROXIMATE_AGE, e -> {
			@SuppressWarnings("unchecked")
			Field<ApproximateAgeType> ageTypeField = (Field<ApproximateAgeType>) getField(PersonDto.APPROXIMATE_AGE_TYPE);
			if (!ageTypeField.isReadOnly()) {
				if (e.getProperty().getValue() == null) {
					ageTypeField.clear();
				} else {
					if (ageTypeField.isEmpty()) {
						ageTypeField.setValue(ApproximateAgeType.YEARS);
					}
				}
			}
		});

		addFieldListeners(PersonDto.BIRTH_DATE_DD, e -> {
			updateApproximateAge();
			updateReadyOnlyApproximateAge();
		});

		addFieldListeners(PersonDto.BIRTH_DATE_MM, e -> {
			updateApproximateAge();
			updateReadyOnlyApproximateAge();
		});

		addFieldListeners(PersonDto.BIRTH_DATE_YYYY, e -> {
			updateApproximateAge();
			updateReadyOnlyApproximateAge();
			updateLegalGuardianSection(false);
			updateLegalGuardianSection(false);
		});

		addFieldListeners(PersonDto.DEATH_DATE, e -> updateApproximateAge());

		addListenersToInfrastructureFields(
				cbPlaceOfBirthRegion,
				cbPlaceOfBirthDistrict,
				cbPlaceOfBirthCommunity,
				placeOfBirthFacilityType,
				cbPlaceOfBirthFacility,
				tfPlaceOfBirthFacilityDetails,
				true);
		cbPlaceOfBirthRegion.addItems(FacadeProvider.getRegionFacade().getAllActiveByServerCountry());

		this.presentConditionChangeListener = new PresentConditionChangeListener();
		addFieldListeners(PersonDto.PRESENT_CONDITION, presentConditionChangeListener);

		causeOfDeathField.addValueChangeListener(e -> {
			boolean causeOfDeathVisible = presentCondition.getValue() != PresentCondition.ALIVE
					&& presentCondition.getValue() != PresentCondition.UNKNOWN
					&& presentCondition.getValue() != null
					&& disease != Disease.CORONAVIRUS;
			toggleCauseOfDeathFields(causeOfDeathVisible);
		});

		causeOfDeathDiseaseField.addValueChangeListener(e -> {
			boolean causeOfDeathVisible = presentCondition.getValue() != PresentCondition.ALIVE
					&& presentCondition.getValue() != PresentCondition.UNKNOWN
					&& disease != Disease.CORONAVIRUS;
			toggleCauseOfDeathFields(causeOfDeathVisible);
		});

		addValueChangeListener(e -> fillDeathAndBurialFields(deathPlaceType, deathPlaceDesc, burialPlaceDesc));

		deathDate.addValidator(
				new DateComparisonValidator(
						deathDate,
						this::calcBirthDateValue,
						false,
						false,
						I18nProperties.getValidationError(Validations.afterDate, deathDate.getCaption(), birthDateYear.getCaption())));
		deathDate.addValidator(
				new DateComparisonValidator(
						deathDate,
						burialDate,
						true,
						false,
						I18nProperties.getValidationError(Validations.beforeDate, deathDate.getCaption(), burialDate.getCaption())));
		deathDate.addValueChangeListener(value -> {
			deathDate.setValidationVisible(!deathDate.isValid());
			burialDate.setValidationVisible(!burialDate.isValid());
		});
		burialDate.addValidator(
				new DateComparisonValidator(
						burialDate,
						this::calcBirthDateValue,
						false,
						false,
						I18nProperties.getValidationError(Validations.afterDate, burialDate.getCaption(), birthDateYear.getCaption())));
		burialDate.addValidator(
				new DateComparisonValidator(
						burialDate,
						deathDate,
						false,
						false,
						I18nProperties.getValidationError(Validations.afterDate, burialDate.getCaption(), deathDate.getCaption())));
		burialDate.addValueChangeListener(b -> {
			deathDate.setValidationVisible(!deathDate.isValid());
			burialDate.setValidationVisible(!burialDate.isValid());
		});

		// Update the list of days according to the selected month and year
		birthDateYear.addValueChangeListener(e -> {
			updateListOfDays((Integer) e.getProperty().getValue(), (Integer) birthDateMonth.getValue());
			birthDateMonth.markAsDirty();
			birthDateDay.markAsDirty();
			deathDate.setValidationVisible(!deathDate.isValid());
			burialDate.setValidationVisible(!burialDate.isValid());
		});
		birthDateMonth.addValueChangeListener(e -> {
			updateListOfDays((Integer) birthDateYear.getValue(), (Integer) e.getProperty().getValue());
			birthDateYear.markAsDirty();
			birthDateDay.markAsDirty();
			deathDate.setValidationVisible(!deathDate.isValid());
			burialDate.setValidationVisible(!burialDate.isValid());
		});
		birthDateDay.addValueChangeListener(e -> {
			birthDateYear.markAsDirty();
			birthDateMonth.markAsDirty();
			deathDate.setValidationVisible(!deathDate.isValid());
			burialDate.setValidationVisible(!burialDate.isValid());
		});

		addValueChangeListener((e) -> {
			/*ValidationUtils.initComponentErrorValidator(
					externalTokenField,
					getValue().getExternalToken(),
					Validations.duplicateExternalToken,
					externalTokenWarningLabel,
					(externalToken) -> FacadeProvider.getPersonFacade().doesExternalTokenExist(externalToken, getValue().getUuid()));*/

			if (FacadeProvider.getConfigFacade().isConfiguredCountry(CountryHelper.COUNTRY_CODE_LUXEMBOURG)) {
				ValidationUtils.initComponentErrorValidator(
					nationalHealthId,
					nationalHealthId.getValue(),
					Validations.invalidNationalHealthId,
					nationalHealthIdWarningLabel,
					nationalHealthIdValue -> !LuxembourgNationalHealthIdValidator.isValid(
						nationalHealthIdValue,
						(Integer) birthDateYear.getValue(),
						(Integer) birthDateMonth.getValue(),
						(Integer) birthDateDay.getValue()),
					ErrorLevel.WARNING);
			}

			personContactDetailsField.setThisPerson((PersonDto) e.getProperty().getValue());
		});

		generalCommentLabel = new Label(I18nProperties.getPrefixCaption(PersonDto.I18N_PREFIX, PersonDto.ADDITIONAL_DETAILS));
		generalCommentLabel.addStyleName(H3);
		getContent().addComponent(generalCommentLabel, GENERAL_COMMENT_LOC);
		generalCommentLabel.setVisible(false);

		TextArea additionalDetails = addField(PersonDto.ADDITIONAL_DETAILS, TextArea.class);
		additionalDetails.setRows(6);
		additionalDetails.setDescription(
			I18nProperties.getPrefixDescription(PersonDto.I18N_PREFIX, PersonDto.ADDITIONAL_DETAILS, "") + "\n"
				+ I18nProperties.getDescription(Descriptions.descGdpr));
		CssStyles.style(additionalDetails, CssStyles.CAPTION_HIDDEN);


		occuDetails = addField(PersonDto.OCCUPATION_DETAILS, TextField.class);
		occuDetails.setCaption("Please Specify Occupation");

//		ethnicity
		ethnicityField = addField(PersonDto.ETHNICITY, TextField.class);
		ethnicityField.setVisible(false);

		investigatorName = addField(PersonDto.INVESTIGATOR_NAME, TextField.class);
		investigatorTitle = addField(PersonDto.INVESTIGATOR_TITLE, TextField.class);
		investigatorUnit = addField(PersonDto.INVESTIGATOR_UNIT, TextField.class);
		investigatorAddress = addField(PersonDto.INVESTIGATOR_ADDRESS, TextField.class);
		investigatorTel = addField(PersonDto.INVESTIGATOR_TEL, TextField.class);

		addressesHeader.setVisible(false);
		contactInformationHeader.setVisible(false);

		setFieldsVisible(false,
				deathDate, tfGestationAgeAtBirth, tfBirthWeight, deathPlaceType, deathPlaceDesc, burialDate, burialPlaceDesc, burialConductor,
				salutation, otherSalutation, numberOfPeople, numberOfOtherContacts, nickie, maiden, nationality, homeaddrecreational, additionalDetails,
				investigatorName, investigatorTitle, investigatorUnit, investigatorAddress, investigatorTel);

		DiseaseConfigurations.applyConfiguration(disease, this);
        hideFieldsForSelectedDisease(disease);

		if (disease == Disease.MEASLES) {
			setVisible(false, PersonDto.INTERNAL_TOKEN);
			setVisible(false, PersonDto.EXTERNAL_TOKEN);
			generalCommentLabel.setVisible(false);
			setVisible(false, PersonDto.ADDITIONAL_DETAILS);
			setVisible(false, PersonDto.MOTHERS_MAIDEN_NAME);
			setVisible(false, PersonDto.NICKNAME);
			setVisible(true, PersonDto.GHANA_CARD, PersonDto.NATIONAL_HEALTH_ID);
		}

		if (caseOrigin == CaseOrigin.POINT_OF_ENTRY) {
			setVisible(true, PersonDto.PASSPORT_NUMBER);
		}

		if (disease == Disease.GUINEA_WORM) {
			generalCommentLabel.setVisible(false);
			setVisible(false, PersonDto.PRESENT_CONDITION, PersonDto.NATIONAL_HEALTH_ID, PersonDto.GHANA_CARD, PersonDto.BIRTH_DATE_YYYY,
					PersonDto.BIRTH_DATE_MM, PersonDto.BIRTH_DATE_DD, PersonDto.ADDITIONAL_DETAILS, PersonDto.EDUCATION_TYPE, PersonDto.EDUCATION_DETAILS, PersonDto.MOTHERS_NAME);
			setVisible(true, PersonDto.PLACE_OF_RESIDENCE_SAME_AS_REPORTING_VILLAGE, PersonDto.ETHNICITY);
		}

		if (disease == Disease.NEONATAL_TETANUS) {
			NullableOptionGroup receivedAntenatalCare = addField(PersonDto.RECEIVED_ANTENATAL_CARE, NullableOptionGroup.class);
			TextField prenatalTotalVisits = addField(PersonDto.PRENATAL_TOTAL_VISITS, TextField.class);
			prenatalTotalVisits.setConversionError(I18nProperties.getValidationError(Validations.onlyIntegerNumbersAllowed, prenatalTotalVisits.getCaption()));
			NullableOptionGroup attendedByTrainedTba = addField(PersonDto.ATTENDED_BY_TRAINED_TBA, NullableOptionGroup.class);
			TextField attendedByTrainedTbaMidwifeName = addField(PersonDto.ATTENDED_BY_TRAINED_TBA_MIDWIFE_NAME, TextField.class);
			NullableOptionGroup attendedByDoctorNurse = addField(PersonDto.ATTENDED_BY_DOCTOR_NURSE, NullableOptionGroup.class);
			attendedByDoctorNurse.addItems(AttendedBy.values());
			locationOfBirthField.setVisible(true);
			birthInInstitutionField.setVisible(true);
			personContactDetailsField.setVisible(false);

			occupationHeader.setVisible(false);

//			(cbPlaceOfBirthRegion, cbPlaceOfBirthCommunity, cbPlaceOfBirthCommunity, placeOfBirthFacilityType, cbPlaceOfBirthFacility) visible birthInInstitutionField is yes
			FieldHelper.setVisibleWhen(
					birthInInstitutionField,
					Arrays.asList(cbPlaceOfBirthRegion, cbPlaceOfBirthDistrict, cbPlaceOfBirthCommunity, cbPlaceOfBirthFacility),
					Arrays.asList(YesNoUnknown.YES),
					true);



			NullableOptionGroup cutCordWithSterileBlade = addField(PersonDto.CUT_CORD_WITH_STERILE_BLADE, NullableOptionGroup.class);
			NullableOptionGroup cordTreatedWithAnything = addField(PersonDto.CORD_TREATED_WITH_ANYTHING, NullableOptionGroup.class);
			TextField cordTreatedWithAnythingWhere = addField(PersonDto.CORD_TREATED_WITH_ANYTHING_WHERE, TextField.class);

			FieldHelper.setVisibleWhen(getFieldGroup(), PersonDto.ATTENDED_BY_TRAINED_TBA_MIDWIFE_NAME, PersonDto.ATTENDED_BY_TRAINED_TBA, YesNoUnknown.YES, true);
			FieldHelper.setVisibleWhen(getFieldGroup(), PersonDto.CORD_TREATED_WITH_ANYTHING_WHERE, PersonDto.CORD_TREATED_WITH_ANYTHING, YesNoUnknown.YES, true);

			setVisible(false, PersonDto.PRESENT_CONDITION, PersonDto.NATIONAL_HEALTH_ID, PersonDto.GHANA_CARD, PersonDto.PASSPORT_NUMBER, PersonDto.EDUCATION_TYPE, PersonDto.OCCUPATION_DETAILS, PersonDto.MARRIAGE_STATUS);
		}

		if (personContext == PersonContext.CASE) {
			// Either the date of birth or the approximate age is mandatory for case persons; registered after all
			// disease specific visibility changes so that hidden fields are never marked as required
			addFieldListeners(PersonDto.BIRTH_DATE_YYYY, e -> updateBirthDateOrApproximateAgeRequirement());
			addFieldListeners(PersonDto.APPROXIMATE_AGE, e -> updateBirthDateOrApproximateAgeRequirement());
			updateBirthDateOrApproximateAgeRequirement();
		}

		hasGuardian = addCustomField(HAS_GUARDIAN, Boolean.class, CheckBox.class);

		isIncapacitated = addField(PersonDto.IS_INCAPACITATED, CheckBox.class);
		isIncapacitated.addValueChangeListener(e -> updateLegalGuardianSection(true));

		isEmancipated = addField(PersonDto.IS_EMANCIPATED, CheckBox.class);
		isEmancipated.addValueChangeListener(e -> onEmancipatedChange());
		isEmancipated.setVisible(false);
		hasGuardian.setEnabled(false);
		hasGuardian.setValue(Boolean.TRUE);
		nameOfGuardians.setVisible(true);
		minimumAdultAge = FacadeProvider.getConfigFacade().getMinimumAdultAge();
		minimumEmancipatedAge = FacadeProvider.getConfigFacade().getMinimumEmancipatedAge();

		if (disease != null && !PERINATAL_DISEASES.contains(disease)) {
			perinatalDetailsHeader.setVisible(false);
		}
	}

	private int getApproximateAgeInYears() {
		Date birthDate = calcBirthDateValue();
		if (birthDate != null) {
			Pair<Integer, ApproximateAgeType> pair =
				ApproximateAgeHelper.getApproximateAge(birthDate, (Date) getFieldGroup().getField(PersonDto.DEATH_DATE).getValue());
			if ((pair.getElement0() != null) && (pair.getElement1() == ApproximateAgeType.YEARS)) {
				return pair.getElement0();
			}
		}
		return -1;
	}

	private void onEmancipatedChange() {
		boolean isEmancipatedChecked = (isEmancipated != null) && (isEmancipated.getValue());
		hasGuardian.setValue(!isEmancipatedChecked);
		if (isEmancipatedChecked) {
			nameOfGuardians.setValue("");
		}
		updateHasGuardianCheckBox(isEmancipatedChecked);
	}

	private void updateLegalGuardianSection(boolean isInitialized) {
		boolean isIncapacitatedChecked = (isIncapacitated == null) || (isIncapacitated.getValue());
		boolean isEmancipatedChecked = (isEmancipated != null) && (isEmancipated.getValue());
		int approximateAge = getApproximateAgeInYears();
		boolean canBeEmancipated = personCanBeEmancipated(approximateAge, isEmancipatedChecked);
		isEmancipated.setVisible(!isIncapacitatedChecked && canBeEmancipated);
		hasGuardian.setValue(isIncapacitatedChecked || approximateAge < minimumAdultAge);
		if (getApproximateAgeInYears() < minimumAdultAge) {
			nameOfGuardians.setValue(getValue().getNamesOfGuardians());
		}
		updateHasGuardianCheckBox(false);
		hardResetNameOfGuardians(isInitialized);
	}

	private boolean personCanBeEmancipated(int approximateAge, boolean change) {
		boolean canBeEmancipated;
		if (approximateAge == -1 && (approximateAgeField).getValue() != null) {
			canBeEmancipated = false;
		} else {
			canBeEmancipated = approximateAge >= minimumEmancipatedAge && approximateAge < minimumAdultAge;
		}
		if (!canBeEmancipated && (approximateAgeField).getValue() != null) {
			Integer age = parseApproximateAge(approximateAgeField.getValue());
			if (age != null && approximateAgeTypeField.getValue() == ApproximateAgeType.YEARS) {
				canBeEmancipated = age >= minimumEmancipatedAge && age < minimumAdultAge;
				if (change) {
					isEmancipated.setValue(canBeEmancipated);
				}
			}
		}
		return canBeEmancipated;
	}

	private Integer parseApproximateAge(String ageString) {
		if (ageString == null || ageString.trim().isEmpty()) {
			return null;
		}
		try {
			// Remove any formatting characters (commas, spaces) and parse only digits
			String cleanedAge = ageString.replaceAll("[^0-9]", "");
			return cleanedAge.isEmpty() ? null : Integer.parseInt(cleanedAge);
		} catch (NumberFormatException e) {
			return null;
		}
	}

	private void hardResetNameOfGuardians(boolean isInitialized) {
		boolean isIncapacitatedChecked = (isIncapacitated != null) && (isIncapacitated.getValue());
		if (getApproximateAgeInYears() != -1 && getApproximateAgeInYears() >= minimumAdultAge && !isIncapacitatedChecked && isInitialized) {
			nameOfGuardians.setValue("");
		}
	}

	private void updateHasGuardianCheckBox(boolean onEmancipatedChange) {
		boolean isIncapacitatedChecked = (isIncapacitated != null) && (isIncapacitated.getValue());
		boolean isEmancipatedChecked = (isEmancipated != null) && (isEmancipated.getValue());
		boolean canBe = personCanBeEmancipated(getApproximateAgeInYears(), onEmancipatedChange);
		if ((!canBe || isIncapacitatedChecked) && isEmancipatedChecked) {
			isEmancipatedChecked = false;
			isEmancipated.setValue(Boolean.FALSE);
			isIncapacitated.setVisible(true);
		}
		if (isEmancipatedChecked) {
			hasGuardian.setVisible(false);
			nameOfGuardians.setVisible(false);
			isIncapacitated.setVisible(false);
			return;
		} else {
			isIncapacitated.setVisible(true);
			hasGuardian.setValue(Boolean.TRUE);
		}
		Date birthDate = calcBirthDateValue();
		boolean isChildOrUnknownDate = getApproximateAgeInYears() < minimumAdultAge;
		nameOfGuardians.setVisible(isChildOrUnknownDate || isIncapacitatedChecked);
		hasGuardian.setVisible(isChildOrUnknownDate || isIncapacitatedChecked);
		if ((birthDate == null) || isChildOrUnknownDate) {
			hasGuardian.setValue(Boolean.TRUE);
		}
	}

	private void updateBirthDateOrApproximateAgeRequirement() {
		FieldHelper.setBirthDateOrApproximateAgeRequired(
				personContext == PersonContext.CASE,
				getField(PersonDto.BIRTH_DATE_YYYY),
				getField(PersonDto.APPROXIMATE_AGE),
				getField(PersonDto.APPROXIMATE_AGE_TYPE));
	}

	public void hideFieldsForSelectedDisease(Disease disease) {
		Set<String> disabledFields = PersonFormConfiguration.getDisabledFieldsForDisease(disease);
		for (String field : disabledFields) {
			disableField(field);
		}
	}

	private void disableField(String field) {
		setVisible(false, field);


		//coronavius
		if (disease == Disease.CORONAVIRUS) {
			setVisible(false, PersonDto.EDUCATION_DETAILS, PersonDto.EDUCATION_TYPE, PersonDto.MOTHERS_NAME, PersonDto.FATHERS_NAME, PersonDto.ADDITIONAL_DETAILS);
		}

	}
	@Override
	public void setValue(PersonDto newFieldValue) {
		super.setValue(newFieldValue);
		initializePresentConditionField();
		updateBirthDateOrApproximateAgeRequirement();

		// HACK: Binding to the fields will call field listeners that may clear/modify the values of other fields.
		// this hopefully resets everything to its correct value
		addressForm.discard();
	}

	private void addListenersToInfrastructureFields(
			ComboBox regionField,
			ComboBox districtField,
			ComboBox communityField,
			ComboBox typeField,
			ComboBox facilityField,
			TextField detailsField,
			boolean allowNoneFacility) {
		regionField.addValueChangeListener(e -> {
			RegionReferenceDto regionDto = (RegionReferenceDto) e.getProperty().getValue();
			FieldHelper
					.updateItems(districtField, regionDto != null ? FacadeProvider.getDistrictFacade().getAllActiveByRegion(regionDto.getUuid()) : null);
		});
		districtField.addValueChangeListener(e -> {
			DistrictReferenceDto districtDto = (DistrictReferenceDto) e.getProperty().getValue();
			FieldHelper.updateItems(
					communityField,
					districtDto != null ? FacadeProvider.getCommunityFacade().getAllActiveByDistrict(districtDto.getUuid()) : null);
			updateFacilities(facilityField, typeField, communityField, districtField, allowNoneFacility);
		});
		communityField.addValueChangeListener(e -> updateFacilities(facilityField, typeField, communityField, districtField, allowNoneFacility));
		typeField.addValueChangeListener(e -> updateFacilities(facilityField, typeField, communityField, districtField, allowNoneFacility));
		FieldHelper.updateItems(
				facilityField,
				Collections.singletonList(FacadeProvider.getFacilityFacade().getReferenceByUuid(FacilityDto.NONE_FACILITY_UUID)));
		facilityField.addValueChangeListener(e -> {
			updateFacilityDetailsVisibility(detailsField, (FacilityReferenceDto) e.getProperty().getValue());
		});
		// Set initial visibility
		updateFacilityDetailsVisibility(detailsField, (FacilityReferenceDto) facilityField.getValue());
	}

	private void addListnersToPlaceStayed10TO14MonthsFields(
			ComboBox regionField,
			ComboBox districtField,
			ComboBox communityField) {

		regionField.addValueChangeListener(e -> {
			RegionReferenceDto regionDto = (RegionReferenceDto) e.getProperty().getValue();
			FieldHelper.updateItems(districtField, regionDto != null ? FacadeProvider.getDistrictFacade().getAllActiveByRegion(regionDto.getUuid()) : null);
		});
		districtField.addValueChangeListener(e -> {
			DistrictReferenceDto districtDto = (DistrictReferenceDto) e.getProperty().getValue();
			FieldHelper.updateItems(
					communityField,
					districtDto != null ? FacadeProvider.getCommunityFacade().getAllActiveByDistrict(districtDto.getUuid()) : null);
		});
	}


	private void updateFacilities(
			ComboBox facilityField,
			ComboBox typeField,
			ComboBox communityField,
			ComboBox districtField,
			boolean allowNoneFacility) {
		typeField.setValue(FacilityType.HOSPITAL);
		if (typeField.getValue() != null) {
			FieldHelper.updateItems(
					facilityField,
					communityField.getValue() != null
							? FacadeProvider.getFacilityFacade()
							.getActiveFacilitiesByCommunityAndType(
									(CommunityReferenceDto) communityField.getValue(),
									(FacilityType) typeField.getValue(),
									true,
									false, true, true)
							: districtField.getValue() != null
							? FacadeProvider.getFacilityFacade()
							.getActiveFacilitiesByDistrictAndType(
									(DistrictReferenceDto) districtField.getValue(),
									(FacilityType) typeField.getValue(),
									true,
									false, true, true)
							: null);
		} else {
			if (allowNoneFacility) {
				// "home or other place" as fallback
				FieldHelper.updateItems(
						facilityField,
						Collections.singletonList(FacadeProvider.getFacilityFacade().getReferenceByUuid(FacilityDto.NONE_FACILITY_UUID)));
			} else {
				FieldHelper.removeItems(facilityField);
			}
		}
	}
	private void updateListOfDays(Integer selectedYear, Integer selectedMonth) {
		if (!birthDateDay.isReadOnly()) {
			Integer currentlySelected = (Integer) birthDateDay.getValue();
			birthDateDay.removeAllItems();
			birthDateDay.addItems(DateHelper.getDaysInMonth(selectedMonth, selectedYear));
			if (birthDateDay.containsId(currentlySelected)) {
				birthDateDay.setValue(currentlySelected);
			}
		}
	}

	private void initializePresentConditionField() {
		PresentCondition presentCondition = getValue().getPresentCondition();
		ComboBox presentConditionField = getField(PersonDto.PRESENT_CONDITION);
		if (this.disease != null || FacadeProvider.getDiseaseConfigurationFacade().getDefaultDisease() != null) {
			Disease disease = this.disease != null ? this.disease : FacadeProvider.getDiseaseConfigurationFacade().getDefaultDisease();
			if (disease == Disease.UNSPECIFIED_VHF || disease == Disease.DENGUE) {
				List<PresentCondition> validValues = Arrays.asList(PresentCondition.ALIVE, PresentCondition.UNKNOWN);
				FieldHelper.updateEnumData(presentConditionField, validValues);
			} else if (disease == Disease.AFP) {
				setVisible(false, PersonDto.PRESENT_CONDITION, PersonDto.MARRIAGE_STATUS, PersonDto.OCCUPATION_DETAILS);
				setVisible(true, PersonDto.OTHER_ID);
			} else if (disease == Disease.MEASLES) {
				List<PresentCondition> validValues = Arrays.asList(PresentCondition.ALIVE, PresentCondition.UNKNOWN);
				FieldHelper.updateEnumData(presentConditionField, validValues);
				occupationHeader.setVisible(false);
				occupationTitleHeadingLabel.setVisible(false);
				setVisible(false, PersonDto.PRESENT_CONDITION, PersonDto.NATIONAL_HEALTH_ID, PersonDto.GHANA_CARD, PersonDto.OCCUPATION_DETAILS, PersonDto.EDUCATION_TYPE, PersonDto.MOTHERS_NAME, PersonDto.FATHERS_NAME);
			} else if (disease == Disease.CORONAVIRUS) {
				List<PresentCondition> validValues = Arrays.asList(PresentCondition.ALIVE, PresentCondition.DEAD);
				FieldHelper.updateEnumData(presentConditionField, validValues);
				setVisible(true, PersonDto.GHANA_CARD, PersonDto.NATIONAL_HEALTH_ID, PersonDto.PASSPORT_NUMBER, PersonDto.OTHER_ID);
				occupationHeader.setVisible(false);
			} else if (disease == Disease.CHOLERA) {
				List<PresentCondition> validValues = Arrays.asList();
				FieldHelper.updateEnumData(presentConditionField, validValues);
				occupationHeader.setVisible(false);
				setVisible(false, PersonDto.PRESENT_CONDITION, PersonDto.MOTHERS_NAME, PersonDto.FATHERS_NAME, PersonDto.NATIONAL_HEALTH_ID, PersonDto.PASSPORT_NUMBER, PersonDto.GHANA_CARD, PersonDto.MARRIAGE_STATUS, PersonDto.OCCUPATION_DETAILS, PersonDto.EDUCATION_TYPE);
				personContactDetailsField.setVisible(false);
			}
			 else {
				FieldVisibilityCheckers fieldVisibilityCheckers = FieldVisibilityCheckers.withDisease(disease);
				List<PresentCondition> validValues = Arrays.stream(PresentCondition.values())
						.filter(c -> fieldVisibilityCheckers.isVisible(PresentCondition.class, c.name()))
						.collect(Collectors.toList());
				PresentCondition currentValue = (PresentCondition) presentConditionField.getValue();
				if (currentValue != null && !validValues.contains(currentValue)) {
					validValues.add(currentValue);
				}
				presentConditionField.removeValueChangeListener(presentConditionChangeListener);
				FieldHelper.updateEnumData(presentConditionField, validValues);
				presentConditionField.addValueChangeListener(presentConditionChangeListener);
			}
		}
		/*
		 * It may happen that the person currently has a present condition that usually shall not be shown for the form's disease.
		 * In that case, the present condition is added as a selectable item here.
		 */
		if (presentCondition != null && presentConditionField.getItem(presentCondition) == null) {
			Item currentItem = presentConditionField.addItem(presentCondition);
			currentItem.getItemProperty(SormasFieldGroupFieldFactory.CAPTION_PROPERTY_ID).setValue(presentCondition.toString());
		}
	}

	@Override
	protected String createHtmlLayout() {
		if (disease != null) {
			switch (disease) {
				case GUINEA_WORM:
					return GUINEA_WORM_LAYOUT;
				case IMMEDIATE_CASE_BASED_FORM_OTHER_CONDITIONS:
					return IDSR_LAYOUT;
				case CSM:
					return CSM_LAYOUT;
				case YELLOW_FEVER:
					return YELLOW_FEVER_LAYOUT;
				case MONKEYPOX:
					return MPOX_LAYOUT;
				default:
					return HTML_LAYOUT;
			}
		}
		return HTML_LAYOUT;
	}


	private void updateReadyOnlyApproximateAge() {
		boolean readonly = false;
		if (getFieldGroup().getField(PersonDto.BIRTH_DATE_YYYY).getValue() != null) {
			readonly = true;
		}
		getFieldGroup().getField(PersonDto.APPROXIMATE_AGE).setReadOnly(readonly);
		getFieldGroup().getField(PersonDto.APPROXIMATE_AGE_TYPE).setReadOnly(readonly);
	}
	private Date calcBirthDateValue() {
		if (getFieldGroup().getField(PersonDto.BIRTH_DATE_YYYY).getValue() != null) {
			Calendar birthDateCalendar = new GregorianCalendar();
			birthDateCalendar.set(
					(Integer) getFieldGroup().getField(PersonDto.BIRTH_DATE_YYYY).getValue(),
					getFieldGroup().getField(PersonDto.BIRTH_DATE_MM).getValue() != null
							? (Integer) getFieldGroup().getField(PersonDto.BIRTH_DATE_MM).getValue() - 1
							: 0,
					getFieldGroup().getField(PersonDto.BIRTH_DATE_DD).getValue() != null
							? (Integer) getFieldGroup().getField(PersonDto.BIRTH_DATE_DD).getValue()
							: 1);
			return birthDateCalendar.getTime();
		}
		return null;
	}
	private void updateApproximateAge() {
		String approximateAge = null;
		ApproximateAgeType approximateAgeType = null;
		Date birthDate = calcBirthDateValue();
		if (birthDate != null) {
			Pair<Integer, ApproximateAgeType> pair =
					ApproximateAgeHelper.getApproximateAge(birthDate, (Date) getFieldGroup().getField(PersonDto.DEATH_DATE).getValue());
			if (pair.getElement0() != null) {
				approximateAge = String.valueOf(pair.getElement0());
			}
			approximateAgeType = pair.getElement1();
		}
		TextField approximateAgeField = (TextField) getFieldGroup().getField(PersonDto.APPROXIMATE_AGE);
		approximateAgeField.setReadOnly(false);
		approximateAgeField.setValue(approximateAge);
		approximateAgeField.setReadOnly(true);
		AbstractSelect approximateAgeTypeSelect = (AbstractSelect) getFieldGroup().getField(PersonDto.APPROXIMATE_AGE_TYPE);
		approximateAgeTypeSelect.setReadOnly(false);
		approximateAgeTypeSelect.setValue(approximateAgeType);
		approximateAgeTypeSelect.setReadOnly(true);
	}
	/*private void toggleOccupationMetaFields() {
		OccupationType type = (OccupationType) ((AbstractSelect) getFieldGroup().getField(PersonDto.OCCUPATION_TYPE)).getValue();
		if (type != null) {
			switch (type) {
			case BUSINESSMAN_WOMAN:
			case TRANSPORTER:
			*//*case OTHER:
				setVisible(true, PersonDto.OCCUPATION_DETAILS);*//*
				break;
			default:
				//setVisible(false, PersonDto.OCCUPATION_DETAILS);
				break;
			}
		}
	}*/

	public void hidePassportNumber(){
		setVisible(false, PersonDto.PASSPORT_NUMBER);
	}

	public void showPassportNumber(){
		setVisible(true, PersonDto.PASSPORT_NUMBER);
	}



	private void updateFacilityDetailsVisibility(TextField detailsField, FacilityReferenceDto facility) {
		if (facility == null) {
			detailsField.setVisible(false);
			detailsField.clear();
			return;
		}
		boolean otherFacility = facility.getUuid().equals(FacilityDto.OTHER_FACILITY_UUID);
		boolean noneFacility = facility.getUuid().equals(FacilityDto.NONE_FACILITY_UUID);
		boolean visibleAndRequired = otherFacility || noneFacility;
		detailsField.setVisible(visibleAndRequired);
		if (otherFacility) {
			detailsField.setCaption(I18nProperties.getPrefixCaption(CaseDataDto.I18N_PREFIX, CaseDataDto.HEALTH_FACILITY_DETAILS));
		}
		if (noneFacility) {
			detailsField.setCaption(I18nProperties.getCaption(Captions.CaseData_noneHealthFacilityDetails));
		}
		if (!visibleAndRequired) {
			detailsField.clear();
		}
	}
	private void toggleCauseOfDeathFields(boolean causeOfDeathVisible) {
		if (!causeOfDeathVisible) {
			causeOfDeathField.setVisible(false);
			causeOfDeathDiseaseField.setVisible(false);
			causeOfDeathDetailsField.setVisible(false);
			causeOfDeathField.setValue(null);
//			causeOfDeathDiseaseField.setValue(null);
//			causeOfDeathDetailsField.setValue(null);
			getField(PersonDto.DEATH_PLACE_TYPE).setValue(null);
			getField(PersonDto.DEATH_PLACE_DESCRIPTION).setValue(null);
		} else {
			if (isVisibleAllowed(causeOfDeathField)) {
				causeOfDeathField.setVisible(true);
			}
			if (causeOfDeathField.getValue() == null) {
				causeOfDeathDiseaseField.setVisible(false);
				causeOfDeathDetailsField.setVisible(false);
//				causeOfDeathDiseaseField.setValue(null);
//				causeOfDeathDetailsField.setValue(null);
			} else if (causeOfDeathField.getValue() == CauseOfDeath.EPIDEMIC_DISEASE) {
				if (isVisibleAllowed(causeOfDeathDiseaseField)) {
					causeOfDeathDiseaseField.setVisible(true);
				}
				if (causeOfDeathDiseaseField.getValue() == Disease.OTHER) {
					if (isVisibleAllowed(causeOfDeathDetailsField)) {
						causeOfDeathDetailsField.setVisible(true);
					}
				} else {
					causeOfDeathDetailsField.setVisible(false);
				}
				/*if (causeOfDeathDiseaseField.getValue() == null) {
					causeOfDeathDiseaseField.setValue(disease);
				}*/
				if (disease == Disease.OTHER) {
					causeOfDeathDetailsField.setValue(diseaseDetails);
				}
			} else {
				causeOfDeathDiseaseField.setVisible(false);
				causeOfDeathDiseaseField.setValue(null);
				if (isVisibleAllowed(causeOfDeathDetailsField)) {
					causeOfDeathDetailsField.setVisible(true);
				}
			}
		}
	}
	private void setItemCaptionsForMonths(AbstractSelect months) {
		months.setItemCaption(1, I18nProperties.getEnumCaption(Month.JANUARY));
		months.setItemCaption(2, I18nProperties.getEnumCaption(Month.FEBRUARY));
		months.setItemCaption(3, I18nProperties.getEnumCaption(Month.MARCH));
		months.setItemCaption(4, I18nProperties.getEnumCaption(Month.APRIL));
		months.setItemCaption(5, I18nProperties.getEnumCaption(Month.MAY));
		months.setItemCaption(6, I18nProperties.getEnumCaption(Month.JUNE));
		months.setItemCaption(7, I18nProperties.getEnumCaption(Month.JULY));
		months.setItemCaption(8, I18nProperties.getEnumCaption(Month.AUGUST));
		months.setItemCaption(9, I18nProperties.getEnumCaption(Month.SEPTEMBER));
		months.setItemCaption(10, I18nProperties.getEnumCaption(Month.OCTOBER));
		months.setItemCaption(11, I18nProperties.getEnumCaption(Month.NOVEMBER));
		months.setItemCaption(12, I18nProperties.getEnumCaption(Month.DECEMBER));
	}
	private void fillDeathAndBurialFields(AbstractSelect deathPlaceType, TextField deathPlaceDesc, TextField burialPlaceDesc) {
		if (deathPlaceType.isVisible() && deathPlaceType.getValue() == null) {
			if (deathPlaceDesc.isVisible() && StringUtils.isBlank(deathPlaceDesc.getValue())) {
				deathPlaceDesc.setValue(getValue().getAddress().buildCaption());
			}
		}
		if (burialPlaceDesc.isVisible() && StringUtils.isBlank(burialPlaceDesc.getValue())) {
			burialPlaceDesc.setValue(getValue().getAddress().buildCaption());
		}
	}

	public void setPerson(PersonDto person) {

		this.person = person;

		if (person != null) {
			setValue(person);
		} else {
			setValue(new PersonDto());
		}
	}

	public void transferDataToPersonFromCaseData(PersonDto person) {

		commit();
		PersonDto personCreated = getValue();

		person.setFirstName(personCreated.getFirstName());
		person.setLastName(personCreated.getLastName());
		person.setOtherName(personCreated.getOtherName());
		person.setBirthdateDD(personCreated.getBirthdateDD());
		person.setBirthdateMM(personCreated.getBirthdateMM());
		person.setBirthdateYYYY(personCreated.getBirthdateYYYY());
		person.setSex(personCreated.getSex());
		person.setPresentCondition(personCreated.getPresentCondition());
		person.setGhanaCard(personCreated.getGhanaCard());
		person.setNationalHealthId(personCreated.getNationalHealthId());
		person.setPassportNumber(personCreated.getPassportNumber());
		person.setOtherId(personCreated.getOtherId());
		person.setApproximateAge(personCreated.getApproximateAge());
		person.setApproximateAgeType(personCreated.getApproximateAgeType());

	}

	public void showFields(){
		setVisible(true, PersonDto.FIRST_NAME, PersonDto.LAST_NAME, PersonDto.OTHER_NAME, PersonDto.BIRTH_DATE_YYYY, PersonDto.BIRTH_DATE_MM, PersonDto.BIRTH_DATE_DD, PersonDto.APPROXIMATE_AGE, PersonDto.APPROXIMATE_AGE_TYPE, PersonDto.SEX);
		setRequired(true, PersonDto.SEX);
		personInformationHeadingLabel.setVisible(true);
	}

	public void hideLabels(){
		occupationHeader.setVisible(false);
		addressHeader.setVisible(false);
		personInformationHeadingLabel.setVisible(false);
		occupationTitleHeadingLabel.setVisible(false);
	}

	public void setFieldsEnabled(){
		setEnabled(true, PersonDto.FIRST_NAME, PersonDto.LAST_NAME, PersonDto.OTHER_NAME, PersonDto.SEX, PersonDto.BIRTH_DATE_DD);
	}

	public Window getWarningSimilarPersons() {
		return warningSimilarPersons;
	}

	@Override
	protected <F extends Field> F addFieldToLayout(CustomLayout layout, String propertyId, F field) {
		field.addValueChangeListener(e -> fireValueChange(false));
		return super.addFieldToLayout(layout, propertyId, field);
	}
	@Override
	public void setHeading(String heading) {
		personInformationHeadingLabel.setValue(heading);
	}
	private class PresentConditionChangeListener implements ValueChangeListener {
		@Override
		public void valueChange(Property.ValueChangeEvent valueChangeEvent) {
			PresentCondition type = (PresentCondition) ((AbstractSelect) getFieldGroup().getField(PersonDto.PRESENT_CONDITION)).getValue();
			if (type == null) {
				setVisible(
						false,
						PersonDto.DEATH_DATE,
						PersonDto.DEATH_PLACE_TYPE,
						PersonDto.DEATH_PLACE_DESCRIPTION,
						PersonDto.BURIAL_DATE,
						PersonDto.BURIAL_PLACE_DESCRIPTION,
						PersonDto.BURIAL_CONDUCTOR);
				getField(PersonDto.DEATH_DATE).setValue(null);
				getField(PersonDto.BURIAL_DATE).setValue(null);
				getField(PersonDto.BURIAL_PLACE_DESCRIPTION).setValue(null);
				getField(PersonDto.BURIAL_CONDUCTOR).setValue(null);
				toggleCauseOfDeathFields(false);
			} else {
				switch (type) {
					case DEAD:
						setVisible(true, PersonDto.DEATH_DATE, PersonDto.DEATH_PLACE_TYPE, PersonDto.DEATH_PLACE_DESCRIPTION);
						causeOfDeathField.setValue(CauseOfDeath.EPIDEMIC_DISEASE);
						toggleCauseOfDeathFields(true);
						setVisible(false, PersonDto.BURIAL_DATE, PersonDto.BURIAL_PLACE_DESCRIPTION, PersonDto.BURIAL_CONDUCTOR);
						if(burialDate.isVisible() && burialPlaceDesc.isVisible()){
							getField(PersonDto.BURIAL_DATE).setValue(null);
							getField(PersonDto.BURIAL_PLACE_DESCRIPTION).setValue(null);
							getField(PersonDto.BURIAL_CONDUCTOR).setValue(null);
						}
						break;
					case BURIED:
						setVisible(true, PersonDto.DEATH_DATE, PersonDto.DEATH_PLACE_TYPE, PersonDto.DEATH_PLACE_DESCRIPTION);
						causeOfDeathField.setValue(CauseOfDeath.EPIDEMIC_DISEASE);
						//@formatter:off
						setVisible(fieldVisibilityCheckers.isVisible(PersonDto.class, PersonDto.BURIAL_DATE), PersonDto.BURIAL_DATE);
						setVisible(fieldVisibilityCheckers.isVisible(PersonDto.class, PersonDto.BURIAL_PLACE_DESCRIPTION), PersonDto.BURIAL_PLACE_DESCRIPTION);
						setVisible(fieldVisibilityCheckers.isVisible(PersonDto.class, PersonDto.BURIAL_CONDUCTOR), PersonDto.BURIAL_CONDUCTOR);
						//@formatter:on
						toggleCauseOfDeathFields(true);
						break;
					default:
						setVisible(
								false,
								PersonDto.DEATH_DATE,
								PersonDto.DEATH_PLACE_TYPE,
								PersonDto.DEATH_PLACE_DESCRIPTION,
								PersonDto.BURIAL_DATE,
								PersonDto.BURIAL_PLACE_DESCRIPTION,
								PersonDto.BURIAL_CONDUCTOR);
						getField(PersonDto.DEATH_DATE).setValue(null);
						getField(PersonDto.BURIAL_DATE).setValue(null);
						getField(PersonDto.BURIAL_PLACE_DESCRIPTION).setValue(null);
						getField(PersonDto.BURIAL_CONDUCTOR).setValue(null);
						toggleCauseOfDeathFields(false);
						break;
				}
			}
			fillDeathAndBurialFields(
					getField(PersonDto.DEATH_PLACE_TYPE),
					getField(PersonDto.DEATH_PLACE_DESCRIPTION),
					getField(PersonDto.BURIAL_PLACE_DESCRIPTION));
		}
	}
}