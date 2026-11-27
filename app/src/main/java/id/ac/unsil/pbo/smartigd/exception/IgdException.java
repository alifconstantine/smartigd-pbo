package id.ac.unsil.pbo.smartigd.exception;

/**
 * Base custom exception untuk seluruh pelanggaran aturan domain IGD.
 */
public class IgdException extends Exception {
    private final String errorCode;

    public IgdException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public IgdException(String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
