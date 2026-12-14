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
package de.symeda.sormas.api.hospitalization;

import de.symeda.sormas.api.feature.FeatureType;
import de.symeda.sormas.api.infrastructure.community.CommunityReferenceDto;
import de.symeda.sormas.api.infrastructure.district.DistrictReferenceDto;
import de.symeda.sormas.api.infrastructure.facility.FacilityReferenceDto;
import de.symeda.sormas.api.infrastructure.region.RegionReferenceDto;
import de.symeda.sormas.api.location.LocationDto;
import de.symeda.sormas.api.person.PersonContactDetailDto;
import de.symeda.sormas.api.person.PersonDto;
import de.symeda.sormas.api.utils.*;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;

import javax.validation.Valid;
import javax.validation.constraints.Size;

import de.symeda.sormas.api.Disease;
import de.symeda.sormas.api.EntityDto;
import de.symeda.sormas.api.ImportIgnore;
import de.symeda.sormas.api.feature.FeatureType;
import de.symeda.sormas.api.i18n.Validations;
import de.symeda.sormas.api.utils.DataHelper;
import de.symeda.sormas.api.utils.DependingOnFeatureType;
import de.symeda.sormas.api.utils.Diseases;
import de.symeda.sormas.api.utils.FieldConstraints;
import de.symeda.sormas.api.utils.Outbreaks;
import de.symeda.sormas.api.utils.YesNoUnknown;

@DependingOnFeatureType(featureType = FeatureType.CASE_SURVEILANCE)
public class HospitalizationDto extends EntityDto {

	private static final long serialVersionUID = 4846215199480684369L;

	public static final String I18N_PREFIX = "CaseHospitalization";

	public static final String ADMITTED_TO_HEALTH_FACILITY = "admittedToHealthFacility";
	public static final String ADMITTED_TO_HEALTH_FACILITY_NEW = "admittedToHealthFacilityNew";
	public static final String HOSPITALIZATION_YES_NO = "hospitalizationYesNo";
	public static final String ADMISSION_DATE = "admissionDate";
	public static final String NOTIFY_DISTRICT_DATE = "notifyDistrictDate";
	public static final String DATE_FORM_SENT_TO_DISTRICT = "dateFormSentToDistrict";
	public static final String DATE_FIRST_SEEN_HOSPITAL_FOR_DISEASE = "dateFirstSeen";
	public static final String TERMINATION_DATE_HOSPITAL_STAY = "terminationDateHospitalStay";
	public static final String DISEASE_ONSET_DATE = "diseaseOnsetDate";
	public static final String PATIENT_HOSPITALIZED_DETAINED = "patientHospitalizedOrDetained";
	public static final String PLACE = "place";
	public static final String DURATION_MONTHS = "durationMonths";
	public static final String DURATION_DAYS = "durationDays";
	public static final String PLACE2 = "place2";
	public static final String DURATION_MONTHS2 = "durationMonths2";
	public static final String DURATION_DAYS2 = "durationDays2";
	public static final String INVESTIGATOR_NAME = "investigatorName";
	public static final String INVESTIGATOR_TITLE = "investigatorTitle";
	public static final String INVESTIGATOR_UNIT = "investigatorUnit";
	public static final String INVESTIGATOR_ADDRESS = "investigatorAddress";
	public static final String INVESTIGATOR_TEL = "investigatorTel";
	public static final String DISCHARGE_DATE = "dischargeDate";
	public static final String ISOLATED = "isolated";
	public static final String ISOLATION_DATE = "isolationDate";
	public static final String LEFT_AGAINST_ADVICE = "leftAgainstAdvice";
	public static final String HOSPITALIZED_PREVIOUSLY = "hospitalizedPreviously";
	public static final String PREVIOUS_HOSPITALIZATIONS = "previousHospitalizations";
	public static final String INTENSIVE_CARE_UNIT = "intensiveCareUnit";
	public static final String INTENSIVE_CARE_UNIT_START = "intensiveCareUnitStart";
	public static final String INTENSIVE_CARE_UNIT_END = "intensiveCareUnitEnd";
	public static final String PATIENT_CONDITION_ON_ADMISSION = "patientConditionOnAdmission";
	public static final String HOSPITALIZATION_REASON = "hospitalizationReason";
	public static final String OTHER_HOSPITALIZATION_REASON = "otherHospitalizationReason";
	public static final String DESCRIPTION = "description";
	public static final String HEALTH_FACILITY_RECORD_NUMBER = "healthFacilityRecordNumber";

	public static final String SEEN_AT_A_HEALTH_FACILITY = "seenAtAHealthFacility";
	public static final String WAS_PATIENT_ADMITTED = "wasPatientAdmitted";
	public static final String HOSPITAL_RECORD_NUMBER = "hospitalRecordNumber";
	public static final String PATIENT_VENTILATED = "patientVentilated";
	public static final String SOUGHT_MEDICAL_ATTENTION = "soughtMedicalAttention";
	public static final String NAME_OF_FACILITY = "nameOfFacility";
	public static final String LOCATION_ADDRESS = "locationAddress";
	public static final String LOCATION_TYPE = "locationType";
	public static final String SOUGHT_REGION = "soughtRegion";
	public static final String SOUGHT_DISTRICT = "soughtDistrict";
	public static final String SOUGHT_COMMUNITY = "soughtCommunity";
	public static final String DATE_OF_VISIT_HOSPITAL = "dateOfVisitHospital";
	public static final String PHYSICIAN_NAME = "physicianName";
	public static final String PHYSICIAN_NUMBER = "physicianNumber";
	public static final String LAB_TEST_CONDUCTED = "labTestConducted";
	public static final String TYPE_OF_SAMPLE = "typeOfSample";
	public static final String AGENT_IDENTIFIED = "agentIdentified";
	public static final String SYMPTOMS_SELECTED = "symptomsSelected";
	public static final String OTHER_SYMPTOM_SELECTED = "otherSymptomSelected";
	public static final String ONSET_OF_SYMPTOM_DATETIME = "onsetOfSymptomDatetime";
	public static final String SYMPTOMS_ONGOING = "symptomsOngoing";
	public static final String DURATION_HOURS = "durationHours";
	public static final String SELECT_INPATIENT_OUTPATIENT = "selectInpatientOutpatient";
	public static final String RECEPTION_DATE = "receptionDate";
	public static final String MEMBER_FAMILY_HELPING_PATIENT = "memberFamilyHelpingPatient";
	public static final String DATE_OF_DEATH = "dateOfDeath";

	public static final String OXYGEN_PRESCRIBED = "oxygenPrescribed";
	public static final String STILL_HOSPITALIZED = "stillHospitalized";
	public static final String ICU_LENGTH_OF_STAY = "icuLengthOfStay";
	public static final String CURRENTLY_HOSPITALIZED = "currentlyHospitalized";
	public static final String DURATION_OF_HOSPITALIZATION = "durationOfHospitalization";

	// Fields are declared in the order they should appear in the import template

	@Outbreaks
	private YesNo admittedToHealthFacility;
	private YesNo admittedToHealthFacilityNew;
	private YesNo hospitalizationYesNo;
	private Date admissionDate;
	private Date notifyDistrictDate;
	private Date dateFormSentToDistrict;
	private Date dateFirstSeen;
	private Date terminationDateHospitalStay;
	private Date diseaseOnsetDate;
	private HospOut patientHospitalizedOrDetained;
	private Date dischargeDate;
	private YesNo isolated;
	private Date isolationDate;
	private YesNo leftAgainstAdvice;

	private YesNo hospitalizedPreviously;
	@Valid
	private List<PreviousHospitalizationDto> previousHospitalizations = new ArrayList<>();

	@Diseases({
		Disease.RESPIRATORY_SYNCYTIAL_VIRUS,
		Disease.GIARDIASIS,
		Disease.CRYPTOSPORIDIOSIS })
	private YesNo intensiveCareUnit;
	@Diseases({
		Disease.RESPIRATORY_SYNCYTIAL_VIRUS,
		Disease.GIARDIASIS,
		Disease.CRYPTOSPORIDIOSIS })
	private Date intensiveCareUnitStart;
	@Diseases({
		Disease.RESPIRATORY_SYNCYTIAL_VIRUS,
		Disease.GIARDIASIS,
		Disease.CRYPTOSPORIDIOSIS })
	private Date intensiveCareUnitEnd;
	private MildModerateSevereCritical patientConditionOnAdmission;

	@Diseases({
		Disease.RESPIRATORY_SYNCYTIAL_VIRUS })
	private YesNoUnknown oxygenPrescribed;
	@Diseases({
		Disease.RESPIRATORY_SYNCYTIAL_VIRUS,
		Disease.GIARDIASIS,
		Disease.CRYPTOSPORIDIOSIS })
	private YesNoUnknown stillHospitalized;
	@Diseases({
		Disease.RESPIRATORY_SYNCYTIAL_VIRUS,
		Disease.GIARDIASIS,
		Disease.CRYPTOSPORIDIOSIS })
	private Integer icuLengthOfStay;

	private HospitalizationReasonType hospitalizationReason;
	@Size(max = FieldConstraints.CHARACTER_LIMIT_TEXT, message = Validations.textTooLong)
	private String otherHospitalizationReason;
	@Size(max = FieldConstraints.CHARACTER_LIMIT_BIG, message = Validations.textTooLong)
	private String description;
	@Size(max = FieldConstraints.CHARACTER_LIMIT_BIG, message = Validations.textTooLong)
	private String healthFacilityRecordNumber;
	private String place;
	@Size(max = FieldConstraints.CHARACTER_LIMIT_UUID_MAX, message = Validations.onlyNumbersAllowed)
	private String durationMonths;
	@Size(max = FieldConstraints.CHARACTER_LIMIT_UUID_MAX, message = Validations.onlyNumbersAllowed)
	private String durationDays;
	private String place2;
	private String durationMonths2;
	private String durationDays2;
	private String investigatorName;
	private String investigatorTitle;
	private String investigatorUnit;
	private String investigatorAddress;
	private String investigatorTel;
	private String hospitalRecordNumber;
	private YesNoUnknown patientVentilated;


	private YesNoUnknown seenAtAHealthFacility;
	private YesNoUnknown wasPatientAdmitted;
	private YesNo soughtMedicalAttention;
	private FacilityReferenceDto nameOfFacility;
	private String locationAddress;
	private Date dateOfVisitHospital;
	private String physicianName;
	private String physicianNumber;
	private YesNo labTestConducted;
	private String typeOfSample;
	private String agentIdentified;
	private Set<SymptomsList> symptomsSelected;
	private String otherSymptomSelected;
	private Date onsetOfSymptomDatetime;
	private YesNo symptomsOngoing;
	private DurationHours durationHours;
	private InpatOutpat selectInpatientOutpatient;
	private Date receptionDate;
	private String memberFamilyHelpingPatient;
	private Date dateOfDeath;
	@EmbeddedPersonalData
	@EmbeddedSensitiveData
	@Valid
	private LocationDto locationType;
	private RegionReferenceDto soughtRegion;
	private DistrictReferenceDto soughtDistrict;
	private CommunityReferenceDto soughtCommunity;

	private YesNoUnknown currentlyHospitalized;

	@Diseases({
		Disease.GIARDIASIS,
		Disease.CRYPTOSPORIDIOSIS })
	private Integer durationOfHospitalization;

	public static HospitalizationDto build() {
		HospitalizationDto hospitalization = new HospitalizationDto();
		hospitalization.setUuid(DataHelper.createUuid());
		hospitalization.setLocationType(LocationDto.build());
		return hospitalization;
	}

	@Override
	public HospitalizationDto clone() throws CloneNotSupportedException {
		HospitalizationDto clone = (HospitalizationDto) super.clone();

		return clone;
	}

	public LocationDto getLocationType() {
		return locationType;
	}

	public void setLocationType(LocationDto locationType) {
		this.locationType = locationType;
	}

	public Date getAdmissionDate() {
		return admissionDate;
	}

	public void setAdmissionDate(Date admissionDate) {
		this.admissionDate = admissionDate;
	}

	public Date getDischargeDate() {
		return dischargeDate;
	}

	public void setDischargeDate(Date dischargeDate) {
		this.dischargeDate = dischargeDate;
	}

	public YesNo getIsolated() {
		return isolated;
	}

	public void setIsolated(YesNo isolated) {
		this.isolated = isolated;
	}

	public Date getIsolationDate() {
		return isolationDate;
	}

	public void setIsolationDate(Date isolationDate) {
		this.isolationDate = isolationDate;
	}

	@ImportIgnore
	public YesNo getHospitalizedPreviously() {
		return hospitalizedPreviously;
	}

	public void setHospitalizedPreviously(YesNo hospitalizedPreviously) {
		this.hospitalizedPreviously = hospitalizedPreviously;
	}

	@ImportIgnore
	public List<PreviousHospitalizationDto> getPreviousHospitalizations() {
		return previousHospitalizations;
	}

	public void setPreviousHospitalizations(List<PreviousHospitalizationDto> previousHospitalizations) {
		this.previousHospitalizations = previousHospitalizations;
	}

	public YesNo getAdmittedToHealthFacility() {
		return admittedToHealthFacility;
	}

	public void setAdmittedToHealthFacility(YesNo admittedToHealthFacility) {
		this.admittedToHealthFacility = admittedToHealthFacility;
	}

	public YesNo getAdmittedToHealthFacilityNew() {
		return admittedToHealthFacilityNew;
	}

	public void setAdmittedToHealthFacilityNew(YesNo admittedToHealthFacilityNew) {
		this.admittedToHealthFacilityNew = admittedToHealthFacilityNew;
	}

	public YesNo getIntensiveCareUnit() {
		return intensiveCareUnit;
	}

	public void setIntensiveCareUnit(YesNo intensiveCareUnit) {
		this.intensiveCareUnit = intensiveCareUnit;
	}

	public Date getIntensiveCareUnitStart() {
		return intensiveCareUnitStart;
	}

	public void setIntensiveCareUnitStart(Date intensiveCareUnitStart) {
		this.intensiveCareUnitStart = intensiveCareUnitStart;
	}

	public Date getIntensiveCareUnitEnd() {
		return intensiveCareUnitEnd;
	}

	public void setIntensiveCareUnitEnd(Date intensiveCareUnitEnd) {
		this.intensiveCareUnitEnd = intensiveCareUnitEnd;
	}

	public YesNo getLeftAgainstAdvice() {
		return leftAgainstAdvice;
	}

	public void setLeftAgainstAdvice(YesNo leftAgainstAdvice) {
		this.leftAgainstAdvice = leftAgainstAdvice;
	}

	public MildModerateSevereCritical getPatientConditionOnAdmission() {
		return patientConditionOnAdmission;
	}
	
	public void setPatientConditionOnAdmission(MildModerateSevereCritical patientConditionOnAdmission) {
		this.patientConditionOnAdmission = patientConditionOnAdmission;
	}
		public HospitalizationReasonType getHospitalizationReason() {
		return hospitalizationReason;
	}

	public void setHospitalizationReason(HospitalizationReasonType hospitalizationReason) {
		this.hospitalizationReason = hospitalizationReason;
	}

	public String getOtherHospitalizationReason() {
		return otherHospitalizationReason;
	}

	public void setOtherHospitalizationReason(String otherHospitalizationReason) {
		this.otherHospitalizationReason = otherHospitalizationReason;

	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getHealthFacilityRecordNumber() {
		return healthFacilityRecordNumber;
	}

	public void setHealthFacilityRecordNumber(String healthFacilityRecordNumber) {
		this.healthFacilityRecordNumber = healthFacilityRecordNumber;
	}
	public Date getDiseaseOnsetDate() {
		return diseaseOnsetDate;
	}

	public void setDiseaseOnsetDate(Date diseaseOnsetDate) {
		this.diseaseOnsetDate = diseaseOnsetDate;
	}

	public HospOut getPatientHospitalizedOrDetained() {
		return patientHospitalizedOrDetained;
	}

	public void setPatientHospitalizedOrDetained(HospOut patientHospitalizedOrDetained) {
		this.patientHospitalizedOrDetained = patientHospitalizedOrDetained;
	}

	public String getPlace() {
		return place;
	}

	public void setPlace(String place) {
		this.place = place;
	}

	public String getDurationMonths() {
		return durationMonths;
	}

	public void setDurationMonths(String durationMonths) {
		this.durationMonths = durationMonths;
	}

	public String getDurationDays() {
		return durationDays;
	}

	public void setDurationDays(String durationDays) {
		this.durationDays = durationDays;
	}

	public String getInvestigatorName() {
		return investigatorName;
	}

	public void setInvestigatorName(String investigatorName) {
		this.investigatorName = investigatorName;
	}

	public String getInvestigatorTitle() {
		return investigatorTitle;
	}

	public void setInvestigatorTitle(String investigatorTitle) {
		this.investigatorTitle = investigatorTitle;
	}

	public String getInvestigatorUnit() {
		return investigatorUnit;
	}

	public void setInvestigatorUnit(String investigatorUnit) {
		this.investigatorUnit = investigatorUnit;
	}

	public String getInvestigatorAddress() {
		return investigatorAddress;
	}

	public void setInvestigatorAddress(String investigatorAddress) {
		this.investigatorAddress = investigatorAddress;
	}

	public String getInvestigatorTel() {
		return investigatorTel;
	}

	public void setInvestigatorTel(String investigatorTel) {
		this.investigatorTel = investigatorTel;
	}

	public String getPlace2() {
		return place2;
	}

	public void setPlace2(String place2) {
		this.place2 = place2;
	}

	public String getDurationMonths2() {
		return durationMonths2;
	}

	public void setDurationMonths2(String durationMonths2) {
		this.durationMonths2 = durationMonths2;
	}

	public String getDurationDays2() {
		return durationDays2;
	}

	public void setDurationDays2(String durationDays2) {
		this.durationDays2 = durationDays2;
	}

	public Date getNotifyDistrictDate() {
		return notifyDistrictDate;
	}

	public void setNotifyDistrictDate(Date notifyDistrictDate) {
		this.notifyDistrictDate = notifyDistrictDate;
	}

	public Date getDateFirstSeen() {
		return dateFirstSeen;
	}

	public void setDateFirstSeen(Date dateFirstSeen) {
		this.dateFirstSeen = dateFirstSeen;
	}

	public Date getTerminationDateHospitalStay() {
		return terminationDateHospitalStay;
	}
	public void setTerminationDateHospitalStay(Date terminationDateHospitalStay) {
		this.terminationDateHospitalStay = terminationDateHospitalStay;
	}

	public YesNoUnknown getSeenAtAHealthFacility() {
		return seenAtAHealthFacility;
	}

	public void setSeenAtAHealthFacility(YesNoUnknown seenAtAHealthFacility) {
		this.seenAtAHealthFacility = seenAtAHealthFacility;
	}

	public YesNoUnknown getWasPatientAdmitted() {
		return wasPatientAdmitted;
	}

	public void setWasPatientAdmitted(YesNoUnknown wasPatientAdmitted) {
		this.wasPatientAdmitted = wasPatientAdmitted;
	}
	public String getHospitalRecordNumber() {
		return hospitalRecordNumber;
	}

	public void setHospitalRecordNumber(String hospitalRecordNumber) {
		this.hospitalRecordNumber = hospitalRecordNumber;
	}
	public YesNoUnknown getPatientVentilated() {
		return patientVentilated;
	}

	public void setPatientVentilated(YesNoUnknown patientVentilated) {
		this.patientVentilated = patientVentilated;
	}
	public Date getDateFormSentToDistrict() {
		return dateFormSentToDistrict;
	}

	public void setDateFormSentToDistrict(Date dateFormSentToDistrict) {
		this.dateFormSentToDistrict = dateFormSentToDistrict;
	}

	public YesNo getSoughtMedicalAttention() {
		return soughtMedicalAttention;
	}

	public void setSoughtMedicalAttention(YesNo soughtMedicalAttention) {
		this.soughtMedicalAttention = soughtMedicalAttention;
	}

	public FacilityReferenceDto getNameOfFacility() {
		return nameOfFacility;
	}

	public void setNameOfFacility(FacilityReferenceDto nameOfFacility) {
		this.nameOfFacility = nameOfFacility;
	}

	public String getLocationAddress() {
		return locationAddress;
	}

	public void setLocationAddress(String locationAddress) {
		this.locationAddress = locationAddress;
	}

	public Date getDateOfVisitHospital() {
		return dateOfVisitHospital;
	}

	public void setDateOfVisitHospital(Date dateOfVisitHospital) {
		this.dateOfVisitHospital = dateOfVisitHospital;
	}

	public String getPhysicianName() {
		return physicianName;
	}

	public void setPhysicianName(String physicianName) {
		this.physicianName = physicianName;
	}

	public String getPhysicianNumber() {
		return physicianNumber;
	}

	public void setPhysicianNumber(String physicianNumber) {
		this.physicianNumber = physicianNumber;
	}

	public YesNo getLabTestConducted() {
		return labTestConducted;
	}

	public void setLabTestConducted(YesNo labTestConducted) {
		this.labTestConducted = labTestConducted;
	}

	public String getTypeOfSample() {
		return typeOfSample;
	}

	public void setTypeOfSample(String typeOfSample) {
		this.typeOfSample = typeOfSample;
	}

	public String getAgentIdentified() {
		return agentIdentified;
	}

	public void setAgentIdentified(String agentIdentified) {
		this.agentIdentified = agentIdentified;
	}
	@ImportIgnore
	public Set<SymptomsList> getSymptomsSelected() {
		return symptomsSelected;
	}

	public void setSymptomsSelected(Set<SymptomsList> symptomsSelected) {
		this.symptomsSelected = symptomsSelected;
	}

	public String getOtherSymptomSelected() {
		return otherSymptomSelected;
	}

	public void setOtherSymptomSelected(String otherSymptomSelected) {
		this.otherSymptomSelected = otherSymptomSelected;
	}

	public Date getOnsetOfSymptomDatetime() {
		return onsetOfSymptomDatetime;
	}

	public void setOnsetOfSymptomDatetime(Date onsetOfSymptomDatetime) {
		this.onsetOfSymptomDatetime = onsetOfSymptomDatetime;
	}
	public YesNo getSymptomsOngoing() {
		return symptomsOngoing;
	}

	public void setSymptomsOngoing(YesNo symptomsOngoing) {
		this.symptomsOngoing = symptomsOngoing;
	}

	public DurationHours getDurationHours() {
		return durationHours;
	}

	public void setDurationHours(DurationHours durationHours) {
		this.durationHours = durationHours;
	}

	public InpatOutpat getSelectInpatientOutpatient() {
	     return selectInpatientOutpatient;}
	public void setSelectInpatientOutpatient(InpatOutpat selectInpatientOutpatient) {
	     this.selectInpatientOutpatient = selectInpatientOutpatient;}

	public Date getReceptionDate() {
		return receptionDate;
	}

	public void setReceptionDate(Date receptionDate) {
		this.receptionDate = receptionDate;
	}

	public String getMemberFamilyHelpingPatient() {
		return memberFamilyHelpingPatient;
	}

	public void setMemberFamilyHelpingPatient(String memberFamilyHelpingPatient) {
		this.memberFamilyHelpingPatient = memberFamilyHelpingPatient;
	}

	public Date getDateOfDeath() {
		return dateOfDeath;
	}

	public void setDateOfDeath(Date dateOfDeath) {
		this.dateOfDeath = dateOfDeath;
	}

	public YesNo getHospitalizationYesNo() {
		return hospitalizationYesNo;
	}

	public void setHospitalizationYesNo(YesNo hospitalizationYesNo) {
		this.hospitalizationYesNo = hospitalizationYesNo;
	}

	public RegionReferenceDto getSoughtRegion() {
		return soughtRegion;
	}

	public void setSoughtRegion(RegionReferenceDto soughtRegion) {
		this.soughtRegion = soughtRegion;
	}

	public DistrictReferenceDto getSoughtDistrict() {
		return soughtDistrict;
	}

	public void setSoughtDistrict(DistrictReferenceDto soughtDistrict) {
		this.soughtDistrict = soughtDistrict;
	}

	public CommunityReferenceDto getSoughtCommunity() {
		return soughtCommunity;
	}

	public void setSoughtCommunity(CommunityReferenceDto soughtCommunity) {
		this.soughtCommunity = soughtCommunity;
	}

	public YesNoUnknown getCurrentlyHospitalized() {
		return currentlyHospitalized;
	}

	public void setCurrentlyHospitalized(YesNoUnknown currentlyHospitalized) {
		this.currentlyHospitalized = currentlyHospitalized;
	}

	public YesNoUnknown getOxygenPrescribed() {
		return oxygenPrescribed;
	}

	public void setOxygenPrescribed(YesNoUnknown oxygenPrescribed) {
		this.oxygenPrescribed = oxygenPrescribed;
	}

	public YesNoUnknown getStillHospitalized() {
		return stillHospitalized;
	}

	public void setStillHospitalized(YesNoUnknown stillHospitalized) {
		this.stillHospitalized = stillHospitalized;
	}

	public Integer getIcuLengthOfStay() {
		return icuLengthOfStay;
	}

	public void setIcuLengthOfStay(Integer icuLengthOfStay) {
		this.icuLengthOfStay = icuLengthOfStay;
	}

	public Integer getDurationOfHospitalization() {
		return durationOfHospitalization;
	}

	public void setDurationOfHospitalization(Integer durationOfHospitalization) {
		this.durationOfHospitalization = durationOfHospitalization;
	}
}
