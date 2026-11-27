# openflexo-docx — Word technology adapter

**Status:** Active <!-- Active · Frozen · POC · Deprecated · Retired: same as TA-CATALOG.md -->

Reads and writes Word documents: paragraphs, tables, images and fragments, generated from FML and reinjected when the text is edited.

| | |
|---|---|
| Technology | Word documents (.docx), through docx4j |
| Libraries | `jakarta.xml.bind-api` 4.0.5, `docx4j-JAXB-ReferenceImpl` 17.3.4, `docx4j-core` 17.3.4 |
| Family | `DOC` · `R/W` (see the classification of `openflexo-technology-adapters/TA-CATALOG.md`) |
| Resource factories | `DocXDocumentResourceFactory` (.docx) |
| Test resource center | `http://openflexo.org/docx-test` |

## FML surface

| Model slot | FML name | Roles | Edition actions and behaviours | Fetch requests |
|---|---|---|---|---|
| `DocXModelSlot` | `DocXModelSlot` | `DocXParagraphRole`, `DocXTableRole`, `DocXFragmentRole`, `DocXImageRole`, `DocXTextSelectionRole` | `GenerateDocXDocument`, `AddDocXFragment`, `AddDocXParagraph`, `ApplyTextBindings`, `ReinjectTextBindings`, `SelectGeneratedDocXFragment`, `GenerateDocXTable`, `ReinjectFromDocXTable`, `SelectGeneratedDocXTable`, `GenerateDocXImage`, `SelectGeneratedDocXImage`, `CreateEmptyDocXResource` | `SelectDocXParagraph`, `SelectUniqueDocXParagraph` |

## Example

From the test resource center (`TestResourceCenter/FML/TestLibrary.fml/LibraryVirtualModel.fml/LibraryVirtualModel.fml`):

```fml
import java.lang.String;

@URI("http://openflexo.org/docx-test/TestResourceCenter/TestLibrary.fml/LibraryVirtualModel.fml")
model LibraryVirtualModel {

	public concept Book {
		String title;
		String author;
		String edition;
		String type;
		String description;

		create(String aTitle, String anAuthor, String anEdition, String aType, String aDescription) {
			title = aTitle;
			author = anAuthor;
			edition = anEdition;
			type = aType;
			description = aDescription;
		}
	}
}
```

## Modules

| Module | Content |
|---|---|
| `docx-ta` | adapter, model slots, resources, domain model, dictionaries |
| `docx-ta-ui` | controller, icons, module views, inspectors |
| `docx-ta-test-rc` | test resource center |

## Build and test

From `openflexo-dev` (local sources of the whole platform):

    ./gradlew --continue :openflexo-docx:docx-ta:cleanTest :openflexo-docx:docx-ta:test

Tests run with `ignoreFailures = true`: read the `Results:` line, not the exit status.

## Known defects and backlog

- Known defects: [KNOWN_DEFECTS.md](KNOWN_DEFECTS.md) (`DOCX-D-<n>`), fixed ones in `FIXED_DEFECTS.md` (created with the first fixed defect).
- Features, evolutions and user requests: [BACKLOG.md](BACKLOG.md) (`DOCX-F-<n>`).
- Issues: https://github.com/openflexo-team/openflexo-docx/issues

## License

Dual-licensed under the EUPL (1.1 or later) and the GNU GPL (3 or later), as stated in the header of each source file;
[LICENSE](LICENSE) holds the text of the GPL.
