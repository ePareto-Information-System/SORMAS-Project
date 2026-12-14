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
package de.symeda.sormas.backend.ebs;

import de.symeda.sormas.api.ebs.EbsSourceType;
import de.symeda.sormas.api.ebs.SignalCategory;
import de.symeda.sormas.api.event.RiskLevel;
import java.util.Arrays;
import static java.util.Objects.isNull;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import javax.annotation.security.PermitAll;
import javax.ejb.EJB;
import javax.ejb.LocalBean;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.inject.Inject;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Tuple;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Expression;
import javax.persistence.criteria.Join;
import javax.persistence.criteria.JoinType;
import javax.persistence.criteria.Order;
import javax.persistence.criteria.Path;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import javax.persistence.criteria.Selection;
import javax.persistence.criteria.Subquery;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;

import de.symeda.sormas.api.ebs.SignalVerificationDto;
import de.symeda.sormas.api.ebs.TriagingDto;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import de.symeda.sormas.api.Disease;
import de.symeda.sormas.api.caze.CaseDataDto;
import de.symeda.sormas.api.common.CoreEntityType;
import de.symeda.sormas.api.common.DeletableEntityType;
import de.symeda.sormas.api.common.DeletionDetails;
import de.symeda.sormas.api.common.Page;
import de.symeda.sormas.api.common.progress.ProcessedEntity;
import de.symeda.sormas.api.common.progress.ProcessedEntityStatus;
import de.symeda.sormas.api.deletionconfiguration.DeletionReference;
import de.symeda.sormas.api.ebs.EbsCriteria;
import de.symeda.sormas.api.ebs.EbsDetailedReferenceDto;
import de.symeda.sormas.api.ebs.EbsDto;
import de.symeda.sormas.api.ebs.EbsExportDto;
import de.symeda.sormas.api.ebs.EbsFacade;
import de.symeda.sormas.api.ebs.EbsIndexDto;
import de.symeda.sormas.api.ebs.EbsReferenceDto;
import de.symeda.sormas.api.ebs.SignalOutcome;
import de.symeda.sormas.api.externaldata.ExternalDataDto;
import de.symeda.sormas.api.externaldata.ExternalDataUpdateException;
import de.symeda.sormas.api.externalsurveillancetool.ExternalSurveillanceToolException;
import de.symeda.sormas.api.externalsurveillancetool.ExternalSurveillanceToolRuntimeException;
import de.symeda.sormas.api.i18n.I18nProperties;
import de.symeda.sormas.api.i18n.Validations;
import de.symeda.sormas.api.infrastructure.country.CountryReferenceDto;
import de.symeda.sormas.api.infrastructure.region.RegionReferenceDto;
import de.symeda.sormas.api.location.LocationDto;
import de.symeda.sormas.api.sormastosormas.ShareTreeCriteria;
import de.symeda.sormas.api.user.UserRight;
import de.symeda.sormas.api.utils.AccessDeniedException;
import de.symeda.sormas.api.utils.SortProperty;
import de.symeda.sormas.api.utils.ValidationRuntimeException;
import de.symeda.sormas.backend.common.AbstractCoreFacadeEjb;
import de.symeda.sormas.backend.common.CriteriaBuilderHelper;
import de.symeda.sormas.backend.externalsurveillancetool.ExternalSurveillanceToolGatewayFacadeEjb.ExternalSurveillanceToolGatewayFacadeEjbLocal;
import de.symeda.sormas.backend.feature.FeatureConfigurationFacadeEjb.FeatureConfigurationFacadeEjbLocal;
import de.symeda.sormas.backend.infrastructure.community.Community;
import de.symeda.sormas.backend.infrastructure.community.CommunityFacadeEjb.CommunityFacadeEjbLocal;
import de.symeda.sormas.backend.infrastructure.country.CountryFacadeEjb.CountryFacadeEjbLocal;
import de.symeda.sormas.backend.infrastructure.district.District;
import de.symeda.sormas.backend.infrastructure.district.DistrictFacadeEjb.DistrictFacadeEjbLocal;
import de.symeda.sormas.backend.infrastructure.region.Region;
import de.symeda.sormas.backend.location.Location;
import de.symeda.sormas.backend.location.LocationFacadeEjb;
import de.symeda.sormas.backend.location.LocationFacadeEjb.LocationFacadeEjbLocal;
import de.symeda.sormas.backend.share.ExternalShareInfoService;
import de.symeda.sormas.backend.sormastosormas.SormasToSormasFacadeEjb.SormasToSormasFacadeEjbLocal;
import de.symeda.sormas.backend.sormastosormas.origin.SormasToSormasOriginInfoService;
import de.symeda.sormas.backend.user.User;
import de.symeda.sormas.backend.user.UserService;
import de.symeda.sormas.backend.util.DtoHelper;
import de.symeda.sormas.backend.util.IterableHelper;
import de.symeda.sormas.backend.util.ModelConstants;
import de.symeda.sormas.backend.util.Pseudonymizer;
import de.symeda.sormas.backend.util.QueryHelper;
import de.symeda.sormas.backend.util.RightsAllowed;

@Stateless(name = "EbsFacade")
public class EbsFacadeEjb extends AbstractCoreFacadeEjb<Ebs, EbsDto, EbsIndexDto, EbsReferenceDto, EbsService, EbsCriteria> implements EbsFacade {

	private final Logger logger = LoggerFactory.getLogger(getClass());

	@EJB
	private UserService userService;
	@EJB
	private LocationFacadeEjbLocal locationFacade;
	@EJB
	private SormasToSormasOriginInfoService originInfoService;
	@EJB
	private CountryFacadeEjbLocal countryFacade;
	@EJB
	private DistrictFacadeEjbLocal districtFacade;
	@EJB
	private CommunityFacadeEjbLocal communityFacade;
	@EJB
	private FeatureConfigurationFacadeEjbLocal featureConfigurationFacade;
	@EJB
	private ExternalSurveillanceToolGatewayFacadeEjbLocal externalSurveillanceToolFacade;
	@EJB
	private ExternalShareInfoService externalShareInfoService;
	@EJB
	private SormasToSormasFacadeEjbLocal sormasToSormasFacade;
	@EJB
	private EbsService ebsService;
	@EJB
	private ExternalSurveillanceToolGatewayFacadeEjbLocal externalSurveillanceToolGatewayFacade;
	@EJB
	private TriagingFacadeEjb.TriagingFacadeEjbLocal triagingFacade;
	@EJB
	private SignalVerificationFacadeEjb.SignalVerificationFacadeEjbLocal signalVerificationFacade;
	@EJB
	private RiskAssessmentFacadeEjb.RiskAssessmentFacadeEjbLocal riskAssessmentFacade;
	@EJB
	private RiskAssessmentService riskAssessmentService;
	@EJB
	private EbsAlertService ebsAlertService;

	@PersistenceContext(unitName = ModelConstants.PERSISTENCE_UNIT_NAME)
	private  EntityManager entityManager ;

	public EbsFacadeEjb() {
	}

	@Inject
	public EbsFacadeEjb(EbsService service, UserService userService) {
		super(Ebs.class, EbsDto.class, service, userService);
	}

	public static EbsReferenceDto toReferenceDto(Ebs entity) {

		if (entity == null) {
			return null;
		}

		return new EbsReferenceDto(entity.getUuid(), getCaption(entity));
	}

	private static String getCaption(Ebs entity) {
		return EbsReferenceDto.buildCaption(entity.getTriageDate());
	}

	public static EbsReferenceDto toDetailedReferenceDto(Ebs entity) {

		if (entity == null) {
			return null;
		}

		return new EbsDetailedReferenceDto(entity.getUuid(), getCaption(entity), entity.getReportDateTime());
	}

	@Override
	public EbsDto toDto(Ebs source) {
		return toEbsDto(source);
	}

	public static EbsDto toEbsDto(Ebs source) {

		if (source == null) {
			return null;
		}
		EbsDto target = new EbsDto();
		DtoHelper.fillDto(target, source);

		target.setInformantName(source.getInformantName());
		target.setInformantTel(source.getInformantTel());
		target.setReportDateTime(source.getReportDateTime());
		target.setCategoryOfInformant((source.getCategoryOfInformant()));
		target.setEbsLocation(LocationFacadeEjb.toDto(source.getEbsLocation()));
		target.setAutomaticScanningType(source.getAutomaticScanningType());
		target.setManualScanningType(source.getManualScanningType());
		target.setScanningType(source.getScanningType());
		target.setDescriptionOccurrence(source.getDescriptionOccurrence());
		target.setOther(source.getOther());
		target.setPersonDesignation(source.getPersonDesignation());
		target.setPersonPhone(source.getPersonPhone());
		target.setPersonRegistering(source.getPersonRegistering());
		target.setSourceName(source.getSourceName());
		target.setSourceInformation(source.getSourceInformation());

		target.setDateOnset(source.getDateOnset());
		target.setEbsLongitude(source.getEbsLongitude());
		target.setEbsLatitude(source.getEbsLatitude());
		target.setEbsLatLon(source.getEbsLatLon());
		target.setDeleted(source.isDeleted());
		target.setDeletionReason(source.getDeletionReason());
		target.setOtherDeletionReason(source.getOtherDeletionReason());
		if (source.getTriaging() != null) {
			target.setTriaging(TriagingFacadeEjb.toDto(source.getTriaging()));
		}
		if (source.getSignalVerification() != null) {
			target.setSignalVerification(SignalVerificationFacadeEjb.toDto(source.getSignalVerification()));
		}
		target.setOtherInformant(source.getOtherInformant());
		return target;
	}

	@Override
	public List<String> getAllActiveUuids() {

		User user = userService.getCurrentUser();
		if (user == null) {
			return Collections.emptyList();
		}

		return service.getAllActiveUuids();
	}

	@Override
	public List<EbsDto> getAllByCase(CaseDataDto caseDataDto) {
		return toDtos(service.getAllByCase(caseDataDto.getUuid()).stream());
	}

	@Override
	public List<String> getDeletedUuidsSince(Date since) {

		User user = userService.getCurrentUser();
		if (user == null) {
			return Collections.emptyList();
		}

		return service.getDeletedUuidsSince(since);
	}

	@PermitAll
	public Map<Disease, Long> getEbsCountByDisease(EbsCriteria ebsCriteria) {

		return service.getEbsCountByDisease(ebsCriteria);
	}

	@Override
	public EbsDto getEbsByUuid(String uuid, boolean detailedReferences) {
		return (detailedReferences)
			? convertToDetailedReferenceDto(service.getByUuid(uuid), Pseudonymizer.getDefault(userService::hasRight))
			: convertToDto(service.getByUuid(uuid), Pseudonymizer.getDefault(userService::hasRight));
	}

	@Override
	public EbsReferenceDto getReferenceByUuid(String uuid) {
		return toReferenceDto(service.getByUuid(uuid));
	}


	protected void selectDtoFields(CriteriaQuery<EbsDto> cq, Root<Ebs> root) {

	}

	@Override
	public EbsDto save(@Valid @NotNull EbsDto dto) {
		return save(dto, true, true);
	}

	public EbsDto save(@NotNull EbsDto dto, boolean checkChangeDate, boolean internal) {

		Ebs existingEbs = dto.getUuid() != null ? service.getByUuid(dto.getUuid()) : null;

		EbsDto existingDto = toDto(existingEbs);

		Pseudonymizer pseudonymizer = Pseudonymizer.getDefault(userService::hasRight);
		restorePseudonymizedDto(dto, existingDto, existingEbs, pseudonymizer);

		validate(dto);
		Ebs ebs = fillOrBuildEntity(dto, existingEbs, checkChangeDate);
		service.ensurePersisted(ebs);

		onEventChange(toDto(ebs), internal);

		return convertToDto(ebs, pseudonymizer);
	}

	@PermitAll
	public void onEventChange(EbsDto ebs, boolean syncShares) {
		if (syncShares && sormasToSormasFacade.isFeatureConfigured()) {
			syncSharesAsync(new ShareTreeCriteria(ebs.getUuid()));
		}
	}

	public void syncSharesAsync(ShareTreeCriteria criteria) {
//		executorService.schedule(() -> {
//			sormasToSormasEventFacade.syncShares(criteria);
//		}, 5, TimeUnit.SECONDS);
	}

	@Override
	public void delete(String ebsUuid, DeletionDetails deletionDetails) throws ExternalSurveillanceToolRuntimeException {
		Ebs ebs = service.getByUuid(ebsUuid);
		deleteEbs(ebs, deletionDetails);
	}

	private void deleteEbs(Ebs ebs, DeletionDetails deletionDetails) throws ExternalSurveillanceToolRuntimeException, AccessDeniedException {

		service.delete(ebs, deletionDetails);
	}

	@Override
	@RightsAllowed(UserRight._EVENT_DELETE)
	public List<String> deleteEbsUuids(List<String> uuids, DeletionDetails deletionDetails) {
		return deleteEbsWithStatuses(uuids, deletionDetails).stream()
			.filter(result -> result.getProcessedEntityStatus() == ProcessedEntityStatus.SUCCESS)
			.map(ProcessedEntity::getEntityUuid)
			.collect(Collectors.toList());
	}

	@Override
	@RightsAllowed(UserRight._EVENT_DELETE)
	public List<ProcessedEntity> delete(List<String> uuids, DeletionDetails deletionDetails) {
		return deleteEbsWithStatuses(uuids, deletionDetails);
	}

	private List<ProcessedEntity> deleteEbsWithStatuses(List<String> uuids, DeletionDetails deletionDetails) {
		List<ProcessedEntity> processedEbs = new ArrayList<>();
		List<Ebs> ebsToBeDeleted = service.getByUuids(uuids);
		if (ebsToBeDeleted != null) {
			ebsToBeDeleted.forEach(ebstoBeDeleted -> {
				if (!ebstoBeDeleted.isDeleted()) {
					try {
						deleteEbs(ebstoBeDeleted, deletionDetails);
						processedEbs.add(new ProcessedEntity(ebstoBeDeleted.getUuid(), ProcessedEntityStatus.SUCCESS));
					} catch (ExternalSurveillanceToolRuntimeException e) {
						processedEbs.add(new ProcessedEntity(ebstoBeDeleted.getUuid(), ProcessedEntityStatus.EXTERNAL_SURVEILLANCE_FAILURE));
						logger.error("The EBS event with uuid {} could not be deleted", ebstoBeDeleted.getUuid(), e);
					} catch (AccessDeniedException e) {
						processedEbs.add(new ProcessedEntity(ebstoBeDeleted.getUuid(), ProcessedEntityStatus.ACCESS_DENIED_FAILURE));
						logger.error("The EBS event with uuid {} could not be deleted", ebstoBeDeleted.getUuid(), e);
					}
				} else {
					processedEbs.add(new ProcessedEntity(ebstoBeDeleted.getUuid(), ProcessedEntityStatus.NOT_ELIGIBLE));
				}
			});
		}
		return processedEbs;
	}
	@Override
	@RightsAllowed(UserRight._EVENT_DELETE)
	public void restore(String uuid) {
		super.restore(uuid);
	}

	@Override
	public List<ProcessedEntity> restore(List<String> uuids) {
		return List.of();
	}

	@Override
	public List<String> restoreEbsUuids(List<String> uuids) {
		return List.of();
	}

	@Override
	protected void pseudonymizeDto(Ebs source, EbsDto dto, Pseudonymizer pseudonymizer) {

	}

	@RightsAllowed({
		UserRight._EVENT_DELETE,
		UserRight._SYSTEM })
	public void deleteEbsInExternalSurveillanceTool(Ebs ebs) throws ExternalSurveillanceToolException {

		if (externalSurveillanceToolGatewayFacade.isFeatureEnabled() && StringUtils.isNotBlank(ebs.getExternalId())) {
			List<Ebs> ebsWithSameExternalId = service.getByExternalId(ebs.getExternalId());
			if (ebsWithSameExternalId != null
				&& ebsWithSameExternalId.size() == 1
				&& externalSurveillanceToolFacade.isFeatureEnabled()
				&& externalShareInfoService.isEbsShared(ebs.getId())) {
				externalSurveillanceToolGatewayFacade.deleteEbs(Collections.singletonList(toDto(ebs)));
			}
		}
	}

	private long executeCountQuery(EbsCriteria ebsCriteria, boolean includeSignalVerification) {
		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<Long> cq = cb.createQuery(Long.class);
		Root<Ebs> ebs = cq.from(Ebs.class);
		EbsQueryContext queryContext = new EbsQueryContext(cb, cq, ebs);
		EbsJoins ebsJoins = queryContext.getJoins();
		// Initialize the filter predicate
		Predicate filter = null;
		if (ebsCriteria != null) {
			if (ebsCriteria.getUserFilterIncluded()) {
				EbsUserFilterCriteria ebsUserFilterCriteria = new EbsUserFilterCriteria();
				filter = service.createUserFilter(queryContext, ebsUserFilterCriteria);
			}
			Predicate criteriaFilter = service.buildCriteriaFilter(ebsCriteria, queryContext);
			if (filter == null) {
				filter = criteriaFilter;
			} else {
				filter = CriteriaBuilderHelper.and(cb, filter, criteriaFilter);
			}
		}
		if (includeSignalVerification) {
			Join<Ebs, SignalVerification> signalVerification = ebsJoins.getSignalVerification();
			Predicate verifiedPredicate = cb.equal(signalVerification.get(SignalVerification.VERIFIED), SignalOutcome.EVENT);
			if (filter != null) {
				filter = CriteriaBuilderHelper.and(cb, filter, verifiedPredicate);
			} else {
				filter = verifiedPredicate;
			}
		}
		if (filter != null) {
			cq.where(filter);
		}
		if (includeSignalVerification) {
			cq.select(cb.count(ebs.get(Ebs.ID)));
		} else {
			cq.select(cb.countDistinct(ebs));
		}
		return em.createQuery(cq).getSingleResult();
	}

	@Override
	public long count(EbsCriteria ebsCriteria) {
		return executeCountQuery(ebsCriteria, false);
	}

	@Override
	public long eventCount(EbsCriteria ebsCriteria) {
		return executeCountQuery(ebsCriteria, true);
	}

	@Override
	public List<EbsSourceType> getAllEbsSourceInformation() {
		return Arrays.asList(EbsSourceType.values());
	}

	@Override
	public List<SignalCategory> getAllEbsSignalCategory() {
		return Arrays.asList(SignalCategory.values());
	}

	@Override
	public List<RiskLevel> getAllEbsRiskLevel() {
		return Arrays.asList(RiskLevel.values());
	}


	@Override
	public List<EbsIndexDto> getIndexList(EbsCriteria ebsCriteria, Integer first, Integer max, List<SortProperty> sortProperties) {
		List<Long> indexListIds = getIndexListIds(ebsCriteria, first, max, sortProperties);
		List<EbsIndexDto> indexList = new ArrayList<>();
		CriteriaBuilder cb = em.getCriteriaBuilder();

		IterableHelper.executeBatched(indexListIds, ModelConstants.PARAMETER_LIMIT, batchedIds -> {
			CriteriaQuery<EbsIndexDto> cq = cb.createQuery(EbsIndexDto.class);
			Root<Ebs> ebs = cq.from(Ebs.class);
			EbsQueryContext ebsQueryContext = new EbsQueryContext(cb, cq, ebs);
			EbsJoins ebsJoins = ebsQueryContext.getJoins();

			Join<Ebs, Location> location = ebsJoins.getLocation();
			Join<Location, Region> region = ebsJoins.getRegion();
			Join<Location, District> district = ebsJoins.getDistrict();
			Join<Location, Community> community = ebsJoins.getCommunity();

			cq.multiselect(
				ebs.get(Ebs.ID),
				ebs.get(Ebs.UUID),
				ebs.get(Ebs.SOURCE_INFORMATION),
				ebs.get(Ebs.REPORT_DATE_TIME),
				ebs.get(Ebs.CHANGE_DATE),
				ebs.get(Ebs.CATEGORY_OF_INFORMANT),
				ebs.get(Ebs.INFORMANT_NAME),
				ebs.get(Ebs.INFORMANT_TEL),
				ebs.get(Ebs.PERSON_REGISTERING),
				ebs.get(Ebs.PERSON_DESIGNATION),
				region.get(Region.UUID),
				region.get(Region.NAME),
				community.get(Community.UUID),
				community.get(Community.NAME),
				location.get(Location.CITY),
				district.get(District.UUID),
				district.get(District.NAME));

			Predicate filter = ebs.get(Ebs.ID).in(batchedIds);

			if (ebsCriteria != null) {
				if (ebsCriteria.getUserFilterIncluded()) {
					EbsUserFilterCriteria ebsUserFilterCriteria = new EbsUserFilterCriteria();
					filter = service.createUserFilter(ebsQueryContext, ebsUserFilterCriteria);
				}

				Predicate criteriaFilter = service.buildCriteriaFilter(ebsCriteria, ebsQueryContext);
				filter = CriteriaBuilderHelper.and(cb, filter, criteriaFilter);
			}
			if (filter != null) {
				cq.where(filter);
			}

			sortBy(sortProperties, ebsQueryContext);
			cq.distinct(true);
			indexList.addAll(QueryHelper.getResultList(em, cq, null, null));
		});
		return indexList;
	}

	@Override
	public List<EbsIndexDto> getEventIndexList(EbsCriteria ebsCriteria, Integer first, Integer max, List<SortProperty> sortProperties) {
		List<Long> indexListIds = getIndexListIds(ebsCriteria, first, max, sortProperties);
		List<EbsIndexDto> indexList = new ArrayList<>();
		Set<Long> addedIds = new HashSet<>();
		CriteriaBuilder cb = em.getCriteriaBuilder();

		IterableHelper.executeBatched(indexListIds, ModelConstants.PARAMETER_LIMIT, batchedIds -> {
			CriteriaQuery<EbsIndexDto> cq = cb.createQuery(EbsIndexDto.class);
			Root<Ebs> ebs = cq.from(Ebs.class);
			EbsQueryContext ebsQueryContext = new EbsQueryContext(cb, cq, ebs);
			EbsJoins ebsJoins = ebsQueryContext.getJoins();
			Join<Ebs, Triaging> triaging = ebsJoins.getTriaging();
			Join<Ebs, SignalVerification> signalVerification = ebsJoins.getSignalVerification();
			Subquery<Long> subqueryAlert = cq.subquery(Long.class);
			Root<EbsAlert> subRootAlert = subqueryAlert.from(EbsAlert.class);
			subqueryAlert.select(cb.max(subRootAlert.get(EbsAlert.ID))).where(cb.equal(subRootAlert.get(EbsAlert.EBS), ebs));

			Join<Ebs, EbsAlert> ebsAlert = ebs.join("ebsAlert", JoinType.LEFT);
			Predicate alertPredicate = cb.or(cb.isNull(ebsAlert.get(EbsAlert.ID)), cb.equal(ebsAlert.get(EbsAlert.ID), subqueryAlert));

			Subquery<Long> subqueryRisk = cq.subquery(Long.class);
			Root<RiskAssessment> subRootRisk = subqueryRisk.from(RiskAssessment.class);
			subqueryRisk.select(cb.max(subRootRisk.get(RiskAssessment.ID))).where(cb.equal(subRootRisk.get(RiskAssessment.EBS), ebs));

			Join<Ebs, RiskAssessment> riskAssessment = ebs.join("riskAssessment", JoinType.LEFT);
			Predicate riskPredicate =
				cb.or(cb.isNull(riskAssessment.get(RiskAssessment.ID)), cb.equal(riskAssessment.get(RiskAssessment.ID), subqueryRisk));

			Predicate verifiedPredicate = cb.equal(signalVerification.get(SignalVerification.VERIFIED), SignalOutcome.EVENT);

			cq.multiselect(
				ebs.get(Ebs.ID),
				ebs.get(Ebs.UUID),
				triaging.get(Triaging.TRIAGING_DECISION),
				triaging.get(Triaging.SIGNAL_CATEGORY),
				signalVerification.get(SignalVerification.VERIFIED),
				signalVerification.get(SignalVerification.NUMBER_OF_DEATH),
				triaging.get(Triaging.DATE_OF_DECISION),
				signalVerification.get(SignalVerification.VERIFICATION_SENT),
				signalVerification.get(SignalVerification.VERIFICATION_COMPLETE_DATE),
				riskAssessment.get(RiskAssessment.RISK_ASSESSMENT),
				ebsAlert.get(EbsAlert.ACTION_INITIATED),
				ebsAlert.get(EbsAlert.RESPONSE_STATUS),
				ebs.get(Ebs.CHANGE_DATE));

			Predicate filter = ebs.get(Ebs.ID).in(batchedIds);
			if (ebsCriteria != null) {
				if (ebsCriteria.getUserFilterIncluded()) {
					EbsUserFilterCriteria ebsUserFilterCriteria = new EbsUserFilterCriteria();
					filter = service.createUserFilter(ebsQueryContext, ebsUserFilterCriteria);
				}

				Predicate criteriaFilter = service.buildCriteriaFilter(ebsCriteria, ebsQueryContext);
				filter = CriteriaBuilderHelper.and(cb, filter, criteriaFilter);
			}

			if (filter != null) {
				cq.where(cb.and(filter, alertPredicate, riskPredicate, verifiedPredicate));
			} else {
				cq.where(cb.and(alertPredicate, riskPredicate, verifiedPredicate));
			}

			sortBy(sortProperties, ebsQueryContext);
			cq.distinct(true);
			indexList.addAll(QueryHelper.getResultList(em, cq, null, null));
		});
		return indexList;
	}

	private List<Long> getIndexListIds(EbsCriteria ebsCriteria, Integer first, Integer max, List<SortProperty> sortProperties) {
		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<Tuple> cq = cb.createTupleQuery();
		Root<Ebs> ebs = cq.from(Ebs.class);
		EbsQueryContext ebsQueryContext = new EbsQueryContext(cb, cq, ebs);

		List<Selection<?>> selections = new ArrayList<>();
		selections.add(ebs.get(Ebs.ID));
		selections.addAll(sortBy(sortProperties, ebsQueryContext));
		cq.multiselect(selections.toArray(new Selection[0]));
		Predicate filter = null;

		if (ebsCriteria != null) {
			if (ebsCriteria.getUserFilterIncluded()) {
				EbsUserFilterCriteria ebsUserFilterCriteria = new EbsUserFilterCriteria();
				filter = service.createUserFilter(ebsQueryContext, ebsUserFilterCriteria);
			}
			Predicate criteriaFilter = service.buildCriteriaFilter(ebsCriteria, ebsQueryContext);
			filter = CriteriaBuilderHelper.and(cb, filter, criteriaFilter);
		}
		if (filter != null) {
			cq.where(filter);
		}
		List<Tuple> ebss = QueryHelper.getResultList(em, cq, first, max);
		return ebss.stream().map(t -> t.get(0, Long.class)).collect(Collectors.toList());
	}

	private List<Selection<?>> sortBy(List<SortProperty> sortProperties, EbsQueryContext ebsQueryContext) {
		List<Selection<?>> selections = new ArrayList<>();
		CriteriaBuilder cb = ebsQueryContext.getCriteriaBuilder();
		CriteriaQuery<?> cq = ebsQueryContext.getQuery();
		Root<Ebs> ebs = cq.from(Ebs.class);

		if (sortProperties != null && !sortProperties.isEmpty()) {
			EbsJoins ebsJoins = ebsQueryContext.getJoins();
			Join<Ebs, Triaging> triaging = ebsJoins.getTriaging();
			Join<Ebs, SignalVerification> signalVerification = ebsJoins.getSignalVerification();
			Join<Ebs, RiskAssessment> riskAssessment = ebs.join("riskAssessment", JoinType.LEFT);
			Join<Ebs, EbsAlert> ebsAlert = ebs.join("ebsAlert", JoinType.LEFT);
			Join<Ebs, Location> location = ebsJoins.getLocation();
			Join<Location, Region> region = ebsJoins.getRegion();
			Join<Location, District> district = ebsJoins.getDistrict();
			Join<Location, Community> community = ebsJoins.getCommunity();

			List<Order> order = new ArrayList<>(sortProperties.size());

			for (SortProperty sortProperty : sortProperties) {
				Expression<?> expression;
				switch (sortProperty.propertyName) {
				case EbsIndexDto.UUID:
				case EbsIndexDto.TRIAGE_DATE:
				case EbsIndexDto.INFORMANT_NAME:
				case EbsIndexDto.INFORMANT_TEL:
				case EbsIndexDto.SOURCE_INFORMATION:
				case EbsIndexDto.REPORT_DATE_TIME:
				case EbsIndexDto.CATEGORY_OF_INFORMANT:
				case EbsIndexDto.PERSON_REGISTERING:
				case EbsIndexDto.PERSON_DESIGNATION:
					expression = ebsQueryContext.getRoot().get(sortProperty.propertyName);
					break;
				case EbsIndexDto.TRIAGING_DECISION_DATE:
					expression = triaging.get(Triaging.DATE_OF_DECISION);
					break;
				case EbsIndexDto.VERIFICATION_SENT:
					expression = signalVerification.get(SignalVerification.VERIFICATION_SENT);
					break;
				case EbsIndexDto.VERIFIED_DATE:
					expression = signalVerification.get(SignalVerification.VERIFICATION_COMPLETE_DATE);
					break;
				case EbsIndexDto.RISK_STATUS:
					expression = riskAssessment.get(RiskAssessment.RISK_ASSESSMENT);
					break;
				case EbsIndexDto.ACTION_INITIATED:
					expression = ebsAlert.get(EbsAlert.ACTION_INITIATED);
					break;
				case EbsIndexDto.RESPONSE_STATUS:
					expression = ebsAlert.get(EbsAlert.RESPONSE_STATUS);
					break;
				case EbsIndexDto.VERIFIED:
					expression = signalVerification.get(SignalVerification.VERIFIED);
					break;
				case EbsIndexDto.SIGNAL_CATEGORY:
					expression = triaging.get(Triaging.SIGNAL_CATEGORY);
					break;
				case EbsIndexDto.TRIAGING_DECISION:
					expression = triaging.get(Triaging.TRIAGING_DECISION);
					break;
				case EbsIndexDto.DEATH:
					expression = signalVerification.get(SignalVerification.NUMBER_OF_DEATH);
					break;
				case EbsIndexDto.EBS_LOCATION:
					expression = region.get(Region.NAME);
					selections.add(expression);
					order.add(sortProperty.ascending ? cb.asc(expression) : cb.desc(expression));
					expression = community.get(Community.NAME);
					break;
				case EbsIndexDto.REGION:
					expression = region.get(Region.NAME);
					break;
				case EbsIndexDto.DISTRICT:
					expression = district.get(District.NAME);
					break;
				case EbsIndexDto.COMMUNITY:
					expression = community.get(Community.NAME);
					break;
				case EbsIndexDto.TOWN:
					expression = location.get(Location.CITY);
					selections.add(expression);
					order.add(sortProperty.ascending ? cb.asc(expression) : cb.desc(expression));
					break;
				default:
					throw new IllegalArgumentException(sortProperty.propertyName);
				}
				order.add(sortProperty.ascending ? cb.asc(expression) : cb.desc(expression));
				selections.add(expression);
			}
			cq.orderBy(order);
		} else {
			Path<Object> changeDate = ebsQueryContext.getRoot().get(Ebs.CHANGE_DATE);
			cq.orderBy(cb.desc(changeDate));
			selections.add(changeDate);
		}

		return selections;
	}

	@Override
	public Page<EbsIndexDto> getIndexPage(EbsCriteria ebsCriteria, Integer offset, Integer size, List<SortProperty> sortProperties) {
		List<EbsIndexDto> ebsIndexList = getIndexList(ebsCriteria, offset, size, sortProperties);
		long totalElementCount = count(ebsCriteria);
		return new Page<>(ebsIndexList, offset, size, totalElementCount);
	}

	@Override
	@RightsAllowed(UserRight._EVENT_EXPORT)
	public List<EbsExportDto> getExportList(EbsCriteria ebsCriteria, Collection<String> selectedRows, Integer first, Integer max) {
		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<EbsExportDto> cq = cb.createQuery(EbsExportDto.class);
		Root<Ebs> ebs = cq.from(Ebs.class);

		// Initialize the context and joins
		EbsQueryContext ebsQueryContext = new EbsQueryContext(cb, cq, ebs);
		EbsJoins ebsJoins = ebsQueryContext.getJoins();
		Join<Location, Region> region = ebsJoins.getRegion();
		Join<Location, District> district = ebsJoins.getDistrict();
		Join<Location, Community> community = ebsJoins.getCommunity();
		Join<Ebs, Triaging> triaging = ebsJoins.getTriaging();
		Join<Ebs, SignalVerification> signalVerification = ebsJoins.getSignalVerification();
		Join<Ebs, RiskAssessment> riskAssessment = ebs.join("riskAssessment", JoinType.LEFT);
		Join<Ebs, EbsAlert> ebsAlert = ebs.join("ebsAlert", JoinType.LEFT);
		cq.multiselect(
			ebs.get(Ebs.UUID),
			ebs.get(Ebs.INFORMANT_NAME),
			ebs.get(Ebs.INFORMANT_TEL),
			ebs.get(Ebs.REPORT_DATE_TIME),
			ebs.get(Ebs.SOURCE_INFORMATION),
			ebs.get(Ebs.SOURCE_NAME),
			ebs.get(Ebs.SOURCE_URL),
			region.get(Region.NAME),
			district.get(District.NAME),
			community.get(Community.NAME),
			ebs.get(Ebs.EBS_LATITUDE),
			ebs.get(Ebs.EBS_LONGITUDE),
			ebs.get(Ebs.EBS_LATLONG),
			ebs.get(Ebs.DESCRIPTION_OCCURANCE),
			ebs.get(Ebs.PERSON_REGISTERING),
			ebs.get(Ebs.PERSON_DESIGNATION),
			ebs.get(Ebs.PERSON_PHONE),
			ebs.get(Ebs.AUTOMATIC_SCANNING_TYPE),
			ebs.get(Ebs.MANUAL_SCANNING_TYPE),
			ebs.get(Ebs.SCANNING_TYPE),
			ebs.get(Ebs.OTHER),
			ebs.get(Ebs.CATEGORY_OF_INFORMANT),
			ebs.get(Ebs.OTHER_INFORMANT),
			triaging.get(Triaging.SUPERVISOR_REVIEW),
			triaging.get(Triaging.REFERRED),
			triaging.get(Triaging.SPECIFIC_SIGNAL),
			triaging.get(Triaging.SIGNAL_CATEGORY),
			triaging.get(Triaging.HEALTH_CONCERN),
			triaging.get(Triaging.HUMAN_COMMUNITY_CATEGORY_DETAILS),
			triaging.get(Triaging.HUMAN_FACILITY_CATEGORY_DETAILS),
			triaging.get(Triaging.HUMAN_LABORATORY_CATEGORY_DETAILS),
			triaging.get(Triaging.ANIMAL_COMMUNITY_CATEGORY_DETAILS),
			triaging.get(Triaging.ANIMAL_FACILITY_CATEGORY_DETAILS),
			triaging.get(Triaging.ANIMAL_LABORATORY_CATEGORY_DETAILS),
			triaging.get(Triaging.ENVIRONMENTAL_CATEGORY_DETAILS),
			triaging.get(Triaging.POE_CATEGORY_DETAILS),
			triaging.get(Triaging.OCCURRENCE_PREVIOUSLY),
			triaging.get(Triaging.TRIAGING_DECISION),
			triaging.get(Triaging.DATE_OF_DECISION),
			triaging.get(Triaging.REFERRED_TO),
			triaging.get(Triaging.OUTCOME_SUPERVISOR),
			triaging.get(Triaging.NOT_SIGNAL),
			triaging.get(Triaging.CATEGORY_DETAILS_LEVEL),
			triaging.get(Triaging.POTENTIAL_RISK),
			signalVerification.get(SignalVerification.VERIFICATION_SENT),
			signalVerification.get(SignalVerification.VERIFIED),
			signalVerification.get(SignalVerification.VERIFICATION_COMPLETE_DATE),
			signalVerification.get(SignalVerification.DATE_OF_OCCURRENCE),
			signalVerification.get(SignalVerification.NUMBER_OF_PERSON_ANIMAL),
			signalVerification.get(SignalVerification.NUMBER_OF_DEATH),
			signalVerification.get(SignalVerification.DESCRIPTION),
			signalVerification.get(SignalVerification.WHY_NOT_VERIFY),
			signalVerification.get(SignalVerification.NUMBER_OF_PERSON_CASES),
			signalVerification.get(SignalVerification.NUMBER_OF_DEATH_PERSON),
			riskAssessment.get(RiskAssessment.MORBIDITY_MORTALITY),
			riskAssessment.get(RiskAssessment.MORBIDITY_MORTALITY_COMMENT),
			riskAssessment.get(RiskAssessment.SPREAD_PROBABILITY),
			riskAssessment.get(RiskAssessment.SPREAD_PROBABILITY_COMMENT),
			riskAssessment.get(RiskAssessment.CONTROL_MEASURES),
			riskAssessment.get(RiskAssessment.CONTROL_MEASURES_COMMENT),
			riskAssessment.get(RiskAssessment.RISK_ASSESSMENT),
			riskAssessment.get(RiskAssessment.ASSESSMENT_DATE),
			ebsAlert.get(EbsAlert.ACTION_INITIATED),
			ebsAlert.get(EbsAlert.RESPONSE_STATUS),
			ebsAlert.get(EbsAlert.RESPONSE_DATE),
			ebsAlert.get(EbsAlert.DETAILS_RESPONSE_ACTIVITIES),
			ebsAlert.get(EbsAlert.DETAILS_GIVEN),
			ebsAlert.get(EbsAlert.ALERT_ISSUED),
			ebsAlert.get(EbsAlert.DETAILS_ALERT_USED),
			ebsAlert.get(EbsAlert.ALERTDATE));
		cq.distinct(true);
		Predicate filter = service.createUserFilter(ebsQueryContext);
		if (ebsCriteria != null) {
			Predicate criteriaFilter = service.buildCriteriaFilter(ebsCriteria, ebsQueryContext);
			if (criteriaFilter != null) {
				filter = CriteriaBuilderHelper.and(cb, filter, criteriaFilter);
			}
		}
		if (CollectionUtils.isNotEmpty(selectedRows)) {
			Predicate selectedRowsFilter = CriteriaBuilderHelper.andInValues(selectedRows, filter, cb, ebs.get(Ebs.UUID));
			if (selectedRowsFilter != null) {
				filter = selectedRowsFilter;
			}
		}
		if (filter != null) {
			cq.where(filter);
		} else {
			System.out.print("Filter predicate is null, no where clause will be applied.");
		}
		cq.orderBy(cb.desc(ebs.get(Ebs.UUID)));
		return QueryHelper.getResultList(em, cq, first, max);
	}

	@Override
	public List<String> getArchivedUuidsSince(Date since) {

		User user = userService.getCurrentUser();

		if (user == null) {
			return Collections.emptyList();
		}

		return service.getArchivedUuidsSince(since);
	}

	@Override
	public void validate(EbsDto ebs) throws ValidationRuntimeException {

		LocationDto location = ebs.getEbsLocation();
		CountryReferenceDto locationCountry = location.getCountry();
		CountryReferenceDto serverCountry = countryFacade.getServerCountry();
		boolean regionAndDistrictRequired = serverCountry == null
			? locationCountry == null
			: locationCountry == null || serverCountry.getIsoCode().equalsIgnoreCase(locationCountry.getIsoCode());

		if (location.getRegion() == null && regionAndDistrictRequired) {
			throw new ValidationRuntimeException(I18nProperties.getValidationError(Validations.validRegion));
		}
		if (location.getDistrict() == null && regionAndDistrictRequired) {
			throw new ValidationRuntimeException(I18nProperties.getValidationError(Validations.validDistrict));
		}

		// Check whether there are any infrastructure errors
		if (location.getDistrict() != null && !districtFacade.getByUuid(location.getDistrict().getUuid()).getRegion().equals(location.getRegion())) {
			throw new ValidationRuntimeException(I18nProperties.getValidationError(Validations.noDistrictInRegion));
		}
		if (location.getCommunity() != null
			&& !communityFacade.getByUuid(location.getCommunity().getUuid()).getDistrict().equals(location.getDistrict())) {
			throw new ValidationRuntimeException(I18nProperties.getValidationError(Validations.noCommunityInDistrict));
		}
	}

	@Override
	public EbsReferenceDto toRefDto(Ebs ebs) {
		return toReferenceDto(ebs);
	}

	public EbsDto convertToDetailedReferenceDto(Ebs source, Pseudonymizer pseudonymizer) {

		EbsDto ebsDto = toDto(source);
		pseudonymizeDto(source, ebsDto, pseudonymizer, service.inJurisdictionOrOwned(source));

		return ebsDto;
	}

	public void pseudonymizeDto(Ebs ebs, EbsDto dto, Pseudonymizer<EbsDto> pseudonymizer, boolean inJurisdiction) {

		if (dto != null) {
			pseudonymizer.pseudonymizeDto(EbsDto.class, dto, inJurisdiction, e -> {
				pseudonymizer.pseudonymizeUser(ebs.getReportingUser(), userService.getCurrentUser(), dto::setReportingUser);
			});
		}
	}

	protected void restorePseudonymizedDto(EbsDto dto, EbsDto existingDto, Ebs ebs, Pseudonymizer<EbsDto> pseudonymizer) {
		if (existingDto != null) {
			boolean inJurisdiction = service.inJurisdictionOrOwned(ebs);
			pseudonymizer.restorePseudonymizedValues(EbsDto.class, dto, existingDto, inJurisdiction);
			pseudonymizer.restoreUser(ebs.getReportingUser(), userService.getCurrentUser(), dto, dto::setReportingUser);
		}
	}

	public Ebs fillOrBuildEntity(@NotNull EbsDto source, Ebs target, boolean checkChangeDate) {
		boolean targetWasNull = isNull(target);
		target = DtoHelper.fillOrBuildEntity(source, target, Ebs::new, checkChangeDate);

		target.setInformantName(source.getInformantName());
		target.setInformantTel(source.getInformantTel());
		target.setEndDate(source.getEndDate());
		target.setReportDateTime(source.getReportDateTime());
		target.setCategoryOfInformant(source.getCategoryOfInformant());
		target.setEbsLocation(locationFacade.fromDto(source.getEbsLocation(), checkChangeDate));
		target.setResponsibleUser(userService.getByReferenceDto(source.getResponsibleUser()));
		target.setDeleted(source.isDeleted());
		target.setDeletionReason(source.getDeletionReason());
		target.setOtherDeletionReason(source.getOtherDeletionReason());
		target.setEbsLatLon(source.getEbsLatLon());
		target.setAutomaticScanningType(source.getAutomaticScanningType());
		target.setManualScanningType(source.getManualScanningType());
		target.setScanningType(source.getScanningType());
		target.setDescriptionOccurrence(source.getDescriptionOccurrence());
		target.setOther(source.getOther());
		target.setPersonDesignation(source.getPersonDesignation());
		target.setPersonPhone(source.getPersonPhone());
		target.setPersonRegistering(source.getPersonRegistering());
		target.setSourceName(source.getSourceName());
		target.setSourceInformation(source.getSourceInformation());
		target.setDateOnset(source.getDateOnset());
		target.setEbsLongitude(source.getEbsLongitude());
		target.setEbsLatitude(source.getEbsLatitude());
		if (source.getTriaging() == null) {
			source.setTriaging(TriagingDto.build());
		}
		target.setTriaging(triagingFacade.fillOrBuildEntity(source.getTriaging(), target.getTriaging(), false));
		if (source.getSignalVerification() == null) {
			source.setSignalVerification(SignalVerificationDto.build());
		}
		target
			.setSignalVerification(signalVerificationFacade.fillOrBuildEntity(source.getSignalVerification(), target.getSignalVerification(), false));
		target.setOtherInformant(source.getOtherInformant());
		return target;
	}

	/**
	 * Archives all ebss that have not been changed for a defined amount of days
	 *
	 * @param daysAfterEbsGetsArchived
	 *            defines the amount of days
	 */
	@Override
	@TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
	@RightsAllowed(UserRight._SYSTEM)
	public void archiveAllArchivableEbss(int daysAfterEbsGetsArchived) {

		archiveAllArchivableEbss(daysAfterEbsGetsArchived, LocalDate.now());
	}

	@Override
	@RightsAllowed(UserRight._EVENT_ARCHIVE)
	public ProcessedEntity archive(String eventUuid, Date endOfProcessingDate) {
		return super.archive(eventUuid, endOfProcessingDate);
	}

	@Override
	@RightsAllowed(UserRight._EVENT_ARCHIVE)
	public List<ProcessedEntity> archive(List<String> eventUuids) {
		return super.archive(eventUuids);
	}

	@Override
	@RightsAllowed(UserRight._EVENT_ARCHIVE)
	public List<ProcessedEntity> dearchive(List<String> eventUuids, String dearchiveReason) {
		return super.dearchive(eventUuids, dearchiveReason);
	}

	@Override
	@RightsAllowed(UserRight._SYSTEM)
	public void archiveAllArchivableEbss(int daysAfterEbsGetsArchived, @NotNull LocalDate referenceDate) {

		LocalDate notChangedSince = referenceDate.minusDays(daysAfterEbsGetsArchived);

		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<String> cq = cb.createQuery(String.class);
		Root<Ebs> from = cq.from(Ebs.class);

		Timestamp notChangedTimestamp = Timestamp.valueOf(notChangedSince.atStartOfDay());
		cq.where(
			cb.equal(from.get(Ebs.ARCHIVED), false),
			cb.equal(from.get(Ebs.DELETED), false),
			cb.not(service.createChangeDateFilter(cb, from, notChangedTimestamp)));
		cq.select(from.get(Ebs.UUID)).distinct(true);
		List<String> ebsUuids = em.createQuery(cq).getResultList();

		if (!ebsUuids.isEmpty()) {
			archive(ebsUuids);
		}
	}

	@Override
	public boolean doesExternalTokenExist(String externalToken, String ebsUuid) {
		return service.exists(
			(cb, ebsRoot, cq) -> CriteriaBuilderHelper
				.and(cb, cb.notEqual(ebsRoot.get(Ebs.UUID), ebsUuid), cb.notEqual(ebsRoot.get(Ebs.DELETED), Boolean.TRUE)));
	}

	@Override
	public Set<RegionReferenceDto> getAllRegionsRelatedToEbsUuids(List<String> uuids) {
		Set<RegionReferenceDto> regionReferenceDtos = new HashSet<>();
		IterableHelper.executeBatched(uuids, ModelConstants.PARAMETER_LIMIT, batchedUuids -> {
			CriteriaBuilder cb = em.getCriteriaBuilder();
			CriteriaQuery<String> cq = cb.createQuery(String.class);
			Root<Ebs> ebsRoot = cq.from(Ebs.class);
			Join<Ebs, Location> locationJoin = ebsRoot.join(Ebs.EBS_LOCATION, JoinType.INNER);
			Join<Location, Region> regionJoin = locationJoin.join(Location.REGION, JoinType.INNER);

			cq.select(regionJoin.get(Region.UUID)).distinct(true);
			cq.where(ebsRoot.get(Ebs.UUID).in(batchedUuids));

			em.createQuery(cq).getResultList().stream().map(RegionReferenceDto::new).forEach(regionReferenceDtos::add);
		});
		return regionReferenceDtos;
	}

	@Override
	public String getUuidByCaseUuidOrPersonUuid(String searchTerm) {
		return service.getUuidByCaseUuidOrPersonUuid(searchTerm);
	}

	@Override
	public void updateExternalData(@Valid List<ExternalDataDto> externalData) throws ExternalDataUpdateException {
		service.updateExternalData(externalData);
	}

	@Override
	public Integer saveBulkEbs(List<String> ebsUuidList, EbsDto updatedTempEbs) {
		return 0;
	}

	@Override
	public boolean hasRegionAndDistrict(String ebsUuid) {
		return service.hasRegionAndDistrict(ebsUuid);
	}

	@Override
	public void setRiskAssessmentAssociations(EbsReferenceDto ebsRef) {

		final Ebs ebs = ebsService.getByUuid(ebsRef.getUuid());
		List<RiskAssessment> riskAssessments = ebs.getRiskAssessment().stream().filter(risks -> risks.getEbs() == null).collect(Collectors.toList());

		if (riskAssessments.size() > 0) {
			riskAssessments.forEach(risk -> {
				risk.setEbs(ebs);
				riskAssessmentService.ensurePersisted(risk);
			});
		}
	}

	@Override
	public void setEbsAlertAssociations(EbsReferenceDto ebsRef) {

		final Ebs ebs = ebsService.getByUuid(ebsRef.getUuid());
		List<EbsAlert> ebsAlerts = ebs.getEbsAlert().stream().filter(alerts -> alerts.getEbs() == null).collect(Collectors.toList());

		if (ebsAlerts.size() > 0) {
			ebsAlerts.forEach(alert -> {
				alert.setEbs(ebs);
				ebsAlertService.ensurePersisted(alert);
			});
		}
	}

	@Override
	protected String getDeleteReferenceField(DeletionReference deletionReference) {
		if (deletionReference == DeletionReference.END) {
			return Ebs.REPORT_DATE_TIME;
		}

		return super.getDeleteReferenceField(deletionReference);
	}

	@Override
	protected DeletableEntityType getDeletableEntityType() {
		return DeletableEntityType.EBS;
	}

	protected CoreEntityType getCoreEntityType() {
		return CoreEntityType.EBS;
	}

	@Override
	public boolean isInJurisdictionOrOwned(String uuid) {
		return service.inJurisdictionOrOwned(service.getByUuid(uuid));
	}

	@LocalBean
	@Stateless
	public static class EbsFacadeEjbLocal extends EbsFacadeEjb {

		public EbsFacadeEjbLocal() {
		}

		@Inject
		public EbsFacadeEjbLocal(EbsService service, UserService userService) {
			super(service, userService);
		}
	}

}
