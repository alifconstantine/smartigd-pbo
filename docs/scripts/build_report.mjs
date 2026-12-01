import fs from 'fs';
import path from 'path';
import { execFileSync } from 'child_process';

const CHROME = 'C:\\Program Files\\Google\\Chrome\\Application\\chrome.exe';
const BUNDLE_DIR = path.resolve('UASPBO_KelasC_TemaD18_257006111089_257006111082_257006111077');
fs.mkdirSync(BUNDLE_DIR, { recursive: true });

function imgDataUri(relPath) {
  const abs = path.resolve(relPath);
  const ext = path.extname(abs).toLowerCase().replace('.', '');
  const mime = ext === 'png' ? 'image/png' : 'image/jpeg';
  const b64 = fs.readFileSync(abs).toString('base64');
  return `data:${mime};base64,${b64}`;
}

const logoUnsil = imgDataUri('docs/assets/logounsil.png');
const dUC = imgDataUri('docs/diagrams/01_use_case_diagram.png');
const dConc = imgDataUri('docs/diagrams/02_conceptual_class_diagram.png');
const dDes = imgDataUri('docs/diagrams/03_design_class_diagram.png');
const dSeq1 = imgDataUri('docs/diagrams/04_seq_registrasi_triase.png');
const dSeq2 = imgDataUri('docs/diagrams/05_seq_alokasi_atomik.png');
const dSeq3 = imgDataUri('docs/diagrams/06_seq_selesai_penanganan.png');
const dAct1 = imgDataUri('docs/diagrams/07_activity_triase_eskalasi.png');
const dAct2 = imgDataUri('docs/diagrams/08_activity_alokasi_penanganan.png');

const ssWelcome = imgDataUri('docs/screenshots/WhatsApp Image 2026-11-27 at 19.17.09.jpeg');
const ssGuest = imgDataUri('docs/screenshots/WhatsApp Image 2026-11-27 at 19.17.09 (1).jpeg');
const ssLogin = imgDataUri('docs/screenshots/WhatsApp Image 2026-11-27 at 19.17.09 (2).jpeg');
const ssTriaseQ = imgDataUri('docs/screenshots/WhatsApp Image 2026-11-27 at 19.17.10.jpeg');
const ssTriaseReg = imgDataUri('docs/screenshots/WhatsApp Image 2026-11-27 at 19.17.10 (1).jpeg');
const ssAdminRingkas = imgDataUri('docs/screenshots/WhatsApp Image 2026-11-27 at 19.17.10 (2).jpeg');
const ssAdminRuang = imgDataUri('docs/screenshots/WhatsApp Image 2026-11-27 at 19.17.11.jpeg');
const ssAdminStaf = imgDataUri('docs/screenshots/WhatsApp Image 2026-11-27 at 19.17.11 (1).jpeg');
const ssDokterAktif = imgDataUri('docs/screenshots/WhatsApp Image 2026-11-27 at 19.17.11 (2).jpeg');
const ssDokterSelesai = imgDataUri('docs/screenshots/WhatsApp Image 2026-11-27 at 19.17.12.jpeg');

const html = `<!DOCTYPE html>
<html lang="id">
<head>
<meta charset="UTF-8">
<title>01_Laporan_Project — SmartIGD (Tema D18)</title>
<style>
  @page {
    size: A4;
    margin: 22mm 22mm 22mm 25mm;
    @bottom-right { content: counter(page); font-size: 9.5pt; color: #555; }
  }
  @page :first {
    @bottom-right { content: none; }
  }
  * { box-sizing: border-box; }
  body {
    font-family: 'Times New Roman', Georgia, serif;
    font-size: 11.5pt;
    line-height: 1.55;
    color: #111111;
    margin: 0;
  }
  .cover {
    page-break-after: always;
    text-align: center;
    padding-top: 8mm;
  }
  .cover .label {
    font-size: 13pt;
    font-weight: bold;
    letter-spacing: 0.4px;
    text-transform: uppercase;
  }
  .cover .title {
    margin: 18px auto 12px;
    font-size: 15.5pt;
    font-weight: bold;
    line-height: 1.35;
    max-width: 92%;
  }
  .cover .subtitle {
    font-size: 11.5pt;
    color: #333;
    margin-bottom: 24px;
  }
  .cover img.logo {
    width: 120px;
    height: auto;
    margin: 18px auto 24px;
    display: block;
  }
  .cover .meta {
    font-size: 11.5pt;
    margin-bottom: 12px;
  }
  .cover .author-list {
    width: 360px;
    margin: 0 auto 38px;
    text-align: left;
    font-size: 11.5pt;
    line-height: 1.85;
  }
  .cover .author-row {
    display: flex;
    justify-content: space-between;
    align-items: baseline;
  }
  .cover .author-nim {
    font-variant-numeric: tabular-nums;
  }
  .cover .footer {
    font-size: 12pt;
    font-weight: bold;
    line-height: 1.5;
    margin-top: 24px;
  }
  h1 {
    font-size: 14pt;
    text-align: center;
    text-transform: uppercase;
    margin: 0 0 14px;
    page-break-before: always;
    letter-spacing: 0.3px;
  }
  h1.no-break { page-break-before: auto; }
  h2 {
    font-size: 12pt;
    margin: 16px 0 6px;
    page-break-after: avoid;
  }
  h3 {
    font-size: 11.5pt;
    margin: 12px 0 4px;
    page-break-after: avoid;
  }
  p {
    text-align: justify;
    margin: 0 0 9px;
  }
  ul, ol {
    margin: 4px 0 10px 22px;
    padding: 0;
  }
  li { margin-bottom: 4px; text-align: justify; }
  table.data {
    width: 100%;
    border-collapse: collapse;
    margin: 10px 0 14px;
    font-size: 9.8pt;
    line-height: 1.35;
  }
  table.data th, table.data td {
    border: 1px solid #cbd5e1;
    padding: 6px 8px;
    vertical-align: top;
    text-align: left;
  }
  table.data th {
    background: #f3f4f6;
    font-weight: bold;
  }
  .figure {
    margin: 12px 0 16px;
    text-align: center;
    page-break-inside: avoid;
  }
  .figure img {
    max-width: 100%;
    border: 1px solid #e5e7eb;
    border-radius: 4px;
  }
  .caption {
    font-size: 9.5pt;
    color: #374151;
    margin-top: 5px;
    font-style: italic;
  }
  pre.code {
    font-family: Consolas, 'Courier New', monospace;
    font-size: 8.6pt;
    line-height: 1.38;
    background: #f8f9fa;
    border: 1px solid #e5e7eb;
    border-radius: 4px;
    padding: 10px 12px;
    white-space: pre-wrap;
    margin: 8px 0 12px;
    page-break-inside: avoid;
  }
  code {
    font-family: Consolas, 'Courier New', monospace;
    font-size: 9.8pt;
    background: #f3f4f6;
    padding: 1px 4px;
    border-radius: 3px;
  }
  .ss-grid {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 10px;
    margin: 10px 0 14px;
    page-break-inside: avoid;
  }
  .ss-grid-2 {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 14px;
    margin: 10px 0 14px;
    page-break-inside: avoid;
  }
  .ss-item {
    text-align: center;
    border: 1px solid #e5e7eb;
    border-radius: 6px;
    padding: 6px;
    background: #fafafa;
  }
  .ss-item img {
    width: 100%;
    max-height: 250px;
    object-fit: contain;
    border-radius: 4px;
  }
  .ss-item .cap {
    font-size: 8.8pt;
    color: #374151;
    margin-top: 5px;
  }
  .toc {
    page-break-after: always;
  }
  .toc-list {
    list-style: none;
    margin: 14px 0 0;
    padding: 0;
  }
  .toc-item {
    display: flex;
    align-items: baseline;
    font-size: 10.5pt;
    line-height: 1.42;
    margin: 2px 0;
  }
  .toc-item.chapter {
    font-weight: bold;
    margin-top: 8px;
  }
  .toc-item.sub {
    padding-left: 22px;
    font-weight: normal;
  }
  .toc-title {
    white-space: nowrap;
  }
  .toc-dots {
    flex: 1;
    border-bottom: 1px dotted #6b7280;
    margin: 0 8px 3px;
    min-width: 16px;
  }
  .toc-page {
    font-variant-numeric: tabular-nums;
    text-align: right;
    min-width: 22px;
  }
</style>
</head>
<body>

<!-- HALAMAN JUDUL -->
<div class="cover">
  <div class="label">Laporan Proyek Ujian Akhir Semester</div>
  <div class="label" style="font-size:11.5pt; font-weight:normal; margin-top:4px;">Mata Kuliah Pemrograman Berorientasi Objek (3 SKS)</div>

  <div class="title">SMARTIGD: SMART HOSPITAL EMERGENCY QUEUE SYSTEM BERBASIS ANDROID NATIVE JAVA DAN CLOUD FIRESTORE</div>
  <div class="subtitle">Tema D18 &bull; Kelas C &bull; Dosen Pengampu: Rohmat Gunawan, M.T.</div>

  <img class="logo" src="${logoUnsil}" alt="Logo Universitas Siliwangi" />

  <div class="meta">Disusun Oleh:</div>
  <div class="author-list">
    <div class="author-row"><span class="author-name">Alif Farhanul Hakim</span><span class="author-nim">257006111089</span></div>
    <div class="author-row"><span class="author-name">Acep Hermawan</span><span class="author-nim">257006111082</span></div>
    <div class="author-row"><span class="author-name">Bimbim Dany Saputra</span><span class="author-nim">257006111077</span></div>
  </div>

  <div class="footer">
    PROGRAM STUDI INFORMATIKA<br>
    FAKULTAS TEKNIK<br>
    UNIVERSITAS SILIWANGI<br>
    SEMESTER GANJIL TAHUN AKADEMIK 2026/2027
  </div>
</div>

<!-- DAFTAR ISI -->
<div class="toc">
  <h1 class="no-break">Daftar Isi</h1>
  <ul class="toc-list">
    <li class="toc-item chapter"><span class="toc-title">DAFTAR ISI</span><span class="toc-dots"></span><span class="toc-page">2</span></li>

    <li class="toc-item chapter"><span class="toc-title">BAB I &ndash; PENDAHULUAN</span><span class="toc-dots"></span><span class="toc-page">3</span></li>
    <li class="toc-item sub"><span class="toc-title">1.1 Latar Belakang</span><span class="toc-dots"></span><span class="toc-page">3</span></li>
    <li class="toc-item sub"><span class="toc-title">1.2 Rumusan Masalah</span><span class="toc-dots"></span><span class="toc-page">3</span></li>
    <li class="toc-item sub"><span class="toc-title">1.3 Tujuan Pengembangan</span><span class="toc-dots"></span><span class="toc-page">3</span></li>
    <li class="toc-item sub"><span class="toc-title">1.4 Batasan dan Asumsi</span><span class="toc-dots"></span><span class="toc-page">3</span></li>

    <li class="toc-item chapter"><span class="toc-title">BAB II &ndash; OBJECT-ORIENTED ANALYSIS (OOA)</span><span class="toc-dots"></span><span class="toc-page">5</span></li>
    <li class="toc-item sub"><span class="toc-title">2.1 Identifikasi Aktor</span><span class="toc-dots"></span><span class="toc-page">5</span></li>
    <li class="toc-item sub"><span class="toc-title">2.2 Aturan Bisnis</span><span class="toc-dots"></span><span class="toc-page">5</span></li>
    <li class="toc-item sub"><span class="toc-title">2.3 Kebutuhan Fungsional dan Nonfungsional</span><span class="toc-dots"></span><span class="toc-page">5</span></li>
    <li class="toc-item sub"><span class="toc-title">2.4 Use Case Diagram dan Use Case Scenario</span><span class="toc-dots"></span><span class="toc-page">7</span></li>
    <li class="toc-item sub"><span class="toc-title">2.5 Kelas Konseptual dan Conceptual Class Diagram</span><span class="toc-dots"></span><span class="toc-page">8</span></li>

    <li class="toc-item chapter"><span class="toc-title">BAB III &ndash; OBJECT-ORIENTED DESIGN (OOD)</span><span class="toc-dots"></span><span class="toc-page">9</span></li>
    <li class="toc-item sub"><span class="toc-title">3.1 Design Class Diagram</span><span class="toc-dots"></span><span class="toc-page">9</span></li>
    <li class="toc-item sub"><span class="toc-title">3.2 Spesifikasi Kelas Utama</span><span class="toc-dots"></span><span class="toc-page">9</span></li>
    <li class="toc-item sub"><span class="toc-title">3.3 Sequence Diagram dan Activity Diagram</span><span class="toc-dots"></span><span class="toc-page">11</span></li>
    <li class="toc-item sub"><span class="toc-title">3.4 Perancangan Antarmuka Aplikasi</span><span class="toc-dots"></span><span class="toc-page">13</span></li>
    <li class="toc-item sub"><span class="toc-title">3.5 Perancangan Penyimpanan Data (Cloud Firestore)</span><span class="toc-dots"></span><span class="toc-page">13</span></li>

    <li class="toc-item chapter"><span class="toc-title">BAB IV &ndash; OBJECT-ORIENTED PROGRAMMING (OOP)</span><span class="toc-dots"></span><span class="toc-page">15</span></li>
    <li class="toc-item sub"><span class="toc-title">4.1 Struktur Package dan Pemisahan Pure Java Core</span><span class="toc-dots"></span><span class="toc-page">15</span></li>
    <li class="toc-item sub"><span class="toc-title">4.2 Penerapan 4 Pilar OOP</span><span class="toc-dots"></span><span class="toc-page">15</span></li>
    <li class="toc-item sub"><span class="toc-title">4.3 Penerapan Association, Aggregation, dan Composition</span><span class="toc-dots"></span><span class="toc-page">16</span></li>
    <li class="toc-item sub"><span class="toc-title">4.4 Collections, Exception Handling, dan Algoritma Antrean Cerdas</span><span class="toc-dots"></span><span class="toc-page">16</span></li>
    <li class="toc-item sub"><span class="toc-title">4.5 Hasil Implementasi Antarmuka Aplikasi</span><span class="toc-dots"></span><span class="toc-page">16</span></li>

    <li class="toc-item chapter"><span class="toc-title">BAB V &ndash; PENGUJIAN DAN PEMBAHASAN</span><span class="toc-dots"></span><span class="toc-page">18</span></li>
    <li class="toc-item sub"><span class="toc-title">5.1 Strategi Pengujian</span><span class="toc-dots"></span><span class="toc-page">18</span></li>
    <li class="toc-item sub"><span class="toc-title">5.2 Hasil Pengujian 18 Skenario JUnit</span><span class="toc-dots"></span><span class="toc-page">18</span></li>
    <li class="toc-item sub"><span class="toc-title">5.3 Pembahasan Hasil Pengujian</span><span class="toc-dots"></span><span class="toc-page">19</span></li>

    <li class="toc-item chapter"><span class="toc-title">BAB VI &ndash; KESIMPULAN DAN SARAN</span><span class="toc-dots"></span><span class="toc-page">20</span></li>
    <li class="toc-item sub"><span class="toc-title">6.1 Kesimpulan</span><span class="toc-dots"></span><span class="toc-page">20</span></li>
    <li class="toc-item sub"><span class="toc-title">6.2 Saran Pengembangan</span><span class="toc-dots"></span><span class="toc-page">20</span></li>

    <li class="toc-item chapter"><span class="toc-title">DAFTAR PUSTAKA</span><span class="toc-dots"></span><span class="toc-page">21</span></li>

    <li class="toc-item chapter"><span class="toc-title">LAMPIRAN</span><span class="toc-dots"></span><span class="toc-page">22</span></li>
    <li class="toc-item sub"><span class="toc-title">Lampiran 1 &ndash; Tautan Repository Source Code</span><span class="toc-dots"></span><span class="toc-page">22</span></li>
    <li class="toc-item sub"><span class="toc-title">Lampiran 2 &ndash; Pembagian Tugas Anggota Kelompok</span><span class="toc-dots"></span><span class="toc-page">22</span></li>
  </ul>
</div>

<!-- BAB I -->
<h1>BAB I<br>PENDAHULUAN</h1>

<h2>1.1 Latar Belakang</h2>
<p>Instalasi Gawat Darurat (IGD) menerima pasien dengan tingkat kegawatan yang berbeda dalam waktu bersamaan. Pencatatan antrean yang hanya mengandalkan urutan kedatangan (FIFO) berisiko menunda penanganan pasien kritis seperti henti napas atau nyeri dada akut. Sebaliknya, antrean yang hanya melihat warna triase tanpa memperhitungkan lama tunggu berpotensi membuat pasien kategori semi-darurat menunggu terlalu lama tanpa kepastian (<em>starvation</em>).</p>
<p>Selain urutan pasien, penanganan IGD bergantung pada ketersediaan tiga sumber daya sekaligus: dokter jaga sesuai spesialisasi, ruang pemeriksaan yang sesuai tingkat kegawatan (Resusitasi, Tindakan, atau Observasi), serta peralatan medis seperti monitor EKG, oksigen, ventilator, dan defibrillator. Ketika salah satu sumber daya tidak tersedia, pencatatan manual kerap menyebabkan bentrok jadwal atau ruang lupa disterilisasi setelah dipakai. Di sisi lain, keluarga pasien di ruang tunggu sering tidak mengetahui posisi antrean maupun ruang penanganan tanpa mengganggu meja perawat.</p>
<p>Berdasarkan tema <strong>D18 (Smart Hospital Emergency Queue System)</strong>, kami merancang dan membangun aplikasi Android native berbahasa Java bernama <strong>SmartIGD</strong> yang terhubung ke Firebase Authentication dan Cloud Firestore. Seluruh logika domain dipisahkan ke dalam paket Pure Java agar prinsip Object-Oriented Analysis (OOA), Object-Oriented Design (OOD), dan Object-Oriented Programming (OOP) dapat diterapkan secara terukur dan diuji secara otomatis dengan JUnit.</p>

<h2>1.2 Rumusan Masalah</h2>
<ol>
  <li>Bagaimana memodelkan entitas pengguna, pasien, ruang pemeriksaan, fasilitas medis, tiket antrean, dan alokasi penanganan IGD ke dalam struktur berorientasi objek yang menerapkan Encapsulation, Abstraction, Inheritance, dan Polymorphism?</li>
  <li>Bagaimana menentukan urutan prioritas antrean pasien berdasarkan warna triase, waktu kedatangan, dan mekanisme <em>anti-starvation aging</em> tanpa pernah menggeser pasien kritis (Merah)?</li>
  <li>Bagaimana mengalokasikan dokter, ruang pemeriksaan, dan alat medis secara atomik serta membebaskannya kembali saat penanganan selesai?</li>
  <li>Bagaimana menyediakan pemantauan status tiket bagi pasien dan keluarga secara aman tanpa membuka data rekam medis sensitif?</li>
</ol>

<h2>1.3 Tujuan Pengembangan</h2>
<ol>
  <li>Menghasilkan dokumentasi analisis (OOA) dan perancangan (OOD) lengkap untuk sistem antrean IGD.</li>
  <li>Mengimplementasikan aplikasi mobile Android Native berbasis Java (<strong>SmartIGD</strong>) dengan backend realtime Cloud Firestore dan autentikasi berbasis peran (Admin, Triase, Dokter) serta akses tamu terverifikasi PIN 4 digit untuk Pasien/Keluarga.</li>
  <li>Memverifikasi seluruh aturan bisnis, koleksi (<code>PriorityQueue</code>, <code>ArrayList</code>, <code>HashMap</code>), pengecualian khusus (<em>custom exceptions</em>), dan simulasi lonjakan pasien melalui minimal 10 skenario pengujian otomatis.</li>
</ol>

<h2>1.4 Batasan dan Asumsi</h2>
<ul>
  <li>Aplikasi dikembangkan untuk platform Android (minimal API 24 / Android 7.0) menggunakan bahasa Java dan Material Components 3.</li>
  <li>Akun staf (Admin, Petugas Triase, Dokter) tidak menggunakan form registrasi mandiri karena dibuat langsung oleh pengelola sistem rumah sakit pada Firebase Authentication dan koleksi <code>users/{uid}</code>.</li>
  <li>Pasien atau keluarga tidak perlu membuat akun; pemantauan tiket dilakukan memakai nomor tiket (misal <code>IGD-001</code>) dan kode verifikasi 4 digit yang tercetak saat registrasi triase.</li>
  <li>Ruang Resusitasi dan Ruang Tindakan otomatis masuk status <code>STERILISASI</code> setelah penanganan selesai dan baru kembali <code>KOSONG</code> setelah dikonfirmasi Admin IGD, sedangkan Ruang Observasi langsung kembali <code>KOSONG</code>.</li>
</ul>

<!-- BAB II -->
<h1>BAB II<br>OBJECT-ORIENTED ANALYSIS (OOA)</h1>

<h2>2.1 Identifikasi Aktor</h2>
<table class="data">
  <thead>
    <tr><th style="width:150px;">Aktor</th><th>Tanggung Jawab Utama dalam Sistem</th></tr>
  </thead>
  <tbody>
    <tr><td><strong>Pasien / Keluarga (Guest)</strong></td><td>Memantau status tiket, warna triase, posisi antrean, estimasi waktu tunggu, serta nama dokter dan ruang setelah dipanggil menggunakan nomor tiket dan PIN 4 digit tanpa login.</td></tr>
    <tr><td><strong>Petugas Triase</strong></td><td>Mendaftarkan pasien baru, mencatat 6 parameter tanda vital, menerima atau mengubah rekomendasi prioritas, melihat antrean terurut otomatis, melakukan eskalasi jika kondisi pasien memburuk, dan memicu alokasi otomatis.</td></tr>
    <tr><td><strong>Dokter IGD</strong></td><td>Mengatur status jaga (Tersedia/Istirahat), melihat detail pasien aktif beserta ruang dan alat medis yang digunakan, mencatat diagnosis dan tindakan, menyelesaikan penanganan (Pulang/Rawat Inap/Dirujuk), serta melihat riwayat pasien.</td></tr>
    <tr><td><strong>Admin / Koordinator IGD</strong></td><td>Memantau dashboard okupansi realtime, menambah dan mengelola ruang pemeriksaan (termasuk konfirmasi selesai sterilisasi), mengelola alat medis (tambah/perawatan), mengatur status aktif staf, dan menjalankan panel simulasi lonjakan pasien.</td></tr>
  </tbody>
</table>

<h2>2.2 Aturan Bisnis</h2>
<ol>
  <li><strong>Rekomendasi Triase Klinis:</strong> Pasien direkomendasikan <strong>MERAH</strong> jika kesadaran <code>PAIN</code>/<code>UNRESPONSIVE</code>, SpO<sub>2</sub> &lt; 90%, sistolik &lt; 80 atau &gt; 200 mmHg, atau detak jantung &lt; 45 atau &gt; 140 bpm. Pasien direkomendasikan <strong>KUNING</strong> jika kesadaran <code>VOICE</code>, SpO<sub>2</sub> 90&ndash;94%, sistolik 80&ndash;89 atau 160&ndash;200 mmHg, detak jantung 110&ndash;140 bpm, atau suhu &ge; 39,0&deg;C / &lt; 35,5&deg;C. Kondisi di luar itu direkomendasikan <strong>HIJAU</strong>.</li>
  <li><strong>Skor Prioritas dan Anti-Starvation Aging:</strong>
    <ul>
      <li><code>MERAH</code>: skor = <code>1000 + (15 &times; menitMenunggu)</code> tanpa batas atas, sehingga pasien kritis tidak pernah disalip pasien non-Merah.</li>
      <li><code>KUNING</code>: skor = <code>500 + min(450, 8 &times; menitMenunggu)</code> dengan batas maksimum 950.</li>
      <li><code>HIJAU</code>: skor = <code>100 + min(450, 6 &times; menitMenunggu)</code> dengan batas maksimum 550. Setelah menunggu lebih dari ~67 menit, pasien Hijau dapat naik di atas pasien Kuning yang baru datang agar tidak mengalami <em>starvation</em>.</li>
      <li>Jika dua tiket memiliki skor sama, tiket dengan <code>waktuKedatanganMillis</code> lebih awal dipanggil terlebih dahulu (FIFO).</li>
    </ul>
  </li>
  <li><strong>Alokasi Atomik Sumber Daya:</strong> Pasien Merah membutuhkan <code>RuangResusitasi</code> beserta alat wajib (<code>MONITOR_EKG</code> dan <code>OKSIGEN</code>); pasien Kuning membutuhkan <code>RuangTindakan</code> beserta <code>OKSIGEN</code>; pasien Hijau diarahkan ke <code>RuangObservasi</code> (atau fallback ke <code>RuangTindakan</code> jika observasi penuh). Jika dokter, ruang, atau alat wajib tidak tersedia, sistem membatalkan seluruh alokasi (tanpa <em>partial lock</em>) dan melempar <code>ResourceNotAvailableException</code>.</li>
  <li><strong>Privasi Data Tamu:</strong> Koleksi <code>patients</code> dan <code>tickets</code> tertutup bagi pengguna yang belum login. Tamu hanya diperbolehkan membaca satu dokumen spesifik pada <code>public_ticket_status/{nomorTiket}</code> dengan nama pasien tersamarkan (contoh: <code>Budi Santoso</code> menjadi <code>B*** S***</code>) dan validasi PIN 4 digit.</li>
</ol>

<h2>2.3 Kebutuhan Fungsional dan Nonfungsional</h2>
<h3>Kebutuhan Fungsional (10 Butir)</h3>
<ol>
  <li><strong>KF-01:</strong> Sistem menyediakan autentikasi Email/Password berbasis peran (Admin, Triase, Dokter) dengan pengalihan otomatis ke layar sesuai peran.</li>
  <li><strong>KF-02:</strong> Petugas Triase dapat mendaftarkan pasien baru lengkap dengan identitas, keluhan, dan 6 tanda vital serta memperoleh nomor tiket atomik (<code>IGD-001</code>, dst.) dan PIN 4 digit.</li>
  <li><strong>KF-03:</strong> Sistem menghitung rekomendasi warna triase otomatis dari tanda vital dan mengizinkan override oleh petugas medis.</li>
  <li><strong>KF-04:</strong> Sistem menampilkan daftar antrean terurut otomatis berdasarkan skor prioritas dinamis dan menyediakan filter warna (Semua, Merah, Kuning, Hijau).</li>
  <li><strong>KF-05:</strong> Petugas Triase dapat melakukan eskalasi prioritas pasien yang kondisinya memburuk, memicu pengurutan ulang (<em>reheap</em>) dan mencatat riwayat eskalasi.</li>
  <li><strong>KF-06:</strong> Petugas Triase dan Admin dapat memicu alokasi otomatis atomik untuk memasangkan pasien teratas dengan dokter, ruang, dan alat medis yang kompatibel.</li>
  <li><strong>KF-07:</strong> Dokter dapat mengubah status jaga (Tersedia/Istirahat), memantau pasien aktif, mencatat diagnosis/tindakan, menyelesaikan penanganan (Pulang/Rawat Inap/Dirujuk), dan melihat riwayat pasien.</li>
  <li><strong>KF-08:</strong> Admin dapat memantau statistik okupansi realtime, menambah ruang pemeriksaan, mengonfirmasi selesai sterilisasi ruang, menambah dan mengubah status perawatan alat medis, serta mengaktifkan/menonaktifkan akun staf.</li>
  <li><strong>KF-09:</strong> Admin dapat menjalankan simulasi lonjakan pasien (1&ndash;50 pasien acak) untuk menguji antrean cerdas dan mendeteksi <em>bottleneck</em> sumber daya.</li>
  <li><strong>KF-10:</strong> Pasien atau keluarga dapat memeriksa status tiket secara mandiri menggunakan nomor tiket dan PIN 4 digit.</li>
</ol>

<h3>Kebutuhan Nonfungsional (5 Butir)</h3>
<ol>
  <li><strong>KNF-01 (Keamanan &amp; Privasi):</strong> Firestore Security Rules menerapkan RBAC per peran dan melarang akses <code>list</code> publik pada proyeksi tiket tamu agar data rekam medis tidak dapat diambil pihak luar.</li>
  <li><strong>KNF-02 (Sinkronisasi Realtime):</strong> Perubahan data tiket, ruang, alat, dan alokasi tersinkronisasi lintas perangkat secara langsung melalui <code>SnapshotListener</code> Cloud Firestore.</li>
  <li><strong>KNF-03 (Maintainability &amp; Testability):</strong> Layer domain (<code>model</code>, <code>exception</code>, <code>service</code>, <code>repository.memory</code>) bebas dari impor <code>android.*</code> dan <code>com.google.firebase.*</code> sehingga seluruh unit test JUnit dapat dijalankan cepat di JVM standar.</li>
  <li><strong>KNF-04 (Usability):</strong> Antarmuka menerapkan Material Design 3 (Light dan Dark Mode) dengan palet monokrom sehingga warna triase Merah, Kuning, dan Hijau menjadi fokus utama yang cepat dipindai petugas medis.</li>
  <li><strong>KNF-05 (Keandalan Data):</strong> Penomoran tiket memakai Firestore Transaction pada <code>counters/ticket_sequence</code> untuk mencegah nomor tiket ganda saat transaksi bersamaan.</li>
</ol>

<h2>2.4 Use Case Diagram dan Use Case Scenario</h2>
<div class="figure">
  <img src="${dUC}" alt="Use Case Diagram SmartIGD" />
  <div class="caption">Gambar 2.1 Use Case Diagram Sistem SmartIGD</div>
</div>

<h3>Use Case Scenario 1: Registrasi dan Triase Pasien Baru</h3>
<table class="data">
  <tbody>
    <tr><th style="width:170px;">Aktor</th><td>Petugas Triase</td></tr>
    <tr><th>Prakondisi</th><td>Petugas telah login dengan peran <code>TRIASE</code> aktif.</td></tr>
    <tr><th>Alur Utama</th><td>1. Petugas membuka tab Registrasi.<br>2. Petugas mengisi nama, usia, jenis kelamin, nomor RM, kontak darurat, keluhan, 6 tanda vital, dan tingkat kesadaran (AVPU).<br>3. Petugas menekan <em>Hitung rekomendasi triase</em>; sistem menampilkan rekomendasi (Merah/Kuning/Hijau).<br>4. Petugas menetapkan prioritas final dan menekan <em>Simpan &amp; masukkan antrean</em>.<br>5. Sistem menjalankan transaksi nomor tiket, membangkitkan PIN 4 digit, menyimpan ke Firestore, memperbarui <code>PriorityQueue</code>, dan menyinkronkan <code>public_ticket_status</code>.</td></tr>
    <tr><th>Alur Alternatif</th><td>Jika tanda vital berada di luar batas biologis (misal SpO<sub>2</sub> &gt; 100% atau HR &le; 0), <code>TandaVital</code> melempar <code>InvalidTriageException</code> dan pesan kesalahan ditampilkan ke petugas.</td></tr>
  </tbody>
</table>

<h3>Use Case Scenario 2: Alokasi Otomatis Pasien Teratas</h3>
<table class="data">
  <tbody>
    <tr><th style="width:170px;">Aktor</th><td>Petugas Triase atau Admin IGD</td></tr>
    <tr><th>Prakondisi</th><td>Minimal satu tiket berstatus <code>MENUNGGU</code> berada di <code>PriorityQueue</code>.</td></tr>
    <tr><th>Alur Utama</th><td>1. Petugas menekan <em>Alokasikan pasien teratas</em>.<br>2. <code>EmergencyQueueManager</code> melakukan <em>rebalance</em> skor prioritas berdasarkan waktu saat ini dan mengambil pasien teratas.<br>3. <code>ResourceAllocationService</code> memeriksa ketersediaan Dokter (skor kecocokan spesialisasi tertinggi), Ruang yang kompatibel, dan seluruh Fasilitas wajib.<br>4. Semua resource dikunci secara atomik melalui interface <code>Allocatable</code>, status tiket menjadi <code>DITANGANI</code>, dan proyeksi publik diperbarui dengan nama Dokter serta Ruang.</td></tr>
    <tr><th>Alur Alternatif</th><td>Jika antrean kosong, sistem melempar <code>QueueEmptyException</code>. Jika salah satu resource tidak tersedia, sistem melempar <code>ResourceNotAvailableException</code> tanpa mengunci resource lain.</td></tr>
  </tbody>
</table>

<h3>Use Case Scenario 3: Penyelesaian Penanganan dan Pembebasan Resource</h3>
<table class="data">
  <tbody>
    <tr><th style="width:170px;">Aktor</th><td>Dokter IGD</td></tr>
    <tr><th>Prakondisi</th><td>Dokter memiliki sesi <code>AlokasiPenanganan</code> aktif (<code>DITANGANI</code>).</td></tr>
    <tr><th>Alur Utama</th><td>1. Dokter membuka tab Pasien Aktif dan menekan <em>Selesaikan penanganan</em>.<br>2. Dokter mengisi diagnosis awal, ringkasan tindakan, dan memilih status akhir (Pulang, Rawat Inap, atau Dirujuk) pada BottomSheet.<br>3. Sistem menyimpan <code>CatatanTindakan</code>, mengubah status tiket menjadi <code>SELESAI</code>, dan memanggil <code>bebaskanSemuaResource()</code>.<br>4. Dokter dan alat medis kembali <code>TERSEDIA</code>, sedangkan Ruang Resusitasi/Tindakan berubah menjadi <code>STERILISASI</code>.</td></tr>
    <tr><th>Alur Alternatif</th><td>Jika diagnosis atau tindakan kosong, sistem melempar <code>InvalidTriageException</code> dan sesi tetap aktif.</td></tr>
  </tbody>
</table>

<h3>Use Case Scenario 4: Pemantauan Tiket oleh Pasien / Keluarga</h3>
<table class="data">
  <tbody>
    <tr><th style="width:170px;">Aktor</th><td>Pasien / Keluarga (Guest tanpa login)</td></tr>
    <tr><th>Prakondisi</th><td>Keluarga menerima nomor tiket dan kode verifikasi 4 digit dari meja triase.</td></tr>
    <tr><th>Alur Utama</th><td>1. Pengguna memilih <em>Pantau tiket antrean</em> dari layar Welcome.<br>2. Pengguna memasukkan nomor tiket dan PIN 4 digit lalu menekan <em>Periksa status tiket</em>.<br>3. Sistem membaca satu dokumen <code>public_ticket_status/{nomorTiket}</code> dan mencocokkan PIN.<br>4. Sistem menampilkan inisial pasien, warna triase, status, posisi antrean serta estimasi tunggu (atau nama dokter dan ruang bila sudah ditangani).</td></tr>
    <tr><th>Alur Alternatif</th><td>Jika tiket tidak ditemukan atau PIN tidak cocok, sistem menampilkan pesan kesalahan tanpa membuka informasi pasien lain.</td></tr>
  </tbody>
</table>

<h2>2.5 Kelas Konseptual dan Conceptual Class Diagram</h2>
<p>Hasil analisis domain menghasilkan sembilan kelas konseptual utama: <code>Pasien</code>, <code>TiketAntrean</code>, <code>TandaVital</code>, <code>CatatanTindakan</code>, <code>PetugasTriase</code>, <code>Dokter</code>, <code>RuangPemeriksaan</code>, <code>FasilitasPelayanan</code>, dan <code>AlokasiPenanganan</code>. Hubungan antar entitas domain digambarkan pada Gambar 2.2.</p>
<div class="figure">
  <img src="${dConc}" alt="Conceptual Class Diagram" />
  <div class="caption">Gambar 2.2 Conceptual Class Diagram Domain IGD</div>
</div>

<!-- BAB III -->
<h1>BAB III<br>OBJECT-ORIENTED DESIGN (OOD)</h1>

<h2>3.1 Design Class Diagram</h2>
<p>Design Class Diagram pada Gambar 3.1 merinci seluruh kelas inti yang diimplementasikan di paket <code>model</code>, <code>service</code>, dan <code>repository</code> beserta visibilitas atribut, tanda tangan method, serta notasi relasi UML (<em>Inheritance</em>, <em>Implementation</em>, <em>Composition</em>, <em>Aggregation</em>, dan <em>Association</em>).</p>
<div class="figure">
  <img src="${dDes}" alt="Design Class Diagram SmartIGD" />
  <div class="caption">Gambar 3.1 Design Class Diagram Core OOP SmartIGD</div>
</div>

<h2>3.2 Spesifikasi Kelas Utama</h2>
<table class="data">
  <thead>
    <tr><th style="width:155px;">Kelas / Interface</th><th style="width:95px;">Tipe</th><th>Atribut Utama (<code>private</code>)</th><th>Method Utama (<code>public</code>)</th></tr>
  </thead>
  <tbody>
    <tr><td><code>Prioritizable</code></td><td>Interface</td><td>&ndash;</td><td><code>hitungSkorPrioritas(long)</code>, <code>hitungSkorPrioritas()</code>, <code>getPrioritas()</code></td></tr>
    <tr><td><code>Allocatable</code></td><td>Interface</td><td>&ndash;</td><td><code>isTersedia()</code>, <code>alokasikan(String)</code>, <code>bebaskan()</code>, <code>getRingkasanResource()</code></td></tr>
    <tr><td><code>Repository&lt;T,ID&gt;</code></td><td>Interface</td><td>&ndash;</td><td><code>save(T)</code>, <code>findById(ID)</code>, <code>findAll()</code>, <code>deleteById(ID)</code></td></tr>
    <tr><td><code>User</code></td><td>Abstract Class</td><td><code>uid</code>, <code>namaLengkap</code>, <code>email</code>, <code>aktif</code></td><td><code>getRole()*</code>, <code>getHakAkses()*</code>, <code>getDashboardSummary()*</code>, <code>canManageResources()</code></td></tr>
    <tr><td><code>AdminIGD</code></td><td>Subclass <code>User</code></td><td><code>nipKoordinator</code></td><td>Override <code>getRole()</code>, <code>canManageResources()</code>, <code>canAllocatePatient()</code></td></tr>
    <tr><td><code>PetugasTriase</code></td><td>Subclass <code>User</code></td><td><code>strPerawat</code>, <code>shiftJaga</code></td><td>Override <code>getRole()</code>, <code>canPerformTriage()</code>, <code>canAllocatePatient()</code></td></tr>
    <tr><td><code>Dokter</code></td><td>Subclass <code>User</code> + <code>Allocatable</code></td><td><code>spesialisasi</code>, <code>statusDokter</code>, <code>tiketAktifId</code></td><td><code>ubahStatusJaga()</code>, <code>hitungSkorKecocokan()</code>, <code>alokasikan()</code>, <code>bebaskan()</code></td></tr>
    <tr><td><code>RuangPemeriksaan</code></td><td>Abstract Class + <code>Allocatable</code></td><td><code>idRuang</code>, <code>kodeRuang</code>, <code>namaRuang</code>, <code>statusRuang</code></td><td><code>isCocokUntuk()*</code>, <code>butuhSterilisasiSetelahPakai()*</code>, <code>getFasilitasWajib()*</code>, <code>selesaikanSterilisasi()</code></td></tr>
    <tr><td><code>RuangResusitasi</code>, <code>RuangTindakan</code>, <code>RuangObservasi</code></td><td>Subclasses</td><td><code>kapasitasAlatKritis</code> / <code>mendukungBedahMinor</code> / <code>jumlahBed</code></td><td>Override kecocokan prioritas, durasi dasar (45/25/15 mnt), dan kebutuhan sterilisasi</td></tr>
    <tr><td><code>FasilitasPelayanan</code></td><td>Class + <code>Allocatable</code></td><td><code>idFasilitas</code>, <code>kodeAlat</code>, <code>namaAlat</code>, <code>jenis</code>, <code>status</code></td><td><code>setDalamPerawatan(boolean)</code>, <code>alokasikan(String)</code>, <code>bebaskan()</code></td></tr>
    <tr><td><code>TiketAntrean</code></td><td>Class + <code>Prioritizable</code></td><td><code>idTiket</code>, <code>nomorTiket</code>, <code>kodeVerifikasi</code>, <code>pasien</code>, <code>tandaVital</code>, <code>riwayatEskalasi</code>, <code>catatanTindakan</code></td><td><code>hitungSkorPrioritas(long)</code>, <code>eskalasiPrioritas(...)</code>, <code>tandaiDitangani(...)</code>, <code>selesaikan(...)</code>, <code>restore(...)</code></td></tr>
    <tr><td><code>AlokasiPenanganan</code></td><td>Class</td><td><code>idAlokasi</code>, <code>tiket</code>, <code>dokter</code>, <code>ruang</code>, <code>daftarFasilitas</code>, <code>aktif</code></td><td><code>bebaskanSemuaResource(long)</code> (iterasi polimorfik <code>Allocatable</code>)</td></tr>
    <tr><td><code>EmergencyQueueManager</code></td><td>Service</td><td><code>antrean (PriorityQueue)</code>, <code>indeksNomorTiket (HashMap)</code></td><td><code>daftarkanTiket()</code>, <code>ambilPasienBerikutnya()</code>, <code>eskalasiTiket()</code>, <code>syncFromSnapshot()</code></td></tr>
    <tr><td><code>ResourceAllocationService</code></td><td>Service</td><td><code>queueManager</code>, <code>dataRepository</code>, <code>waitingTimeEstimator</code></td><td>Overloaded <code>alokasikanPasienBerikutnya(...)</code>, <code>selesaikanPenanganan(...)</code>, <code>selesaikanSterilisasiRuang(...)</code></td></tr>
  </tbody>
</table>

<h2>3.3 Sequence Diagram dan Activity Diagram</h2>
<div class="figure">
  <img src="${dSeq1}" alt="Sequence Diagram 1" />
  <div class="caption">Gambar 3.2 Sequence Diagram 1 &ndash; Registrasi dan Rekomendasi Triase Pasien</div>
</div>
<div class="figure">
  <img src="${dSeq2}" alt="Sequence Diagram 2" />
  <div class="caption">Gambar 3.3 Sequence Diagram 2 &ndash; Alokasi Otomatis Atomik Resource IGD</div>
</div>
<div class="figure">
  <img src="${dSeq3}" alt="Sequence Diagram 3" />
  <div class="caption">Gambar 3.4 Sequence Diagram 3 &ndash; Penyelesaian Penanganan dan Pembebasan Resource</div>
</div>
<div class="figure">
  <img src="${dAct1}" alt="Activity Diagram 1" />
  <div class="caption">Gambar 3.5 Activity Diagram 1 &ndash; Alur Registrasi Triase dan Eskalasi Prioritas</div>
</div>
<div class="figure">
  <img src="${dAct2}" alt="Activity Diagram 2" />
  <div class="caption">Gambar 3.6 Activity Diagram 2 &ndash; Alur Alokasi Sumber Daya dan Penanganan Dokter</div>
</div>

<h2>3.4 Perancangan Antarmuka Aplikasi</h2>
<p>Antarmuka SmartIGD dirancang mengikuti Material Design 3 untuk Android Views XML dengan palet monokrom (terinspirasi sistem desain Cal.com) yang mendukung Light Mode dan Dark Mode secara otomatis. Warna kromatik dibatasi hanya untuk indikator klinis (Merah <code>#EF4444</code>, Kuning <code>#F59E0B</code>, Hijau <code>#10B981</code>, dan Ungu Sterilisasi <code>#8B5CF6</code>) agar prioritas pasien langsung terbaca tanpa gangguan visual.</p>
<p>Navigasi antar tab pada peran Triase, Dokter, dan Admin menggunakan komponen kustom <code>FloatingPillNavBar</code> berbentuk pil melayang dengan indikator aktif yang berpindah menggunakan <code>OvershootInterpolator</code>. Seluruh form pilihan menggunakan <code>ExposedDropdownMenu</code>, <code>MaterialButtonToggleGroup</code>, dan <code>BottomSheetDialog</code>, serta seluruh angka tanda vital dan nomor tiket menggunakan <code>fontFeatureSettings="tnum"</code> agar kolom angka sejajar.</p>

<h2>3.5 Perancangan Penyimpanan Data (Cloud Firestore)</h2>
<p>Data persisten disimpan pada Cloud Firestore project <code>pbo-project-5c905</code> dengan delapan koleksi utama. Agar prinsip enkapsulasi domain tidak rusak oleh konstruktor kosong publik milik deserialisasi otomatis SDK, konversi <code>Map&lt;String, Object&gt;</code> ke objek domain ditangani oleh kelas <code>FirestoreMappers</code> bersama <code>UserFactory</code>, <code>RuangFactory</code>, dan <code>TiketAntrean.restore(...)</code>.</p>
<table class="data">
  <thead>
    <tr><th style="width:155px;">Koleksi</th><th style="width:110px;">Document ID</th><th>Isi Utama</th><th>Aturan Akses (<code>firestore.rules</code>)</th></tr>
  </thead>
  <tbody>
    <tr><td><code>users</code></td><td><code>{uid}</code></td><td>Profil staf, <code>role</code>, status aktif, spesialisasi &amp; status jaga dokter</td><td>Staf aktif read; Admin full write; Dokter/Triase hanya ubah status operasional dokter</td></tr>
    <tr><td><code>patients</code></td><td><code>{idPasien}</code></td><td>Nama, usia, jenis kelamin, no. RM, kontak darurat</td><td>Hanya staf aktif; Guest ditolak penuh</td></tr>
    <tr><td><code>tickets</code></td><td><code>{idTiket}</code></td><td>Nomor tiket, PIN 4 digit, <code>tandaVital</code>, keluhan, prioritas, <code>riwayatEskalasi</code>, <code>catatanTindakan</code></td><td>Staf aktif read; Triase/Admin write; Dokter hanya selesaikan tiket miliknya</td></tr>
    <tr><td><code>rooms</code></td><td><code>{idRuang}</code></td><td>Kode, nama, <code>jenisRuang</code>, <code>statusRuang</code>, atribut subclass</td><td>Staf aktif read; Admin CRUD; Triase/Dokter hanya update status operasional</td></tr>
    <tr><td><code>facilities</code></td><td><code>{idFasilitas}</code></td><td>Kode alat, nama, <code>jenis</code>, <code>status</code></td><td>Staf aktif read; Admin CRUD; Triase/Dokter hanya update status operasional</td></tr>
    <tr><td><code>allocations</code></td><td><code>{idAlokasi}</code></td><td>Relasi tiket, dokter, ruang, daftar alat, waktu mulai/selesai, <code>aktif</code></td><td>Staf aktif read; Triase/Admin create; Dokter tutup alokasinya sendiri</td></tr>
    <tr><td><code>public_ticket_status</code></td><td><code>{nomorTiket}</code></td><td>Proyeksi non-sensitif: inisial tersamarkan, PIN, prioritas, posisi, estimasi, dokter/ruang</td><td>Guest hanya <code>get</code> 1 dokumen spesifik (<code>list</code> dilarang); write khusus staf aktif</td></tr>
    <tr><td><code>counters</code></td><td><code>ticket_sequence</code></td><td><code>lastSequence</code> untuk nomor tiket atomik <code>IGD-001</code>, dst.</td><td>Triase dan Admin via Firestore Transaction</td></tr>
  </tbody>
</table>

<!-- BAB IV -->
<h1>BAB IV<br>OBJECT-ORIENTED PROGRAMMING (OOP)</h1>

<h2>4.1 Struktur Package dan Pemisahan Pure Java Core</h2>
<p>Kode sumber berada pada root package <code>id.ac.unsil.pbo.smartigd</code> dan dibagi menjadi enam layer: <code>model</code> (31 kelas dan enum domain), <code>exception</code> (6 kelas custom exception), <code>service</code> (8 kelas logika bisnis dan simulasi), <code>repository</code> (kontrak generik, implementasi <code>memory</code> untuk JUnit, dan implementasi <code>firebase</code> untuk produksi), <code>viewmodel</code> (5 kelas ViewModel berbasis <code>LiveData</code> dan <code>ServiceLocator</code>), serta <code>ui</code> (6 Activity Material 3 dan komponen <code>FloatingPillNavBar</code>). Seluruh paket <code>model</code>, <code>exception</code>, <code>service</code>, dan <code>repository.memory</code> tidak mengimpor satu pun kelas <code>android.*</code> maupun <code>com.google.firebase.*</code>.</p>

<h2>4.2 Penerapan 4 Pilar OOP</h2>
<h3>1. Encapsulation</h3>
<p>Seluruh atribut domain dideklarasikan <code>private</code>. Validasi dijalankan di constructor dan setter; misalnya <code>TandaVital</code> menolak detak jantung di luar 1&ndash;260 bpm, SpO<sub>2</sub> di luar 40&ndash;100%, atau diastolik &ge; sistolik dengan melempar <code>InvalidTriageException</code>. Getter koleksi seperti <code>getRiwayatEskalasi()</code> dan <code>getDaftarFasilitas()</code> mengembalikan <code>Collections.unmodifiableList(...)</code> agar state internal tidak dapat dimodifikasi dari luar.</p>

<h3>2. Abstraction</h3>
<p>Abstraksi diwujudkan melalui dua abstract class (<code>User</code> dan <code>RuangPemeriksaan</code>) serta tiga interface (<code>Prioritizable</code>, <code>Allocatable</code>, dan <code>Repository&lt;T, ID&gt;</code>). Dengan <code>Allocatable</code>, layanan alokasi dan kelas <code>AlokasiPenanganan</code> tidak perlu membedakan prosedur penguncian maupun pembebasan antara dokter, ruang, dan alat medis.</p>

<h3>3. Inheritance</h3>
<ul>
  <li><code>User</code> diturunkan menjadi <code>AdminIGD</code>, <code>PetugasTriase</code>, dan <code>Dokter</code> (yang sekaligus mengimplementasikan <code>Allocatable</code>).</li>
  <li><code>RuangPemeriksaan</code> diturunkan menjadi <code>RuangResusitasi</code>, <code>RuangTindakan</code>, dan <code>RuangObservasi</code>.</li>
  <li><code>IgdException</code> diturunkan menjadi <code>InvalidTriageException</code>, <code>ResourceNotAvailableException</code>, <code>QueueEmptyException</code>, <code>DuplicateResourceException</code>, dan <code>UnauthorizedActionException</code>.</li>
</ul>

<h3>4. Polymorphism (Overriding dan Overloading)</h3>
<p><em>Dynamic polymorphism</em> tampak pada <code>UserFactory.fromMap(...)</code> dan <code>RuangFactory.fromMap(...)</code> yang mengembalikan referensi tipe induk (<code>User</code> / <code>RuangPemeriksaan</code>), lalu pemanggilan <code>getHakAkses()</code>, <code>getDashboardSummary()</code>, <code>isCocokUntuk()</code>, <code>butuhSterilisasiSetelahPakai()</code>, dan <code>bebaskan()</code> mengeksekusi perilaku subclass masing-masing. <em>Static polymorphism</em> (method overloading) diterapkan pada <code>ResourceAllocationService.alokasikanPasienBerikutnya(User)</code> untuk alokasi otomatis penuh dan <code>alokasikanPasienBerikutnya(User, String, String, String)</code> untuk alokasi manual.</p>
<pre class="code">// Contoh Polymorphism pada AlokasiPenanganan.java
public void bebaskanSemuaResource(long waktuSelesaiMillis) {
    List&lt;Allocatable&gt; semuaResource = new ArrayList&lt;&gt;();
    semuaResource.add(dokter);
    semuaResource.add(ruang);
    semuaResource.addAll(daftarFasilitas);
    for (Allocatable resource : semuaResource) {
        resource.bebaskan(); // Dokter/Alat -&gt; TERSEDIA; RuangResusitasi/Tindakan -&gt; STERILISASI
    }
    this.waktuSelesaiMillis = waktuSelesaiMillis;
    this.aktif = false;
}</pre>

<h2>4.3 Penerapan Association, Aggregation, dan Composition</h2>
<ul>
  <li><strong>Composition:</strong> <code>TiketAntrean</code> memiliki siklus hidup penuh atas <code>TandaVital</code>, daftar <code>RiwayatEskalasi</code>, dan <code>CatatanTindakan</code>. Data tersebut tidak berdiri sendiri di luar tiket kunjungannya.</li>
  <li><strong>Aggregation:</strong> <code>AlokasiPenanganan</code> mengagregasi <code>Dokter</code>, <code>RuangPemeriksaan</code>, dan daftar <code>FasilitasPelayanan</code>. Saat sesi penanganan berakhir, ketiga sumber daya tetap eksis di rumah sakit dan kembali ke status siap pakai.</li>
  <li><strong>Association:</strong> <code>TiketAntrean</code> berasosiasi dengan <code>Pasien</code> (satu pasien dapat memiliki beberapa kunjungan) dan dicatat oleh <code>PetugasTriase</code>.</li>
</ul>

<h2>4.4 Collections, Exception Handling, dan Algoritma Antrean Cerdas</h2>
<p>Sistem memanfaatkan tiga struktur data Java Collections sesuai perannya: <code>PriorityQueue&lt;TiketAntrean&gt;</code> di <code>EmergencyQueueManager</code> untuk menjaga pasien berskor tertinggi di posisi puncak, <code>HashMap&lt;String, TiketAntrean&gt;</code> untuk pencarian tiket O(1) dan agregasi okupansi per warna triase di <code>DashboardAnalyticsService</code>, serta <code>ArrayList</code> untuk daftar fasilitas, riwayat eskalasi, riwayat penanganan dokter, dan log kejadian simulasi.</p>
<pre class="code">// Contoh perhitungan skor prioritas &amp; anti-starvation aging di PriorityPolicy.java
public static int hitungSkor(PrioritasTriase prioritas, long waktuKedatanganMillis, long nowMillis) {
    long menitMenunggu = Math.max(0L, nowMillis - waktuKedatanganMillis) / 60_000L;
    long bonusAging = menitMenunggu * prioritas.getAgingPerMenit();
    int bonusTerkontrol = (int) Math.min(bonusAging, (long) prioritas.getBatasAgingMaksimal());
    return prioritas.getBobotDasar() + bonusTerkontrol;
}</pre>
<p>Untuk menguji kapasitas IGD saat lonjakan pasien, <code>EmergencySimulationService</code> membangkitkan 1&ndash;50 pasien acak dengan distribusi 20% Merah, 35% Kuning, dan 45% Hijau (mendukung <em>seed</em> deterministik), memicu alokasi otomatis berulang hingga kapasitas penuh, lalu mengembalikan objek <code>HasilSimulasi</code> berisi jumlah teralokasi, sisa antrean, daftar <em>bottleneck</em>, dan log kejadian.</p>

<h2>4.5 Hasil Implementasi Antarmuka Aplikasi</h2>
<p>Seluruh tangkapan layar berikut diambil langsung dari perangkat Android yang terhubung ke Cloud Firestore live (<code>pbo-project-5c905</code>).</p>

<div class="ss-grid">
  <div class="ss-item"><img src="${ssWelcome}" /><div class="cap">Gambar 4.1 Layar Welcome (Sorotan Pasien &amp; Tombol Staf)</div></div>
  <div class="ss-item"><img src="${ssGuest}" /><div class="cap">Gambar 4.2 Pantau Tiket Pasien (Nomor Tiket + PIN 4 Digit)</div></div>
  <div class="ss-item"><img src="${ssLogin}" /><div class="cap">Gambar 4.3 Halaman Login Staf Medis</div></div>
</div>

<div class="ss-grid">
  <div class="ss-item"><img src="${ssTriaseQ}" /><div class="cap">Gambar 4.4 Meja Triase &ndash; Daftar Antrean Prioritas</div></div>
  <div class="ss-item"><img src="${ssTriaseReg}" /><div class="cap">Gambar 4.5 Meja Triase &ndash; Form Registrasi &amp; Tanda Vital</div></div>
  <div class="ss-item"><img src="${ssDokterAktif}" /><div class="cap">Gambar 4.6 Ruang Dokter &ndash; Detail Pasien Aktif</div></div>
</div>

<div class="ss-grid">
  <div class="ss-item"><img src="${ssDokterSelesai}" /><div class="cap">Gambar 4.7 BottomSheet Selesaikan Penanganan Dokter</div></div>
  <div class="ss-item"><img src="${ssAdminRingkas}" /><div class="cap">Gambar 4.8 Koordinator IGD &ndash; Ringkasan Okupansi</div></div>
  <div class="ss-item"><img src="${ssAdminRuang}" /><div class="cap">Gambar 4.9 Koordinator IGD &ndash; Manajemen Ruang &amp; Alat</div></div>
</div>

<div class="ss-grid-2" style="width:55%; margin: 0 auto 14px;">
  <div class="ss-item"><img src="${ssAdminStaf}" /><div class="cap">Gambar 4.10 Koordinator IGD &ndash; Daftar Staf &amp; Monogram</div></div>
  <div class="ss-item" style="display:flex; align-items:center; justify-content:center; text-align:left; padding:12px;">
    <div style="font-size:9.3pt; color:#374151; line-height:1.45;">
      <strong>Ringkasan Sinkronisasi Live:</strong><br>
      Tiket <code>IGD-001</code> yang didaftarkan oleh akun Triase langsung terbaca oleh Guest dengan PIN <code>3259</code>, dialokasikan ke <code>dr. Andi Saputra, Sp.EM</code> di <code>Ruang Tindakan 1</code> beserta <code>Tabung Oksigen Mobile</code>, dan terpantau pada dashboard Koordinator IGD.
    </div>
  </div>
</div>

<!-- BAB V -->
<h1>BAB V<br>PENGUJIAN DAN PEMBAHASAN</h1>

<h2>5.1 Strategi Pengujian</h2>
<p>Pengujian dilakukan dalam dua tahap. Pertama, pengujian unit otomatis (<strong>18 skenario JUnit 4</strong> dalam 6 kelas test) dijalankan pada JVM melalui perintah <code>./gradlew testDebugUnitTest</code> menggunakan <code>InMemoryIgdDataRepository</code> dan <code>TimeProvider</code> yang dapat dikendalikan waktunya secara deterministik. Kedua, pengujian fungsional <em>end-to-end</em> dilakukan langsung pada perangkat Android yang terhubung ke Firebase Authentication dan Cloud Firestore (<code>pbo-project-5c905</code>) untuk memverifikasi autentikasi peran, transaksi nomor tiket, Security Rules, dan sinkronisasi lintas peran.</p>

<h2>5.2 Hasil Pengujian 18 Skenario JUnit</h2>
<table class="data">
  <thead>
    <tr><th style="width:48px;">Kode</th><th style="width:170px;">Skenario Pengujian</th><th>Masukan / Kondisi</th><th>Hasil Diharapkan</th><th style="width:58px;">Status</th></tr>
  </thead>
  <tbody>
    <tr><td>TC-01</td><td>Validasi Enkapsulasi Tanda Vital</td><td>SpO<sub>2</sub>=105%, HR=0, Diastolik &gt; Sistolik</td><td>Melempar <code>InvalidTriageException</code></td><td><strong>LULUS</strong></td></tr>
    <tr><td>TC-02</td><td>Rekomendasi Triase Otomatis</td><td>Tanda vital kritis, gawat, dan stabil</td><td>Menghasilkan MERAH, KUNING, HIJAU akurat</td><td><strong>LULUS</strong></td></tr>
    <tr><td>TC-03</td><td>Masking Privasi Nama Pasien</td><td>Pasien bernama "Budi Santoso"</td><td>Tersamarkan menjadi <code>B*** S***</code></td><td><strong>LULUS</strong></td></tr>
    <tr><td>TC-04</td><td>Urutan <code>PriorityQueue</code></td><td>Pasien datang HIJAU &rarr; KUNING &rarr; MERAH</td><td>Keluar berurutan MERAH &rarr; KUNING &rarr; HIJAU</td><td><strong>LULUS</strong></td></tr>
    <tr><td>TC-05</td><td>Tie-Breaker FIFO Prioritas Sama</td><td>2 pasien KUNING beda waktu kedatangan</td><td>Pasien yang datang lebih awal keluar lebih dulu</td><td><strong>LULUS</strong></td></tr>
    <tr><td>TC-06</td><td>Anti-Starvation Aging &amp; Proteksi Merah</td><td>HIJAU tunggu 80 mnt vs KUNING baru &amp; MERAH baru</td><td>Urutan keluar: MERAH &rarr; HIJAU lama &rarr; KUNING baru</td><td><strong>LULUS</strong></td></tr>
    <tr><td>TC-07</td><td>Eskalasi Prioritas Realtime</td><td>Tiket HIJAU dieskalasi ke MERAH dengan alasan medis</td><td>Langsung naik ke puncak antrean &amp; tercatat di <code>RiwayatEskalasi</code></td><td><strong>LULUS</strong></td></tr>
    <tr><td>TC-08</td><td>Penolakan Nomor Tiket Duplikat</td><td>Mendaftarkan nomor <code>IGD-001</code> dua kali</td><td>Melempar <code>DuplicateResourceException</code></td><td><strong>LULUS</strong></td></tr>
    <tr><td>TC-09</td><td>Alokasi Otomatis Atomik Sukses</td><td>Pasien MERAH + Dokter + Resusitasi + EKG &amp; Oksigen siap</td><td>Semua resource terkunci, status <code>DITANGANI</code>, proyeksi Guest tersinkron</td><td><strong>LULUS</strong></td></tr>
    <tr><td>TC-10</td><td>Rollback saat Resource Penuh</td><td>Pasien MERAH, hanya Ruang Observasi kosong</td><td>Melempar <code>ResourceNotAvailableException</code>; Dokter &amp; alat tetap <code>TERSEDIA</code></td><td><strong>LULUS</strong></td></tr>
    <tr><td>TC-11</td><td>Alokasi saat Antrean Kosong</td><td>Memicu alokasi pada <code>PriorityQueue</code> kosong</td><td>Melempar <code>QueueEmptyException</code></td><td><strong>LULUS</strong></td></tr>
    <tr><td>TC-12</td><td>Selesai Penanganan &amp; Sterilisasi</td><td>Dokter menyelesaikan pasien MERAH (<code>RAWAT_INAP</code>)</td><td>Dokter &amp; alat bebas; Resusitasi jadi <code>STERILISASI</code> lalu <code>KOSONG</code> oleh Admin</td><td><strong>LULUS</strong></td></tr>
    <tr><td>TC-13</td><td>Polimorfisme Factory Role &amp; Ruang</td><td>Konversi map ke <code>AdminIGD</code>, <code>Dokter</code>, 3 subclass Ruang</td><td>Instansiasi tepat, hak akses, kecocokan ruang &amp; durasi (45/25/15 mnt) sesuai</td><td><strong>LULUS</strong></td></tr>
    <tr><td>TC-14</td><td>Otorisasi Peran (RBAC Domain)</td><td>Dokter coba alokasi; Triase coba sterilisasi/simulasi</td><td>Ditolak dengan <code>UnauthorizedActionException</code></td><td><strong>LULUS</strong></td></tr>
    <tr><td>TC-15</td><td>Simulasi Lonjakan 12 Pasien</td><td>Kapasitas 2 dokter, 3 ruang, 3 alat; 12 pasien (seed 2026)</td><td>Teralokasi sesuai kapasitas, bottleneck terdeteksi, estimasi tunggu &ge; 5 mnt</td><td><strong>LULUS</strong></td></tr>
    <tr><td>TC-16</td><td>Mapper Firestore User, Ruang, Guest</td><td>Round-trip <code>toMap</code> &rarr; <code>fromMap</code></td><td>Tipe subclass &amp; seluruh atribut pulih identik tanpa merusak enkapsulasi</td><td><strong>LULUS</strong></td></tr>
    <tr><td>TC-17</td><td>Mapper Firestore Tiket Lengkap</td><td>Tiket dengan eskalasi &amp; catatan tindakan selesai</td><td>Dipulihkan penuh melalui <code>TiketAntrean.restore(...)</code></td><td><strong>LULUS</strong></td></tr>
    <tr><td>TC-18</td><td>Verifikasi PIN 4 Digit Guest</td><td>Input PIN benar (<code>4829</code>) vs salah (<code>0000</code>)</td><td>PIN benar diterima; PIN salah ditolak</td><td><strong>LULUS</strong></td></tr>
  </tbody>
</table>

<h2>5.3 Pembahasan Hasil Pengujian</h2>
<p>Seluruh 18 skenario unit test lulus tanpa kegagalan (<code>18/18 PASSED, 0 failures, 0 errors</code>). Pengujian TC-06 memastikan kebijakan <em>aging</em> menyelesaikan masalah <em>starvation</em> bagi pasien Hijau yang menunggu lama (skor maksimal 550 melampaui Kuning baru 500) sambil menjaga keselamatan klinis karena skor non-Merah dibatasi maksimal 950 (tetap di bawah Merah 1000). Pengujian TC-10 membuktikan transaksi alokasi bersifat atomik sehingga tidak ada dokter atau alat medis yang terkunci sia-sia saat ruang yang cocok penuh.</p>
<p>Pada pengujian live di perangkat Android terhadap Cloud Firestore, sempat ditemukan galat <code>PERMISSION_DENIED</code> saat registrasi pasien pertama akibat perbedaan nama field penghitung transaksi (<code>lastNumber</code> pada kode vs <code>lastSequence</code> pada <code>firestore.rules</code>). Setelah nama field diselaraskan ke <code>lastSequence</code>, seluruh alur registrasi Triase, pemantauan Guest dengan PIN 4 digit, alokasi ke Dokter, penyelesaian penanganan, dan pemantauan Admin berjalan normal secara realtime.</p>

<!-- BAB VI -->
<h1>BAB VI<br>KESIMPULAN DAN SARAN</h1>

<h2>6.1 Kesimpulan</h2>
<ol>
  <li>Aplikasi <strong>SmartIGD</strong> berhasil dirancang dan diimplementasikan melalui tahapan OOA, OOD, dan OOP dengan bahasa Java pada platform Android Native serta backend Firebase Authentication dan Cloud Firestore.</li>
  <li>Keempat pilar OOP (Encapsulation, Abstraction, Inheritance, dan Polymorphism), relasi Composition, Aggregation, dan Association, Java Collections (<code>PriorityQueue</code>, <code>ArrayList</code>, <code>HashMap</code>), serta 6 kelas custom exception diterapkan secara eksplisit pada core Pure Java yang terpisah dari ketergantungan Android dan Firebase.</li>
  <li>Seluruh 18 skenario pengujian JUnit lulus 100%, dan pengujian fungsional langsung di perangkat Android membuktikan alur kerja empat peran (Pasien/Guest ber-PIN 4 digit, Petugas Triase, Dokter IGD, dan Admin IGD) berjalan sinkron secara realtime.</li>
</ol>

<h2>6.2 Saran Pengembangan</h2>
<ol>
  <li>Menambahkan notifikasi push (Firebase Cloud Messaging) agar keluarga pasien dan dokter jaga menerima pemberitahuan otomatis saat tiket dipanggil tanpa perlu membuka ulang layar.</li>
  <li>Menambahkan ekspor laporan harian okupansi IGD ke format CSV/PDF langsung dari dashboard Admin untuk kebutuhan audit rumah sakit.</li>
  <li>Menambahkan autentikasi kustom berbasis <em>Custom Claims</em> Firebase Admin SDK untuk mempermudah pembuatan akun staf baru langsung dari dalam aplikasi Admin.</li>
</ol>

<!-- DAFTAR PUSTAKA -->
<h1>DAFTAR PUSTAKA</h1>
<ol>
  <li>Bloch, J. (2018). <em>Effective Java</em> (3rd ed.). Addison-Wesley Professional.</li>
  <li>Fowler, M. (2004). <em>UML Distilled: A Brief Guide to the Standard Object Modeling Language</em> (3rd ed.). Addison-Wesley.</li>
  <li>Google Android Developers. (2025). <em>Material Components for Android (Material Design 3)</em>. Diakses dari https://developer.android.com/develop/ui/views/theming/look-and-feel</li>
  <li>Google Firebase Documentation. (2025). <em>Cloud Firestore Security Rules &amp; Transactions</em>. Diakses dari https://firebase.google.com/docs/firestore</li>
  <li>Larman, C. (2004). <em>Applying UML and Patterns: An Introduction to Object-Oriented Analysis and Design and Iterative Development</em> (3rd ed.). Prentice Hall.</li>
  <li>Sommerville, I. (2016). <em>Software Engineering</em> (10th ed.). Pearson Education.</li>
</ol>

<!-- LAMPIRAN -->
<h1>LAMPIRAN</h1>

<h2>Lampiran 1 &ndash; Tautan Repository Source Code</h2>
<p>Seluruh source code proyek Android Native Java, konfigurasi Firebase, <code>firestore.rules</code>, serta 18 skenario unit test JUnit dapat diakses pada repository GitHub berikut:</p>
<p><strong>URL Repository:</strong> <code>https://github.com/alifconstantine/smartigd-pbo.git</code></p>

<h2>Lampiran 2 &ndash; Pembagian Tugas Anggota Kelompok</h2>
<table class="data">
  <thead>
    <tr><th style="width:40px;">No</th><th style="width:175px;">Nama &amp; NPM</th><th>Peran dan Tanggung Jawab</th></tr>
  </thead>
  <tbody>
    <tr>
      <td style="text-align:center;">1</td>
      <td><strong>Alif Farhanul Hakim</strong><br>257006111089</td>
      <td>Arsitektur Pure Java Core OOP (<code>model</code>, <code>service</code>, <code>PriorityQueue</code> &amp; alokasi atomik), integrasi Firebase Authentication &amp; Cloud Firestore (<code>FirestoreMappers</code>, <code>firestore.rules</code>), perancangan UI Material 3, dan penyusunan unit test JUnit.</td>
    </tr>
    <tr>
      <td style="text-align:center;">2</td>
      <td><strong>Acep Hermawan</strong><br>257006111082</td>
      <td>Object-Oriented Analysis (OOA), perumusan aturan bisnis triase klinis &amp; Use Case Scenario, pengujian fungsional end-to-end pada perangkat Android (alur Triase, Dokter, Admin, dan Guest), serta penyusunan dokumentasi Laporan Proyek.</td>
    </tr>
    <tr>
      <td style="text-align:center;">3</td>
      <td><strong>Bimbim Dany Saputra</strong><br>257006111077</td>
      <td>Object-Oriented Design (OOD), penyusunan Conceptual &amp; Design Class Diagram, Sequence Diagram, Activity Diagram, validasi skenario pengujian, penyusunan Slide Presentasi (PPTX), dan persiapan demonstrasi aplikasi.</td>
    </tr>
  </tbody>
</table>

</body>
</html>`;

const htmlPath = path.resolve('docs/01_Laporan_Project.html');
const pdfPath = path.join(BUNDLE_DIR, '01_Laporan_Project.pdf');
fs.writeFileSync(htmlPath, html, 'utf8');

execFileSync(CHROME, [
  '--headless=new',
  '--disable-gpu',
  '--no-pdf-header-footer',
  `--print-to-pdf=${pdfPath}`,
  `file:///${htmlPath.replace(/\\/g, '/')}`
], { stdio: 'pipe' });

console.log('GENERATED PDF:', pdfPath, 'size=', fs.statSync(pdfPath).size);
