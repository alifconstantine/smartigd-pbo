package id.ac.unsil.pbo.smartigd.model.enums;

/**
 * Peran pengguna terautentikasi di sistem IGD.
 */
public enum UserRole {
    ADMIN("Kepala / Koordinator IGD"),
    TRIASE("Petugas Triase"),
    DOKTER("Dokter IGD");

    private final String label;

    UserRole(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
