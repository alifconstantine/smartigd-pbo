import fs from 'fs';
import path from 'path';
import { execFileSync } from 'child_process';

const CHROME = 'C:\\Program Files\\Google\\Chrome\\Application\\chrome.exe';
const OUT_DIR = path.resolve('docs/diagrams');
fs.mkdirSync(OUT_DIR, { recursive: true });

function wrapHtml(title, width, height, svgBody) {
  return `<!DOCTYPE html>
<html lang="id">
<head>
<meta charset="UTF-8">
<style>
  * { box-sizing: border-box; margin: 0; padding: 0; }
  html, body { width: ${width}px; height: ${height}px; background: #ffffff; font-family: 'Segoe UI', Inter, Arial, sans-serif; overflow: hidden; }
  svg { display: block; width: ${width}px; height: ${height}px; }
  text { font-family: 'Segoe UI', Inter, Arial, sans-serif; }
</style>
</head>
<body>
<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 ${width} ${height}" width="${width}" height="${height}">
  <defs>
    <marker id="arrow" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="8" markerHeight="8" orient="auto-start-reverse">
      <path d="M 0 1 L 10 5 L 0 9 z" fill="#111111" />
    </marker>
    <marker id="open-arrow" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="8" markerHeight="8" orient="auto-start-reverse">
      <path d="M 1 1 L 9 5 L 1 9" fill="none" stroke="#111111" stroke-width="1.6" />
    </marker>
    <marker id="inherit" viewBox="0 0 12 12" refX="11" refY="6" markerWidth="11" markerHeight="11" orient="auto-start-reverse">
      <path d="M 1 1 L 11 6 L 1 11 z" fill="#ffffff" stroke="#111111" stroke-width="1.5" />
    </marker>
    <marker id="comp" viewBox="0 0 14 10" refX="1" refY="5" markerWidth="12" markerHeight="9" orient="auto-start-reverse">
      <path d="M 1 5 L 7 1 L 13 5 L 7 9 z" fill="#111111" />
    </marker>
    <marker id="aggr" viewBox="0 0 14 10" refX="1" refY="5" markerWidth="12" markerHeight="9" orient="auto-start-reverse">
      <path d="M 1 5 L 7 1 L 13 5 L 7 9 z" fill="#ffffff" stroke="#111111" stroke-width="1.4" />
    </marker>
  </defs>
  <rect width="${width}" height="${height}" fill="#ffffff" />
  <text x="28" y="34" font-size="18" font-weight="700" fill="#111111" letter-spacing="-0.3">${title}</text>
  <line x1="28" y1="46" x2="${width - 28}" y2="46" stroke="#e5e7eb" stroke-width="1" />
  ${svgBody}
</svg>
</body>
</html>`;
}

function stickActor(cx, cy, label) {
  return `
  <g>
    <circle cx="${cx}" cy="${cy}" r="11" fill="#ffffff" stroke="#111111" stroke-width="2" />
    <line x1="${cx}" y1="${cy + 11}" x2="${cx}" y2="${cy + 36}" stroke="#111111" stroke-width="2" />
    <line x1="${cx - 16}" y1="${cy + 20}" x2="${cx + 16}" y2="${cy + 20}" stroke="#111111" stroke-width="2" />
    <line x1="${cx}" y1="${cy + 36}" x2="${cx - 14}" y2="${cy + 54}" stroke="#111111" stroke-width="2" />
    <line x1="${cx}" y1="${cy + 36}" x2="${cx + 14}" y2="${cy + 54}" stroke="#111111" stroke-width="2" />
    <text x="${cx}" y="${cy + 72}" text-anchor="middle" font-size="12" font-weight="600" fill="#111111">${label}</text>
  </g>`;
}

function useCaseOval(cx, cy, rx, ry, label, accent = '#f8f9fa') {
  return `
  <g>
    <ellipse cx="${cx}" cy="${cy}" rx="${rx}" ry="${ry}" fill="${accent}" stroke="#111111" stroke-width="1.4" />
    <text x="${cx}" y="${cy + 4}" text-anchor="middle" font-size="11.5" font-weight="500" fill="#111111">${label}</text>
  </g>`;
}

function umlClassBox(x, y, w, stereo, name, attrs, methods, fill = '#ffffff') {
  const lineH = 15;
  const headerH = stereo ? 36 : 24;
  const attrH = Math.max(20, attrs.length * lineH + 10);
  const methH = Math.max(20, methods.length * lineH + 10);
  const totalH = headerH + attrH + methH;
  let s = `<g>
    <rect x="${x}" y="${y}" width="${w}" height="${totalH}" rx="4" fill="${fill}" stroke="#111111" stroke-width="1.3" />
    <rect x="${x}" y="${y}" width="${w}" height="${headerH}" rx="4" fill="#f5f5f5" stroke="#111111" stroke-width="1.3" />`;
  if (stereo) {
    s += `<text x="${x + w / 2}" y="${y + 13}" text-anchor="middle" font-size="9.5" fill="#6b7280">${stereo}</text>`;
    s += `<text x="${x + w / 2}" y="${y + 28}" text-anchor="middle" font-size="12" font-weight="700" fill="#111111">${name}</text>`;
  } else {
    s += `<text x="${x + w / 2}" y="${y + 16}" text-anchor="middle" font-size="12" font-weight="700" fill="#111111">${name}</text>`;
  }
  attrs.forEach((a, i) => {
    s += `<text x="${x + 8}" y="${y + headerH + 14 + i * lineH}" font-size="10.5" fill="#374151">${a}</text>`;
  });
  s += `<line x1="${x}" y1="${y + headerH + attrH}" x2="${x + w}" y2="${y + headerH + attrH}" stroke="#111111" stroke-width="1" />`;
  methods.forEach((m, i) => {
    s += `<text x="${x + 8}" y="${y + headerH + attrH + 14 + i * lineH}" font-size="10.5" fill="#111111">${m}</text>`;
  });
  s += `</g>`;
  return s;
}

// 1. USE CASE DIAGRAM
const ucSvg = `
  <rect x="210" y="66" width="680" height="530" rx="10" fill="#ffffff" stroke="#111111" stroke-width="1.5" />
  <text x="550" y="88" text-anchor="middle" font-size="13" font-weight="700" fill="#111111">Sistem SmartIGD (Android + Cloud Firestore)</text>

  ${stickActor(95, 130, 'Pasien / Keluarga')}
  ${stickActor(95, 360, 'Petugas Triase')}
  ${stickActor(1005, 150, 'Dokter IGD')}
  ${stickActor(1005, 400, 'Admin IGD')}

  ${useCaseOval(390, 145, 125, 24, 'Pantau Status Tiket (PIN)', '#ecfdf5')}
  ${useCaseOval(390, 220, 115, 22, 'Login Staf Medis')}
  ${useCaseOval(390, 295, 125, 24, 'Registrasi & Triase Pasien')}
  ${useCaseOval(390, 365, 125, 24, 'Lihat Antrean Prioritas')}
  ${useCaseOval(390, 435, 125, 24, 'Eskalasi Prioritas Pasien', '#fffbeb')}
  ${useCaseOval(390, 505, 135, 24, 'Alokasi Otomatis Resource', '#fef2f2')}

  ${useCaseOval(720, 145, 125, 24, 'Ubah Status Jaga Dokter')}
  ${useCaseOval(720, 220, 130, 24, 'Selesaikan Penanganan')}
  ${useCaseOval(720, 295, 125, 24, 'Lihat Riwayat Pasien')}
  ${useCaseOval(720, 385, 130, 24, 'Pantau Dashboard Okupansi')}
  ${useCaseOval(720, 455, 135, 24, 'Kelola Ruang, Alat & Staf')}
  ${useCaseOval(720, 530, 135, 24, 'Simulasi Lonjakan Pasien', '#f5f3ff')}

  <!-- Pasien -->
  <line x1="125" y1="150" x2="265" y2="145" stroke="#111111" stroke-width="1.3" />

  <!-- Triase -->
  <line x1="125" y1="365" x2="275" y2="225" stroke="#111111" stroke-width="1.3" />
  <line x1="125" y1="375" x2="265" y2="295" stroke="#111111" stroke-width="1.3" />
  <line x1="125" y1="382" x2="265" y2="365" stroke="#111111" stroke-width="1.3" />
  <line x1="125" y1="390" x2="265" y2="435" stroke="#111111" stroke-width="1.3" />
  <line x1="125" y1="398" x2="255" y2="505" stroke="#111111" stroke-width="1.3" />

  <!-- Dokter -->
  <line x1="975" y1="170" x2="845" y2="145" stroke="#111111" stroke-width="1.3" />
  <line x1="975" y1="180" x2="850" y2="220" stroke="#111111" stroke-width="1.3" />
  <line x1="975" y1="190" x2="845" y2="295" stroke="#111111" stroke-width="1.3" />
  <line x1="975" y1="175" x2="505" y2="220" stroke="#6b7280" stroke-width="1" stroke-dasharray="4 3" />

  <!-- Admin -->
  <line x1="975" y1="415" x2="850" y2="385" stroke="#111111" stroke-width="1.3" />
  <line x1="975" y1="425" x2="855" y2="455" stroke="#111111" stroke-width="1.3" />
  <line x1="975" y1="435" x2="855" y2="530" stroke="#111111" stroke-width="1.3" />
  <line x1="975" y1="410" x2="525" y2="505" stroke="#6b7280" stroke-width="1" stroke-dasharray="4 3" />

  <!-- Include / Extend -->
  <line x1="515" y1="295" x2="585" y2="220" stroke="#6b7280" stroke-width="1.1" stroke-dasharray="4 3" />
  <text x="550" y="576" text-anchor="middle" font-size="11" fill="#6b7280">Catatan: Semua peran staf (Triase, Dokter, Admin) melalui autentikasi Firebase Auth; Pasien hanya mengakses proyeksi non-sensitif via PIN 4 digit.</text>
`;

// 2. CONCEPTUAL CLASS DIAGRAM
const conceptualSvg = `
  ${umlClassBox(40, 80, 190, '«konseptual»', 'Pasien', ['namaLengkap', 'usia', 'jenisKelamin', 'nomorRekamMedis'], [])}
  ${umlClassBox(300, 75, 220, '«konseptual»', 'TiketAntrean', ['nomorTiket', 'kodeVerifikasi', 'keluhanUtama', 'prioritas', 'status', 'waktuKedatangan'], [])}
  ${umlClassBox(600, 75, 210, '«konseptual»', 'TandaVital', ['detakJantungBpm', 'saturasiOksigenPersen', 'tekananDarah', 'suhuCelcius', 'kesadaran (AVPU)'], [])}
  ${umlClassBox(865, 80, 195, '«konseptual»', 'CatatanTindakan', ['diagnosisAwal', 'ringkasanTindakan', 'statusAkhir', 'waktuSelesai'], [])}

  ${umlClassBox(40, 320, 195, '«konseptual»', 'PetugasTriase', ['namaLengkap', 'strPerawat', 'shiftJaga'], [])}
  ${umlClassBox(300, 315, 220, '«konseptual»', 'AlokasiPenanganan', ['idAlokasi', 'waktuMulai', 'waktuSelesai', 'aktif'], [])}
  ${umlClassBox(600, 315, 195, '«konseptual»', 'Dokter', ['namaLengkap', 'spesialisasi', 'statusDokter'], [])}
  ${umlClassBox(855, 280, 205, '«konseptual»', 'RuangPemeriksaan', ['kodeRuang', 'namaRuang', 'jenisRuang', 'statusRuang'], [])}
  ${umlClassBox(855, 435, 205, '«konseptual»', 'FasilitasPelayanan', ['kodeAlat', 'namaAlat', 'jenis', 'status'], [])}

  <!-- Relations -->
  <line x1="300" y1="130" x2="230" y2="130" stroke="#111111" stroke-width="1.4" marker-end="url(#open-arrow)" />
  <text x="265" y="122" text-anchor="middle" font-size="10.5" fill="#111111">dimiliki 1</text>
  <text x="292" y="145" font-size="10" fill="#6b7280">0..*</text>

  <line x1="520" y1="130" x2="600" y2="130" stroke="#111111" stroke-width="1.4" marker-start="url(#comp)" />
  <text x="560" y="122" text-anchor="middle" font-size="10.5" fill="#111111">1</text>

  <path d="M 520 190 L 820 190 L 820 140 L 865 140" fill="none" stroke="#111111" stroke-width="1.4" marker-start="url(#comp)" />
  <text x="845" y="132" font-size="10" fill="#6b7280">0..1</text>

  <line x1="138" y1="320" x2="340" y2="225" stroke="#111111" stroke-width="1.3" marker-end="url(#open-arrow)" />
  <text x="210" y="265" font-size="10.5" fill="#374151">mendaftarkan</text>

  <line x1="410" y1="315" x2="410" y2="231" stroke="#111111" stroke-width="1.4" marker-end="url(#open-arrow)" />
  <text x="455" y="278" font-size="10.5" fill="#374151">mengalokasikan 1</text>

  <line x1="520" y1="365" x2="600" y2="365" stroke="#111111" stroke-width="1.4" marker-start="url(#aggr)" />
  <text x="560" y="357" text-anchor="middle" font-size="10.5" fill="#111111">1</text>

  <path d="M 520 390 L 560 390 L 560 470 L 855 470" fill="none" stroke="#111111" stroke-width="1.4" marker-start="url(#aggr)" />
  <text x="710" y="462" font-size="10.5" fill="#111111">0..* fasilitas</text>

  <path d="M 520 340 L 560 340 L 560 270 L 830 270 L 830 330 L 855 330" fill="none" stroke="#111111" stroke-width="1.4" marker-start="url(#aggr)" />
  <text x="710" y="262" font-size="10.5" fill="#111111">1 ruang</text>
`;

// 3. DESIGN CLASS DIAGRAM
const designSvg = `
  <!-- Interfaces -->
  ${umlClassBox(30, 62, 235, '«interface»', 'Prioritizable', [], ['+ hitungSkorPrioritas(now: long): int', '+ getPrioritas(): PrioritasTriase', '+ getWaktuKedatanganMillis(): long'], '#f8f9fa')}
  ${umlClassBox(520, 62, 240, '«interface»', 'Allocatable', [], ['+ isTersedia(): boolean', '+ alokasikan(tiketId: String): void', '+ bebaskan(): void'], '#f8f9fa')}
  ${umlClassBox(820, 62, 260, '«interface»', 'Repository<T, ID>', [], ['+ save(entity: T): void', '+ findById(id: ID): Optional<T>', '+ findAll(): List<T>'], '#f8f9fa')}

  <!-- User Hierarchy -->
  ${umlClassBox(30, 210, 230, '«abstract»', 'User', ['- uid: String', '- namaLengkap: String', '- email: String', '- aktif: boolean'], ['+ getRole(): UserRole*', '+ getHakAkses(): List<String>*', '+ canManageResources(): boolean'])}
  ${umlClassBox(20, 415, 130, '', 'AdminIGD', ['- nipKoordinator'], ['+ getRole()'])}
  ${umlClassBox(160, 415, 135, '', 'PetugasTriase', ['- strPerawat', '- shiftJaga'], ['+ getRole()'])}
  ${umlClassBox(305, 415, 165, '', 'Dokter', ['- spesialisasi', '- statusDokter'], ['+ alokasikan()', '+ bebaskan()'])}

  <!-- Room Hierarchy -->
  ${umlClassBox(520, 210, 245, '«abstract»', 'RuangPemeriksaan', ['- idRuang: String', '- kodeRuang: String', '- statusRuang: StatusRuang'], ['+ isCocokUntuk(p): boolean*', '+ butuhSterilisasi(): boolean*', '+ selesaikanSterilisasi(): void'])}
  ${umlClassBox(485, 415, 130, '', 'RuangResusitasi', ['- kapasitasAlat'], ['+ isCocokUntuk()'])}
  ${umlClassBox(625, 415, 130, '', 'RuangTindakan', ['- bedahMinor'], ['+ isCocokUntuk()'])}
  ${umlClassBox(765, 415, 130, '', 'RuangObservasi', ['- jumlahBed'], ['+ isCocokUntuk()'])}

  <!-- Ticket, Facility, Allocation, Services -->
  ${umlClassBox(915, 210, 175, '', 'FasilitasPelayanan', ['- idFasilitas: String', '- jenis: JenisFasilitas', '- status: StatusFasilitas'], ['+ alokasikan()', '+ bebaskan()'])}
  ${umlClassBox(295, 210, 200, '', 'TiketAntrean', ['- nomorTiket: String', '- kodeVerifikasi: String', '- prioritas: PrioritasTriase', '- status: StatusAntrean'], ['+ hitungSkorPrioritas()', '+ eskalasiPrioritas()', '+ selesaikan()'])}

  ${umlClassBox(30, 560, 250, '', 'EmergencyQueueManager', ['- antrean: PriorityQueue<Tiket>', '- indeksNomorTiket: HashMap'], ['+ daftarkanTiket(t): void', '+ ambilPasienBerikutnya(): Tiket', '+ eskalasiTiket(...): void'])}
  ${umlClassBox(320, 560, 275, '', 'ResourceAllocationService', ['- queueManager', '- dataRepository'], ['+ alokasikanPasienBerikutnya(u)', '+ alokasikanPasienBerikutnya(u,t,d,r)', '+ selesaikanPenanganan(d,id,c)'])}
  ${umlClassBox(640, 560, 220, '', 'AlokasiPenanganan', ['- idAlokasi: String', '- aktif: boolean'], ['+ bebaskanSemuaResource()'])}
  ${umlClassBox(895, 560, 195, '', 'TandaVital', ['- detakJantungBpm: int', '- saturasiOksigenPersen: int', '- kesadaran: AVPU'], ['+ isKritis(): boolean', '+ isGawat(): boolean'])}

  <!-- Inheritance & Implementation Arrows -->
  <line x1="85" y1="415" x2="115" y2="366" stroke="#111111" stroke-width="1.3" marker-end="url(#inherit)" />
  <line x1="220" y1="415" x2="170" y2="366" stroke="#111111" stroke-width="1.3" marker-end="url(#inherit)" />
  <line x1="360" y1="415" x2="240" y2="366" stroke="#111111" stroke-width="1.3" marker-end="url(#inherit)" />

  <line x1="550" y1="415" x2="600" y2="352" stroke="#111111" stroke-width="1.3" marker-end="url(#inherit)" />
  <line x1="690" y1="415" x2="650" y2="352" stroke="#111111" stroke-width="1.3" marker-end="url(#inherit)" />
  <line x1="820" y1="415" x2="710" y2="352" stroke="#111111" stroke-width="1.3" marker-end="url(#inherit)" />

  <!-- Implements (dashed + hollow triangle) -->
  <line x1="640" y1="210" x2="640" y2="152" stroke="#111111" stroke-width="1.3" stroke-dasharray="5 3" marker-end="url(#inherit)" />
  <line x1="990" y1="210" x2="760" y2="120" stroke="#111111" stroke-width="1.3" stroke-dasharray="5 3" marker-end="url(#inherit)" />
  <line x1="395" y1="210" x2="210" y2="152" stroke="#111111" stroke-width="1.3" stroke-dasharray="5 3" marker-end="url(#inherit)" />
  <line x1="450" y1="415" x2="560" y2="152" stroke="#6b7280" stroke-width="1.1" stroke-dasharray="5 3" marker-end="url(#inherit)" />

  <!-- Service relationships -->
  <line x1="320" y1="620" x2="280" y2="620" stroke="#111111" stroke-width="1.3" marker-end="url(#open-arrow)" />
  <line x1="595" y1="620" x2="640" y2="620" stroke="#111111" stroke-width="1.3" marker-end="url(#open-arrow)" />
`;

// Helper for Sequence Diagrams
function seqDiagram(actors, messages) {
  const colW = 190;
  const startX = 110;
  const topY = 72;
  const endY = 120 + messages.length * 52 + 30;
  let svg = '';
  actors.forEach((a, i) => {
    const cx = startX + i * colW;
    svg += `<rect x="${cx - 72}" y="${topY}" width="144" height="36" rx="6" fill="#f5f5f5" stroke="#111111" stroke-width="1.3" />`;
    svg += `<text x="${cx}" y="${topY + 22}" text-anchor="middle" font-size="11.5" font-weight="700" fill="#111111">${a}</text>`;
    svg += `<line x1="${cx}" y1="${topY + 36}" x2="${cx}" y2="${endY}" stroke="#9ca3af" stroke-width="1.2" stroke-dasharray="5 4" />`;
  });
  messages.forEach((m, idx) => {
    const y = topY + 70 + idx * 50;
    const x1 = startX + m.from * colW;
    const x2 = startX + m.to * colW;
    const dash = m.ret ? 'stroke-dasharray="5 3"' : '';
    const marker = m.ret ? 'url(#open-arrow)' : 'url(#arrow)';
    if (m.from === m.to) {
      svg += `<path d="M ${x1} ${y} L ${x1 + 52} ${y} L ${x1 + 52} ${y + 22} L ${x1} ${y + 22}" fill="none" stroke="#111111" stroke-width="1.3" marker-end="${marker}" />`;
      svg += `<text x="${x1 + 58}" y="${y + 14}" font-size="11" fill="#111111">${m.label}</text>`;
    } else {
      svg += `<line x1="${x1}" y1="${y}" x2="${x2}" y2="${y}" stroke="#111111" stroke-width="1.3" ${dash} marker-end="${marker}" />`;
      const mid = (x1 + x2) / 2;
      svg += `<rect x="${mid - m.label.length * 3.1 - 6}" y="${y - 18}" width="${m.label.length * 6.2 + 12}" height="15" fill="#ffffff" />`;
      svg += `<text x="${mid}" y="${y - 6}" text-anchor="middle" font-size="11" fill="#111111">${m.label}</text>`;
    }
  });
  return { height: endY + 28, svg };
}

const seq1 = seqDiagram(
  ['Petugas Triase', 'TriaseViewModel', 'TriageScoringEngine', 'EmergencyQueueMgr', 'Cloud Firestore'],
  [
    { from: 0, to: 1, label: '1. Input identitas, keluhan & 6 tanda vital' },
    { from: 1, to: 2, label: '2. rekomendasikanPrioritas(tandaVital)' },
    { from: 2, to: 1, label: '3. PrioritasTriase (MERAH/KUNING/HIJAU)', ret: true },
    { from: 1, to: 4, label: '4. Transaction counters/ticket_sequence' },
    { from: 4, to: 1, label: '5. nomorTiket (IGD-001)', ret: true },
    { from: 1, to: 3, label: '6. daftarkanTiket(tiket + PIN 4 digit)' },
    { from: 1, to: 4, label: '7. simpan patients, tickets & public_ticket_status' },
    { from: 1, to: 0, label: '8. Tampilkan nomor tiket & PIN 4 digit', ret: true },
  ]
);

const seq2 = seqDiagram(
  ['Petugas Triase', 'ResourceAllocService', 'EmergencyQueueMgr', 'Dokter/Ruang/Alat', 'Cloud Firestore'],
  [
    { from: 0, to: 1, label: '1. alokasikanPasienBerikutnya(petugas)' },
    { from: 1, to: 2, label: '2. lihatPasienTeratas() [rebalance aging]' },
    { from: 2, to: 1, label: '3. TiketAntrean prioritas tertinggi', ret: true },
    { from: 1, to: 3, label: '4. Cek ketersediaan Dokter + Ruang + Alat wajib' },
    { from: 1, to: 2, label: '5. ambilPasienBerikutnya() [atomic lock]' },
    { from: 1, to: 3, label: '6. alokasikan(idTiket) [polimorfik Allocatable]' },
    { from: 1, to: 4, label: '7. Simpan tiket, alokasi, resource & public_status' },
    { from: 1, to: 0, label: '8. AlokasiPenanganan sukses (atau throw Exception)', ret: true },
  ]
);

const seq3 = seqDiagram(
  ['Dokter IGD', 'DokterViewModel', 'ResourceAllocService', 'AlokasiPenanganan', 'Cloud Firestore'],
  [
    { from: 0, to: 1, label: '1. Isi diagnosis, tindakan & status akhir' },
    { from: 1, to: 2, label: '2. selesaikanPenanganan(dokter, idAlokasi, catatan)' },
    { from: 2, to: 3, label: '3. tiket.selesaikan(catatan)' },
    { from: 2, to: 3, label: '4. bebaskanSemuaResource() [Dokter/Alat->TERSEDIA, Ruang->STERIL]' },
    { from: 2, to: 4, label: '5. Update tickets, users, rooms, facilities, allocations' },
    { from: 2, to: 4, label: '6. Sinkronkan public_ticket_status (SELESAI)' },
    { from: 1, to: 0, label: '7. Refresh pasien aktif kosong & tambah riwayat', ret: true },
  ]
);

// Helper for Activity Diagrams
function actNode(cx, cy, w, h, text, fill = '#f8f9fa') {
  return `<rect x="${cx - w / 2}" y="${cy - h / 2}" width="${w}" height="${h}" rx="12" fill="${fill}" stroke="#111111" stroke-width="1.3" />
  <text x="${cx}" y="${cy + 4}" text-anchor="middle" font-size="11.5" font-weight="500" fill="#111111">${text}</text>`;
}
function diamond(cx, cy, r, label) {
  return `<polygon points="${cx},${cy - r} ${cx + r * 1.4},${cy} ${cx},${cy + r} ${cx - r * 1.4},${cy}" fill="#fffbeb" stroke="#111111" stroke-width="1.3" />
  <text x="${cx}" y="${cy + 4}" text-anchor="middle" font-size="10.5" font-weight="600" fill="#111111">${label}</text>`;
}

const act1Svg = `
  <circle cx="480" cy="82" r="10" fill="#111111" />
  <line x1="480" y1="92" x2="480" y2="120" stroke="#111111" stroke-width="1.4" marker-end="url(#arrow)" />
  ${actNode(480, 140, 290, 38, 'Petugas Triase input identitas & 6 tanda vital')}
  <line x1="480" y1="159" x2="480" y2="188" stroke="#111111" stroke-width="1.4" marker-end="url(#arrow)" />
  ${diamond(480, 218, 28, 'Data valid?')}
  <line x1="520" y1="218" x2="670" y2="218" stroke="#111111" stroke-width="1.3" marker-end="url(#arrow)" />
  <text x="585" y="210" font-size="10.5" fill="#b91c1c">Tidak</text>
  ${actNode(785, 218, 225, 38, 'Lempar InvalidTriageException', '#fef2f2')}
  <path d="M 785 199 L 785 140 L 625 140" fill="none" stroke="#6b7280" stroke-width="1.2" marker-end="url(#arrow)" />

  <line x1="480" y1="246" x2="480" y2="278" stroke="#111111" stroke-width="1.4" marker-end="url(#arrow)" />
  <text x="492" y="266" font-size="10.5" fill="#065f46">Ya</text>
  ${actNode(480, 298, 320, 38, 'TriageScoringEngine rekomendasi MERAH/KUNING/HIJAU')}
  <line x1="480" y1="317" x2="480" y2="346" stroke="#111111" stroke-width="1.4" marker-end="url(#arrow)" />
  ${actNode(480, 366, 330, 38, 'Buat nomor tiket (IGD-xxx) + PIN 4 digit & masuk PriorityQueue')}
  <line x1="480" y1="385" x2="480" y2="416" stroke="#111111" stroke-width="1.4" marker-end="url(#arrow)" />
  ${diamond(480, 446, 28, 'Kondisi memburuk?')}
  <line x1="520" y1="446" x2="660" y2="446" stroke="#111111" stroke-width="1.3" marker-end="url(#arrow)" />
  <text x="582" y="438" font-size="10.5" fill="#92400e">Ya</text>
  ${actNode(790, 446, 255, 38, 'Eskalasi prioritas & reheap PriorityQueue', '#fffbeb')}
  <path d="M 790 465 L 790 524 L 625 524" fill="none" stroke="#111111" stroke-width="1.3" marker-end="url(#arrow)" />

  <line x1="480" y1="474" x2="480" y2="505" stroke="#111111" stroke-width="1.4" marker-end="url(#arrow)" />
  <text x="492" y="494" font-size="10.5" fill="#374151">Tidak</text>
  ${actNode(480, 524, 290, 38, 'Sinkron proyeksi publik (public_ticket_status)', '#ecfdf5')}
  <line x1="480" y1="543" x2="480" y2="572" stroke="#111111" stroke-width="1.4" marker-end="url(#arrow)" />
  <circle cx="480" cy="586" r="12" fill="#ffffff" stroke="#111111" stroke-width="2" />
  <circle cx="480" cy="586" r="7" fill="#111111" />
`;

const act2Svg = `
  <circle cx="480" cy="82" r="10" fill="#111111" />
  <line x1="480" y1="92" x2="480" y2="120" stroke="#111111" stroke-width="1.4" marker-end="url(#arrow)" />
  ${actNode(480, 140, 310, 38, 'Picu Alokasi Otomatis → ambil pasien skor tertinggi')}
  <line x1="480" y1="159" x2="480" y2="188" stroke="#111111" stroke-width="1.4" marker-end="url(#arrow)" />
  ${diamond(480, 220, 30, 'Dokter+Ruang+Alat siap?')}
  <line x1="522" y1="220" x2="660" y2="220" stroke="#111111" stroke-width="1.3" marker-end="url(#arrow)" />
  <text x="580" y="212" font-size="10.5" fill="#b91c1c">Tidak</text>
  ${actNode(795, 220, 265, 38, 'Throw ResourceNotAvailable (No partial lock)', '#fef2f2')}

  <line x1="480" y1="250" x2="480" y2="282" stroke="#111111" stroke-width="1.4" marker-end="url(#arrow)" />
  <text x="492" y="270" font-size="10.5" fill="#065f46">Ya</text>
  ${actNode(480, 302, 340, 38, 'Kunci atomik Dokter, Ruang & Alat; status DITANGANI')}
  <line x1="480" y1="321" x2="480" y2="352" stroke="#111111" stroke-width="1.4" marker-end="url(#arrow)" />
  ${actNode(480, 372, 340, 38, 'Dokter mencatat diagnosis, tindakan & status akhir')}
  <line x1="480" y1="391" x2="480" y2="422" stroke="#111111" stroke-width="1.4" marker-end="url(#arrow)" />
  ${actNode(480, 442, 360, 38, 'Bebaskan Dokter & Alat (TERSEDIA); Ruang → STERILISASI/KOSONG', '#f5f3ff')}
  <line x1="480" y1="461" x2="480" y2="492" stroke="#111111" stroke-width="1.4" marker-end="url(#arrow)" />
  ${actNode(480, 512, 320, 38, 'Admin menandai sterilisasi selesai → Ruang KOSONG', '#ecfdf5')}
  <line x1="480" y1="531" x2="480" y2="562" stroke="#111111" stroke-width="1.4" marker-end="url(#arrow)" />
  <circle cx="480" cy="576" r="12" fill="#ffffff" stroke="#111111" stroke-width="2" />
  <circle cx="480" cy="576" r="7" fill="#111111" />
`;

const specs = [
  { file: '01_use_case_diagram', title: 'Use Case Diagram — SmartIGD (Tema D18)', w: 1100, h: 615, body: ucSvg },
  { file: '02_conceptual_class_diagram', title: 'Conceptual Class Diagram — Domain IGD', w: 1100, h: 560, body: conceptualSvg },
  { file: '03_design_class_diagram', title: 'Design Class Diagram — Core OOP SmartIGD', w: 1120, h: 720, body: designSvg },
  { file: '04_seq_registrasi_triase', title: 'Sequence Diagram 1 — Registrasi & Rekomendasi Triase Pasien', w: 1020, h: seq1.height, body: seq1.svg },
  { file: '05_seq_alokasi_atomik', title: 'Sequence Diagram 2 — Alokasi Otomatis Atomik Resource IGD', w: 1020, h: seq2.height, body: seq2.svg },
  { file: '06_seq_selesai_penanganan', title: 'Sequence Diagram 3 — Penyelesaian Penanganan & Pembebasan Resource', w: 1020, h: seq3.height, body: seq3.svg },
  { file: '07_activity_triase_eskalasi', title: 'Activity Diagram 1 — Alur Registrasi Triase & Eskalasi Prioritas', w: 980, h: 620, body: act1Svg },
  { file: '08_activity_alokasi_penanganan', title: 'Activity Diagram 2 — Alur Alokasi Sumber Daya & Penanganan Dokter', w: 980, h: 610, body: act2Svg },
];

for (const s of specs) {
  const htmlPath = path.join(OUT_DIR, `${s.file}.html`);
  const pngPath = path.join(OUT_DIR, `${s.file}.png`);
  fs.writeFileSync(htmlPath, wrapHtml(s.title, s.w, s.h, s.body), 'utf8');
  execFileSync(CHROME, [
    '--headless=new',
    '--disable-gpu',
    '--hide-scrollbars',
    `--window-size=${s.w},${s.h}`,
    '--force-device-scale-factor=2',
    `--screenshot=${pngPath}`,
    `file:///${htmlPath.replace(/\\/g, '/')}`
  ], { stdio: 'pipe' });
  fs.unlinkSync(htmlPath);
  console.log(`GENERATED ${s.file}.png`);
}
