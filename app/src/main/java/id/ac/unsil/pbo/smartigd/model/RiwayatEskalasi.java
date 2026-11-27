package id.ac.unsil.pbo.smartigd.model;

import id.ac.unsil.pbo.smartigd.model.enums.PrioritasTriase;

/**
 * Catatan historis perubahan (eskalasi) prioritas pasien selama menunggu di IGD.
 * Dimiliki secara Composition oleh TiketAntrean.
 */
public final class RiwayatEskalasi {
    private final PrioritasTriase prioritasSebelumnya;
    private final PrioritasTriase prioritasBaru;
    private final String alasanMedis;
    private final String idPetugas;
    private final long waktuEskalasiMillis;

    public RiwayatEskalasi(
            PrioritasTriase prioritasSebelumnya,
            PrioritasTriase prioritasBaru,
            String alasanMedis,
            String idPetugas,
            long waktuEskalasiMillis
    ) {
        this.prioritasSebelumnya = prioritasSebelumnya;
        this.prioritasBaru = prioritasBaru;
        this.alasanMedis = alasanMedis == null ? "" : alasanMedis.trim();
        this.idPetugas = idPetugas == null ? "" : idPetugas.trim();
        this.waktuEskalasiMillis = waktuEskalasiMillis;
    }

    public PrioritasTriase getPrioritasSebelumnya() {
        return prioritasSebelumnya;
    }

    public PrioritasTriase getPrioritasBaru() {
        return prioritasBaru;
    }

    public String getAlasanMedis() {
        return alasanMedis;
    }

    public String getIdPetugas() {
        return idPetugas;
    }

    public long getWaktuEskalasiMillis() {
        return waktuEskalasiMillis;
    }
}
