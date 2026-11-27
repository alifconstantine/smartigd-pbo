package id.ac.unsil.pbo.smartigd.model;

import id.ac.unsil.pbo.smartigd.model.enums.PrioritasTriase;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

/**
 * Snapshot statistik & okupansi IGD secara realtime untuk dashboard Admin, Triase, dan Dokter.
 */
public final class StatistikIGD {
    private final Map<PrioritasTriase, Integer> menungguPerPrioritas;
    private final int totalMenunggu;
    private final int totalDitangani;
    private final int totalSelesai;
    private final int dokterTersedia;
    private final int totalDokter;
    private final int ruangKosong;
    private final int ruangTerisi;
    private final int ruangSterilisasi;
    private final int totalRuang;
    private final int fasilitasTersedia;
    private final int totalFasilitas;
    private final long rataRataWaktuTungguMenit;

    public StatistikIGD(
            Map<PrioritasTriase, Integer> menungguPerPrioritas,
            int totalMenunggu,
            int totalDitangani,
            int totalSelesai,
            int dokterTersedia,
            int totalDokter,
            int ruangKosong,
            int ruangTerisi,
            int ruangSterilisasi,
            int totalRuang,
            int fasilitasTersedia,
            int totalFasilitas,
            long rataRataWaktuTungguMenit
    ) {
        Map<PrioritasTriase, Integer> copy = new EnumMap<>(PrioritasTriase.class);
        for (PrioritasTriase p : PrioritasTriase.values()) {
            copy.put(p, menungguPerPrioritas == null ? 0 : menungguPerPrioritas.getOrDefault(p, 0));
        }
        this.menungguPerPrioritas = Collections.unmodifiableMap(copy);
        this.totalMenunggu = totalMenunggu;
        this.totalDitangani = totalDitangani;
        this.totalSelesai = totalSelesai;
        this.dokterTersedia = dokterTersedia;
        this.totalDokter = totalDokter;
        this.ruangKosong = ruangKosong;
        this.ruangTerisi = ruangTerisi;
        this.ruangSterilisasi = ruangSterilisasi;
        this.totalRuang = totalRuang;
        this.fasilitasTersedia = fasilitasTersedia;
        this.totalFasilitas = totalFasilitas;
        this.rataRataWaktuTungguMenit = rataRataWaktuTungguMenit;
    }

    public Map<PrioritasTriase, Integer> getMenungguPerPrioritas() {
        return menungguPerPrioritas;
    }

    public int getJumlahMenungguMerah() {
        return menungguPerPrioritas.getOrDefault(PrioritasTriase.MERAH, 0);
    }

    public int getJumlahMenungguKuning() {
        return menungguPerPrioritas.getOrDefault(PrioritasTriase.KUNING, 0);
    }

    public int getJumlahMenungguHijau() {
        return menungguPerPrioritas.getOrDefault(PrioritasTriase.HIJAU, 0);
    }

    public int getTotalMenunggu() {
        return totalMenunggu;
    }

    public int getTotalDitangani() {
        return totalDitangani;
    }

    public int getTotalSelesai() {
        return totalSelesai;
    }

    public int getDokterTersedia() {
        return dokterTersedia;
    }

    public int getTotalDokter() {
        return totalDokter;
    }

    public int getRuangKosong() {
        return ruangKosong;
    }

    public int getRuangTerisi() {
        return ruangTerisi;
    }

    public int getRuangSterilisasi() {
        return ruangSterilisasi;
    }

    public int getTotalRuang() {
        return totalRuang;
    }

    public int getFasilitasTersedia() {
        return fasilitasTersedia;
    }

    public int getTotalFasilitas() {
        return totalFasilitas;
    }

    public long getRataRataWaktuTungguMenit() {
        return rataRataWaktuTungguMenit;
    }

    public double getPersentaseOkupansiRuang() {
        if (totalRuang == 0) {
            return 0.0;
        }
        return ((double) ruangTerisi / totalRuang) * 100.0;
    }

    public boolean isKondisiPenuh() {
        return totalRuang > 0 && (ruangKosong == 0 || dokterTersedia == 0);
    }
}
