package id.ac.unsil.pbo.smartigd.repository.memory;

import id.ac.unsil.pbo.smartigd.model.AlokasiPenanganan;
import id.ac.unsil.pbo.smartigd.model.FasilitasPelayanan;
import id.ac.unsil.pbo.smartigd.model.Pasien;
import id.ac.unsil.pbo.smartigd.model.PublicTicketStatus;
import id.ac.unsil.pbo.smartigd.model.TiketAntrean;
import id.ac.unsil.pbo.smartigd.model.room.RuangPemeriksaan;
import id.ac.unsil.pbo.smartigd.model.user.Dokter;
import id.ac.unsil.pbo.smartigd.model.user.User;
import id.ac.unsil.pbo.smartigd.repository.IgdDataRepository;
import id.ac.unsil.pbo.smartigd.repository.Repository;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Implementasi lengkap IgdDataRepository di memori (pure Java, cepat, deterministik).
 */
public class InMemoryIgdDataRepository implements IgdDataRepository {
    private final Repository<User, String> userRepo = new InMemoryRepository<>(User::getUid);
    private final Repository<Dokter, String> dokterRepo = new InMemoryRepository<>(Dokter::getUid);
    private final Repository<Pasien, String> pasienRepo = new InMemoryRepository<>(Pasien::getIdPasien);
    private final Repository<TiketAntrean, String> tiketRepo = new InMemoryRepository<>(TiketAntrean::getIdTiket);
    private final Repository<RuangPemeriksaan, String> ruangRepo = new InMemoryRepository<>(RuangPemeriksaan::getIdRuang);
    private final Repository<FasilitasPelayanan, String> fasilitasRepo = new InMemoryRepository<>(FasilitasPelayanan::getIdFasilitas);
    private final Repository<AlokasiPenanganan, String> alokasiRepo = new InMemoryRepository<>(AlokasiPenanganan::getIdAlokasi);
    private final Map<String, PublicTicketStatus> publicTicketStore = new HashMap<>();
    private final AtomicInteger ticketSequence = new AtomicInteger(0);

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
        if (status != null && status.getNomorTiket() != null) {
            publicTicketStore.put(status.getNomorTiket().toUpperCase(Locale.ROOT), status);
        }
    }

    @Override
    public Optional<PublicTicketStatus> findPublicTicketStatus(String nomorTiket) {
        if (nomorTiket == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(publicTicketStore.get(nomorTiket.trim().toUpperCase(Locale.ROOT)));
    }

    @Override
    public String nextTicketNumber() {
        return String.format(Locale.ROOT, "IGD-%03d", ticketSequence.incrementAndGet());
    }
}
