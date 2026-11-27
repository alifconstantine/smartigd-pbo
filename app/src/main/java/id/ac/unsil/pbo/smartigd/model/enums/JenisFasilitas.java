package id.ac.unsil.pbo.smartigd.model.enums;

/**
 * Kategori peralatan / fasilitas pelayanan medis di IGD.
 */
public enum JenisFasilitas {
    VENTILATOR("Ventilator"),
    DEFIBRILLATOR("Defibrillator"),
    MONITOR_EKG("Monitor EKG"),
    OKSIGEN("Tabung / Central Oksigen"),
    INFUS_PUMP("Infus Pump"),
    SUCTION_UNIT("Suction Unit");

    private final String label;

    JenisFasilitas(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
