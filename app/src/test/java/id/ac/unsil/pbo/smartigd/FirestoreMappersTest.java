package id.ac.unsil.pbo.smartigd;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import id.ac.unsil.pbo.smartigd.model.CatatanTindakan;
import id.ac.unsil.pbo.smartigd.model.Pasien;
import id.ac.unsil.pbo.smartigd.model.PublicTicketStatus;
import id.ac.unsil.pbo.smartigd.model.TandaVital;
import id.ac.unsil.pbo.smartigd.model.TiketAntrean;
import id.ac.unsil.pbo.smartigd.model.enums.PrioritasTriase;
import id.ac.unsil.pbo.smartigd.model.enums.StatusAkhirPasien;
import id.ac.unsil.pbo.smartigd.model.enums.StatusAntrean;
import id.ac.unsil.pbo.smartigd.model.enums.TingkatKesadaran;
import id.ac.unsil.pbo.smartigd.model.room.RuangPemeriksaan;
import id.ac.unsil.pbo.smartigd.model.room.RuangResusitasi;
import id.ac.unsil.pbo.smartigd.model.user.Dokter;
import id.ac.unsil.pbo.smartigd.model.user.User;
import id.ac.unsil.pbo.smartigd.repository.firebase.FirestoreMappers;

import org.junit.Test;

import java.util.Collections;
import java.util.Map;

/**
 * Pengujian serialisasi & deserialisasi polimorfik FirestoreMappers tanpa merusak Encapsulation (TC-16 s.d. TC-17).
 */
public class FirestoreMappersTest {

    @Test
    public void tc16_firestoreMappersRoundTripUserRoomAndPublicStatus() {
        Dokter dokter = new Dokter("U-DR-10", "dr. Raka Sp.EM", "raka@rs.id", "Spesialis Emergensi");
        Map<String, Object> userMap = FirestoreMappers.userToMap(dokter);
        User restoredUser = FirestoreMappers.mapToUser(userMap);

        assertTrue(restoredUser instanceof Dokter);
        assertEquals("Spesialis Emergensi", ((Dokter) restoredUser).getSpesialisasi());

        RuangResusitasi ruang = new RuangResusitasi("R-10", "RES-10", "Resusitasi 10", 5);
        Map<String, Object> roomMap = FirestoreMappers.ruangToMap(ruang);
        RuangPemeriksaan restoredRoom = FirestoreMappers.mapToRuang(roomMap);

        assertTrue(restoredRoom instanceof RuangResusitasi);
        assertEquals(5, ((RuangResusitasi) restoredRoom).getKapasitasAlatKritis());

        PublicTicketStatus status = new PublicTicketStatus(
                "IGD-007", "A*** B***", PrioritasTriase.MERAH, StatusAntrean.DITANGANI,
                0, 0, "dr. Raka Sp.EM", "Resusitasi 10", 1_700_000_000_000L
        );
        PublicTicketStatus restoredStatus = FirestoreMappers.mapToPublicStatus(FirestoreMappers.publicStatusToMap(status));
        assertEquals("IGD-007", restoredStatus.getNomorTiket());
        assertEquals("A*** B***", restoredStatus.getInisialPasien());
        assertEquals(PrioritasTriase.MERAH, restoredStatus.getPrioritas());
    }

    @Test
    public void tc17_firestoreMappersRoundTripFullTicketWithEscalationAndActionNotes() throws Exception {
        long t0 = 1_700_000_000_000L;
        Pasien pasien = new Pasien("P-99", "Andi Pratama", 40, "Laki-laki", "RM-99", "0812");
        TandaVital vital = new TandaVital(120, 91, 165, 95, 39.1, TingkatKesadaran.VOICE);
        TiketAntrean tiket = new TiketAntrean(
                "T-099", "IGD-099", pasien, vital, "Sesak napas",
                PrioritasTriase.KUNING, PrioritasTriase.KUNING, t0, "TR-1"
        );
        tiket.eskalasiPrioritas(PrioritasTriase.MERAH, "SpO2 turun ke 88%", "TR-1", t0 + 60_000L);
        tiket.tandaiDitangani("DR-1", "R-1", Collections.singletonList("F-1"), t0 + 120_000L);
        tiket.selesaikan(new CatatanTindakan("Gagal napas akut", "Oksigenasi & observasi ICU",
                StatusAkhirPasien.RAWAT_INAP, "DR-1", t0 + 1_800_000L));

        Map<String, Object> tiketMap = FirestoreMappers.tiketToMap(tiket);
        TiketAntrean restored = FirestoreMappers.mapToTiket(tiketMap);

        assertEquals("IGD-099", restored.getNomorTiket());
        assertEquals(StatusAntrean.SELESAI, restored.getStatus());
        assertEquals(PrioritasTriase.MERAH, restored.getPrioritas());
        assertEquals(1, restored.getRiwayatEskalasi().size());
        assertNotNull(restored.getCatatanTindakan());
        assertEquals(StatusAkhirPasien.RAWAT_INAP, restored.getCatatanTindakan().getStatusAkhir());
    }
}
