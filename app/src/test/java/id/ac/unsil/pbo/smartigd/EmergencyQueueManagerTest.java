package id.ac.unsil.pbo.smartigd;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import id.ac.unsil.pbo.smartigd.exception.DuplicateResourceException;
import id.ac.unsil.pbo.smartigd.model.Pasien;
import id.ac.unsil.pbo.smartigd.model.TandaVital;
import id.ac.unsil.pbo.smartigd.model.TiketAntrean;
import id.ac.unsil.pbo.smartigd.model.enums.PrioritasTriase;
import id.ac.unsil.pbo.smartigd.model.enums.TingkatKesadaran;
import id.ac.unsil.pbo.smartigd.service.EmergencyQueueManager;

import org.junit.Test;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Pengujian PriorityQueue, FIFO tie-breaker, anti-starvation aging, eskalasi, dan duplikasi (TC-04 s.d. TC-08).
 */
public class EmergencyQueueManagerTest {

    private TiketAntrean buatTiket(String nomor, PrioritasTriase prioritas, long arrivalMillis) throws Exception {
        Pasien pasien = new Pasien("P-" + nomor, "Pasien " + nomor, 30, "Laki-laki", "RM-" + nomor, "");
        TandaVital vital = new TandaVital(85, 98, 120, 80, 36.8, TingkatKesadaran.ALERT);
        return new TiketAntrean("T-" + nomor, nomor, pasien, vital, "Keluhan " + nomor,
                prioritas, prioritas, arrivalMillis, "TRIASE-1");
    }

    @Test
    public void tc04_priorityQueueOrdersMerahBeforeKuningBeforeHijau() throws Exception {
        long t0 = 1_700_000_000_000L;
        EmergencyQueueManager manager = new EmergencyQueueManager(() -> t0);

        manager.daftarkanTiket(buatTiket("IGD-001", PrioritasTriase.HIJAU, t0));
        manager.daftarkanTiket(buatTiket("IGD-002", PrioritasTriase.KUNING, t0 + 10_000));
        manager.daftarkanTiket(buatTiket("IGD-003", PrioritasTriase.MERAH, t0 + 20_000));

        assertEquals("IGD-003", manager.ambilPasienBerikutnya().getNomorTiket());
        assertEquals("IGD-002", manager.ambilPasienBerikutnya().getNomorTiket());
        assertEquals("IGD-001", manager.ambilPasienBerikutnya().getNomorTiket());
    }

    @Test
    public void tc05_samePriorityUsesFifoArrivalTieBreaker() throws Exception {
        long t0 = 1_700_000_000_000L;
        EmergencyQueueManager manager = new EmergencyQueueManager(() -> t0 + 10_000);

        manager.daftarkanTiket(buatTiket("IGD-010", PrioritasTriase.KUNING, t0 + 5_000));
        manager.daftarkanTiket(buatTiket("IGD-009", PrioritasTriase.KUNING, t0));

        assertEquals("IGD-009", manager.ambilPasienBerikutnya().getNomorTiket());
        assertEquals("IGD-010", manager.ambilPasienBerikutnya().getNomorTiket());
    }

    @Test
    public void tc06_antiStarvationAgingElevatesLongWaitingHijauWithoutOvertakingMerah() throws Exception {
        long t0 = 1_700_000_000_000L;
        AtomicLong clock = new AtomicLong(t0);
        EmergencyQueueManager manager = new EmergencyQueueManager(clock::get);

        // Pasien HIJAU datang pada t0
        manager.daftarkanTiket(buatTiket("IGD-H1", PrioritasTriase.HIJAU, t0));

        // Majukan waktu 80 menit -> skor HIJAU = 100 + min(450, 480) = 550
        long t80 = t0 + (80L * 60_000L);
        clock.set(t80);

        // Pasien KUNING baru datang pada t80 (skor = 500) dan pasien MERAH baru datang pada t80 (skor = 1000)
        manager.daftarkanTiket(buatTiket("IGD-K1", PrioritasTriase.KUNING, t80));
        manager.daftarkanTiket(buatTiket("IGD-M1", PrioritasTriase.MERAH, t80));

        // MERAH tetap tidak pernah disalip; HIJAU yang menunggu 80 menit naik di atas KUNING baru
        assertEquals("IGD-M1", manager.ambilPasienBerikutnya().getNomorTiket());
        assertEquals("IGD-H1", manager.ambilPasienBerikutnya().getNomorTiket());
        assertEquals("IGD-K1", manager.ambilPasienBerikutnya().getNomorTiket());
    }

    @Test
    public void tc07_escalationReheapsTicketAndRecordsHistory() throws Exception {
        long t0 = 1_700_000_000_000L;
        EmergencyQueueManager manager = new EmergencyQueueManager(() -> t0 + 60_000L);

        manager.daftarkanTiket(buatTiket("IGD-001", PrioritasTriase.KUNING, t0));
        manager.daftarkanTiket(buatTiket("IGD-002", PrioritasTriase.HIJAU, t0 + 5_000));

        manager.eskalasiTiket("IGD-002", PrioritasTriase.MERAH, "Saturasi oksigen mendadak turun ke 87%", "TRIASE-1");

        TiketAntrean teratas = manager.lihatPasienTeratas();
        assertEquals("IGD-002", teratas.getNomorTiket());
        assertEquals(PrioritasTriase.MERAH, teratas.getPrioritas());
        assertEquals(1, teratas.getRiwayatEskalasi().size());
        assertEquals(PrioritasTriase.HIJAU, teratas.getRiwayatEskalasi().get(0).getPrioritasSebelumnya());
    }

    @Test
    public void tc08_duplicateTicketNumberThrowsDuplicateResourceException() throws Exception {
        long t0 = 1_700_000_000_000L;
        EmergencyQueueManager manager = new EmergencyQueueManager(() -> t0);
        manager.daftarkanTiket(buatTiket("IGD-001", PrioritasTriase.HIJAU, t0));

        assertThrows(DuplicateResourceException.class, () ->
                manager.daftarkanTiket(buatTiket("IGD-001", PrioritasTriase.KUNING, t0 + 1_000)));
    }
}
