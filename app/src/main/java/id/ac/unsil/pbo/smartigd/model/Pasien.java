package id.ac.unsil.pbo.smartigd.model;

import id.ac.unsil.pbo.smartigd.exception.InvalidTriageException;

/**
 * Entitas data identitas pasien IGD dengan enkapsulasi penuh.
 * Berasosiasi dengan TiketAntrean (Association).
 */
public class Pasien {
    private final String idPasien;
    private String namaLengkap;
    private int usia;
    private String jenisKelamin;
    private String nomorRekamMedis;
    private String kontakDarurat;

    public Pasien(
            String idPasien,
            String namaLengkap,
            int usia,
            String jenisKelamin,
            String nomorRekamMedis,
            String kontakDarurat
    ) throws InvalidTriageException {
        if (idPasien == null || idPasien.trim().isEmpty()) {
            throw new InvalidTriageException("ID pasien tidak boleh kosong.");
        }
        if (namaLengkap == null || namaLengkap.trim().isEmpty()) {
            throw new InvalidTriageException("Nama lengkap pasien wajib diisi.");
        }
        if (usia < 0 || usia > 130) {
            throw new InvalidTriageException("Usia pasien harus berada pada rentang 0–130 tahun.");
        }
        this.idPasien = idPasien.trim();
        this.namaLengkap = namaLengkap.trim();
        this.usia = usia;
        this.jenisKelamin = (jenisKelamin == null || jenisKelamin.trim().isEmpty()) ? "Tidak Diketahui" : jenisKelamin.trim();
        this.nomorRekamMedis = (nomorRekamMedis == null || nomorRekamMedis.trim().isEmpty())
                ? "RM-" + this.idPasien
                : nomorRekamMedis.trim();
        this.kontakDarurat = kontakDarurat == null ? "" : kontakDarurat.trim();
    }

    public String getIdPasien() {
        return idPasien;
    }

    public String getNamaLengkap() {
        return namaLengkap;
    }

    public void setNamaLengkap(String namaLengkap) throws InvalidTriageException {
        if (namaLengkap == null || namaLengkap.trim().isEmpty()) {
            throw new InvalidTriageException("Nama lengkap pasien tidak boleh kosong.");
        }
        this.namaLengkap = namaLengkap.trim();
    }

    public int getUsia() {
        return usia;
    }

    public void setUsia(int usia) throws InvalidTriageException {
        if (usia < 0 || usia > 130) {
            throw new InvalidTriageException("Usia pasien tidak valid.");
        }
        this.usia = usia;
    }

    public String getJenisKelamin() {
        return jenisKelamin;
    }

    public String getNomorRekamMedis() {
        return nomorRekamMedis;
    }

    public String getKontakDarurat() {
        return kontakDarurat;
    }

    /**
     * Menghasilkan inisial tersamarkan untuk tampilan publik Guest (menjaga privasi medis).
     * Contoh: "Budi Santoso" -> "B*** S***"
     */
    public String getNamaTersamarkan() {
        String[] parts = namaLengkap.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.length; i++) {
            if (i > 0) {
                sb.append(' ');
            }
            String part = parts[i];
            if (!part.isEmpty()) {
                sb.append(part.charAt(0)).append("***");
            }
        }
        return sb.toString();
    }
}
