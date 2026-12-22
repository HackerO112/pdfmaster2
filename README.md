# PDF Master 2 — Offline Presentation Player & Document Studio

A complete, free, and open-source native Android application uniting the **SlideView** presentation engine and the full **PDF Master** document toolkit into an ultra-premium, privacy-first offline suite.

![FreeDroid Studio Identity](https://img.shields.io/badge/Identity-FreeDroid_Studio_2.0-00E676?style=for-the-badge)
![License](https://img.shields.io/badge/License-GPL_v3-10B981?style=for-the-badge)
![Target Android](https://img.shields.io/badge/Android-API_26_to_36-059669?style=for-the-badge)
![Privacy](https://img.shields.io/badge/Privacy-100%25_Offline_Zero_Tracking-000000?style=for-the-badge)

---

## 💎 FreeDroid 2.0 Design & UI/UX Enhancements

PDF Master 2 features a comprehensive UI/UX overhaul:
- **Hero Presentation Deck Card**: Instant 1-tap "Present Slide" or "Read" resumption with live slide page cover thumbnail, slide indicator (`Slide 5 / 18`), and emerald progress bar.
- **Rendered Document Covers**: Asynchronously renders real first-page previews of all documents in history, replacing generic placeholder glyphs.
- **Balanced 8-Tool Grid**: Clean, responsive 8-tool grid replacing cramped or overflowing horizontal rails.
- **Bottom Navigation Hub**: 4 tabs (Studio, Present, Tools, Library) that auto-hide during presentation and editing for pure OLED immersion.
- **Pure OLED Black (`#000000`) & Charcoal Elevators (`#141414`, `#1E1E1E`)**: Ultra-deep contrast, minimal glare, and high power efficiency.
- **Adaptive from 720p to 8K**: Responsive constraint bounding (`maxWidth = 680.dp`), multi-column support, and crisp supersampled vector rendering.

---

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
