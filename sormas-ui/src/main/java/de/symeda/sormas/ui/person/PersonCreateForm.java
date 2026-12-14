/*
 * SORMAS® - Surveillance Outbreak Response Management & Analysis System
 * Copyright © 2016-2022 Helmholtz-Zentrum für Infektionsforschung GmbH (HZI)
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

import static de.symeda.sormas.ui.utils.CssStyles.H3;
import static de.symeda.sormas.ui.utils.CssStyles.VSPACE_3;
import static de.symeda.sormas.ui.utils.LayoutUtil.divsCss;
import static de.symeda.sormas.ui.utils.LayoutUtil.fluidRow;
import static de.symeda.sormas.ui.utils.LayoutUtil.fluidRowLocs;
import static de.symeda.sormas.ui.utils.LayoutUtil.loc;

import java.time.Month;
import java.util.*;
import java.util.Calendar;

import com.vaadin.v7.data.Validator;
import com.vaadin.v7.ui.*;
import de.symeda.sormas.api.person.*;
import de.symeda.sormas.api.utils.DataHelper;
import org.apache.commons.lang3.StringUtils;

import com.vaadin.icons.VaadinIcons;
import com.vaadin.ui.Button;
import com.vaadin.ui.Label;
import com.vaadin.ui.Window;
import com.vaadin.v7.data.validator.EmailValidator;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;

import de.symeda.sormas.api.Disease;
import de.symeda.sormas.api.FacadeProvider;
import de.symeda.sormas.api.i18n.Captions;
import de.symeda.sormas.api.i18n.I18nProperties;
import de.symeda.sormas.api.i18n.Strings;
import de.symeda.sormas.api.i18n.Validations;
import de.symeda.sormas.api.location.LocationDto;
import de.symeda.sormas.api.symptoms.SymptomsDto;
import de.symeda.sormas.api.utils.DateHelper;
import de.symeda.sormas.api.utils.LocationHelper;
import de.symeda.sormas.api.utils.fieldaccess.UiFieldAccessCheckers;
import de.symeda.sormas.api.utils.fieldvisibility.FieldVisibilityCheckers;
import de.symeda.sormas.ui.ControllerProvider;
import de.symeda.sormas.ui.location.LocationEditForm;
import de.symeda.sormas.ui.utils.AbstractEditForm;
import de.symeda.sormas.ui.utils.ButtonHelper;
import de.symeda.sormas.ui.utils.CommitDiscardWrapperComponent;
import de.symeda.sormas.ui.utils.CssStyles;
import de.symeda.sormas.ui.utils.FieldHelper;
import de.symeda.sormas.ui.utils.PhoneNumberValidator;
import de.symeda.sormas.ui.utils.VaadinUiUtil;
import de.symeda.sormas.ui.utils.components.SormasTextField;

public class PersonCreateForm extends AbstractEditForm<PersonDto> {

	private static final long serialVersionUID = 639431574534995815L;

	private static final String PERSON_SEARCH_LOC = "personSearchLoc";
	private static final String ENTER_HOME_ADDRESS_NOW = "enterHomeAddressNow";
	private static final String HOME_ADDRESS_HEADER = "addressHeader";
	private static final String HOME_ADDRESS_LOC = "homeAddressLoc";

	private ComboBox birthDateDay;
	private CheckBox enterHomeAddressNow;
	private LocationEditForm homeAddressForm;
	private Button searchPersonButton;

	private PersonDto person;

	/**
	 * Whether either the date of birth or the approximate age has to be specified (see {@link #makePersonDataRequired()}).
	 */
	private boolean birthDateOrApproximateAgeRequired = false;
	/**
	 * False when the person fields are disabled, e.g. because an existing person has been selected.
	 */
	private boolean personFieldsEditable = true;

	private final boolean showHomeAddressForm;
	private final boolean showPresentCondition;
	private final boolean showSymptomsOnsetDate;
	private final boolean showPersonSearchButton;
	private ComboBox presentCondition;
	private TextField otherId;
	private SormasTextField nationalHealthIdField;
	private Window warningSimilarPersons;

	private static final String HTML_LAYOUT =
		"%s" + fluidRow(fluidRowLocs(PersonDto.BIRTH_DATE_YYYY, PersonDto.BIRTH_DATE_MM, PersonDto.BIRTH_DATE_DD), fluidRowLocs(PersonDto.APPROXIMATE_AGE, PersonDto.APPROXIMATE_AGE_TYPE, PersonDto.SEX))
			+ fluidRowLocs(PersonDto.GHANA_CARD, PersonDto.NATIONAL_HEALTH_ID)
			+ fluidRowLocs(PersonDto.PASSPORT_NUMBER, PersonDto.OTHER_ID)
			+ fluidRowLocs(PersonDto.PHONE, PersonDto.PRESENT_CONDITION) + fluidRowLocs(6,PersonDto.EMAIL_ADDRESS, 6, SymptomsDto.ONSET_DATE)
			+ fluidRowLocs(ENTER_HOME_ADDRESS_NOW) + loc(HOME_ADDRESS_HEADER) + divsCss(VSPACE_3, fluidRowLocs(HOME_ADDRESS_LOC));

	private static final String NAME_ROW_WITH_PERSON_SEARCH = fluidRowLocs(PersonDto.FIRST_NAME, PersonDto.LAST_NAME, PersonDto.OTHER_NAME, PERSON_SEARCH_LOC);
	private static final String NAME_ROW_WITHOUT_PERSON_SEARCH = fluidRowLocs(PersonDto.FIRST_NAME, PersonDto.LAST_NAME, PersonDto.OTHER_NAME);

	public PersonCreateForm(boolean showHomeAddressForm, boolean showPresentCondition, boolean showSymptomsOnsetDate) {
		this(showHomeAddressForm, showPresentCondition, showSymptomsOnsetDate, true);
	}

	public PersonCreateForm(
		boolean showHomeAddressForm,
		boolean showPresentCondition,
		boolean showSymptomsOnsetDate,
		boolean showPersonSearchButton) {

		super(
			PersonDto.class,
			PersonDto.I18N_PREFIX,
			false,
			FieldVisibilityCheckers.withCountry(FacadeProvider.getConfigFacade().getCountryLocale()),
			UiFieldAccessCheckers.getDefault(false, FacadeProvider.getConfigFacade().getCountryLocale()));
		this.showHomeAddressForm = showHomeAddressForm;
		this.showPresentCondition = showPresentCondition;
		this.showSymptomsOnsetDate = showSymptomsOnsetDate;
		this.showPersonSearchButton = showPersonSearchButton;
		addFields();
	}

	@Override
	protected String createHtmlLayout() {
		return String.format(HTML_LAYOUT, showPersonSearchButton ? NAME_ROW_WITH_PERSON_SEARCH : NAME_ROW_WITHOUT_PERSON_SEARCH);
	}

//	showSymptomsOnsetDate
	public void setSymptomsOnsetDateVisible(boolean visible) {
		getField(SymptomsDto.ONSET_DATE).setVisible(visible);
	}

	@Override
	protected void addFields() {

		addField(PersonDto.FIRST_NAME, TextField.class);
		addField(PersonDto.LAST_NAME, TextField.class);
		addField(PersonDto.OTHER_NAME, TextField.class);

		TextField approximateAgeField = addField(PersonDto.APPROXIMATE_AGE, TextField.class);
		ComboBox approximateAgeTypeField = addField(PersonDto.APPROXIMATE_AGE_TYPE, ComboBox.class);


		setVisible(false, PersonDto.APPROXIMATE_AGE, PersonDto.APPROXIMATE_AGE_TYPE);
		setRequired(true, PersonDto.FIRST_NAME, PersonDto.LAST_NAME);

		if (showPersonSearchButton) {
			searchPersonButton = createPersonSearchButton(PERSON_SEARCH_LOC);
			getContent().addComponent(searchPersonButton, PERSON_SEARCH_LOC);
		}

		birthDateDay = addField(PersonDto.BIRTH_DATE_DD, ComboBox.class);
		// @TODO: Done for nullselection Bug, fixed in Vaadin 7.7.3
		birthDateDay.setNullSelectionAllowed(true);
		birthDateDay.setInputPrompt(I18nProperties.getString(Strings.day));
		birthDateDay.setCaption("");
		ComboBox birthDateMonth = addField(PersonDto.BIRTH_DATE_MM, ComboBox.class);
		// @TODO: Done for nullselection Bug, fixed in Vaadin 7.7.3
		birthDateMonth.setNullSelectionAllowed(true);
		birthDateMonth.addItems(DateHelper.getMonthsInYear());
		birthDateMonth.setPageLength(12);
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

		// Update the list of days according to the selected month and year
		birthDateYear.addValueChangeListener(e -> {
			updateListOfDays((Integer) e.getProperty().getValue(), (Integer) birthDateMonth.getValue());
			birthDateMonth.markAsDirty();
			birthDateDay.markAsDirty();
		});
		birthDateMonth.addValueChangeListener(e -> {
			updateListOfDays((Integer) birthDateYear.getValue(), (Integer) e.getProperty().getValue());
			birthDateYear.markAsDirty();
			birthDateDay.markAsDirty();
		});
		birthDateDay.addValueChangeListener(e -> {
			birthDateYear.markAsDirty();
			birthDateMonth.markAsDirty();
		});

		ComboBox sexComboBox = new ComboBox("Sex");

		for (Sex sex : Sex.values()) {
			if (sex == Sex.MALE || sex == Sex.FEMALE) {
				sexComboBox.addItem(sex);
			}
		}
		addField(PersonDto.SEX, sexComboBox);

		addField(PersonDto.GHANA_CARD, TextField.class);
		addField(PersonDto.PASSPORT_NUMBER, TextField.class);

		nationalHealthIdField = addField(PersonDto.NATIONAL_HEALTH_ID, SormasTextField.class);
		nationalHealthIdField.setNullRepresentation("");
		otherId = addField(PersonDto.OTHER_ID, TextField.class);
		otherId.setVisible(false);

		presentCondition = addField(PersonDto.PRESENT_CONDITION, ComboBox.class);
		presentCondition.setVisible(showPresentCondition);
		FieldHelper.addSoftRequiredStyle(presentCondition, sexComboBox);

		if (showSymptomsOnsetDate) {
			addCustomField(
				SymptomsDto.ONSET_DATE,
				Date.class,
				DateField.class,
				I18nProperties.getPrefixCaption(SymptomsDto.I18N_PREFIX, SymptomsDto.ONSET_DATE));
		}

		TextField phone = addCustomField(PersonDto.PHONE, String.class, TextField.class);
		phone.setCaption(I18nProperties.getCaption(Captions.Person_phone));
		phone.setRequired(false);
		phone.addValidator(new PhoneNumberValidator(I18nProperties.getValidationError(Validations.validPhoneNumber, phone.getCaption())));
		TextField email = addCustomField(PersonDto.EMAIL_ADDRESS, String.class, TextField.class);
		email.setCaption(I18nProperties.getCaption(Captions.Person_emailAddress));
		email.setVisible(false);

		phone.addValidator(new PhoneNumberValidator(I18nProperties.getValidationError(Validations.validPhoneNumber, phone.getCaption())));
		email.addValidator(new EmailValidator(I18nProperties.getValidationError(Validations.validEmailAddress, email.getCaption())));

		if (showHomeAddressForm) {
			addHomeAddressForm();
		}

		initializeVisibilitiesAndAllowedVisibilities();
		initializeAccessAndAllowedAccesses();
		hideValidationUntilNextCommit();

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
		});

		addFieldListeners(PersonDto.BIRTH_DATE_YYYY, e -> updateBirthDateOrApproximateAgeRequirement());
		addFieldListeners(PersonDto.APPROXIMATE_AGE, e -> updateBirthDateOrApproximateAgeRequirement());
	}

	private void updateBirthDateOrApproximateAgeRequirement() {
		FieldHelper.setBirthDateOrApproximateAgeRequired(
			birthDateOrApproximateAgeRequired && personFieldsEditable,
			getField(PersonDto.BIRTH_DATE_YYYY),
			getField(PersonDto.APPROXIMATE_AGE),
			getField(PersonDto.APPROXIMATE_AGE_TYPE));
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

	private void updateListOfDays(Integer selectedYear, Integer selectedMonth) {

		Integer currentlySelected = (Integer) birthDateDay.getValue();
		birthDateDay.removeAllItems();
		birthDateDay.addItems(DateHelper.getDaysInMonth(selectedMonth, selectedYear));
		if (birthDateDay.containsId(currentlySelected)) {
			birthDateDay.setValue(currentlySelected);
		}
	}

	private void addHomeAddressForm() {

		enterHomeAddressNow = new CheckBox(I18nProperties.getCaption(Captions.caseDataEnterHomeAddressNow));
		enterHomeAddressNow.addStyleName(VSPACE_3);
		getContent().addComponent(enterHomeAddressNow, ENTER_HOME_ADDRESS_NOW);

		Label addressHeader = new Label(I18nProperties.getPrefixCaption(PersonDto.I18N_PREFIX, PersonDto.ADDRESS));
		addressHeader.addStyleName(H3);
		getContent().addComponent(addressHeader, HOME_ADDRESS_HEADER);
		addressHeader.setVisible(false);

		homeAddressForm = new LocationEditForm(
			FieldVisibilityCheckers.withCountry(FacadeProvider.getConfigFacade().getCountryLocale()),
			UiFieldAccessCheckers.getNoop());
		homeAddressForm.setValue(new LocationDto());
		homeAddressForm.setCaption(null);
		homeAddressForm.setWidthFull();
		homeAddressForm.setDisableFacilityAddressCheck(true);

		getContent().addComponent(homeAddressForm, HOME_ADDRESS_LOC);
		homeAddressForm.setVisible(false);

		enterHomeAddressNow.addValueChangeListener(e -> {
			boolean isChecked = (boolean) e.getProperty().getValue();
			addressHeader.setVisible(isChecked);
			homeAddressForm.setVisible(isChecked);
			homeAddressForm.setFacilityFieldsVisible(isChecked, true);
			if (!isChecked && person == null) {
				homeAddressForm.clear();
			}
		});
	}

	protected Button createPersonSearchButton(String personSearchLoc) {

		return ButtonHelper.createIconButtonWithCaption(personSearchLoc, StringUtils.EMPTY, VaadinIcons.SEARCH, clickEvent -> {
			VaadinIcons icon = (VaadinIcons) clickEvent.getButton().getIcon();
			if (icon == VaadinIcons.SEARCH) {
				PersonSearchField personSearchField = new PersonSearchField(null, I18nProperties.getString(Strings.infoSearchPerson));
				personSearchField.setWidth(1280, Unit.PIXELS);

				final CommitDiscardWrapperComponent<PersonSearchField> component = new CommitDiscardWrapperComponent<>(personSearchField);
				component.getCommitButton().setCaption(I18nProperties.getCaption(Captions.actionConfirm));
				component.getCommitButton().setEnabled(false);
				component.addCommitListener(() -> {
					SimilarPersonDto pickedPerson = personSearchField.getValue();
					if (pickedPerson != null) {
						// add consumer
						person = FacadeProvider.getPersonFacade().getByUuid(pickedPerson.getUuid());
						setPerson(person);
						enablePersonFields(false, true);
						clickEvent.getButton().setIcon(VaadinIcons.CLOSE);
					}
				});

				personSearchField.setSelectionChangeCallback((commitAllowed) -> {
					component.getCommitButton().setEnabled(commitAllowed);
				});

				VaadinUiUtil.showModalPopupWindow(component, I18nProperties.getString(Strings.headingSelectPerson));
			} else {
				person = null;
				setPerson(person);
				enablePersonFields(true);
				clickEvent.getButton().setIcon(VaadinIcons.SEARCH);
			}
		}, CssStyles.FORCE_CAPTION);
	}

	public void setPerson(PersonDto person) {
		setPerson(person, true);
	}

	public void setPerson(PersonDto person, boolean isNewPerson) {

		this.person = person;

		if (showHomeAddressForm) {
			enterHomeAddressNow.setEnabled(person == null || isNewPerson || LocationHelper.checkIsEmptyLocation(person.getAddress()));
			if (person == null || isNewPerson) {
				homeAddressForm.clear();
				homeAddressForm.setFacilityFieldsVisible(false, true);
				homeAddressForm.setVisible(false);
				enterHomeAddressNow.setValue(person != null && person.getAddress() != null);
			} else {
				enterHomeAddressNow.setValue(false);
			}
		}

		if (person != null) {
			setValue(person);
			((TextField) getField(PersonDto.PHONE)).setValue(person.getPhone());
			((TextField) getField(PersonDto.EMAIL_ADDRESS)).setValue(person.getEmailAddress());
			if (homeAddressForm != null) {
				homeAddressForm.setValue(person.getAddress());
			}
		} else {
			setValue(new PersonDto());
			getField(PersonDto.PHONE).clear();
			getField(PersonDto.EMAIL_ADDRESS).clear();
			if (homeAddressForm != null) {
				homeAddressForm.clear();
			}
		}
	}

	public void transferDataToPerson(PersonDto person) {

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
		person.setDeathDate(personCreated.getDeathDate());

		if (StringUtils.isNotEmpty(getPhone())) {
			person.setPhone(getPhone());
		}
		if (StringUtils.isNotEmpty(getEmailAddress())) {
			person.setEmailAddress(getEmailAddress());
		}
		if (getHomeAddressForm() != null && getHomeAddressForm().getValue() != null) {
			person.setAddress(getHomeAddressForm().getValue());
		}
	}

	public void updateHomeAddress(PersonDto person) {

		commit();
		if (getHomeAddressForm() != null && getHomeAddressForm().getValue() != null) {
			person.setAddress(getHomeAddressForm().getValue());
		}
	}

	public void enablePersonFields(Boolean enabled) {
		enablePersonFields(enabled, false);
		getField(PersonDto.FIRST_NAME).setEnabled(enabled);
		getField(PersonDto.LAST_NAME).setEnabled(enabled);
		getField(PersonDto.OTHER_NAME).setEnabled(enabled);
		getField(PersonDto.BIRTH_DATE_DD).setEnabled(enabled);
		getField(PersonDto.BIRTH_DATE_MM).setEnabled(enabled);
		getField(PersonDto.BIRTH_DATE_YYYY).setEnabled(enabled);
		getField(PersonDto.SEX).setEnabled(enabled);
		getField(PersonDto.PRESENT_CONDITION).setEnabled(enabled);
		getField(PersonDto.PHONE).setEnabled(enabled);
		getField(PersonDto.EMAIL_ADDRESS).setEnabled(enabled);
		getField(PersonDto.PASSPORT_NUMBER).setEnabled(enabled);
		getField(PersonDto.NATIONAL_HEALTH_ID).setEnabled(enabled);
		getField(PersonDto.GHANA_CARD).setEnabled(enabled);
		if (homeAddressForm != null) {
			homeAddressForm.setEnabled(enabled);
		}
	}


	public void enablePersonFields(Boolean enabled, boolean alwaysEnableAddressFields) {

		getField(PersonDto.FIRST_NAME).setEnabled(enabled);
		getField(PersonDto.LAST_NAME).setEnabled(enabled);
		getField(PersonDto.OTHER_NAME).setEnabled(enabled);
		getField(PersonDto.BIRTH_DATE_DD).setEnabled(enabled);
		getField(PersonDto.BIRTH_DATE_MM).setEnabled(enabled);
		getField(PersonDto.BIRTH_DATE_YYYY).setEnabled(enabled);
		getField(PersonDto.SEX).setEnabled(enabled);
		getField(PersonDto.PRESENT_CONDITION).setEnabled(enabled);
		getField(PersonDto.PHONE).setEnabled(enabled);
		getField(PersonDto.EMAIL_ADDRESS).setEnabled(enabled);
		getField(PersonDto.PASSPORT_NUMBER).setEnabled(enabled);
		getField(PersonDto.NATIONAL_HEALTH_ID).setEnabled(enabled);
		if (homeAddressForm != null) {
			homeAddressForm.setEnabled(enabled || alwaysEnableAddressFields);
		}
		setRequired(enabled, PersonDto.FIRST_NAME, PersonDto.LAST_NAME, PersonDto.SEX);
		personFieldsEditable = enabled;
		updateBirthDateOrApproximateAgeRequirement();
	}

	public void setPersonalDetailsReadOnlyIfNotEmpty(boolean readOnly) {

		getField(PersonDto.FIRST_NAME).setEnabled(!readOnly);
		getField(PersonDto.LAST_NAME).setEnabled(!readOnly);
		getField(PersonDto.OTHER_NAME).setEnabled(!readOnly);
		if (searchPersonButton != null) {
			searchPersonButton.setEnabled(!readOnly);
		}
		if (getField(PersonDto.SEX).getValue() != null) {
			getField(PersonDto.SEX).setEnabled(!readOnly);
		}
		if (getField(PersonDto.BIRTH_DATE_YYYY).getValue() != null) {
			getField(PersonDto.BIRTH_DATE_YYYY).setEnabled(!readOnly);
		}
		if (getField(PersonDto.BIRTH_DATE_MM).getValue() != null) {
			getField(PersonDto.BIRTH_DATE_MM).setEnabled(!readOnly);
		}
		if (getField(PersonDto.BIRTH_DATE_DD).getValue() != null) {
			getField(PersonDto.BIRTH_DATE_DD).setEnabled(!readOnly);
		}
		setRequired(!readOnly, PersonDto.FIRST_NAME, PersonDto.LAST_NAME, PersonDto.SEX);
	}

	public void setPersonDetailsReadOnly() {

		setEnabled(
			false,
			PersonDto.FIRST_NAME,
			PersonDto.LAST_NAME,
			PersonDto.OTHER_NAME,
			PersonDto.SEX,
			PersonDto.BIRTH_DATE_YYYY,
			PersonDto.BIRTH_DATE_MM,
			PersonDto.BIRTH_DATE_DD,
			PersonDto.GHANA_CARD,
			PersonDto.NATIONAL_HEALTH_ID,
			PersonDto.PASSPORT_NUMBER,
			PersonDto.PHONE,
			PersonDto.EMAIL_ADDRESS);

		searchPersonButton.setEnabled(false);

		setRequired(false, PersonDto.FIRST_NAME, PersonDto.LAST_NAME, PersonDto.OTHER_NAME, PersonDto.SEX);
		personFieldsEditable = false;
		updateBirthDateOrApproximateAgeRequirement();
	}

	public LocationEditForm getHomeAddressForm() {
		return homeAddressForm;
	}

	public void setSymptoms(SymptomsDto symptoms) {

		if (symptoms != null) {
			((DateField) getField(SymptomsDto.ONSET_DATE)).setValue(symptoms.getOnsetDate());
		} else {
			getField(SymptomsDto.ONSET_DATE).clear();
		}
	}

	private void updateReadyOnlyApproximateAge() {
		boolean readonly = false;
		if (getFieldGroup().getField(PersonDto.BIRTH_DATE_YYYY).getValue() != null) {
			readonly = true;
		}
		getFieldGroup().getField(PersonDto.APPROXIMATE_AGE).setReadOnly(readonly);
		getFieldGroup().getField(PersonDto.APPROXIMATE_AGE_TYPE).setReadOnly(readonly);
	}

	private void updateApproximateAge() {
		String approximateAge = null;
		ApproximateAgeType approximateAgeType = null;
		Date birthDate = calcBirthDateValue();
		if (birthDate != null) {
			DataHelper.Pair<Integer, ApproximateAgeType> pair =
					ApproximateAgeType.ApproximateAgeHelper.getApproximateAge(birthDate, (Date) null);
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

	public void hidePersonalEmail(){
		 setVisible(false, PersonDto.EMAIL_ADDRESS);
	}
	public void showPersonalEmail(){
		setVisible(false, PersonDto.EMAIL_ADDRESS);
	}

	public void showPassportNumber(){
		setVisible(true, PersonDto.PASSPORT_NUMBER);
	}
	public void hidePassportNumber(){
		setVisible(false, PersonDto.PASSPORT_NUMBER);
	}
	public void hideFields(){
		setVisible(false, PersonDto.GHANA_CARD, PersonDto.PASSPORT_NUMBER, PersonDto.NATIONAL_HEALTH_ID, PersonDto.PRESENT_CONDITION, PersonDto.EMAIL_ADDRESS, PersonDto.PHONE);
	}
	public void showFields(){
		setVisible(true, PersonDto.APPROXIMATE_AGE_TYPE, PersonDto.APPROXIMATE_AGE);
	}
	/**
	 * Makes first name, last name and sex required and additionally requires either the date of birth or the approximate age
	 * (not both). Has to be called after the approximate age fields have been made visible (see {@link #showFields()}).
	 */
	public void makePersonDataRequired(){
		setRequired(true, PersonDto.FIRST_NAME, PersonDto.LAST_NAME, PersonDto.SEX);

		birthDateOrApproximateAgeRequired = true;
		updateBirthDateOrApproximateAgeRequirement();
	}
	public void showPresentCondition(){
		setVisible(true, PersonDto.PRESENT_CONDITION);
	}
	public void hidePresentCondition(){
		setVisible(false, PersonDto.PRESENT_CONDITION);
	}
	public void hideSelectedFields(){
		setVisible(false, PersonDto.PASSPORT_NUMBER, PersonDto.NATIONAL_HEALTH_ID, PersonDto.PRESENT_CONDITION,PersonDto.EMAIL_ADDRESS, PersonDto.PHONE);
	}

//	covid-19
	public void hideFieldsForCovid19(){
		setVisible(true, PersonDto.PASSPORT_NUMBER, PersonDto.OTHER_ID);
		setVisible(false, PersonDto.PRESENT_CONDITION);
	}


	public void updatePresentConditionEnum(Disease disease) {

		ComboBox presentConditionField = getField(PersonDto.PRESENT_CONDITION);
		PresentCondition currentValue = (PresentCondition) presentConditionField.getValue();
		List<PresentCondition> validValues;

		if (disease == Disease.UNSPECIFIED_VHF) {
			validValues = Arrays.asList(PresentCondition.ALIVE, PresentCondition.UNKNOWN);
			hideSelectedFields();
		} else if (disease == Disease.CSM) {
			validValues = Arrays.asList(PresentCondition.ALIVE, PresentCondition.DEAD);
			hidePersonalEmail();
		}else if (disease == Disease.AFP) {
			validValues = Arrays.asList(PresentCondition.ALIVE, PresentCondition.DEAD, PresentCondition.BURIED);
			hidePersonalEmail();
			setVisible(true, PersonDto.OTHER_ID);
		} else if (disease == Disease.MEASLES) {
			validValues = Arrays.asList(PresentCondition.ALIVE, PresentCondition.UNKNOWN);
			presentCondition.setVisible(false);
			handleMeasles();

		} else if (disease == Disease.CORONAVIRUS) {
			validValues = Arrays.asList(PresentCondition.ALIVE, PresentCondition.DEAD);
		} else if (disease == Disease.CHOLERA) {
			validValues = Arrays.asList(PresentCondition.DEAD, PresentCondition.ALIVE, PresentCondition.UNKNOWN);
			hideFieldsForCholera();

		} else if (disease == Disease.NEONATAL_TETANUS) {
			validValues = Arrays.asList(PresentCondition.ALIVE, PresentCondition.DEAD);
			handleVisibilityForNNT();
		} else {
			validValues = Arrays.asList(PresentCondition.values());
		}
		if (currentValue != null && !validValues.contains(currentValue)) {
			validValues.add(currentValue);
		}

		FieldHelper.updateEnumData(presentConditionField, validValues);
	}

	public String getPhone() {
		return (String) getField(PersonDto.PHONE).getValue();
	}

	public String getOtherName() {
		return (String) getField(PersonDto.OTHER_NAME).getValue();
	}
	public String getEmailAddress() {
		return (String) getField(PersonDto.EMAIL_ADDRESS).getValue();
	}

	public Date getOnsetDate() {
		return (Date) getField(SymptomsDto.ONSET_DATE).getValue();
	}

	public PersonDto getSearchedPerson() {
		return person;
	}

	public void setSearchedPerson(PersonDto searchedPerson) {
		this.person = searchedPerson;
	}

	public void hideFieldsForCholera(){
		setVisible(false, PersonDto.PRESENT_CONDITION, PersonDto.PHONE, PersonDto.GHANA_CARD, PersonDto.NATIONAL_HEALTH_ID, PersonDto.PRESENT_CONDITION);
	}

	public void hideFieldsForGuineaWorm(){
		setVisible(false, PersonDto.PRESENT_CONDITION);
	}


	public void handleVisibilityForNNT() {
		setVisible(false, PersonDto.GHANA_CARD, PersonDto.NATIONAL_HEALTH_ID, PersonDto.PASSPORT_NUMBER, PersonDto.PHONE, PersonDto.EMAIL_ADDRESS, PersonDto.PRESENT_CONDITION);
	}

	public void handleMeasles(){
		setVisible(true, PersonDto.APPROXIMATE_AGE_TYPE, PersonDto.APPROXIMATE_AGE);
		setVisible(false, PersonDto.PRESENT_CONDITION, PersonDto.EMAIL_ADDRESS, PersonDto.PHONE, PersonDto.NATIONAL_HEALTH_ID, PersonDto.GHANA_CARD);
	}
	public Window getWarningSimilarPersons() {
		return warningSimilarPersons;
	}

	public SormasTextField getNationalHealthIdField() {
		return nationalHealthIdField;
	}
}
