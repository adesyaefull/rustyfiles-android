# RustyFiles Android 0.1.0

This is the standalone native Android port of RustyFiles. It brings core file-manager workflows
to Android while keeping the original RustyFiles project and desktop credits intact.

## Features

- Browse internal storage and detected removable volumes, with multiple tabs and list, details,
  and grid layouts.
- Create folders; sort, search, rename, copy, move, paste, delete, share, and bookmark files and
  folders. Folder bookmarks and file bookmarks have separate lists.
- Browse Home categories and Recent Files, and search readable shared storage.
- View storage usage and explore the interactive Disk Map, drilling into folders to see their
  contents and sizes.
- Preview images, PDFs, videos, common office documents, text files, and supported archive members.
  Edit and save regular text files up to 4 MB.
- Browse and extract ZIP, RAR, 7z, TAR/TAR.GZ/TAR.XZ/TAR.ZST/TAR.BZ2, GZ/XZ/ZST/BZ2, and ISO
  archives. Extraction checks member paths and reports unsupported or missing volumes.
- Play music in the native player with artwork, metadata, seek, volume, speed, shuffle, repeat,
  and previous/next controls. Playback continues after leaving the app; the foreground notification
  includes pause and resume actions.
- Use a native video player with immersive landscape fullscreen and a native image viewer with
  previous/next navigation.

## Requirements and limitations

- The APK is currently packaged for `arm64-v8a` only.
- Background playback notifications require Android's notification permission; Android asks the
  user when music playback is first opened. Playback itself remains user-controlled.
- All-files access is granted from Android Settings. Android still restricts some protected
  locations, including `Android/data` and `Android/obb`.
- Archive password prompts, Android firmware/console image extraction, cloud and network
  locations, and full desktop feature parity are not available in this port.
- `RustyFiles-debug.apk` is a debug-signed build, not a production-signed release.

## Build and verification

The source build instructions are in [README.md](README.md). This build was compiled, aligned,
signature-verified, and installed over USB. On a POCO running Android 17 (API 37), MP3
playback, background continuation after Home, and pause/resume from the notification were tested.

APK SHA-256:

```text
777917BE10CCD1E5930CCABB614FA74B64277EED67F57320536422C62F22FC01
```

## Credits

The Android port is by [Adesyaefull](https://github.com/adesyaefull). RustyFiles' original project,
desktop app, and upstream credits are at [gelenmedya/rustyfiles](https://github.com/gelenmedya/rustyfiles).
