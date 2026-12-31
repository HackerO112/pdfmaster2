<img src=".github/readme-cover.svg" width="100%" alt="PDF Master 2 — From PDF to presentation." />

[Visual tour](#tour)　·　[SlideView](#guide-1)　·　[Document Toolkit](#guide-2)　·　[Release](#guide-3)

# PDF Master 2

Use the document toolkit to prepare your file, then open it in SlideView to present it. The release section includes the APK path and installation instructions.

> **During a presentation**  
> Use the volume keys for slide changes and the blackout control when you want the audience to focus on the speaker.

<sub>I built this project with substantial help from AI tools, from early design through code and revisions.</sub>

---

<a name="tour"></a>

## Prepare and present

<a href=".github/walkthrough.jpg"><img src=".github/walkthrough.jpg" width="100%" alt="Document toolkit alongside SlideView Hub with hardware controls and laser colour." /></a>

<sub>UI illustrations based on the Android screens. The sample PDF is fictional.</sub>

1. Choose **Open PDF** or create a document from photos.
2. Use the toolkit to arrange the pages and save a copy.
3. Choose the deck in **SlideView Hub** and configure hardware navigation before presenting.

## 💎 FreeDroid 2.0 Design & UI/UX Enhancements

PDF Master 2 features a comprehensive UI/UX overhaul:
- **Hero Presentation Deck Card**: Instant 1-tap "Present Slide" or "Read" resumption with live slide page cover thumbnail, slide indicator (`Slide 5 / 18`), and emerald progress bar.
- **Rendered Document Covers**: Asynchronously renders real first-page previews of all documents in history, replacing generic placeholder glyphs.
- **Balanced 8-Tool Grid**: Clean, responsive 8-tool grid replacing cramped or overflowing horizontal rails.
- **Bottom Navigation Hub**: 4 tabs (Studio, Present, Tools, Library) that auto-hide during presentation and editing for pure OLED immersion.
- **Pure OLED Black (`#000000`) & Charcoal Elevators (`#141414`, `#1E1E1E`)**: Ultra-deep contrast, minimal glare, and high power efficiency.
- **Adaptive from 720p to 8K**: Responsive constraint bounding (`maxWidth = 680.dp`), multi-column support, and crisp supersampled vector rendering.

---

<a name="guide-1"></a>

## 📽️ Core Features: SlideView Presentation Engine

1. **True Sticky Fullscreen Immersion**: Status and navigation bars completely hidden with transient swipe reveals; notch/display cutouts handled via `shortEdges`.
2. **Screen Keep-Awake**: Device stays fully awake during presentations (`FLAG_KEEP_SCREEN_ON`).
3. **Stage Remote Key Listener**:
   - Volume Up / Down flips slides.
   - Bluetooth clickers and keyboards: `Page Down`, `Page Up`, `DPAD Left/Right`, `Space`, `Escape`.
4. **Interactive Virtual Laser Pointer**: Smooth touch drag with glowing emerald, ruby red, or cyan hotspot.
5. **Stage Blackout (`B`) & Whiteout (`W`)**: Instant full-screen blanking to bring audience focus back to the presenter.
6. **Dark Room Color Inversion (`I`)**: Real-time color matrix inversion to prevent eye-strain in dark auditoriums.
7. **Elapsed Session Timer & Slide Scrubber**: Floating transient HUD with live presentation timer and slider scrub.
8. **Auto-Advance Slideshow**: Automated slide progression (Off, 5s, 10s, 15s, 30s, 60s).

---

<a name="guide-2"></a>

## 🛠️ Complete PDF Document Toolkit

1. **Multi-Mode PDF Reader**:
   - Continuous vertical scroll or single-page view.
   - Smooth 1.0× to 5.0× pinch-to-zoom with double-tap reset.
   - **Bookmarks Strip**: Add or remove a bookmark for the current page and jump to any bookmarked page from the strip under the reader.
2. **Annotation Canvas (Editor)**:
   - Freehand pen with variable stroke thickness.
   - Semi-transparent highlighter tool.
   - 5 color swatches: Emerald, Cyan, Neon Yellow, Coral Red, Pure White.
   - Non-destructive **"Save Copy"**: saves a fresh PDF copy, never corrupting the original document.
3. **Merge Documents**: Combine multiple PDF files in linear sequence.
4. **Split & Extract**: Extract single pages or custom ranges (e.g., `1-3, 5, 8-10`).
5. **Page Manager**: Reorder pages, rotate 90° clockwise, delete unwanted pages, and export.
6. **Compress PDF**: High (150 DPI), Balanced (120 DPI), and Maximum (90 DPI) presets with live size tracking.
7. **Photos to PDF**: Convert camera and gallery snapshots into clean A4 PDF documents.
8. **PDF to Images**: Export high-resolution PNG or JPEG image sequences.
9. **Library & Bookmarks**: Room database persisting reading progress, timestamps, page counts, favorites, and per-document bookmarks.
10. **100% Offline Privacy**: Zero internet permissions (`android.permission.INTERNET` omitted).

---

<a name="guide-3"></a>

## 📦 Deliverables & Verification

- **Release APK**: [release/PDF-Master-2-v2.0.0.apk](release/PDF-Master-2-v2.0.0.apk) — signed, R8-minified release build (~1.4 MB) with the in-reader bookmarks strip.
- **Build Report**: [BUILD_AND_TEST_REPORT.md](BUILD_AND_TEST_REPORT.md) records the build and unit-test verification.
- Release builds are produced with `./gradlew assembleRelease`; configure a dedicated release keystore before Play Store distribution.

### Installation
```bash
adb install -r release/PDF-Master-2-v2.0.0.apk
```

---

## 🆓 Free alternative to paid tools

PDF Master 2 is free and fully offline. It replaces paid PDF, scanning and presentation-remote subscriptions:

| Paid tool | What people pay for | Free alternative in PDF Master 2 |
| :--- | :--- | :--- |
| **Adobe Acrobat Pro** | Subscription for PDF editing, merging, splitting and compression | Free reader, annotation editor, merge, split, page manager and compress tools |
| **PDFelement Pro** | Paid PDF editing and conversion | Free PDF to images, annotations, bookmarks and non-destructive save copy |
| **Smallpdf Pro** | Paid online PDF tools and file limits | Free offline PDF toolkit with no uploads and no file limits |
| **CamScanner Premium** | Subscription for scan-to-PDF and image export | Free Photos to PDF and PDF to images with local processing |
| **WPS Office Premium** | Subscription for PDF and office features | Free Android PDF studio with no account and no network permission |
| **Presentation clickers / remote apps** | Paid hardware or apps for slide control | Free SlideView mode with volume keys, keyboard keys, laser pointer, blackout and timer |
