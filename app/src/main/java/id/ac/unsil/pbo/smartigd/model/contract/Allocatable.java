package id.ac.unsil.pbo.smartigd.model.contract;

import id.ac.unsil.pbo.smartigd.exception.ResourceNotAvailableException;

/**
 * Kontrak abstraksi bagi sumber daya IGD (Dokter, RuangPemeriksaan, FasilitasPelayanan)
 * yang dapat dialokasikan ke sebuah tiket antrean dan dibebaskan kembali secara polimorfik.
 */
public interface Allocatable {
    String getId();

    String getNama();

    boolean isTersedia();

    String getTiketAktifId();

    void alokasikan(String tiketId) throws ResourceNotAvailableException;

    void bebaskan();

    String getRingkasanResource();
}
