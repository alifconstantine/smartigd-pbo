package id.ac.unsil.pbo.smartigd.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import id.ac.unsil.pbo.smartigd.model.PublicTicketStatus;
import id.ac.unsil.pbo.smartigd.repository.DataCallback;
import id.ac.unsil.pbo.smartigd.repository.firebase.FirestoreIgdDataRepository;

import java.util.Optional;

/**
 * ViewModel untuk akses Guest (Pasien / Keluarga cek tiket tanpa login).
 * Hanya membaca proyeksi non-sensitif `public_ticket_status/{nomorTiket}`.
 */
public class GuestTicketViewModel extends ViewModel {
    private final ServiceLocator locator = ServiceLocator.getInstance();
    private final MutableLiveData<UiState<PublicTicketStatus>> ticketState = new MutableLiveData<>(UiState.idle());

    public LiveData<UiState<PublicTicketStatus>> getTicketState() {
        return ticketState;
    }

    public void cariTiket(String nomorTiket, String kodeVerifikasi) {
        if (nomorTiket == null || nomorTiket.trim().isEmpty()) {
            ticketState.setValue(UiState.error("Masukkan nomor tiket antrean terlebih dahulu (contoh: IGD-001)."));
            return;
        }
        if (kodeVerifikasi == null || kodeVerifikasi.trim().length() < 4) {
            ticketState.setValue(UiState.error("Masukkan kode verifikasi 4 digit yang tertera pada struk triase."));
            return;
        }
        String query = nomorTiket.trim().toUpperCase();
        String pin = kodeVerifikasi.trim();
        ticketState.setValue(UiState.loading("Memverifikasi tiket " + query + "..."));

        if (locator.getDataRepository() instanceof FirestoreIgdDataRepository) {
            ((FirestoreIgdDataRepository) locator.getDataRepository())
                    .fetchPublicTicketStatusAsync(query, new DataCallback<PublicTicketStatus>() {
                        @Override
                        public void onSuccess(PublicTicketStatus data) {
                            if (data.cocokkanKode(pin)) {
                                ticketState.postValue(UiState.success(data));
                            } else {
                                ticketState.postValue(UiState.error("Kode verifikasi tidak cocok untuk tiket " + query + "."));
                            }
                        }

                        @Override
                        public void onError(Exception exception) {
                            ticketState.postValue(UiState.empty("Tiket " + query + " tidak ditemukan. Periksa kembali nomor tiket Anda."));
                        }
                    });
        } else {
            Optional<PublicTicketStatus> found = locator.getDataRepository().findPublicTicketStatus(query);
            if (!found.isPresent()) {
                ticketState.setValue(UiState.empty("Tiket " + query + " tidak ditemukan. Periksa kembali nomor tiket Anda."));
            } else if (!found.get().cocokkanKode(pin)) {
                ticketState.setValue(UiState.error("Kode verifikasi tidak cocok untuk tiket " + query + "."));
            } else {
                ticketState.setValue(UiState.success(found.get()));
            }
        }
    }
}
