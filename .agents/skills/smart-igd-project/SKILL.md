---
name: smart-igd-project
description: >-
  Living knowledge base, architecture reference, OOP contract checklist, Firestore schema,
  and development runbook for the Smart Hospital Emergency Queue System (UAS PBO D18,
  Android Native Java + Material 3 + Firebase). Read this skill at the start of implementation,
  refactoring, testing, or report-writing tasks in this repository, and update it whenever
  project structure, domain models, Firestore schema, or status changes.
---

# Smart Hospital Emergency Queue System — Project Skill (Living Knowledge)

> **Instruksi Pemeliharaan:** File ini adalah *single source of truth* teknis yang **wajib diperbarui** setiap kali ada perubahan signifikan pada struktur package, kelas domain, skema Firestore, konfigurasi aplikasi, atau status milestone.

## 1. Identitas & Status Project
- **Tema UAS:** D18 — Smart Hospital Emergency Queue System (`Soal UAS PBO (2026).pdf`)
- **Nama Aplikasi:** `SmartIGD`
- **Package Name:** `id.ac.unsil.pbo.smartigd`
- **Firebase Project:** `pbo-project` (Project ID: `pbo-project-5c905`, App ID: `1:310319980234:android:8a48705130f68a58a55e33`, Spark Plan)
- **Status `google-services.json`:** Terpasang di `app/google-services.json` (plugin `com.google.gms.google-services` aktif otomatis)
- **Fase Saat Ini:** **SELURUH FASE (1–5) SELESAI 100%** — Aplikasi SmartIGD (Android Native Java + Material 3 Cal.com + Live Firebase `pbo-project-5c905`), 18/18 JUnit Tests PASS, 8 Diagram UML HD, `01_Laporan_Project.pdf` (BAB I–VI, no AI slop, logo UNSIL, 10 screenshot asli), `02_Slide_Presentasi.pptx` (13 slide), dan `03_Link_Video.txt` siap dikumpulkan sebelum 06 Desember 2026 pukul 23:50.

## 2. Peta Arsitektur Layer
```text
model/          -> Pure Java domain (enums, contract, user, room, entity, value object)
exception/      -> Pure Java custom exception hierarchy (base: IgdException)
service/        -> Pure Java business logic (triase, PriorityQueue + aging, alokasi atomik, estimasi, simulasi)
repository/     -> Repository<T,ID>, AuthRepository, IgdDataRepository + implementasi memory/ & firebase/
viewmodel/      -> Android ViewModel + LiveData (UI-agnostic bridge)
ui/             -> Android Views XML + Material Components 3 (mengacu penuh ke DESIGN.md)
test/           -> Pure JVM JUnit tests (minimal 10+ skenario sesuai ketentuan UAS)
```

## 3. Kontrak Pilar OOP (Jangan Dilanggar!)
- **Abstraction:** `User` (abstract), `RuangPemeriksaan` (abstract), `Prioritizable`, `Allocatable`, `Repository<T, ID>`.
- **Inheritance:**
  - `User` → `AdminIGD`, `PetugasTriase`, `Dokter` (juga `implements Allocatable`)
  - `RuangPemeriksaan` (juga `implements Allocatable`) → `RuangResusitasi`, `RuangTindakan`, `RuangObservasi`
  - `IgdException` → `InvalidTriageException`, `ResourceNotAvailableException`, `QueueEmptyException`, `DuplicateResourceException`, `UnauthorizedActionException`
- **Polymorphism:**
  - `UserFactory` & `RuangFactory` (polimorfik dari discriminator Firestore)
  - Overriding: `getRole()`, `getHakAkses()`, `getDashboardSummary()`, `isCocokUntuk()`, `getEstimasiDurasiDasarMenit()`, `alokasikan()`, `bebaskan()`
  - Overloading: `alokasikanOtomatis()` vs `alokasikanManual(...)`, `hitungSkorPrioritas()` vs `hitungSkorPrioritas(long)`
- **Relasi Kelas:**
  - **Composition:** `TiketAntrean *-- TandaVital`, `TiketAntrean *-- CatatanTindakan`, `TiketAntrean *-- RiwayatEskalasi`
  - **Aggregation:** `AlokasiPenanganan o-- Dokter`, `o-- RuangPemeriksaan`, `o-- List<FasilitasPelayanan>`
  - **Association:** `TiketAntrean --> Pasien`, `PetugasTriase --> TiketAntrean`
- **Collections:** `PriorityQueue<TiketAntrean>`, `ArrayList<...>`, `HashMap<String, ...>`.

## 4. Aturan Bisnis Inti
1. **Skor Prioritas + Anti-Starvation Aging (`PriorityPolicy`):**
   - `MERAH`: `1000 + 15 * menitMenunggu` (tanpa cap; tidak pernah disalip non-Merah).
   - `KUNING`: `500 + min(450, 8 * menitMenunggu)` (skor maks `950`).
   - `HIJAU`: `100 + min(450, 6 * menitMenunggu)` (skor maks `550`, mencegah starvation terhadap `KUNING` baru, tetap di bawah `MERAH`).
   - Tie-breaker: `waktuKedatanganMillis` lebih awal (FIFO).
2. **Alokasi Atomik (`ResourceAllocationService`):**
   - `MERAH` → `RuangResusitasi` + `MONITOR_EKG` & `OKSIGEN` (+ alat kritis sesuai indikasi).
   - `KUNING` → `RuangTindakan` + `OKSIGEN` (bila tersedia/dibutuhkan).
   - `HIJAU` → `RuangObservasi` (fallback `RuangTindakan`).
   - Jika salah satu resource tidak tersedia, **tidak boleh ada partial lock** → lempar `ResourceNotAvailableException`.
3. **Pembebasan Resource:**
   - Penanganan selesai (`PULANG`/`RAWAT_INAP`/`DIRUJUK`) → `Dokter` & `FasilitasPelayanan` otomatis `TERSEDIA`; `RuangResusitasi`/`RuangTindakan` → `STERILISASI` (hingga disterilkan menjadi `KOSONG`), `RuangObservasi` → `KOSONG`.

## 5. Skema Koleksi Cloud Firestore
- `users/{uid}` — profil staf + discriminator `role` (`ADMIN`, `TRIASE`, `DOKTER`)
- `patients/{idPasien}` — identitas pasien
- `tickets/{idTiket}` — tiket antrean lengkap + embedded `tandaVital`, `riwayatEskalasi`, `catatanTindakan`
- `rooms/{idRuang}` — ruang pemeriksaan + discriminator `jenisRuang` (`RESUSITASI`, `TINDAKAN`, `OBSERVASI`)
- `facilities/{idFasilitas}` — inventaris & status alat medis
- `public_ticket_status/{nomorTiket}` — proyeksi publik **tanpa data medis sensitif** untuk akses Guest (Pasien/Keluarga)
- `counters/ticket_sequence` — counter atomik nomor tiket (`IGD-001`, dst.)

## 6. Checklist Prosedur Pengembangan
1. **Saat mengubah Core OOP / Service:**
   - Pastikan zero import `android.*` / `firebase.*` di `model`, `exception`, `service`, `repository.memory`.
   - Jalankan unit test JUnit (`./gradlew testDebugUnitTest`).
2. **Saat mengubah Firestore / Auth:**
   - Gunakan `FirestoreMappers` (jangan rusak enkapsulasi model).
   - Setiap update `tickets/{id}` wajib menyinkronkan proyeksi `public_ticket_status/{nomorTiket}`.
   - Delegasikan penyusunan `firestore.rules` ke subagent `firestore-rules-author`.
3. **Saat membangun / mengubah UI:**
   - Baca dan ikuti `DESIGN.md` sepenuhnya (Material 3 Android XML + palet klinis + aturan anti-slop).
   - Sambungkan UI ke `viewmodel.*` (`LiveData`), jangan menaruh logika bisnis atau query Firestore langsung di `Activity`/`Fragment`.
4. **Setelah selesai setiap milestone:**
   - Update Bagian 1 (Status) dan daftar file/fitur terbaru di file `SKILL.md` ini.

## 7. Log Kemajuan Milestone
- [x] Analisis naskah `Soal UAS PBO (2026).pdf` & penyusunan blueprint arsitektur
- [x] Instalasi `firebase/agent-skills` ke `.agents/skills/`
- [x] Pembuatan `AGENTS.md`, `DESIGN.md`, dan project skill `smart-igd-project`
- [x] Konfirmasi nama aplikasi (`IGD`), package name (`id.ac.unsil.pbo.smartigd`), dan palet warna
- [x] **Fase 1:** Scaffold project Android Native (Java + Gradle 8.14.3 + AGP 8.10.0 + Material 3 + Firebase SDK deps)
- [x] **Fase 1:** Implementasi penuh Layer Core OOP Pure Java (`model.*`, `exception.*`, `service.*`, `repository.memory.*`) — terverifikasi 0 import `android.*`/`firebase.*`
- [x] **Fase 1:** Implementasi & verifikasi **15/15 Skenario JUnit Test** (`./gradlew testDebugUnitTest` PASS)
- [x] **Fase 2:** Implementasi Layer Firebase (`FirestoreCollections`, `FirestoreMappers`, `FirebaseAuthRepository`, `FirestoreIgdDataRepository`), `firestore.rules` (via `firestore-rules-author`), `firestore.indexes.json`, `firebase.json`, `DemoDataSeeder`, `ServiceLocator` (auto-fallback lokal jika `google-services.json` belum ada), 5 `viewmodel.*` (`Auth`, `Triase`, `Dokter`, `Admin`, `GuestTicket`), dan **17/17 JUnit Tests PASS** + `assembleDebug` OK
- [x] **Fase 3:** Daftarkan Android App `SmartIGD` di `pbo-project-5c905` + unduh `app/google-services.json`, tambah Kode Verifikasi 4 digit (Opsi A), bangun Material 3 Theme (`DESIGN.md` Light & Dark) + seluruh layar UI (`WelcomeActivity`, `GuestTicketActivity`, `StaffLoginActivity`, `TriaseMainActivity`, `DokterMainActivity`, `AdminMainActivity`) + **18/18 JUnit Tests PASS** + `assembleDebug` APK siap jalankan
- [x] **Fase 4:** Hapus mode lokal & dummy, sambungkan realtime sync penuh ke `EmergencyQueueManager` & ViewModels, lengkapi CRUD Admin (+Ruang, +Alat, toggle Staf) & form Triase, deploy `firestore.rules` & `firestore.indexes.json` ke `pbo-project-5c905`, provisioning 4 akun staf live + 5 ruang & 7 alat master di Cloud Firestore
- [x] **Fase 5:** Paket luaran UAS lengkap di `UASPBO_KelasC_TemaD18_257006111089_257006111082_257006111077/` (`01_Laporan_Project.pdf`, `02_Slide_Presentasi.pptx` 13 slide, `03_Link_Video.txt`) + 8 diagram UML HD di `docs/diagrams/`
