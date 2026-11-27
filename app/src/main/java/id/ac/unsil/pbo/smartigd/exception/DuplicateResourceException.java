package id.ac.unsil.pbo.smartigd.exception;

/**
 * Dilempar saat mencoba mendaftarkan nomor tiket, kode ruang, atau fasilitas yang sudah ada.
 */
public class DuplicateResourceException extends IgdException {
    public DuplicateResourceException(String message) {
        super("DUPLICATE_RESOURCE", message);
    }
}
