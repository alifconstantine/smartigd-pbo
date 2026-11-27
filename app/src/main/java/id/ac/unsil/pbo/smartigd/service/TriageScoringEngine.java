package id.ac.unsil.pbo.smartigd.service;

import id.ac.unsil.pbo.smartigd.exception.InvalidTriageException;
import id.ac.unsil.pbo.smartigd.model.TandaVital;
import id.ac.unsil.pbo.smartigd.model.enums.PrioritasTriase;

/**
 * Mesin rekomendasi triase klinis otomatis berdasarkan tanda vital pasien.
 */
public class TriageScoringEngine {

    public PrioritasTriase rekomendasikanPrioritas(TandaVital tandaVital) throws InvalidTriageException {
        if (tandaVital == null) {
            throw new InvalidTriageException("Tanda vital tidak boleh null saat evaluasi triase.");
        }
        if (tandaVital.isKritis()) {
            return PrioritasTriase.MERAH;
        }
        if (tandaVital.isGawat()) {
            return PrioritasTriase.KUNING;
        }
        return PrioritasTriase.HIJAU;
    }

    public String buatRingkasanAlasan(TandaVital tandaVital) throws InvalidTriageException {
        PrioritasTriase hasil = rekomendasikanPrioritas(tandaVital);
        switch (hasil) {
            case MERAH:
                return "Indikasi kritis (Resusitasi segera): " + tandaVital.getRingkasanVital();
            case KUNING:
                return "Indikasi gawat (Perlu tindakan cepat): " + tandaVital.getRingkasanVital();
            default:
                return "Tanda vital relatif stabil (Semi-Darurat): " + tandaVital.getRingkasanVital();
        }
    }
}
