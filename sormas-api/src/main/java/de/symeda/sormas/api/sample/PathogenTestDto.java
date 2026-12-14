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
package de.symeda.sormas.api.sample;

import java.util.Date;
import java.util.Arrays;
import java.util.Set;
import java.util.List;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnore;

import de.symeda.sormas.api.CountryHelper;
import de.symeda.sormas.api.Disease;
import de.symeda.sormas.api.FacadeProvider;
import de.symeda.sormas.api.ImportIgnore;
import de.symeda.sormas.api.caze.CaseClassification;
import de.symeda.sormas.api.caze.CaseDataDto;
import de.symeda.sormas.api.caze.CaseReferenceDto;
import de.symeda.sormas.api.common.DeletionReason;
import de.symeda.sormas.api.disease.DiseaseVariant;
import de.symeda.sormas.api.environment.environmentsample.EnvironmentSampleDto;
import de.symeda.sormas.api.environment.environmentsample.EnvironmentSampleReferenceDto;
import de.symeda.sormas.api.environment.environmentsample.Pathogen;
import de.symeda.sormas.api.feature.FeatureType;
import de.symeda.sormas.api.i18n.I18nProperties;
import de.symeda.sormas.api.i18n.Validations;
import de.symeda.sormas.api.infrastructure.country.CountryReferenceDto;
import de.symeda.sormas.api.infrastructure.facility.FacilityReferenceDto;
import de.symeda.sormas.api.sormastosormas.S2SIgnoreProperty;
import de.symeda.sormas.api.sormastosormas.SormasToSormasConfig;
import de.symeda.sormas.api.user.DefaultUserRole;
import de.symeda.sormas.api.therapy.DrugSusceptibilityDto;
import de.symeda.sormas.api.user.UserDto;
import de.symeda.sormas.api.user.UserReferenceDto;
import de.symeda.sormas.api.user.UserRoleReferenceDto;
import de.symeda.sormas.api.utils.DataHelper;
import de.symeda.sormas.api.utils.DateFormatHelper;
import de.symeda.sormas.api.utils.DependingOnFeatureType;
import de.symeda.sormas.api.utils.Diseases;
import de.symeda.sormas.api.utils.FieldConstraints;
import de.symeda.sormas.api.utils.HideForCountriesExcept;
import de.symeda.sormas.api.utils.SensitiveData;
import de.symeda.sormas.api.utils.*;
import de.symeda.sormas.api.utils.pseudonymization.PseudonymizableDto;

@DependingOnFeatureType(featureType = FeatureType.SAMPLES_LAB)
public class PathogenTestDto extends PseudonymizableDto {

	private static final long serialVersionUID = -5213210080802372054L;

	public static final long APPROXIMATE_JSON_SIZE_IN_BYTES = 3391;

	public static final String I18N_PREFIX = "PathogenTest";

	public static final String SAMPLE = "sample";
	public static final String TESTED_DISEASE = "testedDisease";
	public static final String SECOND_TESTED_DISEASE = "secondTestedDisease";
	public static final String THIRD_PATHOGEN_TESTED = "thirdPathogenTested";
	public static final String TEST_RESULT_FOR_THIRD_PATHOGEN = "testResultForThirdPathogen";
	public static final String POSITIVE_SUBTYPES = "positiveSubtypes";
	public static final String TESTED_DISEASE_VARIANT = "testedDiseaseVariant";
	public static final String TESTED_DISEASE_VARIANT_DETAILS = "testedDiseaseVariantDetails";
	public static final String TESTED_PATHOGEN = "testedPathogen";
	public static final String TESTED_PATHOGEN_DETAILS = "testedPathogenDetails";
	public static final String TYPING_ID = "typingId";
	public static final String TEST_TYPE = "testType";
	public static final String PCR_TEST_SPECIFICATION = "pcrTestSpecification";
	public static final String TESTED_DISEASE_DETAILS = "testedDiseaseDetails";
	public static final String TEST_TYPE_TEXT = "testTypeText";
	public static final String TEST_DATE_TIME = "testDateTime";
	public static final String LAB = "lab";
	public static final String LAB_DETAILS = "labDetails";
	public static final String LAB_USER = "labUser";
	public static final String TEST_RESULT = "testResult";
	public static final String TEST_RESULT_FOR_SECOND_DISEASE = "testResultForSecondDisease";
	public static final String TEST_RESULT_VARIANT = "testResultVariant";
	public static final String VARIANT_OTHER_SPECIFY = "variantOtherSpecify";
	public static final String TEST_RESULT_TEXT = "testResultText";
	public static final String TEST_RESULT_VERIFIED = "testResultVerified";
	public static final String FOUR_FOLD_INCREASE_ANTIBODY_TITER = "fourFoldIncreaseAntibodyTiter";
	public static final String SEROTYPE = "serotype";
	public static final String SEROTYPE_TEXT = "serotypeText";
	public static final String CQ_VALUE = "cqValue";
	public static final String CT_VALUE_E = "ctValueE";
	public static final String CT_VALUE_N = "ctValueN";
	public static final String CT_VALUE_RDRP = "ctValueRdrp";
	public static final String CT_VALUE_S = "ctValueS";
	public static final String CT_VALUE_ORF_1 = "ctValueOrf1";
	public static final String CT_VALUE_RDRP_S = "ctValueRdrpS";
	public static final String REPORT_DATE = "reportDate";
	public static final String VIA_LIMS = "viaLims";
	public static final String EXTERNAL_ID = "externalId";
	public static final String EXTERNAL_ORDER_ID = "externalOrderId";
	public static final String PRELIMINARY = "preliminary";
	public static final String DELETION_REASON = "deletionReason";
	public static final String OTHER_DELETION_REASON = "otherDeletionReason";
	public static final String PRESCRIBER_PHYSICIAN_CODE = "prescriberPhysicianCode";
	public static final String PRESCRIBER_FIRST_NAME = "prescriberFirstName";
	public static final String PRESCRIBER_LAST_NAME = "prescriberLastName";
	public static final String PRESCRIBER_PHONE_NUMBER = "prescriberPhoneNumber";
	public static final String PRESCRIBER_ADDRESS = "prescriberAddress";
	public static final String PRESCRIBER_POSTAL_CODE = "prescriberPostalCode";
	public static final String PRESCRIBER_CITY = "prescriberCity";
	public static final String PRESCRIBER_COUNTRY = "prescriberCountry";
	public static final String LABORATORY_TYPE = "laboratoryType";
	public static final String LABORATORY_NAME = "laboratoryName";
	public static final String LABORATORY_TEST_PERFORMED = "laboratoryTestPerformed";
	public static final String LABORATORY_TEST_PERFORMED_OTHER = "laboratoryTestPerformedOther";
	public static final String LABORATORY_CYTOLOGY_LEUCOCYTES = "laboratoryCytology";
	public static final String LABORATORY_CYTOLOGY_PMN = "laboratoryCytologyPmn";
	public static final String LABORATORY_CYTOLOGY_LYMPH = "laboratoryCytologyLymph";
	public static final String LABORATORY_GRAM = "laboratoryGram";
	public static final String LABORATORY_GRAM_OTHER = "laboratoryGramOther";
	public static final String LABORATORY_RDT_PERFORMED = "laboratoryRdtPerformed";
	public static final String LABORATORY_RDT_RESULTS = "laboratoryRdtResults";
	public static final String LABORATORY_LATEX = "laboratoryLatex";
	public static final String OTHER_TEST = "laboratoryLatexOtherResults";
	public static final String DATE_SENT_REPORTING_HEALTH_FACILITY = "dateSentReportingHealthFac";
	public static final String DATE_SAMPLE_SENT_REGREF_LAB = "dateSampleSentRegRefLab";
	public static final String LABORATORY_CULTURE = "laboratoryCulture";
	public static final String LABORATORY_CULTURE_OTHER = "laboratoryCultureOther";
	public static final String LABORATORY_OTHER_TESTS = "laboratoryOtherTests";
	public static final String LABORATORY_OTHER_TESTS_RESULTS = "laboratoryOtherTestsResults";
	public static final String LABORATORY_CEFTRIAXONE = "laboratoryCeftriaxone";
	public static final String LABORATORY_PENICILLIN_G = "laboratoryPenicillinG";
	public static final String LABORATORY_AMOXYCILLIN = "laboratoryAmoxycillin";
	public static final String LABORATORY_OXACILLIN = "laboratoryOxacillin";
	public static final String LABORATORY_ANTIBIOGRAM_OTHER = "laboratoryAntibiogramOther";
	public static final String DATE_SAMPLE_SENT_REF_LAB = "dateSampleSentRegLab";
	public static final String LABORATORY_DATE_PCR_PERFORMED = "laboratoryDatePcrPerformed";
	public static final String LABORATORY_PCR_TYPE = "laboratoryPcrType";
	public static final String LABORATORY_PCR_OPTIONS = "laboratoryPcrOptions";
	public static final String LABORATORY_SEROTYPE = "laboratorySerotype";
	public static final String LABORATORY_SEROTYPE_TYPE = "laboratorySerotypeType";
	public static final String LABORATORY_SEROTYPE_RESULTS = "laboratorySerotypeResults";
	public static final String LABORATORY_FINAL_RESULTS = "laboratoryFinalResults";
	public static final String LABORATORY_OBSERVATIONS = "laboratoryObservations";
	public static final String LABORATORY_DATE_RESULTS_SENT_HEALTH_FACILITY = "laboratoryDateResultsSentHealthFacility";
	public static final String LABORATORY_DATE_RESULTS_SENT_DSD = "laboratoryDateResultsSentDSD";
	public static final String LABORATORY_FINAL_CLASSIFICATION = "laboratoryFinalClassification";
	public static final String LAB_LOCATION = "labLocation";
	public static final String DATE_LAB_RECEIVED_SPECIMEN = "dateLabReceivedSpecimen";
	public static final String SPECIMEN_CONDITION = "specimenCondition";
	public static final String DATE_LAB_RESULTS_SENT_DISTRICT = "dateLabResultsSentDistrict";
	public static final String DATE_LAB_RESULTS_SENT_CLINICIAN = "dateLabResultsSentClinician";
	public static final String DATE_DISTRICT_RECEIVED_LAB_RESULTS = "dateDistrictReceivedLabResults";
	public static final String SAMPLE_TESTS = "sampleTests";
	public static final String SAMPLE_TEST_RESULT_PCR = "sampleTestResultPCR";
	public static final String SAMPLE_TEST_RESULT_PCR_DATE = "sampleTestResultPCRDate";
	public static final String SAMPLE_TEST_RESULT_ANTIGEN = "sampleTestResultAntigen";
	public static final String SAMPLE_TEST_RESULT_ANTIGEN_DATE = "sampleTestResultAntigenDate";
	public static final String SAMPLE_TEST_RESULT_IGM = "sampleTestResultIGM";
	public static final String SAMPLE_TEST_RESULT_IGM_DATE = "sampleTestResultIGMDate";
	public static final String SAMPLE_TEST_RESULT_IGG = "sampleTestResultIGG";
	public static final String SAMPLE_TEST_RESULT_IGG_DATE = "sampleTestResultIGGDate";
	public static final String SAMPLE_TEST_RESULT_IMMUNO = "sampleTestResultImmuno";
	public static final String SAMPLE_TEST_RESULT_IMMUNO_DATE = "sampleTestResultImmunoDate";
	public static final String VIRUS_DETECTION_GENOTYPE = "virusDetectionGenotype";
	public static final String VIBRIO_CHOLERAE_IDENTIFIED_IN_STOOLS = "vibrioCholeraeIdentifiedInStools";
	public static final String DRUGS_SENSITIVE_TO_VIBRIO_STRAIN = "drugsSensitiveToVibrioStrain";
	public static final String DRUGS_RESISTANT_TO_VIBRIO_STRAIN = "drugsResistantToVibrioStrain";
	public static final String FINAL_CLASSIFICATION = "finalClassification";
	public static final String OTHER_NOTES_AND_OBSERVATIONS = "otherNotesAndObservations";
	public static final String DATE_SURVEILLANCE_SENT_RESULTS_TO_DISTRICT = "dateSurveillanceSentResultsToDistrict";

	public static final String ENVIRONMENT_SAMPLE = "environmentSample";
	public static final String RIFAMPICIN_RESISTANT = "rifampicinResistant";
	public static final String ISONIAZID_RESISTANT = "isoniazidResistant";
	public static final String SPECIE = "specie";
	public static final String SPECIE_TEXT = "specieText";
	public static final String PATTERN_PROFILE = "patternProfile";
	public static final String STRAIN_CALL_STATUS = "strainCallStatus";
	public static final String TEST_SCALE = "testScale";
	public static final String DRUG_SUSCEPTIBILITY = "drugSusceptibility";
	public static final String SEROTYPING_METHOD = "seroTypingMethod";
	public static final String SERO_TYPING_METHOD_TEXT = "seroTypingMethodText";
	public static final String SERO_GROUP_SPECIFICATION = "seroGroupSpecification";
	public static final String SERO_GROUP_SPECIFICATION_TEXT = "seroGroupSpecificationText";
	public static final String GENOTYPE = "genoType";
	public static final String GENOTYPE_TEXT = "genoTypeText";
	public static final String RSV_SUBTYPE = "rsvSubtype";
	public static final String TUBE_NIL = "tubeNil";
	public static final String TUBE_NIL_GT10 = "tubeNilGT10";
	public static final String TUBE_AG_TB1 = "tubeAgTb1";
	public static final String TUBE_AG_TB1_GT10 = "tubeAgTb1GT10";
	public static final String TUBE_AG_TB2 = "tubeAgTb2";
	public static final String TUBE_AG_TB2_GT10 = "tubeAgTb2GT10";
	public static final String TUBE_MITOGENE = "tubeMitogene";
	public static final String TUBE_MITOGENE_GT10 = "tubeMitogeneGT10";
	public static final String ANTIBODY_TITRE = "antibodyTitre";
	public static final String PERFORMED_BY_REFERENCE_LABORATORY = "performedByReferenceLaboratory";
	public static final String RETEST_REQUESTED = "retestRequested";
	public static final String QUANTITATIVE_VALUE = "quantitativeValue";
	public static final String QUANTITATIVE_UNIT = "quantitativeUnit";
	public static final String QUANTITATIVE_BOOLEAN = "quantitativeBoolean";
	public static final String SMEAR_GRADE = "smearGrade";
	public static final String WESTERN_BLOT_INTERPRETATION = "westernBlotInterpretation";

	private SampleReferenceDto sample;
	private EnvironmentSampleReferenceDto environmentSample;
//	@NotNull(message = Validations.validDisease)
	private Disease testedDisease;
	private Disease secondTestedDisease;
	private DiseaseVariant testedDiseaseVariant;
	@Size(max = FieldConstraints.CHARACTER_LIMIT_DEFAULT, message = Validations.textTooLong)
	private String testedDiseaseDetails;
	@Size(max = FieldConstraints.CHARACTER_LIMIT_DEFAULT, message = Validations.textTooLong)
	private String testedDiseaseVariantDetails;
	private Pathogen testedPathogen;
	@Size(max = FieldConstraints.CHARACTER_LIMIT_DEFAULT, message = Validations.textTooLong)
	private String testedPathogenDetails;
	@Size(max = FieldConstraints.CHARACTER_LIMIT_TEXT, message = Validations.textTooLong)
	private String typingId;
//	@NotNull(message = Validations.requiredField)
	private PathogenTestType testType;
	private PCRTestSpecification pcrTestSpecification;
	@SensitiveData
	@Size(max = FieldConstraints.CHARACTER_LIMIT_DEFAULT, message = Validations.textTooLong)
	private String testTypeText;
	private Date testDateTime;
	@NotNull(message = Validations.requiredField)
	private FacilityReferenceDto lab;
	@SensitiveData
	@Size(max = FieldConstraints.CHARACTER_LIMIT_DEFAULT, message = Validations.textTooLong)
	private String labDetails;
	@SensitiveData
	private UserReferenceDto labUser;
//	@NotNull(message = Validations.requiredField)
	private PathogenTestResultType testResult;
	private PathogenTestResultType testResultForSecondDisease;
	private PathogenTestResultVariant testResultVariant;
	private String variantOtherSpecify;
	@SensitiveData
	@Size(max = FieldConstraints.CHARACTER_LIMIT_BIG, message = Validations.textTooLong)
	private String testResultText;
	private Boolean testResultVerified;
	private boolean fourFoldIncreaseAntibodyTiter;
	@SensitiveData
	private Serotype serotype;
	@Size(max = FieldConstraints.CHARACTER_LIMIT_DEFAULT, message = Validations.textTooLong)
	private String serotypeText;
	private Float cqValue;
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	private Float ctValueE;
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	private Float ctValueN;
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	private Float ctValueRdrp;
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	private Float ctValueS;
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	private Float ctValueOrf1;
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	private Float ctValueRdrpS;
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_GERMANY)
	private Date reportDate;
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_GERMANY)
	private boolean viaLims;
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_GERMANY)
	@S2SIgnoreProperty(configProperty = SormasToSormasConfig.SORMAS2SORMAS_IGNORE_EXTERNAL_ID)
	@Size(max = FieldConstraints.CHARACTER_LIMIT_DEFAULT, message = Validations.textTooLong)
	private String externalId;
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_GERMANY)
	@Size(max = FieldConstraints.CHARACTER_LIMIT_DEFAULT, message = Validations.textTooLong)
	private String externalOrderId;
	private Boolean preliminary;
	private boolean deleted;
	private DeletionReason deletionReason;
	@Size(max = FieldConstraints.CHARACTER_LIMIT_TEXT, message = Validations.textTooLong)
	private String otherDeletionReason;
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	@SensitiveData
	@Size(max = FieldConstraints.CHARACTER_LIMIT_TEXT, message = Validations.textTooLong)
	private String prescriberPhysicianCode;
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	@SensitiveData
	@Size(max = FieldConstraints.CHARACTER_LIMIT_TEXT, message = Validations.textTooLong)
	private String prescriberFirstName;
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	@SensitiveData
	@Size(max = FieldConstraints.CHARACTER_LIMIT_TEXT, message = Validations.textTooLong)
	private String prescriberLastName;
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	@SensitiveData
	@Size(max = FieldConstraints.CHARACTER_LIMIT_TEXT, message = Validations.textTooLong)
	private String prescriberPhoneNumber;
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	@SensitiveData
	@Size(max = FieldConstraints.CHARACTER_LIMIT_TEXT, message = Validations.textTooLong)
	private String prescriberAddress;
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	@SensitiveData
	@Size(max = FieldConstraints.CHARACTER_LIMIT_TEXT, message = Validations.textTooLong)
	private String prescriberPostalCode;
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	@SensitiveData
	@Size(max = FieldConstraints.CHARACTER_LIMIT_TEXT, message = Validations.textTooLong)
	private String prescriberCity;
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	private CountryReferenceDto prescriberCountry;
	private YesNoUnknown rifampicinResistant;
	private YesNoUnknown isoniazidResistant;
	private PathogenSpecie specie;
	@Size(max = FieldConstraints.CHARACTER_LIMIT_DEFAULT, message = Validations.textTooLong)
	private String specieText;
	private String patternProfile;
	private PathogenStrainCallStatus strainCallStatus;
	private PathogenTestScale testScale;
	private DrugSusceptibilityDto drugSusceptibility;
	@SensitiveData
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	@Diseases(value = {
		Disease.INVASIVE_PNEUMOCOCCAL_INFECTION,
		Disease.SHIGELLOSIS })
	private String seroTypingMethodText;
	@SensitiveData
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	@Diseases(value = {
		Disease.INVASIVE_PNEUMOCOCCAL_INFECTION,
		Disease.SHIGELLOSIS })
	private SerotypingMethod seroTypingMethod;

	@SensitiveData
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	@Diseases(value = {
		Disease.MEASLES,
		Disease.CRYPTOSPORIDIOSIS })
	private GenoType genoType;

	@SensitiveData
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	@Diseases(value = {
		Disease.MEASLES })
	private String genoTypeText;

	@SensitiveData
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	@Diseases(value = {
		Disease.INVASIVE_MENINGOCOCCAL_INFECTION })
	private SeroGroupSpecification seroGroupSpecification;
	@SensitiveData
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	@Diseases(value = {
		Disease.INVASIVE_MENINGOCOCCAL_INFECTION })
	private String seroGroupSpecificationText;
	@Diseases(value = {
		Disease.RESPIRATORY_SYNCYTIAL_VIRUS })
	private RsvSubtype rsvSubtype;
	@SensitiveData
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	@Diseases(value = {
		Disease.TUBERCULOSIS,
		Disease.LATENT_TUBERCULOSIS })
	private Float tubeNil;
	@SensitiveData
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	@Diseases(value = {
		Disease.TUBERCULOSIS,
		Disease.LATENT_TUBERCULOSIS })
	private Boolean tubeNilGT10;
	@SensitiveData
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	@Diseases(value = {
		Disease.TUBERCULOSIS,
		Disease.LATENT_TUBERCULOSIS })
	private Float tubeAgTb1;
	@SensitiveData
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	@Diseases(value = {
		Disease.TUBERCULOSIS,
		Disease.LATENT_TUBERCULOSIS })
	private Boolean tubeAgTb1GT10;
	@SensitiveData
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	@Diseases(value = {
		Disease.TUBERCULOSIS,
		Disease.LATENT_TUBERCULOSIS })
	private Float tubeAgTb2;
	@SensitiveData
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	@Diseases(value = {
		Disease.TUBERCULOSIS,
		Disease.LATENT_TUBERCULOSIS })
	private Boolean tubeAgTb2GT10;
	@SensitiveData
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	@Diseases(value = {
		Disease.TUBERCULOSIS,
		Disease.LATENT_TUBERCULOSIS })
	private Float tubeMitogene;
	@SensitiveData
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	@Diseases(value = {
		Disease.TUBERCULOSIS,
		Disease.LATENT_TUBERCULOSIS })
	private Boolean tubeMitogeneGT10;
	// Dengue and Malaria changes
	@Diseases(value = {
		Disease.DENGUE })
	@Size(max = FieldConstraints.CHARACTER_LIMIT_DEFAULT, message = Validations.textTooLong)
	private String antibodyTitre;
	private Boolean performedByReferenceLaboratory;
	// defaulting this test to false.
	private Boolean retestRequested = false;

	// Generic quantitative result fields, shown per the test method's ResultValueType (issue #13952).
	private Float quantitativeValue;
	@Size(max = FieldConstraints.CHARACTER_LIMIT_SMALL, message = Validations.textTooLong)
	private String quantitativeUnit;
	private YesNoUnknown quantitativeBoolean;
	private SmearGrade smearGrade;
	private WesternBlotInterpretation westernBlotInterpretation;

	private LabType laboratoryType;
	private String laboratoryName;
	private LabTest laboratoryTestPerformed;
	private String laboratoryTestPerformedOther;
	private String laboratoryCytology;
	private String laboratoryCytologyPmn;
	private String laboratoryCytologyLymph;
	private Gram laboratoryGram;
	private String laboratoryGramOther;
	private YesNo laboratoryRdtPerformed;
	private String laboratoryRdtResults;
	private LatexCulture laboratoryLatex;
	private String laboratoryLatexOtherResults;
	private Date dateSentReportingHealthFac;
	private Date dateSampleSentRegRefLab;
	private LatexCulture laboratoryCulture;
	private String laboratoryCultureOther;
	private String laboratoryOtherTests;
	private String laboratoryOtherTestsResults;
	private Antibiogram laboratoryCeftriaxone;
	private Antibiogram laboratoryPenicillinG;
	private Antibiogram laboratoryAmoxycillin;
	private Antibiogram laboratoryOxacillin;
	private Antibiogram laboratoryAntibiogramOther;
	private Date dateSampleSentRegLab;
	private Date laboratoryDatePcrPerformed;
	private String laboratoryPcrType;
	private LatexCulture laboratoryPcrOptions;
	private String laboratorySerotype;
	private String laboratorySerotypeType;
	private String laboratorySerotypeResults;
	private String laboratoryFinalResults;
	private String laboratoryObservations;
	private Date laboratoryDateResultsSentHealthFacility;
	private Date laboratoryDateResultsSentDSD;
	private CaseClassification laboratoryFinalClassification;
	private String labLocation;
	private Date dateLabReceivedSpecimen;
	private SpecimenCondition specimenCondition;
	private Date dateLabResultsSentDistrict;
	private Date dateLabResultsSentClinician;
	private Date dateDistrictReceivedLabResults;
	private String virusDetectionGenotype;
	private YesNo vibrioCholeraeIdentifiedInStools;
	private String drugsSensitiveToVibrioStrain;
	private String drugsResistantToVibrioStrain;
	private FinalClassification finalClassification;
	private String otherNotesAndObservations;
	private Date dateSurveillanceSentResultsToDistrict;

	private Set<PathogenTestType> sampleTests;
	private PosNeg sampleTestResultPCR;
	private Date sampleTestResultPCRDate;
	private PosNeg sampleTestResultAntigen;
	private Date sampleTestResultAntigenDate;
	private PosNeg sampleTestResultIGM;
	private Date sampleTestResultIGMDate;
	private PosNeg sampleTestResultIGG;
	private Date sampleTestResultIGGDate;
	private PosNeg sampleTestResultImmuno;
	private Date sampleTestResultImmunoDate;
	private String thirdPathogenTested;
	private PathogenTestResultType testResultForThirdPathogen;
	private Subtype positiveSubtypes;


	public static PathogenTestDto build(SampleDto sample, UserDto currentUser) {

		PathogenTestDto pathogenTest = new PathogenTestDto();
		pathogenTest.setUuid(DataHelper.createUuid());
		pathogenTest.setSample(sample.toReference());
		if (sample.getSamplePurpose() == SamplePurpose.INTERNAL) {
			pathogenTest.setTestResultVerified(true);
		}

		String valLabUser= I18nProperties.getEnumCaption(DefaultUserRole.LAB_USER);
		UserRoleReferenceDto userRoleToFind = new UserRoleReferenceDto(null, valLabUser);

		if (currentUser.getUserRoles().contains(userRoleToFind)) {
			pathogenTest.setTestResultVerified(false);
		}
		pathogenTest.setLab(currentUser.getLaboratory());
		if (pathogenTest.getLab() == null) {
			pathogenTest.setLab(sample.getLab());
			pathogenTest.setLabDetails(sample.getLabDetails());
		}

		if (sample.getAssociatedCase() != null) {
			CaseDataDto caseDataDto = FacadeProvider.getCaseFacade().getCaseDataByUuid(sample.getAssociatedCase().getUuid());
			if (caseDataDto != null) {
				if (Arrays.asList(Disease.MEASLES, Disease.CHOLERA, Disease.GUINEA_WORM, Disease.RUBELLA, Disease.CORONAVIRUS).contains(caseDataDto.getDisease())) {
					pathogenTest.setTestedDisease(caseDataDto.getDisease());
				}
			}
		}

		pathogenTest.setLabUser(currentUser.toReference());
		pathogenTest.setDrugSusceptibility(DrugSusceptibilityDto.build());
		return pathogenTest;
	}

	public static PathogenTestDto build(SampleReferenceDto sample, UserReferenceDto currentUser) {

		PathogenTestDto pathogenTest = new PathogenTestDto();
		pathogenTest.setUuid(DataHelper.createUuid());
		pathogenTest.setSample(sample);
		pathogenTest.setLabUser(currentUser);
		pathogenTest.setDrugSusceptibility(DrugSusceptibilityDto.build());
		return pathogenTest;
	}

	public static PathogenTestDto build(EnvironmentSampleDto environmentSample, UserDto currentUser) {
		PathogenTestDto pathogenTest = new PathogenTestDto();
		pathogenTest.setUuid(DataHelper.createUuid());
		pathogenTest.setEnvironmentSample(environmentSample.toReference());
		// Initialize with an empty drug susceptibility to avoid multiple unnecessary conditional addFields ana checks of the drug susceptibility field in the form
		pathogenTest.setDrugSusceptibility(DrugSusceptibilityDto.build());
		pathogenTest.setLab(currentUser.getLaboratory());
		if (pathogenTest.getLab() == null) {
			pathogenTest.setLab(environmentSample.getLaboratory());
			pathogenTest.setLabDetails(environmentSample.getLaboratoryDetails());
		}
		pathogenTest.setLabUser(currentUser.toReference());
		return pathogenTest;
	}

	public static PathogenTestDto build(EnvironmentSampleReferenceDto environmentSample, UserReferenceDto currentUser) {
		PathogenTestDto pathogenTest = new PathogenTestDto();
		pathogenTest.setUuid(DataHelper.createUuid());
		pathogenTest.setEnvironmentSample(environmentSample);
		pathogenTest.setLabUser(currentUser);
		return pathogenTest;
	}

	@ImportIgnore
	public SampleReferenceDto getSample() {
		return sample;
	}

	public void setSample(SampleReferenceDto sample) {
		this.sample = sample;
	}

	@ImportIgnore
	public EnvironmentSampleReferenceDto getEnvironmentSample() {
		return environmentSample;
	}

	public void setEnvironmentSample(EnvironmentSampleReferenceDto environmentSample) {
		this.environmentSample = environmentSample;
	}

	public Disease getTestedDisease() {
		return testedDisease;
	}

	public void setTestedDisease(Disease testedDisease) {
		this.testedDisease = testedDisease;
	}

	public DiseaseVariant getTestedDiseaseVariant() {
		return testedDiseaseVariant;
	}

	public void setTestedDiseaseVariant(DiseaseVariant testedDiseaseVariant) {
		this.testedDiseaseVariant = testedDiseaseVariant;
	}

	public String getTestedDiseaseDetails() {
		return testedDiseaseDetails;
	}

	public void setTestedDiseaseDetails(String testedDiseaseDetails) {
		this.testedDiseaseDetails = testedDiseaseDetails;
	}

	public String getTestedDiseaseVariantDetails() {
		return testedDiseaseVariantDetails;
	}

	public void setTestedDiseaseVariantDetails(String testedDiseaseVariantDetails) {
		this.testedDiseaseVariantDetails = testedDiseaseVariantDetails;
	}

	public Pathogen getTestedPathogen() {
		return testedPathogen;
	}

	public void setTestedPathogen(Pathogen testedPathogen) {
		this.testedPathogen = testedPathogen;
	}

	public String getTestedPathogenDetails() {
		return testedPathogenDetails;
	}

	public void setTestedPathogenDetails(String testedPathogenDetails) {
		this.testedPathogenDetails = testedPathogenDetails;
	}

	public String getTypingId() {
		return typingId;
	}

	public void setTypingId(String typingId) {
		this.typingId = typingId;
	}

	public PathogenTestType getTestType() {
		return testType;
	}

	public void setTestType(PathogenTestType testType) {
		this.testType = testType;
	}

	public PCRTestSpecification getPcrTestSpecification() {
		return pcrTestSpecification;
	}

	public void setPcrTestSpecification(PCRTestSpecification pcrTestSpecification) {
		this.pcrTestSpecification = pcrTestSpecification;
	}

	public String getTestTypeText() {
		return testTypeText;
	}

	public void setTestTypeText(String testTypeText) {
		this.testTypeText = testTypeText;
	}

	public Date getTestDateTime() {
		return testDateTime;
	}

	public void setTestDateTime(Date testDateTime) {
		this.testDateTime = testDateTime;
	}

	public FacilityReferenceDto getLab() {
		return lab;
	}

	public void setLab(FacilityReferenceDto lab) {
		this.lab = lab;
	}

	public String getLabDetails() {
		return labDetails;
	}

	public void setLabDetails(String labDetails) {
		this.labDetails = labDetails;
	}

	public UserReferenceDto getLabUser() {
		return labUser;
	}

	public void setLabUser(UserReferenceDto labUser) {
		this.labUser = labUser;
	}

	public PathogenTestResultType getTestResult() {
		return testResult;
	}

	public void setTestResult(PathogenTestResultType testResult) {
		this.testResult = testResult;
	}

	public String getTestResultText() {
		return testResultText;
	}

	public void setTestResultText(String testResultText) {
		this.testResultText = testResultText;
	}

	public Boolean getTestResultVerified() {
		return testResultVerified;
	}

	public void setTestResultVerified(Boolean testResultVerified) {
		this.testResultVerified = testResultVerified;
	}

	public boolean isFourFoldIncreaseAntibodyTiter() {
		return fourFoldIncreaseAntibodyTiter;
	}

	public void setFourFoldIncreaseAntibodyTiter(boolean fourFoldIncreaseAntibodyTiter) {
		this.fourFoldIncreaseAntibodyTiter = fourFoldIncreaseAntibodyTiter;
	}

	public PathogenTestReferenceDto toReference() {
		return new PathogenTestReferenceDto(getUuid());
	}

	public Serotype getSerotype() {
		return serotype;
	}

	public void setSerotype(Serotype serotype) {
		this.serotype = serotype;
	}

	public Float getCqValue() {
		return cqValue;
	}

	public void setCqValue(Float cqValue) {
		this.cqValue = cqValue;
	}

	public Float getCtValueE() {
		return ctValueE;
	}

	public void setCtValueE(Float ctValueE) {
		this.ctValueE = ctValueE;
	}

	public Float getCtValueN() {
		return ctValueN;
	}

	public void setCtValueN(Float ctValueN) {
		this.ctValueN = ctValueN;
	}

	public Float getCtValueRdrp() {
		return ctValueRdrp;
	}

	public void setCtValueRdrp(Float ctValueRdrp) {
		this.ctValueRdrp = ctValueRdrp;
	}

	public Float getCtValueS() {
		return ctValueS;
	}

	public void setCtValueS(Float ctValueS) {
		this.ctValueS = ctValueS;
	}

	public Float getCtValueOrf1() {
		return ctValueOrf1;
	}

	public void setCtValueOrf1(Float ctValueOrf1) {
		this.ctValueOrf1 = ctValueOrf1;
	}

	public Float getCtValueRdrpS() {
		return ctValueRdrpS;
	}

	public void setCtValueRdrpS(Float ctValueRdrpS) {
		this.ctValueRdrpS = ctValueRdrpS;
	}

	@Override
	public String buildCaption() {
		return DateFormatHelper.formatLocalDateTime(testDateTime) + " - " + testType + " (" + testedDisease + "): " + testResult;
	}

	@JsonIgnore
	public String i18nPrefix() {
		return I18N_PREFIX;
	}

	public Date getReportDate() {
		return reportDate;
	}

	public void setReportDate(Date reportDate) {
		this.reportDate = reportDate;
	}

	public boolean isViaLims() {
		return viaLims;
	}

	public void setViaLims(boolean viaLims) {
		this.viaLims = viaLims;
	}

	public String getExternalId() {
		return externalId;
	}

	public void setExternalId(String externalId) {
		this.externalId = externalId;
	}

	public String getExternalOrderId() {
		return externalOrderId;
	}

	public void setExternalOrderId(String externalOrderId) {
		this.externalOrderId = externalOrderId;
	}

	public Boolean getPreliminary() {
		return preliminary;
	}

	public void setPreliminary(Boolean preliminary) {
		this.preliminary = preliminary;
	}

	public boolean isDeleted() {
		return deleted;
	}

	public void setDeleted(boolean deleted) {
		this.deleted = deleted;
	}

	public DeletionReason getDeletionReason() {
		return deletionReason;
	}

	public void setDeletionReason(DeletionReason deletionReason) {
		this.deletionReason = deletionReason;
	}

	public String getOtherDeletionReason() {
		return otherDeletionReason;
	}

	public void setOtherDeletionReason(String otherDeletionReason) {
		this.otherDeletionReason = otherDeletionReason;
	}

	public String getPrescriberPhysicianCode() {
		return prescriberPhysicianCode;
	}

	public void setPrescriberPhysicianCode(String prescriberPhysicianCode) {
		this.prescriberPhysicianCode = prescriberPhysicianCode;
	}

	public String getPrescriberFirstName() {
		return prescriberFirstName;
	}

	public void setPrescriberFirstName(String prescriberFirstName) {
		this.prescriberFirstName = prescriberFirstName;
	}

	public String getPrescriberLastName() {
		return prescriberLastName;
	}

	public void setPrescriberLastName(String prescriberLastName) {
		this.prescriberLastName = prescriberLastName;
	}

	public String getPrescriberPhoneNumber() {
		return prescriberPhoneNumber;
	}

	public void setPrescriberPhoneNumber(String prescriberPhoneNumber) {
		this.prescriberPhoneNumber = prescriberPhoneNumber;
	}

	public String getPrescriberAddress() {
		return prescriberAddress;
	}

	public void setPrescriberAddress(String prescriberAddress) {
		this.prescriberAddress = prescriberAddress;
	}

	public String getPrescriberPostalCode() {
		return prescriberPostalCode;
	}

	public void setPrescriberPostalCode(String prescriberPostalCode) {
		this.prescriberPostalCode = prescriberPostalCode;
	}

	public String getPrescriberCity() {
		return prescriberCity;
	}

	public void setPrescriberCity(String prescriberCity) {
		this.prescriberCity = prescriberCity;
	}

	public CountryReferenceDto getPrescriberCountry() {
		return prescriberCountry;
	}

	public void setPrescriberCountry(CountryReferenceDto prescriberCountry) {
		this.prescriberCountry = prescriberCountry;
	}
	public String getVirusDetectionGenotype() {
		return virusDetectionGenotype;
	}

	public void setVirusDetectionGenotype(String virusDetectionGenotype) {
		this.virusDetectionGenotype = virusDetectionGenotype;
	}

	public FinalClassification getFinalClassification() {
		return finalClassification;
	}

	public void setFinalClassification(FinalClassification finalClassification) {
		this.finalClassification = finalClassification;
	}

	public String getOtherNotesAndObservations() {
		return otherNotesAndObservations;
	}

	public void setOtherNotesAndObservations(String otherNotesAndObservations) {
		this.otherNotesAndObservations = otherNotesAndObservations;
	}

	public Date getDateSurveillanceSentResultsToDistrict() {
		return this.dateSurveillanceSentResultsToDistrict;
	}

	public void setDateSurveillanceSentResultsToDistrict(final Date dateSurveillanceSentResultsToDistrict) {
		this.dateSurveillanceSentResultsToDistrict = dateSurveillanceSentResultsToDistrict;
	}


	public YesNoUnknown getRifampicinResistant() {
		return rifampicinResistant;
	}

	public void setRifampicinResistant(YesNoUnknown rifampicinResistant) {
		this.rifampicinResistant = rifampicinResistant;
	}

	public YesNoUnknown getIsoniazidResistant() {
		return isoniazidResistant;
	}

	public void setIsoniazidResistant(YesNoUnknown isoniazidResistant) {
		this.isoniazidResistant = isoniazidResistant;
	}

	public PathogenSpecie getSpecie() {
		return specie;
	}

	public void setSpecie(PathogenSpecie specie) {
		this.specie = specie;
	}

	public String getPatternProfile() {
		return patternProfile;
	}

	public void setPatternProfile(String patternProfile) {
		this.patternProfile = patternProfile;
	}

	public PathogenStrainCallStatus getStrainCallStatus() {
		return strainCallStatus;
	}

	public void setStrainCallStatus(PathogenStrainCallStatus strainCallStatus) {
		this.strainCallStatus = strainCallStatus;
	}

	public PathogenTestScale getTestScale() {
		return testScale;
	}

	public void setTestScale(PathogenTestScale testScale) {
		this.testScale = testScale;
	}

	public DrugSusceptibilityDto getDrugSusceptibility() {
		return drugSusceptibility;
	}

	public void setDrugSusceptibility(DrugSusceptibilityDto drugSusceptibility) {
		this.drugSusceptibility = drugSusceptibility;
	}

	public SerotypingMethod getSeroTypingMethod() {
		return seroTypingMethod;
	}

	public void setSeroTypingMethod(SerotypingMethod seroTypingMethod) {
		this.seroTypingMethod = seroTypingMethod;
	}

	@JsonAlias("genoTypeResult")
	public GenoType getGenoType() {
		return genoType;
	}

	public void setGenoType(GenoType genoType) {
		this.genoType = genoType;
	}

	@JsonAlias("genoTypeResultText")
	public String getGenoTypeText() {
		return genoTypeText;
	}

	public void setGenoTypeText(String genoTypeText) {
		this.genoTypeText = genoTypeText;
	}

	public String getSeroTypingMethodText() {
		return seroTypingMethodText;
	}

	public void setSeroTypingMethodText(String seroTypingMethodText) {
		this.seroTypingMethodText = seroTypingMethodText;
	}

	public SeroGroupSpecification getSeroGroupSpecification() {
		return seroGroupSpecification;
	}

	public void setSeroGroupSpecification(SeroGroupSpecification seroGroupSpecification) {
		this.seroGroupSpecification = seroGroupSpecification;
	}

	public String getSeroGroupSpecificationText() {
		return seroGroupSpecificationText;
	}

	public void setSeroGroupSpecificationText(String seroGroupSpecificationText) {
		this.seroGroupSpecificationText = seroGroupSpecificationText;
	}

	public RsvSubtype getRsvSubtype() {
		return rsvSubtype;
	}

	public void setRsvSubtype(RsvSubtype rsvSubtype) {
		this.rsvSubtype = rsvSubtype;
	}

	public Float getTubeNil() {
		return tubeNil;
	}

	public void setTubeNil(Float tubeNil) {
		this.tubeNil = tubeNil;
	}

	public Boolean getTubeNilGT10() {
		return tubeNilGT10;
	}

	public void setTubeNilGT10(Boolean tubeNilGT10) {
		this.tubeNilGT10 = tubeNilGT10;
	}

	public Float getTubeAgTb1() {
		return tubeAgTb1;
	}

	public void setTubeAgTb1(Float tubeAgTb1) {
		this.tubeAgTb1 = tubeAgTb1;
	}

	public Boolean getTubeAgTb1GT10() {
		return tubeAgTb1GT10;
	}

	public void setTubeAgTb1GT10(Boolean tubeAgTb1GT10) {
		this.tubeAgTb1GT10 = tubeAgTb1GT10;
	}

	public Float getTubeAgTb2() {
		return tubeAgTb2;
	}

	public void setTubeAgTb2(Float tubeAgTb2) {
		this.tubeAgTb2 = tubeAgTb2;
	}

	public Boolean getTubeAgTb2GT10() {
		return tubeAgTb2GT10;
	}

	public void setTubeAgTb2GT10(Boolean tubeAgTb2GT10) {
		this.tubeAgTb2GT10 = tubeAgTb2GT10;
	}

	public Float getTubeMitogene() {
		return tubeMitogene;
	}

	public void setTubeMitogene(Float tubeMitogene) {
		this.tubeMitogene = tubeMitogene;
	}

	public Boolean getTubeMitogeneGT10() {
		return tubeMitogeneGT10;
	}

	public void setTubeMitogeneGT10(Boolean tubeMitogeneGT10) {
		this.tubeMitogeneGT10 = tubeMitogeneGT10;
	}

	public String getAntibodyTitre() {
		return antibodyTitre;
	}

	public void setAntibodyTitre(String antibodyTitre) {
		this.antibodyTitre = antibodyTitre;
	}

	public Boolean getPerformedByReferenceLaboratory() {
		return performedByReferenceLaboratory;
	}

	public void setPerformedByReferenceLaboratory(Boolean performedByReferenceLaboratory) {
		this.performedByReferenceLaboratory = performedByReferenceLaboratory;
	}

	public Boolean getRetestRequested() {
		return retestRequested;
	}

	public void setRetestRequested(Boolean retestRequested) {
		this.retestRequested = retestRequested;
	}

	public String getSerotypeText() {
		return serotypeText;
	}

	public void setSerotypeText(String serotypeText) {
		this.serotypeText = serotypeText;
	}

	public String getSpecieText() {
		return specieText;
	}

	public void setSpecieText(String specieText) {
		this.specieText = specieText;
	}

	public Float getQuantitativeValue() {
		return quantitativeValue;
	}

	public void setQuantitativeValue(Float quantitativeValue) {
		this.quantitativeValue = quantitativeValue;
	}

	public String getQuantitativeUnit() {
		return quantitativeUnit;
	}

	public void setQuantitativeUnit(String quantitativeUnit) {
		this.quantitativeUnit = quantitativeUnit;
	}

	public YesNoUnknown getQuantitativeBoolean() {
		return quantitativeBoolean;
	}

	public void setQuantitativeBoolean(YesNoUnknown quantitativeBoolean) {
		this.quantitativeBoolean = quantitativeBoolean;
	}

	public SmearGrade getSmearGrade() {
		return smearGrade;
	}

	public void setSmearGrade(SmearGrade smearGrade) {
		this.smearGrade = smearGrade;
	}

	public WesternBlotInterpretation getWesternBlotInterpretation() {
		return westernBlotInterpretation;
	}

	public void setWesternBlotInterpretation(WesternBlotInterpretation westernBlotInterpretation) {
		this.westernBlotInterpretation = westernBlotInterpretation;
	}

	@Override
	public PathogenTestDto clone() throws CloneNotSupportedException {
		return (PathogenTestDto) super.clone();
	}

	public LabType getLaboratoryType() {
		return laboratoryType;
	}

	public void setLaboratoryType(LabType laboratoryType) {
		this.laboratoryType = laboratoryType;
	}
	public String getLaboratoryName() {
		return laboratoryName;
	}

	public void setLaboratoryName(String laboratoryName) {
		this.laboratoryName = laboratoryName;
	}
	public LabTest getLaboratoryTestPerformed() {
		return laboratoryTestPerformed;
	}

	public void setLaboratoryTestPerformed(LabTest laboratoryTestPerformed) {
		this.laboratoryTestPerformed = laboratoryTestPerformed;
	}

	public String getLaboratoryTestPerformedOther() {
		return laboratoryTestPerformedOther;
	}

	public void setLaboratoryTestPerformedOther(String laboratoryTestPerformedOther) {
		this.laboratoryTestPerformedOther = laboratoryTestPerformedOther;
	}

	public String getLaboratoryCytology() {
		return laboratoryCytology;
	}

	public void setLaboratoryCytology(String laboratoryCytology) {
		this.laboratoryCytology = laboratoryCytology;
	}

	public String getLaboratoryCytologyPmn() {
		return laboratoryCytologyPmn;
	}

	public void setLaboratoryCytologyPmn(String laboratoryCytologyPmn) {
		this.laboratoryCytologyPmn = laboratoryCytologyPmn;
	}

	public String getLaboratoryCytologyLymph() {
		return laboratoryCytologyLymph;
	}

	public void setLaboratoryCytologyLymph(String laboratoryCytologyLymph) {
		this.laboratoryCytologyLymph = laboratoryCytologyLymph;
	}

	public Gram getLaboratoryGram() {
		return laboratoryGram;
	}

	public void setLaboratoryGram(Gram laboratoryGram) {
		this.laboratoryGram = laboratoryGram;
	}

	public String getLaboratoryGramOther() {
		return laboratoryGramOther;
	}

	public void setLaboratoryGramOther(String laboratoryGramOther) {
		this.laboratoryGramOther = laboratoryGramOther;
	}

	public YesNo getLaboratoryRdtPerformed() {
		return laboratoryRdtPerformed;
	}

	public void setLaboratoryRdtPerformed(YesNo laboratoryRdtPerformed) {
		this.laboratoryRdtPerformed = laboratoryRdtPerformed;
	}

	public String getLaboratoryRdtResults() {
		return laboratoryRdtResults;
	}

	public void setLaboratoryRdtResults(String laboratoryRdtResults) {
		this.laboratoryRdtResults = laboratoryRdtResults;
	}

	public LatexCulture getLaboratoryLatex() {
		return laboratoryLatex;
	}

	public void setLaboratoryLatex(LatexCulture laboratoryLatex) {
		this.laboratoryLatex = laboratoryLatex;
	}

	public String getLaboratoryLatexOtherResults() {
		return laboratoryLatexOtherResults;
	}

	public void setLaboratoryLatexOtherResults(String laboratoryLatexOtherResults) {
		this.laboratoryLatexOtherResults = laboratoryLatexOtherResults;
	}

	public Date getDateSentReportingHealthFac() {
		return dateSentReportingHealthFac;
	}

	public void setDateSentReportingHealthFac(Date dateSentReportingHealthFac) {
		this.dateSentReportingHealthFac = dateSentReportingHealthFac;
	}

	public Date getDateSampleSentRegRefLab() {
		return dateSampleSentRegRefLab;
	}

	public void setDateSampleSentRegRefLab(Date dateSampleSentRegRefLab) {
		this.dateSampleSentRegRefLab = dateSampleSentRegRefLab;
	}

	public LatexCulture getLaboratoryCulture() {
		return laboratoryCulture;
	}

	public void setLaboratoryCulture(LatexCulture laboratoryCulture) {
		this.laboratoryCulture = laboratoryCulture;
	}

	public String getLaboratoryCultureOther() {
		return laboratoryCultureOther;
	}

	public void setLaboratoryCultureOther(String laboratoryCultureOther) {
		this.laboratoryCultureOther = laboratoryCultureOther;
	}

	public String getLaboratoryOtherTests() {
		return laboratoryOtherTests;
	}

	public void setLaboratoryOtherTests(String laboratoryOtherTests) {
		this.laboratoryOtherTests = laboratoryOtherTests;
	}

	public String getLaboratoryOtherTestsResults() {
		return laboratoryOtherTestsResults;
	}

	public void setLaboratoryOtherTestsResults(String laboratoryOtherTestsResults) {
		this.laboratoryOtherTestsResults = laboratoryOtherTestsResults;
	}

	public Antibiogram getLaboratoryCeftriaxone() {
		return laboratoryCeftriaxone;
	}

	public void setLaboratoryCeftriaxone(Antibiogram laboratoryCeftriaxone) {
		this.laboratoryCeftriaxone = laboratoryCeftriaxone;
	}

	public Antibiogram getLaboratoryPenicillinG() {
		return laboratoryPenicillinG;
	}

	public void setLaboratoryPenicillinG(Antibiogram laboratoryPenicillinG) {
		this.laboratoryPenicillinG = laboratoryPenicillinG;
	}

	public Antibiogram getLaboratoryAmoxycillin() {
		return laboratoryAmoxycillin;
	}

	public void setLaboratoryAmoxycillin(Antibiogram laboratoryAmoxycillin) {
		this.laboratoryAmoxycillin = laboratoryAmoxycillin;
	}

	public Antibiogram getLaboratoryOxacillin() {
		return laboratoryOxacillin;
	}

	public void setLaboratoryOxacillin(Antibiogram laboratoryOxacillin) {
		this.laboratoryOxacillin = laboratoryOxacillin;
	}

	public Antibiogram getLaboratoryAntibiogramOther() {
		return laboratoryAntibiogramOther;
	}

	public void setLaboratoryAntibiogramOther(Antibiogram laboratoryAntibiogramOther) {
		this.laboratoryAntibiogramOther = laboratoryAntibiogramOther;
	}

	public Date getDateSampleSentRegLab() {
		return dateSampleSentRegLab;
	}

	public void setDateSampleSentRegLab(Date dateSampleSentRegLab) {
		this.dateSampleSentRegLab = dateSampleSentRegLab;
	}
	public Date getLaboratoryDatePcrPerformed() {
		return laboratoryDatePcrPerformed;
	}

	public void setLaboratoryDatePcrPerformed(Date laboratoryDatePcrPerformed) {
		this.laboratoryDatePcrPerformed = laboratoryDatePcrPerformed;
	}

	public String getLaboratoryPcrType() {
		return laboratoryPcrType;
	}

	public void setLaboratoryPcrType(String laboratoryPcrType) {
		this.laboratoryPcrType = laboratoryPcrType;
	}

	public LatexCulture getLaboratoryPcrOptions() {
		return laboratoryPcrOptions;
	}

	public void setLaboratoryPcrOptions(LatexCulture laboratoryPcrOptions) {
		this.laboratoryPcrOptions = laboratoryPcrOptions;
	}

	public String getLaboratorySerotype() {
		return laboratorySerotype;
	}

	public void setLaboratorySerotype(String laboratorySerotype) {
		this.laboratorySerotype = laboratorySerotype;
	}

	public String getLaboratorySerotypeType() {
		return laboratorySerotypeType;
	}

	public void setLaboratorySerotypeType(String laboratorySerotypeType) {
		this.laboratorySerotypeType = laboratorySerotypeType;
	}

	public String getLaboratorySerotypeResults() {
		return laboratorySerotypeResults;
	}

	public void setLaboratorySerotypeResults(String laboratorySerotypeResults) {
		this.laboratorySerotypeResults = laboratorySerotypeResults;
	}

	public String getLaboratoryFinalResults() {
		return laboratoryFinalResults;
	}

	public void setLaboratoryFinalResults(String laboratoryFinalResults) {
		this.laboratoryFinalResults = laboratoryFinalResults;
	}

	public String getLaboratoryObservations() {
		return laboratoryObservations;
	}

	public void setLaboratoryObservations(String laboratoryObservations) {
		this.laboratoryObservations = laboratoryObservations;
	}

	public Date getLaboratoryDateResultsSentHealthFacility() {
		return laboratoryDateResultsSentHealthFacility;
	}

	public void setLaboratoryDateResultsSentHealthFacility(Date laboratoryDateResultsSentHealthFacility) {
		this.laboratoryDateResultsSentHealthFacility = laboratoryDateResultsSentHealthFacility;
	}

	public Date getLaboratoryDateResultsSentDSD() {
		return laboratoryDateResultsSentDSD;
	}

	public void setLaboratoryDateResultsSentDSD(Date laboratoryDateResultsSentDSD) {
		this.laboratoryDateResultsSentDSD = laboratoryDateResultsSentDSD;
	}

	public CaseClassification getLaboratoryFinalClassification() {
		return laboratoryFinalClassification;
	}

	public void setLaboratoryFinalClassification(CaseClassification laboratoryFinalClassification) {
		this.laboratoryFinalClassification = laboratoryFinalClassification;
	}

	public String getLabLocation() {
		return labLocation;
	}

	public void setLabLocation(String labLocation) {
		this.labLocation = labLocation;
	}

	public Date getDateLabReceivedSpecimen() {
		return dateLabReceivedSpecimen;
	}

	public void setDateLabReceivedSpecimen(Date dateLabReceivedSpecimen) {
		this.dateLabReceivedSpecimen = dateLabReceivedSpecimen;
	}

	public SpecimenCondition getSpecimenCondition() {
		return specimenCondition;
	}

	public void setSpecimenCondition(SpecimenCondition specimenCondition) {
		this.specimenCondition = specimenCondition;
	}

	public Date getDateLabResultsSentDistrict() {
		return dateLabResultsSentDistrict;
	}

	public void setDateLabResultsSentDistrict(Date dateLabResultsSentDistrict) {
		this.dateLabResultsSentDistrict = dateLabResultsSentDistrict;
	}

	public Date getDateLabResultsSentClinician() {
		return dateLabResultsSentClinician;
	}

	public void setDateLabResultsSentClinician(Date dateLabResultsSentClinician) {
		this.dateLabResultsSentClinician = dateLabResultsSentClinician;
	}

	public Date getDateDistrictReceivedLabResults() {
		return dateDistrictReceivedLabResults;
	}

	public void setDateDistrictReceivedLabResults(Date dateDistrictReceivedLabResults) {
		this.dateDistrictReceivedLabResults = dateDistrictReceivedLabResults;
	}
	public YesNo getVibrioCholeraeIdentifiedInStools() {
		return vibrioCholeraeIdentifiedInStools;
	}
	public void setVibrioCholeraeIdentifiedInStools(YesNo vibrioCholeraeIdentifiedInStools) {
		this.vibrioCholeraeIdentifiedInStools = vibrioCholeraeIdentifiedInStools;
	}
	public String getDrugsSensitiveToVibrioStrain() {
		return drugsSensitiveToVibrioStrain;
	}
	public void setDrugsSensitiveToVibrioStrain(String drugsSensitiveToVibrioStrain) {
		this.drugsSensitiveToVibrioStrain = drugsSensitiveToVibrioStrain;
	}
	public String getDrugsResistantToVibrioStrain() {
		return drugsResistantToVibrioStrain;
	}
	public void setDrugsResistantToVibrioStrain(String drugsResistantToVibrioStrain) {
		this.drugsResistantToVibrioStrain = drugsResistantToVibrioStrain;
	}

	public PathogenTestResultVariant getTestResultVariant() {
		return testResultVariant;
	}

	public void setTestResultVariant(PathogenTestResultVariant testResultVariant) {
		this.testResultVariant = testResultVariant;
	}

	public String getVariantOtherSpecify() {
		return variantOtherSpecify;
	}

	public void setVariantOtherSpecify(String variantOtherSpecify) {
		this.variantOtherSpecify = variantOtherSpecify;
	}

	public Disease getSecondTestedDisease() {
		return secondTestedDisease;
	}

	public void setSecondTestedDisease(Disease secondTestedDisease) {
		this.secondTestedDisease = secondTestedDisease;
	}

	public PathogenTestResultType getTestResultForSecondDisease() {
		return testResultForSecondDisease;
	}

	public void setTestResultForSecondDisease(PathogenTestResultType testResultForSecondDisease) {
		this.testResultForSecondDisease = testResultForSecondDisease;
	}
	public Set<PathogenTestType> getSampleTests() {
		return sampleTests;
	}

	public void setSampleTests(Set<PathogenTestType> sampleTests) {
		this.sampleTests = sampleTests;
	}

	public PosNeg getSampleTestResultPCR() {
		return sampleTestResultPCR;
	}

	public void setSampleTestResultPCR(PosNeg sampleTestResultPCR) {
		this.sampleTestResultPCR = sampleTestResultPCR;
	}

	public Date getSampleTestResultPCRDate() {
		return sampleTestResultPCRDate;
	}

	public void setSampleTestResultPCRDate(Date sampleTestResultPCRDate) {
		this.sampleTestResultPCRDate = sampleTestResultPCRDate;
	}

	public PosNeg getSampleTestResultAntigen() {
		return sampleTestResultAntigen;
	}

	public void setSampleTestResultAntigen(PosNeg sampleTestResultAntigen) {
		this.sampleTestResultAntigen = sampleTestResultAntigen;
	}

	public Date getSampleTestResultAntigenDate() {
		return sampleTestResultAntigenDate;
	}

	public void setSampleTestResultAntigenDate(Date sampleTestResultAntigenDate) {
		this.sampleTestResultAntigenDate = sampleTestResultAntigenDate;
	}

	public PosNeg getSampleTestResultIGM() {
		return sampleTestResultIGM;
	}

	public void setSampleTestResultIGM(PosNeg sampleTestResultIGM) {
		this.sampleTestResultIGM = sampleTestResultIGM;
	}

	public Date getSampleTestResultIGMDate() {
		return sampleTestResultIGMDate;
	}

	public void setSampleTestResultIGMDate(Date sampleTestResultIGMDate) {
		this.sampleTestResultIGMDate = sampleTestResultIGMDate;
	}

	public PosNeg getSampleTestResultIGG() {
		return sampleTestResultIGG;
	}

	public void setSampleTestResultIGG(PosNeg sampleTestResultIGG) {
		this.sampleTestResultIGG = sampleTestResultIGG;
	}

	public Date getSampleTestResultIGGDate() {
		return sampleTestResultIGGDate;
	}

	public void setSampleTestResultIGGDate(Date sampleTestResultIGGDate) {
		this.sampleTestResultIGGDate = sampleTestResultIGGDate;
	}

	public PosNeg getSampleTestResultImmuno() {
		return sampleTestResultImmuno;
	}

	public void setSampleTestResultImmuno(PosNeg sampleTestResultImmuno) {
		this.sampleTestResultImmuno = sampleTestResultImmuno;
	}

	public Date getSampleTestResultImmunoDate() {
		return sampleTestResultImmunoDate;
	}

	public void setSampleTestResultImmunoDate(Date sampleTestResultImmunoDate) {
		this.sampleTestResultImmunoDate = sampleTestResultImmunoDate;
	}

	public String getThirdPathogenTested() {
		return thirdPathogenTested;
	}

	public void setThirdPathogenTested(String thirdPathogenTested) {
		this.thirdPathogenTested = thirdPathogenTested;
	}

	public PathogenTestResultType getTestResultForThirdPathogen() {
		return testResultForThirdPathogen;
	}

	public void setTestResultForThirdPathogen(PathogenTestResultType testResultForThirdPathogen) {
		this.testResultForThirdPathogen = testResultForThirdPathogen;
	}

	public Subtype getPositiveSubtypes() {
		return positiveSubtypes;
	}

	public void setPositiveSubtypes(Subtype positiveSubtypes) {
		this.positiveSubtypes = positiveSubtypes;
	}
}
