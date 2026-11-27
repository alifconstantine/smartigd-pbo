package id.ac.unsil.pbo.smartigd.service;

import id.ac.unsil.pbo.smartigd.model.FasilitasPelayanan;
import id.ac.unsil.pbo.smartigd.model.StatistikIGD;
import id.ac.unsil.pbo.smartigd.model.TiketAntrean;
import id.ac.unsil.pbo.smartigd.model.enums.PrioritasTriase;
import id.ac.unsil.pbo.smartigd.model.enums.StatusAntrean;
import id.ac.unsil.pbo.smartigd.model.enums.StatusRuang;
import id.ac.unsil.pbo.smartigd.model.room.RuangPemeriksaan;
import id.ac.unsil.pbo.smartigd.model.user.Dokter;
import id.ac.unsil.pbo.smartigd.repository.IgdDataRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Menghitung agregasi statistik & okupansi IGD secara realtime (menggunakan HashMap).
 */
public class DashboardAnalyticsService {
    private final IgdDataRepository dataRepository;
    private final TimeProvider timeProvider;

    public DashboardAnalyticsService(IgdDataRepository dataRepository, TimeProvider timeProvider) {
        this.dataRepository = dataRepository;
        this.timeProvider = timeProvider == null ? TimeProvider.systemClock() : timeProvider;
    }

    public StatistikIGD hitungStatistik() {
        long now = timeProvider.nowMillis();
        Map<PrioritasTriase, Integer> menungguPerPrioritas = new HashMap<>();
        for (PrioritasTriase p : PrioritasTriase.values()) {
            menungguPerPrioritas.put(p, 0);
        }

        int totalMenunggu = 0;
        int totalDitangani = 0;
        int totalSelesai = 0;
        long totalMenitTunggu = 0L;
        int jumlahSampelTunggu = 0;

        for (TiketAntrean tiket : dataRepository.getTiketRepo().findAll()) {
            if (tiket.getStatus() == StatusAntrean.MENUNGGU) {
                totalMenunggu++;
                menungguPerPrioritas.put(
                        tiket.getPrioritas(),
                        menungguPerPrioritas.getOrDefault(tiket.getPrioritas(), 0) + 1
                );
                totalMenitTunggu += tiket.hitungMenitMenunggu(now);
                jumlahSampelTunggu++;
            } else if (tiket.getStatus() == StatusAntrean.DITANGANI || tiket.getStatus() == StatusAntrean.DIPANGGIL) {
                totalDitangani++;
                totalMenitTunggu += tiket.hitungMenitMenunggu(now);
                jumlahSampelTunggu++;
            } else if (tiket.getStatus() == StatusAntrean.SELESAI) {
                totalSelesai++;
            }
        }

        List<Dokter> dokterList = dataRepository.getDokterRepo().findAll();
        int dokterTersedia = (int) dokterList.stream().filter(Dokter::isTersedia).count();

        List<RuangPemeriksaan> ruangList = dataRepository.getRuangRepo().findAll();
        int ruangKosong = 0;
        int ruangTerisi = 0;
        int ruangSterilisasi = 0;
        for (RuangPemeriksaan ruang : ruangList) {
            if (ruang.getStatusRuang() == StatusRuang.KOSONG) {
                ruangKosong++;
            } else if (ruang.getStatusRuang() == StatusRuang.TERISI) {
                ruangTerisi++;
            } else if (ruang.getStatusRuang() == StatusRuang.STERILISASI) {
                ruangSterilisasi++;
            }
        }

        List<FasilitasPelayanan> fasilitasList = dataRepository.getFasilitasRepo().findAll();
        int fasilitasTersedia = (int) fasilitasList.stream().filter(FasilitasPelayanan::isTersedia).count();

        long rataRataTunggu = jumlahSampelTunggu == 0 ? 0L : (totalMenitTunggu / jumlahSampelTunggu);

        return new StatistikIGD(
                menungguPerPrioritas,
                totalMenunggu,
                totalDitangani,
                totalSelesai,
                dokterTersedia,
                dokterList.size(),
                ruangKosong,
                ruangTerisi,
                ruangSterilisasi,
                ruangList.size(),
                fasilitasTersedia,
                fasilitasList.size(),
                rataRataTunggu
        );
    }
}
