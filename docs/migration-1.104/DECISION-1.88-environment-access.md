# Decision needed: environment access during upstream 1.88

Status: approved by the user on 2026-11-29. The user agreed to the recommended responsible-user access rule. The 1.88 merge remains open without a commit. No Ghana code or database object has been deleted or replaced.

## Feature and history

Ghana environmental surveillance stores records in the backend environments table. Ghana commit e1dc72b3e706d05b9b0eb1f380d45ad72b330bc7 renamed the backend persistence class from Environment to SignalVerification, retaining @Entity(name = "environments"). This differs from the separate Ghana EBS SignalVerification class. Ghana production baseline: fc33c0652de9d8fe19585c53dfe54b10d68ea3f9.

Ghana schema migration 536 ("Created a new Environment entity #11796") created environments and environments_history. The authoritative backend history reaches 674. Upstream v1.88.1 commit 1c7fe47b0cce2a26d166a19c67a7435272c05b3d adds environment tasks (original migration 522), environmental samples (523), and a requested-pathogen column type change (524). Upstream Android case 350 creates the offline environmental sample table; Ghana DATABASE_VERSION is already 411. Any ports must use numbers above 674 and 411.

## Exact code and behavior comparison

- Ghana EnvironmentService.inJurisdictionOrOwned for criteria queries returns cb.conjunction() (true). Upstream calls EnvironmentJurisdictionPredicateValidator and accepts geography or reporting ownership.
- Ghana EnvironmentService.createUserFilter also includes records where the current user is responsibleUser, even outside their region or district. Upstream's new validator includes reportingUser and geography, but not responsibleUser.
- Ghana EnvironmentFacadeEjb.getIndexList returns rows without upstream's new jurisdiction flag or index pseudonymization. Upstream adds both.
- Ghana's backend Environment.java does not exist after the rename. Upstream environmental sample entities, Task, TaskJoins, and the validator refer to Environment. The shared EnvironmentFacadeEjb, EnvironmentJoins, and EnvironmentService currently contain unresolved references to both types.
- Both backend persistence.xml files must retain Ghana's SignalVerification mapping and add the new EnvironmentSample mapping. Ghana's RiskFactor mapping must also remain.

Ghana EnvironmentFacadeEjbTest asserts that a district surveillance officer sees one of two district-specific records. It does not test the responsible-user exception or new sample permissions. Upstream sample tests have not run in the unresolved merge.

## Impact

This is an architectural and permission-related behavioral contradiction. The classes refer to the same environments table, but the access predicates differ.

| Surface | Effect |
| --- | --- |
| Tables and columns | Existing environments and environments_history; proposed environmentsamples and environmentsamples_history with environment_id. No database deletion is needed for this decision. |
| Indexes, constraints, triggers | Upstream migration 523 introduces sample foreign keys, history triggers, and indexes; reconcile forward after schema comparison. |
| Enum values | Upstream adds pathogen and sample enums; no Ghana enum removal is proposed here. |
| APIs | EnvironmentFacade, new EnvironmentSampleFacade, EnvironmentResource, and EnvironmentSampleResource may return or permit different records. |
| UI | Existing environment directory and new sample screens may display or mask different values. |
| Exports and imports | New sample rights and operations must use a consistent access predicate. |
| Android and sync | Offline environmental samples and server filtering affect sync; Ghana EBS mobile data must remain intact. |

Applying upstream access unchanged could remove a Ghana responsible user's existing access outside their geography. Applying Ghana's always-true criteria predicate to new samples could disclose sensitive sample details outside upstream jurisdiction rules. This is a permission change, not a data-loss or schema-deletion issue.

## Options

1. Recommended: preserve existing Ghana environment list and responsible-user behavior. Adapt new upstream sample associations to Ghana's SignalVerification persistence class. Apply jurisdiction and role checks to new samples, with the Ghana responsible-user exception if ownership of an environment should grant access to its samples. This preserves Ghana behavior and supports the new feature. Code is reversible before deployment; any data disclosed after deployment cannot be recalled.
2. Apply upstream jurisdiction and index pseudonymization to both existing environments and new samples, adding Ghana's responsible-user exception. This may hide previously visible fields or change edits in deployed Ghana workflows. Reversible in code before deployment.
3. Retain Ghana's permissive criteria predicate for both existing environments and new samples. This risks excessive sample access. I do not recommend it. Code is reversible; disclosure is not.

## Tests required for the chosen option

Add regression tests for national, regional, district, community, reporting, and responsible users on environment list, detail, edit, delete, and masked fields. Add environmental sample list, edit, import/export, REST, and sync tests for the same roles. Verify tables, foreign keys, history triggers, and rights on a controlled Ghana schema 674 copy. Upgrade an Android database copy from 411, restart twice, and synchronize samples and Ghana EBS records. Exercise permission states in the visible browser at the required widths after the merge builds.

## Approved decision

The user approved the recommendation on 2026-11-29: a Ghana user responsible for an environment may view and edit its attached new environmental samples outside geographic jurisdiction, subject to existing rights. The responsible-user sample predicate and regression test are staged. Test assertions remain unrun because default-role validation currently fails during setup; see [role rights decision](DECISION-1.88-role-rights.md).
