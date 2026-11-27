package id.ac.unsil.pbo.smartigd.model.room;

import id.ac.unsil.pbo.smartigd.model.enums.StatusRuang;

import java.util.Map;

/**
 * Factory polimorfik untuk membangun subclass RuangPemeriksaan dari data map.
 */
public final class RuangFactory {
    private RuangFactory() {
    }

    public static RuangPemeriksaan fromMap(Map<String, Object> data) {
        if (data == null || !data.containsKey("jenisRuang")) {
            throw new IllegalArgumentException("Data ruang wajib memuat field 'jenisRuang'.");
        }
        String idRuang = String.valueOf(data.get("idRuang"));
        String kodeRuang = String.valueOf(data.get("kodeRuang"));
        String namaRuang = String.valueOf(data.get("namaRuang"));
        StatusRuang status = data.get("statusRuang") == null
                ? StatusRuang.KOSONG
                : StatusRuang.valueOf(String.valueOf(data.get("statusRuang")).trim().toUpperCase());
        String tiketAktifId = data.get("tiketAktifId") == null ? null : String.valueOf(data.get("tiketAktifId"));
        String jenis = String.valueOf(data.get("jenisRuang")).trim().toUpperCase();

        switch (jenis) {
            case "RESUSITASI":
                int kapasitas = toInt(data.get("kapasitasAlatKritis"), 4);
                return new RuangResusitasi(idRuang, kodeRuang, namaRuang, status, tiketAktifId, kapasitas);
            case "TINDAKAN":
                boolean bedahMinor = data.get("mendukungBedahMinor") != null
                        && Boolean.TRUE.equals(data.get("mendukungBedahMinor"));
                return new RuangTindakan(idRuang, kodeRuang, namaRuang, status, tiketAktifId, bedahMinor);
            case "OBSERVASI":
                int jumlahBed = toInt(data.get("jumlahBed"), 2);
                return new RuangObservasi(idRuang, kodeRuang, namaRuang, status, tiketAktifId, jumlahBed);
            default:
                throw new IllegalArgumentException("Jenis ruang tidak dikenali: " + jenis);
        }
    }

    private static int toInt(Object val, int fallback) {
        if (val instanceof Number) {
            return ((Number) val).intValue();
        }
        if (val != null) {
            try {
                return Integer.parseInt(String.valueOf(val));
            } catch (NumberFormatException ignored) {
                return fallback;
            }
        }
        return fallback;
    }
}
