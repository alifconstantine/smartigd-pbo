package id.ac.unsil.pbo.smartigd.model.contract;

import id.ac.unsil.pbo.smartigd.model.enums.PrioritasTriase;

/**
 * Kontrak abstraksi bagi entitas yang dapat diprioritaskan dalam antrean cerdas IGD.
 */
public interface Prioritizable {
    PrioritasTriase getPrioritas();

    long getWaktuKedatanganMillis();

    /**
     * Menghitung skor prioritas dinamis pada referensi waktu tertentu (memperhitungkan aging).
     */
    int hitungSkorPrioritas(long currentTimeMillis);

    /**
     * Overload: menghitung skor prioritas dasar tanpa tambahan aging (pada waktu kedatangan).
     */
    default int hitungSkorPrioritas() {
        return hitungSkorPrioritas(getWaktuKedatanganMillis());
    }
}
