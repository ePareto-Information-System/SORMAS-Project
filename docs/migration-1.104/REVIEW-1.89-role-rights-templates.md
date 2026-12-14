# 1.89 user-rights template review

The five conflicted E2E JSON files under `sormas-e2e-tests/src/main/resources/userRightsJsonTemplates/` are expected responses for the user-rights API, as read by `UserSteps`. They do not grant rights themselves. Their values must match the resolved default roles, database role grants, and a running application's API response. Do not accept either entire file or union the arrays without checking the corresponding role.

| Template | Ghana-only expected rights absent upstream | Upstream-only expected rights absent Ghana |
| --- | --- | --- |
| `AutomationAdminUserRightsDE.json` | `EBS_VIEW`, `WEEKLYREPORT_CREATE` | 15 environmental rights |
| `NationalUserRights.json` | `CASE_MERGE`, `CONTACT_MERGE`, `EBS_VIEW` | 15 environmental rights |
| `NationalUserRightsDE.json` | `EBS_VIEW`, `WEEKLYREPORT_CREATE` | 15 environmental rights |
| `SormasToSormasUserRights.json` | `DASHBOARD_EBS_VIEW`, `EBS_VIEW`, `SORMAS_TO_SORMAS_CLIENT` | 15 environmental rights |
| `SurvnetUserRights.json` | `DASHBOARD_EBS_VIEW`, `EBS_VIEW`, `SORMAS_TO_SORMAS_CLIENT` | 60 rights, including 15 environmental rights and broad user, role, import, archive and development permissions |

The exact file-by-file deltas and resolution status are retained in the [1.89 conflict sheet](release-1.89-conflicts.csv). Ghana EBS and merge expectations remain in every resolved template. The 15 upstream environmental rights have been added to each template as provisional API expectations. JSON parsing passed, and a set comparison confirmed that no Ghana expected right was removed. The upstream Survnet additions also include 45 rights unrelated to environmental surveillance, such as `DEV_MODE`, `USER_CREATE`, `USER_EDIT`, and `USER_ROLE_EDIT`; those were not added to the template or granted to a production role. The live API assertion is pending.

Before declaring the templates verified, compare `DefaultUserRole`, the forward-only role-rights migrations, and each role's actual API response on a controlled application. Run the E2E API assertion for each role and record any intentional difference in the conflict sheet and migration report.
