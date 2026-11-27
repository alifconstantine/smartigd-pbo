package id.ac.unsil.pbo.smartigd.model.room;

import id.ac.unsil.pbo.smartigd.model.enums.JenisFasilitas;
import id.ac.unsil.pbo.smartigd.model.enums.PrioritasTriase;
import id.ac.unsil.pbo.smartigd.model.enums.StatusRuang;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Ruang khusus pasien kritis prioritas MERAH (Resusitasi).
 */
public class RuangResusitasi extends RuangPemeriksaan {
    private static final List<JenisFasilitas> FASILITAS_WAJIB = Collections.unmodifiableList(Arrays.asList(
            JenisFasilitas.MONITOR_EKG,
            JenisFasilitas.OKSIGEN
    ));

    private int kapasitasAlatKritis;

    public RuangResusitasi(
            String idRuang,
            String kodeRuang,
            String namaRuang,
            StatusRuang statusRuang,
            String tiketAktifId,
            int kapasitasAlatKritis
    ) {
        super(idRuang, kodeRuang, namaRuang, statusRuang, tiketAktifId);
        if (kapasitasAlatKritis <= 0) {
            throw new IllegalArgumentException("Kapasitas alat kritis minimal 1.");
        }
        this.kapasitasAlatKritis = kapasitasAlatKritis;
    }

    public RuangResusitasi(String idRuang, String kodeRuang, String namaRuang, int kapasitasAlatKritis) {
        this(idRuang, kodeRuang, namaRuang, StatusRuang.KOSONG, null, kapasitasAlatKritis);
    }

    public int getKapasitasAlatKritis() {
        return kapasitasAlatKritis;
    }

    public void setKapasitasAlatKritis(int kapasitasAlatKritis) {
        if (kapasitasAlatKritis <= 0) {
            throw new IllegalArgumentException("Kapasitas alat kritis minimal 1.");
        }
        this.kapasitasAlatKritis = kapasitasAlatKritis;
    }

    @Override
    public String getJenisRuang() {
        return "RESUSITASI";
    }

    @Override
    public PrioritasTriase getPrioritasUtama() {
        return PrioritasTriase.MERAH;
    }

    @Override
    public int getEstimasiDurasiDasarMenit() {
        return 45;
    }

    @Override
    public boolean isCocokUntuk(PrioritasTriase prioritas) {
        // Ruang Resusitasi dicadangkan eksklusif untuk pasien MERAH agar tidak habis oleh kasus ringan.
        return prioritas == PrioritasTriase.MERAH;
    }

    @Override
    public boolean butuhSterilisasiSetelahPakai() {
        return true;
    }

    @Override
    public List<JenisFasilitas> getFasilitasWajib() {
        return FASILITAS_WAJIB;
    }
}
