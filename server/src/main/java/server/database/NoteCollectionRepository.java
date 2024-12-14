package server.database;

import commons.NoteCollection;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface NoteCollectionRepository extends JpaRepository<NoteCollection, Long> {
    Optional<NoteCollection> findByIsDefaultTrue();
}
