package server.database;

import commons.Note;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface NoteRepository extends JpaRepository<Note, Long> {
    /**
     * Finds a note by its title, if it exists.
     * @param title The note title.
     * @return Optional note with that title.
     */
    Optional<Note> findByTitle(String title);

    /**
     * Finds all notes with a certain string of text in the title.
     * @param title The title text.
     * @return List of notes.
     */
    List<Note> findByTitleContaining(String title);
    /**
     * Finds all notes with a certain string of text in the note content.
     * @param text The content text.
     * @return List of notes.
     */
    List<Note> findByTextContaining(String text);

    /**
     * Gets the max id from the note table
     * @return - returns the id
     */
    @Query(value = "SELECT coalesce(max(id), 0) FROM Note")
    public Optional<Long> getMaxId();
}
