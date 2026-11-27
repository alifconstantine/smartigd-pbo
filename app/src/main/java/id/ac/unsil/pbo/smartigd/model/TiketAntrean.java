package id.ac.unsil.pbo.smartigd.model;

import id.ac.unsil.pbo.smartigd.exception.InvalidTriageException;
import id.ac.unsil.pbo.smartigd.model.contract.Prioritizable;
import id.ac.unsil.pbo.smartigd.model.enums.PrioritasTriase;
import id.ac.unsil.pbo.smartigd.model.enums.StatusAntrean;
import id.ac.unsil.pbo.smartigd.service.PriorityPolicy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Entitas inti tiket antrean IGD.
 * - Association dengan Pasien
 * - Composition dengan TandaVital, List<RiwayatEskalasi>, dan CatatanTindakan
 * - Mengimplementasikan Prioritizable & Comparable<TiketAntrean>
 */
public class TiketAntrean implements Prioritizable, Comparable<TiketAntrean> {
    private final String idTiket;
    private final String nomorTiket;
    private final String kodeVerifikasi;
    private final Pasien pasien;
    private final TandaVital tandaVital;
    private final String keluhanUtama;
    private final PrioritasTriase prioritasRekomendasi;
    private PrioritasTriase prioritas;
    private StatusAntrean status;
    private final long waktuKedatanganMillis;
    private long waktuMulaiTanganiMillis;
    private long waktuSelesaiMillis;
    private final String idPetugasTriase;
    private String idDokter;
    private String idRuang;
    private final List<String> daftarIdFasilitas;
    private final List<RiwayatEskalasi> riwayatEskalasi;
    private CatatanTindakan catatanTindakan;

    public TiketAntrean(
            String idTiket,
            String nomorTiket,
            Pasien pasien,
            TandaVital tandaVital,
            String keluhanUtama,
            PrioritasTriase prioritasRekomendasi,
            PrioritasTriase prioritasDitetapkan,
            long waktuKedatanganMillis,
            String idPetugasTriase
    ) throws InvalidTriageException {
        this(
                idTiket,
                nomorTiket,
                generateDefaultPin(nomorTiket, waktuKedatanganMillis),
                pasien,
                tandaVital,
                keluhanUtama,
                prioritasRekomendasi,
                prioritasDitetapkan,
                waktuKedatanganMillis,
                idPetugasTriase
        );
    }

    public TiketAntrean(
            String idTiket,
            String nomorTiket,
            String kodeVerifikasi,
            Pasien pasien,
            TandaVital tandaVital,
            String keluhanUtama,
            PrioritasTriase prioritasRekomendasi,
            PrioritasTriase prioritasDitetapkan,
            long waktuKedatanganMillis,
            String idPetugasTriase
    ) throws InvalidTriageException {
        if (idTiket == null || idTiket.trim().isEmpty()) {
            throw new InvalidTriageException("ID tiket tidak boleh kosong.");
        }
        if (nomorTiket == null || nomorTiket.trim().isEmpty()) {
            throw new InvalidTriageException("Nomor tiket tidak boleh kosong.");
        }
        if (pasien == null) {
            throw new InvalidTriageException("Data pasien wajib terhubung pada tiket.");
        }
        if (tandaVital == null) {
            throw new InvalidTriageException("Tanda vital triase wajib diisi.");
        }
        if (keluhanUtama == null || keluhanUtama.trim().isEmpty()) {
            throw new InvalidTriageException("Keluhan utama pasien wajib diisi.");
        }
        if (prioritasDitetapkan == null) {
            throw new InvalidTriageException("Prioritas triase wajib ditetapkan.");
        }
        this.idTiket = idTiket.trim();
        this.nomorTiket = nomorTiket.trim().toUpperCase();
        String pinClean = kodeVerifikasi == null ? "" : kodeVerifikasi.trim();
        this.kodeVerifikasi = pinClean.length() >= 4 ? pinClean : generateDefaultPin(this.nomorTiket, waktuKedatanganMillis);
        this.pasien = pasien;
        this.tandaVital = tandaVital;
        this.keluhanUtama = keluhanUtama.trim();
        this.prioritasRekomendasi = prioritasRekomendasi == null ? prioritasDitetapkan : prioritasRekomendasi;
        this.prioritas = prioritasDitetapkan;
        this.status = StatusAntrean.MENUNGGU;
        this.waktuKedatanganMillis = waktuKedatanganMillis;
        this.idPetugasTriase = idPetugasTriase == null ? "" : idPetugasTriase.trim();
        this.daftarIdFasilitas = new ArrayList<>();
        this.riwayatEskalasi = new ArrayList<>();
    }

    private static String generateDefaultPin(String nomorTiket, long seedMillis) {
        int hash = Math.abs((nomorTiket == null ? "" : nomorTiket).hashCode() ^ (int) (seedMillis & 0xFFFF));
        return String.format(java.util.Locale.ROOT, "%04d", 1000 + (hash % 9000));
    }

    public String getKodeVerifikasi() {
        return kodeVerifikasi;
    }

    public boolean cocokkanKodeVerifikasi(String inputKode) {
        return inputKode != null && kodeVerifikasi.equals(inputKode.trim());
    }

    public String getIdTiket() {
        return idTiket;
    }

    public String getNomorTiket() {
        return nomorTiket;
    }

    public Pasien getPasien() {
        return pasien;
    }

    public TandaVital getTandaVital() {
        return tandaVital;
    }

    public String getKeluhanUtama() {
        return keluhanUtama;
    }

    public PrioritasTriase getPrioritasRekomendasi() {
        return prioritasRekomendasi;
    }

    @Override
    public PrioritasTriase getPrioritas() {
        return prioritas;
    }

    public StatusAntrean getStatus() {
        return status;
    }

    @Override
    public long getWaktuKedatanganMillis() {
        return waktuKedatanganMillis;
    }

    public long getWaktuMulaiTanganiMillis() {
        return waktuMulaiTanganiMillis;
    }

    public long getWaktuSelesaiMillis() {
        return waktuSelesaiMillis;
    }

    public String getIdPetugasTriase() {
        return idPetugasTriase;
    }

    public String getIdDokter() {
        return idDokter;
    }

    public String getIdRuang() {
        return idRuang;
    }

    public List<String> getDaftarIdFasilitas() {
        return Collections.unmodifiableList(daftarIdFasilitas);
    }

    public List<RiwayatEskalasi> getRiwayatEskalasi() {
        return Collections.unmodifiableList(riwayatEskalasi);
    }

    public CatatanTindakan getCatatanTindakan() {
        return catatanTindakan;
    }

    @Override
    public int hitungSkorPrioritas(long currentTimeMillis) {
        return PriorityPolicy.hitungSkor(prioritas, waktuKedatanganMillis, currentTimeMillis);
    }

    public long hitungMenitMenunggu(long currentTimeMillis) {
        long referensi = (waktuMulaiTanganiMillis > 0) ? waktuMulaiTanganiMillis : currentTimeMillis;
        long selisih = Math.max(0L, referensi - waktuKedatanganMillis);
        return selisih / 60_000L;
    }

    public void eskalasiPrioritas(
            PrioritasTriase prioritasBaru,
            String alasanMedis,
            String idPetugas,
            long waktuEskalasiMillis
    ) throws InvalidTriageException {
        if (status != StatusAntrean.MENUNGGU) {
            throw new InvalidTriageException("Hanya tiket berstatus MENUNGGU yang dapat dieskalasi.");
        }
        if (prioritasBaru == null || !prioritasBaru.lebihTinggiDari(this.prioritas)) {
            throw new InvalidTriageException(
                    "Eskalasi harus menuju prioritas yang lebih tinggi dari " + this.prioritas.name() + "."
            );
        }
        if (alasanMedis == null || alasanMedis.trim().isEmpty()) {
            throw new InvalidTriageException("Alasan medis eskalasi wajib dicatat.");
        }
        PrioritasTriase lama = this.prioritas;
        this.prioritas = prioritasBaru;
        this.riwayatEskalasi.add(new RiwayatEskalasi(lama, prioritasBaru, alasanMedis, idPetugas, waktuEskalasiMillis));
    }

    public void tandaiDitangani(String idDokter, String idRuang, List<String> idFasilitas, long waktuMulaiMillis) {
        this.idDokter = idDokter;
        this.idRuang = idRuang;
        this.daftarIdFasilitas.clear();
        if (idFasilitas != null) {
            this.daftarIdFasilitas.addAll(idFasilitas);
        }
        this.waktuMulaiTanganiMillis = waktuMulaiMillis;
        this.status = StatusAntrean.DITANGANI;
    }

    public void selesaikan(CatatanTindakan catatan) throws InvalidTriageException {
        if (status != StatusAntrean.DITANGANI) {
            throw new InvalidTriageException("Hanya tiket yang sedang DITANGANI yang dapat diselesaikan.");
        }
        if (catatan == null) {
            throw new InvalidTriageException("Catatan tindakan dokter wajib disertakan.");
        }
        this.catatanTindakan = catatan;
        this.waktuSelesaiMillis = catatan.getWaktuSelesaiMillis();
        this.status = StatusAntrean.SELESAI;
    }

    /**
     * Factory rehydration untuk memulihkan state TiketAntrean dari penyimpanan persisten (Firestore)
     * tanpa membuka public setter bebas atau no-arg constructor (menjaga Encapsulation).
     */
    public static TiketAntrean restore(
            String idTiket,
            String nomorTiket,
            Pasien pasien,
            TandaVital tandaVital,
            String keluhanUtama,
            PrioritasTriase prioritasRekomendasi,
            PrioritasTriase prioritasDitetapkan,
            StatusAntrean status,
            long waktuKedatanganMillis,
            long waktuMulaiTanganiMillis,
            long waktuSelesaiMillis,
            String idPetugasTriase,
            String idDokter,
            String idRuang,
            List<String> daftarIdFasilitas,
            List<RiwayatEskalasi> riwayatEskalasi,
            CatatanTindakan catatanTindakan
    ) throws InvalidTriageException {
        TiketAntrean tiket = new TiketAntrean(
                idTiket,
                nomorTiket,
                pasien,
                tandaVital,
                keluhanUtama,
                prioritasRekomendasi,
                prioritasDitetapkan,
                waktuKedatanganMillis,
                idPetugasTriase
        );
        tiket.status = status == null ? StatusAntrean.MENUNGGU : status;
        tiket.waktuMulaiTanganiMillis = waktuMulaiTanganiMillis;
        tiket.waktuSelesaiMillis = waktuSelesaiMillis;
        tiket.idDokter = idDokter;
        tiket.idRuang = idRuang;
        if (daftarIdFasilitas != null) {
            tiket.daftarIdFasilitas.addAll(daftarIdFasilitas);
        }
        if (riwayatEskalasi != null) {
            tiket.riwayatEskalasi.addAll(riwayatEskalasi);
        }
        tiket.catatanTindakan = catatanTindakan;
        return tiket;
    }

    @Override
    public int compareTo(TiketAntrean lain) {
        int skorCompare = Integer.compare(lain.hitungSkorPrioritas(), this.hitungSkorPrioritas());
        if (skorCompare != 0) {
            return skorCompare;
        }
        return Long.compare(this.waktuKedatanganMillis, lain.waktuKedatanganMillis);
    }
}
