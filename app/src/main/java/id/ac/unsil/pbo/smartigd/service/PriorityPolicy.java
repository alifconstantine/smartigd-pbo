package id.ac.unsil.pbo.smartigd.service;

import id.ac.unsil.pbo.smartigd.model.enums.PrioritasTriase;

/**
 * Kebijakan perhitungan skor prioritas dinamis beserta mekanisme anti-starvation aging.
 *
 * Aturan klinis:
 * - MERAH  : 1000 + 15 * menitMenunggu (tanpa cap; pasien kritis tidak pernah disalip non-MERAH)
 * - KUNING : 500  + min(450, 8 * menitMenunggu) -> skor maks 950 (< 1000)
 * - HIJAU  : 100  + min(450, 6 * menitMenunggu) -> skor maks 550 (dapat menyalip KUNING baru setelah tunggu lama, tetap < MERAH)
 */
public final class PriorityPolicy {
    private PriorityPolicy() {
    }

    public static int hitungSkor(
            PrioritasTriase prioritas,
            long waktuKedatanganMillis,
            long currentTimeMillis
    ) {
        if (prioritas == null) {
            return 0;
        }
        long selisihMillis = Math.max(0L, currentTimeMillis - waktuKedatanganMillis);
        long menitMenunggu = selisihMillis / 60_000L;
        long bonusAging = menitMenunggu * prioritas.getAgingPerMenit();
        int bonusTerkontrol = (int) Math.min(bonusAging, (long) prioritas.getBatasAgingMaksimal());
        return prioritas.getBobotDasar() + bonusTerkontrol;
    }
}
