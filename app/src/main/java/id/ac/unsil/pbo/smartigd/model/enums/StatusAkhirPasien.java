package id.ac.unsil.pbo.smartigd.model.enums;

/**
 * Keputusan akhir dokter setelah penanganan IGD selesai.
 */
public enum StatusAkhirPasien {
    PULANG("Pulang / Rawat Jalan"),
    RAWAT_INAP("Rawat Inap"),
    DIRUJUK("Dirujuk ke RS Lain");

    private final String label;

    StatusAkhirPasien(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
