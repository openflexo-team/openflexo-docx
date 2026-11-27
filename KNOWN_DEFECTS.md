# openflexo-docx — Known defects

Bugs of openflexo-docx that are known and not fixed yet. Each entry says what is verified, how to reproduce it, and what is fixed or
not. Features and evolutions go to `BACKLOG.md`, not here.

Identifiers are stable and never reused: `DOCX-D-<n>`. Reference them from commits and from other entries.

Status legend: `TODO` · `IN PROGRESS` · `BLOCKED` · `DONE` · `DEFERRED`.

---

## User-interface tests

### DOCX-D-1 — The 42 UI tests of `docx-ta-ui` have never run with a display  ·  `TODO`

**GitHub:** [openflexo-team/openflexo-docx#1](https://github.com/openflexo-team/openflexo-docx/issues/1)

**Symptom.** On Jenkins the 42 tests of the UI category of `docx-ta-ui` (for example `TestDocXFragmentRoleInspector`,
`TestDocXImageRoleInspector`, `TestFlexoDocumentViewer`, `TestImageDocumentEditor`, `TestSimpleDocumentEditor`) all fail with
`java.awt.HeadlessException`, in the daily job `openflexo-docx-2.99` as well as in the release job: the agent has no display. The daily
job stays blue because the build plugin ignores test failures.

**What is verified.** `Results: FAILURE (42 tests, 0 successes, 42 failures)` in the console of `openflexo-docx-2.99` and of
`openflexo-docx-release` build #1 (2026-10-16). Nothing else: whether these tests pass with a display is unknown, since they were never
run with one on Jenkins.

**To reproduce.** With a display, from the `openflexo-dev` composite:
`./gradlew :openflexo-docx:docx-ta-ui:cleanUiTest :openflexo-docx:docx-ta-ui:uiTest`.

**What to do.** Run them with a display (locally or add an Xvnc wrapper to the daily job), then fix or triage what fails.

**Consequence for the 2.99 release.** The release job `openflexo-docx-release` runs the `test` task: the UI tests were not executed for
the release (tracked as `JENKINS-D-6` in the Jenkins backlog).

## FML

### DOCX-D-2 — The fragment of a `DocXFragmentRole` written in textual FML is not resolved  ·  `TODO`

**GitHub:** [openflexo-team/openflexo-docx#2](https://github.com/openflexo-team/openflexo-docx/issues/2)

**Symptom.** `TestDocXFragmentRoleInspector.loadConcepts` loads `FML/TestLibrary.fml` of docx-ta-test-rc, finds the concept
`BookDescriptionSection` and its role `section`, but `role.getFragment()` is null: the role is declared
`DocXFragmentRole(container=document, fragment=DOC_XFRAGMENT4, …)` with
`import DocXFragment DOC_XFRAGMENT4 from [EXAMPLE_LIBRARY:"2936B416:395C1CE1"]`, and both paragraph ids exist in
`ExampleLibrary.docx`.

**What is verified.** The NPE at `TestDocXFragmentRoleInspector.java:123`, 2026-11-08 (with a display). Not root-caused: whether
the import is not resolved, resolved lazily, or the id form is wrong. The other docx tests build their fragment roles in Java, so no
test covered a fragment role read from textual FML. Before CORE-F-8 the test loaded an XML fixture that did not load at all.

**To reproduce.** From the `openflexo-dev` composite:
`./gradlew :openflexo-docx:docx-ta-ui:cleanUiTest :openflexo-docx:docx-ta-ui:uiTest --tests '*TestDocXFragmentRoleInspector'`.

### DOCX-D-3 — `TestLibrary2` fails intermittently: the template element of a text binding is null  ·  `TODO`

**GitHub:** [openflexo-team/openflexo-docx#3](https://github.com/openflexo-team/openflexo-docx/issues/3)

**Symptom.** In one run of the whole `docx-ta` suite, 5 tests of `TestLibrary2` failed (`testAddNewBook`,
`testModifySomeDataAndUpdateDocument`, `testModifyDocumentAndReinjectData` 1 to 3): a `NullPointerException` at
`FragmentActorReference.getElementsMatchingTemplateElement` (`templateElement` is null), reached through `TextBinding` from
`ApplyTextBindings` / `ReinjectTextBindings`, and an `assertFalse` at `TestLibrary2.java:2000` after it.

**What is verified.** 2026-11-09: the run right after, on the same sources, was 165/165, and the previous runs that day too. Not
root-caused: the template element of a text binding is resolved from the template document, possibly in an order that depends on
loading (a concurrency or ordering issue, like CORE-D-38/39). A second time the same day, the same 5 tests failed when the suite
ran right after nine other suites of the composite (one Gradle daemon, the machine busy), and passed run alone just after: load
looks like the trigger.

**To reproduce.** From the `openflexo-dev` composite, run the suite several times:
`./gradlew --continue :openflexo-docx:docx-ta:cleanTest :openflexo-docx:docx-ta:test`, and read the `Results:` line.

### DOCX-D-4 — DocXDocument does not redeclare getResource(), so doc.resource has no usable type in FML  ·  `TODO`

**GitHub:** [openflexo-team/openflexo-docx#5](https://github.com/openflexo-team/openflexo-docx/issues/5)

**Symptom.** In an FML-script, `rep = load -r [".../report.docx"]` then `new X(rep.resource)`, X having `create(required Resource<DocXDocument> r)`, fails at run time: `unresolved path element new X(rep.resource)`, and the log says `cannot find constructor null for type X with arguments [rep.resource]`. Binding the resource to a script variable first does not help. The same pattern works with JSON, whose `JSONDocument` declares `JSONResource getResource()`. A script variable bound to such a `new` then has no type, and the statements that use it are rejected.

**What is verified.** By execution, 2026-11-26, in `openflexo-integration-tests/mom-challenge` (a VirtualModel mounting a `DocXModelSlot`).

**Cause (hypothesis).** `DocXDocument` inherits `getResource()` from `ResourceData<D>` through `FlexoDocument<D, TA>`, so the static type of `rep.resource` is not seen as a `Resource<DocXDocument>`; only `DocXDocumentImpl` returns `DocXDocumentResource`.

**Workaround.** Take the document itself: `create(required DocXDocument d) { connect report using d.resource; }` (`VerificationReport` of mom-challenge).

**What to do.** Declare `DocXDocumentResource getResource();` on the `DocXDocument` interface, then check that `new X(rep.resource)` resolves.
