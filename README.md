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

## Requirements

| Dependency | Version | Notes |
| --- | --- | --- |
| Java | 21+ | OpenJDK or Oracle JDK |
| Maven | 3.8+ | For building |
| Tesseract | any | **Optional** — only needed for scanned PDFs |

Install Tesseract on Linux:
```bash
sudo apt install tesseract-ocr tesseract-ocr-eng
```

---

## Running

```bash
# Development
mvn javafx:run

# Build fat JAR (for local use on same OS)
mvn package
java -jar target/saveyourtokens-1.0.0-SNAPSHOT.jar
```

> **Note on distribution:** JavaFX native libraries are platform-specific. The fat JAR
> works on the machine it was built on. For cross-platform distribution use
> `jlink` + `jpackage` (JDK 14+).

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
