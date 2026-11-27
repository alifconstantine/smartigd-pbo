package id.ac.unsil.pbo.smartigd;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import id.ac.unsil.pbo.smartigd.exception.QueueEmptyException;
import id.ac.unsil.pbo.smartigd.exception.ResourceNotAvailableException;
import id.ac.unsil.pbo.smartigd.model.AlokasiPenanganan;
import id.ac.unsil.pbo.smartigd.model.CatatanTindakan;
import id.ac.unsil.pbo.smartigd.model.FasilitasPelayanan;
import id.ac.unsil.pbo.smartigd.model.Pasien;
import id.ac.unsil.pbo.smartigd.model.PublicTicketStatus;
import id.ac.unsil.pbo.smartigd.model.TandaVital;
import id.ac.unsil.pbo.smartigd.model.TiketAntrean;
import id.ac.unsil.pbo.smartigd.model.enums.JenisFasilitas;
import id.ac.unsil.pbo.smartigd.model.enums.PrioritasTriase;
import id.ac.unsil.pbo.smartigd.model.enums.StatusAkhirPasien;
import id.ac.unsil.pbo.smartigd.model.enums.StatusAntrean;
import id.ac.unsil.pbo.smartigd.model.enums.StatusDokter;
import id.ac.unsil.pbo.smartigd.model.enums.StatusFasilitas;
import id.ac.unsil.pbo.smartigd.model.enums.StatusRuang;
import id.ac.unsil.pbo.smartigd.model.enums.TingkatKesadaran;
import id.ac.unsil.pbo.smartigd.model.room.RuangObservasi;
import id.ac.unsil.pbo.smartigd.model.room.RuangResusitasi;
import id.ac.unsil.pbo.smartigd.model.user.AdminIGD;
import id.ac.unsil.pbo.smartigd.model.user.Dokter;
import id.ac.unsil.pbo.smartigd.model.user.PetugasTriase;
import id.ac.unsil.pbo.smartigd.repository.memory.InMemoryIgdDataRepository;
import id.ac.unsil.pbo.smartigd.service.EmergencyQueueManager;
import id.ac.unsil.pbo.smartigd.service.ResourceAllocationService;
import id.ac.unsil.pbo.smartigd.service.WaitingTimeEstimator;

import org.junit.Before;
import org.junit.Test;

/**
 * Pengujian alokasi atomik, rollback saat resource penuh, queue empty, serta pembebasan & sterilisasi (TC-09 s.d. TC-12).
 */
public class ResourceAllocationServiceTest {

    private static final long NOW = 1_700_000_000_000L;

    private InMemoryIgdDataRepository repo;
    private EmergencyQueueManager queueManager;
    private ResourceAllocationService allocationService;
    private PetugasTriase petugasTriase;
    private AdminIGD admin;
    private Dokter dokterEmergensi;
    private RuangResusitasi ruangResusitasi;
    private FasilitasPelayanan monitorEkg;
    private FasilitasPelayanan oksigen;

    @Before
    public void setUp() {
        repo = new InMemoryIgdDataRepository();
        queueManager = new EmergencyQueueManager(() -> NOW);
        WaitingTimeEstimator estimator = new WaitingTimeEstimator(queueManager, repo);
        allocationService = new ResourceAllocationService(queueManager, repo, estimator, () -> NOW);

        petugasTriase = new PetugasTriase("U-TR-1", "Ns. Rani", "rani@rs.id", true, "STR-101", "Pagi");
        admin = new AdminIGD("U-ADM-1", "Hendra Koordinator", "admin@rs.id", true, "NIP-001");
        dokterEmergensi = new Dokter("U-DR-1", "dr. Andi Sp.EM", "andi@rs.id", "Spesialis Emergensi");
        ruangResusitasi = new RuangResusitasi("R-RES-1", "RES-01", "Ruang Resusitasi 1", 4);
        monitorEkg = new FasilitasPelayanan("F-EKG-1", "EKG-01", "Monitor EKG 1", JenisFasilitas.MONITOR_EKG);
        oksigen = new FasilitasPelayanan("F-O2-1", "O2-01", "Oksigen Sentral 1", JenisFasilitas.OKSIGEN);

        repo.getDokterRepo().save(dokterEmergensi);
        repo.getRuangRepo().save(ruangResusitasi);
        repo.getFasilitasRepo().save(monitorEkg);
        repo.getFasilitasRepo().save(oksigen);
    }

    private TiketAntrean daftarkanPasien(String nomor, PrioritasTriase prioritas) throws Exception {
        Pasien pasien = new Pasien("P-" + nomor, "Dewi Lestari", 54, "Perempuan", "RM-" + nomor, "0811");
        TandaVital vital = new TandaVital(145, 86, 78, 50, 37.0, TingkatKesadaran.PAIN);
        TiketAntrean tiket = new TiketAntrean("T-" + nomor, nomor, pasien, vital, "Sesak berat",
                prioritas, prioritas, NOW, petugasTriase.getUid());
        repo.getPasienRepo().save(pasien);
        repo.getTiketRepo().save(tiket);
        queueManager.daftarkanTiket(tiket);
        return tiket;
    }

    @Test
    public void tc09_atomicAllocationAssignsDoctorRoomFacilitiesAndPublicProjection() throws Exception {
        daftarkanPasien("IGD-001", PrioritasTriase.MERAH);

        AlokasiPenanganan alokasi = allocationService.alokasikanPasienBerikutnya(petugasTriase);

        assertEquals(StatusAntrean.DITANGANI, alokasi.getTiket().getStatus());
        assertEquals(StatusDokter.MENANGANI, dokterEmergensi.getStatusDokter());
        assertEquals(StatusRuang.TERISI, ruangResusitasi.getStatusRuang());
        assertEquals(StatusFasilitas.DIGUNAKAN, monitorEkg.getStatus());
        assertEquals(StatusFasilitas.DIGUNAKAN, oksigen.getStatus());
        assertEquals(2, alokasi.getDaftarFasilitas().size());

        PublicTicketStatus publik = repo.findPublicTicketStatus("IGD-001").orElseThrow();
        assertEquals("D*** L***", publik.getInisialPasien());
        assertEquals("dr. Andi Sp.EM", publik.getNamaDokter());
        assertEquals("Ruang Resusitasi 1", publik.getNamaRuang());
    }

    @Test
    public void tc10_fullRoomThrowsResourceNotAvailableAndPreventsPartialLock() throws Exception {
        // Hanya tersedia Ruang Observasi (tidak kompatibel untuk pasien MERAH)
        repo.getRuangRepo().deleteById(ruangResusitasi.getIdRuang());
        repo.getRuangRepo().save(new RuangObservasi("R-OBS-1", "OBS-01", "Ruang Observasi 1", 2));

        daftarkanPasien("IGD-002", PrioritasTriase.MERAH);

        ResourceNotAvailableException ex = assertThrows(
                ResourceNotAvailableException.class,
                () -> allocationService.alokasikanPasienBerikutnya(petugasTriase)
        );
        assertEquals("RUANG", ex.getResourceType());
        // Pastikan tidak ada partial lock pada dokter, fasilitas, maupun antrean
        assertTrue(dokterEmergensi.isTersedia());
        assertTrue(monitorEkg.isTersedia());
        assertTrue(oksigen.isTersedia());
        assertEquals(1, queueManager.getJumlahMenunggu());
    }

    @Test
    public void tc11_emptyQueueThrowsQueueEmptyException() {
        assertThrows(QueueEmptyException.class, () ->
                allocationService.alokasikanPasienBerikutnya(petugasTriase));
    }

    @Test
    public void tc12_completionReleasesResourcesAndTriggersRoomSterilizationCycle() throws Exception {
        daftarkanPasien("IGD-003", PrioritasTriase.MERAH);
        AlokasiPenanganan alokasi = allocationService.alokasikanPasienBerikutnya(petugasTriase);

        CatatanTindakan catatan = new CatatanTindakan(
                "Sindrom Koroner Akut",
                "Stabilisasi oksigenasi, EKG serial, dan terapi trombolitik awal",
                StatusAkhirPasien.RAWAT_INAP,
                dokterEmergensi.getUid(),
                NOW + 1_800_000L
        );
        allocationService.selesaikanPenanganan(dokterEmergensi, alokasi.getIdAlokasi(), catatan);

        assertEquals(StatusAntrean.SELESAI, alokasi.getTiket().getStatus());
        assertFalse(alokasi.isAktif());
        assertTrue(dokterEmergensi.isTersedia());
        assertTrue(monitorEkg.isTersedia());
        assertTrue(oksigen.isTersedia());
        // Ruang Resusitasi otomatis masuk tahap STERILISASI sampai Admin menandainya selesai
        assertEquals(StatusRuang.STERILISASI, ruangResusitasi.getStatusRuang());
        assertFalse(ruangResusitasi.isTersedia());

        allocationService.selesaikanSterilisasiRuang(admin, ruangResusitasi.getIdRuang());
        assertEquals(StatusRuang.KOSONG, ruangResusitasi.getStatusRuang());
        assertTrue(ruangResusitasi.isTersedia());
    }
}
