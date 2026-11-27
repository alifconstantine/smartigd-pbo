package id.ac.unsil.pbo.smartigd.model.user;

import id.ac.unsil.pbo.smartigd.model.StatistikIGD;
import id.ac.unsil.pbo.smartigd.model.enums.UserRole;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Subclass User untuk Kepala / Koordinator IGD (Role ADMIN).
 */
public class AdminIGD extends User {
    private static final List<String> HAK_AKSES = Collections.unmodifiableList(Arrays.asList(
            "DASHBOARD_STATISTIK",
            "KELOLA_RUANG",
            "KELOLA_FASILITAS",
            "KELOLA_STAF",
            "JALANKAN_SIMULASI",
            "ALOKASI_PASIEN",
            "STERILISASI_RUANG"
    ));

    private String nipKoordinator;

    public AdminIGD(String uid, String namaLengkap, String email, boolean aktif, String nipKoordinator) {
        super(uid, namaLengkap, email, aktif);
        if (nipKoordinator == null || nipKoordinator.trim().isEmpty()) {
            throw new IllegalArgumentException("NIP koordinator tidak boleh kosong.");
        }
        this.nipKoordinator = nipKoordinator.trim();
    }

    public String getNipKoordinator() {
        return nipKoordinator;
    }

    public void setNipKoordinator(String nipKoordinator) {
        if (nipKoordinator == null || nipKoordinator.trim().isEmpty()) {
            throw new IllegalArgumentException("NIP koordinator tidak boleh kosong.");
        }
        this.nipKoordinator = nipKoordinator.trim();
    }

    @Override
    public UserRole getRole() {
        return UserRole.ADMIN;
    }

    @Override
    public List<String> getHakAkses() {
        return HAK_AKSES;
    }

    @Override
    public boolean canManageResources() {
        return isAktif();
    }

    @Override
    public boolean canAllocatePatient() {
        return isAktif();
    }

    @Override
    public String getDashboardSummary(StatistikIGD statistik) {
        if (statistik == null) {
            return "Dashboard Koordinator IGD siap dipantau.";
        }
        return String.format(
                "Okupansi Ruang: %.0f%% | Antre: %d (Merah: %d, Kuning: %d, Hijau: %d) | Dokter Tersedia: %d/%d",
                statistik.getPersentaseOkupansiRuang(),
                statistik.getTotalMenunggu(),
                statistik.getJumlahMenungguMerah(),
                statistik.getJumlahMenungguKuning(),
                statistik.getJumlahMenungguHijau(),
                statistik.getDokterTersedia(),
                statistik.getTotalDokter()
        );
    }

    @Override
    public String getInfoRingkas() {
        return getNamaLengkap() + " — Koordinator IGD (NIP: " + nipKoordinator + ")";
    }
}
