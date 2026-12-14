# Ghana SORMAS migration conflict register

This is the review index for conflicts encountered while merging SORMAS Foundation upstream into the Ghana baseline on `gh-release-1.104`. Release tags are internal progress checkpoints on this single branch. Keep every conflict in the release CSV, including resolved conflicts, and link this index from the final pull request. A source resolution remains provisional until its release verification gate passes. The [management decision summary](MANAGEMENT_DECISIONS.md) describes operational effects and later reversal work.

| Release | Complete conflict sheet | State |
| --- | --- | --- |
| 1.88 | [1.88 conflict sheet](release-1.88-conflicts.csv) | Merged and committed; see the [migration report](MIGRATION_REPORT.md) for verification. |
| 1.89 | [1.89 conflict sheet](release-1.89-conflicts.csv) | 64 conflict paths at merge start, seventeen nontextual conflicts found by compilation and testing, and one separately tracked case-merge behavior conflict; checkpoint committed as `a032f1a1e11`; remaining verification is tracked in the migration report. |
| 1.93 | [1.93 conflict sheet](release-1.93-conflicts.csv) | 28 textual conflicts and three integration-discovered decisions resolved; focused verification passed; merge committed and pushed as `db6698d1671d`; live checks remain open. |
| 1.90 | [1.90 conflict sheet](release-1.90-conflicts.csv) | 24 textual, three compiler-discovered and five integration-discovered decisions resolved; focused verification complete, merge committed as 09f9f4ab0ab; live workflow checks remain open. |
| 1.91 | [1.91 conflict sheet](release-1.91-conflicts.csv) | 38 textual and eight integration-discovered decisions resolved; source compiles and isolated backend/mobile schema checks pass. Checkpoint commit and live workflow checks pending. |
| 1.95 | [1.95 conflict sheet](release-1.95-conflicts.csv) | 57 textual conflicts and 22 integration-discovered decisions resolved; source and REST builds, localization and PostgreSQL fixture checks pass. Seven focused existing backend tests pass; Android build pending; merge committed as 7dc90847ada. |
| 1.96 | [1.96 conflict sheet](release-1.96-conflicts.csv) | 69 textual conflicts source-resolved, plus integration decisions. API/backend/UI, REST and Android compilation, localization and isolated PostgreSQL 699 pass. Existing classification and permission test differences remain under review; merge committed as `0abe7b8567a` and pushed; live gates open. |
| 1.97 | [1.97 conflict sheet](release-1.97-conflicts.csv) | 37 textual conflicts and ten integration decisions resolved. Builds, REST contract, Android compilation, localization and PostgreSQL 700-705 fixture pass; four focused existing tests pass; merge committed as `82abb1b6aa3` and pushed. |
| 1.98 | [1.98 conflict sheet](release-1.98-conflicts.csv) | Six textual conflicts and three integration decisions resolved. Source/REST builds, API/Android locale audit and Swagger operation check pass; Android app/test-source compilation passes; merge committed as `cb08c4a5f30` and pushed. |
| 1.99 | [1.99 conflict sheet](release-1.99-conflicts.csv) | 41 textual conflicts and fourteen integration decisions source-resolved. Source/REST/Android builds, localization and isolated PostgreSQL 706-709 pass; 42 of 43 focused backend tests pass (one inherited export configuration failure); merge committed as `cf9ce7bfe3f` and pushed. |
| 1.100 | [1.100 conflict sheet](release-1.100-conflicts.csv) | 34 textual conflicts and seven additional decisions resolved in merge commit 12b324a84fd. Reactor and REST builds, localization and isolated PostgreSQL 710-713 pass; Android compilation and six focused existing backend tests pass. |
| 1.101 | [1.101 conflict sheet](release-1.101-conflicts.csv) | Eleven textual conflicts and one integration-discovered locale cleanup resolved in merge commit 9ae63c6a827. API/backend/UI and REST builds, isolated PostgreSQL 714-716, ten-resource locale audit, Android compilation and four existing survey tests pass. |
| 1.102 | [1.102 conflict sheet](release-1.102-conflicts.csv) | Merge commit 25479ea394d: all 67 textual conflicts and eleven integration conflicts source-resolved; API/backend/UI and REST package passed; full fresh-schema PostgreSQL migration fixture passed; Android app and test-source compile passed; 15 selected existing backend tests passed; live application and device synchronization validation pending. |
| 1.103 | [1.103 conflict sheet](release-1.103-conflicts.csv) | Merge commit f4afec846b7 pushed: all 65 textual conflicts source-resolved and documented. API/backend/UI compile, REST package, default/en-GH key audit, isolated PostgreSQL 735-758 and SQLite case 423, Android app/test-source compile, and eight selected existing backend tests pass. Live browser, realistic snapshot and device sync checks remain open. |
| 1.104 | [1.104 conflict sheet](release-1.104-conflicts.csv) | Final upstream merge active at tag target 06f0c2d1146: 91 direct conflicts inventoried; database, Android, source and verification decisions in progress. |

Each CSV row records the module, path, feature, Ghana customization, conflict class, database and Android impact, proposed deletion, and resolution status. The row remains in the sheet after resolution so the final review includes the complete conflict history. Proposed deletions are also reviewed separately for each release: [1.88](release-1.88-proposed-deletions.txt) and [1.89](release-1.89-proposed-deletions.md).

## 1.91 high-impact resolutions

| Area | Ghana behavior retained | Upstream change integrated | Verification and remaining work |
| --- | --- | --- | --- |
| Database history | Ghana deployed migration numbers and rows through 684 | Upstream 529/530 ported as Ghana 685/686 | Both operations applied twice on isolated PostgreSQL; realistic Ghana snapshot pending. |
| Android offline storage | Ghana upgrade cases through 416 | Upstream default-infrastructure case 354 ported as Ghana 417; target 418 | Android Java compile and SQLite fixture passed; on-device upgrade and sync pending. |
| Case and sample forms | Ghana disease-specific controls, laboratory selection and facility workflow | Upstream UserField and default-jurisdiction feature behavior | UI reactor compiles; browser workflow checks pending. |
| Synchronization | Ghana EBS, risk, alert and dynamic form entities | Upstream feature-gated sync helpers | Android Java compiles; real offline sync pending. |
| Pathogen-test prompts | Ghana positive-result selection, including unverified results | Upstream case-surveillance feature gate and DTO overload | UI compiles; human workflow check pending. |
| Mobile officer editor | Ghana editable case officer spinner | Upstream read control kept only on read view | Android Java compilation passed after the Ghana edit control was retained. |

## 1.89 conflicts requiring focused review

| Area | Ghana behavior to preserve | Upstream addition or conflict | Current resolution or decision |
| --- | --- | --- | --- |
| Pathogen test DTO | Ghana laboratory fields and its existing disease validation behavior | Environmental sample parent and upstream disease validation | Added the environmental parent to the DTO; retained Ghana's validation behavior. Tests pending. |
| Pathogen test form and controller | Ghana ILI, Cholera, Mpox, and other disease-specific laboratory fields; received-date check; ILI save rule | General environmental sample form, create, and edit paths | Kept Ghana's human-sample form and save path; added a separate environmental field path and parent-aware edit. Tests pending. |
| Pathogen test backend | Ghana final laboratory result calculation and optional automatic case update | Environmental tests have no human sample parent | Added environmental query and guards for human-sample-only result and case handling. Database and tests pending. |
| EBS bulk delete and archive | Ghana returns successful UUID strings, catches external-surveillance and access failures, and forwards archive changes | Upstream inherited `DeletableFacade` returns per-entity status objects for delete and archive | Approved delete adapter and archive return adapter implemented locally; backend tests pending. See the [EBS bulk-delete decision](DECISION-1.89-ebs-bulk-delete.md). |
| Sample grid | Ghana bulk test results, referrals, and admin delete/restore actions | Upstream split the sample grid into human and environmental components | Preserved the Ghana class and actions; added an abstract grid for the upstream components. Build and workflow tests pending. |
| Case bulk edit | Ghana returns a count and propagates save failures | Upstream returns a status for each case and catches individual failures | Approved per-case result adapter implemented locally while retaining Ghana failure propagation; tests pending. See the [case bulk and clinical-visit decision](DECISION-1.89-case-bulk-and-clinical-merge.md). |
| Clinical-visit case merge | Ghana copies the DTO through `DtoHelper` and calls `saveClinicalVisit` | Upstream copies through `DtoCopyHelper` and calls `saveClinicalVisitForMergedCases`, which has a different rights annotation | Approved Ghana path retained locally; permission tests pending. See the [decision report](DECISION-1.89-case-bulk-and-clinical-merge.md). |
| Surveillance reports during case merge | Ghana comments out report transfer and later deletes the duplicate case | Upstream moves report ownership to the lead case; the existing merge test expects it | User decision on 2026-12-06: preserve Ghana's commented transfer. The existing lead-case test expectation remains inconsistent with this behavior. See the [report-ownership decision](DECISION-1.89-case-merge-reports.md). |
| Import progress | Ghana merge/pick counters and manual import controls | Upstream changed the progress component API | Preserved the Ghana controls and added upstream-compatible adapters. Tests pending. |
| Case import user context | Ghana importer receives an acting user but its detailed export configuration uses the request-bound UI provider | Headless sample-import regression has no request-bound UI | Export configuration now uses the same acting user passed to the importer; case/sample import with Ghana laboratory assertions passed 1/1. |
| Facility lookup for import | Ghana `getByNameAndType` returned null since Ghana commit `01f4ca2bb5db` | Upstream 1.89 resolves matching facilities through the existing service | Adapted upstream lookup while retaining Ghana facility data and other facade behavior; case/sample import passed 1/1. |
| Backend schema | Ghana migrations through 674, then forward-only reconciliation migrations | Upstream 1.89 migration 527 relaxes `pathogentest.sample_id` | Approved guarded change applied locally as forward-only 683; isolated PostgreSQL upgrade and repeat checks passed. See [pathogen test parent decision](DECISION-1.89-pathogen-test-parent.md). |
| Role templates | Ghana EBS and merge rights | Upstream environmental rights and wider Survnet rights | All Ghana rights retained; 15 environmental rights added per template. Runtime API assertions and Survnet's other 45 rights remain under [role-rights review](REVIEW-1.89-role-rights-templates.md). |
| REST specification | Ghana REST endpoints | Upstream generated Swagger changes | Regenerated after REST source resolution; all 377 baseline paths and 379 operations retained. Live API behavior pending. |

## Review rule

The CSV status says whether a source conflict is resolved, unresolved, or blocked. It does not by itself mean the feature is tested or safe to release. The [backend migration ledger](backend-migration-ledger.csv), [Android migration ledger](android-migration-ledger.csv), and [migration report](MIGRATION_REPORT.md) provide the corresponding database and test evidence.

## 1.92 checkpoint

The [1.92 conflict sheet](release-1.92-conflicts.csv) records all 35 textual conflicts and six separate integration-discovered rows covering Ghana case/contact user filters, backend migration numbering, legacy caption aliases and the upstream external-email fixture adaptation. Other adapters are documented in the existing sample, environment, contact UI and Android rows. Git has zero unmerged entries. The backend/mobile disease migration and external-email role grants are recorded as [G22-G26](MANAGEMENT_DECISIONS.md); API/backend/UI, REST and Android compiles, REST contract and isolated PostgreSQL/SQLite fixture checks passed. Realistic Ghana snapshot and live workflow gates remain open. The case sidebar remains hidden under Ghana's existing rule, including the new upstream case email card.

## 1.93 checkpoint

The [1.93 conflict sheet](release-1.93-conflicts.csv) records every textual conflict and the separate enum-lookup, Ghana export-email, and email-history fixture integrations. [Management decisions G28-G34](MANAGEMENT_DECISIONS.md) describe the permissions, data, and reversal consequences. API/backend/UI, REST and Android compilation pass. Backend schemas 689-692 passed an isolated PostgreSQL 15 fixture; Android case 419 passed an isolated SQLite fixture. Focused existing tests passed for customizable enums (2/2), external email (12/12), manual-message history (4/4), pathogen tests (4/4), and three access checks (1/1 each). Realistic deployment checks remain open.

## 1.94 checkpoint

[All 53 textual conflicts and 17 integration-discovered decisions](release-1.94-conflicts.csv) are itemized by path. The most consequential resolutions are Ghana's forward backend schemas 693-695, Android cases 420-421, preservation of existing environmental sample rights, and upstream batched list queries with Ghana name, laboratory and vaccination fields retained. The [management record](MANAGEMENT_DECISIONS.md) gives reversal paths in G35-G42. Source compilation and selected list tests pass; realistic deployment and browser gates remain open.

## 1.95 checkpoint

[All 79 path-specific decisions](release-1.95-conflicts.csv) record the 57 original conflicts and 22 integration findings. Ghana scoped bulk rights remain in code, default roles, UI and backend gates. Upstream special-case access and environmental delete dependencies are ported through Ghana schemas 696-698, with the upstream broad-right rewrite omitted. The isolated PostgreSQL fixture passed; realistic data, browser permissions and mobile synchronization remain to verify. [Management decisions G43-G50](MANAGEMENT_DECISIONS.md) give operational and reversal details.


## 1.97 checkpoint

[All 47 path-specific decisions](release-1.97-conflicts.csv) cover the original 37 textual conflicts and ten integration findings. The principal decisions are upstream case reference and self-report flows merged with Ghana tuple mappings, scoped permissions, privacy and disease-specific forms; document associations and rights are ported as forward Ghana schemas 700-705. The [management record](MANAGEMENT_DECISIONS.md) gives reversal implications. Source and isolated database checks passed; live workflow checks remain open.


## 1.98 checkpoint

[All nine path-specific decisions](release-1.98-conflicts.csv) cover the six textual conflicts and three integration findings. Ghana disease names, login sponsors and historical schema text remain; upstream regional locales and the environmental sample create guard are included. There is no new schema migration. The [management record](MANAGEMENT_DECISIONS.md) gives the later change paths.


## 1.99 checkpoint

[All 55 path-specific decisions](release-1.99-conflicts.csv) cover the original 41 conflicts and fourteen integration findings. AEFI, document templates and country-aware access are integrated with Ghana EBS, sample, disease-form and privacy behavior. Upstream schemas 550-553 are Ghana forward schemas 706-709; the isolated fixture passed. [Management decisions G65-G72](MANAGEMENT_DECISIONS.md) explain access and data implications. The focused backend gate passed 42 of 43 tests; the one export configuration failure is also present on unmodified pushed v1.98. Live gates remain open.


## 1.100 checkpoint

[All 40 path-specific decisions](release-1.100-conflicts.csv) cover the 34 original conflicts, three integration adapters, one reviewed deletion, one restored caption and one existing fixture adaptation. Ghana disease, sample, form, permission and branding behavior remains alongside upstream influenza, RSV, guardian and national-ID additions. Upstream schema versions 554-557 are Ghana forward versions 710-713; the isolated fixture passed. [Management decisions G73-G78](MANAGEMENT_DECISIONS.md) explain the later change and reversal paths. Android and live gates remain open.

## 1.104 final checkpoint

[All 91 path-specific decisions](release-1.104-conflicts.csv) cover the original 25 API, eight Android, 22 backend, two REST and 34 UI conflicts. They retain Ghana data and laboratory codes while incorporating upstream case/contact, symptom, exposure, pathogen-result, menu and notifier changes. Backend versions 603-649 are mapped to Ghana forward 759-805; Android cases 361-362 are mapped to Ghana 424-425. The disposable PostgreSQL and SQLite fixtures and source compiles passed. [Management decisions G96-G100](MANAGEMENT_DECISIONS.md) identify the remaining live-data, browser and device gates.
