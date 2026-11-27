package id.ac.unsil.pbo.smartigd.model;

import id.ac.unsil.pbo.smartigd.exception.ResourceNotAvailableException;
import id.ac.unsil.pbo.smartigd.model.contract.Allocatable;
import id.ac.unsil.pbo.smartigd.model.enums.JenisFasilitas;
import id.ac.unsil.pbo.smartigd.model.enums.StatusFasilitas;

/**
 * Entitas fasilitas / peralatan pelayanan medis di IGD (Ventilator, Defibrillator, Monitor EKG, Oksigen, dll.).
 * Mengimplementasikan Allocatable.
 */
public class FasilitasPelayanan implements Allocatable {
    private final String idFasilitas;
    private final String kodeAlat;
    private String namaAlat;
    private final JenisFasilitas jenis;
    private StatusFasilitas status;
    private String tiketAktifId;

    public FasilitasPelayanan(
            String idFasilitas,
            String kodeAlat,
            String namaAlat,
            JenisFasilitas jenis,
            StatusFasilitas status,
            String tiketAktifId
    ) {
        if (idFasilitas == null || idFasilitas.trim().isEmpty()) {
            throw new IllegalArgumentException("ID fasilitas tidak boleh kosong.");
        }
        if (kodeAlat == null || kodeAlat.trim().isEmpty()) {
            throw new IllegalArgumentException("Kode alat tidak boleh kosong.");
        }
        if (namaAlat == null || namaAlat.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama alat tidak boleh kosong.");
        }
        if (jenis == null) {
            throw new IllegalArgumentException("Jenis fasilitas tidak boleh null.");
        }
        this.idFasilitas = idFasilitas.trim();
        this.kodeAlat = kodeAlat.trim().toUpperCase();
        this.namaAlat = namaAlat.trim();
        this.jenis = jenis;
        this.status = status == null ? StatusFasilitas.TERSEDIA : status;
        this.tiketAktifId = tiketAktifId;
    }

    public FasilitasPelayanan(String idFasilitas, String kodeAlat, String namaAlat, JenisFasilitas jenis) {
        this(idFasilitas, kodeAlat, namaAlat, jenis, StatusFasilitas.TERSEDIA, null);
    }

    public String getIdFasilitas() {
        return idFasilitas;
    }

    public String getKodeAlat() {
        return kodeAlat;
    }

    public String getNamaAlat() {
        return namaAlat;
    }

    public void setNamaAlat(String namaAlat) {
        if (namaAlat == null || namaAlat.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama alat tidak boleh kosong.");
        }
        this.namaAlat = namaAlat.trim();
    }

    public JenisFasilitas getJenis() {
        return jenis;
    }

    public StatusFasilitas getStatus() {
        return status;
    }

    public void setDalamPerawatan(boolean dalamPerawatan) throws ResourceNotAvailableException {
        if (status == StatusFasilitas.DIGUNAKAN && dalamPerawatan) {
            throw new ResourceNotAvailableException(
                    "FASILITAS",
                    "Alat " + namaAlat + " sedang dipakai oleh tiket " + tiketAktifId + "."
            );
        }
        this.status = dalamPerawatan ? StatusFasilitas.PERAWATAN : StatusFasilitas.TERSEDIA;
    }

    @Override
    public String getId() {
        return idFasilitas;
    }

    @Override
    public String getNama() {
        return namaAlat;
    }

    @Override
    public boolean isTersedia() {
        return status == StatusFasilitas.TERSEDIA && tiketAktifId == null;
    }

    @Override
    public String getTiketAktifId() {
        return tiketAktifId;
    }

    @Override
    public void alokasikan(String tiketId) throws ResourceNotAvailableException {
        if (!isTersedia()) {
            throw new ResourceNotAvailableException(
                    "FASILITAS",
                    "Fasilitas " + namaAlat + " tidak tersedia (" + status.getLabel() + ")."
            );
        }
        if (tiketId == null || tiketId.trim().isEmpty()) {
            throw new IllegalArgumentException("ID tiket tidak boleh kosong saat alokasi fasilitas.");
        }
        this.tiketAktifId = tiketId.trim();
        this.status = StatusFasilitas.DIGUNAKAN;
    }

    @Override
    public void bebaskan() {
        this.tiketAktifId = null;
        if (this.status == StatusFasilitas.DIGUNAKAN) {
            this.status = StatusFasilitas.TERSEDIA;
        }
    }

    @Override
    public String getRingkasanResource() {
        return kodeAlat + " - " + namaAlat + " (" + jenis.getLabel() + ") [" + status.getLabel() + "]";
    }
}
