package id.ac.unsil.pbo.smartigd.service;

import id.ac.unsil.pbo.smartigd.exception.DuplicateResourceException;
import id.ac.unsil.pbo.smartigd.exception.InvalidTriageException;
import id.ac.unsil.pbo.smartigd.exception.QueueEmptyException;
import id.ac.unsil.pbo.smartigd.exception.ResourceNotAvailableException;
import id.ac.unsil.pbo.smartigd.exception.UnauthorizedActionException;
import id.ac.unsil.pbo.smartigd.model.AlokasiPenanganan;
import id.ac.unsil.pbo.smartigd.model.HasilSimulasi;
import id.ac.unsil.pbo.smartigd.model.Pasien;
import id.ac.unsil.pbo.smartigd.model.StatistikIGD;
import id.ac.unsil.pbo.smartigd.model.TandaVital;
import id.ac.unsil.pbo.smartigd.model.TiketAntrean;
import id.ac.unsil.pbo.smartigd.model.enums.PrioritasTriase;
import id.ac.unsil.pbo.smartigd.model.enums.TingkatKesadaran;
import id.ac.unsil.pbo.smartigd.model.user.User;
import id.ac.unsil.pbo.smartigd.repository.IgdDataRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Panel simulasi lonjakan pasien IGD (Role ADMIN) untuk mendemonstrasikan antrean cerdas
 * serta pendeteksian kondisi kapasitas penuh / bottleneck sumber daya.
 */
public class EmergencySimulationService {
    private static final String[] NAMA_DEPAN = {
            "Budi", "Siti", "Andi", "Dewi", "Rizky", "Putri", "Fajar", "Nadia", "Hendra", "Rina"
    };
    private static final String[] NAMA_BELAKANG = {
            "Santoso", "Rahayu", "Pratama", "Lestari", "Wijaya", "Kusuma", "Nugroho", "Saputra"
    };
    private static final String[] KELUHAN_MERAH = {
            "Nyeri dada hebat menjalar ke lengan kiri",
            "Sesak napas berat dengan penurunan kesadaran",
            "Trauma kepala akibat kecelakaan lalu lintas"
    };
    private static final String[] KELUHAN_KUNING = {
            "Demam tinggi 39.5C disertai kejang singkat",
            "Luka robek dalam pada lengan kanan",
            "Asma eksaserbasi sedang"
    };
    private static final String[] KELUHAN_HIJAU = {
            "Keseleo pergelangan kaki ringan",
            "Mual dan nyeri ulu hati ringan",
            "Luka lecet dangkal"
    };

    private final EmergencyQueueManager queueManager;
    private final ResourceAllocationService allocationService;
    private final TriageScoringEngine triageScoringEngine;
    private final DashboardAnalyticsService analyticsService;
    private final IgdDataRepository dataRepository;
    private final TimeProvider timeProvider;

    public EmergencySimulationService(
            EmergencyQueueManager queueManager,
            ResourceAllocationService allocationService,
            TriageScoringEngine triageScoringEngine,
            DashboardAnalyticsService analyticsService,
            IgdDataRepository dataRepository,
            TimeProvider timeProvider
    ) {
        this.queueManager = queueManager;
        this.allocationService = allocationService;
        this.triageScoringEngine = triageScoringEngine;
        this.analyticsService = analyticsService;
        this.dataRepository = dataRepository;
        this.timeProvider = timeProvider == null ? TimeProvider.systemClock() : timeProvider;
    }

    public HasilSimulasi jalankanSimulasiLonjakan(User pelaku, int jumlahPasien, long seed)
            throws UnauthorizedActionException, InvalidTriageException {
        if (pelaku == null || !pelaku.canManageResources()) {
            throw new UnauthorizedActionException("Hanya Admin IGD yang dapat menjalankan simulasi lonjakan pasien.");
        }
        if (jumlahPasien <= 0 || jumlahPasien > 50) {
            throw new InvalidTriageException("Jumlah pasien simulasi harus berada pada rentang 1–50.");
        }

        Random random = new Random(seed);
        List<String> logKejadian = new ArrayList<>();
        List<String> bottlenecks = new ArrayList<>();
        long baseTime = timeProvider.nowMillis();

        // 1. Bangkitkan pasien acak dengan distribusi realistis (20% Merah, 35% Kuning, 45% Hijau)
        for (int i = 0; i < jumlahPasien; i++) {
            String nomorTiket = dataRepository.nextTicketNumber();
            String idSuffix = nomorTiket.replace("IGD-", "");
            String nama = NAMA_DEPAN[random.nextInt(NAMA_DEPAN.length)] + " "
                    + NAMA_BELAKANG[random.nextInt(NAMA_BELAKANG.length)];
            int usia = 15 + random.nextInt(65);
            String jk = random.nextBoolean() ? "Laki-laki" : "Perempuan";
            Pasien pasien = new Pasien("SIM-P-" + idSuffix, nama, usia, jk, "RM-SIM-" + idSuffix, "08120000" + idSuffix);

            double roll = random.nextDouble();
            TandaVital vital;
            String keluhan;
            if (roll < 0.20) {
                vital = new TandaVital(148, 86, 75, 50, 36.8, TingkatKesadaran.PAIN);
                keluhan = KELUHAN_MERAH[random.nextInt(KELUHAN_MERAH.length)];
            } else if (roll < 0.55) {
                vital = new TandaVital(118, 92, 165, 95, 39.2, TingkatKesadaran.VOICE);
                keluhan = KELUHAN_KUNING[random.nextInt(KELUHAN_KUNING.length)];
            } else {
                vital = new TandaVital(82, 98, 120, 80, 36.7, TingkatKesadaran.ALERT);
                keluhan = KELUHAN_HIJAU[random.nextInt(KELUHAN_HIJAU.length)];
            }

            PrioritasTriase rekomendasi = triageScoringEngine.rekomendasikanPrioritas(vital);
            TiketAntrean tiket = new TiketAntrean(
                    "SIM-T-" + idSuffix,
                    nomorTiket,
                    pasien,
                    vital,
                    keluhan,
                    rekomendasi,
                    rekomendasi,
                    baseTime + (i * 15_000L),
                    pelaku.getUid()
            );

            dataRepository.getPasienRepo().save(pasien);
            dataRepository.getTiketRepo().save(tiket);
            try {
                queueManager.daftarkanTiket(tiket);
            } catch (DuplicateResourceException e) {
                logKejadian.add("Lewati tiket duplikat: " + nomorTiket);
                continue;
            }
            allocationService.sinkronkanProyeksiPublik(tiket, null, null);
            logKejadian.add("Registrasi " + nomorTiket + " (" + rekomendasi.name() + ") - " + nama);
        }

        // 2. Picu alokasi otomatis berulang hingga antrean habis atau resource penuh
        int berhasilDialokasikan = 0;
        for (int i = 0; i < jumlahPasien; i++) {
            try {
                AlokasiPenanganan alokasi = allocationService.alokasikanPasienBerikutnya(pelaku);
                berhasilDialokasikan++;
                logKejadian.add("Alokasi sukses " + alokasi.getTiket().getNomorTiket()
                        + " -> " + alokasi.getDokter().getNamaLengkap()
                        + " di " + alokasi.getRuang().getNamaRuang());
            } catch (QueueEmptyException e) {
                break;
            } catch (ResourceNotAvailableException e) {
                String bottleneckMsg = e.getResourceType() + ": " + e.getMessage();
                if (!bottlenecks.contains(bottleneckMsg)) {
                    bottlenecks.add(bottleneckMsg);
                }
                logKejadian.add("Alokasi tertahan (" + bottleneckMsg + ")");
                break;
            }
        }

        StatistikIGD statistikAkhir = analyticsService.hitungStatistik();
        return new HasilSimulasi(
                jumlahPasien,
                berhasilDialokasikan,
                queueManager.getJumlahMenunggu(),
                logKejadian,
                bottlenecks,
                statistikAkhir
        );
    }
}
