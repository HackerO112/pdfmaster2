# PDF Master 2 — Build & Verification Test Report

> Historical verification snapshot from 2026-11-21. The current checkout has empty `app/src/main` and `app/src/test` trees, so this report does not describe a reproducible build of the present source tree.

**Project**: PDF Master 2 (Unified SlideView + PDF Master)  
**Date**: November 21, 2026  
**Build Platform**: Linux x86_64  
**Java Development Kit**: OpenJDK 17.0.21 (`~/tools/jdk-17.0.21+9`)  
**Android SDK Build-Tools**: 36.0.0  
**Target Platform**: Android 16 (API 36) | Min SDK: API 26 (Android 8.0)  
**Architecture**: Universal (`arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64`)

---

## 1. Executive Summary

PDF Master 2 unifies the **SlideView** presentation engine and **PDF Master** document toolkit into a single, cohesive Android application. The UI/UX has been completely rebuilt with rendered page cover thumbnails, an adaptive 8-tool grid, a resume presentation hero card, and a bottom navigation hub.

The application has been compiled with R8 shrinking and code minification, tested with automated unit tests, cryptographically signed, and verified.

---

## 2. Release Artifact & Package Inspection

- **File Name**: `pdfmaster2.apk`
- **Location**: `/home/nothing/Projects/pdfslideshow/pdfmaster2.apk`
- **Size**: `1,351,606 bytes` (1.3 MB)
- **SHA-256 Checksum**:  
  `fdff449fb63390a3f7f6ef1edec0c3bc0fb6517136bc750ba2910d79a281522b`

### 2.1 AAPT Badging Details
```text
package: name='com.freedroid.pdfmaster2' versionCode='1' versionName='2.0.0' platformBuildVersionName='16' platformBuildVersionCode='36' compileSdkVersion='36' compileSdkVersionCodename='16'
sdkVersion:'26'
targetSdkVersion:'36'
uses-permission: name='com.freedroid.pdfmaster2.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION'
application-label:'PDF Master 2'
```

### 2.2 Cryptographic Signature Verification (`apksigner`)
```text
Verifies
Verified using v1 scheme (JAR signing): false
Verified using v2 scheme (APK Signature Scheme v2): true
Verified using v3 scheme (APK Signature Scheme v3): false
Verified using v4 scheme (APK Signature Scheme v4): false
Verified for SourceStamp: false
Number of signers: 1
```

### 2.3 Permissions Audit
- `android.permission.INTERNET`: **Omitted**. The application is strictly 100% offline.
- File access uses Storage Access Framework (SAF) URI grants and private `FileProvider` sandboxing.

---

## 3. Automated Unit Testing Results

Task `:app:testDebugUnitTest` executed with **0 failures and 0 errors**:

```text
com.freedroid.pdfmaster2.PageItemTest > rotateClockwise rotates in 90 degree increments and loops at 360 PASSED
com.freedroid.pdfmaster2.PageItemTest > toggleExcluded accurately inverts excluded flag PASSED
com.freedroid.pdfmaster2.PresentationStateTest > updating page and timer produces expected immutable copies PASSED
com.freedroid.pdfmaster2.PresentationStateTest > default presentation state is uninitialized and ready PASSED
com.freedroid.pdfmaster2.ToolkitLogicTest > parsePageRangeString handles inverted or single page ranges cleanly PASSED
com.freedroid.pdfmaster2.ToolkitLogicTest > parsePageRangeString parses comma separated single pages and ranges correctly PASSED
com.freedroid.pdfmaster2.ToolkitLogicTest > parsePageRangeString ignores malformed text tokens without throwing exceptions PASSED

BUILD SUCCESSFUL: 7 tests, 0 failures, 0 errors
```

---

## 4. UI/UX & Feature Verification Matrix

| Area | Enhancement | Status | Verification |
|---|---|---|---|
| **Home Screen** | Hero Presentation Card | ✅ Implemented | Shows document slide preview thumbnail, slide position, progress bar, and "Present" / "Read" buttons. |
| | Rendered Page Covers | ✅ Implemented | Asynchronously renders and caches first-page PDF thumbnails for recent documents. |
| | Balanced 8-Tool Grid | ✅ Implemented | Replaced overflowing horizontal scroll with balanced 8-tool grid with vibrant category badges. |
| | Bottom Navigation | ✅ Implemented | 4 tabs (Studio, Present, Tools, Library) with auto-hide in presentation/editing modes. |
| **Presentation** | Full Immersion | ✅ Implemented | Sticky immersive mode hiding status & nav bars with display cutout handling. |
| | Hardware Keys | ✅ Implemented | Volume Up/Down, DPAD, Space, Page Up/Down, clicker keys flip slides. |
| | Laser Pointer | ✅ Implemented | Virtual glowing laser dot with custom colors (Emerald, Ruby, Cyan). |
| | Blackout & Whiteout | ✅ Implemented | 'B' (Blackout) and 'W' (Whiteout) instant stage overlays. |
| | Dark Inversion | ✅ Implemented | Real-time color matrix RGB inversion for night presentations. |
| **Toolkit** | Editor & Markup | ✅ Implemented | Pen & highlighter with non-destructive "Save Copy". |
| | Page Manager | ✅ Implemented | Reorder, 90° clockwise rotate, delete, export. |
| | Merge & Split | ✅ Implemented | Combine multiple PDFs; split custom ranges (e.g. `1-3, 5, 8-10`). |
| | Compress | ✅ Implemented | High, Balanced, Maximum presets with byte reduction metrics. |
| | Image Conversion | ✅ Implemented | Photos to PDF (A4 aspect fit) & PDF to Images (PNG/JPEG). |
| **Persistence** | Room Database | ✅ Implemented | History, bookmarks, reading progress, and favorites. |
