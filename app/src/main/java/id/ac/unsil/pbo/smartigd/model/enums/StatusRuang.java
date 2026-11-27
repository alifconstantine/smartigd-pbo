package id.ac.unsil.pbo.smartigd.model.enums;

/**
 * Status operasional ruang pemeriksaan IGD.
 */
public enum StatusRuang {
    KOSONG("Kosong"),
    TERISI("Terisi"),
    STERILISASI("Sterilisasi");

    private final String label;

    StatusRuang(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
