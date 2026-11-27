package id.ac.unsil.pbo.smartigd.repository.firebase;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import id.ac.unsil.pbo.smartigd.exception.UnauthorizedActionException;
import id.ac.unsil.pbo.smartigd.model.user.User;
import id.ac.unsil.pbo.smartigd.repository.AuthRepository;
import id.ac.unsil.pbo.smartigd.repository.DataCallback;

import java.util.Map;

/**
 * Implementasi AuthRepository menggunakan Firebase Authentication (Email/Password)
 * dan profil role polimorfik pada koleksi Firestore `users/{uid}`.
 */
public class FirebaseAuthRepository implements AuthRepository {
    private final FirebaseAuth firebaseAuth;
    private final FirebaseFirestore firestore;

    public FirebaseAuthRepository() {
        this(FirebaseAuth.getInstance(), FirebaseFirestore.getInstance());
    }

    public FirebaseAuthRepository(FirebaseAuth firebaseAuth, FirebaseFirestore firestore) {
        this.firebaseAuth = firebaseAuth;
        this.firestore = firestore;
    }

    @Override
    public void login(String email, String password, DataCallback<User> callback) {
        if (email == null || email.trim().isEmpty() || password == null || password.isEmpty()) {
            callback.onError(new IllegalArgumentException("Email dan kata sandi wajib diisi."));
            return;
        }
        firebaseAuth.signInWithEmailAndPassword(email.trim(), password)
                .addOnSuccessListener(authResult -> {
                    FirebaseUser fbUser = authResult.getUser();
                    if (fbUser == null) {
                        callback.onError(new UnauthorizedActionException("Gagal memuat sesi pengguna."));
                        return;
                    }
                    loadUserProfile(fbUser.getUid(), callback);
                })
                .addOnFailureListener(callback::onError);
    }

    @Override
    public void fetchCurrentUserProfile(DataCallback<User> callback) {
        FirebaseUser fbUser = firebaseAuth.getCurrentUser();
        if (fbUser == null) {
            callback.onError(new UnauthorizedActionException("Belum ada pengguna yang masuk."));
            return;
        }
        loadUserProfile(fbUser.getUid(), callback);
    }

    @Override
    public void logout() {
        firebaseAuth.signOut();
    }

    @Override
    public boolean isSignedIn() {
        return firebaseAuth.getCurrentUser() != null;
    }

    private void loadUserProfile(String uid, DataCallback<User> callback) {
        firestore.collection(FirestoreCollections.USERS)
                .document(uid)
                .get()
                .addOnSuccessListener(snapshot -> {
                    if (!snapshot.exists() || snapshot.getData() == null) {
                        callback.onError(new UnauthorizedActionException(
                                "Profil staf tidak ditemukan di database. Hubungi Admin IGD."
                        ));
                        return;
                    }
                    try {
                        Map<String, Object> data = snapshot.getData();
                        data.putIfAbsent("uid", uid);
                        User user = FirestoreMappers.mapToUser(data);
                        if (!user.isAktif()) {
                            firebaseAuth.signOut();
                            callback.onError(new UnauthorizedActionException("Akun staf ini sedang dinonaktifkan."));
                            return;
                        }
                        callback.onSuccess(user);
                    } catch (Exception e) {
                        callback.onError(e);
                    }
                })
                .addOnFailureListener(callback::onError);
    }
}
