package id.ac.unsil.pbo.smartigd.exception;

/**
 * Dilempar saat data pasien, tanda vital, atau eskalasi triase tidak valid secara klinis/domain.
 */
public class InvalidTriageException extends IgdException {
    public InvalidTriageException(String message) {
        super("INVALID_TRIAGE", message);
    }
}
