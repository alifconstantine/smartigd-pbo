package id.ac.unsil.pbo.smartigd.model;

import id.ac.unsil.pbo.smartigd.exception.InvalidTriageException;
import id.ac.unsil.pbo.smartigd.model.enums.TingkatKesadaran;

/**
 * Value Object tanda vital klinis pasien.
 * Dimiliki secara Composition oleh TiketAntrean.
 */
public final class TandaVital {
    private final int detakJantungBpm;
    private final int saturasiOksigenPersen;
    private final int tekananSistolik;
    private final int tekananDiastolik;
    private final double suhuCelcius;
    private final TingkatKesadaran kesadaran;

    public TandaVital(
            int detakJantungBpm,
            int saturasiOksigenPersen,
            int tekananSistolik,
            int tekananDiastolik,
            double suhuCelcius,
            TingkatKesadaran kesadaran
    ) throws InvalidTriageException {
        if (detakJantungBpm <= 0 || detakJantungBpm > 260) {
            throw new InvalidTriageException("Detak jantung harus berada pada rentang 1–260 bpm.");
        }
        if (saturasiOksigenPersen < 40 || saturasiOksigenPersen > 100) {
            throw new InvalidTriageException("Saturasi oksigen (SpO2) harus berada pada rentang 40–100%.");
        }
        if (tekananSistolik < 40 || tekananSistolik > 300) {
            throw new InvalidTriageException("Tekanan darah sistolik harus berada pada rentang 40–300 mmHg.");
        }
        if (tekananDiastolik < 20 || tekananDiastolik > 200 || tekananDiastolik >= tekananSistolik) {
            throw new InvalidTriageException("Tekanan darah diastolik tidak valid terhadap sistolik.");
        }
        if (suhuCelcius < 30.0 || suhuCelcius > 44.0) {
            throw new InvalidTriageException("Suhu tubuh harus berada pada rentang 30.0–44.0 °C.");
        }
        if (kesadaran == null) {
            throw new InvalidTriageException("Tingkat kesadaran (AVPU) wajib diisi.");
        }
        this.detakJantungBpm = detakJantungBpm;
        this.saturasiOksigenPersen = saturasiOksigenPersen;
        this.tekananSistolik = tekananSistolik;
        this.tekananDiastolik = tekananDiastolik;
        this.suhuCelcius = suhuCelcius;
        this.kesadaran = kesadaran;
    }

    public int getDetakJantungBpm() {
        return detakJantungBpm;
    }

    public int getSaturasiOksigenPersen() {
        return saturasiOksigenPersen;
    }

    public int getTekananSistolik() {
        return tekananSistolik;
    }

    public int getTekananDiastolik() {
        return tekananDiastolik;
    }

    public double getSuhuCelcius() {
        return suhuCelcius;
    }

    public TingkatKesadaran getKesadaran() {
        return kesadaran;
    }

    public boolean isKritis() {
        return kesadaran == TingkatKesadaran.PAIN
                || kesadaran == TingkatKesadaran.UNRESPONSIVE
                || saturasiOksigenPersen < 90
                || tekananSistolik < 80
                || tekananSistolik > 200
                || detakJantungBpm < 45
                || detakJantungBpm > 140;
    }

    public boolean isGawat() {
        if (isKritis()) {
            return false;
        }
        return kesadaran == TingkatKesadaran.VOICE
                || saturasiOksigenPersen < 95
                || tekananSistolik < 90
                || tekananSistolik >= 160
                || detakJantungBpm >= 110
                || suhuCelcius >= 39.0
                || suhuCelcius < 35.5;
    }

    public String getRingkasanVital() {
        return String.format(
                "HR %d bpm | SpO2 %d%% | TD %d/%d mmHg | Suhu %.1f°C | %s",
                detakJantungBpm,
                saturasiOksigenPersen,
                tekananSistolik,
                tekananDiastolik,
                suhuCelcius,
                kesadaran.getLabel()
        );
    }
}
