# RustyFiles Android 0.1.0

RustyFiles Android is a standalone native companion to the RustyFiles desktop project, not a binary
port of the GPUI desktop interface. This release includes the Android project source, build
instructions, and a 13-image screenshot gallery covering Home, Disk Map, browsing, bookmarks,
archives, media playback, notifications, and appearance settings. The original project's README,
repository history, and credits are preserved.

## Detailed feature list

### Home, storage, and navigation

- Home's Storage Overview shows used/total capacity and links separately to Browse storage and
  Disk Map. Six category shortcuts cover Downloads, Documents, Images, Audio, Videos, and
  Archives; Home and Recent Files have scrollable lists above fixed bottom navigation.
- Disk Map scans readable shared-storage folders off the UI thread, shows progress, and renders
  proportional folder blocks. Drill down by tapping a block or row; each level shows direct-file
  sizes, folder totals, item counts, breadcrumbs, and inaccessible-folder notices.
- Browse internal and detected removable volumes, including OTG, in multiple tabs and list,
  details, or grid mode. Sort, filter, search within a folder, or search readable shared storage.
  Voice search is available when an Android speech recognizer is installed.
- General search displays up to 5,000 results. Home category shortcuts scan readable shared
  storage without that result cap; the Downloads shortcut opens Downloads directly.
- Create folders; open files in RustyFiles or use Open with; rename, copy, move, paste, delete,
  share, copy paths, and bookmark. Floating clipboard actions complement file and folder menus.
- Folder details scan recursively for file counts and total size and report inaccessible folders
  and cancellation. Recent Files supports long-press actions, including opening the original
  containing folder. Folder and file bookmarks have separate scrollable lists.

### Previews, text editing, and installation

- Preview recognized text files, raster images, PDFs, supported videos, office-document text, and
  supported archive members inside RustyFiles.
- Edit and save regular text files up to 4 MB. Recognized BOM encodings are preserved, and a file
  changed since opening is not silently replaced. Larger files and archive members are preview-only.
- DOCX, ODT, PPTX, XLSX, ODS, and ODP have plain-text content previews, not full office layouts.
  Other document types can be handed to a compatible installed Android viewer.
- APK installation goes through Android's per-app unknown-source permission and the normal system
  installer confirmation.

### Archives

- Browse ZIP, RAR 1.5-5, 7z, TAR, TAR.GZ, TAR.XZ, TAR.ZST, TAR.BZ2, GZ, XZ, ZST, BZ2, and ISO.
  Numbered ZIP/7z volumes, `.partN.rar`, and `.r00` RAR sets require their matching volumes.
- ZIP extraction checks member paths and offers keep/replace/skip collision choices with
  cancellable progress. Native extraction uses numbered names rather than silently replacing
  existing files. Missing or unsupported volumes return an error.
- Preview supported archive members without extracting the whole archive and create ZIP archives
  from selected files and folders. Archive password prompts are not exposed in the Android UI.

### Audio, video, and appearance

- The native music player displays embedded artwork when available, track metadata, seek, volume,
  speed, repeat, shuffle, and previous/next controls. Background playback uses a foreground
  service and persistent pause/resume notification; closing the player stops playback.
- The native video player supports immersive landscape fullscreen; available codecs depend on
  Android and the device. The image viewer includes previous/next navigation, metadata, sharing,
  bookmarks, and details while keeping the current image visible during navigation.
- The Fluent glass interface follows system light/dark mode. Android 12+ blurs behind app-owned
  popups; older versions use translucent tint. Settings can restore the default background, choose
  a solid color (including AMOLED black), or persist an image selected through Android's system
  picker.
- File transfers, scans, filtering, and sorting run off the UI thread; storage list/grid views
  recycle visible rows for large directories.

## Requirements and limitations

- The APK is packaged for `arm64-v8a` only and uses the release build variant with a dedicated
  app-signing key. Users who installed the earlier debug-signed APK must uninstall it before
  installing this one; uninstalling removes app-local settings and data.
- Background playback notifications require Android's notification permission; Android asks the
  user when music playback is first opened. Playback itself remains user-controlled.
- Android 11+ grants all-files access through the app-specific Settings page; the app does not
  bypass that choice. Android may still block protected paths such as `Android/data` and
  `Android/obb`.
- Dual panes, archive password entry, firmware/console image extraction, undo/redo, cloud/network
  locations, conversion, and desktop settings/add-ons are not included. Firmware payloads and
  encrypted console packages need separate parsers and, for some formats, user-provided keys.

## Build and verification

See the [Android guide and screenshot gallery](https://github.com/adesyaefull/rustyfiles-android/blob/main/android/README.md).
The release APK was compiled, aligned, and signature-verified. It was not installed over the
existing debug-signed app because Android requires uninstalling the old app before changing its
signing certificate. On a POCO running Android 17 (API 37), MP3 playback, background continuation
after Home, and pause/resume from the notification were tested in the earlier debug build. This
device check does not imply that every listed feature was retested on that device.

APK SHA-256:

```text
CCF8DD00FA01A39011065E777355D425B629B9756D97D533481848BA6708C569
```

## Credits

The Android port is by [Adesyaefull](https://github.com/adesyaefull). RustyFiles' original project,
desktop app, and upstream credits are at [gelenmedya/rustyfiles](https://github.com/gelenmedya/rustyfiles).
