package id.ac.unsil.pbo.smartigd.model.enums;

/**
 * Siklus status tiket antrean pasien di IGD.
 */
public enum StatusAntrean {
    MENUNGGU("Menunggu"),
    DIPANGGIL("Dipanggil"),
    DITANGANI("Sedang Ditangani"),
    SELESAI("Selesai"),
    BATAL("Dibatalkan");

    private final String label;

    StatusAntrean(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
