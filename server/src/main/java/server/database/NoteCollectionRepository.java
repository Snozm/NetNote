package server.database;

import commons.NoteCollection;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface NoteCollectionRepository extends JpaRepository<NoteCollection, Long> {
    /**
     * Finds the default collection in the database, if there is one.
     * @return Optional default note collection.
     */
    Optional<NoteCollection> findByIsDefaultTrue();

    /**
     * Finds a collection by its title.
     * @param title The title.
     * @return The collection.
     */
    Optional<NoteCollection> findByTitle(String title);
}
