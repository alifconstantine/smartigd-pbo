package id.ac.unsil.pbo.smartigd.model.room;

import id.ac.unsil.pbo.smartigd.exception.ResourceNotAvailableException;
import id.ac.unsil.pbo.smartigd.model.TandaVital;
import id.ac.unsil.pbo.smartigd.model.contract.Allocatable;
import id.ac.unsil.pbo.smartigd.model.enums.JenisFasilitas;
import id.ac.unsil.pbo.smartigd.model.enums.PrioritasTriase;
import id.ac.unsil.pbo.smartigd.model.enums.StatusRuang;

import java.util.List;

/**
 * Abstract base class untuk seluruh ruang pemeriksaan IGD.
 * Mengimplementasikan Allocatable agar dapat dialokasikan secara polimorfik.
 */
public abstract class RuangPemeriksaan implements Allocatable {
    private final String idRuang;
    private final String kodeRuang;
    private String namaRuang;
    private StatusRuang statusRuang;
    private String tiketAktifId;

    protected RuangPemeriksaan(
            String idRuang,
            String kodeRuang,
            String namaRuang,
            StatusRuang statusRuang,
            String tiketAktifId
    ) {
        if (idRuang == null || idRuang.trim().isEmpty()) {
            throw new IllegalArgumentException("ID ruang tidak boleh kosong.");
        }
        if (kodeRuang == null || kodeRuang.trim().isEmpty()) {
            throw new IllegalArgumentException("Kode ruang tidak boleh kosong.");
        }
        if (namaRuang == null || namaRuang.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama ruang tidak boleh kosong.");
        }
        this.idRuang = idRuang.trim();
        this.kodeRuang = kodeRuang.trim().toUpperCase();
        this.namaRuang = namaRuang.trim();
        this.statusRuang = statusRuang == null ? StatusRuang.KOSONG : statusRuang;
        this.tiketAktifId = tiketAktifId;
    }

    public String getIdRuang() {
        return idRuang;
    }

    public String getKodeRuang() {
        return kodeRuang;
    }

    public String getNamaRuang() {
        return namaRuang;
    }

    public void setNamaRuang(String namaRuang) {
        if (namaRuang == null || namaRuang.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama ruang tidak boleh kosong.");
        }
        this.namaRuang = namaRuang.trim();
    }

    public StatusRuang getStatusRuang() {
        return statusRuang;
    }

    public abstract String getJenisRuang();

    public abstract PrioritasTriase getPrioritasUtama();

    public abstract int getEstimasiDurasiDasarMenit();

    public abstract boolean isCocokUntuk(PrioritasTriase prioritas);

    public abstract boolean butuhSterilisasiSetelahPakai();

    public abstract List<JenisFasilitas> getFasilitasWajib();

    /**
     * Polymorphic method untuk menghitung estimasi durasi penanganan berdasarkan kondisi vital.
     */
    public int hitungEstimasiDurasiMenit(TandaVital tandaVital) {
        int dasar = getEstimasiDurasiDasarMenit();
        if (tandaVital != null && tandaVital.isKritis()) {
            return dasar + 15;
        }
        return dasar;
    }

    /**
     * Menandai proses sterilisasi selesai sehingga ruang siap dipakai kembali.
     */
    public void selesaikanSterilisasi() throws ResourceNotAvailableException {
        if (this.statusRuang == StatusRuang.TERISI) {
            throw new ResourceNotAvailableException(
                    "RUANG",
                    "Ruang " + namaRuang + " masih terisi oleh tiket " + tiketAktifId + "."
            );
        }
        this.statusRuang = StatusRuang.KOSONG;
        this.tiketAktifId = null;
    }

    @Override
    public String getId() {
        return idRuang;
    }

    @Override
    public String getNama() {
        return namaRuang;
    }

    @Override
    public boolean isTersedia() {
        return statusRuang == StatusRuang.KOSONG && tiketAktifId == null;
    }

    @Override
    public String getTiketAktifId() {
        return tiketAktifId;
    }

    @Override
    public void alokasikan(String tiketId) throws ResourceNotAvailableException {
        if (!isTersedia()) {
            throw new ResourceNotAvailableException(
                    "RUANG",
                    "Ruang " + namaRuang + " tidak tersedia (status: " + statusRuang.getLabel() + ")."
            );
        }
        if (tiketId == null || tiketId.trim().isEmpty()) {
            throw new IllegalArgumentException("ID tiket tidak boleh kosong saat alokasi ruang.");
        }
        this.tiketAktifId = tiketId.trim();
        this.statusRuang = StatusRuang.TERISI;
    }

    @Override
    public void bebaskan() {
        this.tiketAktifId = null;
        this.statusRuang = butuhSterilisasiSetelahPakai() ? StatusRuang.STERILISASI : StatusRuang.KOSONG;
    }

    @Override
    public String getRingkasanResource() {
        return kodeRuang + " - " + namaRuang + " (" + getJenisRuang() + ") [" + statusRuang.getLabel() + "]";
    }
}
