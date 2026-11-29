# Ghana SORMAS migration to 1.104

Status: 1.88.1 was merged and committed as `586a409a5ce6e3a5645b6013abe87a63e90fe2ce`. Its feasible targeted backend and REST tests, Android source compilation and migration instrumentation, E2E test compilation, controlled PostgreSQL installation and Ghana schema-674-to-680 upgrade passed. The staged-diff review found no whole-file deletion, credential, generated local artifact, or unresolved conflict marker. Live application checks remain for the final gate. Later milestones have not yet been merged; no PR has been made.

- Protected Ghana baseline: `origin/gh-release-1.87.1` at `fc33c0652de9d8fe19585c53dfe54b10d68ea3f9`.
- Migration branch: `gh-release-1.104`, created from that commit in a separate worktree.
- Shared Ghana/upstream ancestor: `91c59270ad2566f2730cc50585eedf29feeb37a1`.
- Upstream: `https://github.com/SORMAS-Foundation/SORMAS-Project.git`.
- First release: `v1.88.1` at `1c7fe47b0cce2a26d166a19c67a7435272c05b3d`; its ancestry includes 1.88.0 and the 1.88.1 hotfix.
- Final release: `v1.104.0` at `06f0c2d11466fe0175db06e7b803936453357e98`.
- Release tags 1.88.1 through 1.104.0 were checked for chronological ancestry.

## Ghana customization inventory

[ghana-customization-files.csv](ghana-customization-files.csv) records all 1,336 paths changed between the shared ancestor and protected Ghana baseline. Its A, M, and D statuses describe Ghana's own pre-migration history. The exact baseline commit remains authoritative. Each affected behavior still needs review at later milestones.

Protected workflows include IDSR; case-based forms; disease configuration; AFP and immunization; EBS and dashboards; AHF/EHF; Mpox, Cholera, Measles, ILI, Guinea Worm and food-borne disease; samples, labs and pathogen tests; exports and imports; maps and statistics; contact tracing; Android and sync; REST and NHIE; Keycloak and login; roles and rights; infrastructure; and en-GH translations.

## Database histories

[backend-migration-ledger.csv](backend-migration-ledger.csv) records 671 Ghana version inserts and upstream 1.88 operations 520-524, including actual SQL and hashes. Ghana's authoritative maximum is 674. Versions 70, 106, and 124 have no `schema_version` insert in its source. The runner uses `MAX(version_number)`, so reused upstream numbers are never treated as applied solely by number. Upstream 1.104 reaches version 649.

Ghana SQL through schema 674 is byte-for-byte identical to the protected baseline. Upstream 520-524 are ported as forward Ghana versions 675-679. Upstream 524's destructive DROP/ADD of `requestedpathogentests` is represented by a non-destructive final-type check after the main and history columns are created as text. Approved Ghana migration 680 adds missing `EBS_VIEW` to existing linked default Admin roles with `NOT EXISTS`. No new migration uses DROP. The original Ghana version inserts and operations remain intact.

[android-migration-ledger.csv](android-migration-ledger.csv) records Ghana's 319 upgrade cases and the upstream 1.88 operations 347-350. Upstream 347 overlaps Ghana case 351 and is documented without reapplication. Upstream 348-350 are ported as Ghana cases 411-413; `DATABASE_VERSION` is 414. Ghana cases 91-410, including case 410's `break`, were compared to the baseline and are text-identical. A post-switch continuation applies 411-413 after older Ghana upgrade paths; direct 411-413 upgrades use their new switch cases. Upstream 1.104 Android reaches version 362.

## 1.88 merge decisions and diff review

- Upstream changed 359 paths from the shared ancestor: 317 modified and 42 added. It proposed no whole-file deletions. The merge has 35 textual conflicts, all resolved; [conflict inventory](release-1.88-conflicts.csv) records them. A combined diff scan found no deleted Ghana path, no unmerged index entry, no unresolved marker, and no staged credential, APK, output, editor setting, or local artifact.
- Ghana's backend `SignalVerification` persistence class retains the existing `environments` table mapping. New environmental samples adapt to it. Its Ghana column nullability annotations are retained pending a production data audit.
- The user approved environment `responsibleUser` access outside geography, subject to rights, on 2026-11-29. The [decision](DECISION-1.88-environment-access.md) and regression test record it.
- The user approved option 1 for role dependencies on 2026-11-29. Default Admin now includes `EBS_VIEW`. Linked `HOSPITAL_SUPERVISOR` alone may keep event bulk archive without `EVENT_EDIT`; custom roles and all other missing dependencies still fail validation. Migration 680 brings existing default Admin rows forward. See the [role decision](DECISION-1.88-role-rights.md). Existing National User rows also have the EBS dashboard grant in Ghana SQL without `EBS_VIEW`; no additional role policy was inferred or changed.
- `SampleFacadeEjb.isDeleted` had automatically merged to a case lookup with a sample UUID. The Ghana sample-specific query was restored and a regression test added. Android environment sync captions and the `heading_environments_list` en-GH key were preserved. The obsolete environmental sample rights check uses the DTO class used by the rights map. The upstream replacement of an all-matching-users Ghana E2E scenario was made additive: both the original broad check and the new first-two-users check remain. Three historical Git marker annotations in Ghana Java sources were changed to comments without altering executable code.
- Generated OpenAPI JSON/YAML came from the resolved REST source. All 339 Ghana baseline paths remain, including `POST /visits-external`, plus the new environmental-sample routes. Runtime endpoint behavior remains untested.
- The Ghana baseline REST deployment descriptors have five extra role mappings each and omit six Ghana rights. The existing exact-enum test already contradicted the tested baseline. The test now asserts the complete Ghana mapping sets plus the eight new environmental-sample rights without changing deployment permissions. See [REST role mapping baseline](BASELINE-1.88-rest-role-mappings.md).
- Ghana en-GH caption, string, enum and validation keys and Android en-GH strings were compared key by key; no Ghana key disappeared.

## 1.88 verification log

- Maven API, backend, REST, UI and widgetset compilation passed with `-Dmaven.gitcommitid.skip=true` because the plugin cannot resolve a linked-worktree `.git` file. An ignored local `git.properties` test artifact supplies metadata; it is not staged.
- Backend: 12 environmental-sample facade tests, 2 environmental-sample service tests, 4 role facade tests, 4 schema-version tests, and 1 focused sample-deletion query test passed. The first run exposed missing Ghana entity mappings and the default-role dependency; both were resolved. A new environmental-sample test fixture initially lacked a required laboratory; the corrected rerun passed. The sample query test checks the entity root and UUID predicates without using Ghana's older person fixture, whose Cadre persistence mapping is commented out in the baseline.
- Android `:app:compileDebugJavaWithJavac` and `:app:compileDebugAndroidTestJavaWithJavac` passed with JDK 17 and the installed SDK. All four `DatabaseHelperMigrationTest` instrumentation tests passed on an isolated Pixel 7 Pro emulator. The tests exposed and drove a fix for the new 411-413 helpers to use the `SQLiteDatabase` supplied to `onUpgrade`. The 411 fixture upgrades a real on-device database and reopens it at 414 without reapplying migrations.
- E2E `compileTestJava` passed on JDK 11 with `-x format --rerun-tasks --no-daemon`; the repository's existing formatter step fails on syntax it cannot parse and its older Lombok setup fails under JDK 17. The Ghana all-matching-users bulk-rights scenario and the upstream first-two-users scenario both compile.
- REST `UserRightMappingTest` passed 2/2 after accounting for the unchanged Ghana deployment descriptor baseline. Postman CLI syntax lint of regenerated `swagger.yaml` passed with zero violations; it is a static contract check, not a live API test. The en-GH environmental-sample temperature caption was completed.
- Isolated PostgreSQL 15 cluster on localhost port 55488: a clean full merged schema installation passed after installing the repository's temporal versioning function and `pg_trgm`, `unaccent`, and `pgcrypto`. An exact Ghana baseline SQL installation reached 674, and the exact appended SQL advanced it through each version 675-680. Checks found the environmental-sample history trigger, text `requestedpathogentests` in main and history tables, and one Admin `EBS_VIEW` grant. A committed sample fixture followed by an update in a second transaction produced a history row; the update was rolled back. Repeating the migration-680 grant inserted zero rows. No preexisting PostgreSQL service was changed.
- A realistic Ghana database snapshot and application repeated-startup test are unavailable so far. Android synchronization execution, live REST/Postman tests, and browser workflows at the required widths remain pending for final verification. No browser or application server was started.
- The 1.88 index contains 328 modified and 47 added paths, with zero deleted paths. It excludes the generated local `styles.css` line-ending change. `git diff --cached --check` reports 37 inherited upstream trailing-whitespace lines, mostly incomplete environmental-sample temperature labels in non-Ghana locales. These are recorded for a focused localization pass; Ghana's caption is complete. No conflict marker or prohibited artifact is staged.

## Milestone log

| Release | Upstream commit | Merge commit | Conflicts | Proposed whole-file deletions | Gate |
| --- | --- | --- | --- | --- | --- |
| 1.88.1 | `1c7fe47b0cce2a26d166a19c67a7435272c05b3d` | `586a409a5ce6e3a5645b6013abe87a63e90fe2ce` | 35 resolved | 0 | Feasible targeted checks and staged review passed; live verification deferred to final gate |

## Deployment and rollback

Do not deploy until all milestones, a realistic Ghana database snapshot upgrade, Android sync, REST/API checks, and browser verification pass. Back up Ghana server and mobile databases before rollout. The rollback plan needs validation against a realistic snapshot. The isolated test PostgreSQL cluster and emulator started for this milestone must be stopped and their ports checked before finishing this work session.
