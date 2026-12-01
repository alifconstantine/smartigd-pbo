# SmartIGD — Smart Hospital Emergency Queue System

Aplikasi Android native berbahasa **Java** untuk manajemen antrean Instalasi Gawat Darurat (IGD) berbasis prioritas klinis, alokasi sumber daya atomik, dan sinkronisasi realtime menggunakan **Firebase Authentication** serta **Cloud Firestore**.

Dikembangkan untuk **Ujian Akhir Semester (UAS) Pemrograman Berorientasi Objek (PBO)**, Program Studi Informatika, Universitas Siliwangi (Semester Ganjil 2026/2027, Kelas C, Dosen Pengampu: **Rohmat Gunawan, M.T.**) — **Tema D18: Smart Hospital Emergency Queue System**.

- **Video Demonstrasi:** https://youtu.be/3NYcX7LpU8k
- **Unduh APK (Release):** [Releases `v1.0.0`](https://github.com/alifconstantine/smartigd-pbo/releases)

---

## Fitur Utama

- **Antrean Prioritas & Anti-Starvation Aging:** Menggunakan `PriorityQueue<TiketAntrean>` dengan bobot klinis **MERAH (Resusitasi) > KUNING (Mendesak) > HIJAU (Observasi)**, *tie-breaker* FIFO pada skor yang sama, serta mekanisme *aging* terkontrol agar pasien non-kritis tidak mengalami *starvation* tanpa pernah menyalip pasien MERAH.
- **Rekomendasi Triase Otomatis:** Menghitung rekomendasi warna triase dari 6 parameter tanda vital (detak jantung, SpO2, tekanan sistolik/diastolik, suhu tubuh, dan tingkat kesadaran AVPU) dengan opsi *override* oleh petugas medis.
- **Alokasi Atomik Sumber Daya:** Mengunci Dokter (berdasarkan skor kecocokan spesialisasi), Ruang Pemeriksaan yang kompatibel (`RuangResusitasi`, `RuangTindakan`, `RuangObservasi`), dan Fasilitas Medis wajib secara atomik. Jika salah satu tidak tersedia, transaksi dibatalkan tanpa *partial lock*.
- **4 Peran Pengguna:**
  - **Admin / Koordinator IGD:** Pantau okupansi realtime, kelola ruang pemeriksaan (termasuk konfirmasi sterilisasi), kelola alat medis, atur status aktif staf, dan jalankan simulasi lonjakan pasien (1–50 pasien).
  - **Petugas Triase:** Registrasi pasien baru, cetak nomor tiket atomik (`IGD-XXX`) + PIN verifikasi 4 digit, pantau antrean prioritas, lakukan eskalasi prioritas, dan picu alokasi otomatis.
  - **Dokter IGD:** Atur status jaga (`Tersedia`/`Istirahat`), lihat detail pasien aktif, catat diagnosis & tindakan, selesaikan penanganan (membebaskan dokter & alat otomatis), dan lihat riwayat pasien.
  - **Pasien / Keluarga (Guest):** Pantau status tiket, posisi antrean, estimasi waktu tunggu, serta nama dokter dan ruang tanpa login menggunakan nomor tiket + PIN 4 digit.
- **Keamanan & Privasi Data:** Aturan `firestore.rules` memisahkan data medis sensitif (`patients`, `tickets`) dari proyeksi publik non-sensitif (`public_ticket_status/{nomorTiket}`) dengan inisial nama tersamarkan dan larangan *list* publik.

---

## Penerapan Konsep PBO (Pure Java Core)

Seluruh logika domain pada package `model`, `exception`, `service`, dan `repository.memory` dipisahkan dari dependensi `android.*` maupun `com.google.firebase.*` sehingga dapat diuji deterministik di JVM standar.

- **Encapsulation:** Seluruh atribut domain `private` dengan validasi di constructor/setter dan *defensive copy* untuk koleksi; pemetaan Firestore menggunakan `FirestoreMappers` + Factory tanpa membuka *public no-arg constructor*.
- **Abstraction:** `abstract class User`, `abstract class RuangPemeriksaan`, serta interface `Prioritizable`, `Allocatable`, dan `Repository<T, ID>`.
- **Inheritance & Polymorphism:**
  - `User` → `AdminIGD`, `PetugasTriase`, `Dokter`
  - `RuangPemeriksaan` → `RuangResusitasi`, `RuangTindakan`, `RuangObservasi`
  - `IgdException` → `InvalidTriageException`, `ResourceNotAvailableException`, `QueueEmptyException`, `DuplicateResourceException`, `UnauthorizedActionException`
  - *Method overriding* pada `User`, `RuangPemeriksaan`, dan `Allocatable`, serta *method overloading* pada `ResourceAllocationService.alokasikanPasienBerikutnya(...)`.
- **Relasi & Collections:** Composition (`TiketAntrean` ↔ `TandaVital`, `RiwayatEskalasi`, `CatatanTindakan`), Aggregation (`AlokasiPenanganan` ↔ `Dokter`, `RuangPemeriksaan`, `FasilitasPelayanan`), Association (`TiketAntrean` ↔ `Pasien`, `PetugasTriase`), serta `PriorityQueue`, `HashMap`, dan `ArrayList`.

---

## Teknologi

- **Bahasa & Platform:** Java 17, Android Native (Views XML, `minSdk 24`, `compileSdk 36`)
- **UI:** Material Components for Android (Material 3, Light & Dark Mode)
- **Backend:** Firebase Authentication (Email/Password) & Cloud Firestore (`firestore.rules`, `firestore.indexes.json`)
- **Pengujian:** JUnit 4 (18 skenario unit test)

---

## Struktur Proyek

```text
app/src/main/java/id/ac/unsil/pbo/smartigd/
├── model/          # Entitas domain, enum, contract (Prioritizable, Allocatable), user/, room/
├── exception/      # Hierarki IgdException (6 custom exceptions)
├── service/        # EmergencyQueueManager, TriageScoringEngine, ResourceAllocationService, simulasi
├── repository/     # Interface Repository<T, ID>, memory/ (JUnit), firebase/ (FirestoreMappers & Repo)
├── viewmodel/      # AuthViewModel, TriaseViewModel, DokterViewModel, AdminViewModel, GuestTicketViewModel
└── ui/             # 6 Activity Material 3 + komponen FloatingPillNavBar
app/src/test/       # 18 skenario JUnit pure JVM
firestore.rules     # Firestore Security Rules (RBAC & privasi Guest)
```

---

## Menjalankan Pengujian & Build

### 1. Jalankan Unit Test (18/18 Skenario JUnit)
```bash
./gradlew testDebugUnitTest
```

### 2. Build APK Debug
```bash
./gradlew assembleDebug
```
Hasil APK berada di `app/build/outputs/apk/debug/app-debug.apk`.

---

## Tim Pengembang (Kelas C)

| No | Nama Lengkap | NPM |
| :-: | :--- | :--- |
| 1 | Alif Farhanul Hakim | `257006111089` |
| 2 | Acep Hermawan | `257006111082` |
| 3 | Bimbim Dany Saputra | `257006111077` |
