package id.ac.unsil.pbo.smartigd.model.room;

import id.ac.unsil.pbo.smartigd.model.enums.JenisFasilitas;
import id.ac.unsil.pbo.smartigd.model.enums.PrioritasTriase;
import id.ac.unsil.pbo.smartigd.model.enums.StatusRuang;

import java.util.Collections;
import java.util.List;

/**
 * Ruang pemeriksaan untuk pasien prioritas KUNING (Gawat) serta fallback untuk HIJAU.
 */
public class RuangTindakan extends RuangPemeriksaan {
    private static final List<JenisFasilitas> FASILITAS_WAJIB = Collections.singletonList(
            JenisFasilitas.OKSIGEN
    );

    private boolean mendukungBedahMinor;

    public RuangTindakan(
            String idRuang,
            String kodeRuang,
            String namaRuang,
            StatusRuang statusRuang,
            String tiketAktifId,
            boolean mendukungBedahMinor
    ) {
        super(idRuang, kodeRuang, namaRuang, statusRuang, tiketAktifId);
        this.mendukungBedahMinor = mendukungBedahMinor;
    }

    public RuangTindakan(String idRuang, String kodeRuang, String namaRuang, boolean mendukungBedahMinor) {
        this(idRuang, kodeRuang, namaRuang, StatusRuang.KOSONG, null, mendukungBedahMinor);
    }

    public boolean isMendukungBedahMinor() {
        return mendukungBedahMinor;
    }

    public void setMendukungBedahMinor(boolean mendukungBedahMinor) {
        this.mendukungBedahMinor = mendukungBedahMinor;
    }

    @Override
    public String getJenisRuang() {
        return "TINDAKAN";
    }

    @Override
    public PrioritasTriase getPrioritasUtama() {
        return PrioritasTriase.KUNING;
    }

    @Override
    public int getEstimasiDurasiDasarMenit() {
        return 25;
    }

    @Override
    public boolean isCocokUntuk(PrioritasTriase prioritas) {
        return prioritas == PrioritasTriase.KUNING || prioritas == PrioritasTriase.HIJAU;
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
