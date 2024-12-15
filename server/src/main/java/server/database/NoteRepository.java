package server.database;

import commons.Note;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface NoteRepository extends JpaRepository<Note, Long> {
    Optional<Note> findByTitle(String title);
    List<Note> findByTitleContaining(String title);
    List<Note> findByTextContaining(String text);

    /**
     * Gets the max id from the note table
     * @return - returns the id
     */
    @Query(value = "SELECT coalesce(max(id), 0) FROM Note")
    public Optional<Long> getMaxId();
}
