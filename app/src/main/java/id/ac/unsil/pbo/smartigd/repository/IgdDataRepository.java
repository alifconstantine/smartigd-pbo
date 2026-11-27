package id.ac.unsil.pbo.smartigd.repository;

import id.ac.unsil.pbo.smartigd.model.AlokasiPenanganan;
import id.ac.unsil.pbo.smartigd.model.FasilitasPelayanan;
import id.ac.unsil.pbo.smartigd.model.Pasien;
import id.ac.unsil.pbo.smartigd.model.PublicTicketStatus;
import id.ac.unsil.pbo.smartigd.model.TiketAntrean;
import id.ac.unsil.pbo.smartigd.model.room.RuangPemeriksaan;
import id.ac.unsil.pbo.smartigd.model.user.Dokter;
import id.ac.unsil.pbo.smartigd.model.user.User;

import java.util.Optional;

/**
 * Agregat kontrak persistence IGD (diimplementasikan oleh InMemoryIgdDataRepository untuk JUnit
 * dan FirestoreIgdDataRepository pada Fase 2).
 */
public interface IgdDataRepository {
    Repository<User, String> getUserRepo();

    Repository<Dokter, String> getDokterRepo();

    Repository<Pasien, String> getPasienRepo();

    Repository<TiketAntrean, String> getTiketRepo();

    Repository<RuangPemeriksaan, String> getRuangRepo();

    Repository<FasilitasPelayanan, String> getFasilitasRepo();

    Repository<AlokasiPenanganan, String> getAlokasiRepo();

    void savePublicTicketStatus(PublicTicketStatus status);

    Optional<PublicTicketStatus> findPublicTicketStatus(String nomorTiket);

    String nextTicketNumber();
}
