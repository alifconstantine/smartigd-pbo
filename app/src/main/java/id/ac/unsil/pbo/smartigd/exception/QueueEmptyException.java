package id.ac.unsil.pbo.smartigd.exception;

/**
 * Dilempar saat operasi pemanggilan atau alokasi dijalankan pada antrean yang kosong.
 */
public class QueueEmptyException extends IgdException {
    public QueueEmptyException(String message) {
        super("QUEUE_EMPTY", message);
    }
}
