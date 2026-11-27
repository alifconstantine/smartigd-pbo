package id.ac.unsil.pbo.smartigd.repository;

import java.util.List;
import java.util.Optional;

/**
 * Generic Repository interface (Abstraction) untuk penyimpanan entitas domain IGD.
 */
public interface Repository<T, ID> {
    void save(T entity);

    Optional<T> findById(ID id);

    List<T> findAll();

    void deleteById(ID id);
}
