import PptxGenJS from 'pptxgenjs';
import path from 'path';

const pptx = new PptxGenJS();
pptx.layout = 'LAYOUT_WIDE'; // 13.33 x 7.5 in
pptx.author = 'Alif Farhanul Hakim, Acep Hermawan, Bimbim Dany Saputra';
pptx.title = 'SmartIGD — Smart Hospital Emergency Queue System (Tema D18)';

// Exact Palette from Reference Deck (Praktikum PBO UNSIL Editorial Style)
const C = {
  bg: 'F4F3FA',        // Soft cool lavender off-white canvas
  ink: '000000',       // Pure bold headline black
  heading: '3F3F46',   // Charcoal slide heading
  headerBar: '484848', // Signature dark charcoal box header bar
  border: '3F3F46',    // Crisp 1pt frame border
  line: '52525B',      // Thin top horizontal rule
  body: '18181B',      // Crisp readable body ink
  muted: '52525B',     // Secondary caption
  purpleDot: '8A12F5', // Vibrant purple accent dot (cover/dividers)
  blueDot: '0D47A1',   // Cobalt blue accent dot (section headings & closing)
  white: 'FFFFFF',
};

const FONT = 'Segoe UI';

function addTopRule(slide) {
  slide.background = { color: C.bg };
  // Full-width thin hairline + bold left accent bar (exact reference signature)
  slide.addShape(pptx.ShapeType.line, {
    x: 0.9, y: 0.52, w: 11.53, h: 0, line: { color: C.line, width: 0.9 },
  });
  slide.addShape(pptx.ShapeType.line, {
    x: 0.9, y: 0.52, w: 1.15, h: 0, line: { color: C.ink, width: 2.6 },
  });
}

function addSlideHeading(slide, title, dotOffsetX, pageNum) {
  addTopRule(slide);
  slide.addText(title, {
    x: 0.9, y: 0.68, w: 10.5, h: 0.55,
    fontFace: FONT, fontSize: 28, bold: true, color: C.heading, charSpacing: -0.8,
  });
  // Signature cobalt blue dot near the heading
  slide.addShape(pptx.ShapeType.ellipse, {
    x: dotOffsetX, y: 0.62, w: 0.24, h: 0.24, fill: { color: C.blueDot },
  });
  slide.addText(`${pageNum} / 14`, {
    x: 11.4, y: 7.05, w: 1.03, h: 0.25, align: 'right',
    fontFace: FONT, fontSize: 9.5, color: C.muted,
  });
}

function addCharcoalBox(slide, x, y, w, h, headerTitle, bodyRuns) {
  // Sharp outer frame (rectRadius = 0, exact reference style)
  slide.addShape(pptx.ShapeType.rect, {
    x, y, w, h, fill: { color: C.bg }, line: { color: C.border, width: 1.1 },
  });
  // Charcoal header bar
  const barH = 0.52;
  slide.addShape(pptx.ShapeType.rect, {
    x, y, w, h: barH, fill: { color: C.headerBar }, line: { color: C.headerBar, width: 0 },
  });
  slide.addText(headerTitle, {
    x: x + 0.2, y: y + 0.06, w: w - 0.4, h: barH - 0.1,
    fontFace: FONT, fontSize: 16.5, bold: false, color: C.white, valign: 'middle',
  });
  // Body content
  const opts = {
    x: x + 0.22, y: y + barH + 0.14, w: w - 0.44, h: h - barH - 0.24,
    fontFace: FONT, fontSize: 14.5, color: C.body, valign: 'top', lineSpacingMultiple: 1.25,
  };
  if (typeof bodyRuns === 'string') {
    slide.addText(bodyRuns, opts);
  } else {
    slide.addText(bodyRuns, opts);
  }
}

// =========================================================================
// SLIDE 1 — COVER (Exact Reference Page 1 Style)
// =========================================================================
{
  const s = pptx.addSlide();
  addTopRule(s);

  // Signature purple dot top-right
  s.addShape(pptx.ShapeType.ellipse, {
    x: 11.0, y: 1.38, w: 0.44, h: 0.44, fill: { color: C.purpleDot },
  });

  s.addText('UAS Pemrograman Berorientasi Objek · Tema D18', {
    x: 0.9, y: 1.38, w: 9.5, h: 0.45,
    fontFace: FONT, fontSize: 21, color: C.heading,
  });

  s.addText('SmartIGD:\nEmergency Queue System', {
    x: 0.9, y: 1.92, w: 10.8, h: 1.85,
    fontFace: FONT, fontSize: 46, bold: true, color: C.ink, charSpacing: -1.5, lineSpacingMultiple: 0.98,
  });

  s.addText('Android Native Java · Material 3 · Cloud Firestore', {
    x: 0.9, y: 3.92, w: 11.2, h: 0.55,
    fontFace: FONT, fontSize: 23, color: C.heading,
  });

  s.addText('Program Studi Informatika - Universitas Siliwangi · Kelas C · Dosen: Rohmat Gunawan, M.T.', {
    x: 0.9, y: 4.52, w: 11.4, h: 0.4,
    fontFace: FONT, fontSize: 14, bold: true, color: C.heading,
  });

  // UNSIL Logo bottom-left (like Java logo in reference!)
  s.addImage({ path: path.resolve('docs/assets/logounsil.png'), x: 0.9, y: 5.55, w: 1.25, h: 1.25 });

  // 3 Anggota Kelompok bottom-right
  s.addText([
    { text: 'Disusun oleh Kelompok Kelas C:\n', options: { bold: true, color: C.heading } },
    { text: '1. Alif Farhanul Hakim (257006111089)\n' },
    { text: '2. Acep Hermawan (257006111082)\n' },
    { text: '3. Bimbim Dany Saputra (257006111077)' },
  ], {
    x: 2.5, y: 5.6, w: 9.5, h: 1.25,
    fontFace: FONT, fontSize: 13.5, color: C.body, lineSpacingMultiple: 1.2,
  });
}

// =========================================================================
// SLIDE 2 — PERMASALAHAN & SOLUSI (Stacked Charcoal Boxes, Reference Page 3)
// =========================================================================
{
  const s = pptx.addSlide();
  addSlideHeading(s, 'Latar Belakang & Solusi', 5.35, 2);

  addCharcoalBox(s, 0.9, 1.48, 11.53, 3.25, 'Permasalahan Antrean IGD', [
    { text: 'Antrean FIFO murni ', options: { bold: true } },
    { text: 'berisiko menunda penanganan pasien kritis seperti henti napas atau nyeri dada akut di belakang kasus ringan.\n\n' },
    { text: 'Tanpa aging, ', options: { bold: true } },
    { text: 'pasien kategori semi-darurat (Hijau) dapat mengalami starvation, sementara pengelolaan manual Dokter, Ruang, dan Alat Medis rawan bentrok dan lupa sterilisasi.' },
  ]);

  addCharcoalBox(s, 0.9, 5.0, 11.53, 1.85, 'Solusi SmartIGD (Tema D18)', [
    { text: 'Aplikasi Android Native Java + Cloud Firestore ', options: { bold: true } },
    { text: 'yang menggabungkan rekomendasi triase otomatis, PriorityQueue ber-aging, alokasi atomik 3 sumber daya, serta pemantauan tiket keluarga ber-PIN 4 digit.' },
  ]);
}

// =========================================================================
// SLIDE 3 — OOA: AKTOR & ATURAN BISNIS (Reference Page 4 & 6)
// =========================================================================
{
  const s = pptx.addSlide();
  addSlideHeading(s, 'Object-Oriented Analysis (OOA)', 6.65, 3);

  addCharcoalBox(s, 0.9, 1.48, 11.53, 2.7, '4 Aktor & 10 Kebutuhan Fungsional', [
    { text: '• Pasien / Keluarga (Guest): ', options: { bold: true } },
    { text: 'Cek status tiket, posisi antrean, estimasi tunggu, & ruang via PIN 4 digit tanpa login.\n' },
    { text: '• Petugas Triase: ', options: { bold: true } },
    { text: 'Registrasi 6 tanda vital, rekomendasi otomatis, eskalasi prioritas, dan alokasi otomatis.\n' },
    { text: '• Dokter IGD: ', options: { bold: true } },
    { text: 'Atur status jaga, lihat pasien aktif & alat, catat tindakan, selesaikan penanganan & riwayat.\n' },
    { text: '• Admin IGD: ', options: { bold: true } },
    { text: 'Dashboard okupansi, CRUD Ruang (sterilisasi), Alat, Staf, dan Simulasi Lonjakan.' },
  ]);

  addCharcoalBox(s, 0.9, 4.42, 11.53, 2.42, 'Aturan Skor Prioritas & Anti-Starvation Aging', [
    { text: '• MERAH (Resusitasi): ', options: { bold: true } },
    { text: '1000 + (15 × menitMenunggu) — tanpa cap, tidak pernah disalip non-Merah.\n' },
    { text: '• KUNING (Gawat): ', options: { bold: true } },
    { text: '500 + min(450, 8 × menitMenunggu) — maks 950 (selalu di bawah Merah).\n' },
    { text: '• HIJAU (Semi-Darurat): ', options: { bold: true } },
    { text: '100 + min(450, 6 × menitMenunggu) — maks 550 (mencegah starvation; tie-breaker FIFO).' },
  ]);
}

// =========================================================================
// SLIDE 4 — USE CASE DIAGRAM (Reference Page 12 Style)
// =========================================================================
{
  const s = pptx.addSlide();
  addSlideHeading(s, 'Use Case Diagram', 4.35, 4);

  s.addShape(pptx.ShapeType.rect, {
    x: 0.9, y: 1.42, w: 11.53, h: 4.3, fill: { color: C.white }, line: { color: C.border, width: 0.8 },
  });
  s.addImage({
    path: path.resolve('docs/diagrams/01_use_case_diagram.png'),
    x: 1.05, y: 1.48, w: 11.23, h: 4.18, sizing: { type: 'contain', w: 11.23, h: 4.18 },
  });

  s.addText([
    { text: 'Use Case Diagram ', options: { bold: true } },
    { text: 'memetakan 12 fitur utama pada 4 aktor. Seluruh staf (Triase, Dokter, Admin) terautentikasi lewat Firebase Auth, sedangkan Pasien hanya membaca proyeksi non-sensitif via PIN 4 digit.' },
  ], {
    x: 0.9, y: 5.92, w: 11.53, h: 0.95,
    fontFace: FONT, fontSize: 15, color: C.body, lineSpacingMultiple: 1.25,
  });
}

// =========================================================================
// SLIDE 5 — DESIGN CLASS DIAGRAM (Reference Page 14 Style)
// =========================================================================
{
  const s = pptx.addSlide();
  addSlideHeading(s, 'Design Class Diagram', 4.85, 5);

  s.addShape(pptx.ShapeType.rect, {
    x: 0.9, y: 1.42, w: 11.53, h: 4.45, fill: { color: C.white }, line: { color: C.border, width: 0.8 },
  });
  s.addImage({
    path: path.resolve('docs/diagrams/03_design_class_diagram.png'),
    x: 1.0, y: 1.48, w: 11.33, h: 4.33, sizing: { type: 'contain', w: 11.33, h: 4.33 },
  });

  s.addText([
    { text: 'Design Class Diagram ', options: { bold: true } },
    { text: 'merinci 31 kelas dan enum domain Pure Java (0 impor android.* maupun firebase.*), mencakup abstract class ' },
    { text: 'User & RuangPemeriksaan', options: { bold: true } },
    { text: ', serta interface ' },
    { text: 'Prioritizable, Allocatable, dan Repository<T,ID>.', options: { bold: true } },
  ], {
    x: 0.9, y: 6.0, w: 11.53, h: 0.88,
    fontFace: FONT, fontSize: 14.5, color: C.body, lineSpacingMultiple: 1.22,
  });
}

// =========================================================================
// SLIDE 6 — SEQUENCE DIAGRAM ALOKASI ATOMIK (Split, Reference Page 10 & 16)
// =========================================================================
{
  const s = pptx.addSlide();
  addSlideHeading(s, 'Sequence Diagram: Alokasi Atomik', 6.95, 6);

  s.addShape(pptx.ShapeType.rect, {
    x: 0.9, y: 1.48, w: 7.1, h: 5.28, fill: { color: C.white }, line: { color: C.border, width: 0.8 },
  });
  s.addImage({
    path: path.resolve('docs/diagrams/05_seq_alokasi_atomik.png'),
    x: 1.0, y: 1.56, w: 6.9, h: 5.12, sizing: { type: 'contain', w: 6.9, h: 5.12 },
  });

  s.addShape(pptx.ShapeType.rect, {
    x: 8.25, y: 1.48, w: 4.18, h: 5.28, fill: { color: C.bg }, line: { color: C.border, width: 1.1 },
  });
  s.addText([
    { text: 'Alokasi Atomik ', options: { bold: true } },
    { text: 'memastikan pasien prioritas tertinggi hanya dikeluarkan dari ' },
    { text: 'PriorityQueue ', options: { bold: true } },
    { text: 'setelah tiga sumber daya tervalidasi siap sekaligus:\n\n' },
    { text: '1. Dokter tersedia ', options: { bold: true } },
    { text: 'dengan skor kecocokan spesialisasi tertinggi.\n' },
    { text: '2. Ruang kompatibel ', options: { bold: true } },
    { text: '(Merah → Resusitasi, Kuning → Tindakan, Hijau → Observasi).\n' },
    { text: '3. Alat medis wajib ', options: { bold: true } },
    { text: '(EKG & Oksigen).\n\nBila salah satu penuh, sistem melempar ' },
    { text: 'ResourceNotAvailableException ', options: { bold: true } },
    { text: 'tanpa partial lock.' },
  ], {
    x: 8.48, y: 1.7, w: 3.72, h: 4.85,
    fontFace: FONT, fontSize: 13.5, color: C.body, valign: 'top', lineSpacingMultiple: 1.22,
  });
}

// =========================================================================
// SLIDE 7 — ACTIVITY DIAGRAM PENANGANAN & STERILISASI (Split, Ref Page 10)
// =========================================================================
{
  const s = pptx.addSlide();
  addSlideHeading(s, 'Activity Diagram: Penanganan & Sterilisasi', 8.0, 7);

  s.addShape(pptx.ShapeType.rect, {
    x: 0.9, y: 1.48, w: 6.8, h: 5.28, fill: { color: C.white }, line: { color: C.border, width: 0.8 },
  });
  s.addImage({
    path: path.resolve('docs/diagrams/08_activity_alokasi_penanganan.png'),
    x: 1.0, y: 1.56, w: 6.6, h: 5.12, sizing: { type: 'contain', w: 6.6, h: 5.12 },
  });

  s.addShape(pptx.ShapeType.rect, {
    x: 7.95, y: 1.48, w: 4.48, h: 5.28, fill: { color: C.bg }, line: { color: C.border, width: 1.1 },
  });
  s.addText([
    { text: 'Siklus Pembebasan Resource\n\n', options: { bold: true, fontSize: 16 } },
    { text: 'Saat Dokter menyelesaikan penanganan (' },
    { text: 'Pulang, Rawat Inap, atau Dirujuk', options: { bold: true } },
    { text: '), method ' },
    { text: 'bebaskanSemuaResource() ', options: { bold: true } },
    { text: 'memanggil ' },
    { text: 'bebaskan() ', options: { bold: true } },
    { text: 'secara polimorfik:\n\n' },
    { text: '• Dokter & Alat Medis ', options: { bold: true } },
    { text: 'otomatis kembali TERSEDIA.\n' },
    { text: '• Ruang Resusitasi / Tindakan ', options: { bold: true } },
    { text: 'masuk status STERILISASI hingga Admin menandai selesai steril.\n' },
    { text: '• Ruang Observasi ', options: { bold: true } },
    { text: 'langsung kembali KOSONG.' },
  ], {
    x: 8.18, y: 1.7, w: 4.02, h: 4.85,
    fontFace: FONT, fontSize: 13.8, color: C.body, valign: 'top', lineSpacingMultiple: 1.24,
  });
}

// =========================================================================
// SLIDE 8 — CLOUD FIRESTORE & SECURITY RULES
// =========================================================================
{
  const s = pptx.addSlide();
  addSlideHeading(s, 'Penyimpanan Data & Security Rules', 7.1, 8);

  const rows = [
    [{ text: 'Koleksi Firestore (pbo-project-5c905)', options: { bold: true, fill: C.headerBar, color: C.white } },
     { text: 'Isi Utama', options: { bold: true, fill: C.headerBar, color: C.white } },
     { text: 'Akses RBAC (firestore.rules)', options: { bold: true, fill: C.headerBar, color: C.white } }],
    ['users/{uid}', 'Profil staf polimorfik (ADMIN, TRIASE, DOKTER)', 'Staf read; Admin write; Dokter/Triase status jaga'],
    ['patients & tickets', 'Identitas, 6 tanda vital, eskalasi, catatan tindakan', 'Hanya staf aktif; Guest ditolak 100%'],
    ['rooms & facilities', '5 ruang (RES/TIN/OBS) & 7 alat medis + sterilisasi', 'Staf read; Admin CRUD; staf update operasional'],
    ['allocations/{id}', 'Sesi penanganan aktif & riwayat resource terikat', 'Triase/Admin create; Dokter tutup miliknya'],
    ['public_ticket_status', 'Inisial tersamarkan (B*** S***), PIN 4 digit, posisi', 'Guest hanya get 1 dokumen (list dilarang!)'],
    ['counters/ticket_sequence', 'Penomoran atomik IGD-001 via Firestore Transaction', 'Triase & Admin (field lastSequence)'],
  ];
  s.addTable(rows, {
    x: 0.9, y: 1.5, w: 11.53, h: 3.9, fontFace: FONT, fontSize: 12.5, color: C.body,
    fill: C.white, border: { pt: 0.9, color: C.border }, colW: [3.2, 4.4, 3.93], valign: 'middle',
  });

  addCharcoalBox(s, 0.9, 5.6, 11.53, 1.28, 'Menjaga Enkapsulasi Domain dengan FirestoreMappers',
    'Konversi Map ↔ Objek Domain dilakukan lewat FirestoreMappers, UserFactory, RuangFactory, dan TiketAntrean.restore(...) sehingga kelas model tidak memerlukan public no-arg constructor.');
}

// =========================================================================
// SLIDE 9 — IMPLEMENTASI 4 PILAR OOP & RELASI KELAS
// =========================================================================
{
  const s = pptx.addSlide();
  addSlideHeading(s, 'Implementasi 4 Pilar OOP & Relasi', 6.8, 9);

  addCharcoalBox(s, 0.9, 1.45, 5.6, 2.55, 'Encapsulation & Abstraction', [
    { text: '• Seluruh atribut domain ' }, { text: 'private', options: { bold: true } }, { text: ' + validasi ketat & unmodifiableList().\n' },
    { text: '• Abstract class: ' }, { text: 'User', options: { bold: true } }, { text: ' & ' }, { text: 'RuangPemeriksaan.\n', options: { bold: true } },
    { text: '• Interface: ' }, { text: 'Prioritizable, Allocatable, Repository<T,ID>.', options: { bold: true } },
  ]);

  addCharcoalBox(s, 6.83, 1.45, 5.6, 2.55, 'Inheritance & Polymorphism', [
    { text: '• User → ' }, { text: 'AdminIGD, PetugasTriase, Dokter.\n', options: { bold: true } },
    { text: '• Ruang → ' }, { text: 'Resusitasi, Tindakan, Observasi.\n', options: { bold: true } },
    { text: '• Overriding: ' }, { text: 'getRole(), isCocokUntuk(), bebaskan().\n', options: { bold: true } },
    { text: '• Overloading: ' }, { text: 'alokasikanPasienBerikutnya(User) vs manual.', options: { bold: true } },
  ]);

  addCharcoalBox(s, 0.9, 4.25, 11.53, 2.55, 'Relasi Kelas: Composition, Aggregation, dan Association', [
    { text: '• Composition (*--) : ', options: { bold: true } },
    { text: 'TiketAntrean memiliki siklus hidup penuh atas TandaVital, RiwayatEskalasi, dan CatatanTindakan.\n' },
    { text: '• Aggregation (o--) : ', options: { bold: true } },
    { text: 'AlokasiPenanganan mengagregasi Dokter, RuangPemeriksaan, dan FasilitasPelayanan (tetap eksis saat selesai).\n' },
    { text: '• Association (-->) : ', options: { bold: true } },
    { text: 'TiketAntrean berasosiasi dengan Pasien (kunjungan berulang) dan PetugasTriase.' },
  ]);
}

// =========================================================================
// SLIDE 10 — COLLECTIONS, EXCEPTIONS & SIMULASI
// =========================================================================
{
  const s = pptx.addSlide();
  addSlideHeading(s, 'Collections, Exceptions & Simulasi', 6.8, 10);

  addCharcoalBox(s, 0.9, 1.5, 3.65, 5.25, 'Java Collections', [
    { text: 'PriorityQueue<Tiket>\n', options: { bold: true } },
    { text: 'Inti EmergencyQueueManager dengan rebalance skor dinamis.\n\n' },
    { text: 'HashMap<String, ...>\n', options: { bold: true } },
    { text: 'Indeks nomor tiket O(1) dan agregasi okupansi per warna.\n\n' },
    { text: 'ArrayList<...>\n', options: { bold: true } },
    { text: 'Daftar alat teralokasi, riwayat eskalasi, riwayat dokter, & log.' },
  ]);

  addCharcoalBox(s, 4.84, 1.5, 3.65, 5.25, '6 Custom Exceptions', [
    { text: 'Base: IgdException\n\n', options: { bold: true } },
    { text: '1. InvalidTriageException\n' },
    { text: '2. ResourceNotAvailable\n' },
    { text: '3. QueueEmptyException\n' },
    { text: '4. DuplicateResource\n' },
    { text: '5. UnauthorizedAction\n\n' },
    { text: 'Menjaga validasi klinis, rollback atomik, dan RBAC domain.' },
  ]);

  addCharcoalBox(s, 8.78, 1.5, 3.65, 5.25, 'Simulasi Lonjakan', [
    { text: 'EmergencySimulationService\n\n', options: { bold: true } },
    { text: '• Generate 1–50 pasien acak (20% Merah, 35% Kuning, 45% Hijau).\n\n' },
    { text: '• Mendukung seed deterministik untuk uji JUnit.\n\n' },
    { text: '• Mendeteksi bottleneck kapasitas penuh otomatis.' },
  ]);
}

// =========================================================================
// SLIDE 11 — TAMPILAN APLIKASI 1 (PASIEN & TRIASE)
// =========================================================================
{
  const s = pptx.addSlide();
  addSlideHeading(s, 'Tampilan Aplikasi: Pasien & Triase', 6.8, 11);

  const imgs = [
    { p: 'docs/screenshots/WhatsApp Image 2026-11-27 at 19.17.09.jpeg', cap: 'Welcome (Sorotan Pasien)' },
    { p: 'docs/screenshots/WhatsApp Image 2026-11-27 at 19.17.09 (1).jpeg', cap: 'Cek Tiket + PIN 4 Digit' },
    { p: 'docs/screenshots/WhatsApp Image 2026-11-27 at 19.17.10.jpeg', cap: 'Triase: Antrean Prioritas' },
    { p: 'docs/screenshots/WhatsApp Image 2026-11-27 at 19.17.10 (1).jpeg', cap: 'Triase: Form Registrasi' },
  ];
  imgs.forEach((im, i) => {
    const x = 0.9 + i * 2.95;
    s.addShape(pptx.ShapeType.rect, {
      x, y: 1.48, w: 2.68, h: 5.3, fill: { color: C.white }, line: { color: C.border, width: 1.0 },
    });
    s.addShape(pptx.ShapeType.rect, {
      x, y: 1.48, w: 2.68, h: 0.42, fill: { color: C.headerBar },
    });
    s.addText(im.cap, {
      x: x + 0.08, y: 1.5, w: 2.52, h: 0.38, align: 'center', valign: 'middle',
      fontFace: FONT, fontSize: 10.5, color: C.white,
    });
    s.addImage({
      path: path.resolve(im.p), x: x + 0.1, y: 1.98, w: 2.48, h: 4.72,
      sizing: { type: 'contain', w: 2.48, h: 4.72 },
    });
  });
}

// =========================================================================
// SLIDE 12 — TAMPILAN APLIKASI 2 (DOKTER & ADMIN)
// =========================================================================
{
  const s = pptx.addSlide();
  addSlideHeading(s, 'Tampilan Aplikasi: Dokter & Admin', 6.8, 12);

  const imgs = [
    { p: 'docs/screenshots/WhatsApp Image 2026-11-27 at 19.17.11 (2).jpeg', cap: 'Dokter: Pasien Aktif' },
    { p: 'docs/screenshots/WhatsApp Image 2026-11-27 at 19.17.12.jpeg', cap: 'BottomSheet Selesai' },
    { p: 'docs/screenshots/WhatsApp Image 2026-11-27 at 19.17.10 (2).jpeg', cap: 'Admin: Okupansi IGD' },
    { p: 'docs/screenshots/WhatsApp Image 2026-11-27 at 19.17.11.jpeg', cap: 'Admin: Ruang & Alat' },
  ];
  imgs.forEach((im, i) => {
    const x = 0.9 + i * 2.95;
    s.addShape(pptx.ShapeType.rect, {
      x, y: 1.48, w: 2.68, h: 5.3, fill: { color: C.white }, line: { color: C.border, width: 1.0 },
    });
    s.addShape(pptx.ShapeType.rect, {
      x, y: 1.48, w: 2.68, h: 0.42, fill: { color: C.headerBar },
    });
    s.addText(im.cap, {
      x: x + 0.08, y: 1.5, w: 2.52, h: 0.38, align: 'center', valign: 'middle',
      fontFace: FONT, fontSize: 10.5, color: C.white,
    });
    s.addImage({
      path: path.resolve(im.p), x: x + 0.1, y: 1.98, w: 2.48, h: 4.72,
      sizing: { type: 'contain', w: 2.48, h: 4.72 },
    });
  });
}

// =========================================================================
// SLIDE 13 — HASIL PENGUJIAN & PEMBAGIAN TUGAS
// =========================================================================
{
  const s = pptx.addSlide();
  addSlideHeading(s, 'Hasil Pengujian & Pembagian Tugas', 7.3, 13);

  addCharcoalBox(s, 0.9, 1.45, 11.53, 2.5, 'Hasil Pengujian: 18 / 18 Skenario JUnit PASS + Verifikasi Live', [
    { text: '• Pure JVM JUnit: ', options: { bold: true } },
    { text: '18/18 LULUS (0 failures, 0 errors) meliputi validasi vital, rekomendasi triase, PriorityQueue, FIFO, anti-starvation aging, eskalasi, alokasi atomik & rollback, sterilisasi, polimorfisme, RBAC, simulasi 12 pasien, FirestoreMappers, dan PIN Guest.\n' },
    { text: '• Pengujian Live Firestore: ', options: { bold: true } },
    { text: 'Temuan PERMISSION_DENIED pada counter transaksi (lastNumber vs lastSequence) berhasil diperbaiki dan terverifikasi realtime lintas 4 peran.' },
  ]);

  addCharcoalBox(s, 0.9, 4.18, 11.53, 2.65, 'Pembagian Tugas Anggota Kelompok (Kelas C)', [
    { text: '1. Alif Farhanul Hakim (257006111089): ', options: { bold: true } },
    { text: 'Core Pure Java OOP, integrasi Firebase Auth & Firestore (Mappers & Rules), UI Material 3, dan 18 JUnit Tests.\n' },
    { text: '2. Acep Hermawan (257006111082): ', options: { bold: true } },
    { text: 'OOA, aturan bisnis triase klinis & Use Case Scenario, pengujian live perangkat Android, dan Laporan Proyek.\n' },
    { text: '3. Bimbim Dany Saputra (257006111077): ', options: { bold: true } },
    { text: 'OOD, Conceptual/Design Class Diagram, Sequence & Activity Diagram, validasi pengujian, dan Slide Presentasi.' },
  ]);
}

// =========================================================================
// SLIDE 14 — KESIMPULAN & THANK YOU (Reference Page 18 Signature Style!)
// =========================================================================
{
  const s = pptx.addSlide();
  addTopRule(s);

  addCharcoalBox(s, 0.9, 1.05, 11.53, 2.35, 'Kesimpulan', [
    { text: '1. SmartIGD ', options: { bold: true } },
    { text: 'menerapkan OOA, OOD, dan 4 pilar OOP Java secara eksplisit pada arsitektur Pure Java Core.\n' },
    { text: '2. PriorityQueue + anti-starvation aging + alokasi atomik ', options: { bold: true } },
    { text: 'menjaga keselamatan pasien kritis tanpa starvation maupun partial lock.\n' },
    { text: '3. 18/18 unit test JUnit lulus ', options: { bold: true } },
    { text: 'dan seluruh alur 4 peran terverifikasi live pada Cloud Firestore.' },
  ]);

  // Signature minimalist "Terima Kasih" + Cobalt Blue Dot (exact reference closing!)
  s.addText('Terima Kasih', {
    x: 3.1, y: 4.35, w: 6.4, h: 1.05, align: 'center',
    fontFace: FONT, fontSize: 48, color: C.heading, charSpacing: -1.0,
  });
  s.addShape(pptx.ShapeType.ellipse, {
    x: 8.65, y: 4.38, w: 0.36, h: 0.36, fill: { color: C.blueDot },
  });

  s.addText('Repository: https://github.com/alifconstantine/smartigd-pbo.git', {
    x: 0.9, y: 6.0, w: 11.53, h: 0.4, align: 'center',
    fontFace: FONT, fontSize: 13, color: C.muted,
  });
}

const outPath = path.resolve('UASPBO_KelasC_TemaD18_257006111089_257006111082_257006111077/02_Slide_Presentasi.pptx');
await pptx.writeFile({ fileName: outPath });
console.log('GENERATED EDITORIAL PPTX:', outPath);
