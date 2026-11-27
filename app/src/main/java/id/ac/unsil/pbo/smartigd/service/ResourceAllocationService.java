package id.ac.unsil.pbo.smartigd.service;

import id.ac.unsil.pbo.smartigd.exception.InvalidTriageException;
import id.ac.unsil.pbo.smartigd.exception.QueueEmptyException;
import id.ac.unsil.pbo.smartigd.exception.ResourceNotAvailableException;
import id.ac.unsil.pbo.smartigd.exception.UnauthorizedActionException;
import id.ac.unsil.pbo.smartigd.model.AlokasiPenanganan;
import id.ac.unsil.pbo.smartigd.model.CatatanTindakan;
import id.ac.unsil.pbo.smartigd.model.FasilitasPelayanan;
import id.ac.unsil.pbo.smartigd.model.PublicTicketStatus;
import id.ac.unsil.pbo.smartigd.model.TiketAntrean;
import id.ac.unsil.pbo.smartigd.model.enums.JenisFasilitas;
import id.ac.unsil.pbo.smartigd.model.enums.PrioritasTriase;
import id.ac.unsil.pbo.smartigd.model.enums.StatusAntrean;
import id.ac.unsil.pbo.smartigd.model.room.RuangPemeriksaan;
import id.ac.unsil.pbo.smartigd.model.user.Dokter;
import id.ac.unsil.pbo.smartigd.model.user.User;
import id.ac.unsil.pbo.smartigd.repository.IgdDataRepository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * Layanan alokasi atomik pasien IGD ke Dokter, RuangPemeriksaan, dan FasilitasPelayanan,
 * sekaligus menangani penyelesaian penanganan, pembebasan resource, sterilisasi, dan proyeksi Guest.
 */
public class ResourceAllocationService {
    private final EmergencyQueueManager queueManager;
    private final IgdDataRepository dataRepository;
    private final WaitingTimeEstimator waitingTimeEstimator;
    private final TimeProvider timeProvider;

    public ResourceAllocationService(
            EmergencyQueueManager queueManager,
            IgdDataRepository dataRepository,
            WaitingTimeEstimator waitingTimeEstimator,
            TimeProvider timeProvider
    ) {
        this.queueManager = queueManager;
        this.dataRepository = dataRepository;
        this.waitingTimeEstimator = waitingTimeEstimator;
        this.timeProvider = timeProvider == null ? TimeProvider.systemClock() : timeProvider;
    }

    /**
     * Alokasi otomatis penuh untuk pasien teratas di PriorityQueue.
     * Menjamin atomisitas: bila Dokter, Ruang, atau Fasilitas wajib tidak tersedia,
     * tidak ada resource yang terkunci dan tiket tetap berada di antrean.
     */
    public AlokasiPenanganan alokasikanPasienBerikutnya(User pelaku)
            throws UnauthorizedActionException, QueueEmptyException, ResourceNotAvailableException {
        validasiAksesAlokasi(pelaku);

        TiketAntrean tiket = queueManager.lihatPasienTeratas();
        Dokter dokter = pilihDokterTerbaik(tiket.getPrioritas());
        RuangPemeriksaan ruang = pilihRuangTerbaik(tiket.getPrioritas());
        List<FasilitasPelayanan> fasilitas = pilihFasilitasWajib(ruang);

        // Semua resource tervalidasi tersedia — lakukan penguncian atomik
        queueManager.ambilPasienBerikutnya();
        return eksekusiAlokasiAtomik(tiket, dokter, ruang, fasilitas);
    }

    /**
     * Method Overloading (Static Polymorphism): alokasi manual dengan memilih tiket, dokter, dan ruang tertentu.
     */
    public AlokasiPenanganan alokasikanPasienBerikutnya(
            User pelaku,
            String nomorTiket,
            String dokterId,
            String ruangId
    ) throws UnauthorizedActionException, InvalidTriageException, ResourceNotAvailableException {
        validasiAksesAlokasi(pelaku);

        TiketAntrean tiket = queueManager.cariByNomorTiket(nomorTiket)
                .orElseThrow(() -> new InvalidTriageException("Nomor tiket " + nomorTiket + " tidak ditemukan."));
        if (tiket.getStatus() != StatusAntrean.MENUNGGU) {
            throw new InvalidTriageException("Tiket " + nomorTiket + " tidak berstatus MENUNGGU.");
        }

        Dokter dokter = dataRepository.getDokterRepo().findById(dokterId)
                .orElseThrow(() -> new ResourceNotAvailableException("DOKTER", "Dokter tidak ditemukan."));
        if (!dokter.isTersedia()) {
            throw new ResourceNotAvailableException("DOKTER", "Dokter " + dokter.getNamaLengkap() + " tidak tersedia.");
        }

        RuangPemeriksaan ruang = dataRepository.getRuangRepo().findById(ruangId)
                .orElseThrow(() -> new ResourceNotAvailableException("RUANG", "Ruang pemeriksaan tidak ditemukan."));
        if (!ruang.isTersedia() || !ruang.isCocokUntuk(tiket.getPrioritas())) {
            throw new ResourceNotAvailableException(
                    "RUANG",
                    "Ruang " + ruang.getNamaRuang() + " tidak tersedia atau tidak kompatibel untuk prioritas "
                            + tiket.getPrioritas().name() + "."
            );
        }

        List<FasilitasPelayanan> fasilitas = pilihFasilitasWajib(ruang);
        queueManager.keluarkanTiketDariAntrean(tiket.getNomorTiket());
        return eksekusiAlokasiAtomik(tiket, dokter, ruang, fasilitas);
    }

    /**
     * Menyelesaikan penanganan pasien oleh Dokter dan otomatis membebaskan Dokter, Ruang, dan Fasilitas.
     */
    public void selesaikanPenanganan(Dokter dokter, String idAlokasi, CatatanTindakan catatan)
            throws UnauthorizedActionException, InvalidTriageException {
        if (dokter == null || !dokter.isAktif()) {
            throw new UnauthorizedActionException("Hanya Dokter aktif yang dapat menyelesaikan penanganan.");
        }
        AlokasiPenanganan alokasi = dataRepository.getAlokasiRepo().findById(idAlokasi)
                .orElseThrow(() -> new InvalidTriageException("Data alokasi penanganan tidak ditemukan."));
        if (!alokasi.getDokter().getUid().equals(dokter.getUid())) {
            throw new UnauthorizedActionException("Dokter hanya dapat menyelesaikan pasien yang sedang ditanganinya.");
        }
        if (!alokasi.isAktif()) {
            throw new InvalidTriageException("Sesi penanganan ini sudah diselesaikan sebelumnya.");
        }

        TiketAntrean tiket = alokasi.getTiket();
        tiket.selesaikan(catatan);
        alokasi.bebaskanSemuaResource(catatan.getWaktuSelesaiMillis());

        dataRepository.getTiketRepo().save(tiket);
        dataRepository.getDokterRepo().save(alokasi.getDokter());
        dataRepository.getRuangRepo().save(alokasi.getRuang());
        for (FasilitasPelayanan alat : alokasi.getDaftarFasilitas()) {
            dataRepository.getFasilitasRepo().save(alat);
        }
        dataRepository.getAlokasiRepo().save(alokasi);
        sinkronkanProyeksiPublik(tiket, alokasi.getDokter(), alokasi.getRuang());
    }

    /**
     * Menandai sterilisasi ruang selesai (khusus Admin IGD).
     */
    public void selesaikanSterilisasiRuang(User pelaku, String idRuang)
            throws UnauthorizedActionException, ResourceNotAvailableException {
        if (pelaku == null || !pelaku.canManageResources()) {
            throw new UnauthorizedActionException("Hanya Admin IGD yang berwenang mengelola sterilisasi ruang.");
        }
        RuangPemeriksaan ruang = dataRepository.getRuangRepo().findById(idRuang)
                .orElseThrow(() -> new ResourceNotAvailableException("RUANG", "Ruang tidak ditemukan."));
        ruang.selesaikanSterilisasi();
        dataRepository.getRuangRepo().save(ruang);
    }

    public PublicTicketStatus sinkronkanProyeksiPublik(TiketAntrean tiket, Dokter dokter, RuangPemeriksaan ruang) {
        int posisi = (tiket.getStatus() == StatusAntrean.MENUNGGU)
                ? queueManager.getPosisiAntrean(tiket.getNomorTiket())
                : 0;
        int estimasi = (tiket.getStatus() == StatusAntrean.MENUNGGU)
                ? waitingTimeEstimator.estimasiWaktuTungguMenit(tiket.getNomorTiket())
                : 0;
        PublicTicketStatus statusPublik = new PublicTicketStatus(
                tiket.getNomorTiket(),
                tiket.getKodeVerifikasi(),
                tiket.getPasien().getNamaTersamarkan(),
                tiket.getPrioritas(),
                tiket.getStatus(),
                posisi,
                estimasi,
                dokter == null ? "" : dokter.getNamaLengkap(),
                ruang == null ? "" : ruang.getNamaRuang(),
                timeProvider.nowMillis()
        );
        dataRepository.savePublicTicketStatus(statusPublik);
        return statusPublik;
    }

    private void validasiAksesAlokasi(User pelaku) throws UnauthorizedActionException {
        if (pelaku == null || !pelaku.canAllocatePatient()) {
            throw new UnauthorizedActionException(
                    "Pengguna tidak memiliki hak akses untuk melakukan alokasi pasien."
            );
        }
    }

    private Dokter pilihDokterTerbaik(PrioritasTriase prioritas) throws ResourceNotAvailableException {
        return dataRepository.getDokterRepo().findAll().stream()
                .filter(Dokter::isTersedia)
                .max(Comparator.comparingInt(d -> d.hitungSkorKecocokan(prioritas)))
                .orElseThrow(() -> new ResourceNotAvailableException(
                        "DOKTER",
                        "Seluruh dokter IGD sedang bertugas atau istirahat."
                ));
    }

    private RuangPemeriksaan pilihRuangTerbaik(PrioritasTriase prioritas) throws ResourceNotAvailableException {
        List<RuangPemeriksaan> kandidat = new ArrayList<>();
        for (RuangPemeriksaan ruang : dataRepository.getRuangRepo().findAll()) {
            if (ruang.isTersedia() && ruang.isCocokUntuk(prioritas)) {
                kandidat.add(ruang);
            }
        }
        if (kandidat.isEmpty()) {
            throw new ResourceNotAvailableException(
                    "RUANG",
                    "Tidak ada ruang pemeriksaan yang kosong untuk prioritas " + prioritas.getLabelMedis() + "."
            );
        }
        // Prioritaskan ruang dengan prioritas utama paling cocok (mis. HIJAU -> Observasi dulu sebelum fallback Tindakan)
        kandidat.sort(Comparator.comparingInt(r -> r.getPrioritasUtama() == prioritas ? 0 : 1));
        return kandidat.get(0);
    }

    private List<FasilitasPelayanan> pilihFasilitasWajib(RuangPemeriksaan ruang)
            throws ResourceNotAvailableException {
        List<FasilitasPelayanan> terpilih = new ArrayList<>();
        List<FasilitasPelayanan> semuaAlat = dataRepository.getFasilitasRepo().findAll();
        for (JenisFasilitas jenisWajib : ruang.getFasilitasWajib()) {
            FasilitasPelayanan ditemukan = null;
            for (FasilitasPelayanan alat : semuaAlat) {
                if (alat.getJenis() == jenisWajib && alat.isTersedia() && !terpilih.contains(alat)) {
                    ditemukan = alat;
                    break;
                }
            }
            if (ditemukan == null) {
                throw new ResourceNotAvailableException(
                        "FASILITAS",
                        "Fasilitas wajib " + jenisWajib.getLabel() + " sedang tidak tersedia."
                );
            }
            terpilih.add(ditemukan);
        }
        return terpilih;
    }

    private AlokasiPenanganan eksekusiAlokasiAtomik(
            TiketAntrean tiket,
            Dokter dokter,
            RuangPemeriksaan ruang,
            List<FasilitasPelayanan> fasilitas
    ) throws ResourceNotAvailableException {
        long now = timeProvider.nowMillis();
        dokter.alokasikan(tiket.getIdTiket());
        ruang.alokasikan(tiket.getIdTiket());
        List<String> idFasilitas = new ArrayList<>();
        for (FasilitasPelayanan alat : fasilitas) {
            alat.alokasikan(tiket.getIdTiket());
            idFasilitas.add(alat.getIdFasilitas());
        }

        tiket.tandaiDitangani(dokter.getUid(), ruang.getIdRuang(), idFasilitas, now);
        AlokasiPenanganan alokasi = new AlokasiPenanganan(
                "ALK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(),
                tiket,
                dokter,
                ruang,
                fasilitas,
                now
        );

        dataRepository.getTiketRepo().save(tiket);
        dataRepository.getDokterRepo().save(dokter);
        dataRepository.getRuangRepo().save(ruang);
        for (FasilitasPelayanan alat : fasilitas) {
            dataRepository.getFasilitasRepo().save(alat);
        }
        dataRepository.getAlokasiRepo().save(alokasi);
        sinkronkanProyeksiPublik(tiket, dokter, ruang);
        return alokasi;
    }
}
