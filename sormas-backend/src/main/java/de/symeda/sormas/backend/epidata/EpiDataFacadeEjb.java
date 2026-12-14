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
package de.symeda.sormas.backend.epidata;

import static java.util.Objects.isNull;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;

import javax.ejb.EJB;
import javax.ejb.LocalBean;
import javax.ejb.Stateless;

import de.symeda.sormas.api.Disease;
import de.symeda.sormas.api.activityascase.ActivityAsCaseDto;
import de.symeda.sormas.api.epidata.*;
import de.symeda.sormas.api.common.DeletionDetails;
import de.symeda.sormas.api.customizablefield.CustomizableFieldContext;
import de.symeda.sormas.api.customizablefield.CustomizableFieldVisibilityContext;
import de.symeda.sormas.api.epidata.EpiDataDto;
import de.symeda.sormas.api.epidata.EpiDataFacade;
import de.symeda.sormas.api.exposure.ExposureDto;
import de.symeda.sormas.api.utils.DataHelper;
import de.symeda.sormas.backend.FacadeHelper;
import de.symeda.sormas.backend.activityascase.ActivityAsCase;
import de.symeda.sormas.backend.activityascase.ActivityAsCaseService;
import de.symeda.sormas.backend.contact.ContactFacadeEjb;
import de.symeda.sormas.backend.contact.ContactService;
import de.symeda.sormas.backend.containmentmeasure.ContainmentMeasure;
import de.symeda.sormas.backend.containmentmeasure.ContainmentMeasureService;
import de.symeda.sormas.backend.contaminationsource.ContaminationSource;
import de.symeda.sormas.backend.contaminationsource.ContaminationSourceService;
import de.symeda.sormas.backend.customizablefield.CustomizableFieldValueService;
import de.symeda.sormas.backend.exposure.Exposure;
import de.symeda.sormas.backend.exposure.ExposureService;
import de.symeda.sormas.backend.infrastructure.community.CommunityFacadeEjb;
import de.symeda.sormas.backend.infrastructure.community.CommunityService;
import de.symeda.sormas.backend.infrastructure.district.DistrictFacadeEjb;
import de.symeda.sormas.backend.infrastructure.district.DistrictService;
import de.symeda.sormas.backend.infrastructure.region.RegionFacadeEjb;
import de.symeda.sormas.backend.infrastructure.region.RegionService;
import de.symeda.sormas.backend.infrastructure.country.CountryFacadeEjb;
import de.symeda.sormas.backend.infrastructure.country.CountryService;
import de.symeda.sormas.backend.location.LocationFacadeEjb;
import de.symeda.sormas.backend.location.LocationFacadeEjb.LocationFacadeEjbLocal;
import de.symeda.sormas.backend.persontravelhistory.PersonTravelHistory;
import de.symeda.sormas.backend.persontravelhistory.PersonTravelHistoryService;
import de.symeda.sormas.backend.user.UserFacadeEjb;
import de.symeda.sormas.backend.user.UserService;
import de.symeda.sormas.backend.util.DtoHelper;

@Stateless(name = "EpiDataFacade")
public class EpiDataFacadeEjb implements EpiDataFacade {

	@EJB
	private ExposureService exposureService;
	@EJB
	private ActivityAsCaseService activityAsCaseService;
	@EJB
	private LocationFacadeEjbLocal locationFacade;
	@EJB
	private ContactService contactService;
	@EJB
	private UserService userService;
	@EJB
	private RegionService regionService;
	@EJB
	private DistrictService districtService;
	@EJB
	private CommunityService communityService;
	@EJB
	private PersonTravelHistoryService personTravelHistoryService;
	@EJB
	private ContaminationSourceService contaminationSourceService;
	@EJB
	private ContainmentMeasureService containmentMeasureService;


	@EJB
	private EpiDataService service;




	@EJB
	private CountryService countryService;
	@EJB
	private CustomizableFieldValueService customizableFieldValueService;

	public void softDeleteCustomizableFieldValues(EpiData epiData, DeletionDetails deletionDetails) {
		if (epiData == null || epiData.getUuid() == null) {
			return;
		}
		customizableFieldValueService.softDeleteValuesForEntity(epiData.getUuid(), CustomizableFieldContext.EPIDATA, deletionDetails);
		for (Exposure exposure : epiData.getExposures()) {
			customizableFieldValueService.softDeleteValuesForEntity(exposure.getUuid(), CustomizableFieldContext.EXPOSURE, deletionDetails);
		}
	}

	public void ensureDefaultCustomizableFieldValues(EpiData epiData, EpiDataDto existingEpiData, Disease disease) {
		if (epiData == null || epiData.getUuid() == null) {
			return;
		}

		// Build visibility context from the provided disease
		CustomizableFieldVisibilityContext visibilityContext = disease != null ? new CustomizableFieldVisibilityContext().withDisease(disease) : null;

		if (existingEpiData == null || existingEpiData.getUuid() == null) {
			customizableFieldValueService.ensureDefaultValuesForEntity(epiData.getUuid(), CustomizableFieldContext.EPIDATA, visibilityContext);
		}

		HashSet<String> existingExposureUuids = new HashSet<>();
		if (existingEpiData != null && existingEpiData.getExposures() != null) {
			for (ExposureDto existingExposure : existingEpiData.getExposures()) {
				if (existingExposure.getUuid() != null) {
					existingExposureUuids.add(existingExposure.getUuid());
				}
			}
		}

		for (Exposure exposure : epiData.getExposures()) {
			if (exposure.getUuid() != null && !existingExposureUuids.contains(exposure.getUuid())) {
				// Exposure inherits disease from parent EpiData's disease
				customizableFieldValueService.ensureDefaultValuesForEntity(exposure.getUuid(), CustomizableFieldContext.EXPOSURE, visibilityContext);
			}
		}
	}

	public EpiData fillOrBuildEntity(EpiDataDto source, EpiData target, boolean checkChangeDate) {
		if (source == null) {
			return null;
		}

		target = DtoHelper.fillOrBuildEntity(source, target, EpiData::new, checkChangeDate);

		target.setExposureDetailsKnown(source.getExposureDetailsKnown());
		target.setActivityAsCaseDetailsKnown(source.getActivityAsCaseDetailsKnown());
		target.setRecentTravelOutbreak(source.getRecentTravelOutbreak());
		target.setContactSimilarOutbreak(source.getContactSimilarOutbreak());
		target.setContactSickAnimals(source.getContactSickAnimals());
		target.setContactWithSourceCaseKnown(source.getContactWithSourceCaseKnown());
		target.setHighTransmissionRiskArea(source.getHighTransmissionRiskArea());
		target.setLargeOutbreaksArea(source.getLargeOutbreaksArea());
		target.setAreaInfectedAnimals(source.getAreaInfectedAnimals());
		target.setDisease(source.getDisease());
		target.setPreviouslyVaccinatedAgainstInfluenza(source.getPreviouslyVaccinatedAgainstInfluenza());
		target.setYearOfVaccination(source.getYearOfVaccination());
		target.setPlacesVisitedPastSevenDays(source.getPlacesVisitedPastSevenDays());
		target.setVistedPlacesConfirmedPandemic(source.getVistedPlacesConfirmedPandemic());
		target.setRiskFactorsSevereDisease(source.getRiskFactorsSevereDisease());
		target.setOtherSpecify(source.getOtherSpecify());
		target.setIntlTravel(source.getIntlTravel());
		target.setSpecifyCountries(source.getSpecifyCountries());
		target.setDateOfDeparture(source.getDateOfDeparture());
		target.setDateOfArrival(source.getDateOfArrival());
		target.setDomesticTravel(source.getDomesticTravel());
		target.setSpecifyLocation(source.getSpecifyLocation());
		target.setDateOfDeparture2(source.getDateOfDeparture2());
		target.setDateOfArrival2(source.getDateOfArrival2());
		target.setContactIllPerson(source.getContactIllPerson());
		target.setContactDate(source.getContactDate());
		target.setSpecifyIllness(source.getSpecifyIllness());

		target.setNameOfVaccine(source.getNameOfVaccine());
		target.setPreviouslyVaccinatedAgainstCovid(source.getPreviouslyVaccinatedAgainstCovid());
		target.setYearOfVaccinationCovid(source.getYearOfVaccinationCovid());
		target.setNameOfVaccineCovid(source.getNameOfVaccineCovid());
		target.setIfYesSpecifySick(source.getIfYesSpecifySick());
		target.setContactDeadAnimals(source.getContactDeadAnimals());
		target.setIfYesSpecifyDead(source.getIfYesSpecifyDead());
		target.setPatientTravelDuringIllness(source.getPatientTravelDuringIllness());
		target.setComm1(source.getComm1());
		target.setHealthCenter1(source.getHealthCenter1());
		target.setCountry1(source.getCountry1());
		target.setComm2(source.getComm2());
		target.setHealthCenter2(source.getHealthCenter2());
		target.setCountry2(source.getCountry2());
		target.setWasPatientHospitalized(source.getWasPatientHospitalized());
		target.setIfYesWhere(source.getIfYesWhere());
		target.setHospitalizedDate1(source.getHospitalizedDate1());
		target.setHospitalizedDate2(source.getHospitalizedDate2());
		target.setDidPatientConsultHealer(source.getDidPatientConsultHealer());
		target.setIfYesNameHealer(source.getIfYesNameHealer());
		target.setCommunity(source.getCommunity());
		target.setCountry(source.getCountry());
		target.setWhenWhereContactTakePlace(source.getWhenWhereContactTakePlace());
		target.setDateOfContact(source.getDateOfContact());
		target.setPatientReceiveTraditionalMedicine(source.getPatientReceiveTraditionalMedicine());
		target.setIfYesExplain(source.getIfYesExplain());
		target.setPatientAttendFuneralCeremonies(source.getPatientAttendFuneralCeremonies());
		target.setPatientTravelAnytimePeriodBeforeIll(source.getPatientTravelAnytimePeriodBeforeIll());
		target.setIfTravelYesWhere(source.getIfTravelYesWhere());
		target.setIfYesStartDate(source.getIfYesStartDate());
		target.setIfYesEndDate(source.getIfYesEndDate());
		target.setPatientContactKnownSuspect(source.getPatientContactKnownSuspect());
		target.setSuspectName(source.getSuspectName());
		target.setIdCase(source.getIdCase());
		target.setDuringContactSuspectCase(source.getDuringContactSuspectCase());
		target.setDateOfDeath(source.getDateOfDeath());
		target.setDateOfLastContactWithSuspectCase(source.getDateOfLastContactWithSuspectCase());
		target.setIfYesWildAnimalLocation(source.getIfYesWildAnimalLocation());
		target.setIfYesWildAnimalDate(source.getIfYesWildAnimalDate());
		target.setSuspectLastName(source.getSuspectLastName());





		List<Exposure> exposures = new ArrayList<>();
		for (ExposureDto exposureDto : source.getExposures()) {
			Exposure exposure = exposureService.getByUuid(exposureDto.getUuid());
			exposure = fillOrBuildExposureEntity(exposureDto, exposure, checkChangeDate);
			exposure.setEpiData(target);
			exposures.add(exposure);
		}
		if (!DataHelper.equalContains(target.getExposures(), exposures)) {
			// note: DataHelper.equal does not work here, because target.getAddresses may be a PersistentBag when using lazy loading
			target.setChangeDateOfEmbeddedLists(new Date());
		}
		target.getExposures().clear();
		target.getExposures().addAll(exposures);

		List<ActivityAsCase> activitiesAsCase = new ArrayList<>();
		for (ActivityAsCaseDto activityAsCaseDto : source.getActivitiesAsCase()) {
			ActivityAsCase activityAsCase = activityAsCaseService.getByUuid(activityAsCaseDto.getUuid());
			activityAsCase = fillOrBuildActivityAsCaseEntity(activityAsCaseDto, activityAsCase, checkChangeDate);
			activityAsCase.setEpiData(target);
			activitiesAsCase.add(activityAsCase);
		}
		if (!DataHelper.equalContains(target.getActivitiesAsCase(), activitiesAsCase)) {
			// note: DataHelper.equal does not work here, because target.getAddresses may be a PersistentBag when using lazy loading
			target.setChangeDateOfEmbeddedLists(new Date());
		}
		target.getActivitiesAsCase().clear();
		target.getActivitiesAsCase().addAll(activitiesAsCase);
		target.setChildComeInContactWithSymptoms(source.getChildComeInContactWithSymptoms());
		target.setHistoryOfTravelOutsideTheVillageTownDistrict(source.getHistoryOfTravelOutsideTheVillageTownDistrict());
		target.setHistoryOfTravelOutsideTheVillageTownDistrictDetails(source.getHistoryOfTravelOutsideTheVillageTownDistrictDetails());
		target.setHistoryOfTravelRegion(regionService.getByReferenceDto(source.getHistoryOfTravelRegion()));
		target.setHistoryOfTravelDistrict(districtService.getByReferenceDto(source.getHistoryOfTravelDistrict()));
		target.setHistoryOfTravelSubDistrict(communityService.getByReferenceDto(source.getHistoryOfTravelSubDistrict()));
		target.setHistoryOfTravelVillage(source.getHistoryOfTravelVillage());

		List<PersonTravelHistory> personTravelHistories = new ArrayList<>();
		if (target.getId() != null) {
			for (PersonTravelHistoryDto personTravelHistoryDto : source.getPersonTravelHistories()) {
				PersonTravelHistory personTravelHistory = personTravelHistoryService.getByUuid(personTravelHistoryDto.getUuid());
				personTravelHistory = fillOrBuildPersonTravelHistoryEntity(personTravelHistoryDto, personTravelHistory, checkChangeDate);
				personTravelHistory.setEpiData(target);
				personTravelHistories.add(personTravelHistory);
			}
		}
		if (!DataHelper.equalContains(target.getPersonTravelHistories(), personTravelHistories)) {
			// note: DataHelper.equal does not work here, because target.getAddresses may be a PersistentBag when using lazy loading
			target.setChangeDateOfEmbeddedLists(new Date());
		}
		target.getPersonTravelHistories().clear();
		target.getPersonTravelHistories().addAll(personTravelHistories);

		List<ContaminationSource> contaminationSources = new ArrayList<>();
		if (target.getId() != null) {
			for (ContaminationSourceDto contaminationSourceDto : source.getContaminationSources()) {
				ContaminationSource contaminationSource = contaminationSourceService.getByUuid(contaminationSourceDto.getUuid());
				contaminationSource = fillOrBuildContaminationSourceEntity(contaminationSourceDto, contaminationSource, checkChangeDate);
				contaminationSource.setEpiData(target);
				contaminationSources.add(contaminationSource);
			}
		}
		if (!DataHelper.equalContains(target.getContaminationSources(), contaminationSources)) {
			// note: DataHelper.equal does not work here, because target.getAddresses may be a PersistentBag when using lazy loading
			target.setChangeDateOfEmbeddedLists(new Date());
		}

		target.getContaminationSources().clear();
		target.getContaminationSources().addAll(contaminationSources);

		List<ContainmentMeasure> containmentMeasures = new ArrayList<>();
		if (target.getId() != null) {
			for (ContainmentMeasureDto containmentMeasureDto : source.getContainmentMeasures()) {
				ContainmentMeasure containmentMeasure = containmentMeasureService.getByUuid(containmentMeasureDto.getUuid());
				containmentMeasure = fillOrBuildContainmentMeasureEntity(containmentMeasureDto, containmentMeasure, checkChangeDate);
				containmentMeasure.setEpiData(target);
				containmentMeasures.add(containmentMeasure);
			}
		}
		if (!DataHelper.equalContains(target.getContainmentMeasures(), containmentMeasures)) {
			// note: DataHelper.equal does not work here, because target.getAddresses may be a PersistentBag when using lazy loading
			target.setChangeDateOfEmbeddedLists(new Date());
		}
		target.getContainmentMeasures().clear();
		target.getContainmentMeasures().addAll(containmentMeasures);


		target.setPatientTravelledTwoWeeksPrior(source.getPatientTravelledTwoWeeksPrior());
		target.setPatientTravelledInCountryOne(source.getPatientTravelledInCountryOne());
		target.setPatientTravelledInCountryTwo(source.getPatientTravelledInCountryTwo());
		target.setPatientTravelledInCountryThree(source.getPatientTravelledInCountryThree());
		target.setPatientTravelledInCountryFour(source.getPatientTravelledInCountryFour());
		target.setPatientTravelledInternationalOne(source.getPatientTravelledInternationalOne());
		target.setPatientTravelledInternationalTwo(source.getPatientTravelledInternationalTwo());
		target.setPatientTravelledInternationalThree(source.getPatientTravelledInternationalThree());
		target.setPatientTravelledInternationalFour(source.getPatientTravelledInternationalFour());
		target.setPatientVisitedHealthCareFacility(source.getPatientVisitedHealthCareFacility());
		target.setPatientCloseContactWithARI(source.getPatientCloseContactWithARI());
		target.setPatientCloseContactWithARIContactSettings(source.getPatientCloseContactWithARIContactSettings());
		target.setPatientContactWithConfirmedCase(source.getPatientContactWithConfirmedCase());
		target.setPatientContactWithConfirmedCaseExposureLocations(source.getPatientContactWithConfirmedCaseExposureLocations());
		target.setPatientContactWithConfirmedCaseExposureLocationCityCountry(source.getPatientContactWithConfirmedCaseExposureLocationCityCountry());
		target.setExposedToRiskFactor(source.getExposedToRiskFactor());
		target.setWaterUsedByPatientAfterExposure(source.getWaterUsedByPatientAfterExposure());
		target.setReceivedHealthEducation(source.getReceivedHealthEducation());
		target.setPatientEnteredWaterSource(source.getPatientEnteredWaterSource());
		target.setPlaceManaged(source.getPlaceManaged());
		target.setWaterUsedForDrinking(source.getWaterUsedForDrinking());
		target.setWaterUsedNotForDrinking(source.getWaterUsedNotForDrinking());
		target.setFoodItems(source.getFoodItems());
		target.setClusterType(source.getClusterType());
		target.setCaseImportedStatus(source.getCaseImportedStatus());
		target.setClusterTypeText(source.getClusterTypeText());
		target.setClusterRelated(source.isClusterRelated());
		target.setModeOfTransmission(source.getModeOfTransmission());
		target.setModeOfTransmissionType(source.getModeOfTransmissionType());
		target.setInfectionSource(source.getInfectionSource());
		target.setInfectionSourceText(source.getInfectionSourceText());
		target.setImportedCountry(countryService.getByReferenceDto(source.getImportedCountry()));
		target.setImportedCase(source.getImportedCase());
		target.setOtherDetails(source.getOtherDetails());
		target.setAirportWorker(source.getAirportWorker());
		target.setHealthcareProfessional(source.getHealthcareProfessional());
		target.setPlaceOfInfection(source.getPlaceOfInfection());
		target.setResidenceAtOnset(source.getResidenceAtOnset());

		return target;
	}


	public Exposure fillOrBuildExposureEntity(ExposureDto source, Exposure target, boolean checkChangeDate) {
		boolean targetWasNull = isNull(target);
		if (source == null) {
			return null;
		}

		target = DtoHelper.fillOrBuildEntity(source, target, Exposure::new, checkChangeDate);

		if (targetWasNull) {
			FacadeHelper.setUuidIfDtoExists(target.getLocation(), source.getLocation());
		}

		target.setAnimalCondition(source.getAnimalCondition());
		target.setTypeOfAnimal(source.getTypeOfAnimal());
		target.setTypeOfAnimalDetails(source.getTypeOfAnimalDetails());
		target.setTypeOfChildcareFacility(source.getTypeOfChildcareFacility());
		target.setChildcareFacilityDetails(source.getChildcareFacilityDetails());
		target.setAnimalContactType(source.getAnimalContactType());
		target.setAnimalContactTypeDetails(source.getAnimalContactTypeDetails());
		target.setAnimalMarket(source.getAnimalMarket());
		target.setAnimalVaccinated(source.getAnimalVaccinated());
		target.setContactToBodyFluids(source.getContactToBodyFluids());
		target.setContactToCase(contactService.getByReferenceDto(source.getContactToCase()));
		target.setDeceasedPersonIll(source.getDeceasedPersonIll());
		target.setDeceasedPersonName(source.getDeceasedPersonName());
		target.setDeceasedPersonRelation(source.getDeceasedPersonRelation());
		target.setDescription(source.getDescription());
		target.setEatingRawAnimalProducts(source.getEatingRawAnimalProducts());
		target.setEndDate(source.getEndDate());
		target.setExposureType(source.getExposureType());
		target.setExposureTypeDetails(source.getExposureTypeDetails());
		target.setGatheringDetails(source.getGatheringDetails());
		target.setGatheringType(source.getGatheringType());
		target.setHabitationDetails(source.getHabitationDetails());
		target.setHabitationType(source.getHabitationType());
		target.setHandlingAnimals(source.getHandlingAnimals());
		target.setHandlingSamples(source.getHandlingSamples());
		target.setIndoors(source.getIndoors());
		target.setLocation(locationFacade.fillOrBuildEntity(source.getLocation(), target.getLocation(), checkChangeDate));
		target.setLongFaceToFaceContact(source.getLongFaceToFaceContact());
		target.setOtherProtectiveMeasures(source.getOtherProtectiveMeasures());
		target.setProtectiveMeasuresDetails(source.getProtectiveMeasuresDetails());
		target.setOutdoors(source.getOutdoors());
		target.setPercutaneous(source.getPercutaneous());
		target.setPhysicalContactDuringPreparation(source.getPhysicalContactDuringPreparation());
		target.setPhysicalContactWithBody(source.getPhysicalContactWithBody());
		target.setReportingUser(userService.getByReferenceDto(source.getReportingUser()));
		target.setProbableInfectionEnvironment(source.isProbableInfectionEnvironment());
		target.setShortDistance(source.getShortDistance());
		target.setStartDate(source.getStartDate());
		target.setWearingMask(source.getWearingMask());
		target.setWearingPpe(source.getWearingPpe());
		target.setTypeOfPlace(source.getTypeOfPlace());
		target.setTypeOfPlaceDetails(source.getTypeOfPlaceDetails());
		target.setMeansOfTransport(source.getMeansOfTransport());
		target.setMeansOfTransportDetails(source.getMeansOfTransportDetails());
		target.setConnectionNumber(source.getConnectionNumber());
		target.setSeatNumber(source.getSeatNumber());
		target.setWorkEnvironment(source.getWorkEnvironment());
		target.setBodyOfWater(source.getBodyOfWater());
		target.setWaterSource(source.getWaterSource());
		target.setWaterSourceDetails(source.getWaterSourceDetails());
		target.setProphylaxis(source.getProphylaxis());
		target.setProphylaxisDate(source.getProphylaxisDate());
		target.setRiskArea(source.getRiskArea());
		target.setExposureRole(source.getExposureRole());
		target.setLargeAttendanceNumber(source.getLargeAttendanceNumber());
		target.setTravelAccommodation(source.getTravelAccommodation());
		target.setTravelAccommodationType(source.getTravelAccommodationType());
		target.setSwimmingLocation(source.getSwimmingLocation());
		target.setSwimmingLocationType(source.getSwimmingLocationType());

		target.setAnimalLocation(source.getAnimalLocation());
		target.setAnimalLocationText(source.getAnimalLocationText());
		target.setDomesticSwimming(source.getDomesticSwimming());
		target.setInternationalSwimming(source.getInternationalSwimming());
		target.setSexualExposureText(source.getSexualExposureText());

		target.setRawFoodContact(source.getRawFoodContact());
		target.setRawFoodContactText(source.getRawFoodContactText());
		target.setSymptomaticIndividualText(source.getSymptomaticIndividualText());

		target.setExposureCategory(source.getExposureCategory());
		target.setExposureSetting(source.getExposureSetting());
		target.setExposureSettingDetails(source.getExposureSettingDetails());
		target.setExposureSubSettingDetails(source.getExposureSubSettingDetails());
		target.setContactFactorDetails(source.getContactFactorDetails());
		target.setProtectiveMeasureDetails(source.getProtectiveMeasureDetails());
		target.setExposureComment(source.getExposureComment());
		target.setConditionOfAnimal(source.getConditionOfAnimal());
		target.setAnimalCategory(source.getAnimalCategory());
		target.setAnimalCategoryDetails(source.getAnimalCategoryDetails());
		target.setFomiteTransmissionLocation(source.getFomiteTransmissionLocation());

		target.setSubSettings(source.getSubSettings() != null ? source.getSubSettings() : new HashSet<>());
		target.setContactFactors(source.getContactFactors() != null ? source.getContactFactors() : new HashSet<>());
		target.setProtectiveMeasures(source.getProtectiveMeasures() != null ? source.getProtectiveMeasures() : new HashSet<>());
		target.setProphylaxisAdherence(source.getProphylaxisAdherence());
		target.setProphylaxisAdherenceDetails(source.getProphylaxisAdherenceDetails());
		target.setTravelPurpose(source.getTravelPurpose());
		target.setTravelPurposeDetails(source.getTravelPurposeDetails());
		target.setShoppingForFoodDetails(source.getShoppingForFoodDetails());
		target.setSexualContact(source.getSexualContact());
		return target;
	}

	public ActivityAsCase fillOrBuildActivityAsCaseEntity(ActivityAsCaseDto source, ActivityAsCase target, boolean checkChangeDate) {
		boolean targetWasNull = isNull(target);
		if (source == null) {
			return null;
		}

		target = DtoHelper.fillOrBuildEntity(source, target, ActivityAsCase::new, checkChangeDate);

		if (targetWasNull) {
			FacadeHelper.setUuidIfDtoExists(target.getLocation(), source.getLocation());
		}

		target.setReportingUser(userService.getByReferenceDto(source.getReportingUser()));
		target.setStartDate(source.getStartDate());
		target.setEndDate(source.getEndDate());
		target.setDescription(source.getDescription());
		target.setActivityAsCaseType(source.getActivityAsCaseType());
		target.setActivityAsCaseTypeDetails(source.getActivityAsCaseTypeDetails());
		target.setLocation(locationFacade.fillOrBuildEntity(source.getLocation(), target.getLocation(), checkChangeDate));
		target.setRole(source.getRole());

		target.setTypeOfPlace(source.getTypeOfPlace());
		target.setTypeOfPlaceDetails(source.getTypeOfPlaceDetails());
		target.setMeansOfTransport(source.getMeansOfTransport());
		target.setMeansOfTransportDetails(source.getMeansOfTransportDetails());
		target.setConnectionNumber(source.getConnectionNumber());
		target.setSeatNumber(source.getSeatNumber());
		target.setWorkEnvironment(source.getWorkEnvironment());

		target.setGatheringType(source.getGatheringType());
		target.setGatheringDetails(source.getGatheringDetails());
		target.setHabitationType(source.getHabitationType());
		target.setHabitationDetails(source.getHabitationDetails());

		return target;
	}

	//fillOrBuildPersonTravelHistoryEntity
	public PersonTravelHistory fillOrBuildPersonTravelHistoryEntity(PersonTravelHistoryDto source, PersonTravelHistory target, boolean checkChangeDate) {
		if (source == null) {
			return null;
		}

		target = DtoHelper.fillOrBuildEntity(source, target, PersonTravelHistory::new, checkChangeDate);

		target.setTravelPeriodType(source.getTravelPeriodType());
		target.setDateFrom(source.getDateFrom());
		target.setDateTo(source.getDateTo());
		target.setVillage(source.getVillage());
		target.setSubDistrict(communityService.getByReferenceDto(source.getSubDistrict()));
		target.setDistrict(districtService.getByReferenceDto(source.getDistrict()));
		target.setRegion(regionService.getByReferenceDto(source.getRegion()));

		return target;
	}

	public ContaminationSource fillOrBuildContaminationSourceEntity(ContaminationSourceDto source, ContaminationSource target, boolean checkChangeDate) {
		if (source == null) {
			return null;
		}

		target = DtoHelper.fillOrBuildEntity(source, target, ContaminationSource::new, checkChangeDate);

		target.setContaminationType(source.getContaminationType());
		target.setName(source.getName());
		target.setLongitude(source.getLongitude());
		target.setLatitude(source.getLatitude());
		target.setType(source.getType());
		target.setSource(source.getSource());
		target.setTreatedWithAbate(source.getTreatedWithAbate());
		target.setAbateTreatmentDate(source.getAbateTreatmentDate());

		return target;
	}

	public ContainmentMeasure fillOrBuildContainmentMeasureEntity(ContainmentMeasureDto source, ContainmentMeasure target, boolean checkChangeDate) {
		if (source == null) {
			return null;
		}

		target = DtoHelper.fillOrBuildEntity(source, target, ContainmentMeasure::new, checkChangeDate);

		target.setLocationOfWorm(source.getLocationOfWorm());
		target.setDateWormDetectedEmergence(source.getDateWormDetectedEmergence());
		target.setDateWormDetectBySupervisor(source.getDateWormDetectBySupervisor());
		target.setDateConfirmed(source.getDateConfirmed());
		target.setDateOfGuineaWormExpelled(source.getDateOfGuineaWormExpelled());
		target.setRegularBandaging(source.getRegularBandaging());
		target.setCompletelyExtracted(source.getCompletelyExtracted());

		return target;
	}


	public static EpiDataDto toDto(EpiData epiData) {

		if (epiData == null) {
			return null;
		}

		EpiDataDto target = new EpiDataDto();
		EpiData source = epiData;

		DtoHelper.fillDto(target, source);

		target.setExposureDetailsKnown(source.getExposureDetailsKnown());
		target.setActivityAsCaseDetailsKnown(source.getActivityAsCaseDetailsKnown());
		target.setRecentTravelOutbreak(source.getRecentTravelOutbreak());
		target.setContactSimilarOutbreak(source.getContactSimilarOutbreak());
		target.setContactSickAnimals(source.getContactSickAnimals());
		target.setContactWithSourceCaseKnown(source.getContactWithSourceCaseKnown());
		target.setHighTransmissionRiskArea(source.getHighTransmissionRiskArea());
		target.setLargeOutbreaksArea(source.getLargeOutbreaksArea());
		target.setAreaInfectedAnimals(source.getAreaInfectedAnimals());
		target.setDisease(source.getDisease());
		target.setPreviouslyVaccinatedAgainstInfluenza(source.getPreviouslyVaccinatedAgainstInfluenza());
		target.setYearOfVaccination(source.getYearOfVaccination());
		target.setPlacesVisitedPastSevenDays(source.getPlacesVisitedPastSevenDays());
		target.setVistedPlacesConfirmedPandemic(source.getVistedPlacesConfirmedPandemic());
		target.setRiskFactorsSevereDisease(source.getRiskFactorsSevereDisease());
		target.setOtherSpecify(source.getOtherSpecify());
		target.setIntlTravel(source.getIntlTravel());
		target.setSpecifyCountries(source.getSpecifyCountries());
		target.setDateOfDeparture(source.getDateOfDeparture());
		target.setDateOfArrival(source.getDateOfArrival());
		target.setDomesticTravel(source.getDomesticTravel());
		target.setSpecifyLocation(source.getSpecifyLocation());
		target.setDateOfDeparture2(source.getDateOfDeparture2());
		target.setDateOfArrival2(source.getDateOfArrival2());
		target.setContactIllPerson(source.getContactIllPerson());
		target.setContactDate(source.getContactDate());
		target.setSpecifyIllness(source.getSpecifyIllness());


		target.setNameOfVaccine(source.getNameOfVaccine());
		target.setPreviouslyVaccinatedAgainstCovid(source.getPreviouslyVaccinatedAgainstCovid());
		target.setYearOfVaccinationCovid(source.getYearOfVaccinationCovid());
		target.setNameOfVaccineCovid(source.getNameOfVaccineCovid());
		target.setIfYesSpecifySick(source.getIfYesSpecifySick());
		target.setContactDeadAnimals(source.getContactDeadAnimals());
		target.setIfYesSpecifyDead(source.getIfYesSpecifyDead());
		target.setPatientTravelDuringIllness(source.getPatientTravelDuringIllness());
		target.setComm1(source.getComm1());
		target.setHealthCenter1(source.getHealthCenter1());
		target.setCountry1(source.getCountry1());
		target.setComm2(source.getComm2());
		target.setHealthCenter2(source.getHealthCenter2());
		target.setCountry2(source.getCountry2());
		target.setWasPatientHospitalized(source.getWasPatientHospitalized());
		target.setIfYesWhere(source.getIfYesWhere());
		target.setHospitalizedDate1(source.getHospitalizedDate1());
		target.setHospitalizedDate2(source.getHospitalizedDate2());
		target.setDidPatientConsultHealer(source.getDidPatientConsultHealer());
		target.setIfYesNameHealer(source.getIfYesNameHealer());
		target.setCommunity(source.getCommunity());
		target.setCountry(source.getCountry());
		target.setWhenWhereContactTakePlace(source.getWhenWhereContactTakePlace());
		target.setDateOfContact(source.getDateOfContact());
		target.setPatientReceiveTraditionalMedicine(source.getPatientReceiveTraditionalMedicine());
		target.setIfYesExplain(source.getIfYesExplain());
		target.setPatientAttendFuneralCeremonies(source.getPatientAttendFuneralCeremonies());
		target.setPatientTravelAnytimePeriodBeforeIll(source.getPatientTravelAnytimePeriodBeforeIll());
		target.setIfTravelYesWhere(source.getIfTravelYesWhere());
		target.setIfYesStartDate(source.getIfYesStartDate());
		target.setIfYesEndDate(source.getIfYesEndDate());
		target.setPatientContactKnownSuspect(source.getPatientContactKnownSuspect());
		target.setSuspectName(source.getSuspectName());
		target.setIdCase(source.getIdCase());
		target.setDuringContactSuspectCase(source.getDuringContactSuspectCase());
		target.setDateOfDeath(source.getDateOfDeath());
		target.setDateOfLastContactWithSuspectCase(source.getDateOfLastContactWithSuspectCase());
		target.setIfYesWildAnimalLocation(source.getIfYesWildAnimalLocation());
		target.setIfYesWildAnimalDate(source.getIfYesWildAnimalDate());
		target.setSuspectLastName(source.getSuspectLastName());

		List<ExposureDto> exposureDtos = new ArrayList<>();
		for (Exposure exposure : source.getExposures()) {
			ExposureDto exposureDto = toExposureDto(exposure);
			exposureDtos.add(exposureDto);
		}
		target.setExposures(exposureDtos);

		List<ActivityAsCaseDto> activityAsCaseDtos = new ArrayList<>();
		for (ActivityAsCase activityAsCase : source.getActivitiesAsCase()) {
			ActivityAsCaseDto activityAsCaseDto = toActivityAsCaseDto(activityAsCase);
			activityAsCaseDtos.add(activityAsCaseDto);
		}
		target.setActivitiesAsCase(activityAsCaseDtos);
		target.setChildComeInContactWithSymptoms(source.getChildComeInContactWithSymptoms());
		target.setHistoryOfTravelOutsideTheVillageTownDistrict(source.getHistoryOfTravelOutsideTheVillageTownDistrict());
		target.setHistoryOfTravelOutsideTheVillageTownDistrictDetails(source.getHistoryOfTravelOutsideTheVillageTownDistrictDetails());

		List<PersonTravelHistoryDto> personTravelHistoryDtos = new ArrayList<>();
		for (PersonTravelHistory personTravelHistory : source.getPersonTravelHistories()) {
			PersonTravelHistoryDto personTravelHistoryDto = toPersonTravelHistoryDto(personTravelHistory);
			personTravelHistoryDtos.add(personTravelHistoryDto);
		}
		target.setPersonTravelHistories(personTravelHistoryDtos);

		List<ContaminationSourceDto> contaminationSourceDtos = new ArrayList<>();
		for (ContaminationSource contaminationSource : source.getContaminationSources()) {
			ContaminationSourceDto contaminationSourceDto = toContaminationSourceDto(contaminationSource);
			contaminationSourceDtos.add(contaminationSourceDto);
		}
		target.setContaminationSources(contaminationSourceDtos);

		List<ContainmentMeasureDto> containmentMeasureDtos = new ArrayList<>();
		for (ContainmentMeasure containmentMeasure : source.getContainmentMeasures()) {
			ContainmentMeasureDto containmentMeasureDto = toContainmentMeasureDto(containmentMeasure);
			containmentMeasureDtos.add(containmentMeasureDto);
		}
		target.setContainmentMeasures(containmentMeasureDtos);



		target.setPatientTravelledTwoWeeksPrior(source.getPatientTravelledTwoWeeksPrior());
		target.setPatientTravelledInCountryOne(source.getPatientTravelledInCountryOne());
		target.setPatientTravelledInCountryTwo(source.getPatientTravelledInCountryTwo());
		target.setPatientTravelledInCountryThree(source.getPatientTravelledInCountryThree());
		target.setPatientTravelledInCountryFour(source.getPatientTravelledInCountryFour());
		target.setPatientTravelledInternationalOne(source.getPatientTravelledInternationalOne());
		target.setPatientTravelledInternationalTwo(source.getPatientTravelledInternationalTwo());
		target.setPatientTravelledInternationalThree(source.getPatientTravelledInternationalThree());
		target.setPatientTravelledInternationalFour(source.getPatientTravelledInternationalFour());
		target.setPatientVisitedHealthCareFacility(source.getPatientVisitedHealthCareFacility());
		target.setPatientCloseContactWithARI(source.getPatientCloseContactWithARI());
		target.setPatientCloseContactWithARIContactSettings(source.getPatientCloseContactWithARIContactSettings());
		target.setPatientContactWithConfirmedCase(source.getPatientContactWithConfirmedCase());
		target.setPatientContactWithConfirmedCaseExposureLocations(source.getPatientContactWithConfirmedCaseExposureLocations());
		target.setPatientContactWithConfirmedCaseExposureLocationCityCountry(source.getPatientContactWithConfirmedCaseExposureLocationCityCountry());
		target.setExposedToRiskFactor(source.getExposedToRiskFactor());
		target.setWaterUsedByPatientAfterExposure(source.getWaterUsedByPatientAfterExposure());
		target.setReceivedHealthEducation(source.getReceivedHealthEducation());
		target.setPatientEnteredWaterSource(source.getPatientEnteredWaterSource());
		target.setPlaceManaged(source.getPlaceManaged());
		target.setWaterUsedForDrinking(source.getWaterUsedForDrinking());
		target.setWaterUsedNotForDrinking(source.getWaterUsedNotForDrinking());
		target.setFoodItems(source.getFoodItems());

		target.setHistoryOfTravelRegion(RegionFacadeEjb.toReferenceDto(source.getHistoryOfTravelRegion()));
		target.setHistoryOfTravelDistrict(DistrictFacadeEjb.toReferenceDto(source.getHistoryOfTravelDistrict()));
		target.setHistoryOfTravelSubDistrict(CommunityFacadeEjb.toReferenceDto(source.getHistoryOfTravelSubDistrict()));
		target.setHistoryOfTravelVillage(source.getHistoryOfTravelVillage());
		target.setClusterType(source.getClusterType());
		target.setCaseImportedStatus(source.getCaseImportedStatus());
		target.setClusterTypeText(source.getClusterTypeText());
		target.setClusterRelated(source.isClusterRelated());
		target.setModeOfTransmission(source.getModeOfTransmission());
		target.setModeOfTransmissionType(source.getModeOfTransmissionType());
		target.setInfectionSource(source.getInfectionSource());
		target.setInfectionSourceText(source.getInfectionSourceText());
		target.setImportedCountry(CountryFacadeEjb.toReferenceDto(source.getImportedCountry()));
		target.setImportedCase(source.getImportedCase());
		target.setOtherDetails(source.getOtherDetails());
		target.setAirportWorker(source.getAirportWorker());
		target.setHealthcareProfessional(source.getHealthcareProfessional());
		target.setPlaceOfInfection(source.getPlaceOfInfection());
		target.setResidenceAtOnset(source.getResidenceAtOnset());
		return target;
	}

	public static ExposureDto toExposureDto(Exposure source) {

		if (source == null) {
			return null;
		}

		ExposureDto target = new ExposureDto();

		DtoHelper.fillDto(target, source);

		target.setAnimalCondition(source.getAnimalCondition());
		target.setTypeOfAnimal(source.getTypeOfAnimal());
		target.setTypeOfAnimalDetails(source.getTypeOfAnimalDetails());
		target.setTypeOfChildcareFacility(source.getTypeOfChildcareFacility());
		target.setChildcareFacilityDetails(source.getChildcareFacilityDetails());
		target.setAnimalContactType(source.getAnimalContactType());
		target.setAnimalContactTypeDetails(source.getAnimalContactTypeDetails());
		target.setAnimalMarket(source.getAnimalMarket());
		target.setAnimalVaccinated(source.getAnimalVaccinated());
		target.setContactToBodyFluids(source.getContactToBodyFluids());
		target.setContactToCase(ContactFacadeEjb.toReferenceDto(source.getContactToCase()));
		target.setDeceasedPersonIll(source.getDeceasedPersonIll());
		target.setDeceasedPersonName(source.getDeceasedPersonName());
		target.setDeceasedPersonRelation(source.getDeceasedPersonRelation());
		target.setDescription(source.getDescription());
		target.setEatingRawAnimalProducts(source.getEatingRawAnimalProducts());
		target.setEndDate(source.getEndDate());
		target.setExposureType(source.getExposureType());
		target.setExposureTypeDetails(source.getExposureTypeDetails());
		target.setGatheringDetails(source.getGatheringDetails());
		target.setGatheringType(source.getGatheringType());
		target.setHabitationDetails(source.getHabitationDetails());
		target.setHabitationType(source.getHabitationType());
		target.setHandlingAnimals(source.getHandlingAnimals());
		target.setHandlingSamples(source.getHandlingSamples());
		target.setIndoors(source.getIndoors());
		target.setLocation(LocationFacadeEjb.toDto(source.getLocation()));
		target.setLongFaceToFaceContact(source.getLongFaceToFaceContact());
		target.setOtherProtectiveMeasures(source.getOtherProtectiveMeasures());
		target.setProtectiveMeasuresDetails(source.getProtectiveMeasuresDetails());
		target.setOutdoors(source.getOutdoors());
		target.setPercutaneous(source.getPercutaneous());
		target.setPhysicalContactDuringPreparation(source.getPhysicalContactDuringPreparation());
		target.setPhysicalContactWithBody(source.getPhysicalContactWithBody());
		target.setReportingUser(UserFacadeEjb.toReferenceDto(source.getReportingUser()));
		target.setProbableInfectionEnvironment(source.isProbableInfectionEnvironment());
		target.setShortDistance(source.getShortDistance());
		target.setStartDate(source.getStartDate());
		target.setWearingMask(source.getWearingMask());
		target.setWearingPpe(source.getWearingPpe());
		target.setTypeOfPlace(source.getTypeOfPlace());
		target.setTypeOfPlaceDetails(source.getTypeOfPlaceDetails());
		target.setMeansOfTransport(source.getMeansOfTransport());
		target.setMeansOfTransportDetails(source.getMeansOfTransportDetails());
		target.setConnectionNumber(source.getConnectionNumber());
		target.setSeatNumber(source.getSeatNumber());
		target.setWorkEnvironment(source.getWorkEnvironment());
		target.setBodyOfWater(source.getBodyOfWater());
		target.setWaterSource(source.getWaterSource());
		target.setWaterSourceDetails(source.getWaterSourceDetails());
		target.setProphylaxis(source.getProphylaxis());
		target.setProphylaxisDate(source.getProphylaxisDate());
		target.setRiskArea(source.getRiskArea());
		target.setExposureRole(source.getExposureRole());
		target.setLargeAttendanceNumber(source.getLargeAttendanceNumber());
		target.setTravelAccommodation(source.getTravelAccommodation());
		target.setTravelAccommodationType(source.getTravelAccommodationType());
		target.setSwimmingLocation(source.getSwimmingLocation());
		target.setSwimmingLocationType(source.getSwimmingLocationType());
		target.setAnimalLocation(source.getAnimalLocation());
		target.setAnimalLocationText(source.getAnimalLocationText());
		target.setDomesticSwimming(source.getDomesticSwimming());
		target.setInternationalSwimming(source.getInternationalSwimming());
		target.setSexualExposureText(source.getSexualExposureText());
		target.setRawFoodContact(source.getRawFoodContact());
		target.setRawFoodContactText(source.getRawFoodContactText());
		target.setSymptomaticIndividualText(source.getSymptomaticIndividualText());

		target.setExposureCategory(source.getExposureCategory());
		target.setExposureSetting(source.getExposureSetting());
		target.setExposureSettingDetails(source.getExposureSettingDetails());
		target.setExposureSubSettingDetails(source.getExposureSubSettingDetails());
		target.setContactFactorDetails(source.getContactFactorDetails());
		target.setProtectiveMeasureDetails(source.getProtectiveMeasureDetails());
		target.setExposureComment(source.getExposureComment());
		target.setConditionOfAnimal(source.getConditionOfAnimal());
		target.setAnimalCategory(source.getAnimalCategory());
		target.setAnimalCategoryDetails(source.getAnimalCategoryDetails());
		target.setFomiteTransmissionLocation(source.getFomiteTransmissionLocation());

		target.setSubSettings(new HashSet<>(source.getSubSettings()));
		target.setContactFactors(new HashSet<>(source.getContactFactors()));
		target.setProtectiveMeasures(new HashSet<>(source.getProtectiveMeasures()));
		target.setProphylaxisAdherence(source.getProphylaxisAdherence());
		target.setProphylaxisAdherenceDetails(source.getProphylaxisAdherenceDetails());
		target.setTravelPurpose(source.getTravelPurpose());
		target.setTravelPurposeDetails(source.getTravelPurposeDetails());
		target.setShoppingForFoodDetails(source.getShoppingForFoodDetails());
		target.setSexualContact(source.getSexualContact());
		return target;
	}

	public static ActivityAsCaseDto toActivityAsCaseDto(ActivityAsCase source) {

		if (source == null) {
			return null;
		}

		ActivityAsCaseDto target = new ActivityAsCaseDto();

		DtoHelper.fillDto(target, source);

		target.setReportingUser(UserFacadeEjb.toReferenceDto(source.getReportingUser()));
		target.setStartDate(source.getStartDate());
		target.setEndDate(source.getEndDate());
		target.setDescription(source.getDescription());
		target.setActivityAsCaseType(source.getActivityAsCaseType());
		target.setActivityAsCaseTypeDetails(source.getActivityAsCaseTypeDetails());
		target.setLocation(LocationFacadeEjb.toDto(source.getLocation()));
		target.setRole(source.getRole());

		target.setTypeOfPlace(source.getTypeOfPlace());
		target.setTypeOfPlaceDetails(source.getTypeOfPlaceDetails());
		target.setMeansOfTransport(source.getMeansOfTransport());
		target.setMeansOfTransportDetails(source.getMeansOfTransportDetails());
		target.setConnectionNumber(source.getConnectionNumber());
		target.setSeatNumber(source.getSeatNumber());
		target.setWorkEnvironment(source.getWorkEnvironment());

		target.setGatheringType(source.getGatheringType());
		target.setGatheringDetails(source.getGatheringDetails());
		target.setHabitationType(source.getHabitationType());
		target.setHabitationDetails(source.getHabitationDetails());

		return target;
	}

	public EpiData fromDto(EpiDataDto source, boolean checkChangeDate) {

		if (source == null) {
			return null;
		}

		EpiData target = DtoHelper.fillOrBuildEntity(source, service.getByUuid(source.getUuid()), EpiData::new, checkChangeDate);

		target.setExposureDetailsKnown(source.getExposureDetailsKnown());
		target.setActivityAsCaseDetailsKnown(source.getActivityAsCaseDetailsKnown());
		target.setContactWithSourceCaseKnown(source.getContactWithSourceCaseKnown());
		target.setHighTransmissionRiskArea(source.getHighTransmissionRiskArea());
		target.setLargeOutbreaksArea(source.getLargeOutbreaksArea());
		target.setAreaInfectedAnimals(source.getAreaInfectedAnimals());

		List<Exposure> exposures = new ArrayList<>();
		for (ExposureDto exposureDto : source.getExposures()) {
			Exposure exposure = fromExposureDto(exposureDto, checkChangeDate);
			exposure.setEpiData(target);
			exposures.add(exposure);
		}
		if (!DataHelper.equal(target.getExposures(), exposures)) {
			target.setChangeDateOfEmbeddedLists(new Date());
		}
		target.getExposures().clear();
		target.getExposures().addAll(exposures);

		List<ActivityAsCase> activitiesAsCase = new ArrayList<>();
		for (ActivityAsCaseDto activityAsCaseDto : source.getActivitiesAsCase()) {
			ActivityAsCase activityAsCase = fromActivityAsCaseDto(activityAsCaseDto, checkChangeDate);
			activityAsCase.setEpiData(target);
			activitiesAsCase.add(activityAsCase);
		}
		if (!DataHelper.equal(target.getActivitiesAsCase(), activitiesAsCase)) {
			target.setChangeDateOfEmbeddedLists(new Date());
		}
		target.getActivitiesAsCase().clear();
		target.getActivitiesAsCase().addAll(activitiesAsCase);

		return target;
	}

	public ActivityAsCase fromActivityAsCaseDto(ActivityAsCaseDto source, boolean checkChangeDate) {

		if (source == null) {
			return null;
		}

		ActivityAsCase target =
				DtoHelper.fillOrBuildEntity(source, activityAsCaseService.getByUuid(source.getUuid()), ActivityAsCase::new, checkChangeDate);

		target.setReportingUser(userService.getByReferenceDto(source.getReportingUser()));
		target.setStartDate(source.getStartDate());
		target.setEndDate(source.getEndDate());
		target.setDescription(source.getDescription());
		target.setActivityAsCaseType(source.getActivityAsCaseType());
		target.setActivityAsCaseTypeDetails(source.getActivityAsCaseTypeDetails());
		target.setLocation(locationFacade.fromDto(source.getLocation(), checkChangeDate));
		target.setRole(source.getRole());

		target.setTypeOfPlace(source.getTypeOfPlace());
		target.setTypeOfPlaceDetails(source.getTypeOfPlaceDetails());
		target.setMeansOfTransport(source.getMeansOfTransport());
		target.setMeansOfTransportDetails(source.getMeansOfTransportDetails());
		target.setConnectionNumber(source.getConnectionNumber());
		target.setSeatNumber(source.getSeatNumber());
		target.setWorkEnvironment(source.getWorkEnvironment());

		target.setGatheringType(source.getGatheringType());
		target.setGatheringDetails(source.getGatheringDetails());
		target.setHabitationType(source.getHabitationType());
		target.setHabitationDetails(source.getHabitationDetails());

		return target;
	}

	public Exposure fromExposureDto(ExposureDto source, boolean checkChangeDate) {

		if (source == null) {
			return null;
		}

		Exposure target = DtoHelper.fillOrBuildEntity(source, exposureService.getByUuid(source.getUuid()), Exposure::new, checkChangeDate);

		target.setAnimalCondition(source.getAnimalCondition());
		target.setTypeOfAnimal(source.getTypeOfAnimal());
		target.setTypeOfAnimalDetails(source.getTypeOfAnimalDetails());
		target.setAnimalContactType(source.getAnimalContactType());
		target.setAnimalContactTypeDetails(source.getAnimalContactTypeDetails());
		target.setAnimalMarket(source.getAnimalMarket());
		target.setAnimalVaccinated(source.getAnimalVaccinated());
		target.setContactToBodyFluids(source.getContactToBodyFluids());
		target.setContactToCase(contactService.getByReferenceDto(source.getContactToCase()));
		target.setDeceasedPersonIll(source.getDeceasedPersonIll());
		target.setDeceasedPersonName(source.getDeceasedPersonName());
		target.setDeceasedPersonRelation(source.getDeceasedPersonRelation());
		target.setDescription(source.getDescription());
		target.setEatingRawAnimalProducts(source.getEatingRawAnimalProducts());
		target.setEndDate(source.getEndDate());
		target.setExposureType(source.getExposureType());
		target.setExposureTypeDetails(source.getExposureTypeDetails());
		target.setGatheringDetails(source.getGatheringDetails());
		target.setGatheringType(source.getGatheringType());
		target.setHabitationDetails(source.getHabitationDetails());
		target.setHabitationType(source.getHabitationType());
		target.setHandlingAnimals(source.getHandlingAnimals());
		target.setHandlingSamples(source.getHandlingSamples());
		target.setIndoors(source.getIndoors());
		target.setLocation(locationFacade.fromDto(source.getLocation(), checkChangeDate));
		target.setLongFaceToFaceContact(source.getLongFaceToFaceContact());
		target.setOtherProtectiveMeasures(source.getOtherProtectiveMeasures());
		target.setProtectiveMeasuresDetails(source.getProtectiveMeasuresDetails());
		target.setOutdoors(source.getOutdoors());
		target.setPercutaneous(source.getPercutaneous());
		target.setPhysicalContactDuringPreparation(source.getPhysicalContactDuringPreparation());
		target.setPhysicalContactWithBody(source.getPhysicalContactWithBody());
		target.setReportingUser(userService.getByReferenceDto(source.getReportingUser()));
		target.setProbableInfectionEnvironment(source.isProbableInfectionEnvironment());
		target.setShortDistance(source.getShortDistance());
		target.setStartDate(source.getStartDate());
		target.setWearingMask(source.getWearingMask());
		target.setWearingPpe(source.getWearingPpe());
		target.setTypeOfPlace(source.getTypeOfPlace());
		target.setTypeOfPlaceDetails(source.getTypeOfPlaceDetails());
		target.setMeansOfTransport(source.getMeansOfTransport());
		target.setMeansOfTransportDetails(source.getMeansOfTransportDetails());
		target.setConnectionNumber(source.getConnectionNumber());
		target.setSeatNumber(source.getSeatNumber());
		target.setWorkEnvironment(source.getWorkEnvironment());
		target.setBodyOfWater(source.getBodyOfWater());
		target.setWaterSource(source.getWaterSource());
		target.setWaterSourceDetails(source.getWaterSourceDetails());
		target.setProphylaxis(source.getProphylaxis());
		target.setProphylaxisDate(source.getProphylaxisDate());
		target.setRiskArea(source.getRiskArea());
		target.setExposureRole(source.getExposureRole());
		target.setLargeAttendanceNumber(source.getLargeAttendanceNumber());

		return target;
	}

	public static PersonTravelHistoryDto toPersonTravelHistoryDto(PersonTravelHistory source) {

		if (source == null) {
			return null;
		}

		PersonTravelHistoryDto target = new PersonTravelHistoryDto();

		DtoHelper.fillDto(target, source);

		target.setTravelPeriodType(source.getTravelPeriodType());
		target.setDateFrom(source.getDateFrom());
		target.setDateTo(source.getDateTo());
		target.setVillage(source.getVillage());
		target.setSubDistrict(CommunityFacadeEjb.toReferenceDto(source.getSubDistrict()));
		target.setDistrict(DistrictFacadeEjb.toReferenceDto(source.getDistrict()));
		target.setRegion(RegionFacadeEjb.toReferenceDto(source.getRegion()));

		return target;
	}

	public static ContaminationSourceDto toContaminationSourceDto(ContaminationSource source) {

		if (source == null) {
			return null;
		}

		ContaminationSourceDto target = new ContaminationSourceDto();

		DtoHelper.fillDto(target, source);
		target.setName(source.getName());
		target.setContaminationType(source.getContaminationType());
		target.setLongitude(source.getLongitude());
		target.setLatitude(source.getLatitude());
		target.setType(source.getType());
		target.setSource(source.getSource());
		target.setTreatedWithAbate(source.getTreatedWithAbate());
		target.setAbateTreatmentDate(source.getAbateTreatmentDate());

		return target;
	}

	public static ContainmentMeasureDto toContainmentMeasureDto(ContainmentMeasure source) {

		if (source == null) {
			return null;
		}

		ContainmentMeasureDto target = new ContainmentMeasureDto();

		DtoHelper.fillDto(target, source);
		target.setLocationOfWorm(source.getLocationOfWorm());
		target.setDateWormDetectedEmergence(source.getDateWormDetectedEmergence());
		target.setDateWormDetectBySupervisor(source.getDateWormDetectBySupervisor());
		target.setDateConfirmed(source.getDateConfirmed());
		target.setDateOfGuineaWormExpelled(source.getDateOfGuineaWormExpelled());
		target.setRegularBandaging(source.getRegularBandaging());
		target.setCompletelyExtracted(source.getCompletelyExtracted());

		return target;
	}

	@LocalBean
	@Stateless
	public static class EpiDataFacadeEjbLocal extends EpiDataFacadeEjb {
	}
}
