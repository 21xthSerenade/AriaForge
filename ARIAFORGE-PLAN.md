# AriaForge Plan

AriaForge is a fork of Termux (termux/termux-app), GPLv3 only, with
Apache 2.0 exceptions for the terminal-emulator and terminal-view
libraries inherited from Android Terminal Emulator. Upstream history,
license files, and Termux credit stay intact. AriaForge is not
affiliated with Termux or Kali Linux; Kali and NetHunter are
trademarks of their owners.

Package ID: `com.serenade.ariaforge`
Name: AriaForge, subtitle "Kali tools for Android"

## Foundation found in the fork

- Modules: `:app`, `:termux-shared`, `:terminal-emulator`,
  `:terminal-view` (see `settings.gradle`).
- App version 0.118.0, versionCode 118, namespace `com.termux`.
- minSdk 21, targetSdk 28, compileSdk 36. The low targetSdk is what
  lets Termux execute binaries from its own prefix; raising it needs
  the termux-exec approach and careful testing.
- Bootstrap variant `apt-android-7` by default; bootstrap zips are
  downloaded at build time from termux-packages releases with SHA-256
  checks (`downloadBootstraps` task in `app/build.gradle`).
- Native code via ndkBuild (`src/main/cpp/Android.mk`), ABI splits
  for x86, x86_64, armeabi-v7a, arm64-v8a plus universal.

## Staged rebrand

1. Identity: applicationId and namespace to
   `com.serenade.ariaforge`, app name AriaForge, origami dragon
   launcher icon, manifest placeholders, file provider authorities,
   and every hardcoded `com.termux` path reviewed one by one. The
   prefix path changes with the package name, so bootstrap variant
   support in termux-shared must be checked before renaming.
2. Welcome: LilyBloom-style welcome before setup, round profile
   photo, username only, Skip left and Next right as separate pills,
   no password and no login. Skip yields the Researcher placeholder.
3. UI: Jetpack Compose Material 3 shell replacing the legacy UI
   screen by screen, floating bottom pill with transparent backdrop
   and sliding active indicator, Material Symbols Rounded navigation
   icons (filled active, outlined inactive), AMOLED black with blue
   accent and indigo, emerald, mono choices, glassmorphism off by
   default. Terminal view stays the upstream terminal-view embedded
   in Compose.
4. Kali: first-launch wizard installs Kali through proot-distro in a
   visible Installer session, resumable after interruption.
5. Store: full Kali catalog by category and subcategory, search,
   bulk install, category and subcategory install, tool detail with
   install and uninstall, compatibility shown as information only.
6. Services: dashboard Services card detecting installed services
   from any install path, Start, Stop, Restart, logs, start on
   launch. A Rust service manager (UniFFI or JNI) supervises
   processes directly because proot has no systemd. PostgreSQL is
   its own Store item; Metasploit opens with or without its database.
7. Files: automatic per-tool folders, tool-saved files first,
   automatic dated session logs otherwise, with a Settings toggle
   and size limit.
8. Settings: profile view and Edit/Save modes, terminal font and
   themes that change the real session, extra-key order, storage
   manager, backup and restore, notifications, language (English
   default, Indonesian and Japanese fully translated except tool
   names, commands, and terminal output), accessibility.
9. Distribution: GitHub Releases and F-Droid. Google Play is not a
   target. Release signing with a real keystore kept out of the
   repository; the upstream debug test key is never used for
   releases.

## Hard rules

- No gate of any kind: no bug bounty gate, no eligibility gate, no
  role gate, no approval gate. The app is universal and free for the
  user. Compatibility labels are information only and never block
  installing or using a tool.
- English only in the repository: commits, changelog, README, and
  issues, except deliberate translations. Conventional commits.
- The origami dragon icon is final and is never regenerated.
- Upstream credit stays honest: forked from Termux, GPLv3.

## Stage 2 status (2026-12-17)

- Identity applied: app name AriaForge, applicationId
  `com.serenade.ariaforge`, version 0.1.0, origami dragon icon.
  Code namespace stays `com.termux` for now to keep upstream merges
  manageable.
- Bootstrap warning: upstream bootstrap binaries hardcode the
  `/data/data/com.termux/files/usr` prefix. Changing the package
  therefore breaks the stock bootstrap; apt cannot run until a
  custom-prefix bootstrap is built or the Kali rootfs runs through
  proot with its own prefix binding. The embedded terminal session
  uses the Android system shell in this stage.
- Compose Material 3 shell is the launcher: LilyBloom-style
  welcome, floating pill navigation, Home, Store, Sessions with the
  real upstream TerminalView embedded, Files, Settings. Sample
  catalog data remains until Kali catalog sync lands.
