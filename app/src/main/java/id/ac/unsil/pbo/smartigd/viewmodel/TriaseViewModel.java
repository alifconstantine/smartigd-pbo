package id.ac.unsil.pbo.smartigd.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import id.ac.unsil.pbo.smartigd.model.AlokasiPenanganan;
import id.ac.unsil.pbo.smartigd.model.Pasien;
import id.ac.unsil.pbo.smartigd.model.TandaVital;
import id.ac.unsil.pbo.smartigd.model.TiketAntrean;
import id.ac.unsil.pbo.smartigd.model.enums.PrioritasTriase;
import id.ac.unsil.pbo.smartigd.model.user.User;

import java.util.List;
import java.util.UUID;

/**
 * ViewModel untuk Role TRIASE: registrasi pasien, rekomendasi triase, daftar antrean prioritas,
 * alokasi otomatis, dan eskalasi prioritas realtime.
 */
public class TriaseViewModel extends ViewModel {
    private final ServiceLocator locator = ServiceLocator.getInstance();

    private final MutableLiveData<UiState<List<TiketAntrean>>> queueState = new MutableLiveData<>(UiState.idle());
    private final MutableLiveData<UiState<AlokasiPenanganan>> allocationState = new MutableLiveData<>(UiState.idle());
    private final MutableLiveData<UiState<String>> actionFeedback = new MutableLiveData<>(UiState.idle());
    private final MutableLiveData<PrioritasTriase> recommendedPriority = new MutableLiveData<>();

    public LiveData<UiState<List<TiketAntrean>>> getQueueState() {
        return queueState;
    }

    public LiveData<UiState<AlokasiPenanganan>> getAllocationState() {
        return allocationState;
    }

    public LiveData<UiState<String>> getActionFeedback() {
        return actionFeedback;
    }

    public LiveData<PrioritasTriase> getRecommendedPriority() {
        return recommendedPriority;
    }

    public TriaseViewModel() {
        locator.addLiveUiListener(this::loadQueue);
    }

    public void loadQueue() {
        List<TiketAntrean> daftar = locator.getQueueManager().getDaftarAntreanTerurut();
        if (daftar.isEmpty()) {
            queueState.postValue(UiState.empty("Belum ada pasien menunggu. Tambah pasien baru melalui menu Registrasi."));
        } else {
            queueState.postValue(UiState.success(daftar));
        }
    }

    public void evaluasiRekomendasi(TandaVital tandaVital) {
        try {
            PrioritasTriase rekomendasi = locator.getTriageScoringEngine().rekomendasikanPrioritas(tandaVital);
            recommendedPriority.setValue(rekomendasi);
        } catch (Exception e) {
            actionFeedback.setValue(UiState.error(e.getMessage()));
        }
    }

    public void daftarkanPasien(
            String namaPasien,
            int usia,
            String jenisKelamin,
            String nomorRm,
            String kontakDarurat,
            String keluhanUtama,
            TandaVital tandaVital,
            PrioritasTriase prioritasDitetapkan
    ) {
        locator.getFirestoreRepository().generateNextTicketNumberAsync(new id.ac.unsil.pbo.smartigd.repository.DataCallback<String>() {
            @Override
            public void onSuccess(String nomorTiket) {
                try {
                    User pelaku = locator.getCurrentUser();
                    String idPetugas = pelaku == null ? "TRIASE" : pelaku.getUid();
                    String uidShort = UUID.randomUUID().toString().substring(0, 6).toUpperCase();

                    Pasien pasien = new Pasien("P-" + uidShort, namaPasien, usia, jenisKelamin, nomorRm, kontakDarurat);
                    PrioritasTriase rekomendasi = locator.getTriageScoringEngine().rekomendasikanPrioritas(tandaVital);
                    PrioritasTriase finalPrioritas = prioritasDitetapkan == null ? rekomendasi : prioritasDitetapkan;

                    TiketAntrean tiket = new TiketAntrean(
                            "T-" + nomorTiket,
                            nomorTiket,
                            pasien,
                            tandaVital,
                            keluhanUtama,
                            rekomendasi,
                            finalPrioritas,
                            locator.getTimeProvider().nowMillis(),
                            idPetugas
                    );

                    locator.getDataRepository().getPasienRepo().save(pasien);
                    locator.getDataRepository().getTiketRepo().save(tiket);
                    locator.getQueueManager().daftarkanTiket(tiket);
                    locator.getAllocationService().sinkronkanProyeksiPublik(tiket, null, null);

                    actionFeedback.postValue(UiState.success(
                            nomorTiket,
                            "Tiket " + nomorTiket + " (PIN: " + tiket.getKodeVerifikasi() + ") masuk antrean " + finalPrioritas.getLabelMedis() + "."
                    ));
                    loadQueue();
                } catch (Exception e) {
                    actionFeedback.postValue(UiState.error(e.getMessage()));
                }
            }

            @Override
            public void onError(Exception exception) {
                actionFeedback.postValue(UiState.error("Gagal membuat nomor tiket: " + exception.getMessage()));
            }
        });
    }

    public void alokasikanPasienTeratas() {
        try {
            User pelaku = locator.getCurrentUser();
            AlokasiPenanganan alokasi = locator.getAllocationService().alokasikanPasienBerikutnya(pelaku);
            allocationState.setValue(UiState.success(
                    alokasi,
                    "Tiket " + alokasi.getTiket().getNomorTiket() + " dialokasikan ke "
                            + alokasi.getDokter().getNamaLengkap() + " (" + alokasi.getRuang().getNamaRuang() + ")."
            ));
            loadQueue();
        } catch (Exception e) {
            allocationState.setValue(UiState.error(e.getMessage()));
        }
    }

    public void eskalasiPasien(String nomorTiket, PrioritasTriase prioritasBaru, String alasanMedis) {
        try {
            User pelaku = locator.getCurrentUser();
            String idPetugas = pelaku == null ? "TRIASE" : pelaku.getUid();
            locator.getQueueManager().eskalasiTiket(nomorTiket, prioritasBaru, alasanMedis, idPetugas);
            locator.getQueueManager().cariByNomorTiket(nomorTiket).ifPresent(tiket -> {
                locator.getDataRepository().getTiketRepo().save(tiket);
                locator.getAllocationService().sinkronkanProyeksiPublik(tiket, null, null);
            });
            actionFeedback.setValue(UiState.success(nomorTiket, "Prioritas tiket " + nomorTiket + " dinaikkan ke " + prioritasBaru.getLabelMedis() + "."));
            loadQueue();
        } catch (Exception e) {
            actionFeedback.setValue(UiState.error(e.getMessage()));
        }
    }
}
