package id.ac.unsil.pbo.smartigd.model.user;

import id.ac.unsil.pbo.smartigd.model.StatistikIGD;
import id.ac.unsil.pbo.smartigd.model.enums.UserRole;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Subclass User untuk Petugas Triase / Perawat IGD (Role TRIASE).
 */
public class PetugasTriase extends User {
    private static final List<String> HAK_AKSES = Collections.unmodifiableList(Arrays.asList(
            "REGISTRASI_TRIASE",
            "LIHAT_ANTREAN",
            "ALOKASI_PASIEN",
            "ESKALASI_PRIORITAS"
    ));

    private String strPerawat;
    private String shiftJaga;

    public PetugasTriase(
            String uid,
            String namaLengkap,
            String email,
            boolean aktif,
            String strPerawat,
            String shiftJaga
    ) {
        super(uid, namaLengkap, email, aktif);
        if (strPerawat == null || strPerawat.trim().isEmpty()) {
            throw new IllegalArgumentException("Nomor STR perawat tidak boleh kosong.");
        }
        this.strPerawat = strPerawat.trim();
        this.shiftJaga = (shiftJaga == null || shiftJaga.trim().isEmpty()) ? "Pagi" : shiftJaga.trim();
    }

    public String getStrPerawat() {
        return strPerawat;
    }

    public void setStrPerawat(String strPerawat) {
        if (strPerawat == null || strPerawat.trim().isEmpty()) {
            throw new IllegalArgumentException("Nomor STR perawat tidak boleh kosong.");
        }
        this.strPerawat = strPerawat.trim();
    }

    public String getShiftJaga() {
        return shiftJaga;
    }

    public void setShiftJaga(String shiftJaga) {
        if (shiftJaga == null || shiftJaga.trim().isEmpty()) {
            throw new IllegalArgumentException("Shift jaga tidak boleh kosong.");
        }
        this.shiftJaga = shiftJaga.trim();
    }

    @Override
    public UserRole getRole() {
        return UserRole.TRIASE;
    }

    @Override
    public List<String> getHakAkses() {
        return HAK_AKSES;
    }

    @Override
    public boolean canPerformTriage() {
        return isAktif();
    }

    @Override
    public boolean canAllocatePatient() {
        return isAktif();
    }

    @Override
    public String getDashboardSummary(StatistikIGD statistik) {
        if (statistik == null) {
            return "Meja Triase Shift " + shiftJaga + " aktif.";
        }
        return String.format(
                "Shift %s | Pasien Menunggu: %d (Kritis Merah: %d) | Rata-rata Tunggu: %d mnt",
                shiftJaga,
                statistik.getTotalMenunggu(),
                statistik.getJumlahMenungguMerah(),
                statistik.getRataRataWaktuTungguMenit()
        );
    }

    @Override
    public String getInfoRingkas() {
        return getNamaLengkap() + " — Triase Shift " + shiftJaga + " (STR: " + strPerawat + ")";
    }
}
