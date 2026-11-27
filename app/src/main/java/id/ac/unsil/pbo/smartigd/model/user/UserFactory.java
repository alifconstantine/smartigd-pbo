package id.ac.unsil.pbo.smartigd.model.user;

import id.ac.unsil.pbo.smartigd.model.enums.StatusDokter;
import id.ac.unsil.pbo.smartigd.model.enums.UserRole;

import java.util.Map;

/**
 * Factory polimorfik untuk membangun subclass User (AdminIGD, PetugasTriase, Dokter)
 * dari data map (mis. hasil query Firestore) tanpa merusak enkapsulasi domain.
 */
public final class UserFactory {
    private UserFactory() {
    }

    public static User fromMap(Map<String, Object> data) {
        if (data == null || !data.containsKey("role")) {
            throw new IllegalArgumentException("Data pengguna wajib memuat field 'role'.");
        }
        String uid = stringOrEmpty(data.get("uid"));
        String nama = stringOrEmpty(data.get("namaLengkap"));
        String email = stringOrEmpty(data.get("email"));
        boolean aktif = data.get("aktif") == null || Boolean.TRUE.equals(data.get("aktif"));
        UserRole role = UserRole.valueOf(String.valueOf(data.get("role")).trim().toUpperCase());

        switch (role) {
            case ADMIN:
                String nip = stringOrDefault(data.get("nipKoordinator"), "NIP-IGD-001");
                return new AdminIGD(uid, nama, email, aktif, nip);
            case TRIASE:
                String str = stringOrDefault(data.get("strPerawat"), "STR-IGD-001");
                String shift = stringOrDefault(data.get("shiftJaga"), "Pagi");
                return new PetugasTriase(uid, nama, email, aktif, str, shift);
            case DOKTER:
                String spesialisasi = stringOrDefault(data.get("spesialisasi"), "Dokter Umum IGD");
                StatusDokter status = data.get("statusDokter") == null
                        ? StatusDokter.TERSEDIA
                        : StatusDokter.valueOf(String.valueOf(data.get("statusDokter")).trim().toUpperCase());
                String tiketAktifId = data.get("tiketAktifId") == null ? null : String.valueOf(data.get("tiketAktifId"));
                return new Dokter(uid, nama, email, aktif, spesialisasi, status, tiketAktifId);
            default:
                throw new IllegalArgumentException("Role tidak dikenali: " + role);
        }
    }

    private static String stringOrEmpty(Object value) {
        return value == null ? "" : String.valueOf(value);
    }

    private static String stringOrDefault(Object value, String fallback) {
        if (value == null) {
            return fallback;
        }
        String s = String.valueOf(value).trim();
        return s.isEmpty() ? fallback : s;
    }
}
