# EBS dashboard branch integration into Ghana 1.104

Source: `origin/gh-release-1.87.0-ebs-dashboard` at `47b1dec04172ff83add9d42dfe96d278d9f422dd`.
Target: `gh-release-1.104` at `f2a0061daf7819db1e023fa4752505e0e3e619f5`.

The source branch has four commits absent from the target ancestry. Its dashboard implementation had already been carried into the Ghana branch by commits `3d91ab6563e`, `e1dc72b3e70`, and `fe8862414f3`. In particular, `EbsDashboardView.java` and `EbsEventDto.java` have identical content at both tips. This merge records the source branch as an ancestor while retaining the current 1.104 application tree.

## Conflict decisions

- Retained 1.104 API rights, role defaults, REST descriptors, UI navigation, and deployment role mappings. EBS dashboard rights and routes are already present alongside newer 1.104 features.
- Retained 1.104 EBS entities and service implementations. The source branch's `Ebs.signalVerification` eager fetch was superseded by the later Ghana lazy-fetch grid fix (`3afb0882babc`).
- Retained the `EbsSourceType.HEBS = FEBS` caption used by Ghana. The source branch's `HEBS` caption does not match the supplied FEBS terminology.
- Retained the 1.104 schema and user-right templates. The EBS dashboard role grant already exists in deployed Ghana schema migration 649; replaying the source branch's migration 724 would duplicate it. The source user-right templates contained no rights missing from 1.104.
- Retained the 1.104 dashboard filter component import needed for compilation. The source branch removed it although the class still references `AbstractDashboardView`.

No deployed Ghana data or migration history is removed by the merge. No new schema or Android migration is needed for these already integrated source changes.

The existing `DashboardFacadeEjbTest` person fixtures now provide a birth year, which Ghana person validation requires. Its disease-burden fixture uses primary disease CHOLERA because the dashboard lists primary diseases and Ghana classifies EVD as nonprimary. No test assertions were added.

## Requirement review

The inherited dashboard has source information, region, district, sub-district, signal category, and risk level filters; date period and comparison controls; and signal, triage, verification, risk assessment, and alert sections. The current implementation should not be represented as complete against the full 2024 dashboard specification without further work. The EBS date selector uses `NewCaseDateType`, rather than the requested seven EBS reference dates. The EBS statistics component does not expose the specified 24-hour percentage KPIs or reporting sub-unit denominator. Alert-specific response status and the onset-to-report/detection intervals are also not established by this branch integration. These are pre-existing gaps in both the source and target trees, not merge omissions.

Browser, device, and production-data validation are outside this integration check. No production database was modified.

## Verification

- `mvn -q -f sormas-base/pom.xml -pl ../sormas-ui -am -DskipTests -Dmaven.gitcommitid.skip=true compile` — passed (API, backend, UI).
- `mvn -q -f sormas-base/pom.xml -pl ../sormas-rest -am -DskipTests -Dmaven.gitcommitid.skip=true compile` — passed.
- Existing `DashboardServiceTest` and `DashboardFacadeEjbTest`: six of seven passed together after the birth-year fixture correction; the remaining disease-burden test passed in a focused rerun after the CHOLERA fixture correction.
- `git diff --check` and `git diff --cached --check` — passed.
