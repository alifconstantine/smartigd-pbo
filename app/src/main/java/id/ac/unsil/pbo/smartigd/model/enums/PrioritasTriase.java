package id.ac.unsil.pbo.smartigd.model.enums;

/**
 * Tingkat prioritas klinis pasien IGD berdasarkan triase.
 */
public enum PrioritasTriase {
    MERAH(3, "Resusitasi", 1000, 15, Integer.MAX_VALUE),
    KUNING(2, "Gawat", 500, 8, 450),
    HIJAU(1, "Semi-Darurat", 100, 6, 450);

    private final int levelUrgensi;
    private final String labelMedis;
    private final int bobotDasar;
    private final int agingPerMenit;
    private final int batasAgingMaksimal;

    PrioritasTriase(
            int levelUrgensi,
            String labelMedis,
            int bobotDasar,
            int agingPerMenit,
            int batasAgingMaksimal
    ) {
        this.levelUrgensi = levelUrgensi;
        this.labelMedis = labelMedis;
        this.bobotDasar = bobotDasar;
        this.agingPerMenit = agingPerMenit;
        this.batasAgingMaksimal = batasAgingMaksimal;
    }

    public int getLevelUrgensi() {
        return levelUrgensi;
    }

    public String getLabelMedis() {
        return labelMedis;
    }

    public int getBobotDasar() {
        return bobotDasar;
    }

    public int getAgingPerMenit() {
        return agingPerMenit;
    }

    public int getBatasAgingMaksimal() {
        return batasAgingMaksimal;
    }

    public boolean lebihTinggiDari(PrioritasTriase lain) {
        return this.levelUrgensi > lain.levelUrgensi;
    }
}
