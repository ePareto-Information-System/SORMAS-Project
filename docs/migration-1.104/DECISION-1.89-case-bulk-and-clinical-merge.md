# 1.89 case bulk edit and clinical-visit merge decisions

Status: both recommended paths approved on 2026-11-30 and implemented in the local 1.89 merge. The bulk methods now return per-case success or ineligible status while retaining Ghana's save and exception propagation; the clinical-visit copy retains Ghana's helper and save call. API and backend compilation pass. The targeted case bulk-edit success regression and a new failure-propagation regression each pass 1/1. The success fixture aligns H2 person.cadre_id nullability with deployed Ghana SQL and uses an explicit current-user DTO factory. Facility-transfer and clinical-visit permission tests remain pending. No 1.89 case behavior has been committed.

## Case bulk edit result contract

Affected paths: `sormas-api/.../caze/CaseFacade.java`, `sormas-backend/.../caze/CaseFacadeEjb.java`, `sormas-ui/.../caze/CaseController.java`, and `CaseFacadeEjbTest.java`. Ghana's baseline `saveBulkCase` and `saveBulkEditWithFacilities` return `Integer` counts. For each editable case they call `updateCaseWithBulkData` and `doSave`; a thrown save exception is not caught inside the loop. The existing user action therefore receives a changed-case count on success and a failed operation on an exception. The enclosing EJB transaction needs verification before an atomicity claim is made.

Upstream v1.89.0 (`71625a685b1d1ac3e681d33dbd34464a154e751a`, including bulk-edit work `1b1280e5ecc`) changes both facade methods to return `List<ProcessedEntity>`. It records `SUCCESS`, `NOT_ELIGIBLE`, or `INTERNAL_FAILURE` for each UUID, catches exceptions inside the loop, and logs them. The currently staged API and UI expect the upstream list, while the backend implementation is conflicted. Ghana's case edits, facility transfer logic, permissions and tests must remain. No database object, Android column, REST endpoint, import, export or synchronization field is directly changed by this result contract; case data and UI failure reporting can differ.

The alternatives are:

1. **Recommended:** return `List<ProcessedEntity>` for API compatibility while retaining Ghana's loop, `doSave`, facility handling, and exception propagation. Record `SUCCESS` or `NOT_ELIGIBLE` for completed cases. The UI can count successes from the list; a thrown failure still fails the operation. This preserves Ghana's observed failure behavior while adapting the response shape. A future separately reviewed endpoint could offer per-case recovery. Reversible at code level before deployment; test both successful and failing bulk edits and the UI result summary.
2. Catch each exception as upstream does. This enables per-case failure reporting, but can leave earlier case changes in the same request and can interact unpredictably with a transaction marked rollback-only. It changes Ghana's failure behavior and needs a product and transaction decision. Reversal after deployment may change what operators expect; test mixed-success batches, transaction outcome and retry behavior on a controlled database.

## Clinical-visit copy during case merge

Affected paths: `CaseFacadeEjb.mergeCase`, `ClinicalVisitFacadeEjb`, backend `DtoHelper`, API `DtoCopyHelper`, and case merge tests. Ghana's baseline copies a clinical-visit DTO with `DtoHelper.copyDtoValues` and calls `clinicalVisitFacade.saveClinicalVisit(newClinicalVisit, leadCaseUuid, false)`. The upstream v1.89.0 path calls `DtoCopyHelper.copyDtoValues` and `saveClinicalVisitForMergedCases(newClinicalVisit, leadCaseUuid, false)`. Upstream change `51d2ce51ccd` introduced the wrapper while addressing access denied errors for a national user.

The two DTO copy method bodies match after accounting for helper class names. The upstream `saveClinicalVisitForMergedCases` delegates to the same three-argument `saveClinicalVisit` implementation as the Ghana call, but it carries `@RightsAllowed(UserRight._CASE_CREATE)`. The direct three-argument method has no such annotation. Whether that annotation changes authorization on this internal EJB call must be proven. A wrong choice could deny a Ghana case merge or allow an unauthorized clinical visit. No schema, Android or REST shape changes are involved; case merge UI, permissions and copied clinical symptoms are affected.

The alternatives are:

1. **Recommended pending proof:** retain the Ghana call and test a national user with the Ghana case-merge rights, plus a user without case-create permission. Keep the upstream wrapper available for callers that need it. This avoids a silent change to Ghana's merge permission path. The choice is reversible at code level; tests must verify copied visits, symptoms, history and permission denial.
2. Use the upstream wrapper after proving that its `_CASE_CREATE` requirement matches the intended Ghana merge permission model. This may address the upstream national-user access issue, but could reject a Ghana role that can merge cases without creating them. The choice is reversible at code level; the same tests are required.

Automatic approval review rejected selecting the Ghana clinical-visit call on 2026-11-30 because the distinct authorization annotation had not been proven equivalent. The recommendation was subsequently approved for implementation with permission tests. The final choice and test results must be recorded before committing.
