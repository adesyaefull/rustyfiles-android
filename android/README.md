# RustyFiles for Android

The desktop application uses GPUI, whose platform backend in this repository does not include
Android. This standalone native Android app is a mobile implementation rather than a binary port of the
desktop interface.

## Screenshots (13)

<table align="center">
  <tr>
    <td align="center" valign="top" width="33%"><img alt="Home with Storage Overview, categories, and Recent Files" src="screenshots/home-storage-overview.jpg" width="100%"><br><sub>Home</sub></td>
    <td align="center" valign="top" width="33%"><img alt="Disk Map with folder blocks, totals, and drill-down list" src="screenshots/disk-map.jpg" width="100%"><br><sub>Disk Map</sub></td>
    <td align="center" valign="top" width="33%"><img alt="Storage browser with search, filters, and file list" src="screenshots/storage-browser.jpg" width="100%"><br><sub>Storage browser</sub></td>
  </tr>
  <tr>
    <td align="center" valign="top" width="33%"><img alt="Archive preview with contents and extraction actions" src="screenshots/archive-preview.jpg" width="100%"><br><sub>Archive preview</sub></td>
    <td align="center" valign="top" width="33%"><img alt="Bookmarked files in a separate scrollable screen" src="screenshots/bookmarked-files.jpg" width="100%"><br><sub>Bookmarked files</sub></td>
    <td align="center" valign="top" width="33%"><img alt="Recent Files list with file types and dates" src="screenshots/recent-files.jpg" width="100%"><br><sub>Recent files</sub></td>
  </tr>
  <tr>
    <td align="center" valign="top" width="33%"><img alt="Music player seek, playback, volume, speed, and track controls" src="screenshots/music-player-controls.jpg" width="100%"><br><sub>Music player</sub></td>
    <td align="center" valign="top" width="33%"><img alt="Native video preview screen" src="screenshots/video-preview.jpg" width="100%"><br><sub>Video preview</sub></td>
    <td align="center" valign="top" width="33%"><img alt="Native image viewer with metadata and actions" src="screenshots/image-viewer.jpg" width="100%"><br><sub>Image viewer</sub></td>
  </tr>
  <tr>
    <td align="center" valign="top" width="33%"><img alt="Home Audio category" src="screenshots/audio-category.png" width="100%"><br><sub>Audio category</sub></td>
    <td align="center" valign="top" width="33%"><img alt="Native music player" src="screenshots/music-player.png" width="100%"><br><sub>Now playing</sub></td>
    <td align="center" valign="top" width="33%"><img alt="HyperGlass, solid-color, and image background settings" src="screenshots/app-background-settings.jpg" width="100%"><br><sub>Background settings</sub></td>
  </tr>
</table>
<p align="center">
  <img alt="Background playback notification with pause and resume controls" src="screenshots/background-notification.png" width="66%"><br>
  <sub>Background playback notification</sub>
</p>

Download the latest build from the
[RustyFiles Android releases page](https://github.com/adesyaefull/rustyfiles-android/releases).

## Feature details

### Storage browsing, search, and file actions

The app supports Android all-files access, tabs for internal and detected removable storage,
additional tabs, folder-scoped search, Home search, and an optional all-storage search scope in
Storage (up to 5,000 displayed matches). Storage search supports voice input when a speech
recognizer is installed. The app also provides list/details/grid views, sorting,
open/open-with, rename, create, copy/move/paste, delete,
sharing, path copy, folder and file bookmarks, common and removable storage locations, a storage dashboard,
category filters including APK packages, and recent files. Text files such as TXT, LOG, configuration, source, and other
recognized text formats open in RustyFiles' native viewer from the browser, Recent Files, and ZIP
members. Regular text files up to 4 MB can be edited and saved in-app; larger files and archive
members remain preview-only, with the first 4 MB shown where applicable. Saves preserve recognized
BOM-based encodings and replace the file only if it has not changed since opening.

### Images, videos, documents, and APKs

Raster images including PNG,
PDF files, and common video containers such as MP4, MKV, MOV, and WebM open in RustyFiles' native
viewer. The video player can switch to immersive landscape fullscreen; available codecs depend on
Android and the device. DOCX, ODT, PPTX, XLSX,
ODS, and ODP have an in-app
plain-text content preview; other document types use a compatible installed Android viewer when
available. APK taps request Android's per-app unknown-source permission when needed,
then hand the package to the system installer for its normal confirmation and permission review.

### Archive browsing, extraction, and ZIP creation

ZIP archives keep the Android-native browser and extraction flow, including safe-path checks,
keep/replace/skip collision choices, and cancellable progress. The desktop Rust archive engine is
now connected to Android for RAR 1.5-5, 7z, TAR/TAR.GZ/TAR.XZ/TAR.ZST/TAR.BZ2, GZ/XZ/ZST/BZ2,
and ISO browsing and extraction. Numbered ZIP/7z volumes, `.partN.rar`, and `.r00` RAR sets are
handled by the same engine; missing or unsupported volumes return an error. Native extraction
checks member paths and keeps existing files by choosing a numbered name. Individual members can
be previewed without extracting the whole archive. The archive preview groups archive details,
contents, extraction destination, and native extraction/open-with actions in one glass-styled
screen. Password prompts are not yet exposed in the Android UI. The JNI library is currently
packaged for `arm64-v8a` only. ZIP creation is available
for selected files and folders. File transfers and directory
scanning, filtering, and sorting run off the UI thread. Folder details scan recursively and report
file counts, total size, inaccessible folders, and cancellation. Storage list and grid views recycle
visible rows to keep large folders responsive. Opening files in RustyFiles uses
its native preview/details; the explicit "Open with" action hands a file to another installed app.
Selected items have floating Copy/Move/Paste shortcuts in addition to the existing action bars.

### Permissions and shared-storage behavior

On Android 11 and newer, all-files access is a special permission granted from Android Settings;
the app opens the per-app access page and does not bypass the user's choice. Android still restricts
some protected locations, such as `Android/data` and `Android/obb`. Older Android versions use the
normal storage permission dialog.

### Interface, settings, and navigation

The interface uses the RustyFiles Fluent palette in both system light and dark modes: neutral
translucent surfaces, subtle borders and selection fills, and the source palette's default accent
colours. Cards, file rows, category tiles, dialogs, and the floating navigation share the same glass
surface; the app backdrop itself is unchanged. Active tabs use the source's neutral translucent
selection lens rather than a fixed blue fill. Browser actions scroll horizontally on narrow screens
instead of squeezing button labels together, and navigation selection is clipped to the floating
capsule. The floating navigation uses distinct colored icons in a narrower capsule. Folder bookmarks are available from each folder's popup actions, while
Settings includes separate scrollable in-app lists for bookmarked folders and bookmarked files;
neither list opens in a popup.
Each tab can return to the internal-storage root even after another tab is closed. Settings actions
are grouped in a single glass panel, and Recent Files uses one icon-and-divider list panel rather
than separate file cards. The Storage browser shows volume capacity cards and uses rounded glass
search and filter surfaces in list and grid modes. The top-right three-line menu is anchored to the
corner and contains New folder, Sort, View, and Refresh; the separate toolbar row is removed.
Selected items and clipboard contents show bottom-right floating Copy, Move, and Paste buttons; the
existing per-item folder-picker actions remain available. File and folder action menus use the
reference's distinct multicolour icons, and folder details show a consistent scan state and summary.
Home category icons use the desktop
file-kind colours, and Recent
Files opens supported previews inside RustyFiles; unsupported preview types show their details
without launching another app. All app-owned dialogs and popup menus, including file actions,
pickers, confirmations, and progress, are forced at runtime to use the exact same glass panel as the
floating navigation; the default Android dialog panel is not layered behind it. Android 12+ also
blurs behind these popups. Android-owned installer and Settings screens retain their system theme.
Home, Storage, Recent Files, and Settings use a shared title header; Storage is labeled "Explore Files".
Home's six categories are grouped in one glass panel, section action links align with their headings,
and the storage-distribution hint is centered. Home and the Recent Files page use dedicated
scrollable recent lists above the fixed bottom navigation.
Home's Storage Overview provides separate Browse storage and Disk Map actions. Disk Map scans
readable shared-storage folders off the UI thread, shows a loading indicator and progress while
measuring folder sizes, and presents proportional maps of each folder's immediate subfolders and
files. Tap a folder block or row to drill into its contents; use the parent control or Android Back
to move up, and the breadcrumb path shows the current location. Each level reports total size and
item count, includes the sizes of files stored directly in that folder, and lists all readable
subfolders. "Open this folder in Storage" provides access to the normal file browser. Android-
protected folders are reported as inaccessible instead of being bypassed.
Home category shortcuts scan all readable shared-storage folders for matching files (the Downloads
shortcut opens Downloads); category results are not truncated at the general search limit. Leaving
that filtered Storage view resets its category, search, and folder to the normal Storage starting
state. The initial storage listing is deferred until Storage is opened to reduce launch-time work.
Choice menus use thin row dividers and trailing chevrons or selection marks. Settings,
credit/support links, storage locations, app-background options, and file/folder actions use
distinct multicolour glyphs without icon medallions. Settings keeps
About & credits compact with two rows that open regular in-app pages, not popups or dropdowns. The
original RustyFiles page lists project/developer credits and GitHub-star and Buy Me a Coffee support
links; the Android port page credits
[Adesyaefull](https://github.com/adesyaefull) and lists GitHub-star and Ko-fi support links.
The `F84D-1584` storage volume is identified as OTG and uses a USB-storage icon.
Home categories, recent items, file rows, and archive members use full-colour type icons based on
the supplied reference. The launcher icon uses the official RustyFiles asset
`crates/rf-app/assets/rustyfiles.png` from the upstream MIT-licensed repository.

### File actions and media players

Every file type can be bookmarked or shared from its file actions; Recent Files also supports
long-press actions, including opening the item's original containing folder. Audio files open in a
native music player with embedded artwork, track metadata, seek, volume, speed, repeat, shuffle,
and next/previous controls; playback continues in the background with a persistent notification and
pause/resume controls. Closing the player stops playback. The image viewer provides subtle previous/next arrows for images in the current
file view, plus share, bookmark, details, and more actions and a metadata panel. During image
navigation, the current preview remains visible until the next image is ready, avoiding a flash of
the app background.

### Background appearance

The desktop HyperGlass
renderer is a Windows
D3D11/DirectComposition effect (including refraction and frost), so it cannot run on Android;
Android 12+ uses the platform blur-behind effect as its closest equivalent, while older versions
retain the source-matched translucent tint without blur. Settings lets the user choose a solid
background color (including AMOLED black) or a persisted, subtly dimmed image from the system
image picker, and restore the default HyperGlass background at any time.

### Permissions and unsupported features

General home-wide search only covers storage exposed to the app and displays at most 5,000 matches;
Android may deny particular folders. Firmware-specific payloads and images (`payload.bin`, sparse
Android images, `.lz4`, `.dat.br`, `.new.dat`, `.sin`, CPIO) and PS4 PKG/Switch NSP are not
implemented; they require separate format-specific parsers and, for some packages, user-supplied
decryption keys.
Feature parity is still incomplete: this app does not yet include dual panes, native archive password
prompts, Android firmware/console image extraction, undo/redo, cloud providers,
network locations, conversion, or the desktop app's settings and add-ons. APK installation remains
subject to Android's user-facing security prompts. All-files access is limited to shared storage
that Android exposes to file managers; the operating system blocks some protected app-specific
directories.

## Build

Install JDK 17, Gradle 8.9, Android SDK Platform 35, Android NDK 29, and Rust stable. Add the
`aarch64-linux-android` Rust target with `rustup target add aarch64-linux-android`. On Windows,
install the Visual C++ build tools needed by Rust build scripts. Set `JAVA_HOME` to JDK 17 and
`ANDROID_HOME` (or `ANDROID_SDK_ROOT`) to the SDK directory. From this `android` directory run
`gradle :app:assembleDebug`; Gradle builds the Rust JNI archive library for arm64 before packaging.
The generated debug APK is at `app/build/outputs/apk/debug/app-debug.apk`.

For a signed release build, set `RUSTYFILES_ANDROID_KEYSTORE`,
`RUSTYFILES_ANDROID_STORE_PASSWORD`, `RUSTYFILES_ANDROID_KEY_ALIAS`, and
`RUSTYFILES_ANDROID_KEY_PASSWORD` in the build environment, then run
`gradle :app:assembleRelease`. The release APK is at
`app/build/outputs/apk/release/app-release.apk`. The release variant remains unsigned unless all
four signing variables are set. Keep the keystore and its passwords outside source control.
Android Studio can also open this directory after its Gradle installation is configured to use
JDK 17.

The first launch asks the user to grant storage access. If declined, use the storage-access button
in the app to open Android Settings and grant it later.
