# 1.89 decision: surveillance reports during case merge

Status: **Ghana behavior approved on 2026-12-06.** Keep the surveillance-report transfer commented out. The 1.89 checkpoint was committed as `a032f1a1e11`; the known case-merge test mismatch remains recorded.

## Workflow and history

Ghana's case importer and `MergeImportedCasesGrid` call `CaseFacade.mergeCase(leadUuid, otherUuid)` and then delete the duplicate case. The protected Ghana `gh-release-1.87.1` baseline comments out the surveillance-report transfer in `CaseFacadeEjb.mergeCase` (commit `f08714690927`, the Ghana case-based-form merge of 2024-02-08). The case detail side-panel block for surveillance reports is also commented out in Ghana `CaseDataView` (commit `152f44dae952`, 2025-07-17). These choices may be intentional deployed behavior; no reason for them is recorded in those commits. The original Ghana `CaseFacadeEjbTest.testMergeCase` nevertheless expects one report on the lead case, so the protected baseline contains a code/test contradiction.

Upstream `v1.89.0` at `71625a685b1d1ac3e681d33dbd34464a154e751a` includes the report-transfer behavior introduced by upstream commit `c4589557255` (#5706). For each report linked to the discarded case, upstream changes its `caze` reference to the lead case and saves it. The current Ghana-preserving merge left Ghana's commented block intact; the focused case merge test gets zero reports for the lead case where it expects one.

Relevant paths and symbols: `sormas-backend/src/main/java/de/symeda/sormas/backend/caze/CaseFacadeEjb.java` (`mergeCase`); `sormas-backend/src/main/java/de/symeda/sormas/backend/caze/surveillancereport/SurveillanceReportService.java` (`getByCaseUuids`); `sormas-backend/src/test/java/de/symeda/sormas/backend/caze/CaseFacadeEjbTest.java` (`testMergeCase`); `sormas-ui/src/main/java/de/symeda/sormas/ui/caze/CaseDataView.java`; `sormas-ui/src/main/java/de/symeda/sormas/ui/caze/importer/CaseImporter.java`; and `sormas-ui/src/main/java/de/symeda/sormas/ui/caze/MergeImportedCasesGrid.java`.

## Code and data comparison

| Area | Protected Ghana baseline | Upstream 1.89 |
| --- | --- | --- |
| Merge reports | The entire report-transfer loop is commented out. | `getByCaseUuids(otherUuid)`, set each report's `caze` to the lead case, then save. |
| Case UI | Surveillance-report side panel is commented out. | Side panel is active when `SURVEILLANCE_REPORTS` is enabled. |
| Test | `testMergeCase` expects one report on the lead case despite the commented loop. | The same expectation matches upstream's active loop. |
| Storage | `surveillancereports.caze_id` is a single foreign key; `_history` and versioning trigger record changes. | Same one-case association; no new schema operation is required to move the foreign key. |

The case importer deletes the duplicate case after the merge. With Ghana's current code, its report retains `caze_id` pointing at that discarded case and is absent from `getByCaseUuids(leadUuid)`. Existing report UUIDs and linked external messages remain in the database; the lead-case report list and case-level exports or downstream integrations can miss the report. Moving the foreign key retains the report row, UUID and external-message link, but changes which case owns it. The UI panel is a separate Ghana decision and is not being re-enabled here.

No table, column, index, constraint, trigger, enum, permission or Android column is deleted by either option. `surveillancereports`, `surveillancereports_history`, the case foreign key, report DTO/facade, case imports, case UI and external-message associations are affected. The Android source search found no direct surveillance-report entity; mobile synchronization and any external consumer of case report associations still need verification. Production data is not changed by this code decision until operators merge cases after deployment; those future merges would change report ownership if transfer is enabled.

## Options

1. **Selected on 2026-12-06: preserve Ghana's commented transfer.** Reports remain linked to the discarded case. This is the most conservative deployed behavior. The contradictory merge-test expectation would need an explicitly reviewed update that still tests report retention on the discarded case; the lead-case workflow may continue to miss reports. Reversible in code, but reports already left behind require a separate forward data reconciliation if the team later wants them visible on lead cases.
2. **Alternative for a later change: move existing report rows to the lead case as upstream does, without deleting or duplicating them.** Keep the Ghana case UI panel commented out and preserve report UUIDs, external-message links, permissions and history. This satisfies the existing merge-test expectation and keeps reports with the surviving case after duplicate deletion. It changes Ghana's current association behavior and is not selected for this merge. The code is reversible; reversing case merges performed after deployment would require original associations from history or a backup and must be planned as a controlled data operation.
3. **Keep `caze_id` on the discarded case and expose a separate association to the lead case.** This preserves original ownership while making reports discoverable from the lead. It needs a new forward-only Ghana schema design above 683 or a carefully scoped virtual relation, plus API, permission, export and synchronization review. It is more complex and may expose the same report twice. A new relation could be rolled back in code, but any deployed association data would need migration planning.

If a later change selects option 2, verify report count and UUID before and after merge; external-message association; `_history` trigger output; permission success/denial; case import and manual merge; repeated startup; and no report deletion. Review both Ghana and upstream tests. The separate case-detail side-panel decision remains open and its baseline commented state will be preserved until explicitly changed.

## Recorded decision and reversal

The user directed this merge to keep Ghana behavior. Therefore the report-transfer block in `CaseFacadeEjb.mergeCase` stays commented, and the Ghana case-detail report panel stays commented. No report ownership changes are introduced by the 1.89 merge. This preserves a known workflow consequence: after a duplicate case is deleted, its report can remain associated with that duplicate and be absent from lead-case queries. `CaseFacadeEjbTest.testMergeCase` already expects the upstream transfer, so that assertion does not match the chosen Ghana behavior. Do not report that focused test as passing. No new test is being added for this decision.

To change the behavior later, review the import and manual case-merge callers, enable or adapt the report-transfer loop in a later code commit, and validate report ownership, external-message links, permissions, history and exports. Existing reports left on duplicates would need an explicit data audit and controlled forward reconciliation; changing the code alone would affect only future case merges. Do not blindly revert the 1.89 merge commit or rewrite deployed history.
