# 1.89 proposed Ghana path deletions and moves

Comparison: `git diff --name-status --find-renames v1.88.1 v1.89.0`. The upstream delta deletes two paths and moves nine paths that also exist in Ghana. The 1.89 merge index currently stages no whole-file deletion. The original Ghana paths below were preserved; the new upstream paths are present for additive adaptation. This path inventory does not by itself prove the behaviors are verified.

## Upstream whole-file deletions

| Ghana path | Ghana behavior or configuration to protect | Disposition |
| --- | --- | --- |
| `sormas-rest/src/main/webapp/META-INF/context.xml` | Ghana REST WAR context and deployment configuration | Original retained; verify deployed context path and endpoint access. |
| `sormas-ui/src/main/java/de/symeda/sormas/ui/samples/SampleCreateForm.java` | Ghana disease-specific human sample fields and lab workflow | Original retained; upstream `humansample/SampleCreateForm.java` added separately. Verify both forms. |

## Upstream relocations that must not erase Ghana paths

| Ghana source path | Upstream destination | Disposition |
| --- | --- | --- |
| `sormas-api/src/main/java/de/symeda/sormas/api/common/CoreEntityType.java` | `common/DeletableEntityType.java` | Both retained; bridge Ghana EBS deletion configuration callers. |
| `sormas-ui/src/main/java/de/symeda/sormas/ui/samples/SampleGrid.java` | `samples/humansample/HumanSampleGrid.java` | Both retained. |
| `sormas-ui/src/main/java/de/symeda/sormas/ui/samples/SampleController.java` | `samples/humansample/SampleController.java` | Both retained; Ghana overloads carried to the new controller. |
| `sormas-ui/src/main/java/de/symeda/sormas/ui/samples/SampleDataView.java` | `samples/humansample/SampleDataView.java` | Both retained. |
| `sormas-ui/src/main/java/de/symeda/sormas/ui/samples/SampleEditForm.java` | `samples/humansample/SampleEditForm.java` | Both retained. |
| `sormas-ui/src/main/java/de/symeda/sormas/ui/samples/SampleEditPathogenTestListHandler.java` | `samples/humansample/SampleEditPathogenTestListHandler.java` | Both retained. |
| `sormas-ui/src/main/java/de/symeda/sormas/ui/samples/SampleGridFilterForm.java` | `samples/humansample/SampleGridFilterForm.java` | Both retained. |
| `sormas-ui/src/main/java/de/symeda/sormas/ui/samples/SampleSelectionField.java` | `samples/humansample/SampleSelectionField.java` | Both retained. |
| `sormas-ui/src/main/java/de/symeda/sormas/ui/samples/SampleSelectionGrid.java` | `samples/humansample/SampleSelectionGrid.java` | Both retained. |

Upstream also rewrote `SampleGridComponent.java` as a generic base. That was an in-place behavioral replacement, so the original Ghana class was retained and a separate `AbstractSampleGridComponent.java` was added for the new human and environmental grids. Ghana bulk pathogen-test results, referrals and admin delete/restore actions must pass targeted tests and browser checks before this disposition is final.
