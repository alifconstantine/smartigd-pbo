# DESIGN.md — SmartIGD (Cal.com Monochrome × Material 3 Expressive)

Dokumen ini adalah *design contract* resmi untuk seluruh antarmuka **SmartIGD** (Android Native Java + Material Components 3), menggabungkan sistem warna monokrom presisi dari **Cal.com (`getdesign add cal`)** dengan disiplin **Impeccable** dan **Material 3**.

---

## 1. Filosofi Visual
- **Monochrome Action Layer:** Seluruh struktur UI (canvas, kartu, tombol utama, navigasi) menggunakan monokrom tegas (`#FFFFFF` / `#F5F5F5` / `#111111` di Light Mode; `#101010` / `#1A1A1A` / `#FFFFFF` di Dark Mode).
- **Signal-Only Clinical Color:** Karena chrome UI 100% monokrom, **hanya status klinis triase** (`MERAH #EF4444`, `KUNING #F59E0B`, `HIJAU #10B981`, `STERILISASI #8B5CF6`) yang membawa warna kuat — langsung terbaca petugas IGD dalam sepersekian detik.
- **Zero Slop Rules (Impeccable Craft Floor):**
  - ❌ **TIDAK** ada garis strip vertikal di sisi kiri kartu (*no one-sided border bars*). Gunakan **leading triage dot + tinted pill badge** di dalam kartu.
  - ❌ **TIDAK** ada label *eyebrow/kicker* di atas heading.
  - ❌ **TIDAK** ada *nested card-in-card*, tidak ada `Spinner` / `RadioGroup` mentah, dan tidak ada pembuatan view secara prosedural di Java (semua item list pakai `RecyclerView` + XML layout).
  - ❌ **TIDAK** menggabungkan border + drop shadow berat bersamaan pada kartu biasa (kartu konten memakai fill `#F5F5F5` tanpa shadow, atau border `1dp #E5E7EB` di atas `#FFFFFF`).
  - ✅ **Floating Pill Navigation Bar:** Menu bawah berbentuk **pil melayang** (*pill-in-pill*) dengan indikator aktif yang meluncur mulus dan *bouncy* (`OvershootInterpolator`) serta transisi konten halus.
  - ✅ **Circular Brand Logo & Adaptive Icon:** Ikon aplikasi memakai Android Adaptive Icon penuh (`mipmap-anydpi-v26`) berlatar `#111111` dengan mark putih terpusat di *safe zone*, sehingga tampil **bulat sempurna** di launcher maupun di dalam aplikasi.

---

## 2. Token Warna (Cal.com Monochrome + Clinical Signals)

| Token | Light Mode | Dark Mode | Penggunaan |
| :--- | :--- | :--- | :--- |
| `color_canvas` | `#FFFFFF` | `#101010` | Latar utama layar |
| `color_surface_soft` | `#F8F9FA` | `#18181B` | Track floating pill nav & area input lembut |
| `color_surface_card` | `#F5F5F5` | `#1A1A1A` | Kartu konten tonal (tanpa drop shadow) |
| `color_surface` | `#FFFFFF` | `#1A1A1A` | Kartu outlined / BottomSheet / Modal |
| `color_hairline` | `#E5E7EB` | `#27272A` | Garis tepi 1dp & divider halus |
| `color_primary` | `#111111` | `#FFFFFF` | Tombol CTA utama, indikator pil aktif |
| `color_on_primary` | `#FFFFFF` | `#111111` | Teks & ikon di atas `color_primary` |
| `color_text_primary` | `#111111` | `#FFFFFF` | Judul, nama pasien, angka utama |
| `color_text_body` | `#374151` | `#D4D4D8` | Teks isi / keluhan |
| `color_text_secondary` | `#6B7280` | `#A1A1AA` | Metadata, subjudul, caption |
| **MERAH (Resusitasi)** | `#EF4444` / tint `#FEF2F2` / teks `#B91C1C` | `#EF4444` / tint `#3B1212` / teks `#FCA5A5` | Prioritas kritis |
| **KUNING (Gawat)** | `#F59E0B` / tint `#FFFBEB` / teks `#92400E` | `#F59E0B` / tint `#382509` / teks `#FDE68A` | Prioritas gawat |
| **HIJAU (Semi-Darurat)** | `#10B981` / tint `#ECFDF5` / teks `#065F46` | `#10B981` / tint `#0D3324` / teks `#6EE7B7` | Prioritas semi-darurat |
| **STERILISASI** | `#8B5CF6` / tint `#F5F3FF` / teks `#5B21B6` | `#A78BFA` / tint `#291A4E` / teks `#DDD6FE` | Status ruang sterilisasi |

---

## 3. Tipografi, Radius, & Motion
- **Display / Headline:** Weight `600` (SemiBold/Bold bersih) dengan `letterSpacing="-0.025"` untuk kesan presisi Cal.com.
- **Angka Klinis & Nomor Tiket:** Wajib `fontFeatureSettings="tnum"` (tabular numerals).
- **Hierarki Radius:** Input & Tombol `10dp`–`12dp`, Kartu `14dp`–`16dp`, BottomSheet `24dp`, Badge & Floating Pill Nav `999dp` (pill penuh), Logo & Avatar `50%` (lingkaran penuh).
- **Motion Terukur:**
  - Pergeseran indikator pil aktif pada `FloatingPillNavBar`: `translationX` + `width` morphing berdurasi `320ms` dengan `OvershootInterpolator(1.25f)` + micro-bounce ikon (`scale 0.88 -> 1.0`).
  - Transisi antar-halaman tab: crossfade + translasi ringan `12dp` (`200ms`, `DecelerateInterpolator`).
