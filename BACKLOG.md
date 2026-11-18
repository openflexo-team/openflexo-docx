# openflexo-docx — Backlog

Features and evolutions to develop in the DocX technology adapter. Each entry says what problem it solves and when it is done. Bugs that
are known and not fixed go to `KNOWN_DEFECTS.md`, not here.

Identifiers are stable and never reused: `DOCX-F-<n>`. Reference them from commits and from other entries.

Status legend: `TODO` · `IN PROGRESS` · `BLOCKED` · `DONE` · `DEFERRED`.

---

## FML runtime errors

### DOCX-F-1 — The DocX adapter raises typed FML errors instead of returning null after a warning or a printed stack  ·  `DONE`

**GitHub:** [openflexo-team/openflexo-docx#4](https://github.com/openflexo-team/openflexo-docx/issues/4)

**Problem.** Part of `CORE-F-11` phase 6 (`openflexo-core/BACKLOG.md`): the edition actions of the DocX adapter printed the stack of their
evaluations and went on; a select of a generated part that found nothing, an action whose role had no actor reference, a resource that
could not be created gave a warning and null (or a `NullPointerException`); the other failures were untyped `FMLExecutionException`s, one
of them wrapping any exception (`GenerateDocXDocument`).

**Done (decided with the user, 2026-11-16).** Scope: the paths that FML execution goes through.
- `SelectGeneratedDocXFragment` / `Paragraph` / `Table` / `Image`: nothing generated from the template in the document is an
  `FMLTechnologyError` naming what was looked for; a model slot without document an `FMLNullReferenceError`; the search area evaluates
  through `FMLEvaluation`.
- `ApplyTextBindings`, `GenerateDocXTable`, `GenerateDocXImage`, `ReinjectFromDocXTable`, `ReinjectTextBindings`: a role without actor
  reference in the instance is an `FMLNullReferenceError` naming the role and the instance; an image that cannot be generated an
  `FMLTechnologyError`.
- `AddDocXFragment`: a null location or document is an `FMLNullReferenceError`, no template fragment an `FMLResolutionError`, a location
  that gives no place in the document an `FMLTechnologyError` (it gave null), an inconsistent fragment an `FMLTechnologyError`.
- `CreateEmptyDocXResource`, `GenerateDocXDocument`: a failure to create, load or save the document is an `FMLTechnologyError`, a
  cancelled loading an `FMLCancellation`; `GenerateDocXDocument` no longer wraps every exception (an unchecked one is a defect). The
  `System.out` traces are removed.
- `SelectDocXParagraph` and its unique form: a null document is an `FMLNullReferenceError` naming the select.
- Chosen without an explicit decision: the location of `AddDocXFragment` and the search area of the selects are evaluated even when
  their binding is invalid (an `FMLResolutionError`, they were skipped); a search area set but null still searches the whole document.
- After review: a select assigned to no role, or to a role without model slot, or without template fragment, and an action on an actor
  reference applied to something that is not a role, are `FMLResolutionError`s (mistakes of the FML, no longer reported as "not found" or
  as an internal error); a model slot instance missing on the instance no longer ends in a `NullPointerException`; `GenerateDocXDocument`
  without model slot or template document is an `FMLResolutionError`, a resource center that is not on the file system an
  `FMLTechnologyError` (also for `CreateEmptyDocXResource`); `AddDocXFragment` relative to a location that is not a top-level element of the document
  (in a table), whatever the location semantics, is an `FMLTechnologyError` (the fragment was inserted at the beginning of the document).
- Known limits (review, not changed): the actions on an actor reference read the role in the current instance, whatever their receiver;
  the search area of the selects is evaluated once per template element; a null in the path of the search area is now an error.

**Left as they are.** `AddDocXParagraph` is a stub returning null. The printed catches of `DocXTableRole` / `DocXImageRole` (definition of
the roles, not execution).

**Tests.** `TestLibrary` (docx-ta) gains a select of a generated fragment after the generated introduction was removed from the document
(`FMLTechnologyError`). The other cases are not covered: docx has no fml-cli test infrastructure (decided with the user).

**Verified (2026-11-16).** docx-ta 166 (the new test included), formod-test 32 green through the openflexo-dev composite; ECJ compiles
docx-ta. docx-ta-ui not run (`DOCX-D-1`). Reviewed by `openflexo-reviewer` (its findings fixed or recorded here).
