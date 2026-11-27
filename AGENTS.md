# Project Rules — Smart Hospital Emergency Queue System (UAS PBO 2026)

Dokumen ini adalah aturan permanen (*always-on workspace rules*) untuk seluruh sesi pengembangan di workspace ini.

## 1. Konteks & Ketentuan Akademik
- **Mata Kuliah:** Pemrograman Berorientasi Objek (PBO), Prodi Informatika, Universitas Siliwangi (Semester Ganjil 2026/2027, Dosen: Rohmat Gunawan, M.T.).
- **Tema:** `D18. Smart Hospital Emergency Queue System` (acuan wajib: `Soal UAS PBO (2026).pdf`).
- **Stack:** Android Native (**Java**, Android Views XML + Material Components for Android / Material 3) + **Firebase** (Firebase Auth Email/Password + Cloud Firestore, Project ID: `pbo-project-5c905`).

## 2. Aturan Wajib Arsitektur & PBO
1. **Pure Java Core:** Package `model`, `exception`, `service`, dan `repository.memory` **TIDAK BOLEH** mengimpor kelas `android.*` maupun `com.google.firebase.*`. Seluruh logika domain wajib dapat diuji dengan JUnit pure JVM secara deterministik.
2. **4 Pilar OOP Eksplisit:**
   - **Encapsulation:** Semua field domain wajib `private` dengan validasi di constructor/setter dan defensive copy untuk koleksi. Jangan menambahkan public no-arg constructor atau public setter bebas hanya demi Firestore `toObject()` — gunakan `FirestoreMappers` + `UserFactory` / `RuangFactory`.
   - **Abstraction:** Pertahankan `abstract class User`, `abstract class RuangPemeriksaan`, serta interface `Prioritizable`, `Allocatable`, dan `Repository<T, ID>`.
   - **Inheritance & Polymorphism:** Pertahankan hierarki `User` (`AdminIGD`, `PetugasTriase`, `Dokter`), `RuangPemeriksaan` (`RuangResusitasi`, `RuangTindakan`, `RuangObservasi`), dan `IgdException` beserta method overriding & overloading yang jelas.
   - **Relasi & Collections:** Pertahankan relasi **Composition**, **Aggregation**, dan **Association**, serta penggunaan `PriorityQueue`, `ArrayList`, dan `HashMap`.
3. **Privasi Firebase & Security Rules:**
   - Akses Guest (Pasien/Keluarga cek tiket tanpa login) **HANYA** boleh membaca koleksi proyeksi non-sensitif `public_ticket_status/{nomorTiket}` — jangan pernah membuka akses publik ke koleksi `tickets` atau `patients`.
   - Saat membuat atau mengubah `firestore.rules`, **WAJIB** menggunakan subagent spesialis `firestore-rules-author`.

## 3. Konsistensi Desain & Dokumentasi Hidup (*Living Knowledge*)
1. **Wajib Ikuti `DESIGN.md`:** Sebelum membuat atau mengubah layout XML, tema, warna, tipografi, atau aset visual apa pun, **baca `DESIGN.md` terlebih dahulu** dan patuhi token warna, tipografi, komponen Material 3, serta aturan anti-slop yang tertulis di sana.
2. **Wajib Perbarui Project Skill:** Setiap kali selesai menambah fitur, mengubah struktur package, memperbarui skema Firestore, menambah skenario JUnit, atau mengubah keputusan arsitektur/desain, **segera perbarui `.agents/skills/smart-igd-project/SKILL.md`** (dan `DESIGN.md` jika menyangkut UI) agar konteks proyek selalu akurat di setiap sesi berikutnya.
3. **Verifikasi Sebelum Selesai:** Setiap perubahan pada core Java harus diiringi eksekusi JUnit test dan memastikan seluruh skenario lulus tanpa regresi.
