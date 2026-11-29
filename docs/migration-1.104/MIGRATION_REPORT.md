# Ghana SORMAS migration to 1.104

Status: 1.88 pre-merge inventory. No milestone has passed its verification gate.

- Ghana production baseline: origin/gh-release-1.87.1 at fc33c0652de9d8fe19585c53dfe54b10d68ea3f9
- Migration branch: gh-release-1.104, created at the baseline commit in a separate worktree
- Shared ancestor with upstream 1.88: 91c59270ad2566f2730cc50585eedf29feeb37a1
- Upstream repository: https://github.com/SORMAS-Foundation/SORMAS-Project.git
- First release: v1.88.1 at 1c7fe47b0cce2a26d166a19c67a7435272c05b3d (includes 1.88.0 and hotfix 1.88.1 through ancestry)
- Final release: v1.104.0 at 06f0c2d11466fe0175db06e7b803936453357e98
- Release tags 1.88.1 through 1.104.0 were checked to be consecutive ancestors.

## Ghana customization inventory

[ghana-customization-files.csv](ghana-customization-files.csv) lists all 1336 paths changed from the shared ancestor to the protected Ghana baseline. Status A means Ghana added the path, M means modified, and D means removed before this migration. Path hints are search aids only; each behavior still needs review. The Ghana baseline commit is the authority for exact content and history.

Protected workflows include IDSR, case-based forms, disease configuration, AFP and immunization, EBS and its dashboards, AHF/EHF, Mpox, Cholera, Measles, ILI, Guinea Worm, food-borne disease, samples and laboratory, exports and imports, maps and statistics, contact tracing, Android and synchronization, REST and NHIE, Keycloak and login, roles and rights, infrastructure, and en-GH translations. Their test and code mappings remain to be completed at each affected milestone.

## Database histories

[backend-migration-ledger.csv](backend-migration-ledger.csv) inventories 671 Ghana version records and upstream 1.88 operations 520â€“524. It includes losslessly JSON-encoded SQL operation blocks and hashes. Versions 70, 106, and 124 have no schema_version insert in the Ghana source and are therefore absent from the ledger. Version number equality is not treated as operation equality. Ghana's authoritative maximum is 674; any reconciliation starts at 675. Upstream 1.104 reaches 649. The runner uses MAX(version_number).

[android-migration-ledger.csv](android-migration-ledger.csv) inventories 319 Ghana upgrade cases and upstream 1.88 cases 349â€“350. Ghana DATABASE_VERSION is 411; any new upgrade begins at 412. Upstream 1.88 is 351; upstream 1.104 is 362. No existing upgrade case is to be rewritten. Case 212 is commented out in the Ghana source; version 411 is the current database version and has no case block.

## 1.88 pre-merge review

- Upstream changed 359 paths from the shared ancestor (317 modified, 42 added).
- Upstream proposed no file deletions relative to the shared ancestor. See [release-1.88-proposed-deletions.txt](release-1.88-proposed-deletions.txt).
- Upstream backend 520â€“524 reuse numbers assigned to different Ghana operations. These operations are pending schema comparison, and no upstream SQL has been applied.
- Upstream backend 524 contains DROP COLUMN requestedpathogentests followed by ADD COLUMN with a different type. Ghana baseline has no environmentsamples table by text search; preserve data if introducing this feature by creating the desired final column type without a drop. Verify against a controlled Ghana database copy.
- Upstream Android 349â€“350 use numbers already in Ghana's deployed upgrade chain. No mobile upgrade has been applied.
- No builds, migration tests, API tests, or browser tests have run yet. No testing processes were started.

## Milestone log

| Release | Upstream commit | Merge commit | Conflicts | Proposed deletions | Gate |
| --- | --- | --- | --- | --- | --- |
| 1.88.1 | 1c7fe47b0cce2a26d166a19c67a7435272c05b3d | Pending | Pending | 0 in upstream delta | Pending |

## Deployment and rollback

Do not deploy this branch before all milestones, database reconciliation, controlled snapshot upgrades, Android upgrade and synchronization tests, API verification, and browser checks pass. Back up Ghana server and mobile databases before a future upgrade. The rollback plan needs validation against a realistic snapshot.
