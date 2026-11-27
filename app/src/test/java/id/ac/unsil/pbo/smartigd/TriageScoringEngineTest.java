package id.ac.unsil.pbo.smartigd;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import id.ac.unsil.pbo.smartigd.exception.InvalidTriageException;
import id.ac.unsil.pbo.smartigd.model.Pasien;
import id.ac.unsil.pbo.smartigd.model.TandaVital;
import id.ac.unsil.pbo.smartigd.model.enums.PrioritasTriase;
import id.ac.unsil.pbo.smartigd.model.enums.TingkatKesadaran;
import id.ac.unsil.pbo.smartigd.service.TriageScoringEngine;

import org.junit.Test;

/**
 * Pengujian validasi enkapsulasi, rekomendasi triase otomatis, dan privasi nama pasien (TC-01 s.d. TC-03).
 */
public class TriageScoringEngineTest {

    private final TriageScoringEngine engine = new TriageScoringEngine();

    @Test
    public void tc01_invalidVitalSignsThrowsInvalidTriageException() {
        assertThrows(InvalidTriageException.class, () ->
                new TandaVital(80, 105, 120, 80, 36.5, TingkatKesadaran.ALERT));

        assertThrows(InvalidTriageException.class, () ->
                new TandaVital(0, 98, 120, 80, 36.5, TingkatKesadaran.ALERT));

        assertThrows(InvalidTriageException.class, () ->
                new TandaVital(85, 98, 100, 110, 36.5, TingkatKesadaran.ALERT));
    }

    @Test
    public void tc02_triageEngineRecommendsMerahKuningHijauAccurately() throws Exception {
        TandaVital kritis = new TandaVital(150, 85, 75, 50, 36.8, TingkatKesadaran.UNRESPONSIVE);
        TandaVital gawat = new TandaVital(118, 92, 165, 95, 39.3, TingkatKesadaran.VOICE);
        TandaVital stabil = new TandaVital(78, 99, 120, 80, 36.7, TingkatKesadaran.ALERT);

        assertEquals(PrioritasTriase.MERAH, engine.rekomendasikanPrioritas(kritis));
        assertEquals(PrioritasTriase.KUNING, engine.rekomendasikanPrioritas(gawat));
        assertEquals(PrioritasTriase.HIJAU, engine.rekomendasikanPrioritas(stabil));
        assertTrue(engine.buatRingkasanAlasan(kritis).contains("Resusitasi"));
    }

    @Test
    public void tc03_patientNameMaskingForGuestPrivacy() throws Exception {
        Pasien pasien = new Pasien("P-001", "Budi Santoso", 42, "Laki-laki", "RM-001", "08123456789");
        assertEquals("B*** S***", pasien.getNamaTersamarkan());
    }

    @Test
    public void tc18_ticketVerificationCodeProtectsGuestLookup() throws Exception {
        id.ac.unsil.pbo.smartigd.model.PublicTicketStatus publik =
                new id.ac.unsil.pbo.smartigd.model.PublicTicketStatus(
                        "IGD-001", "4829", "B*** S***", PrioritasTriase.KUNING,
                        id.ac.unsil.pbo.smartigd.model.enums.StatusAntrean.MENUNGGU,
                        1, 10, "", "", 1_700_000_000_000L
                );
        assertTrue(publik.cocokkanKode("4829"));
        org.junit.Assert.assertFalse(publik.cocokkanKode("0000"));
    }
}
