# Token Mockup — Cantarella Preview Desain Kali Mobile

Sumber: `~/workspace/user/files/Cantarella_-_Preview_Desain_Kali_Mobile_0_dxrf.html` (3166 baris, Tailwind CDN tanpa config, font Inter 400/500/600/700 + JetBrains Mono/Fira Code/Source Code Pro/IBM Plex Mono 400/500/600). Bawaan: `data-theme=dark data-accent=blue data-glass=false`. Semua nilai px hasil terjemahan class; `≈` = tinggi turunan (padding + line-height), bukan height eksplisit.

## 0. Konvensi konversi & catatan kritis

| Hal | Nilai |
|---|---|
| Spacing scale | 0.5=2, 1=4, 1.5=6, 2=8, 2.5=10, 3=12, 3.5=14, 4=16, 5=20, 6=24, 10=40, 24=96, 28=112 px |
| text-xs/sm/base/lg/xl/2xl | 12/16, 14/20, 16/24, 18/28, 20/28, 24/32 px (font-size/line-height bawaan Tailwind) |
| text-[9px] s.d. text-[15px] | font-size saja; line-height inherit/normal (body tidak set line-height) kecuali ada leading-* |
| leading-none/tight/snug/relaxed | 1 / 1.25 / 1.375 / 1.625 |
| tracking-tight/wide/wider | -0.025em / 0.025em / 0.05em |
| font-medium/semibold/bold | 500 / 600 / 700; tanpa class = 400 |
| rounded / md / lg / xl / 2xl / 3xl / full | 4 / 6 / 8 / 12 / 16 / 24 / 9999 px |
| border | 1px, warna global `* {border-color: var(--border)}` |
| shadow-sm | 0 1px 2px 0 rgb(0 0 0/.05) |
| shadow-2xl | 0 25px 50px -12px rgb(0 0 0/.25) |
| backdrop-blur-md / [2px] | blur 12px / 2px |
| ring-2 | ring 2px, warna `var(--accent)` |
| tap-scale | :active scale .97, transisi .1s |
| anim-fade-up / page-in / sheet-up / pulse-dot | fadeUp .22s (translateY 8→0) / pageIn .24s cubic-bezier(.22,1,.36,1) (18→0) / sheetUp .26s (100%→0) / pulse 1.6s infinite (opacity 1↔.45, scale 1↔.86) |
| thin-scroll | scrollbar 4px, thumb border-strong radius 999 |
| Ikon SVG inline | nav/bell/back 20px stroke 1.8–2; mayoritas aksi/kategori 16px stroke 1.8–2.2; pause/play 14px; check di checkbox 14px stroke 3 |

Peringatan implementasi:
1. **Bottom nav di file ini BUKAN pill melayang**: bar penuh `border-t bg-nav px-1.5 pt-1.5 pb-2.5` (pb = max(10px, safe-area)). Pill hanya indikator aktif di dalam item (40×24). Versi pill melayang adalah koreksi sesudah file ini, tidak ada di sumber.
2. **`font-mono` ≠ JetBrains Mono**: itu stack mono bawaan Tailwind (ui-monospace dst). JetBrains hanya di `.terminal-output` (var --term-font) dan `.extra-key`. Semua label mono kecil (paket, ukuran, chip UI/APT) memakai stack bawaan.
3. **`py-0.2` tidak valid** di Tailwind bawaan (badge UI di kartu list, baris 1492): tidak menghasilkan padding vertikal.
4. Glass mati bawaan: `.glass-surface` hanya berefek saat `data-glass=true` (bg surface-glass !important + blur 18px saturate 140%). Tapi header/nav tetap punya `backdrop-blur-md` (12px) selalu.
5. `--radius-pill: 999px` dan `--blur-val: 0px` didefinisikan tapi tidak dipakai di mana pun.
6. Frame desktop (≥768px, bukan UI aplikasi): device 412×min(868, 100vh-86), radius 38, border 7px #12141b; status bar simulasi px-6 pt-2.5 pb-1 text-11 medium, notch 64×16 radius full #090b10 border #1d222f. Di HP frame = layar penuh.

## 1. Token warna

### Tema (dark bawaan / light)
| Token | Dark | Light |
|---|---|---|
| --outer-bg / --bg | #000000 / #000000 | #e7eaf0 / #f5f7fa |
| --nav-bg | rgba(7,8,12,.92) | rgba(255,255,255,.94) |
| --surface / -2 / -3 | #0b0d12 / #12151d / #1b202c | #ffffff / #f0f3f7 / #e3e8f0 |
| --surface-glass | rgba(12,14,20,.72) | rgba(255,255,255,.78) |
| --border / --border-strong | #1e2330 / #2d3547 | #e2e7ef / #cbd3e0 |
| --text / -secondary / -muted | #f3f5f8 / #9aa3b2 / #667085 | #0f172a / #475569 / #64748b |
| --term-bg / --term-text | #030406 / #e6ebf2 | #0a0d12 / #e5eaf1 |
| --shadow-card | 0 1px 0 rgba(255,255,255,.04) inset | 0 1px 3px rgba(15,23,42,.05) |
| --shadow-sheet | 0 -10px 36px rgba(0,0,0,.78) | 0 -8px 28px rgba(15,23,42,.14) |
| --status-ok / bg | #34d399 / rgba(52,211,153,.14) | #059669 / rgba(5,150,105,.11) |
| --status-warn / bg | #f59e0b / rgba(245,158,11,.14) | #b45309 / rgba(180,83,9,.11) |
| --status-err / bg | #f87171 / rgba(248,113,113,.14) | #dc2626 / rgba(220,38,38,.10) |
| --status-info / bg | #60a5fa / rgba(96,165,250,.15) | #2563eb / rgba(37,99,235,.11) |

Latar aplikasi `.amoled-ambient`: bg + 4 radial-gradient sudut (glow-1 di 0% 0% stop 38%, glow-2 di 100% 4% stop 34%, glow-3 di 100% 96% stop 40%, glow-2 di 0% 98% stop 32%), tengah tetap hitam.

### Aksen (accent / hover / soft / accent-text / ink)
| Aksen | Dark | Light |
|---|---|---|
| blue (bawaan) | #3b82f6 / #60a5fa / rgba(59,130,246,.16) / #fff / #60a5fa | #2563eb / #1d4ed8 / rgba(37,99,235,.10) / #fff / #1d4ed8 |
| indigo | #6366f1 / #818cf8 / rgba(99,102,241,.18) / #fff / #818cf8 | #4f46e5 / #4338ca / rgba(79,70,229,.10) / #fff / #4338ca |
| emerald | #10b981 / #34d399 / rgba(16,185,129,.15) / #04150e / #34d399 | #059669 / #047857 / rgba(5,150,105,.10) / #fff / #047857 |
| mono | #f3f4f6 / #ffffff / rgba(243,244,246,.12) / #09090b / #f3f4f6 | #18181b / #09090b / rgba(24,24,27,.09) / #fff / #18181b |

Glow dark blue: rgba(59,130,246,.16) / rgba(99,102,241,.11) / rgba(14,165,233,.10); light blue .08/.05/.05. Pola sama per aksen (indigo dark .17/.10/.10, emerald dark .14/.09/.09, mono dark .11/.08/.06; light indigo .08/.05/.04, emerald .07/.05/.04, mono .06/.04/.04).

### Warna hardcoded (di luar token)
| Konteks | Nilai |
|---|---|
| Teks terminal per baris | out #e1e7ef, cmd var(--accent-ink), muted #7b8494, ok #34d399, warn #f59e0b, err #f87171 |
| Preview/log mono | teks #dbe3ee, sub #7b8494, input #e6ebf2, placeholder #667085 |
| Dot jendela detail | #f87171 / #f59e0b / #34d399, opacity .75, 10px |
| Dot aksen picker | blue #3b82f6, indigo #6366f1, emerald #10b981, mono #e5e7eb; border black/20 |
| Backdrop sheet | black/70 + blur 2px |

## 2. Komponen global

| Elemen | Ukuran & tipografi | Padding/gap/radius | Warna |
|---|---|---|---|
| .card-surface | — | radius **18** (--radius-card), border 1, shadow-card | bg surface |
| Chip status/compat/queue | 10px/500, ikon dot 6px | px-2 py-0.5, radius full, gap-1, h≈16–18 | chip-ok/warn/err/info/neutral (neutral: bg surface-2, teks secondary, border) |
| Chip netral meta (UI/arch/ukuran) | 10px/500 atau mono | px-2 py-0.5 radius full | chip-neutral |
| Judul section | 12px/600 uppercase tracking-wider (.05em), lh 16 | px-0.5 (2), baris header section space bawah 8–10 | text-secondary; aksi kanan 12px/500 accent |
| Tombol primer kecil | 11–12px/600 | px-2.5–3 py-1.5, radius 8–12, gap 4–6, h≈28–30 | bg accent, teks accent-text, hover accent-hover |
| Tombol soft | 10.5–11px/600 | px-2.5 py-1–1.5 radius 8 | bg accent-soft, teks accent-ink |
| Tombol sekunder | 11–12px/500 | px-2.5 py-1.5 radius 8–12, border | bg surface-2, teks main/sec, hover border-strong |
| Tombol CTA lebar | 12px/600 lh 16 | py-2–3, radius 12–16, h≈34–42 | bg accent / accent-soft / surface-2+border; disabled opacity .5–.6 |
| Tombol ikon | ikon 16–20 | 32×32 radius 8 / 36×36 radius 12 / 40×40 radius 16, border | bg surface(-2), teks sec→main |
| Avatar/inisial tools | mono 12px/700 (detail 20px/700) | 40×40 radius 12 (detail 64×64 radius 16), border | bg accent-soft, teks accent-ink |
| Progress bar | — | h-1.5 (6) queue/home, h-2 (8) wizard, radius full | track surface-3; isi accent / ok / warn / err |
| .extra-key | JetBrains Mono 11px/600 | min-w 42, **h 34**, px-2.5, radius **9**, border; :active scale .94 | bg surface-2 teks main; .locked bg accent-soft border accent teks ink |
| Switch | — | track **46×26** radius full border-strong; thumb **20×20** putih, top/left 2, shadow 0 1px 3px rgba(0,0,0,.35); on: translateX 20 | off bg surface-3; on bg+border accent |
| Snackbar | 12px/400 lh 16, aksi 12px/600 accent | absolute bottom 78, left/right 12, px-3.5 py-2.5, radius 12, gap-3, shadow-2xl, z-50, auto-hide 3600ms | bg surface-3 border-strong |
| Bulk bar | 12px/600; tombol 11px/600 | absolute bottom 72 left/right 12, card-surface p-3, gap-2, shadow-2xl, z-30; cancel 32×32 radius 8 | Copot teks status-err; Pasang bg accent |
| Sheet/dialog | judul 16px/600 lh 24; isi 12px lh relaxed | backdrop black/70 blur2 items-end z-60; panel w-full max-w 440, bg surface, border-t border-strong, radius-t **24**, p-4 pb-6, space-y-4, max-h 82%, shadow-2xl; handle 40×4 radius full surface-3 -mt-1; tombol py-2.5 radius 12 12px, gap-2, h≈38 | danger: chip-err; primer bg accent; batal surface-2+border |
| Konten layar scroll | — | px-4 (16) semua layar; Home/Files/Settings pt-4 pb-6; Store body py-3.5 pb-6 (multiselect pb-28=112) | transparan di atas amoled-ambient |

### Bottom nav (bar penuh, lihat peringatan 1)
| Bagian | Nilai |
|---|---|
| Container | border-t, bg nav-bg, backdrop-blur 12, px-1.5 (6) pt-1.5 (6) pb max(10, safe-area), z-20 |
| Grid | 5 kolom, gap-0.5 (2) |
| Item | flex-col center gap-1 (4), py-1.5 px-1, radius 16, tap-scale; total item h≈50.5, nav total ≈67.5+safe-area |
| Indikator aktif | pill **40×24** radius full bg accent-soft; ikon 20px di dalamnya |
| Label | **10.5px** leading-none; aktif 600 teks accent-ink; nonaktif 500 teks muted (hover main) |
| Badge (di Toko) | absolute -top-1 -right-0.5, min-w 16 h-16 px-1, radius full, 9px/700; chip-info bila antrean aktif, chip-warn bila hanya update |

## 3. Home (Beranda)
Container px-4 pt-4 pb-6 space-y-5 (20), anim-fade-up.

| Elemen | Nilai |
|---|---|
| Header | gap-3; logo 40×40 radius 16 bg accent-soft border, 14px/700; eyebrow 11px/500 uppercase tracking-wide leading-none muted ("Cantarella · Rootless"); judul 18px/600 tracking-tight leading-none mt-1; bell 40×40 radius 16 bg surface border, ikon 20, dot unread 8px accent di top/right 10 |
| Search pill | w-full gap-2.5 px-4 py-3 radius full border bg surface, hover border-strong; ikon 16; placeholder 13px muted; badge jumlah mono 10px px-2 py-0.5 radius full surface-2 border; h≈46 |
| Kartu status proot | card p-4 space-y-3.5 (14); chip status 11px/500 px-2.5 py-1 gap-1.5 + dot pulse 6px; meta mono 11px muted; judul 15px/600 leading-snug; deskripsi 12px sec mt-1 leading-relaxed; ring storage 62×62, SVG viewBox 60, r=24, stroke 5, track surface-3, isi accent round cap; persen 12px/700 tabular |
| Bar storage | pt-3 border-t space-y-1.5; bar h-1.5 radius full surface-3, segmen accent/ok/warn; legend mono 11px muted, angka main 600 |
| Tile statistik ×3 | grid-3 gap-2.5; kartu px-3 py-3 flex-col; label 11px/500 sec; angka 24px/700 tabular leading-none mt-1 (update>0 warna warn); sub 10px muted mt-1.5 |
| Aksi cepat | 1 kartu p-2 grid-4 gap-1; item py-2.5 px-1 radius 12 gap-1.5, hover surface-2; ikon box 40×40 radius 12 accent-soft, ikon 20 (store/refresh/terminal/layers16); dot 10px border 2 surface di -top/-right 2; label 11px/500 leading-none |
| Grid kategori 4×2 | space-y-2.5; grid-4 gap-2; kartu py-3 px-1 gap-1.5; ikon box 32×32 radius 12 surface-2 border, ikon 16 sec; nama 11px/500 leading-tight center px-1; jumlah mono 10px muted leading-none |
| Daftar sesi | kartu divide-y overflow-hidden; baris px-3.5 py-3 gap-3 hover surface-2; ikon box 36×36 radius 12 surface-2 border; nama 13px/600; badge APT mono 9px/600 px-1.5 py-0.5 radius 4 accent-soft; baris terakhir mono 11px muted mt-0.5; chip status 10px/500 + dot 6 (ok/muted) |

## 4. Store (Toko Tools)
Header sticky top-0 z-10 bg-nav blur12 border-b px-4 pt-3.5 pb-2.5 space-y-2.5 (total ≈124). Body px-4 py-3.5.

| Elemen | Nilai |
|---|---|
| Judul header | 18px/600 tracking-tight leading-none; sub 11px muted mt-1; tombol Pilih/Log px-2.5 py-1.5 radius 12 border 12px/500 gap-1.5 ikon 16 (label hidden <sm); aktif multiselect bg accent |
| Search | flex gap-2; field flex-1 gap-2 px-3.5 py-2.5 radius full border bg surface, focus-within border-strong; ikon 16 sec; input 14px/20 main, placeholder muted; clear ikon 16; h≈42 |
| Tombol filter | h-10 (40) px-3 radius full border gap-1.5 12px/500 ikon 16; aktif border-strong bg accent-soft + dot 6 accent. Catatan: 40 vs field 42, tidak sejajar persis |
| Tab 5 (Jelajah/Kategori/Terpasang/Update n/Antrean n) | grid-5 gap-0.5 bg surface-2 p-1 radius 12 border; item py-1.5 px-0.5 radius 8 **10px**/500 truncate; aktif bg surface teks main shadow-sm border 600; dot 6px di top/right 4 (info=antrean, err=gagal) |
| Kartu tools list | card px-3 py-2.5 gap-3; checkbox multiselect 20×20 radius 6 (terpilih bg accent, check 14 stroke3; kosong surface-2 border-strong); inisial 40×40; nama 13px/600 gap-1.5; badge UI mono 9.5px px-1.5 py-0.2(invalid) radius 4 surface-2 border muted; meta 11px sec mt-0.5 (kategori · ukuran · pkg mono); chip status kanan; terpilih ring-2 accent + bg surface-2 |
| Kartu tools compact (rail) | w-154 shrink-0 card p-3 flex-col gap-2; baris atas inisial 40 + UI mono 10px muted; nama 13px/600; meta 11px sec mt-0.5; chip mt-auto pt-1 |
| Rail horizontal | flex gap-2.5 overflow-x no-scrollbar pb-1 -mx-4 px-4 |
| Section explore | space-y-5; tiap section space-y-2; daftar vertikal space-y-2 |
| Hasil search | space-y-3; hitungan 12px sec px-0.5; reset 12px/500 accent; kosong card p-6 center 12px sec |
| Chip kategori (tab Kategori) | flex gap-1.5 overflow-x -mx-4 px-4 pb-0.5; chip px-3 py-1.5 radius full 12px border; aktif bg accent 600; nonaktif bg surface border sec |
| Kartu kategori aktif | card p-3.5 space-y-2.5; nama 14px/600; meta mono 11px muted mt-0.5; chip ukuran mono 10px; CTA pasang semua w-full py-2 px-3 radius 12 bg accent 12px/600 gap-1.5 ikon 16, kosong opacity .6 |
| Chip subkategori | px-2.5 py-1 radius 8 surface-2 border 11px sec |
| Header subkategori | space antar sub 16 (space-y-4), section space-y-2; nama 12px/600; meta 10.5px muted; tombol Pasang (n) px-2.5 py-1 radius 8 accent-soft 10.5px/600; chip Lengkap chip-ok 10.5px/500 px-2 py-0.5 radius full |
| Tab Terpasang | ringkasan card p-3.5 gap-3: label 12px sec, total 18px/700 tabular mt-0.5, chip-ok px-2.5 py-1 12px/500; daftar space-y-2; kosong card p-6 12px |
| Tab Update | header card p-3.5: judul 14px/600, sub 11px sec mt-0.5, tombol Update semua px-3 py-2 radius 12 bg accent 12px/600; baris card p-3 gap-3: inisial 40, nama 13px/600, versi mono 11px sec mt-0.5 (versi baru warn), tombol Perbarui px-3 py-1.5 radius 8 accent-soft 11px/600 |
| Tab Antrean | space-y-3.5; kartu header p-3.5 space-y-3: judul 14px/600, sub 11px sec, tombol Log APT px-2.5 py-1.5 radius 8 accent-soft 11px/600; ringkasan grid-3 gap-2: sel radius 12 surface-2 border px-2.5 py-2 center, angka 16px/700 tabular leading-none (gagal>0 err), label 10px sec mt-1; tombol apt update/bersihkan flex-1 py-2 px-3 radius 12 surface-2 border(-strong) 12px/500 gap-1.5 |
| Kartu antrean | card p-3.5 space-y-2.5; nama 13px/600; aksi mono 10px muted; pkg·ukuran mono 11px muted mt-0.5; chip status; progress h-1.5; meta mono 10px muted (persen/status); tombol aksi px-2.5 py-1.5 radius 8 11px gap-1 ikon 14 (Jeda/Batal surface-2 border; Lanjut/Coba lagi accent-soft 600); baris aksi gap-1.5 pt-0.5 rata kanan; kosong card p-6 space-y-2 judul 14px/500 isi 12px sec |

## 5. Detail tools (overlay layar penuh z-40, anim-page-in)
| Elemen | Nilai |
|---|---|
| Header | px-3 py-3 bg-nav blur12 border-b gap-2; back 36×36 radius 12 surface-2 border ikon 20; kategori 12px/500 sec; tombol salin pkg px-2.5 py-1.5 radius 12 surface-2 border mono 11px sec gap-1 |
| Scroll | flex-1 overflow-y pb-24 (96) |
| Preview terminal | mx-4 mt-3.5 radius 16 border bg term-bg p-4; dot 10px ×3 gap-1.5 mb-2.5; label mono 10px muted ml-2; perintah mono 11px leading-relaxed #dbe3ee, $ accent-ink; sub mono 10px #7b8494 mt-1 |
| Identitas | px-4 pt-4 gap-3.5; inisial 64×64 radius 16 accent-soft border mono 20px/700; nama 20px/700 leading-tight; kategori·sub 12px sec mt-0.5; chip UI/arch/compat mt-2 gap-1.5 flex-wrap |
| Grid info 2×2 | px-4 mt-4 grid-2 gap-2; sel card p-3; label 10px uppercase tracking-wider muted; nilai 14px/600 mt-0.5 (versi mono; kompatibilitas berwarna ok/warn/err) |
| Kotak info rootless | mx-4 mt-3 p-3 radius 12 border surface-2, 12px sec leading-relaxed, strong main |
| Tab Tentang/Perintah/Dependensi | px-4 mt-4; grid-3 gap-1 surface-2 p-1 radius 12 border; item py-1.5 radius 8 12px/500, aktif bg surface border 600 (tanpa shadow-sm, beda dari tab Store); konten mt-3.5 space-y-3 |
| Tentang | deskripsi 13px sec leading-relaxed; kartu fakta p-3.5 space-y-2 12px: label muted, nilai mono main (perintah accent-ink) |
| Perintah (accordion) | space-y-2; kartu overflow-hidden; header px-3.5 py-3 12px/600 gap-2, chevron 16 rotate-180 saat buka; isi px-3.5 pb-3.5 pt-2.5 border-t space-y-2; pre p-2.5 radius 12 bg term mono 11px #e6ebf2 overflow-x; tombol salin px-2.5 py-1.5 radius 8 surface-2 border 11px/500 gap-1.5 |
| Dependensi | kartu divide-y; baris px-3.5 py-2.5 12px mono main; chip arm64 chip-ok 10px px-2 py-0.5 radius full |
| Tools terkait | px-4 mt-5 space-y-2; rail compact sama seperti Store |
| Footer aksi | bg-nav blur12 border-t px-4 py-3 gap-2.5, pb max(12, safe-area); tombol flex-1 py-3 px-4 radius 16 12px/600 h≈42: Pasang bg accent gap-2 ikon 16; Buka di Terminal bg accent + Copot surface-2 border teks err; antre: accent-soft space-between |

## 6. Sessions / terminal
Kolom penuh: header + log flex-1 + chip saran + form input + extra keys (sesi biasa) atau footer installer. Tanpa padding bawah layar (nav tetap di bawahnya).

| Elemen | Nilai |
|---|---|
| Header | bg-nav blur12 border-b px-3 pt-3 pb-2 space-y-2; baris judul px-1 gap-2: judul 16px/600; chip Aktif chip-ok 10px/500 + dot pulse 6; tombol kanan gap-1.5: Antrean (installer) h-8 px-2.5 radius 8 surface-2 border 12px/500 gap-1.5; rename/snippets 32×32 radius 8 surface-2 border ikon 16; Baru h-8 px-2.5 radius 8 bg accent 12px/600 gap-1 ikon plus 16 |
| Tab sesi | flex gap-1.5 overflow-x no-scrollbar pb-0.5; pill radius 12 border: aktif surface-2 border-strong main, nonaktif surface border sec; tombol nama px-3 py-1.5 12px/500 gap-1.5 + dot 6 (info antrean/ok jalan/muted jeda); tutup pr-2 pl-0.5 py-1.5 ikon x 16 muted (installer tanpa tutup) |
| Log terminal | flex-1 overflow-y bg term-bg **p-3.5**, .terminal-output: font var(--term-font) bawaan JetBrains Mono, size var(--term-size) bawaan **12px** (slider 10–16), line-height **1.55**, warna term-text; space-y-1.5 antar baris; warna per tipe lihat §1 |
| Chip saran perintah | bg surface border-t px-3 py-2 gap-1.5 overflow-x; chip px-2.5 py-1 radius full surface-2 border mono 11px sec |
| Form prompt | bg term-bg border-t px-3 py-2 gap-2; prompt mono 12px accent-ink ($, ^ saat CTRL terkunci, M- saat ALT); input flex-1 transparan mono 12px #e6ebf2 placeholder #667085; tombol Kirim px-3 py-1.5 radius 8 bg accent 11px/600 |
| Extra keys bar | bg surface border-t px-2.5 py-2 gap-1.5 overflow-x; tombol .extra-key (42×34 min, radius 9, JetBrains 11px/600): ESC TAB CTRL ALT ← ↑ ↓ → - / \| |
| Footer installer | bg surface border-t px-3.5 py-2.5 gap-2 11px sec; kiri mono truncate; kanan gap-3: apt update 500 sec, Kelola Antrean 600 accent |

## 7. Files (Berkas)
px-4 pt-4 pb-6 space-y-4.

| Elemen | Nilai |
|---|---|
| Header | judul 18px/600 tracking-tight leading-none; sub mono 11px muted mt-1; refresh 36×36 radius 12 border bg surface ikon 16 |
| Chip filter (Semua/Hasil Scan/Laporan/Wordlist) | flex gap-1.5 overflow-x; px-3 py-1.5 radius full 12px/500 border; aktif bg accent 600; nonaktif bg surface border sec (tanpa hover) |
| Daftar | card divide-y overflow-hidden; baris px-3.5 py-3 gap-3; ikon box 36×36 radius 12 surface-2 border ikon 16; nama 13px/600; meta 11px muted mt-0.5; hapus 32×32 radius 8 hover surface-2 ikon 16 muted; kosong p-6 center 12px sec |

## 8. Settings (Pengaturan)
px-4 pt-4 pb-6 space-y-5. Section space-y-2, judul section 12px/600 uppercase tracking-wider sec px-0.5, kartu divide-y.

| Elemen | Nilai |
|---|---|
| Header | judul 18px/600 tracking-tight leading-none; sub 11px muted mt-1 |
| Baris switch (Mode terang, Glassmorphism) | p-3.5 gap-3 space-between; judul 14px/500; deskripsi 11px sec; switch 46×26 (lihat §2) |
| Aksen | p-3.5 space-y-2.5; judul 14px/500, sub 11px sec; grid-4 gap-1.5; opsi py-2 px-1 radius 12 border 11px/500 flex-col gap-1.5; dot 16px radius full border black/20; terpilih border-strong surface-2 main, lain border surface sec |
| Font terminal | p-3.5 space-y-2; label 14px/500; select w-full px-3 py-2 radius 12 surface-2 border 12px main |
| Ukuran font | p-3.5 space-y-2; label 14px/500; nilai mono 12px/600 accent; range w-full accent-color var(--accent), 10–16 step 1; preview p-2.5 radius 12 bg term .terminal-output #dbe3ee |
| Storage | p-3.5 space-y-1.5; baris 12px: label sec, nilai mono main; total pt-1 border-t 600, nilai mono accent |
| Baris aksi (cache/apt update/wizard) | w-full p-3.5 space-between hover surface-2; label 14px/500; kanan 12px accent/500 (apt clean), mono sec (apt update), chevron 16 sec |
| Tentang | card p-3.5 space-y-2 12px sec leading-relaxed, strong main |

## 9. Wizard instalasi awal (overlay z-50)
| Elemen | Nilai |
|---|---|
| Container | flex-1 overflow-y p-5 flex-col space-between gap-5; blok atas space-y-4 |
| Header | logo 44×44 radius 16 accent-soft border 16px/700; tombol Tutup px-2.5 py-1.5 radius 8 surface-2 border 12px/500 sec |
| Judul | 20px/700 leading-snug; deskripsi 12px sec mt-1 leading-relaxed |
| Kartu progres | card p-4 space-y-2.5; baris 12px: status 600 main, persen mono 600 accent; bar h-2 radius full surface-3, isi accent (paused warn, done ok); catatan paused 11px warn |
| Daftar tahap (5) | card divide-y; baris px-3.5 py-2.5 gap-3 12px; lingkaran nomor 20×20 radius full 10px/700: selesai chip-ok ✓, aktif accent-soft, menunggu surface-2 muted border; label: selesai 500 main, aktif 600 main, menunggu muted |
| Toggle log | w-full py-2 px-3 radius 12 surface-2 border 12px/500 sec space-between, chevron 16 rotate-180; pre p-3 radius 12 bg term border mono 10.5px leading-relaxed #dbe3ee max-h-36 (144) overflow-y |
| CTA bawah | space-y-2 pt-2; tombol w-full py-3 radius 16 12px/600 h≈42: simulasi putus surface-2 border main; Lanjutkan/Masuk bg accent |

## 10. Sheet/dialog spesifik (di atas pola §2)
| Sheet | Nilai khas |
|---|---|
| Konfirmasi | space-y-1.5 judul 16/600 + desc 12 sec relaxed; tombol gap-2 py-2.5 radius 12 (Batal surface-2 border 500; OK 600 accent / chip-err bila danger) |
| Notifikasi | header judul 16/600 + tutup 32×32 radius 8 surface-2; daftar space-y-2 overflow-y; kartu p-3 radius 12 surface-2 border space-y-1: judul 12/600, waktu 10 muted, desc 11 sec |
| Filter katalog | judul 16/600 + Reset 12/500 accent; grup space-y-3.5 12px, label 500 sec space-y-1.5; opsi grid-3 (status/UI) / grid-4 (compat) gap-1.5, py-2 radius 12 border; terpilih accent-soft border-strong 600, lain surface-2 border sec; Terapkan w-full py-2.5 radius 12 bg accent 12/600 |
| Rename sesi | judul 16/600; input px-3.5 py-2.5 radius 12 surface-2 border 14px; tombol seperti konfirmasi |
| Snippets | seperti notifikasi; kartu p-3: label 12/600, perintah mono 11 accent mt-0.5 truncate |
| Preview file | judul 14/600 truncate, meta 11 muted, tutup 32×32; pre p-3 radius 12 bg term border mono 11 leading-relaxed #dbe3ee max-h-56 (224); tombol Salin isi (surface-2 border gap-1.5 ikon 16) / Buka di Terminal (accent) py-2.5 radius 12 |
