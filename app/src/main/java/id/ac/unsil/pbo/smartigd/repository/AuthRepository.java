package id.ac.unsil.pbo.smartigd.repository;

import id.ac.unsil.pbo.smartigd.model.user.User;

/**
 * Kontrak autentikasi berbasis role (implementasi FirebaseAuth pada Fase 2).
 */
public interface AuthRepository {
    void login(String email, String password, DataCallback<User> callback);

    void fetchCurrentUserProfile(DataCallback<User> callback);

    void logout();

    boolean isSignedIn();
}
