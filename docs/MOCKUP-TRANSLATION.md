# Mockup to Kotlin translation map

AriaForge UI is a systematic conversion of the approved mockup code
(`Cantarella_-_Preview_Desain_Kali_Mobile_0_dxrf.html`, evolved in the
AriaForge Mockup space), not a visual reinterpretation. This file is the
auditable mapping. Exact numeric tokens live in `MOCKUP-TOKENS.md`.

## Conversion rules

| Mockup (HTML/CSS/JS) | Kotlin Compose |
|---|---|
| CSS variables (`--surface`, `--border`, `--accent`, ...) | Token vals in `ui/Theme.kt` with identical hex/alpha |
| Tailwind spacing scale (1 = 4px) | Same number in dp (`px-4` = 16.dp horizontal padding) |
| Tailwind type scale (text-xs 12/16, sm 14/20, base 16/24, lg 18/28, xl 20/28, 2xl 24/32) | `AriaTypography` in `ui/Theme.kt`; arbitrary `text-[Npx]` = N.sp |
| `font-medium/semibold/bold` | FontWeight 500/600/700 of embedded Inter |
| Inter (UI) + JetBrains Mono (terminal) webfonts | Embedded static instances in `res/font` (OFL), `InterFamily` / `JetBrainsMonoFamily` |
| Device frame 412 CSS px, CSS px ignore system font scale | `LocalDensity` scaled so 412 design units span the screen, fontScale pinned to 1 unless larger-text accessibility is enabled (`AriaForgeActivity.kt`) |
| `.amoled-ambient` corner radial glows | Radial gradient brushes over true black in `AriaForgeActivity.kt` |
| `.card-surface` (radius 18, 1px border) | `CardBox` in `Common.kt` |
| Chip / status chip classes | `CompactChip` / `StatusChip` in `Common.kt` |
| Section heading (12px/600 uppercase tracking-wider) | `SectionTitle` in `Common.kt` |
| `.extra-key` (min-w 42, h 34, radius 9, JetBrains 11/600) | Extra key chips in `Sessions.kt` |
| `.switch-track` 46x26, thumb 20 | Material Switch (closest native equivalent; see differences) |
| Inline SVG icons, Material Symbols Rounded nav (later correction) | `ui/RoundedIcons.kt`: path data copied from google/material-design-icons `symbols/web/*/materialsymbolsrounded`, outline + fill1 variants |
| DOM screen structure | One composable per screen: `Home.kt`, `Store.kt`, `Sessions.kt`, `Files.kt`, `Settings.kt`, welcome/wizard in `Home.kt`, tool detail in `Store.kt` |
| JS state + handlers | `AppState.kt` state holders and the same click/change handlers |
| Floating pill nav (later correction over the file's full-width bar) | `FloatingPillNav` in `Common.kt`: solid pill, transparent behind, sliding indicator, filled icon active / outline inactive |

## Known differences that remain

- Switch, slider, text field, dialog and sheet are Material 3 components
  restyled to token colors/sizes; their internal geometry is not pixel-equal
  to the CSS originals.
- Backdrop blur (glassmorphism, header blur) has no direct Compose
  equivalent on all Android versions; glass stays off by default as in the
  mockup.
- Terminal text renders in the real Termux TerminalView with JetBrains
  Mono, not a DOM log.
- Catalog, services, files and queue data are sample data with real
  interactions until the Kali engine stage lands.
