# 1.88 decision: Ghana default role dependencies

Status: option 1 approved by the user on 2026-11-29 and implemented in the open 1.88 merge. Verification is in progress; no role change has been committed or pushed.

## Evidence and history

Ghana production baseline `fc33c0652de9d8fe19585c53dfe54b10d68ea3f9` has two default-role inconsistencies revealed by the upstream 1.88 environmental-sample integration tests. Upstream milestone: `v1.88.1`, commit `1c7fe47b0cce2a26d166a19c67a7435272c05b3d`. The conflicting rights in these roles predate this merge. Ghana commit `3d91ab6563e5` added the admin EBS dashboard right; `19389f94f585` assigned event bulk operations to Hospital Supervisor. The event-bulk dependency dates to shared commit `b5fbbf21b0b6`.

| Role and workflow | Ghana role grant | Required right absent | Validation and UI result |
| --- | --- | --- | --- |
| `ADMIN`, Ghana EBS dashboard | `DASHBOARD_EBS_VIEW` | `EBS_VIEW` | `UserRoleFacadeEjb.validate` rejects role creation. `EBS_VIEW` is now included in the default grant under the approved option. |
| `HOSPITAL_SUPERVISOR`, event directory bulk actions | `PERFORM_BULK_OPERATIONS_EVENT`, `EVENT_ARCHIVE`, `EVENT_VIEW` | `EVENT_EDIT` | `UserRoleFacadeEjb.validate` rejects role creation. `EventsView` allows bulk archive with these existing rights but guards bulk edit separately with `EVENT_EDIT`. A role-specific validation exception is implemented; no `EVENT_EDIT` grant was added. |

Source: `sormas-api/src/main/java/de/symeda/sormas/api/user/DefaultUserRole.java` (`getDefaultUserRights`), `UserRight.java` (dependency declarations), `sormas-backend/src/main/java/de/symeda/sormas/backend/user/UserRoleFacadeEjb.java` (`validate`), and `sormas-ui/src/main/java/de/symeda/sormas/ui/events/EventsView.java` (bulk action guards). `TestDataCreator.createUserRoles` creates all default roles before environmental-sample assertions. The test run compiled all sources, initialized H2, then reported 14 setup errors at role validation. No assertion on the approved environmental-sample access rule ran yet. A static scan of the default-role switch against declared right dependencies found only these two inconsistent combinations.

## Comparison and impact

`DASHBOARD_EBS_VIEW` requires `_EBS_VIEW`. `PERFORM_BULK_OPERATIONS_EVENT` requires `_EVENT_EDIT`. Ghana's admin EBS dashboard grant lacks the first dependency. Ghana's Hospital Supervisor grant lacks the second. Upstream 1.88 adds environmental samples but does not alter these two role entries. The merge exposed the baseline inconsistency because the new tests exercise default-role creation.

Affected UI: EBS dashboard, event directory bulk mode, archive and edit controls. Affected API and backend: EBS data access and event mutation methods requiring `EVENT_EDIT`. Affected exports/imports: no direct schema change; role gates for event operations could change if the role gains edit. Tables: `userroles` and `userroles_userrights` when default roles are created or updated. No column, index, constraint, trigger, enum, backend migration, Android migration, mobile sync field, or data deletion is proposed by this decision. Existing deployed custom role assignments must be checked before rollout; existing rights are retained. The SurvNet E2E rights fixture remains Ghana's exact expected set and does not gain the 46 upstream-only rights.

## Options

1. **Recommended:** Add `EBS_VIEW` to default `ADMIN`. For `HOSPITAL_SUPERVISOR`, keep its existing rights exactly and add a narrowly scoped validation exception only when its sole missing dependency is `EVENT_EDIT` required by `PERFORM_BULK_OPERATIONS_EVENT`. This lets the existing bulk archive workflow continue while single-event and bulk edit controls remain gated by `EVENT_EDIT`. Code is reversible before rollout. Existing deployed roles require a checked migration or synchronization strategy; no automatic rights removal is allowed. The exception makes one documented role-specific deviation from the normal dependency rule.
2. Add both `EBS_VIEW` and `EVENT_EDIT` to the respective roles. This satisfies the general validator and is simpler, but Hospital Supervisors gain single-event and bulk edit capabilities they did not have before. Reversible in role definitions before rollout; edits made after rollout cannot be undone by reverting permissions.
3. Keep the default role definitions and validator unchanged. This preserves the contradictory baseline but default-role creation and affected integration tests fail. It does not meet the release gate.

Removing `DASHBOARD_EBS_VIEW` or `PERFORM_BULK_OPERATIONS_EVENT` would delete Ghana behavior and is excluded without explicit approval.

## Approved implementation and proof

Add role validation tests for both combinations; assert admin EBS dashboard and data access, Hospital Supervisor bulk archive access, and absence of single-event and bulk edit under option 1. Re-run targeted environment-sample service and facade tests, then Ghana workflow tests. Verify rights on a controlled copy of deployed roles and exercise visible success and denied states in the browser. Re-run Android and API tests for affected access paths. Record any needed forward-only database right grants above Ghana schema 674; do not mutate production data for testing.

The validator exception applies only to the linked `HOSPITAL_SUPERVISOR` role when `EVENT_EDIT` is missing solely because of `PERFORM_BULK_OPERATIONS_EVENT` and `EVENT_ARCHIVE` is present. Every other missing dependency is still rejected. Regression tests cover the admin EBS grant, the Hospital Supervisor archive-only grant, and rejection of the same rights in a custom role. Test execution results remain to be recorded.
