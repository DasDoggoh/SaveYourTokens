# SaveYourTokens

A desktop PDF-to-Markdown converter built for LLM consumption. Drop in your PDFs,
hit Convert, and get clean `.md` files that LLMs can actually read — no image-limit
complaints, no token-wasting screenshots.

---

## Features

- **Drag-and-drop GUI** — drop multiple PDFs or use the file picker
- **Batch conversion** — parallel processing across all CPU cores
- **Text with formatting** — bold, italic, and heading levels inferred from font metrics
- **Table extraction** — GFM pipe tables via Tabula (ruled-line and whitespace-aligned)
- **Image extraction** — embedded raster images saved as PNGs alongside the `.md` file
- **Optional OCR** — scanned pages transcribed via Tesseract (when installed)
- **Apple-inspired UI** — clean, minimal interface modelled on macOS design language

---

## Download a pre-built installer

Go to the [Releases](../../releases) page and download the installer for your platform:

| Platform | File |
| --- | --- |
| Windows | `SaveYourTokens-1.0.0.exe` — runs the installer, no Java required |
| macOS | `SaveYourTokens-1.0.0.dmg` |
| Linux | `saveyourtokens_1.0.0_amd64.deb` |

To trigger a new build, push a version tag:
```bash
git tag v1.0.0
git push origin v1.0.0
```

GitHub Actions then builds native installers for all three platforms automatically.

---

## Build from source

### Requirements

| Dependency | Version | Notes |
| --- | --- | --- |
| Java | 21+ | Any distribution that includes JavaFX (e.g. Liberica, Azul Zulu FX) |
| Maven | 3.8+ | Or use IntelliJ's bundled Maven |
| Tesseract | any | **Optional** — only needed for scanned PDFs |

### IntelliJ IDEA (Community Edition)

1. **File → Open** — select the `SaveYourTokens` folder; IntelliJ detects `pom.xml` and imports automatically
2. Wait for Maven to download dependencies (first run only)
3. Open the **Maven** panel on the right → **Plugins → javafx → javafx:run** — click to launch

   Alternatively, create a Run Configuration manually:
   - Main class: `com.saveyourtokens.app.Main`
   - VM options: `--add-modules javafx.controls,javafx.graphics,javafx.base`

### Command line

```bash
mvn javafx:run
```

### Optional: Tesseract OCR (for scanned PDFs)

```bash
# Linux / WSL
sudo apt install tesseract-ocr tesseract-ocr-eng

# macOS
brew install tesseract

# Windows — download from https://github.com/UB-Mannheim/tesseract/wiki
```

---

## Architecture

```
src/main/java/com/saveyourtokens/
├── app/                  Entry point + JavaFX Application
├── model/                ConversionJob, DocumentStructure, sealed element types
├── conversion/
│   ├── pdf/              FormattingAwarePDFStripper, FontStyleAnalyzer
│   ├── stage/            Five-stage pipeline (Text → Table → Image → OCR → Assemble)
│   └── markdown/         MarkdownSerializer and per-element renderers
├── concurrency/          ThreadPoolExecutor-backed ConversionExecutor
├── io/                   PdfLoader, MarkdownWriter (atomic), ImageExporter
├── config/               AppConfig + JSON persistence
├── util/                 FileUtil
└── ui/                   JavaFX components + app.css
```

### Pipeline stages

1. **TextExtractionStage** — per-character font analysis → `ParagraphElement` with bold/italic/fontSize
2. **TableExtractionStage** — Tabula extracts tables, removes overlapping text elements
3. **ImageExtractionStage** — extracts embedded `PDImageXObject` items as PNGs
4. **OcrStage** *(optional)* — Tesseract OCR on pages with no extractable text
5. **StructureAssemblerStage** — sorts by page+y, promotes large-font paragraphs to headings

---

## Known limitations

- **Multi-column layouts** — text columns may interleave; reading order is heuristic
- **Complex tables** — merged cells and nested tables degrade gracefully but imperfectly
- **Diagrams / vector graphics** — rendered as raster PNG images; no semantic conversion
- **Encrypted PDFs** — surfaced as a clear error message; password entry not supported in v1
- **Font background highlights** — not a PDF primitive; detection is best-effort
