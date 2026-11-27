package id.ac.unsil.pbo.smartigd.model;

import id.ac.unsil.pbo.smartigd.exception.InvalidTriageException;
import id.ac.unsil.pbo.smartigd.model.enums.StatusAkhirPasien;

/**
 * Catatan hasil tindakan medis dokter ketika menyelesaikan penanganan pasien.
 * Dimiliki secara Composition oleh TiketAntrean.
 */
public final class CatatanTindakan {
    private final String diagnosisAwal;
    private final String ringkasanTindakan;
    private final StatusAkhirPasien statusAkhir;
    private final String idDokter;
    private final long waktuSelesaiMillis;

    public CatatanTindakan(
            String diagnosisAwal,
            String ringkasanTindakan,
            StatusAkhirPasien statusAkhir,
            String idDokter,
            long waktuSelesaiMillis
    ) throws InvalidTriageException {
        if (diagnosisAwal == null || diagnosisAwal.trim().isEmpty()) {
            throw new InvalidTriageException("Diagnosis awal wajib diisi sebelum menyelesaikan penanganan.");
        }
        if (ringkasanTindakan == null || ringkasanTindakan.trim().isEmpty()) {
            throw new InvalidTriageException("Ringkasan tindakan medis wajib diisi.");
        }
        if (statusAkhir == null) {
            throw new InvalidTriageException("Status akhir pasien wajib dipilih (Pulang/Rawat Inap/Dirujuk).");
        }
        this.diagnosisAwal = diagnosisAwal.trim();
        this.ringkasanTindakan = ringkasanTindakan.trim();
        this.statusAkhir = statusAkhir;
        this.idDokter = idDokter == null ? "" : idDokter.trim();
        this.waktuSelesaiMillis = waktuSelesaiMillis;
    }

    public String getDiagnosisAwal() {
        return diagnosisAwal;
    }

    public String getRingkasanTindakan() {
        return ringkasanTindakan;
    }

    public StatusAkhirPasien getStatusAkhir() {
        return statusAkhir;
    }

    public String getIdDokter() {
        return idDokter;
    }

    public long getWaktuSelesaiMillis() {
        return waktuSelesaiMillis;
    }
}
