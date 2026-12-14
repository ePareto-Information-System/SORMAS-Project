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

package de.symeda.sormas.app.backend.sample;

import static de.symeda.sormas.api.utils.FieldConstraints.CHARACTER_LIMIT_BIG;
import static de.symeda.sormas.api.utils.FieldConstraints.CHARACTER_LIMIT_DEFAULT;

import java.util.Arrays;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Transient;

import org.apache.commons.lang3.StringUtils;

import com.j256.ormlite.field.DataType;
import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;

import de.symeda.sormas.api.Disease;
import de.symeda.sormas.api.caze.CaseClassification;
import de.symeda.sormas.api.customizableenum.CustomizableEnumType;
import de.symeda.sormas.api.disease.DiseaseVariant;
import de.symeda.sormas.api.sample.FinalClassification;
import de.symeda.sormas.api.environment.environmentsample.Pathogen;
import de.symeda.sormas.api.sample.PCRTestSpecification;
import de.symeda.sormas.api.sample.PathogenTestResultType;
import de.symeda.sormas.api.sample.PathogenTestResultVariant;
import de.symeda.sormas.api.sample.PathogenTestType;
import de.symeda.sormas.api.sample.Subtype;
import de.symeda.sormas.api.utils.Antibiogram;
import de.symeda.sormas.api.utils.Gram;
import de.symeda.sormas.api.utils.LabType;
import de.symeda.sormas.api.utils.LatexCulture;
import de.symeda.sormas.api.utils.PosNeg;
import de.symeda.sormas.api.utils.YesNo;
import de.symeda.sormas.api.sample.Serotype;
import de.symeda.sormas.app.backend.common.DatabaseHelper;
import de.symeda.sormas.app.backend.common.PseudonymizableAdo;
import de.symeda.sormas.app.backend.environment.environmentsample.EnvironmentSample;
import de.symeda.sormas.app.backend.facility.Facility;
import de.symeda.sormas.app.backend.user.User;
import de.symeda.sormas.app.util.DateFormatHelper;

@Entity(name = PathogenTest.TABLE_NAME)
@DatabaseTable(tableName = PathogenTest.TABLE_NAME)
public class PathogenTest extends PseudonymizableAdo {

	private static final long serialVersionUID = 2290351143518627813L;

	public static final String TABLE_NAME = "pathogenTest";
	public static final String I18N_PREFIX = "PathogenTest";

	public static final String TEST_DATE_TIME = "testDateTime";
	public static final String SAMPLE = "sample";
	public static final String ENVIRONMENT_SAMPLE = "environmentSample";

	public static final String TEST_RESULT = "testResult";

	@DatabaseField(foreign = true, foreignAutoRefresh = true)
	private Sample sample;

	@DatabaseField(foreign = true, foreignAutoRefresh = true)
	private EnvironmentSample environmentSample;

	@Enumerated(EnumType.STRING)
	private PathogenTestType testType;

	@Enumerated(EnumType.STRING)
	private PCRTestSpecification pcrTestSpecification;

	@Column
	private String testTypeText;

	@Enumerated(EnumType.STRING)
	private Disease testedDisease;
	@Enumerated(EnumType.STRING)
	private Disease secondTestedDisease;
	@Enumerated(EnumType.STRING)
	private PathogenTestResultType testResultForSecondDisease;
	@Column
	private String thirdPathogenTested;
	@Enumerated(EnumType.STRING)
	private PathogenTestResultType testResultForThirdPathogen;
	@Enumerated(EnumType.STRING)
	private Subtype positiveSubtypes;

	@Column(name = "testedDiseaseVariant")
	private String testedDiseaseVariantString;
	private DiseaseVariant testedDiseaseVariant;

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String testedDiseaseDetails;

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String testedDiseaseVariantDetails;

	@Column(name = "testedPathogen", length = CHARACTER_LIMIT_DEFAULT)
	private String testedPathogenString;

	private Pathogen testedPathogen;

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String testedPathogenDetails;

	@Column
	private String typingId;
	@Column
	private String virusDetectionGenotype;

	@Enumerated(EnumType.STRING)
	@Column
	private PathogenTestResultType testResult;

	@Column
	private Boolean testResultVerified;

	@Column(length = CHARACTER_LIMIT_BIG)
	private String testResultText;

	@DatabaseField(dataType = DataType.DATE_LONG)
	private Date testDateTime;

	@Column
	private boolean fourFoldIncreaseAntibodyTiter;

	@Column
	@Enumerated(EnumType.STRING)
	private Serotype serotype;

	@DatabaseField
	private Float cqValue;

	@DatabaseField(dataType = DataType.DATE_LONG, canBeNull = true)
	private Date reportDate;

	@DatabaseField(foreign = true, foreignAutoRefresh = true, maxForeignAutoRefreshLevel = 3)
	private Facility lab;

	@Column
	private String labDetails;
	@Column
	private String labLocation;

	@DatabaseField(foreign = true, foreignAutoRefresh = true)
	private User labUser;

	@Column
	private boolean viaLims;
	@DatabaseField(dataType = DataType.DATE_LONG)
	private Date dateLabResultsSentDistrict;
	@DatabaseField(dataType = DataType.DATE_LONG)
	private Date dateLabResultsSentClinician;
	@DatabaseField(dataType = DataType.DATE_LONG)
	private Date dateSurveillanceSentResultsToDistrict;

	@DatabaseField(dataType = DataType.DATE_LONG)
	private Date dateDistrictReceivedLabResults;

	@DatabaseField(dataType = DataType.DATE_LONG)
	private Date laboratoryDateResultsSentDSD;

	@Enumerated
	private FinalClassification finalClassification;

	private Set<PathogenTestType> sampleTests;
	@Enumerated(EnumType.STRING)
	private PosNeg sampleTestResultPCR;
	@DatabaseField(dataType = DataType.DATE_LONG)
	private Date sampleTestResultPCRDate;
	@Enumerated(EnumType.STRING)
	private PosNeg sampleTestResultAntigen;
	@DatabaseField(dataType = DataType.DATE_LONG)
	private Date sampleTestResultAntigenDate;
	@Enumerated(EnumType.STRING)
	private PosNeg sampleTestResultIGM;
	@DatabaseField(dataType = DataType.DATE_LONG)
	private Date sampleTestResultIGMDate;
	@Enumerated(EnumType.STRING)
	private PosNeg sampleTestResultIGG;
	@DatabaseField(dataType = DataType.DATE_LONG)
	private Date sampleTestResultIGGDate;
	@Enumerated(EnumType.STRING)
	private PosNeg sampleTestResultImmuno;
	@DatabaseField(dataType = DataType.DATE_LONG)
	private Date sampleTestResultImmunoDate;
	@Column
	private String sampleTestsString;
	@Enumerated(EnumType.STRING)
	private LabType laboratoryType;
	@Column
	private String laboratoryCytology;
	@Column
	private String laboratoryCytologyPmn;
	@Column
	private String laboratoryCytologyLymph;
	@Enumerated(EnumType.STRING)
	private Gram laboratoryGram;
	@Column
	private String laboratoryGramOther;
	@Enumerated(EnumType.STRING)
	private YesNo laboratoryRdtPerformed;
	@Column
	private String laboratoryRdtResults;
	@Enumerated(EnumType.STRING)
	private LatexCulture laboratoryLatex;
	@Column
	private String laboratoryLatexOtherResults;
	@DatabaseField(dataType = DataType.DATE_LONG)
	private Date dateSentReportingHealthFac;
	@DatabaseField(dataType = DataType.DATE_LONG)
	private Date dateSampleSentRegRefLab;
	@Enumerated(EnumType.STRING)
	private LatexCulture laboratoryCulture;
	@Column
	private String laboratoryCultureOther;
	@Enumerated(EnumType.STRING)
	private Antibiogram laboratoryCeftriaxone;
	@Enumerated(EnumType.STRING)
	private Antibiogram laboratoryPenicillinG;
	@Enumerated(EnumType.STRING)
	private Antibiogram laboratoryAmoxycillin;
	@Enumerated(EnumType.STRING)
	private Antibiogram laboratoryOxacillin;
	@Enumerated(EnumType.STRING)
	private Antibiogram laboratoryAntibiogramOther;
	@Column
	private String laboratoryOtherTests;
	@Enumerated(EnumType.STRING)
	private LatexCulture laboratoryPcrOptions;
	@Column
	private String laboratorySerotype;
	@DatabaseField(dataType = DataType.DATE_LONG)
	private Date laboratoryDatePcrPerformed;
	@Column
	private String laboratoryObservations;
	@Column
	private String laboratoryFinalResults;
	@Enumerated(EnumType.STRING)
	private CaseClassification laboratoryFinalClassification;
	@DatabaseField(dataType = DataType.DATE_LONG)
	private Date dateSampleSentRegLab;
	@Enumerated(EnumType.STRING)
	private PathogenTestResultVariant testResultVariant;
	@Column
	private String variantOtherSpecify;
	@Enumerated(EnumType.STRING)
	private YesNo vibrioCholeraeIdentifiedInStools;
	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String drugsSensitiveToVibrioStrain;
	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String drugsResistantToVibrioStrain;

	public Sample getSample() {
		return sample;
	}

	public void setSample(Sample sample) {
		this.sample = sample;
	}

	public EnvironmentSample getEnvironmentSample() {
		return environmentSample;
	}

	public void setEnvironmentSample(EnvironmentSample environmentSample) {
		this.environmentSample = environmentSample;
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

	public Disease getTestedDisease() {
		return testedDisease;
	}

	public void setTestedDisease(Disease testedDisease) {
		this.testedDisease = testedDisease;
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


	public String getTestedDiseaseVariantString() {
		return testedDiseaseVariantString;
	}

	public void setTestedDiseaseVariantString(String testedDiseaseVariantString) {
		this.testedDiseaseVariantString = testedDiseaseVariantString;
	}

	@Transient
	public DiseaseVariant getTestedDiseaseVariant() {
		if (StringUtils.isBlank(testedDiseaseVariantString)) {
			return null;
		} else {
			return DatabaseHelper.getCustomizableEnumValueDao().getEnumValue(CustomizableEnumType.DISEASE_VARIANT, testedDiseaseVariantString);
		}
	}

	public void setTestedDiseaseVariant(DiseaseVariant testedDiseaseVariant) {
		this.testedDiseaseVariant = testedDiseaseVariant;
		if (testedDiseaseVariant == null) {
			testedDiseaseVariantString = null;
		} else {
			testedDiseaseVariantString = testedDiseaseVariant.getValue();
		}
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

	public String getTestedPathogenString() {
		return testedPathogenString;
	}

	public void setTestedPathogenString(String testedPathogenString) {
		this.testedPathogenString = testedPathogenString;
	}

	@Transient
	public Pathogen getTestedPathogen() {
		if (StringUtils.isBlank(testedPathogenString)) {
			return null;
		} else {
			return DatabaseHelper.getCustomizableEnumValueDao().getEnumValue(CustomizableEnumType.PATHOGEN, testedPathogenString);
		}
	}

	public void setTestedPathogen(Pathogen testedPathogen) {
		this.testedPathogen = testedPathogen;
		if (testedPathogen == null) {
			testedPathogenString = null;
		} else {
			testedPathogenString = testedPathogen.getValue();
		}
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

	public String getVirusDetectionGenotype() {
		return virusDetectionGenotype;
	}

	public void setVirusDetectionGenotype(String virusDetectionGenotype) {
		this.virusDetectionGenotype = virusDetectionGenotype;
	}

	public void setTypingId(String typingId) {
		this.typingId = typingId;
	}

	public PathogenTestResultType getTestResult() {
		return testResult;
	}

	public Boolean getTestResultVerified() {
		return testResultVerified;
	}

	public void setTestResultVerified(Boolean testResultVerified) {
		this.testResultVerified = testResultVerified;
	}

	public String getTestResultText() {
		return testResultText;
	}

	public void setTestResultText(String testResultText) {
		this.testResultText = testResultText;
	}

	public Facility getLab() {
		return lab;
	}

	public void setLab(Facility lab) {
		this.lab = lab;
	}

	public void setTestResult(PathogenTestResultType testResult) {
		this.testResult = testResult;
	}

	public User getLabUser() {
		return labUser;
	}

	public void setLabUser(User labUser) {
		this.labUser = labUser;
	}

	public Date getTestDateTime() {
		return testDateTime;
	}

	public void setTestDateTime(Date testDateTime) {
		this.testDateTime = testDateTime;
	}

	public String getLabDetails() {
		return labDetails;
	}

	public void setLabDetails(String labDetails) {
		this.labDetails = labDetails;
	}

	public String getLabLocation() {
		return labLocation;
	}

	public void setLabLocation(String labLocation) {
		this.labLocation = labLocation;
	}

	public boolean isFourFoldIncreaseAntibodyTiter() {
		return fourFoldIncreaseAntibodyTiter;
	}

	public void setFourFoldIncreaseAntibodyTiter(boolean fourFoldIncreaseAntibodyTiter) {
		this.fourFoldIncreaseAntibodyTiter = fourFoldIncreaseAntibodyTiter;
	}

	public String getTestTypeText() {
		return testTypeText;
	}

	public void setTestTypeText(String testTypeText) {
		this.testTypeText = testTypeText;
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
	

	public Date getDateSurveillanceSentResultsToDistrict() {
		return dateSurveillanceSentResultsToDistrict;
	}

	public void setDateSurveillanceSentResultsToDistrict(Date dateSurveillanceSentResultsToDistrict) {
		this.dateSurveillanceSentResultsToDistrict = dateSurveillanceSentResultsToDistrict;
	}

	public Date getDateDistrictReceivedLabResults() {
		return dateDistrictReceivedLabResults;
	}

	public void setDateDistrictReceivedLabResults(Date dateDistrictReceivedLabResults) {
		this.dateDistrictReceivedLabResults = dateDistrictReceivedLabResults;
	}

	public Date getLaboratoryDateResultsSentDSD() {
		return laboratoryDateResultsSentDSD;
	}

	public void setLaboratoryDateResultsSentDSD(Date laboratoryDateResultsSentDSD) {
		this.laboratoryDateResultsSentDSD = laboratoryDateResultsSentDSD;
	}

	public FinalClassification getFinalClassification() {
		return finalClassification;
	}

	public void setFinalClassification(FinalClassification finalClassification) {
		this.finalClassification = finalClassification;
	}

	@Transient
	public Set<PathogenTestType> getSampleTests() {
		if(sampleTests == null){
			if (StringUtils.isEmpty(sampleTestsString)) {
				sampleTests = new HashSet<>();
			}else{
				sampleTests = Arrays.stream(sampleTestsString.split(",")).map(PathogenTestType::valueOf).collect(Collectors.toSet());
			}
		}
		return sampleTests;
	}

	public void setSampleTests(Set<PathogenTestType> sampleTests) {
		this.sampleTests = sampleTests;

		if(this.sampleTests == null){
			return;
		}
		StringBuilder sb = new StringBuilder();
		sampleTests.stream().forEach(t -> {
			sb.append(t.name());
			sb.append(",");
		});
		if (sb.length() > 0) {
			sb.substring(0, sb.lastIndexOf(","));
		}
		sampleTestsString = sb.toString();

	}

	public String getSampleTestsString() {
		return sampleTestsString;
	}

	public void setSampleTestsString(String sampleTestsString) {
		this.sampleTestsString = sampleTestsString;
		sampleTests = null;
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
	public LabType getLaboratoryType() {
		return laboratoryType;
	}

	public void setLaboratoryType(LabType laboratoryType) {
		this.laboratoryType = laboratoryType;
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
	public Date getLaboratoryDatePcrPerformed() {
		return laboratoryDatePcrPerformed;
	}

	public void setLaboratoryDatePcrPerformed(Date laboratoryDatePcrPerformed) {
		this.laboratoryDatePcrPerformed = laboratoryDatePcrPerformed;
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
	public String getLaboratoryObservations() {
		return laboratoryObservations;
	}

	public void setLaboratoryObservations(String laboratoryObservations) {
		this.laboratoryObservations = laboratoryObservations;
	}

	public String getLaboratoryFinalResults() {
		return laboratoryFinalResults;
	}

	public void setLaboratoryFinalResults(String laboratoryFinalResults) {
		this.laboratoryFinalResults = laboratoryFinalResults;
	}

	public CaseClassification getLaboratoryFinalClassification() {
		return laboratoryFinalClassification;
	}

	public void setLaboratoryFinalClassification(CaseClassification laboratoryFinalClassification) {
		this.laboratoryFinalClassification = laboratoryFinalClassification;
	}

	public Date getDateSampleSentRegLab() {
		return dateSampleSentRegLab;
	}

	public void setDateSampleSentRegLab(Date dateSampleSentRegLab) {
		this.dateSampleSentRegLab = dateSampleSentRegLab;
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

	@Override
	public String getI18nPrefix() {
		return I18N_PREFIX;
	}

	@Override
	public String buildCaption() {
		return super.buildCaption() + DateFormatHelper.formatLocalDate(getTestDateTime());
	}


}
