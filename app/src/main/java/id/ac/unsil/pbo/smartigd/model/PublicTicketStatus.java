package id.ac.unsil.pbo.smartigd.model;

import id.ac.unsil.pbo.smartigd.model.enums.PrioritasTriase;
import id.ac.unsil.pbo.smartigd.model.enums.StatusAntrean;

/**
 * Proyeksi non-sensitif tiket antrean untuk akses publik Guest (Pasien/Keluarga tanpa login).
 * Disinkronkan ke koleksi Firestore `public_ticket_status/{nomorTiket}`.
 */
public final class PublicTicketStatus {
    private final String nomorTiket;
    private final String kodeVerifikasi;
    private final String inisialPasien;
    private final PrioritasTriase prioritas;
    private final StatusAntrean status;
    private final int posisiAntrean;
    private final int estimasiTungguMenit;
    private final String namaDokter;
    private final String namaRuang;
    private final long updatedAtMillis;

    public PublicTicketStatus(
            String nomorTiket,
            String inisialPasien,
            PrioritasTriase prioritas,
            StatusAntrean status,
            int posisiAntrean,
            int estimasiTungguMenit,
            String namaDokter,
            String namaRuang,
            long updatedAtMillis
    ) {
        this(nomorTiket, "", inisialPasien, prioritas, status, posisiAntrean, estimasiTungguMenit, namaDokter, namaRuang, updatedAtMillis);
    }

    public PublicTicketStatus(
            String nomorTiket,
            String kodeVerifikasi,
            String inisialPasien,
            PrioritasTriase prioritas,
            StatusAntrean status,
            int posisiAntrean,
            int estimasiTungguMenit,
            String namaDokter,
            String namaRuang,
            long updatedAtMillis
    ) {
        this.nomorTiket = nomorTiket;
        this.kodeVerifikasi = kodeVerifikasi == null ? "" : kodeVerifikasi.trim();
        this.inisialPasien = inisialPasien;
        this.prioritas = prioritas;
        this.status = status;
        this.posisiAntrean = posisiAntrean;
        this.estimasiTungguMenit = estimasiTungguMenit;
        this.namaDokter = namaDokter == null ? "" : namaDokter;
        this.namaRuang = namaRuang == null ? "" : namaRuang;
        this.updatedAtMillis = updatedAtMillis;
    }

    public String getNomorTiket() {
        return nomorTiket;
    }

    public String getKodeVerifikasi() {
        return kodeVerifikasi;
    }

    public boolean cocokkanKode(String inputKode) {
        if (kodeVerifikasi.isEmpty()) {
            return true;
        }
        return inputKode != null && kodeVerifikasi.equals(inputKode.trim());
    }

    public String getInisialPasien() {
        return inisialPasien;
    }

    public PrioritasTriase getPrioritas() {
        return prioritas;
    }

    public StatusAntrean getStatus() {
        return status;
    }

    public int getPosisiAntrean() {
        return posisiAntrean;
    }

    public int getEstimasiTungguMenit() {
        return estimasiTungguMenit;
    }

    public String getNamaDokter() {
        return namaDokter;
    }

    public String getNamaRuang() {
        return namaRuang;
    }

    public long getUpdatedAtMillis() {
        return updatedAtMillis;
    }
}
