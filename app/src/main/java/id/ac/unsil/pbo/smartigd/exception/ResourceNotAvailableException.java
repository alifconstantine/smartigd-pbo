package id.ac.unsil.pbo.smartigd.exception;

/**
 * Dilempar saat Dokter, Ruang Pemeriksaan, atau Fasilitas Pelayanan yang dibutuhkan tidak tersedia.
 */
public class ResourceNotAvailableException extends IgdException {
    private final String resourceType;

    public ResourceNotAvailableException(String resourceType, String message) {
        super("RESOURCE_NOT_AVAILABLE", message);
        this.resourceType = resourceType;
    }

    public String getResourceType() {
        return resourceType;
    }
}
