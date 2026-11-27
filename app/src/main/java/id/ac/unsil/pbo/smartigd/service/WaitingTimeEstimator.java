package id.ac.unsil.pbo.smartigd.service;

import id.ac.unsil.pbo.smartigd.model.TiketAntrean;
import id.ac.unsil.pbo.smartigd.model.enums.PrioritasTriase;
import id.ac.unsil.pbo.smartigd.model.user.Dokter;
import id.ac.unsil.pbo.smartigd.repository.IgdDataRepository;

import java.util.List;

/**
 * Menghitung estimasi waktu tunggu pasien berdasarkan posisi di PriorityQueue,
 * bobot durasi penanganan pasien di depannya, serta kapasitas dokter aktif.
 */
public class WaitingTimeEstimator {
    private final EmergencyQueueManager queueManager;
    private final IgdDataRepository dataRepository;

    public WaitingTimeEstimator(EmergencyQueueManager queueManager, IgdDataRepository dataRepository) {
        this.queueManager = queueManager;
        this.dataRepository = dataRepository;
    }

    public int estimasiWaktuTungguMenit(String nomorTiket) {
        List<TiketAntrean> terurut = queueManager.getDaftarAntreanTerurut();
        int indeks = -1;
        for (int i = 0; i < terurut.size(); i++) {
            if (terurut.get(i).getNomorTiket().equalsIgnoreCase(nomorTiket)) {
                indeks = i;
                break;
            }
        }
        if (indeks < 0) {
            return 0;
        }
        if (indeks == 0) {
            return 5;
        }

        int totalDurasiDiDepan = 0;
        for (int i = 0; i < indeks; i++) {
            totalDurasiDiDepan += estimasiDurasiPerPrioritas(terurut.get(i).getPrioritas());
        }

        long dokterAktif = dataRepository.getDokterRepo().findAll().stream()
                .filter(Dokter::isAktif)
                .count();
        int pembagi = (int) Math.max(1L, dokterAktif);
        return Math.max(5, totalDurasiDiDepan / pembagi);
    }

    private int estimasiDurasiPerPrioritas(PrioritasTriase prioritas) {
        switch (prioritas) {
            case MERAH:
                return 45;
            case KUNING:
                return 25;
            default:
                return 15;
        }
    }
}
