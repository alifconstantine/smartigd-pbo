package id.ac.unsil.pbo.smartigd;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import id.ac.unsil.pbo.smartigd.exception.UnauthorizedActionException;
import id.ac.unsil.pbo.smartigd.model.enums.PrioritasTriase;
import id.ac.unsil.pbo.smartigd.model.enums.UserRole;
import id.ac.unsil.pbo.smartigd.model.room.RuangFactory;
import id.ac.unsil.pbo.smartigd.model.room.RuangObservasi;
import id.ac.unsil.pbo.smartigd.model.room.RuangPemeriksaan;
import id.ac.unsil.pbo.smartigd.model.room.RuangResusitasi;
import id.ac.unsil.pbo.smartigd.model.room.RuangTindakan;
import id.ac.unsil.pbo.smartigd.model.user.AdminIGD;
import id.ac.unsil.pbo.smartigd.model.user.Dokter;
import id.ac.unsil.pbo.smartigd.model.user.PetugasTriase;
import id.ac.unsil.pbo.smartigd.model.user.User;
import id.ac.unsil.pbo.smartigd.model.user.UserFactory;
import id.ac.unsil.pbo.smartigd.repository.memory.InMemoryIgdDataRepository;
import id.ac.unsil.pbo.smartigd.service.DashboardAnalyticsService;
import id.ac.unsil.pbo.smartigd.service.EmergencyQueueManager;
import id.ac.unsil.pbo.smartigd.service.EmergencySimulationService;
import id.ac.unsil.pbo.smartigd.service.ResourceAllocationService;
import id.ac.unsil.pbo.smartigd.service.TriageScoringEngine;
import id.ac.unsil.pbo.smartigd.service.WaitingTimeEstimator;

import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

/**
 * Pengujian Polymorphism (UserFactory, RuangFactory, method overriding) dan RBAC (TC-13 s.d. TC-14).
 */
public class PolymorphismAndAuthTest {

    @Test
    public void tc13_userAndRoomFactoriesProducePolymorphicBehavior() {
        Map<String, Object> adminMap = new HashMap<>();
        adminMap.put("uid", "U-1");
        adminMap.put("namaLengkap", "Kepala IGD");
        adminMap.put("email", "admin@rs.id");
        adminMap.put("role", "ADMIN");
        adminMap.put("nipKoordinator", "NIP-99");

        Map<String, Object> dokterMap = new HashMap<>();
        dokterMap.put("uid", "U-2");
        dokterMap.put("namaLengkap", "dr. Sinta");
        dokterMap.put("email", "sinta@rs.id");
        dokterMap.put("role", "DOKTER");
        dokterMap.put("spesialisasi", "Kardiologi");

        User u1 = UserFactory.fromMap(adminMap);
        User u2 = UserFactory.fromMap(dokterMap);

        assertTrue(u1 instanceof AdminIGD);
        assertTrue(u2 instanceof Dokter);
        assertEquals(UserRole.ADMIN, u1.getRole());
        assertEquals(UserRole.DOKTER, u2.getRole());
        assertTrue(u1.canManageResources());
        assertFalse(u2.canManageResources());

        Map<String, Object> resMap = new HashMap<>();
        resMap.put("idRuang", "R-1");
        resMap.put("kodeRuang", "RES-01");
        resMap.put("namaRuang", "Resusitasi A");
        resMap.put("jenisRuang", "RESUSITASI");

        Map<String, Object> tinMap = new HashMap<>();
        tinMap.put("idRuang", "R-2");
        tinMap.put("kodeRuang", "TIN-01");
        tinMap.put("namaRuang", "Tindakan A");
        tinMap.put("jenisRuang", "TINDAKAN");

        Map<String, Object> obsMap = new HashMap<>();
        obsMap.put("idRuang", "R-3");
        obsMap.put("kodeRuang", "OBS-01");
        obsMap.put("namaRuang", "Observasi A");
        obsMap.put("jenisRuang", "OBSERVASI");

        RuangPemeriksaan r1 = RuangFactory.fromMap(resMap);
        RuangPemeriksaan r2 = RuangFactory.fromMap(tinMap);
        RuangPemeriksaan r3 = RuangFactory.fromMap(obsMap);

        assertTrue(r1 instanceof RuangResusitasi);
        assertTrue(r2 instanceof RuangTindakan);
        assertTrue(r3 instanceof RuangObservasi);
        assertTrue(r1.isCocokUntuk(PrioritasTriase.MERAH));
        assertFalse(r1.isCocokUntuk(PrioritasTriase.HIJAU));
        assertTrue(r2.isCocokUntuk(PrioritasTriase.KUNING));
        assertTrue(r2.isCocokUntuk(PrioritasTriase.HIJAU));
        assertTrue(r3.isCocokUntuk(PrioritasTriase.HIJAU));
        assertEquals(45, r1.getEstimasiDurasiDasarMenit());
        assertEquals(25, r2.getEstimasiDurasiDasarMenit());
        assertEquals(15, r3.getEstimasiDurasiDasarMenit());
    }

    @Test
    public void tc14_unauthorizedRoleThrowsUnauthorizedActionException() {
        InMemoryIgdDataRepository repo = new InMemoryIgdDataRepository();
        EmergencyQueueManager qm = new EmergencyQueueManager(() -> 1_700_000_000_000L);
        WaitingTimeEstimator estimator = new WaitingTimeEstimator(qm, repo);
        ResourceAllocationService allocService = new ResourceAllocationService(qm, repo, estimator, () -> 1_700_000_000_000L);
        DashboardAnalyticsService analytics = new DashboardAnalyticsService(repo, () -> 1_700_000_000_000L);
        EmergencySimulationService simService = new EmergencySimulationService(
                qm, allocService, new TriageScoringEngine(), analytics, repo, () -> 1_700_000_000_000L);

        Dokter dokter = new Dokter("U-DR-1", "dr. Budi", "budi@rs.id", "Umum");
        PetugasTriase perawat = new PetugasTriase("U-TR-1", "Ns. Sari", "sari@rs.id", true, "STR-22", "Malam");

        // Dokter tidak berwenang memicu alokasi antrean
        assertThrows(UnauthorizedActionException.class, () ->
                allocService.alokasikanPasienBerikutnya(dokter));

        // Petugas Triase tidak berwenang menandai sterilisasi ruang atau menjalankan simulasi Admin
        assertThrows(UnauthorizedActionException.class, () ->
                allocService.selesaikanSterilisasiRuang(perawat, "R-1"));
        assertThrows(UnauthorizedActionException.class, () ->
                simService.jalankanSimulasiLonjakan(perawat, 5, 42L));
    }
}
