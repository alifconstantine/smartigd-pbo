package id.ac.unsil.pbo.smartigd.model.enums;

/**
 * Skala kesadaran cepat klinis AVPU untuk triase IGD.
 */
public enum TingkatKesadaran {
    ALERT("Sadar Penuh (A)"),
    VOICE("Respons Suara (V)"),
    PAIN("Respons Nyeri (P)"),
    UNRESPONSIVE("Tidak Sadar (U)");

    private final String label;

    TingkatKesadaran(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
