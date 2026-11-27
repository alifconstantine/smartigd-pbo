package id.ac.unsil.pbo.smartigd.repository.firebase;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.SetOptions;

import id.ac.unsil.pbo.smartigd.model.AlokasiPenanganan;
import id.ac.unsil.pbo.smartigd.model.FasilitasPelayanan;
import id.ac.unsil.pbo.smartigd.model.Pasien;
import id.ac.unsil.pbo.smartigd.model.PublicTicketStatus;
import id.ac.unsil.pbo.smartigd.model.TiketAntrean;
import id.ac.unsil.pbo.smartigd.model.room.RuangPemeriksaan;
import id.ac.unsil.pbo.smartigd.model.user.Dokter;
import id.ac.unsil.pbo.smartigd.model.user.User;
import id.ac.unsil.pbo.smartigd.repository.DataCallback;
import id.ac.unsil.pbo.smartigd.repository.IgdDataRepository;
import id.ac.unsil.pbo.smartigd.repository.Repository;
import id.ac.unsil.pbo.smartigd.repository.memory.InMemoryIgdDataRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

/**
 * Implementasi IgdDataRepository berbasis Cloud Firestore dengan pola write-through cache
 * + realtime SnapshotListener, sehingga seluruh Pure Java Services tetap bekerja deterministik
 * sekaligus tersinkronisasi realtime ke Cloud Firestore (`pbo-project-12407`).
 */
public class FirestoreIgdDataRepository implements IgdDataRepository {
    private final FirebaseFirestore firestore;
    private final InMemoryIgdDataRepository localMirror = new InMemoryIgdDataRepository();
    private final List<ListenerRegistration> activeListeners = new ArrayList<>();
    private final List<Runnable> changeCallbacks = new ArrayList<>();
    private boolean syncStarted = false;

    private final Repository<User, String> userRepo;
    private final Repository<Dokter, String> dokterRepo;
    private final Repository<Pasien, String> pasienRepo;
    private final Repository<TiketAntrean, String> tiketRepo;
    private final Repository<RuangPemeriksaan, String> ruangRepo;
    private final Repository<FasilitasPelayanan, String> fasilitasRepo;
    private final Repository<AlokasiPenanganan, String> alokasiRepo;

    public FirestoreIgdDataRepository() {
        this(FirebaseFirestore.getInstance());
    }

    public FirestoreIgdDataRepository(FirebaseFirestore firestore) {
        this.firestore = firestore;
        this.userRepo = new WriteThroughRepo<>(
                localMirror.getUserRepo(), FirestoreCollections.USERS, User::getUid, FirestoreMappers::userToMap);
        this.dokterRepo = new WriteThroughRepo<>(
                localMirror.getDokterRepo(), FirestoreCollections.USERS, Dokter::getUid, FirestoreMappers::userToMap);
        this.pasienRepo = new WriteThroughRepo<>(
                localMirror.getPasienRepo(), FirestoreCollections.PATIENTS, Pasien::getIdPasien, FirestoreMappers::pasienToMap);
        this.tiketRepo = new WriteThroughRepo<>(
                localMirror.getTiketRepo(), FirestoreCollections.TICKETS, TiketAntrean::getIdTiket, FirestoreMappers::tiketToMap);
        this.ruangRepo = new WriteThroughRepo<>(
                localMirror.getRuangRepo(), FirestoreCollections.ROOMS, RuangPemeriksaan::getIdRuang, FirestoreMappers::ruangToMap);
        this.fasilitasRepo = new WriteThroughRepo<>(
                localMirror.getFasilitasRepo(), FirestoreCollections.FACILITIES, FasilitasPelayanan::getIdFasilitas, FirestoreMappers::fasilitasToMap);
        this.alokasiRepo = new WriteThroughRepo<>(
                localMirror.getAlokasiRepo(), FirestoreCollections.ALLOCATIONS, AlokasiPenanganan::getIdAlokasi, FirestoreMappers::alokasiToMap);
    }

    public void addChangeListener(Runnable listener) {
        if (listener != null && !changeCallbacks.contains(listener)) {
            changeCallbacks.add(listener);
        }
    }

    public void removeChangeListener(Runnable listener) {
        changeCallbacks.remove(listener);
    }

    private void notifyAllListeners() {
        for (Runnable r : new ArrayList<>(changeCallbacks)) {
            r.run();
        }
    }

    /**
     * Memulai sinkronisasi realtime seluruh koleksi staf IGD dari Cloud Firestore.
     */
    public void startRealtimeSync(Runnable onDataChanged) {
        if (onDataChanged != null) {
            addChangeListener(onDataChanged);
        }
        if (syncStarted) {
            return;
        }
        syncStarted = true;

        activeListeners.add(firestore.collection(FirestoreCollections.USERS)
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null || snapshots == null) return;
                    for (DocumentSnapshot doc : snapshots.getDocuments()) {
                        Map<String, Object> data = doc.getData();
                        if (data == null) continue;
                        try {
                            data.putIfAbsent("uid", doc.getId());
                            User user = FirestoreMappers.mapToUser(data);
                            localMirror.getUserRepo().save(user);
                            if (user instanceof Dokter) {
                                localMirror.getDokterRepo().save((Dokter) user);
                            }
                        } catch (Exception ignored) {
                        }
                    }
                    notifyAllListeners();
                }));

        activeListeners.add(firestore.collection(FirestoreCollections.ROOMS)
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null || snapshots == null) return;
                    for (DocumentSnapshot doc : snapshots.getDocuments()) {
                        Map<String, Object> data = doc.getData();
                        if (data == null) continue;
                        try {
                            data.putIfAbsent("idRuang", doc.getId());
                            localMirror.getRuangRepo().save(FirestoreMappers.mapToRuang(data));
                        } catch (Exception ignored) {
                        }
                    }
                    notifyAllListeners();
                }));

        activeListeners.add(firestore.collection(FirestoreCollections.FACILITIES)
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null || snapshots == null) return;
                    for (DocumentSnapshot doc : snapshots.getDocuments()) {
                        Map<String, Object> data = doc.getData();
                        if (data == null) continue;
                        try {
                            data.putIfAbsent("idFasilitas", doc.getId());
                            localMirror.getFasilitasRepo().save(FirestoreMappers.mapToFasilitas(data));
                        } catch (Exception ignored) {
                        }
                    }
                    notifyAllListeners();
                }));

        activeListeners.add(firestore.collection(FirestoreCollections.TICKETS)
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null || snapshots == null) return;
                    for (DocumentSnapshot doc : snapshots.getDocuments()) {
                        Map<String, Object> data = doc.getData();
                        if (data == null) continue;
                        try {
                            data.putIfAbsent("idTiket", doc.getId());
                            TiketAntrean tiket = FirestoreMappers.mapToTiket(data);
                            localMirror.getTiketRepo().save(tiket);
                            localMirror.getPasienRepo().save(tiket.getPasien());
                        } catch (Exception ignored) {
                        }
                    }
                    notifyAllListeners();
                }));

        activeListeners.add(firestore.collection(FirestoreCollections.ALLOCATIONS)
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null || snapshots == null) return;
                    for (DocumentSnapshot doc : snapshots.getDocuments()) {
                        Map<String, Object> data = doc.getData();
                        if (data == null) continue;
                        try {
                            String idAlokasi = doc.getId();
                            String idTiket = String.valueOf(data.get("idTiket"));
                            String idDokter = String.valueOf(data.get("idDokter"));
                            String idRuang = String.valueOf(data.get("idRuang"));
                            boolean aktif = Boolean.TRUE.equals(data.get("aktif"));
                            long mulai = data.get("waktuMulaiMillis") instanceof Number
                                    ? ((Number) data.get("waktuMulaiMillis")).longValue() : 0L;

                            Optional<TiketAntrean> tOpt = localMirror.getTiketRepo().findById(idTiket);
                            Optional<Dokter> dOpt = localMirror.getDokterRepo().findById(idDokter);
                            Optional<RuangPemeriksaan> rOpt = localMirror.getRuangRepo().findById(idRuang);
                            if (tOpt.isPresent() && dOpt.isPresent() && rOpt.isPresent()) {
                                List<FasilitasPelayanan> alatList = new ArrayList<>();
                                Object rawFas = data.get("daftarIdFasilitas");
                                if (rawFas instanceof List<?>) {
                                    for (Object fid : (List<?>) rawFas) {
                                        localMirror.getFasilitasRepo().findById(String.valueOf(fid))
                                                .ifPresent(alatList::add);
                                    }
                                }
                                AlokasiPenanganan alokasi = new AlokasiPenanganan(
                                        idAlokasi, tOpt.get(), dOpt.get(), rOpt.get(), alatList, mulai
                                );
                                if (!aktif) {
                                    long selesai = data.get("waktuSelesaiMillis") instanceof Number
                                            ? ((Number) data.get("waktuSelesaiMillis")).longValue() : mulai;
                                    alokasi.bebaskanSemuaResource(selesai);
                                }
                                localMirror.getAlokasiRepo().save(alokasi);
                            }
                        } catch (Exception ignored) {
                        }
                    }
                    notifyAllListeners();
                }));
    }

    public void stopRealtimeSync() {
        for (ListenerRegistration reg : activeListeners) {
            reg.remove();
        }
        activeListeners.clear();
        syncStarted = false;
    }

    /**
     * Pembacaan langsung status publik tiket untuk akses Guest (tanpa login) via single-doc get().
     */
    public void fetchPublicTicketStatusAsync(String nomorTiket, DataCallback<PublicTicketStatus> callback) {
        if (nomorTiket == null || nomorTiket.trim().isEmpty()) {
            callback.onError(new IllegalArgumentException("Nomor tiket wajib diisi (contoh: IGD-001)."));
            return;
        }
        String key = nomorTiket.trim().toUpperCase(Locale.ROOT);
        firestore.collection(FirestoreCollections.PUBLIC_TICKET_STATUS)
                .document(key)
                .get()
                .addOnSuccessListener(doc -> {
                    if (!doc.exists() || doc.getData() == null) {
                        callback.onError(new IllegalArgumentException("Tiket " + key + " tidak ditemukan."));
                        return;
                    }
                    try {
                        PublicTicketStatus status = FirestoreMappers.mapToPublicStatus(doc.getData());
                        localMirror.savePublicTicketStatus(status);
                        callback.onSuccess(status);
                    } catch (Exception e) {
                        callback.onError(e);
                    }
                })
                .addOnFailureListener(callback::onError);
    }

    /**
     * Menghasilkan nomor tiket atomik (`IGD-001`, `IGD-002`, ...) melalui Firestore Transaction.
     */
    public void generateNextTicketNumberAsync(DataCallback<String> callback) {
        DocumentReference counterRef = firestore.collection(FirestoreCollections.COUNTERS)
                .document(FirestoreCollections.DOC_TICKET_SEQUENCE);

        firestore.runTransaction(transaction -> {
            DocumentSnapshot snap = transaction.get(counterRef);
            long next = 1L;
            if (snap.exists() && snap.getLong("lastSequence") != null) {
                next = snap.getLong("lastSequence") + 1L;
            }
            Map<String, Object> data = new HashMap<>();
            data.put("lastSequence", next);
            data.put("updatedAt", System.currentTimeMillis());
            transaction.set(counterRef, data, SetOptions.merge());
            return String.format(Locale.ROOT, "IGD-%03d", next);
        }).addOnSuccessListener(callback::onSuccess).addOnFailureListener(callback::onError);
    }

    @Override
    public Repository<User, String> getUserRepo() {
        return userRepo;
    }

    @Override
    public Repository<Dokter, String> getDokterRepo() {
        return dokterRepo;
    }

    @Override
    public Repository<Pasien, String> getPasienRepo() {
        return pasienRepo;
    }

    @Override
    public Repository<TiketAntrean, String> getTiketRepo() {
        return tiketRepo;
    }

    @Override
    public Repository<RuangPemeriksaan, String> getRuangRepo() {
        return ruangRepo;
    }

    @Override
    public Repository<FasilitasPelayanan, String> getFasilitasRepo() {
        return fasilitasRepo;
    }

    @Override
    public Repository<AlokasiPenanganan, String> getAlokasiRepo() {
        return alokasiRepo;
    }

    @Override
    public void savePublicTicketStatus(PublicTicketStatus status) {
        localMirror.savePublicTicketStatus(status);
        if (status != null && status.getNomorTiket() != null) {
            String key = status.getNomorTiket().toUpperCase(Locale.ROOT);
            firestore.collection(FirestoreCollections.PUBLIC_TICKET_STATUS)
                    .document(key)
                    .set(FirestoreMappers.publicStatusToMap(status), SetOptions.merge());
        }
    }

    @Override
    public Optional<PublicTicketStatus> findPublicTicketStatus(String nomorTiket) {
        return localMirror.findPublicTicketStatus(nomorTiket);
    }

    @Override
    public String nextTicketNumber() {
        return localMirror.nextTicketNumber();
    }

    private final class WriteThroughRepo<T> implements Repository<T, String> {
        private final Repository<T, String> delegate;
        private final String collectionName;
        private final Function<T, String> idExtractor;
        private final Function<T, Map<String, Object>> toMap;

        WriteThroughRepo(
                Repository<T, String> delegate,
                String collectionName,
                Function<T, String> idExtractor,
                Function<T, Map<String, Object>> toMap
        ) {
            this.delegate = delegate;
            this.collectionName = collectionName;
            this.idExtractor = idExtractor;
            this.toMap = toMap;
        }

        @Override
        public void save(T entity) {
            delegate.save(entity);
            String id = idExtractor.apply(entity);
            firestore.collection(collectionName)
                    .document(id)
                    .set(toMap.apply(entity), SetOptions.merge());
        }

        @Override
        public Optional<T> findById(String id) {
            return delegate.findById(id);
        }

        @Override
        public List<T> findAll() {
            return delegate.findAll();
        }

        @Override
        public void deleteById(String id) {
            delegate.deleteById(id);
            firestore.collection(collectionName).document(id).delete();
        }
    }
}
