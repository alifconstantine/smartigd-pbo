package id.ac.unsil.pbo.smartigd.repository;

/**
 * Callback generik asinkron untuk operasi jaringan Firebase Auth & Cloud Firestore.
 */
public interface DataCallback<T> {
    void onSuccess(T data);

    void onError(Exception exception);
}
