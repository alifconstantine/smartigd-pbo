package id.ac.unsil.pbo.smartigd.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Laporan ringkas hasil simulasi lonjakan pasien IGD untuk Role ADMIN.
 */
public final class HasilSimulasi {
    private final int totalPasienDibangkitkan;
    private final int totalBerhasilDialokasikan;
    private final int totalMasihMenunggu;
    private final List<String> logKejadian;
    private final List<String> bottleneckTerdeteksi;
    private final StatistikIGD statistikAkhir;

    public HasilSimulasi(
            int totalPasienDibangkitkan,
            int totalBerhasilDialokasikan,
            int totalMasihMenunggu,
            List<String> logKejadian,
            List<String> bottleneckTerdeteksi,
            StatistikIGD statistikAkhir
    ) {
        this.totalPasienDibangkitkan = totalPasienDibangkitkan;
        this.totalBerhasilDialokasikan = totalBerhasilDialokasikan;
        this.totalMasihMenunggu = totalMasihMenunggu;
        this.logKejadian = Collections.unmodifiableList(new ArrayList<>(logKejadian));
        this.bottleneckTerdeteksi = Collections.unmodifiableList(new ArrayList<>(bottleneckTerdeteksi));
        this.statistikAkhir = statistikAkhir;
    }

    public int getTotalPasienDibangkitkan() {
        return totalPasienDibangkitkan;
    }

    public int getTotalBerhasilDialokasikan() {
        return totalBerhasilDialokasikan;
    }

    public int getTotalMasihMenunggu() {
        return totalMasihMenunggu;
    }

    public List<String> getLogKejadian() {
        return logKejadian;
    }

    public List<String> getBottleneckTerdeteksi() {
        return bottleneckTerdeteksi;
    }

    public StatistikIGD getStatistikAkhir() {
        return statistikAkhir;
    }
}
