package id.ac.unsil.pbo.smartigd.exception;

/**
 * Dilempar saat pengguna mencoba melakukan aksi di luar hak akses perannya.
 */
public class UnauthorizedActionException extends IgdException {
    public UnauthorizedActionException(String message) {
        super("UNAUTHORIZED_ACTION", message);
    }
}
