package id.ac.unsil.pbo.smartigd.model.user;

import id.ac.unsil.pbo.smartigd.model.StatistikIGD;
import id.ac.unsil.pbo.smartigd.model.enums.UserRole;

import java.util.List;

/**
 * Abstract base class untuk seluruh pengguna terautentikasi di sistem IGD.
 * Menerapkan Abstraction, Encapsulation, Inheritance, dan Polymorphism.
 */
public abstract class User {
    private final String uid;
    private String namaLengkap;
    private String email;
    private boolean aktif;

    protected User(String uid, String namaLengkap, String email, boolean aktif) {
        if (uid == null || uid.trim().isEmpty()) {
            throw new IllegalArgumentException("UID pengguna tidak boleh kosong.");
        }
        if (namaLengkap == null || namaLengkap.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama lengkap pengguna tidak boleh kosong.");
        }
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Format email pengguna tidak valid.");
        }
        this.uid = uid.trim();
        this.namaLengkap = namaLengkap.trim();
        this.email = email.trim().toLowerCase();
        this.aktif = aktif;
    }

    public String getUid() {
        return uid;
    }

    public String getNamaLengkap() {
        return namaLengkap;
    }

    public void setNamaLengkap(String namaLengkap) {
        if (namaLengkap == null || namaLengkap.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama lengkap tidak boleh kosong.");
        }
        this.namaLengkap = namaLengkap.trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Format email tidak valid.");
        }
        this.email = email.trim().toLowerCase();
    }

    public boolean isAktif() {
        return aktif;
    }

    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }

    public abstract UserRole getRole();

    public abstract List<String> getHakAkses();

    public abstract String getDashboardSummary(StatistikIGD statistik);

    public boolean memilikiAkses(String kodeAkses) {
        return aktif && getHakAkses().contains(kodeAkses);
    }

    public boolean canManageResources() {
        return false;
    }

    public boolean canPerformTriage() {
        return false;
    }

    public boolean canAllocatePatient() {
        return false;
    }

    public String getInfoRingkas() {
        return namaLengkap + " (" + getRole().getLabel() + ")";
    }
}
