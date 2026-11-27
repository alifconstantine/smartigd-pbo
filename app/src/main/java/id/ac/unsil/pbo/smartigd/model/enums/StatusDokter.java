package id.ac.unsil.pbo.smartigd.model.enums;

/**
 * Status ketersediaan jaga dokter IGD.
 */
public enum StatusDokter {
    TERSEDIA("Tersedia"),
    MENANGANI("Menangani Pasien"),
    ISTIRAHAT("Istirahat");

    private final String label;

    StatusDokter(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
