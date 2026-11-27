package id.ac.unsil.pbo.smartigd.service;

/**
 * Penyedia waktu sistem yang dapat di-inject (memudahkan pengujian JUnit aging secara deterministik).
 */
@FunctionalInterface
public interface TimeProvider {
    long nowMillis();

    static TimeProvider systemClock() {
        return System::currentTimeMillis;
    }
}
