import PptxGenJS from 'pptxgenjs';
import path from 'path';

const pptx = new PptxGenJS();
pptx.layout = 'LAYOUT_WIDE'; // 13.33 x 7.5 in
pptx.author = 'Alif Farhanul Hakim, Acep Hermawan, Bimbim Dany Saputra';
pptx.title = 'SmartIGD — Smart Hospital Emergency Queue System (Tema D18)';

const C = {
  bg: 'FFFFFF',
  dark: '111111',
  card: 'F5F5F5',
  border: 'E5E7EB',
  body: '374151',
  muted: '6B7280',
  red: 'EF4444',
  redBg: 'FEF2F2',
  amber: 'D97706',
  amberBg: 'FFFBEB',
  green: '10B981',
  greenBg: 'ECFDF5',
  violet: '7C3AED',
  violetBg: 'F5F3FF',
};

const FONT = 'Segoe UI';

function addHeader(slide, title, subtitle, pageNum) {
  slide.background = { color: C.bg };
  slide.addText(title, {
    x: 0.65, y: 0.42, w: 10.8, h: 0.55,
    fontFace: FONT, fontSize: 24, bold: true, color: C.dark,
  });
  if (subtitle) {
    slide.addText(subtitle, {
      x: 0.65, y: 0.96, w: 11.5, h: 0.32,
      fontFace: FONT, fontSize: 12, color: C.muted,
    });
  }
  slide.addShape(pptx.ShapeType.line, {
    x: 0.65, y: 1.36, w: 12.03, h: 0, line: { color: C.border, width: 1 },
  });
  slide.addText(`SmartIGD · UAS PBO 2026 · Kelas C`, {
    x: 0.65, y: 7.05, w: 6, h: 0.28, fontFace: FONT, fontSize: 9.5, color: C.muted,
  });
  slide.addText(`${pageNum} / 13`, {
    x: 11.4, y: 7.05, w: 1.28, h: 0.28, align: 'right', fontFace: FONT, fontSize: 9.5, color: C.muted,
  });
}

function addCard(slide, x, y, w, h, title, body, fill = C.card, titleColor = C.dark) {
  slide.addShape(pptx.ShapeType.roundRect, {
    x, y, w, h, rectRadius: 0.12, fill: { color: fill }, line: { color: C.border, width: 0.75 },
  });
  slide.addText(title, {
    x: x + 0.22, y: y + 0.18, w: w - 0.44, h: 0.36,
    fontFace: FONT, fontSize: 14, bold: true, color: titleColor,
  });
  slide.addText(body, {
    x: x + 0.22, y: y + 0.58, w: w - 0.44, h: h - 0.72,
    fontFace: FONT, fontSize: 11.5, color: C.body, valign: 'top', lineSpacingMultiple: 1.2,
  });
}

// SLIDE 1 — COVER (Dark Cal.com Anchor)
{
  const s = pptx.addSlide();
  s.background = { color: C.dark };
  s.addImage({ path: path.resolve('docs/assets/logounsil.png'), x: 0.75, y: 0.65, w: 1.05, h: 1.05 });
  s.addText('UAS PEMROGRAMAN BERORIENTASI OBJEK · TEMA D18', {
    x: 2.0, y: 0.85, w: 9, h: 0.3, fontFace: FONT, fontSize: 11, bold: true, color: 'A1A1AA',
  });
  s.addText('Program Studi Informatika · Universitas Siliwangi · Kelas C', {
    x: 2.0, y: 1.15, w: 9, h: 0.3, fontFace: FONT, fontSize: 11, color: 'D4D4D8',
  });

  s.addText('SmartIGD', {
    x: 0.75, y: 2.15, w: 11.5, h: 0.85, fontFace: FONT, fontSize: 44, bold: true, color: 'FFFFFF',
  });
  s.addText('Smart Hospital Emergency Queue System berbasis Android Native Java, Material Design 3, dan Cloud Firestore', {
    x: 0.75, y: 3.05, w: 10.5, h: 0.75, fontFace: FONT, fontSize: 17, color: 'D4D4D8',
  });

  // Triage accent dots
  s.addShape(pptx.ShapeType.ellipse, { x: 0.75, y: 4.1, w: 0.18, h: 0.18, fill: { color: C.red } });
  s.addText('Resusitasi', { x: 1.0, y: 4.04, w: 1.3, h: 0.3, fontFace: FONT, fontSize: 11, color: 'FCA5A5' });
  s.addShape(pptx.ShapeType.ellipse, { x: 2.35, y: 4.1, w: 0.18, h: 0.18, fill: { color: C.amber } });
  s.addText('Gawat', { x: 2.6, y: 4.04, w: 1.0, h: 0.3, fontFace: FONT, fontSize: 11, color: 'FDE68A' });
  s.addShape(pptx.ShapeType.ellipse, { x: 3.65, y: 4.1, w: 0.18, h: 0.18, fill: { color: C.green } });
  s.addText('Semi-Darurat', { x: 3.9, y: 4.04, w: 1.6, h: 0.3, fontFace: FONT, fontSize: 11, color: '6EE7B7' });

  s.addShape(pptx.ShapeType.roundRect, {
    x: 0.75, y: 4.85, w: 11.8, h: 1.8, rectRadius: 0.12, fill: { color: '1A1A1A' }, line: { color: '27272A', width: 1 },
  });
  s.addText(
    'Anggota Kelompok (Kelas C):\n' +
    '1. Alif Farhanul Hakim (257006111089)   ·   2. Acep Hermawan (257006111082)   ·   3. Bimbim Dany Saputra (257006111077)\n\n' +
    'Dosen Pengampu: Rohmat Gunawan, M.T.   ·   Semester Ganjil 2026/2027',
    { x: 1.0, y: 5.08, w: 11.3, h: 1.35, fontFace: FONT, fontSize: 12.5, color: 'E4E4E7', lineSpacingMultiple: 1.25 }
  );
}

// SLIDE 2 — MASALAH & SOLUSI
{
  const s = pptx.addSlide();
  addHeader(s, 'Permasalahan IGD & Solusi SmartIGD', 'Mengapa sistem antrean IGD tidak cukup menggunakan urutan kedatangan FIFO biasa', 2);

  addCard(s, 0.65, 1.65, 3.8, 2.35, '1. Risiko Penundaan Kritis',
    'Antrean FIFO murni menunda pasien kritis (SpO2 < 90%, henti napas, nyeri dada akut) di belakang kasus ringan.');
  addCard(s, 4.75, 1.65, 3.8, 2.35, '2. Starvation & Bentrok Resource',
    'Pasien Hijau bisa menunggu tanpa batas, sementara pencatatan manual rawan bentrok Dokter, Ruang, dan Alat Medis.');
  addCard(s, 8.85, 1.65, 3.8, 2.35, '3. Ruang Tunggu Tanpa Kepastian',
    'Keluarga pasien tidak tahu posisi antrean dan ruang penanganan, namun data medis juga tidak boleh dibuka bebas.');

  s.addShape(pptx.ShapeType.roundRect, {
    x: 0.65, y: 4.35, w: 12.03, h: 2.35, rectRadius: 0.14, fill: { color: C.dark },
  });
  s.addText('Solusi: SmartIGD (Android Native Java + Cloud Firestore)', {
    x: 0.95, y: 4.58, w: 11.4, h: 0.42, fontFace: FONT, fontSize: 16, bold: true, color: 'FFFFFF',
  });
  s.addText(
    '• Rekomendasi triase otomatis dari 6 tanda vital + PriorityQueue dinamis dengan anti-starvation aging.\n' +
    '• Alokasi atomik Dokter + Ruang (Resusitasi/Tindakan/Observasi) + Fasilitas Medis + siklus sterilisasi ruang.\n' +
    '• Akses 4 peran realtime (Admin, Triase, Dokter via Firebase Auth; Pasien/Keluarga via Nomor Tiket + PIN 4 digit).',
    { x: 0.95, y: 5.1, w: 11.4, h: 1.4, fontFace: FONT, fontSize: 12.5, color: 'D4D4D8', lineSpacingMultiple: 1.3 }
  );
}

// SLIDE 3 — OOA: AKTOR & ATURAN BISNIS
{
  const s = pptx.addSlide();
  addHeader(s, 'Object-Oriented Analysis (OOA): Aktor & Aturan Bisnis', '4 aktor utama, 10 kebutuhan fungsional, 5 nonfungsional, dan rumus prioritas klinis', 3);

  addCard(s, 0.65, 1.6, 2.85, 2.35, 'Pasien / Keluarga',
    'Tanpa login. Cek status tiket, posisi antrean, estimasi tunggu, dan info Dokter/Ruang via PIN 4 digit.', C.greenBg, '065F46');
  addCard(s, 3.7, 1.6, 2.85, 2.35, 'Petugas Triase',
    'Registrasi pasien, 6 tanda vital, rekomendasi & override prioritas, eskalasi, dan alokasi otomatis.', C.amberBg, '92400E');
  addCard(s, 6.75, 1.6, 2.85, 2.35, 'Dokter IGD',
    'Ubah status jaga, lihat pasien aktif & alat medis, catat tindakan, selesaikan penanganan & riwayat.', C.card, C.dark);
  addCard(s, 9.8, 1.6, 2.88, 2.35, 'Admin IGD',
    'Dashboard okupansi, kelola Ruang (sterilisasi), Alat Medis, Staf, dan Panel Simulasi Lonjakan.', C.violetBg, '5B21B6');

  addCard(s, 0.65, 4.2, 12.03, 2.55, 'Rumus Skor Prioritas & Anti-Starvation Aging (PriorityPolicy.java)',
    '• MERAH (Resusitasi) : 1000 + (15 × menitMenunggu) — tanpa batas atas, tidak pernah disalip pasien non-Merah.\n' +
    '• KUNING (Gawat)     :  500 + min(450, 8 × menitMenunggu) — maksimum 950 (selalu di bawah Merah).\n' +
    '• HIJAU (Semi-Darurat):  100 + min(450, 6 × menitMenunggu) — maksimum 550 (setelah ~67 mnt dapat naik di atas Kuning baru).\n' +
    '• Tie-breaker FIFO   : Jika skor identik, pasien dengan waktuKedatanganMillis lebih awal dipanggil terlebih dahulu.');
}

// SLIDE 4 — OOA: USE CASE DIAGRAM
{
  const s = pptx.addSlide();
  addHeader(s, 'OOA: Use Case Diagram & Skenario Utama', '12 use case terpetakan pada 4 aktor dan 4 Use Case Scenario lengkap pada laporan', 4);
  s.addImage({ path: path.resolve('docs/diagrams/01_use_case_diagram.png'), x: 0.85, y: 1.5, w: 11.6, h: 5.35, sizing: { type: 'contain', w: 11.6, h: 5.35 } });
}

// SLIDE 5 — OOD: DESIGN CLASS DIAGRAM
{
  const s = pptx.addSlide();
  addHeader(s, 'OOD: Design Class Diagram (Pure Java Core)', '31 kelas & enum domain bebas impor android.* dan firebase.* untuk pengujian JVM deterministik', 5);
  s.addImage({ path: path.resolve('docs/diagrams/03_design_class_diagram.png'), x: 0.8, y: 1.48, w: 11.7, h: 5.4, sizing: { type: 'contain', w: 11.7, h: 5.4 } });
}

// SLIDE 6 — OOD: SEQUENCE & ACTIVITY
{
  const s = pptx.addSlide();
  addHeader(s, 'OOD: Sequence & Activity Diagram Alokasi Atomik', 'Menjamin tidak ada partial lock saat ruang atau alat wajib tidak tersedia', 6);
  s.addImage({ path: path.resolve('docs/diagrams/05_seq_alokasi_atomik.png'), x: 0.55, y: 1.55, w: 6.2, h: 5.2, sizing: { type: 'contain', w: 6.2, h: 5.2 } });
  s.addImage({ path: path.resolve('docs/diagrams/08_activity_alokasi_penanganan.png'), x: 6.85, y: 1.55, w: 5.95, h: 5.2, sizing: { type: 'contain', w: 5.95, h: 5.2 } });
}

// SLIDE 7 — OOD: FIRESTORE & SECURITY RULES
{
  const s = pptx.addSlide();
  addHeader(s, 'OOD: Skema Cloud Firestore & Privasi Data (pbo-project-5c905)', '8 koleksi realtime + RBAC firestore.rules + isolasi proyeksi publik untuk Guest', 7);

  const rows = [
    [{ text: 'Koleksi', options: { bold: true, fill: C.dark, color: 'FFFFFF' } },
     { text: 'Fungsi Utama', options: { bold: true, fill: C.dark, color: 'FFFFFF' } },
     { text: 'Kebijakan Security Rules', options: { bold: true, fill: C.dark, color: 'FFFFFF' } }],
    ['users/{uid}', 'Profil staf polimorfik (AdminIGD, PetugasTriase, Dokter)', 'Staf aktif read; Admin write; Dokter/Triase hanya status operasional'],
    ['patients/{id}', 'Identitas & nomor rekam medis pasien', 'Hanya staf aktif (Guest ditolak 100%)'],
    ['tickets/{id}', 'Tiket lengkap, 6 tanda vital, eskalasi, catatan tindakan', 'Staf aktif read; Triase/Admin write; Dokter selesaikan miliknya'],
    ['rooms & facilities', '5 ruang (RES/TIN/OBS) & 7 alat medis + status sterilisasi', 'Staf aktif read; Admin CRUD; Triase/Dokter update status pakai'],
    ['allocations/{id}', 'Sesi penanganan aktif & riwayat resource terikat', 'Triase/Admin create; Dokter tutup alokasinya sendiri'],
    ['public_ticket_status', 'Proyeksi non-sensitif (inisial B*** S***, PIN, posisi)', 'Guest hanya get 1 doc (list dilarang!) + validasi PIN 4 digit'],
    ['counters/ticket_sequence', 'Penomoran atomik IGD-001, IGD-002 via Transaction', 'Triase & Admin (field lastSequence tervalidasi)'],
  ];
  s.addTable(rows, {
    x: 0.65, y: 1.6, w: 12.03, h: 5.1, fontFace: FONT, fontSize: 11, color: C.body,
    border: { pt: 0.75, color: C.border }, colW: [2.6, 4.7, 4.73], valign: 'middle',
  });
}

// SLIDE 8 — OOP: 4 PILAR & RELASI KELAS
{
  const s = pptx.addSlide();
  addHeader(s, 'OOP: Penerapan 4 Pilar & Relasi Antarkelas', 'Terimplementasi eksplisit pada package id.ac.unsil.pbo.smartigd.model & service', 8);

  addCard(s, 0.65, 1.6, 5.85, 2.45, 'Encapsulation & Abstraction',
    '• Semua field domain private dengan validasi di constructor/setter & unmodifiableList().\n' +
    '• FirestoreMappers + UserFactory/RuangFactory menjaga domain bebas no-arg constructor.\n' +
    '• Abstract class: User, RuangPemeriksaan.\n' +
    '• Interface: Prioritizable, Allocatable, Repository<T, ID>.');

  addCard(s, 6.8, 1.6, 5.88, 2.45, 'Inheritance & Polymorphism',
    '• User → AdminIGD, PetugasTriase, Dokter (implements Allocatable).\n' +
    '• RuangPemeriksaan → RuangResusitasi, RuangTindakan, RuangObservasi.\n' +
    '• Overriding: getRole(), getHakAkses(), isCocokUntuk(), bebaskan().\n' +
    '• Overloading: alokasikanPasienBerikutnya(User) vs manual(User, tiket, dr, ruang).');

  addCard(s, 0.65, 4.3, 12.03, 2.4, 'Relasi Kelas: Composition, Aggregation, dan Association',
    '• Composition (*--) : TiketAntrean memiliki siklus hidup penuh atas TandaVital, List<RiwayatEskalasi>, dan CatatanTindakan.\n' +
    '• Aggregation (o--) : AlokasiPenanganan mengagregasi Dokter, RuangPemeriksaan, dan List<FasilitasPelayanan> (resource tetap eksis saat selesai).\n' +
    '• Association (-->) : TiketAntrean berasosiasi dengan Pasien (kunjungan berulang) dan dicatat oleh PetugasTriase.', C.card);
}

// SLIDE 9 — OOP: COLLECTIONS, EXCEPTIONS & SIMULASI
{
  const s = pptx.addSlide();
  addHeader(s, 'OOP: Collections, Custom Exceptions & Simulasi Lonjakan', 'Struktur data inti antrean cerdas dan penanganan kondisi error secara terstruktur', 9);

  addCard(s, 0.65, 1.6, 3.8, 5.1, 'Java Collections',
    '• PriorityQueue<TiketAntrean>\n  Inti EmergencyQueueManager; rebalance dinamis setiap ambil/eskalasi.\n\n' +
    '• HashMap<String, ...>\n  Indeks nomor tiket O(1) & agregasi okupansi per PrioritasTriase.\n\n' +
    '• ArrayList<...>\n  Daftar fasilitas teralokasi, riwayat eskalasi, riwayat dokter, dan log simulasi.');

  addCard(s, 4.75, 1.6, 3.8, 5.1, '6 Custom Exceptions',
    'Base class: IgdException\n\n' +
    '1. InvalidTriageException\n' +
    '2. ResourceNotAvailableException\n' +
    '3. QueueEmptyException\n' +
    '4. DuplicateResourceException\n' +
    '5. UnauthorizedActionException\n\n' +
    'Menjamin validasi klinis, rollback atomik, dan RBAC domain.');

  addCard(s, 8.85, 1.6, 3.83, 5.1, 'Simulasi Lonjakan IGD',
    'EmergencySimulationService\n\n' +
    '• Bangkitkan 1–50 pasien acak (20% Merah, 35% Kuning, 45% Hijau).\n' +
    '• Mendukung seed deterministik untuk pengujian.\n' +
    '• Memicu alokasi otomatis berulang hingga kapasitas penuh.\n' +
    '• Menghasilkan HasilSimulasi berisi bottleneck & statistik akhir.');
}

// SLIDE 10 — TAMPILAN APLIKASI 1 (PASIEN & TRIASE)
{
  const s = pptx.addSlide();
  addHeader(s, 'Tampilan Aplikasi: Pasien (Guest) & Petugas Triase', 'Material Design 3 × Cal.com Monochrome Dark/Light Mode + FloatingPillNavBar', 10);
  const imgs = [
    { p: 'docs/screenshots/WhatsApp Image 2026-11-27 at 19.17.09.jpeg', cap: 'Layar Welcome (Sorotan Pasien)' },
    { p: 'docs/screenshots/WhatsApp Image 2026-11-27 at 19.17.09 (1).jpeg', cap: 'Cek Tiket Pasien + PIN 4 Digit' },
    { p: 'docs/screenshots/WhatsApp Image 2026-11-27 at 19.17.10.jpeg', cap: 'Triase: Antrean Prioritas' },
    { p: 'docs/screenshots/WhatsApp Image 2026-11-27 at 19.17.10 (1).jpeg', cap: 'Triase: Form Registrasi & Vital' },
  ];
  imgs.forEach((im, i) => {
    const x = 0.65 + i * 3.08;
    s.addImage({ path: path.resolve(im.p), x, y: 1.55, w: 2.8, h: 4.85, sizing: { type: 'contain', w: 2.8, h: 4.85 } });
    s.addText(im.cap, { x, y: 6.48, w: 2.8, h: 0.35, align: 'center', fontFace: FONT, fontSize: 10, bold: true, color: C.body });
  });
}

// SLIDE 11 — TAMPILAN APLIKASI 2 (DOKTER & ADMIN)
{
  const s = pptx.addSlide();
  addHeader(s, 'Tampilan Aplikasi: Dokter IGD & Koordinator Admin', 'Alokasi live dari Triase langsung muncul di Dokter & terpantau pada dashboard Admin', 11);
  const imgs = [
    { p: 'docs/screenshots/WhatsApp Image 2026-11-27 at 19.17.11 (2).jpeg', cap: 'Dokter: Pasien Aktif & Resource' },
    { p: 'docs/screenshots/WhatsApp Image 2026-11-27 at 19.17.12.jpeg', cap: 'BottomSheet Selesai Penanganan' },
    { p: 'docs/screenshots/WhatsApp Image 2026-11-27 at 19.17.10 (2).jpeg', cap: 'Admin: Okupansi & Breakdown' },
    { p: 'docs/screenshots/WhatsApp Image 2026-11-27 at 19.17.11.jpeg', cap: 'Admin: Manajemen Ruang & Alat' },
  ];
  imgs.forEach((im, i) => {
    const x = 0.65 + i * 3.08;
    s.addImage({ path: path.resolve(im.p), x, y: 1.55, w: 2.8, h: 4.85, sizing: { type: 'contain', w: 2.8, h: 4.85 } });
    s.addText(im.cap, { x, y: 6.48, w: 2.8, h: 0.35, align: 'center', fontFace: FONT, fontSize: 10, bold: true, color: C.body });
  });
}

// SLIDE 12 — HASIL PENGUJIAN (18/18 JUNIT PASS)
{
  const s = pptx.addSlide();
  addHeader(s, 'Hasil Pengujian: 18/18 Skenario JUnit PASS + Live Firebase', 'Melampaui batas minimal 10 skenario pengujian UAS tanpa kegagalan', 12);

  addCard(s, 0.65, 1.6, 3.6, 1.45, '18 / 18 PASS', '0 failures · 0 errors · 0 skipped\nPure JVM ./gradlew testDebugUnitTest', C.greenBg, '065F46');
  addCard(s, 4.5, 1.6, 3.9, 1.45, '0 Import Leaks', 'Core OOP bebas android.* & firebase.*\nSiap diaudit & deterministik', C.card, C.dark);
  addCard(s, 8.65, 1.6, 4.03, 1.45, 'Live Firestore Verified', 'Auth 4 akun staf, Transaction IGD-001,\nPIN Guest & Security Rules aktif', C.card, C.dark);

  const tRows = [
    [{ text: 'Suite Pengujian', options: { bold: true, fill: C.dark, color: 'FFFFFF' } },
     { text: 'Cakupan Skenario', options: { bold: true, fill: C.dark, color: 'FFFFFF' } },
     { text: 'Jumlah', options: { bold: true, fill: C.dark, color: 'FFFFFF' } }],
    ['TriageScoringEngineTest', 'TC-01 Validasi vital, TC-02 Rekomendasi, TC-03 Masking, TC-18 PIN Guest', '4 PASS'],
    ['EmergencyQueueManagerTest', 'TC-04 PriorityQueue, TC-05 FIFO, TC-06 Aging, TC-07 Eskalasi, TC-08 Duplikat', '5 PASS'],
    ['ResourceAllocationServiceTest', 'TC-09 Alokasi atomik, TC-10 Rollback penuh, TC-11 Kosong, TC-12 Sterilisasi', '4 PASS'],
    ['PolymorphismAndAuthTest', 'TC-13 Factory polimorfik User & Ruang, TC-14 RBAC UnauthorizedAction', '2 PASS'],
    ['EmergencySimulationServiceTest', 'TC-15 Simulasi lonjakan 12 pasien, bottleneck, statistik & estimasi tunggu', '1 PASS'],
    ['FirestoreMappersTest', 'TC-16 & TC-17 Round-trip serialisasi tanpa merusak enkapsulasi domain', '2 PASS'],
  ];
  s.addTable(tRows, {
    x: 0.65, y: 3.3, w: 12.03, h: 3.45, fontFace: FONT, fontSize: 10.8, color: C.body,
    border: { pt: 0.75, color: C.border }, colW: [3.2, 7.6, 1.23], valign: 'middle',
  });
}

// SLIDE 13 — PEMBAGIAN TUGAS & KESIMPULAN
{
  const s = pptx.addSlide();
  addHeader(s, 'Pembagian Tugas Anggota & Kesimpulan', 'Repository: https://github.com/alifconstantine/smartigd-pbo.git', 13);

  addCard(s, 0.65, 1.6, 3.8, 2.55, 'Alif Farhanul Hakim (257006111089)',
    'Pure Java Core OOP (model, PriorityQueue, alokasi atomik), Firebase Auth & Firestore (Mappers, Rules), UI Material 3, dan JUnit Tests.');
  addCard(s, 4.75, 1.6, 3.8, 2.55, 'Acep Hermawan (257006111082)',
    'Object-Oriented Analysis (OOA), aturan bisnis triase klinis & Use Case Scenario, uji fungsional live perangkat Android, dan Laporan.');
  addCard(s, 8.85, 1.6, 3.83, 2.55, 'Bimbim Dany Saputra (257006111077)',
    'Object-Oriented Design (OOD), Conceptual/Design Class Diagram, Sequence & Activity Diagram, validasi uji, dan Slide Presentasi.');

  s.addShape(pptx.ShapeType.roundRect, {
    x: 0.65, y: 4.45, w: 12.03, h: 2.3, rectRadius: 0.14, fill: { color: C.dark },
  });
  s.addText('Kesimpulan', {
    x: 0.95, y: 4.65, w: 11.4, h: 0.4, fontFace: FONT, fontSize: 16, bold: true, color: 'FFFFFF',
  });
  s.addText(
    '1. SmartIGD mengimplementasikan OOA, OOD, dan 4 pilar OOP Java secara eksplisit dan terpisah bersih dari SDK Android/Firebase.\n' +
    '2. PriorityQueue + anti-starvation aging + alokasi atomik menjamin pasien kritis selalu teratas tanpa starvation maupun partial lock.\n' +
    '3. Seluruh 18 skenario JUnit lulus 100% dan alur 4 peran terverifikasi realtime pada Cloud Firestore live.',
    { x: 0.95, y: 5.12, w: 11.4, h: 1.45, fontFace: FONT, fontSize: 12, color: 'D4D4D8', lineSpacingMultiple: 1.3 }
  );
}

const outPath = path.resolve('UASPBO_KelasC_TemaD18_257006111089_257006111082_257006111077/02_Slide_Presentasi.pptx');
await pptx.writeFile({ fileName: outPath });
console.log('GENERATED PPTX:', outPath);
