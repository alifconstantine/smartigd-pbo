package id.ac.unsil.pbo.smartigd.model;

import id.ac.unsil.pbo.smartigd.model.contract.Allocatable;
import id.ac.unsil.pbo.smartigd.model.room.RuangPemeriksaan;
import id.ac.unsil.pbo.smartigd.model.user.Dokter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Representasi sesi alokasi penanganan pasien aktif di IGD.
 * Menerapkan Aggregation terhadap Dokter, RuangPemeriksaan, dan List<FasilitasPelayanan>
 * (resource tetap eksis di IGD setelah penanganan selesai dan dibebaskan kembali).
 */
public class AlokasiPenanganan {
    private final String idAlokasi;
    private final TiketAntrean tiket;
    private final Dokter dokter;
    private final RuangPemeriksaan ruang;
    private final List<FasilitasPelayanan> daftarFasilitas;
    private final long waktuMulaiMillis;
    private long waktuSelesaiMillis;
    private boolean aktif;

    public AlokasiPenanganan(
            String idAlokasi,
            TiketAntrean tiket,
            Dokter dokter,
            RuangPemeriksaan ruang,
            List<FasilitasPelayanan> daftarFasilitas,
            long waktuMulaiMillis
    ) {
        this.idAlokasi = idAlokasi;
        this.tiket = tiket;
        this.dokter = dokter;
        this.ruang = ruang;
        this.daftarFasilitas = daftarFasilitas == null
                ? new ArrayList<>()
                : new ArrayList<>(daftarFasilitas);
        this.waktuMulaiMillis = waktuMulaiMillis;
        this.aktif = true;
    }

    public String getIdAlokasi() {
        return idAlokasi;
    }

    public TiketAntrean getTiket() {
        return tiket;
    }

    public Dokter getDokter() {
        return dokter;
    }

    public RuangPemeriksaan getRuang() {
        return ruang;
    }

    public List<FasilitasPelayanan> getDaftarFasilitas() {
        return Collections.unmodifiableList(daftarFasilitas);
    }

    public long getWaktuMulaiMillis() {
        return waktuMulaiMillis;
    }

    public long getWaktuSelesaiMillis() {
        return waktuSelesaiMillis;
    }

    public boolean isAktif() {
        return aktif;
    }

    /**
     * Membebaskan seluruh resource yang terikat secara polimorfik melalui interface Allocatable.
     */
    public void bebaskanSemuaResource(long waktuSelesaiMillis) {
        if (!aktif) {
            return;
        }
        List<Allocatable> semuaResource = new ArrayList<>();
        semuaResource.add(dokter);
        semuaResource.add(ruang);
        semuaResource.addAll(daftarFasilitas);

        for (Allocatable resource : semuaResource) {
            resource.bebaskan();
        }
        this.waktuSelesaiMillis = waktuSelesaiMillis;
        this.aktif = false;
    }
}
