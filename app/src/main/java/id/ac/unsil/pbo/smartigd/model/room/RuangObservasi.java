package id.ac.unsil.pbo.smartigd.model.room;

import id.ac.unsil.pbo.smartigd.model.enums.JenisFasilitas;
import id.ac.unsil.pbo.smartigd.model.enums.PrioritasTriase;
import id.ac.unsil.pbo.smartigd.model.enums.StatusRuang;

import java.util.Collections;
import java.util.List;

/**
 * Ruang pemeriksaan dan pemantauan untuk pasien prioritas HIJAU (Semi-Darurat).
 */
public class RuangObservasi extends RuangPemeriksaan {
    private int jumlahBed;

    public RuangObservasi(
            String idRuang,
            String kodeRuang,
            String namaRuang,
            StatusRuang statusRuang,
            String tiketAktifId,
            int jumlahBed
    ) {
        super(idRuang, kodeRuang, namaRuang, statusRuang, tiketAktifId);
        if (jumlahBed <= 0) {
            throw new IllegalArgumentException("Jumlah bed ruang observasi minimal 1.");
        }
        this.jumlahBed = jumlahBed;
    }

    public RuangObservasi(String idRuang, String kodeRuang, String namaRuang, int jumlahBed) {
        this(idRuang, kodeRuang, namaRuang, StatusRuang.KOSONG, null, jumlahBed);
    }

    public int getJumlahBed() {
        return jumlahBed;
    }

    public void setJumlahBed(int jumlahBed) {
        if (jumlahBed <= 0) {
            throw new IllegalArgumentException("Jumlah bed ruang observasi minimal 1.");
        }
        this.jumlahBed = jumlahBed;
    }

    @Override
    public String getJenisRuang() {
        return "OBSERVASI";
    }

    @Override
    public PrioritasTriase getPrioritasUtama() {
        return PrioritasTriase.HIJAU;
    }

    @Override
    public int getEstimasiDurasiDasarMenit() {
        return 15;
    }

    @Override
    public boolean isCocokUntuk(PrioritasTriase prioritas) {
        return prioritas == PrioritasTriase.HIJAU;
    }

    @Override
    public boolean butuhSterilisasiSetelahPakai() {
        return false;
    }

    @Override
    public List<JenisFasilitas> getFasilitasWajib() {
        return Collections.emptyList();
    }
}
