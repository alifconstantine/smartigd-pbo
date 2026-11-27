package id.ac.unsil.pbo.smartigd.repository.firebase;

import id.ac.unsil.pbo.smartigd.exception.InvalidTriageException;
import id.ac.unsil.pbo.smartigd.model.AlokasiPenanganan;
import id.ac.unsil.pbo.smartigd.model.CatatanTindakan;
import id.ac.unsil.pbo.smartigd.model.FasilitasPelayanan;
import id.ac.unsil.pbo.smartigd.model.Pasien;
import id.ac.unsil.pbo.smartigd.model.PublicTicketStatus;
import id.ac.unsil.pbo.smartigd.model.RiwayatEskalasi;
import id.ac.unsil.pbo.smartigd.model.TandaVital;
import id.ac.unsil.pbo.smartigd.model.TiketAntrean;
import id.ac.unsil.pbo.smartigd.model.enums.JenisFasilitas;
import id.ac.unsil.pbo.smartigd.model.enums.PrioritasTriase;
import id.ac.unsil.pbo.smartigd.model.enums.StatusAkhirPasien;
import id.ac.unsil.pbo.smartigd.model.enums.StatusAntrean;
import id.ac.unsil.pbo.smartigd.model.enums.StatusFasilitas;
import id.ac.unsil.pbo.smartigd.model.enums.TingkatKesadaran;
import id.ac.unsil.pbo.smartigd.model.room.RuangFactory;
import id.ac.unsil.pbo.smartigd.model.room.RuangObservasi;
import id.ac.unsil.pbo.smartigd.model.room.RuangPemeriksaan;
import id.ac.unsil.pbo.smartigd.model.room.RuangResusitasi;
import id.ac.unsil.pbo.smartigd.model.room.RuangTindakan;
import id.ac.unsil.pbo.smartigd.model.user.AdminIGD;
import id.ac.unsil.pbo.smartigd.model.user.Dokter;
import id.ac.unsil.pbo.smartigd.model.user.PetugasTriase;
import id.ac.unsil.pbo.smartigd.model.user.User;
import id.ac.unsil.pbo.smartigd.model.user.UserFactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Mapper dua arah antara Domain OOP Java dan struktur Map<String, Object> Cloud Firestore.
 * Menjaga 100% Encapsulation domain tanpa public no-arg constructor atau setter bebas.
 */
public final class FirestoreMappers {
    private FirestoreMappers() {
    }

    // ==================== USER ====================

    public static Map<String, Object> userToMap(User user) {
        Map<String, Object> map = new HashMap<>();
        map.put("uid", user.getUid());
        map.put("namaLengkap", user.getNamaLengkap());
        map.put("email", user.getEmail());
        map.put("role", user.getRole().name());
        map.put("aktif", user.isAktif());
        map.put("updatedAt", System.currentTimeMillis());

        if (user instanceof AdminIGD) {
            map.put("nipKoordinator", ((AdminIGD) user).getNipKoordinator());
        } else if (user instanceof PetugasTriase) {
            PetugasTriase pt = (PetugasTriase) user;
            map.put("strPerawat", pt.getStrPerawat());
            map.put("shiftJaga", pt.getShiftJaga());
        } else if (user instanceof Dokter) {
            Dokter dr = (Dokter) user;
            map.put("spesialisasi", dr.getSpesialisasi());
            map.put("statusDokter", dr.getStatusDokter().name());
            map.put("tiketAktifId", dr.getTiketAktifId());
        }
        return map;
    }

    public static User mapToUser(Map<String, Object> data) {
        return UserFactory.fromMap(data);
    }

    // ==================== ROOM ====================

    public static Map<String, Object> ruangToMap(RuangPemeriksaan ruang) {
        Map<String, Object> map = new HashMap<>();
        map.put("idRuang", ruang.getIdRuang());
        map.put("kodeRuang", ruang.getKodeRuang());
        map.put("namaRuang", ruang.getNamaRuang());
        map.put("jenisRuang", ruang.getJenisRuang());
        map.put("statusRuang", ruang.getStatusRuang().name());
        map.put("tiketAktifId", ruang.getTiketAktifId());
        map.put("updatedAt", System.currentTimeMillis());

        if (ruang instanceof RuangResusitasi) {
            map.put("kapasitasAlatKritis", ((RuangResusitasi) ruang).getKapasitasAlatKritis());
        } else if (ruang instanceof RuangTindakan) {
            map.put("mendukungBedahMinor", ((RuangTindakan) ruang).isMendukungBedahMinor());
        } else if (ruang instanceof RuangObservasi) {
            map.put("jumlahBed", ((RuangObservasi) ruang).getJumlahBed());
        }
        return map;
    }

    public static RuangPemeriksaan mapToRuang(Map<String, Object> data) {
        return RuangFactory.fromMap(data);
    }

    // ==================== FACILITY ====================

    public static Map<String, Object> fasilitasToMap(FasilitasPelayanan alat) {
        Map<String, Object> map = new HashMap<>();
        map.put("idFasilitas", alat.getIdFasilitas());
        map.put("kodeAlat", alat.getKodeAlat());
        map.put("namaAlat", alat.getNamaAlat());
        map.put("jenis", alat.getJenis().name());
        map.put("status", alat.getStatus().name());
        map.put("tiketAktifId", alat.getTiketAktifId());
        map.put("updatedAt", System.currentTimeMillis());
        return map;
    }

    public static FasilitasPelayanan mapToFasilitas(Map<String, Object> data) {
        return new FasilitasPelayanan(
                str(data.get("idFasilitas")),
                str(data.get("kodeAlat")),
                str(data.get("namaAlat")),
                JenisFasilitas.valueOf(str(data.get("jenis")).toUpperCase()),
                data.get("status") == null
                        ? StatusFasilitas.TERSEDIA
                        : StatusFasilitas.valueOf(str(data.get("status")).toUpperCase()),
                data.get("tiketAktifId") == null ? null : str(data.get("tiketAktifId"))
        );
    }

    // ==================== PATIENT ====================

    public static Map<String, Object> pasienToMap(Pasien pasien) {
        Map<String, Object> map = new HashMap<>();
        map.put("idPasien", pasien.getIdPasien());
        map.put("namaLengkap", pasien.getNamaLengkap());
        map.put("usia", pasien.getUsia());
        map.put("jenisKelamin", pasien.getJenisKelamin());
        map.put("nomorRekamMedis", pasien.getNomorRekamMedis());
        map.put("kontakDarurat", pasien.getKontakDarurat());
        return map;
    }

    public static Pasien mapToPasien(Map<String, Object> data) throws InvalidTriageException {
        return new Pasien(
                str(data.get("idPasien")),
                str(data.get("namaLengkap")),
                toInt(data.get("usia"), 0),
                str(data.get("jenisKelamin")),
                str(data.get("nomorRekamMedis")),
                str(data.get("kontakDarurat"))
        );
    }

    // ==================== VITAL, ESCALATION, NOTES ====================

    public static Map<String, Object> tandaVitalToMap(TandaVital vital) {
        Map<String, Object> map = new HashMap<>();
        map.put("detakJantungBpm", vital.getDetakJantungBpm());
        map.put("saturasiOksigenPersen", vital.getSaturasiOksigenPersen());
        map.put("tekananSistolik", vital.getTekananSistolik());
        map.put("tekananDiastolik", vital.getTekananDiastolik());
        map.put("suhuCelcius", vital.getSuhuCelcius());
        map.put("kesadaran", vital.getKesadaran().name());
        return map;
    }

    public static TandaVital mapToTandaVital(Map<String, Object> data) throws InvalidTriageException {
        return new TandaVital(
                toInt(data.get("detakJantungBpm"), 80),
                toInt(data.get("saturasiOksigenPersen"), 98),
                toInt(data.get("tekananSistolik"), 120),
                toInt(data.get("tekananDiastolik"), 80),
                toDouble(data.get("suhuCelcius"), 36.7),
                TingkatKesadaran.valueOf(str(data.get("kesadaran")).toUpperCase())
        );
    }

    public static Map<String, Object> eskalasiToMap(RiwayatEskalasi item) {
        Map<String, Object> map = new HashMap<>();
        map.put("prioritasSebelumnya", item.getPrioritasSebelumnya().name());
        map.put("prioritasBaru", item.getPrioritasBaru().name());
        map.put("alasanMedis", item.getAlasanMedis());
        map.put("idPetugas", item.getIdPetugas());
        map.put("waktuEskalasiMillis", item.getWaktuEskalasiMillis());
        return map;
    }

    public static RiwayatEskalasi mapToEskalasi(Map<String, Object> data) {
        return new RiwayatEskalasi(
                PrioritasTriase.valueOf(str(data.get("prioritasSebelumnya")).toUpperCase()),
                PrioritasTriase.valueOf(str(data.get("prioritasBaru")).toUpperCase()),
                str(data.get("alasanMedis")),
                str(data.get("idPetugas")),
                toLong(data.get("waktuEskalasiMillis"), 0L)
        );
    }

    public static Map<String, Object> catatanToMap(CatatanTindakan catatan) {
        Map<String, Object> map = new HashMap<>();
        map.put("diagnosisAwal", catatan.getDiagnosisAwal());
        map.put("ringkasanTindakan", catatan.getRingkasanTindakan());
        map.put("statusAkhir", catatan.getStatusAkhir().name());
        map.put("idDokter", catatan.getIdDokter());
        map.put("waktuSelesaiMillis", catatan.getWaktuSelesaiMillis());
        return map;
    }

    public static CatatanTindakan mapToCatatan(Map<String, Object> data) throws InvalidTriageException {
        return new CatatanTindakan(
                str(data.get("diagnosisAwal")),
                str(data.get("ringkasanTindakan")),
                StatusAkhirPasien.valueOf(str(data.get("statusAkhir")).toUpperCase()),
                str(data.get("idDokter")),
                toLong(data.get("waktuSelesaiMillis"), 0L)
        );
    }

    // ==================== TICKET ====================

    public static Map<String, Object> tiketToMap(TiketAntrean tiket) {
        Map<String, Object> map = new HashMap<>();
        map.put("idTiket", tiket.getIdTiket());
        map.put("nomorTiket", tiket.getNomorTiket());
        map.put("kodeVerifikasi", tiket.getKodeVerifikasi());
        map.put("idPasien", tiket.getPasien().getIdPasien());
        map.put("pasien", pasienToMap(tiket.getPasien()));
        map.put("tandaVital", tandaVitalToMap(tiket.getTandaVital()));
        map.put("keluhanUtama", tiket.getKeluhanUtama());
        map.put("prioritasRekomendasi", tiket.getPrioritasRekomendasi().name());
        map.put("prioritas", tiket.getPrioritas().name());
        map.put("status", tiket.getStatus().name());
        map.put("waktuKedatanganMillis", tiket.getWaktuKedatanganMillis());
        map.put("waktuMulaiTanganiMillis", tiket.getWaktuMulaiTanganiMillis());
        map.put("waktuSelesaiMillis", tiket.getWaktuSelesaiMillis());
        map.put("idPetugasTriase", tiket.getIdPetugasTriase());
        map.put("idDokter", tiket.getIdDokter());
        map.put("idRuang", tiket.getIdRuang());
        map.put("daftarIdFasilitas", new ArrayList<>(tiket.getDaftarIdFasilitas()));

        List<Map<String, Object>> eskalasiList = new ArrayList<>();
        for (RiwayatEskalasi r : tiket.getRiwayatEskalasi()) {
            eskalasiList.add(eskalasiToMap(r));
        }
        map.put("riwayatEskalasi", eskalasiList);
        if (tiket.getCatatanTindakan() != null) {
            map.put("catatanTindakan", catatanToMap(tiket.getCatatanTindakan()));
        }
        return map;
    }

    @SuppressWarnings("unchecked")
    public static TiketAntrean mapToTiket(Map<String, Object> data) throws InvalidTriageException {
        Map<String, Object> pasienMap = (Map<String, Object>) data.get("pasien");
        Pasien pasien = mapToPasien(pasienMap);
        Map<String, Object> vitalMap = (Map<String, Object>) data.get("tandaVital");
        TandaVital vital = mapToTandaVital(vitalMap);

        List<String> fasilitasIds = new ArrayList<>();
        Object rawFas = data.get("daftarIdFasilitas");
        if (rawFas instanceof List<?>) {
            for (Object o : (List<?>) rawFas) {
                if (o != null) {
                    fasilitasIds.add(String.valueOf(o));
                }
            }
        }

        List<RiwayatEskalasi> eskalasiList = new ArrayList<>();
        Object rawEsk = data.get("riwayatEskalasi");
        if (rawEsk instanceof List<?>) {
            for (Object o : (List<?>) rawEsk) {
                if (o instanceof Map<?, ?>) {
                    eskalasiList.add(mapToEskalasi((Map<String, Object>) o));
                }
            }
        }

        CatatanTindakan catatan = null;
        if (data.get("catatanTindakan") instanceof Map<?, ?>) {
            catatan = mapToCatatan((Map<String, Object>) data.get("catatanTindakan"));
        }

        return TiketAntrean.restore(
                str(data.get("idTiket")),
                str(data.get("nomorTiket")),
                pasien,
                vital,
                str(data.get("keluhanUtama")),
                PrioritasTriase.valueOf(str(data.get("prioritasRekomendasi")).toUpperCase()),
                PrioritasTriase.valueOf(str(data.get("prioritas")).toUpperCase()),
                StatusAntrean.valueOf(str(data.get("status")).toUpperCase()),
                toLong(data.get("waktuKedatanganMillis"), 0L),
                toLong(data.get("waktuMulaiTanganiMillis"), 0L),
                toLong(data.get("waktuSelesaiMillis"), 0L),
                str(data.get("idPetugasTriase")),
                data.get("idDokter") == null ? null : str(data.get("idDokter")),
                data.get("idRuang") == null ? null : str(data.get("idRuang")),
                fasilitasIds,
                eskalasiList,
                catatan
        );
    }

    // ==================== ALLOCATION ====================

    public static Map<String, Object> alokasiToMap(AlokasiPenanganan alokasi) {
        Map<String, Object> map = new HashMap<>();
        map.put("idAlokasi", alokasi.getIdAlokasi());
        map.put("idTiket", alokasi.getTiket().getIdTiket());
        map.put("idDokter", alokasi.getDokter().getUid());
        map.put("idRuang", alokasi.getRuang().getIdRuang());
        List<String> fasilitasIds = new ArrayList<>();
        for (FasilitasPelayanan f : alokasi.getDaftarFasilitas()) {
            fasilitasIds.add(f.getIdFasilitas());
        }
        map.put("daftarIdFasilitas", fasilitasIds);
        map.put("waktuMulaiMillis", alokasi.getWaktuMulaiMillis());
        map.put("waktuSelesaiMillis", alokasi.getWaktuSelesaiMillis());
        map.put("aktif", alokasi.isAktif());
        map.put("updatedAt", System.currentTimeMillis());
        return map;
    }

    // ==================== PUBLIC GUEST TICKET STATUS ====================

    public static Map<String, Object> publicStatusToMap(PublicTicketStatus status) {
        Map<String, Object> map = new HashMap<>();
        map.put("nomorTiket", status.getNomorTiket());
        if (!status.getKodeVerifikasi().isEmpty()) {
            map.put("kodeVerifikasi", status.getKodeVerifikasi());
        }
        map.put("inisialPasien", status.getInisialPasien());
        map.put("prioritas", status.getPrioritas().name());
        map.put("status", status.getStatus().name());
        map.put("posisiAntrean", status.getPosisiAntrean());
        map.put("estimasiTungguMenit", status.getEstimasiTungguMenit());
        map.put("namaDokter", status.getNamaDokter());
        map.put("namaRuang", status.getNamaRuang());
        map.put("updatedAtMillis", status.getUpdatedAtMillis());
        return map;
    }

    public static PublicTicketStatus mapToPublicStatus(Map<String, Object> data) {
        return new PublicTicketStatus(
                str(data.get("nomorTiket")),
                str(data.get("kodeVerifikasi")),
                str(data.get("inisialPasien")),
                PrioritasTriase.valueOf(str(data.get("prioritas")).toUpperCase()),
                StatusAntrean.valueOf(str(data.get("status")).toUpperCase()),
                toInt(data.get("posisiAntrean"), 0),
                toInt(data.get("estimasiTungguMenit"), 0),
                str(data.get("namaDokter")),
                str(data.get("namaRuang")),
                toLong(data.get("updatedAtMillis"), 0L)
        );
    }

    // ==================== HELPERS ====================

    private static String str(Object o) {
        return o == null ? "" : String.valueOf(o);
    }

    private static int toInt(Object o, int fallback) {
        if (o instanceof Number) {
            return ((Number) o).intValue();
        }
        try {
            return o == null ? fallback : Integer.parseInt(String.valueOf(o));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private static long toLong(Object o, long fallback) {
        if (o instanceof Number) {
            return ((Number) o).longValue();
        }
        try {
            return o == null ? fallback : Long.parseLong(String.valueOf(o));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private static double toDouble(Object o, double fallback) {
        if (o instanceof Number) {
            return ((Number) o).doubleValue();
        }
        try {
            return o == null ? fallback : Double.parseDouble(String.valueOf(o));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
