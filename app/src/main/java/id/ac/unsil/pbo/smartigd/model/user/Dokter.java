package id.ac.unsil.pbo.smartigd.model.user;

import id.ac.unsil.pbo.smartigd.exception.ResourceNotAvailableException;
import id.ac.unsil.pbo.smartigd.model.StatistikIGD;
import id.ac.unsil.pbo.smartigd.model.contract.Allocatable;
import id.ac.unsil.pbo.smartigd.model.enums.PrioritasTriase;
import id.ac.unsil.pbo.smartigd.model.enums.StatusDokter;
import id.ac.unsil.pbo.smartigd.model.enums.UserRole;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Subclass User sekaligus implementasi Allocatable untuk Dokter IGD (Role DOKTER).
 */
public class Dokter extends User implements Allocatable {
    private static final List<String> HAK_AKSES = Collections.unmodifiableList(Arrays.asList(
            "UBAH_STATUS_JAGA",
            "LIHAT_PASIEN_AKTIF",
            "SELESAIKAN_PENANGANAN",
            "LIHAT_RIWAYAT_SENDIRI"
    ));

    private String spesialisasi;
    private StatusDokter statusDokter;
    private String tiketAktifId;

    public Dokter(
            String uid,
            String namaLengkap,
            String email,
            boolean aktif,
            String spesialisasi,
            StatusDokter statusDokter,
            String tiketAktifId
    ) {
        super(uid, namaLengkap, email, aktif);
        if (spesialisasi == null || spesialisasi.trim().isEmpty()) {
            throw new IllegalArgumentException("Spesialisasi dokter tidak boleh kosong.");
        }
        this.spesialisasi = spesialisasi.trim();
        this.statusDokter = statusDokter == null ? StatusDokter.TERSEDIA : statusDokter;
        this.tiketAktifId = tiketAktifId;
    }

    public Dokter(String uid, String namaLengkap, String email, String spesialisasi) {
        this(uid, namaLengkap, email, true, spesialisasi, StatusDokter.TERSEDIA, null);
    }

    public String getSpesialisasi() {
        return spesialisasi;
    }

    public void setSpesialisasi(String spesialisasi) {
        if (spesialisasi == null || spesialisasi.trim().isEmpty()) {
            throw new IllegalArgumentException("Spesialisasi dokter tidak boleh kosong.");
        }
        this.spesialisasi = spesialisasi.trim();
    }

    public StatusDokter getStatusDokter() {
        return statusDokter;
    }

    /**
     * Mengubah status jaga dokter secara manual (TERSEDIA atau ISTIRAHAT).
     * Ditolak jika dokter sedang menangani pasien aktif.
     */
    public void ubahStatusJaga(StatusDokter statusBaru) throws ResourceNotAvailableException {
        if (statusBaru == null) {
            throw new IllegalArgumentException("Status dokter tidak boleh null.");
        }
        if (this.statusDokter == StatusDokter.MENANGANI && statusBaru != StatusDokter.MENANGANI) {
            throw new ResourceNotAvailableException(
                    "DOKTER",
                    "Dokter " + getNamaLengkap() + " masih menangani tiket " + tiketAktifId + "."
            );
        }
        if (statusBaru == StatusDokter.MENANGANI && tiketAktifId == null) {
            throw new IllegalArgumentException("Status MENANGANI hanya diatur melalui alokasi tiket.");
        }
        this.statusDokter = statusBaru;
    }

    /**
     * Menilai skor kecocokan spesialisasi dokter terhadap tingkat prioritas pasien.
     */
    public int hitungSkorKecocokan(PrioritasTriase prioritas) {
        String spec = spesialisasi.toLowerCase();
        if (prioritas == PrioritasTriase.MERAH) {
            if (spec.contains("emergensi") || spec.contains("anestesi") || spec.contains("jantung") || spec.contains("kardiologi")) {
                return 3;
            }
            if (spec.contains("bedah") || spec.contains("penyakit dalam")) {
                return 2;
            }
            return 1;
        }
        if (prioritas == PrioritasTriase.KUNING) {
            if (spec.contains("bedah") || spec.contains("penyakit dalam") || spec.contains("emergensi")) {
                return 3;
            }
            return 2;
        }
        return spec.contains("umum") ? 3 : 2;
    }

    @Override
    public String getId() {
        return getUid();
    }

    @Override
    public String getNama() {
        return getNamaLengkap();
    }

    @Override
    public boolean isTersedia() {
        return isAktif() && statusDokter == StatusDokter.TERSEDIA && tiketAktifId == null;
    }

    @Override
    public String getTiketAktifId() {
        return tiketAktifId;
    }

    @Override
    public void alokasikan(String tiketId) throws ResourceNotAvailableException {
        if (!isTersedia()) {
            throw new ResourceNotAvailableException(
                    "DOKTER",
                    "Dokter " + getNamaLengkap() + " sedang tidak tersedia (" + statusDokter.getLabel() + ")."
            );
        }
        if (tiketId == null || tiketId.trim().isEmpty()) {
            throw new IllegalArgumentException("ID tiket tidak boleh kosong saat alokasi dokter.");
        }
        this.tiketAktifId = tiketId.trim();
        this.statusDokter = StatusDokter.MENANGANI;
    }

    @Override
    public void bebaskan() {
        this.tiketAktifId = null;
        if (isAktif()) {
            this.statusDokter = StatusDokter.TERSEDIA;
        }
    }

    @Override
    public String getRingkasanResource() {
        return getNamaLengkap() + " (" + spesialisasi + ") — " + statusDokter.getLabel();
    }

    @Override
    public UserRole getRole() {
        return UserRole.DOKTER;
    }

    @Override
    public List<String> getHakAkses() {
        return HAK_AKSES;
    }

    @Override
    public String getDashboardSummary(StatistikIGD statistik) {
        if (tiketAktifId != null) {
            return "Sedang menangani pasien (Tiket ID: " + tiketAktifId + ") — Spesialis " + spesialisasi;
        }
        return "Status Jaga: " + statusDokter.getLabel() + " | Spesialis " + spesialisasi;
    }

    @Override
    public String getInfoRingkas() {
        return getNamaLengkap() + " — " + spesialisasi + " [" + statusDokter.getLabel() + "]";
    }
}
