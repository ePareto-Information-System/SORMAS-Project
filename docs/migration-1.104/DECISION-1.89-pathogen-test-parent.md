# 1.89 decision: environmental pathogen-test parent

Status: recommended option 1 approved on 2026-11-30 and implemented locally as forward-only Ghana migration 683. An isolated PostgreSQL 15 upgrade from the exact Ghana 674 schema through 680 and 681-683 passed schema, history, foreign-key, exactly-one-parent, and repeat-application checks. A realistic Ghana snapshot upgrade, backend/application tests, and mobile synchronization remain pending. No 1.89 database migration has been committed or applied to production.

## Workflow and history

Ghana human samples and laboratory pathogen tests support IDSR, disease-specific sample forms, ILI, AHF, exports, lab messages, and synchronization. Ghana schema version 24 (`Sample and SampleTest backend`) created `sampletest.sample_id bigint NOT NULL` in `sormas_schema.sql`; version 132 (`Laboratory changes for case management #937`) renamed `sampletest` and its history table to `pathogentest`. Ghana's tested baseline ends at 674; the completed 1.88 reconciliation ends at 680. The existing `pathogentest` and `pathogentest_history` columns remain `NOT NULL` at 680. Ghana's later pathogen-test and detailed sample export work includes commits `361ace24dd6`, `a6f94df9deb`, and `7de32fce0da`.

Upstream 1.89.0 release merge `71625a685b1d1ac3e681d33dbd34464a154e751a` includes change `b1cf308247a` (#12467). Its original backend migration 527 adds `environmentsample_id bigint` to both `pathogentest` and `_history`, adds a foreign key to `environmentsamples(id)`, then runs:

```sql
ALTER TABLE pathogentest ALTER sample_id DROP NOT NULL;
ALTER TABLE pathogentest_history ALTER sample_id DROP NOT NULL;
```

Upstream Android upgrade 352 adds `pathogentest.environmentSample_id`; its number collides with Ghana's deployed mobile history, so the operation would be ported above Ghana Android 414. Upstream `PathogenTestDto`, backend entity and REST resource now carry an environmental-sample reference. Ghana's database has an active `pathogentest.sample_id NOT NULL` constraint, while Ghana's DTO does not currently annotate `sample` with `@NotNull`. `PathogenTestFacadeEjb.validate`, `handleAssociatedEntityChanges`, automatic final laboratory result handling, human sample exports, lab-message handling, and sample UI code assume a human sample in several paths. The merge conflicts in `PathogenTestDto`, `PathogenTestFacadeEjb`, Android `PathogenTest`, and sample UI are therefore behavioral and database-related, not only textual. Option 1 also needs narrowly scoped DTO and facade validation that accepts an environmental parent while retaining the Ghana requirement for every human pathogen-test workflow.

## Compared state and impact

The existing Ghana invariant is one human sample per pathogen test. The upstream environmental workflow needs a test whose human `sample_id` is null and whose new `environmentsample_id` is set. The operations overlap on the same `pathogentest` and `pathogentest_history` tables and contradict the current nullability constraint. Existing Ghana records and their sample foreign keys need no rewrite; the proposed relaxation would allow new rows with a different parent. It removes a database constraint, so approval is required by the migration policy even though it does not delete data.

The affected database objects are the two tables, their `sample_id` columns, the new `environmentsample_id` columns, the new environmental foreign key, and the existing temporal history trigger. No sequence or existing index needs deletion. API and synchronization payloads gain an optional environmental parent. Human sample imports/exports and lab-message workflows must reject or route environmental tests before dereferencing a human sample. The Ghana disease-specific UI forms, test-result calculations, permissions and lab workflows must remain active for human samples; environmental UI uses the new parent. Android must retain offline human tests, add the environmental reference in a forward-only upgrade, and synchronize both kinds.

## Options

1. **Recommended: allow either parent with a protective check.** Port upstream 527 as Ghana schema 683, adding the environmental column and foreign key to main and history tables. Remove `NOT NULL` from `sample_id` only with approval, then add a check on the main table requiring exactly one of `sample_id` or `environmentsample_id`. Preserve all existing Ghana records and human-sample behavior. Guard every backend, UI, import/export, lab-message and sync path that assumes a human sample; add regression tests for both parent types. This matches upstream's DTO and Android data model while retaining a stricter parent invariant than upstream. Risk: the constraint relaxation exposes unguarded Ghana callers until all are adapted and tested. It is not simply reversible after environmental tests have been stored; rollback must preserve or export those records.
2. **Retain the Ghana `NOT NULL` constraint and use a separate environmental-test table.** Keep human `pathogentest` unchanged and create new tables, entities, DTO mapping and synchronization behavior for environmental tests. This avoids relaxing the Ghana constraint and isolates old callers, but diverges substantially from upstream's shared pathogen-test APIs, REST routes, Android model and UI. It requires a larger custom translation layer and more compatibility tests. The schema addition is reversible only before new environmental records exist; a later rollback needs data migration.

Disabling environmental pathogen tests or fabricating human sample records would silently change or corrupt workflows and is not an acceptable resolution. No Ghana code, test, migration, table, column, trigger, index, role or permission is proposed for deletion.

## Proof required for option 1

- On controlled PostgreSQL copies, verify clean installation and Ghana 674/680 upgrades through new forward-only versions 681-683; inspect columns, foreign key, check constraint, trigger and `_history` behavior; rerun startup and verify no duplicate migration.
- Preserve existing human pathogen-test rows and run Ghana ILI/AHF laboratory-result, sample import/export, lab-message and sample UI regression tests; add environmental-test creation/edit/delete tests and confirm human code does not dereference a missing sample.
- On the emulator and a Ghana Android database copy where available, upgrade from 411/414 to the new version above 414, reopen twice, retain human tests, create an environmental test and synchronize both kinds with backend DTOs.
- Exercise REST and browser success, failure and permission states, including generated OpenAPI and Postman requests, before final delivery.

Approval recorded: proceed with the narrowly scoped removal of `NOT NULL` from `pathogentest.sample_id` and `pathogentest_history.sample_id` in new Ghana migration 683, paired with the protective exactly-one-parent check and tests described above. Any later change after environmental tests have been stored needs a forward migration and a data plan.
