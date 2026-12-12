package store.repository;

import java.util.List;
import java.util.Optional;
import store.exception.DataStorageException;
import store.model.Storable;

/** Generic contract for storing any kind of Storable object. */
public interface Repository<T extends Storable> {

    void add(T item);

    Optional<T> findById(String id);

    List<T> findAll();

    void load() throws DataStorageException;

    void save() throws DataStorageException;
}
