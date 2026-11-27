package id.ac.unsil.pbo.smartigd.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import id.ac.unsil.pbo.smartigd.model.AlokasiPenanganan;
import id.ac.unsil.pbo.smartigd.model.CatatanTindakan;
import id.ac.unsil.pbo.smartigd.model.TiketAntrean;
import id.ac.unsil.pbo.smartigd.model.enums.StatusAkhirPasien;
import id.ac.unsil.pbo.smartigd.model.enums.StatusAntrean;
import id.ac.unsil.pbo.smartigd.model.enums.StatusDokter;
import id.ac.unsil.pbo.smartigd.model.user.Dokter;
import id.ac.unsil.pbo.smartigd.model.user.User;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * ViewModel untuk Role DOKTER: ubah status jaga, detail pasien aktif,
 * selesaikan penanganan (bebaskan resource otomatis), dan riwayat penanganan.
 */
public class DokterViewModel extends ViewModel {
    private final ServiceLocator locator = ServiceLocator.getInstance();

    private final MutableLiveData<Dokter> dokterProfile = new MutableLiveData<>();
    private final MutableLiveData<UiState<AlokasiPenanganan>> activeHandlingState = new MutableLiveData<>(UiState.idle());
    private final MutableLiveData<List<TiketAntrean>> riwayatPasien = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<UiState<String>> actionFeedback = new MutableLiveData<>(UiState.idle());

    public LiveData<Dokter> getDokterProfile() {
        return dokterProfile;
    }

    public LiveData<UiState<AlokasiPenanganan>> getActiveHandlingState() {
        return activeHandlingState;
    }

    public LiveData<List<TiketAntrean>> getRiwayatPasien() {
        return riwayatPasien;
    }

    public LiveData<UiState<String>> getActionFeedback() {
        return actionFeedback;
    }

    public DokterViewModel() {
        locator.addLiveUiListener(this::refreshDataDokter);
    }

    public void refreshDataDokter() {
        Dokter dokter = resolveCurrentDokter();
        if (dokter == null) {
            activeHandlingState.postValue(UiState.error("Sesi dokter tidak aktif."));
            return;
        }
        dokterProfile.postValue(dokter);

        Optional<AlokasiPenanganan> alokasiAktif = locator.getDataRepository().getAlokasiRepo().findAll().stream()
                .filter(a -> a.isAktif() && a.getDokter().getUid().equals(dokter.getUid()))
                .findFirst();

        if (alokasiAktif.isPresent()) {
            activeHandlingState.postValue(UiState.success(alokasiAktif.get()));
        } else {
            activeHandlingState.postValue(UiState.empty("Belum ada pasien aktif. Status jaga Anda saat ini: " + dokter.getStatusDokter().getLabel() + "."));
        }

        List<TiketAntrean> selesai = new ArrayList<>();
        for (TiketAntrean tiket : locator.getDataRepository().getTiketRepo().findAll()) {
            if (tiket.getStatus() == StatusAntrean.SELESAI && dokter.getUid().equals(tiket.getIdDokter())) {
                selesai.add(tiket);
            }
        }
        riwayatPasien.postValue(selesai);
    }

    public void ubahStatusJaga(StatusDokter statusBaru) {
        Dokter dokter = resolveCurrentDokter();
        if (dokter == null) {
            actionFeedback.setValue(UiState.error("Sesi dokter tidak aktif."));
            return;
        }
        try {
            dokter.ubahStatusJaga(statusBaru);
            locator.getDataRepository().getDokterRepo().save(dokter);
            actionFeedback.setValue(UiState.success(statusBaru.name(), "Status jaga diperbarui menjadi " + statusBaru.getLabel() + "."));
            refreshDataDokter();
        } catch (Exception e) {
            actionFeedback.setValue(UiState.error(e.getMessage()));
        }
    }

    public void selesaikanPenangananAktif(String diagnosisAwal, String ringkasanTindakan, StatusAkhirPasien statusAkhir) {
        Dokter dokter = resolveCurrentDokter();
        UiState<AlokasiPenanganan> current = activeHandlingState.getValue();
        if (dokter == null || current == null || current.getData() == null) {
            actionFeedback.setValue(UiState.error("Tidak ada pasien aktif yang sedang ditangani."));
            return;
        }
        try {
            CatatanTindakan catatan = new CatatanTindakan(
                    diagnosisAwal,
                    ringkasanTindakan,
                    statusAkhir,
                    dokter.getUid(),
                    locator.getTimeProvider().nowMillis()
            );
            locator.getAllocationService().selesaikanPenanganan(dokter, current.getData().getIdAlokasi(), catatan);
            actionFeedback.setValue(UiState.success(
                    current.getData().getTiket().getNomorTiket(),
                    "Penanganan selesai (" + statusAkhir.getLabel() + "). Dokter dan fasilitas otomatis dibebaskan."
            ));
            refreshDataDokter();
        } catch (Exception e) {
            actionFeedback.setValue(UiState.error(e.getMessage()));
        }
    }

    private Dokter resolveCurrentDokter() {
        User current = locator.getCurrentUser();
        if (current instanceof Dokter) {
            return locator.getDataRepository().getDokterRepo()
                    .findById(current.getUid())
                    .orElse((Dokter) current);
        }
        return null;
    }
}
