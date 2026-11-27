package id.ac.unsil.pbo.smartigd;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import id.ac.unsil.pbo.smartigd.model.FasilitasPelayanan;
import id.ac.unsil.pbo.smartigd.model.HasilSimulasi;
import id.ac.unsil.pbo.smartigd.model.TiketAntrean;
import id.ac.unsil.pbo.smartigd.model.enums.JenisFasilitas;
import id.ac.unsil.pbo.smartigd.model.room.RuangObservasi;
import id.ac.unsil.pbo.smartigd.model.room.RuangResusitasi;
import id.ac.unsil.pbo.smartigd.model.room.RuangTindakan;
import id.ac.unsil.pbo.smartigd.model.user.AdminIGD;
import id.ac.unsil.pbo.smartigd.model.user.Dokter;
import id.ac.unsil.pbo.smartigd.repository.memory.InMemoryIgdDataRepository;
import id.ac.unsil.pbo.smartigd.service.DashboardAnalyticsService;
import id.ac.unsil.pbo.smartigd.service.EmergencyQueueManager;
import id.ac.unsil.pbo.smartigd.service.EmergencySimulationService;
import id.ac.unsil.pbo.smartigd.service.ResourceAllocationService;
import id.ac.unsil.pbo.smartigd.service.TriageScoringEngine;
import id.ac.unsil.pbo.smartigd.service.WaitingTimeEstimator;

import org.junit.Test;

import java.util.List;

/**
 * Pengujian simulasi lonjakan pasien IGD, statistik dashboard, dan estimasi waktu tunggu (TC-15).
 */
public class EmergencySimulationServiceTest {

    @Test
    public void tc15_surgeSimulationPopulatesQueueDetectsBottleneckAndComputesStatsAndWaitTime() throws Exception {
        long now = 1_700_000_000_000L;
        InMemoryIgdDataRepository repo = new InMemoryIgdDataRepository();
        EmergencyQueueManager qm = new EmergencyQueueManager(() -> now);
        WaitingTimeEstimator estimator = new WaitingTimeEstimator(qm, repo);
        ResourceAllocationService allocService = new ResourceAllocationService(qm, repo, estimator, () -> now);
        DashboardAnalyticsService analytics = new DashboardAnalyticsService(repo, () -> now);
        EmergencySimulationService simService = new EmergencySimulationService(
                qm, allocService, new TriageScoringEngine(), analytics, repo, () -> now);

        AdminIGD admin = new AdminIGD("U-ADM-1", "Koordinator IGD", "admin@rs.id", true, "NIP-01");

        // Setup kapasitas terbatas: 2 Dokter, 3 Ruang, 4 Fasilitas
        repo.getDokterRepo().save(new Dokter("DR-1", "dr. Ardi Sp.EM", "ardi@rs.id", "Spesialis Emergensi"));
        repo.getDokterRepo().save(new Dokter("DR-2", "dr. Maya", "maya@rs.id", "Dokter Umum"));
        repo.getRuangRepo().save(new RuangResusitasi("R-1", "RES-01", "Resusitasi 1", 4));
        repo.getRuangRepo().save(new RuangTindakan("R-2", "TIN-01", "Tindakan 1", true));
        repo.getRuangRepo().save(new RuangObservasi("R-3", "OBS-01", "Observasi 1", 2));
        repo.getFasilitasRepo().save(new FasilitasPelayanan("F-1", "EKG-01", "Monitor EKG 1", JenisFasilitas.MONITOR_EKG));
        repo.getFasilitasRepo().save(new FasilitasPelayanan("F-2", "O2-01", "Oksigen 1", JenisFasilitas.OKSIGEN));
        repo.getFasilitasRepo().save(new FasilitasPelayanan("F-3", "O2-02", "Oksigen 2", JenisFasilitas.OKSIGEN));

        HasilSimulasi hasil = simService.jalankanSimulasiLonjakan(admin, 12, 2026L);

        assertEquals(12, hasil.getTotalPasienDibangkitkan());
        assertEquals(12, hasil.getTotalBerhasilDialokasikan() + hasil.getTotalMasihMenunggu());
        assertTrue(hasil.getTotalBerhasilDialokasikan() >= 1);
        assertTrue(hasil.getTotalMasihMenunggu() >= 1);
        assertFalse(hasil.getBottleneckTerdeteksi().isEmpty());
        assertTrue(hasil.getStatistikAkhir().getTotalMenunggu() == hasil.getTotalMasihMenunggu());

        // Verifikasi estimasi waktu tunggu bagi pasien yang masih menunggu di antrean
        List<TiketAntrean> sisa = qm.getDaftarAntreanTerurut();
        assertFalse(sisa.isEmpty());
        int estimasiTeratas = estimator.estimasiWaktuTungguMenit(sisa.get(0).getNomorTiket());
        assertTrue(estimasiTeratas >= 5);
    }
}
