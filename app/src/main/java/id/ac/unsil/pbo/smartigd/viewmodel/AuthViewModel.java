package id.ac.unsil.pbo.smartigd.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import id.ac.unsil.pbo.smartigd.model.user.User;
import id.ac.unsil.pbo.smartigd.repository.AuthRepository;
import id.ac.unsil.pbo.smartigd.repository.DataCallback;
import id.ac.unsil.pbo.smartigd.repository.firebase.FirestoreIgdDataRepository;

/**
 * ViewModel autentikasi berbasis role (ADMIN, TRIASE, DOKTER).
 */
public class AuthViewModel extends ViewModel {
    private final ServiceLocator locator = ServiceLocator.getInstance();
    private final AuthRepository authRepository = locator.getAuthRepository();
    private final MutableLiveData<UiState<User>> authState = new MutableLiveData<>(UiState.idle());

    public LiveData<UiState<User>> getAuthState() {
        return authState;
    }

    public boolean isFirebaseLiveMode() {
        return true;
    }

    public void login(String email, String password) {
        authState.setValue(UiState.loading("Memverifikasi akun staf..."));
        authRepository.login(email, password, new DataCallback<User>() {
            @Override
            public void onSuccess(User user) {
                locator.setCurrentUser(user);
                locator.startLiveSync(null);
                authState.postValue(UiState.success(user, "Selamat datang, " + user.getNamaLengkap()));
            }

            @Override
            public void onError(Exception exception) {
                authState.postValue(UiState.error(exception.getMessage()));
            }
        });
    }

    public void checkExistingSession() {
        if (!authRepository.isSignedIn()) {
            authState.setValue(UiState.idle());
            return;
        }
        authState.setValue(UiState.loading("Memuat profil sesi..."));
        authRepository.fetchCurrentUserProfile(new DataCallback<User>() {
            @Override
            public void onSuccess(User user) {
                locator.setCurrentUser(user);
                locator.startLiveSync(null);
                authState.postValue(UiState.success(user));
            }

            @Override
            public void onError(Exception exception) {
                authState.postValue(UiState.idle());
            }
        });
    }

    public void logout() {
        locator.stopLiveSync();
        authRepository.logout();
        locator.setCurrentUser(null);
        authState.setValue(UiState.idle());
    }
}
