package id.ac.unsil.pbo.smartigd.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import id.ac.unsil.pbo.smartigd.model.FasilitasPelayanan;
import id.ac.unsil.pbo.smartigd.model.HasilSimulasi;
import id.ac.unsil.pbo.smartigd.model.StatistikIGD;
import id.ac.unsil.pbo.smartigd.model.room.RuangPemeriksaan;
import id.ac.unsil.pbo.smartigd.model.user.User;

import java.util.ArrayList;
import java.util.List;

/**
 * ViewModel untuk Role ADMIN: dashboard statistik & okupansi live, manajemen ruang & sterilisasi,
 * manajemen fasilitas, manajemen status staf, serta panel simulasi lonjakan pasien IGD.
 */
public class AdminViewModel extends ViewModel {
    private final ServiceLocator locator = ServiceLocator.getInstance();

    private final MutableLiveData<StatistikIGD> statistikLiveData = new MutableLiveData<>();
    private final MutableLiveData<List<RuangPemeriksaan>> daftarRuang = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<List<FasilitasPelayanan>> daftarFasilitas = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<List<User>> daftarStaf = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<UiState<HasilSimulasi>> simulationState = new MutableLiveData<>(UiState.idle());
    private final MutableLiveData<UiState<String>> actionFeedback = new MutableLiveData<>(UiState.idle());

    public AdminViewModel() {
        locator.addLiveUiListener(this::refreshDashboard);
    }

    public LiveData<StatistikIGD> getStatistikLiveData() {
        return statistikLiveData;
    }

    public LiveData<List<RuangPemeriksaan>> getDaftarRuang() {
        return daftarRuang;
    }

    public LiveData<List<FasilitasPelayanan>> getDaftarFasilitas() {
        return daftarFasilitas;
    }

    public LiveData<List<User>> getDaftarStaf() {
        return daftarStaf;
    }

    public LiveData<UiState<HasilSimulasi>> getSimulationState() {
        return simulationState;
    }

    public LiveData<UiState<String>> getActionFeedback() {
        return actionFeedback;
    }

    public void refreshDashboard() {
        statistikLiveData.postValue(locator.getAnalyticsService().hitungStatistik());
        daftarRuang.postValue(locator.getDataRepository().getRuangRepo().findAll());
        daftarFasilitas.postValue(locator.getDataRepository().getFasilitasRepo().findAll());
        daftarStaf.postValue(locator.getDataRepository().getUserRepo().findAll());
    }

    public void simpanRuang(RuangPemeriksaan ruang) {
        try {
            validasiAdmin();
            locator.getDataRepository().getRuangRepo().save(ruang);
            actionFeedback.setValue(UiState.success(ruang.getIdRuang(), "Ruang " + ruang.getNamaRuang() + " tersimpan."));
            refreshDashboard();
        } catch (Exception e) {
            actionFeedback.setValue(UiState.error(e.getMessage()));
        }
    }

    public void selesaikanSterilisasiRuang(String idRuang) {
        try {
            locator.getAllocationService().selesaikanSterilisasiRuang(locator.getCurrentUser(), idRuang);
            actionFeedback.setValue(UiState.success(idRuang, "Sterilisasi selesai. Ruang kembali siap digunakan."));
            refreshDashboard();
        } catch (Exception e) {
            actionFeedback.setValue(UiState.error(e.getMessage()));
        }
    }

    public void simpanFasilitas(FasilitasPelayanan alat) {
        try {
            validasiAdmin();
            locator.getDataRepository().getFasilitasRepo().save(alat);
            actionFeedback.setValue(UiState.success(alat.getIdFasilitas(), "Fasilitas " + alat.getNamaAlat() + " tersimpan."));
            refreshDashboard();
        } catch (Exception e) {
            actionFeedback.setValue(UiState.error(e.getMessage()));
        }
    }

    public void togglePerawatanFasilitas(String idFasilitas, boolean dalamPerawatan) {
        try {
            validasiAdmin();
            FasilitasPelayanan alat = locator.getDataRepository().getFasilitasRepo()
                    .findById(idFasilitas)
                    .orElseThrow(() -> new IllegalArgumentException("Fasilitas tidak ditemukan."));
            alat.setDalamPerawatan(dalamPerawatan);
            locator.getDataRepository().getFasilitasRepo().save(alat);
            actionFeedback.setValue(UiState.success(idFasilitas, "Status " + alat.getNamaAlat() + " diperbarui."));
            refreshDashboard();
        } catch (Exception e) {
            actionFeedback.setValue(UiState.error(e.getMessage()));
        }
    }

    public void toggleStatusAktifStaf(String uid, boolean aktifBaru) {
        try {
            validasiAdmin();
            User staf = locator.getDataRepository().getUserRepo()
                    .findById(uid)
                    .orElseThrow(() -> new IllegalArgumentException("Data staf tidak ditemukan."));
            if (locator.getCurrentUser() != null && locator.getCurrentUser().getUid().equals(uid)) {
                throw new IllegalArgumentException("Tidak dapat menonaktifkan akun Anda sendiri.");
            }
            staf.setAktif(aktifBaru);
            locator.getDataRepository().getUserRepo().save(staf);
            actionFeedback.setValue(UiState.success(uid, "Status akun " + staf.getNamaLengkap() + " diperbarui."));
            refreshDashboard();
        } catch (Exception e) {
            actionFeedback.setValue(UiState.error(e.getMessage()));
        }
    }

    public void jalankanSimulasi(int jumlahPasien, long seed) {
        simulationState.setValue(UiState.loading("Menjalankan simulasi " + jumlahPasien + " pasien..."));
        try {
            HasilSimulasi hasil = locator.getSimulationService()
                    .jalankanSimulasiLonjakan(locator.getCurrentUser(), jumlahPasien, seed);
            simulationState.setValue(UiState.success(hasil, "Simulasi selesai."));
            refreshDashboard();
        } catch (Exception e) {
            simulationState.setValue(UiState.error(e.getMessage()));
        }
    }

    private void validasiAdmin() {
        User current = locator.getCurrentUser();
        if (current == null || !current.canManageResources()) {
            throw new IllegalStateException("Hanya Admin IGD yang berwenang melakukan aksi ini.");
        }
    }
}
