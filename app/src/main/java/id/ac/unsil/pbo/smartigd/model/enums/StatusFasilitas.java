package id.ac.unsil.pbo.smartigd.model.enums;

/**
 * Status operasional fasilitas / alat medis IGD.
 */
public enum StatusFasilitas {
    TERSEDIA("Tersedia"),
    DIGUNAKAN("Digunakan"),
    PERAWATAN("Dalam Perawatan");

    private final String label;

    StatusFasilitas(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
