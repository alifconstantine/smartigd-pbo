package id.ac.unsil.pbo.smartigd.service;

import id.ac.unsil.pbo.smartigd.exception.DuplicateResourceException;
import id.ac.unsil.pbo.smartigd.exception.InvalidTriageException;
import id.ac.unsil.pbo.smartigd.exception.QueueEmptyException;
import id.ac.unsil.pbo.smartigd.model.TiketAntrean;
import id.ac.unsil.pbo.smartigd.model.enums.PrioritasTriase;
import id.ac.unsil.pbo.smartigd.model.enums.StatusAntrean;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.PriorityQueue;

/**
 * Inti antrean cerdas IGD berbasis PriorityQueue + HashMap indeks O(1) + ArrayList.
 * Mengurutkan pasien berdasarkan skor prioritas dinamis (Prioritas -> Aging -> FIFO).
 */
public class EmergencyQueueManager {
    private final TimeProvider timeProvider;
    private PriorityQueue<TiketAntrean> antrean;
    private final Map<String, TiketAntrean> indeksNomorTiket;

    public EmergencyQueueManager(TimeProvider timeProvider) {
        this.timeProvider = timeProvider == null ? TimeProvider.systemClock() : timeProvider;
        this.antrean = new PriorityQueue<>(buatComparator());
        this.indeksNomorTiket = new HashMap<>();
    }

    public EmergencyQueueManager() {
        this(TimeProvider.systemClock());
    }

    private Comparator<TiketAntrean> buatComparator() {
        final long now = timeProvider.nowMillis();
        return (a, b) -> {
            int skorCompare = Integer.compare(b.hitungSkorPrioritas(now), a.hitungSkorPrioritas(now));
            if (skorCompare != 0) {
                return skorCompare;
            }
            return Long.compare(a.getWaktuKedatanganMillis(), b.getWaktuKedatanganMillis());
        };
    }

    private void rebalanceQueue() {
        List<TiketAntrean> aktif = new ArrayList<>();
        for (TiketAntrean tiket : antrean) {
            if (tiket.getStatus() == StatusAntrean.MENUNGGU) {
                aktif.add(tiket);
            }
        }
        PriorityQueue<TiketAntrean> baru = new PriorityQueue<>(buatComparator());
        baru.addAll(aktif);
        this.antrean = baru;
    }

    public void daftarkanTiket(TiketAntrean tiket) throws DuplicateResourceException, InvalidTriageException {
        if (tiket == null) {
            throw new InvalidTriageException("Tiket antrean tidak boleh null.");
        }
        String key = tiket.getNomorTiket().toUpperCase();
        if (indeksNomorTiket.containsKey(key)) {
            throw new DuplicateResourceException("Nomor tiket " + key + " sudah terdaftar di antrean.");
        }
        indeksNomorTiket.put(key, tiket);
        if (tiket.getStatus() == StatusAntrean.MENUNGGU) {
            rebalanceQueue();
            antrean.offer(tiket);
        }
    }

    public TiketAntrean lihatPasienTeratas() throws QueueEmptyException {
        rebalanceQueue();
        TiketAntrean teratas = antrean.peek();
        if (teratas == null) {
            throw new QueueEmptyException("Tidak ada pasien yang sedang menunggu di antrean IGD.");
        }
        return teratas;
    }

    public TiketAntrean ambilPasienBerikutnya() throws QueueEmptyException {
        rebalanceQueue();
        TiketAntrean teratas = antrean.poll();
        if (teratas == null) {
            throw new QueueEmptyException("Antrean IGD kosong, tidak ada pasien untuk dialokasikan.");
        }
        return teratas;
    }

    public boolean keluarkanTiketDariAntrean(String nomorTiket) {
        if (nomorTiket == null) {
            return false;
        }
        TiketAntrean tiket = indeksNomorTiket.get(nomorTiket.trim().toUpperCase());
        if (tiket == null) {
            return false;
        }
        return antrean.remove(tiket);
    }

    public void kembalikanKeAntrean(TiketAntrean tiket) {
        if (tiket != null && tiket.getStatus() == StatusAntrean.MENUNGGU) {
            rebalanceQueue();
            if (!antrean.contains(tiket)) {
                antrean.offer(tiket);
            }
        }
    }

    public void eskalasiTiket(
            String nomorTiket,
            PrioritasTriase prioritasBaru,
            String alasanMedis,
            String idPetugas
    ) throws InvalidTriageException {
        if (nomorTiket == null || !indeksNomorTiket.containsKey(nomorTiket.trim().toUpperCase())) {
            throw new InvalidTriageException("Nomor tiket " + nomorTiket + " tidak ditemukan.");
        }
        TiketAntrean tiket = indeksNomorTiket.get(nomorTiket.trim().toUpperCase());
        tiket.eskalasiPrioritas(prioritasBaru, alasanMedis, idPetugas, timeProvider.nowMillis());
        // Reheap agar tiket langsung naik posisi di PriorityQueue
        rebalanceQueue();
    }

    public Optional<TiketAntrean> cariByNomorTiket(String nomorTiket) {
        if (nomorTiket == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(indeksNomorTiket.get(nomorTiket.trim().toUpperCase()));
    }

    public List<TiketAntrean> getDaftarAntreanTerurut() {
        rebalanceQueue();
        PriorityQueue<TiketAntrean> salinan = new PriorityQueue<>(antrean);
        List<TiketAntrean> terurut = new ArrayList<>();
        while (!salinan.isEmpty()) {
            terurut.add(salinan.poll());
        }
        return terurut;
    }

    public int getPosisiAntrean(String nomorTiket) {
        List<TiketAntrean> terurut = getDaftarAntreanTerurut();
        for (int i = 0; i < terurut.size(); i++) {
            if (terurut.get(i).getNomorTiket().equalsIgnoreCase(nomorTiket)) {
                return i + 1;
            }
        }
        return 0;
    }

    public int getJumlahMenunggu() {
        rebalanceQueue();
        return antrean.size();
    }

    public List<TiketAntrean> getSemuaTiketTercatat() {
        return new ArrayList<>(indeksNomorTiket.values());
    }

    public TimeProvider getTimeProvider() {
        return timeProvider;
    }

    /**
     * Menyinkronkan ulang PriorityQueue dan indeks HashMap dari snapshot live Cloud Firestore.
     */
    public synchronized void syncFromSnapshot(List<TiketAntrean> semuaTiket) {
        indeksNomorTiket.clear();
        PriorityQueue<TiketAntrean> baru = new PriorityQueue<>(buatComparator());
        if (semuaTiket != null) {
            for (TiketAntrean tiket : semuaTiket) {
                if (tiket == null) continue;
                indeksNomorTiket.put(tiket.getNomorTiket().toUpperCase(), tiket);
                if (tiket.getStatus() == StatusAntrean.MENUNGGU) {
                    baru.offer(tiket);
                }
            }
        }
        this.antrean = baru;
    }
}
